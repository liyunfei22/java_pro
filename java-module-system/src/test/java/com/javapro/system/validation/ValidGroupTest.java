package com.javapro.system.validation;

import com.javapro.common.validation.ValidGroup;
import com.javapro.system.model.dto.RoleDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证分组机制的行为:分组校验时 Default 组(未写 groups 的约束)是否仍然生效。
 * <p>分组接口若不继承 jakarta.validation.groups.Default,指定分组后
 * Default 组约束会被整体跳过 —— 这是分组校验最经典的坑,本测试用于防回归。</p>
 */
class ValidGroupTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("Create 分组:roleName 的 Default 组约束(@NotBlank)必须仍然生效")
    void createGroupStillValidatesDefaultConstraints() {
        RoleDTO dto = new RoleDTO();
        dto.setRoleKey("auditor");
        // roleName 故意留空:@NotBlank 未写 groups,属于 Default 组

        Set<ConstraintViolation<RoleDTO>> violations = validator.validate(dto, ValidGroup.Create.class);

        assertFalse(violations.isEmpty(),
                "Create 分组校验应同时校验 Default 组约束,roleName 为空必须被拦截");
    }

    @Test
    @DisplayName("Create 分组:id 不必填(编辑专用约束不应影响新增)")
    void createGroupDoesNotRequireId() {
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("角色");
        dto.setRoleKey("auditor");

        Set<ConstraintViolation<RoleDTO>> violations = validator.validate(dto, ValidGroup.Create.class);

        assertTrue(violations.stream().noneMatch(v -> "id".equals(v.getPropertyPath().toString())),
                "id 的 @NotNull(groups=Edit) 不应在 Create 分组下生效");
    }

    @Test
    @DisplayName("Edit 分组:id 必填")
    void editGroupRequiresId() {
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("角色");
        dto.setRoleKey("auditor");

        Set<ConstraintViolation<RoleDTO>> violations = validator.validate(dto, ValidGroup.Edit.class);

        assertTrue(violations.stream().anyMatch(v -> "id".equals(v.getPropertyPath().toString())),
                "Edit 分组下 id 必须校验非空");
    }
}
