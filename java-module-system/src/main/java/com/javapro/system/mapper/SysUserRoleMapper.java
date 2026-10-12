package com.javapro.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javapro.system.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * SysUserRole Mapper:继承 BaseMapper 即拥有通用 CRUD,复杂查询通过 LambdaQueryWrapper 组装
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
}
