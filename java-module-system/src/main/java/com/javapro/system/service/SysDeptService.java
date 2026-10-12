package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.javapro.common.constant.Constants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.system.entity.SysDept;
import com.javapro.system.entity.SysUser;
import com.javapro.system.mapper.SysDeptMapper;
import com.javapro.system.mapper.SysUserMapper;
import com.javapro.system.model.dto.DeptDTO;
import com.javapro.system.model.vo.DeptTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门管理服务(树形)
 */
@Service
@RequiredArgsConstructor
public class SysDeptService {

    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;

    public List<DeptTreeVO> tree() {
        List<SysDept> all = deptMapper.selectList(
                Wrappers.<SysDept>lambdaQuery().orderByAsc(SysDept::getParentId).orderByAsc(SysDept::getOrderNum));
        List<DeptTreeVO> vos = all.stream().map(dept -> {
            DeptTreeVO vo = new DeptTreeVO();
            BeanUtils.copyProperties(dept, vo);
            return vo;
        }).toList();
        Map<Long, List<DeptTreeVO>> childrenMap = vos.stream()
                .filter(vo -> vo.getParentId() != null && vo.getParentId() != 0L)
                .collect(Collectors.groupingBy(DeptTreeVO::getParentId));
        vos.forEach(vo -> vo.setChildren(childrenMap.getOrDefault(vo.getId(), List.of())));
        return vos.stream()
                .filter(vo -> vo.getParentId() == null || vo.getParentId() == 0L)
                .sorted(Comparator.comparing(DeptTreeVO::getOrderNum, Comparator.nullsLast(Integer::compareTo)))
                .toList();
    }

    public SysDept getDetail(Long id) {
        return requireDept(id);
    }

    public Long create(DeptDTO dto) {
        checkParent(dto.getParentId());
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(dto, dept);
        dept.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : Constants.STATUS_NORMAL);
        deptMapper.insert(dept);
        return dept.getId();
    }

    public void update(DeptDTO dto) {
        requireDept(dto.getId());
        if (dto.getParentId().equals(dto.getId())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "上级部门不能选择自己");
        }
        checkParent(dto.getParentId());
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(dto, dept);
        deptMapper.updateById(dept);
    }

    public void delete(Long id) {
        requireDept(id);
        Long childCount = deptMapper.selectCount(
                Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BusinessException(ErrorCode.DATA_IN_USE, "存在下级部门,不允许删除");
        }
        Long userCount = userMapper.selectCount(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDeptId, id));
        if (userCount != null && userCount > 0) {
            throw new BusinessException(ErrorCode.DATA_IN_USE, "部门下存在用户,不允许删除");
        }
        deptMapper.deleteById(id);
    }

    private SysDept requireDept(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "部门不存在");
        }
        return dept;
    }

    private void checkParent(Long parentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        requireDept(parentId);
    }
}
