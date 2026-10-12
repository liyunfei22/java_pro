package com.javapro.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javapro.system.entity.SysOperLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * SysOperLog Mapper:继承 BaseMapper 即拥有通用 CRUD,复杂查询通过 LambdaQueryWrapper 组装
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {
}
