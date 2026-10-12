package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javapro.common.constant.RedisKeyConstants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.PageResult;
import com.javapro.system.entity.SysDictData;
import com.javapro.system.entity.SysDictType;
import com.javapro.system.mapper.SysDictDataMapper;
import com.javapro.system.mapper.SysDictTypeMapper;
import com.javapro.system.model.dto.DictTypeDTO;
import com.javapro.system.model.dto.DictTypeQueryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 字典类型管理服务。
 * <p>缓存策略:字典数据按 dictType 维度缓存(见 SysDictDataService),
 * 本服务在字典类型变更/删除时负责主动清理对应缓存。</p>
 */
@Service
@RequiredArgsConstructor
public class SysDictTypeService {

    private final SysDictTypeMapper dictTypeMapper;
    private final SysDictDataMapper dictDataMapper;
    private final CacheManager cacheManager;

    public PageResult<SysDictType> page(DictTypeQueryDTO query) {
        Page<SysDictType> page = dictTypeMapper.selectPage(
                Page.of(query.getPageNum(), query.getPageSize()),
                Wrappers.<SysDictType>lambdaQuery()
                        .like(StringUtils.hasText(query.getDictName()), SysDictType::getDictName, query.getDictName())
                        .like(StringUtils.hasText(query.getDictType()), SysDictType::getDictType, query.getDictType())
                        .eq(StringUtils.hasText(query.getStatus()), SysDictType::getStatus, query.getStatus())
                        .orderByAsc(SysDictType::getId));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    public SysDictType getDetail(Long id) {
        SysDictType type = dictTypeMapper.selectById(id);
        if (type == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "字典类型不存在");
        }
        return type;
    }

    public Long create(DictTypeDTO dto) {
        checkDictTypeUnique(dto.getDictType(), null);
        SysDictType type = new SysDictType();
        BeanUtils.copyProperties(dto, type);
        type.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : "0");
        dictTypeMapper.insert(type);
        return type.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(DictTypeDTO dto) {
        SysDictType exist = getDetail(dto.getId());
        checkDictTypeUnique(dto.getDictType(), dto.getId());
        SysDictType type = new SysDictType();
        BeanUtils.copyProperties(dto, type);
        dictTypeMapper.updateById(type);
        // 类型标识变更:级联更新字典数据的归属,并清理新旧两侧缓存
        if (!exist.getDictType().equals(dto.getDictType())) {
            SysDictData data = new SysDictData();
            data.setDictType(dto.getDictType());
            dictDataMapper.update(data, Wrappers.<SysDictData>lambdaQuery()
                    .eq(SysDictData::getDictType, exist.getDictType()));
            evictDictCache(exist.getDictType());
            evictDictCache(dto.getDictType());
        }
    }

    public void delete(Long id) {
        SysDictType exist = getDetail(id);
        Long dataCount = dictDataMapper.selectCount(
                Wrappers.<SysDictData>lambdaQuery().eq(SysDictData::getDictType, exist.getDictType()));
        if (dataCount != null && dataCount > 0) {
            throw new BusinessException(ErrorCode.DATA_IN_USE, "字典类型下存在数据,不允许删除");
        }
        dictTypeMapper.deleteById(id);
        evictDictCache(exist.getDictType());
    }

    /** 编程式清理字典缓存(写操作后失效对应 key) */
    public void evictDictCache(String dictType) {
        Cache cache = cacheManager.getCache(RedisKeyConstants.DICT_CACHE);
        if (cache != null) {
            cache.evict(dictType);
        }
    }

    private void checkDictTypeUnique(String dictType, Long excludeId) {
        Long count = dictTypeMapper.selectCount(Wrappers.<SysDictType>lambdaQuery()
                .eq(SysDictType::getDictType, dictType)
                .ne(excludeId != null, SysDictType::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.DATA_DUPLICATE, "字典类型标识已存在");
        }
    }

    /** 供字典数据服务复用失效逻辑 */
    public List<SysDictType> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return dictTypeMapper.selectBatchIds(ids);
    }
}
