package com.javapro.common.validation;

/**
 * 参数校验分组:同一 DTO 复用于新增/编辑场景,通过分组区分校验规则
 */
public final class ValidGroup {

    private ValidGroup() {
    }

    /** 新增 */
    public interface Create {
    }

    /** 编辑 */
    public interface Edit {
    }
}
