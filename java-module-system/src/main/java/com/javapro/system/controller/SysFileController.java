package com.javapro.system.controller;

import com.javapro.common.annotation.OperLog;
import com.javapro.common.annotation.RepeatSubmit;
import com.javapro.common.result.PageResult;
import com.javapro.common.result.Result;
import com.javapro.system.model.dto.FileQueryDTO;
import com.javapro.system.model.vo.FileVO;
import com.javapro.system.service.SysFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件管理接口(MinIO 对象存储)
 */
@Tag(name = "文件管理")
@RestController
@RequestMapping("/system/file")
@RequiredArgsConstructor
public class SysFileController {

    private final SysFileService fileService;

    @Operation(summary = "上传文件", description = "multipart/form-data,最大 10MB,扩展名白名单校验;返回带限时下载 URL 的文件信息")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('system:file:add')")
    @RepeatSubmit
    @OperLog(module = "文件管理", description = "上传文件")
    public Result<FileVO> upload(@RequestPart("file") MultipartFile file) {
        return Result.ok(fileService.upload(file));
    }

    @Operation(summary = "文件分页列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:file:list')")
    public Result<PageResult<FileVO>> page(@Valid FileQueryDTO query) {
        return Result.ok(fileService.page(query));
    }

    @Operation(summary = "文件详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:file:query')")
    public Result<FileVO> getDetail(@PathVariable Long id) {
        return Result.ok(fileService.getDetail(id));
    }

    @Operation(summary = "获取限时下载链接", description = "预签名 URL,默认 1 小时有效")
    @GetMapping("/{id}/url")
    @PreAuthorize("hasAuthority('system:file:query')")
    public Result<String> getUrl(@PathVariable Long id) {
        return Result.ok(fileService.presignedUrl(id));
    }

    @Operation(summary = "删除文件", description = "同时删除 MinIO 对象与元数据(逻辑删除)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:file:remove')")
    @OperLog(module = "文件管理", description = "删除文件")
    public Result<Void> delete(@PathVariable Long id) {
        fileService.delete(id);
        return Result.ok();
    }
}
