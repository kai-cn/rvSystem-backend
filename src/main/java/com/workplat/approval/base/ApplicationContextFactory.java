package com.workplat.approval.base;

import org.springframework.context.ApplicationContext;

/**
 * 容器启动时拦截applicationContext对象
 * @author 张辉     E-mail:zhanghui@workplat.com
 * @package net.risesoft.util
 * @className ApplicationContextFactory
 * @date Feb 19, 2013 1:01:47 PM
 * @version v1.0
 * @description:
 * 获取ApplicationContext的工厂类
 */

public class ApplicationContextFactory {

    /**
     * 获取ApplicationContext
     */
    public static ApplicationContext getApplicationContext() {
        return SpringContextHolder.getApplicationContext();
    }

    /**
     * 从静态变量applicationContext中取得Bean, 自动转型为所赋值对象的类型
     */
    @SuppressWarnings("unchecked")
    public static <T> T getBean(String name) {
        return SpringContextHolder.getBean(name);
    }

    /**
     * 从静态变量applicationContext中取得Bean, 自动转型为所赋值对象的类型
     */
    public static <T> T getBean(Class<T> requiredType) {
        return SpringContextHolder.getBean(requiredType);
    }
}
