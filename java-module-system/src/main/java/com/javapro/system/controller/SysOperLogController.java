package com.javapro.system.controller;

import com.javapro.common.annotation.OperLog;
import com.javapro.common.result.PageResult;
import com.javapro.common.result.Result;
import com.javapro.system.entity.SysOperLog;
import com.javapro.system.model.dto.OperLogQueryDTO;
import com.javapro.system.service.SysOperLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志接口
 */
@Tag(name = "操作日志")
@RestController
@RequestMapping("/system/operlog")
@RequiredArgsConstructor
public class SysOperLogController {

    private final SysOperLogService operLogService;

    @Operation(summary = "操作日志分页列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:operlog:list')")
    public Result<PageResult<SysOperLog>> page(@Valid OperLogQueryDTO query) {
        return Result.ok(operLogService.page(query));
    }

    @Operation(summary = "删除单条日志")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:operlog:remove')")
    @OperLog(module = "操作日志", description = "删除日志")
    public Result<Void> delete(@PathVariable Long id) {
        operLogService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "清空全部日志")
    @DeleteMapping("/clean")
    @PreAuthorize("hasAuthority('system:operlog:remove')")
    @OperLog(module = "操作日志", description = "清空日志")
    public Result<Void> clean() {
        operLogService.clean();
        return Result.ok();
    }
}
