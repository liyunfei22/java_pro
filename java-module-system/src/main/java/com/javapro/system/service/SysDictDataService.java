package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javapro.common.constant.Constants;
import com.javapro.common.constant.RedisKeyConstants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.PageResult;
import com.javapro.system.entity.SysDictData;
import com.javapro.system.mapper.SysDictDataMapper;
import com.javapro.system.model.dto.DictDataDTO;
import com.javapro.system.model.dto.DictDataQueryDTO;
import com.javapro.system.model.vo.DictDataVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 字典数据服务:管理端 CRUD + 业务侧带缓存读取。
 * <p>@Cacheable 演示注解式缓存:首次查询落 Redis,写操作由 SysDictTypeService.evictDictCache 失效。</p>
 */
@Service
@RequiredArgsConstructor
public class SysDictDataService {

    private final SysDictDataMapper dictDataMapper;
    private final SysDictTypeService dictTypeService;

    public PageResult<SysDictData> page(DictDataQueryDTO query) {
        Page<SysDictData> page = dictDataMapper.selectPage(
                Page.of(query.getPageNum(), query.getPageSize()),
                Wrappers.<SysDictData>lambdaQuery()
                        .eq(StringUtils.hasText(query.getDictType()), SysDictData::getDictType, query.getDictType())
                        .like(StringUtils.hasText(query.getDictLabel()), SysDictData::getDictLabel, query.getDictLabel())
                        .eq(StringUtils.hasText(query.getStatus()), SysDictData::getStatus, query.getStatus())
                        .orderByAsc(SysDictData::getDictType).orderByAsc(SysDictData::getOrderNum));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    /**
     * 按类型读取启用的字典数据(带缓存,业务侧下拉框高频调用)。
     * 空列表同样会被缓存,防御缓存穿透。
     */
    @Cacheable(cacheNames = RedisKeyConstants.DICT_CACHE, key = "#dictType")
    public List<DictDataVO> listByType(String dictType) {
        return dictDataMapper.selectList(Wrappers.<SysDictData>lambdaQuery()
                        .eq(SysDictData::getDictType, dictType)
                        .eq(SysDictData::getStatus, Constants.STATUS_NORMAL)
                        .orderByAsc(SysDictData::getOrderNum))
                .stream()
                .map(data -> {
                    DictDataVO vo = new DictDataVO();
                    BeanUtils.copyProperties(data, vo);
                    return vo;
                })
                .toList();
    }

    public SysDictData getDetail(Long id) {
        SysDictData data = dictDataMapper.selectById(id);
        if (data == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "字典数据不存在");
        }
        return data;
    }

    public Long create(DictDataDTO dto) {
        SysDictData data = new SysDictData();
        BeanUtils.copyProperties(dto, data);
        data.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : Constants.STATUS_NORMAL);
        dictDataMapper.insert(data);
        dictTypeService.evictDictCache(dto.getDictType());
        return data.getId();
    }

    public void update(DictDataDTO dto) {
        SysDictData exist = getDetail(dto.getId());
        SysDictData data = new SysDictData();
        BeanUtils.copyProperties(dto, data);
        dictDataMapper.updateById(data);
        dictTypeService.evictDictCache(exist.getDictType());
        if (!exist.getDictType().equals(dto.getDictType())) {
            dictTypeService.evictDictCache(dto.getDictType());
        }
    }

    public void delete(Long id) {
        SysDictData exist = getDetail(id);
        dictDataMapper.deleteById(id);
        dictTypeService.evictDictCache(exist.getDictType());
    }
}
