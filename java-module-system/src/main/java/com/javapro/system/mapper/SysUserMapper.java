package com.javapro.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javapro.system.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * SysUser Mapper:继承 BaseMapper 即拥有通用 CRUD,复杂查询通过 LambdaQueryWrapper 组装
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
