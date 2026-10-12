package com.javapro.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件信息响应
 */
@Data
@Schema(description = "文件信息")
public class FileVO {

    @Schema(description = "文件 ID")
    private Long id;

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "文件大小(字节)")
    private Long fileSize;

    @Schema(description = "MIME 类型")
    private String contentType;

    @Schema(description = "上传人")
    private String createBy;

    @Schema(description = "上传时间")
    private LocalDateTime createTime;

    @Schema(description = "预签名下载 URL(仅上传/获取 URL 接口返回,限时有效)")
    private String url;
}
