package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javapro.common.result.PageResult;
import com.javapro.system.entity.SysOperLog;
import com.javapro.system.mapper.SysOperLogMapper;
import com.javapro.system.model.dto.OperLogQueryDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志服务:异步写入 + 管理端分页查询
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysOperLogService {

    private final SysOperLogMapper operLogMapper;

    /**
     * 异步落库:由 @OperLog 切面调用,走独立线程池,不阻塞业务请求
     */
    @Async("taskExecutor")
    public void saveLog(SysOperLog operLog) {
        try {
            operLogMapper.insert(operLog);
        } catch (Exception e) {
            // 日志落库失败不影响业务,仅记录错误
            log.error("操作日志保存失败: {}", operLog.getRequestUri(), e);
        }
    }

    public PageResult<SysOperLog> page(OperLogQueryDTO query) {
        Page<SysOperLog> page = operLogMapper.selectPage(
                Page.of(query.getPageNum(), query.getPageSize()),
                Wrappers.<SysOperLog>lambdaQuery()
                        .like(StringUtils.hasText(query.getModule()), SysOperLog::getModule, query.getModule())
                        .like(StringUtils.hasText(query.getOperName()), SysOperLog::getOperName, query.getOperName())
                        .eq(query.getStatus() != null, SysOperLog::getStatus, query.getStatus())
                        .orderByDesc(SysOperLog::getId));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    public void delete(Long id) {
        operLogMapper.deleteById(id);
    }

    /** 清空全部日志(物理删除) */
    public void clean() {
        operLogMapper.delete(Wrappers.emptyWrapper());
    }
}
