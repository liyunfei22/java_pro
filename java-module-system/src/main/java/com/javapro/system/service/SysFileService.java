package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.PageResult;
import com.javapro.framework.storage.MinioProperties;
import com.javapro.system.entity.SysFile;
import com.javapro.system.mapper.SysFileMapper;
import com.javapro.system.model.dto.FileQueryDTO;
import com.javapro.system.model.vo.FileVO;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 文件管理服务:上传到 MinIO + 元数据落库 + 预签名下载 URL。
 * <p>预签名 URL 用独立客户端按"浏览器可访问地址"签名(S3 V4 签名包含 Host)。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysFileService {

    /** 允许上传的扩展名白名单 */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "txt", "md", "csv", "json", "xml",
            "zip", "rar", "7z", "gz", "mp3", "mp4");

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024L;

    private final SysFileMapper fileMapper;
    private final MinioProperties minioProperties;
    /** minio.enabled=false 时容器里没有该 bean,通过 ObjectProvider 优雅降级 */
    private final ObjectProvider<MinioClient> minioClientProvider;

    /** 预签名客户端(按浏览器可访问地址签名),懒加载 */
    private volatile MinioClient presignClient;

    public FileVO upload(MultipartFile file) {
        MinioClient client = requireClient();
        validate(file);

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        String extension = extensionOf(originalName);
        String objectKey = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                + "/" + UUID.randomUUID().toString().replace("-", "") + "." + extension;

        ensureBucket(client);
        try (var inputStream = file.getInputStream()) {
            client.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .object(objectKey)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        } catch (Exception e) {
            log.error("文件上传 MinIO 失败: {}", originalName, e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }

        SysFile entity = new SysFile();
        entity.setFileName(originalName);
        entity.setObjectKey(objectKey);
        entity.setBucketName(minioProperties.getBucket());
        entity.setFileSize(file.getSize());
        entity.setContentType(file.getContentType());
        fileMapper.insert(entity);
        return toVO(entity, presignedUrl(entity));
    }

    public PageResult<FileVO> page(FileQueryDTO query) {
        Page<SysFile> page = fileMapper.selectPage(
                Page.of(query.getPageNum(), query.getPageSize()),
                Wrappers.<SysFile>lambdaQuery()
                        .like(StringUtils.hasText(query.getFileName()), SysFile::getFileName, query.getFileName())
                        .like(StringUtils.hasText(query.getCreateBy()), SysFile::getCreateBy, query.getCreateBy())
                        .orderByDesc(SysFile::getId));
        return new PageResult<>(page.getTotal(), page.getRecords().stream().map(f -> toVO(f, null)).toList());
    }

    public FileVO getDetail(Long id) {
        return toVO(requireFile(id), null);
    }

    /** 生成限时有效的预签名下载 URL */
    public String presignedUrl(Long id) {
        SysFile file = requireFile(id);
        return presignedUrl(file);
    }

    public void delete(Long id) {
        SysFile file = requireFile(id);
        MinioClient client = minioClientProvider.getIfAvailable();
        if (client != null) {
            try {
                client.removeObject(RemoveObjectArgs.builder()
                        .bucket(file.getBucketName()).object(file.getObjectKey()).build());
            } catch (Exception e) {
                // 对象删除失败不影响元数据删除,仅记录
                log.warn("MinIO 对象删除失败: {}", file.getObjectKey(), e);
            }
        }
        fileMapper.deleteById(id);
    }

    private String presignedUrl(SysFile file) {
        MinioClient client = presignClient();
        try {
            return client.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(file.getBucketName())
                    .object(file.getObjectKey())
                    .expiry(minioProperties.getUrlExpireHours(), java.util.concurrent.TimeUnit.HOURS)
                    .build());
        } catch (Exception e) {
            log.error("生成预签名 URL 失败: {}", file.getObjectKey(), e);
            throw new BusinessException("生成下载链接失败");
        }
    }

    private MinioClient presignClient() {
        if (presignClient == null) {
            synchronized (this) {
                if (presignClient == null) {
                    presignClient = MinioClient.builder()
                            .endpoint(minioProperties.getPresignEndpointOrDefault())
                            .credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey())
                            .build();
                }
            }
        }
        return presignClient;
    }

    private MinioClient requireClient() {
        MinioClient client = minioClientProvider.getIfAvailable();
        if (client == null) {
            throw new BusinessException(ErrorCode.FILE_SERVICE_DISABLED);
        }
        return client;
    }

    private void ensureBucket(MinioClient client) {
        try {
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(minioProperties.getBucket()).build());
            if (!exists) {
                client.makeBucket(io.minio.MakeBucketArgs.builder().bucket(minioProperties.getBucket()).build());
            }
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED, "MinIO 连接失败: " + e.getMessage());
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "上传文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ErrorCode.FILE_TOO_LARGE, "文件大小不能超过 10MB");
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ErrorCode.FILE_TYPE_NOT_ALLOWED, "不支持的文件类型: " + extension);
        }
    }

    private String extensionOf(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private SysFile requireFile(Long id) {
        SysFile file = fileMapper.selectById(id);
        if (file == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "文件不存在");
        }
        return file;
    }

    private FileVO toVO(SysFile file, String url) {
        FileVO vo = new FileVO();
        vo.setId(file.getId());
        vo.setFileName(file.getFileName());
        vo.setFileSize(file.getFileSize());
        vo.setContentType(file.getContentType());
        vo.setCreateBy(file.getCreateBy());
        vo.setCreateTime(file.getCreateTime());
        vo.setUrl(url);
        return vo;
    }
}
