package com.javapro.system.controller;

import com.javapro.common.annotation.OperLog;
import com.javapro.common.annotation.RepeatSubmit;
import com.javapro.common.result.PageResult;
import com.javapro.common.result.Result;
import com.javapro.common.validation.ValidGroup;
import com.javapro.system.entity.SysDictType;
import com.javapro.system.model.dto.DictTypeDTO;
import com.javapro.system.model.dto.DictTypeQueryDTO;
import com.javapro.system.service.SysDictTypeService;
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

/**
 * 字典类型管理接口
 */
@Tag(name = "字典管理-类型")
@RestController
@RequestMapping("/system/dict/type")
@RequiredArgsConstructor
public class SysDictTypeController {

    private final SysDictTypeService dictTypeService;

    @Operation(summary = "字典类型分页列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<PageResult<SysDictType>> page(@Valid DictTypeQueryDTO query) {
        return Result.ok(dictTypeService.page(query));
    }

    @Operation(summary = "字典类型详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:query')")
    public Result<SysDictType> getDetail(@PathVariable Long id) {
        return Result.ok(dictTypeService.getDetail(id));
    }

    @Operation(summary = "新增字典类型")
    @PostMapping
    @PreAuthorize("hasAuthority('system:dict:add')")
    @RepeatSubmit
    @OperLog(module = "字典管理", description = "新增字典类型")
    public Result<Long> create(@Validated(ValidGroup.Create.class) @RequestBody DictTypeDTO dto) {
        return Result.ok(dictTypeService.create(dto));
    }

    @Operation(summary = "编辑字典类型", description = "类型标识变更会级联更新字典数据并清理缓存")
    @PutMapping
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @RepeatSubmit
    @OperLog(module = "字典管理", description = "编辑字典类型")
    public Result<Void> update(@Validated(ValidGroup.Edit.class) @RequestBody DictTypeDTO dto) {
        dictTypeService.update(dto);
        return Result.ok();
    }

    @Operation(summary = "删除字典类型", description = "存在字典数据时不允许删除")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @OperLog(module = "字典管理", description = "删除字典类型")
    public Result<Void> delete(@PathVariable Long id) {
        dictTypeService.delete(id);
        return Result.ok();
    }
}
