package com.javapro.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 防重复提交注解:基于 Redisson 分布式锁实现,标注在写接口上
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RepeatSubmit {

    /** 锁定间隔(秒),间隔内重复提交将被拒绝 */
    int interval() default 3;

    /** 拒绝时提示语 */
    String message() default "请勿重复提交,请稍后再试";
}
