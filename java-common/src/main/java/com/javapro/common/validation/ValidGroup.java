package com.javapro.common.validation;

import jakarta.validation.groups.Default;

/**
 * 参数校验分组:同一 DTO 复用于新增/编辑场景,通过分组区分校验规则。
 * <p>用法:DTO 字段上 {@code @NotNull(groups = ValidGroup.Edit.class)},
 * Controller 上 {@code @Validated(ValidGroup.Edit.class)}。</p>
 * <p><b>必须继承 jakarta.validation.groups.Default</b>:分组校验只检查指定组的约束,
 * 未写 groups 的约束属于 Default 组,若分组接口不继承 Default,这些约束会被整体跳过
 * (例如 roleName 上的 @NotBlank 在 Create 分组下失效)。继承后:
 * 校验 Create/Edit 组 = 该组自身约束 + 全部 Default 组约束。</p>
 */
public final class ValidGroup {

    private ValidGroup() {
    }

    /** 新增 */
    public interface Create extends Default {
    }

    /** 编辑 */
    public interface Edit extends Default {
    }
}
