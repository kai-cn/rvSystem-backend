package com.workplat.base;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * @Desc 自定义Logger工具，记录审计日志
 * @ClassName Logger
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/10/24 9:49
 * @Version 1.0
 */
@Target({METHOD, TYPE})
@Retention(RUNTIME)
public @interface Logger {

    @AliasFor("operation")
    String value() default "";

    /**
     * 操作信息，字符串模板，支持变量
     *
     * @return
     */
    @AliasFor("value")
    String operation() default "";

    /**
     * 操作所属模块
     *
     * @return
     */
    String module() default "";

}
