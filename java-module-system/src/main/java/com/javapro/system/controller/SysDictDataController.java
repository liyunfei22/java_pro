package com.javapro.system.controller;

import com.javapro.common.annotation.OperLog;
import com.javapro.common.annotation.RepeatSubmit;
import com.javapro.common.result.PageResult;
import com.javapro.common.result.Result;
import com.javapro.common.validation.ValidGroup;
import com.javapro.system.entity.SysDictData;
import com.javapro.system.model.dto.DictDataDTO;
import com.javapro.system.model.dto.DictDataQueryDTO;
import com.javapro.system.model.vo.DictDataVO;
import com.javapro.system.service.SysDictDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 字典数据管理接口
 */
@Tag(name = "字典管理-数据")
@RestController
@RequestMapping("/system/dict/data")
@RequiredArgsConstructor
public class SysDictDataController {

    private final SysDictDataService dictDataService;

    @Operation(summary = "字典数据分页列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<PageResult<SysDictData>> page(@Valid DictDataQueryDTO query) {
        return Result.ok(dictDataService.page(query));
    }

    @Operation(summary = "按类型读取字典数据", description = "带 Redis 缓存,业务侧下拉框使用;登录即可访问")
    @GetMapping("/type/{dictType}")
    public Result<List<DictDataVO>> listByType(@PathVariable String dictType) {
        return Result.ok(dictDataService.listByType(dictType));
    }

    @Operation(summary = "字典数据详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:query')")
    public Result<SysDictData> getDetail(@PathVariable Long id) {
        return Result.ok(dictDataService.getDetail(id));
    }

    @Operation(summary = "新增字典数据")
    @PostMapping
    @PreAuthorize("hasAuthority('system:dict:add')")
    @RepeatSubmit
    @OperLog(module = "字典管理", description = "新增字典数据")
    public Result<Long> create(@Validated(ValidGroup.Create.class) @RequestBody DictDataDTO dto) {
        return Result.ok(dictDataService.create(dto));
    }

    @Operation(summary = "编辑字典数据", description = "写操作后自动失效对应缓存")
    @PutMapping
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @RepeatSubmit
    @OperLog(module = "字典管理", description = "编辑字典数据")
    public Result<Void> update(@Validated(ValidGroup.Edit.class) @RequestBody DictDataDTO dto) {
        dictDataService.update(dto);
        return Result.ok();
    }

    @Operation(summary = "删除字典数据")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @OperLog(module = "字典管理", description = "删除字典数据")
    public Result<Void> delete(@PathVariable Long id) {
        dictDataService.delete(id);
        return Result.ok();
    }
}
