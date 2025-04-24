package com.workplat.approval.base;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * 容器启动时拦截applicationContext对象
 * @author 张辉     E-mail:zhanghui@workplat.com
 * @package net.risesoft.util
 * @className ApplicationContextFactory
 * @date Feb 19, 2013 1:01:47 PM
 * @version v1.0
 * @description:
 */
public class ApplicationContextFactory implements ApplicationContextAware{
	private static final Logger log = LoggerFactory.getLogger(ApplicationContextFactory.class);

	/*
	 * 用静态变量去声明applicationContext,方便在任意地方获取bean
	 */
	private static ApplicationContext applicationContext;

	@Override
	public void setApplicationContext(ApplicationContext context)
			throws BeansException {
		ApplicationContextFactory.applicationContext=context;
		log.info("System achieve applicationContext.");
	}

	/*
	 * 取得存在静态变量中的applicationContext
	 */
	public static ApplicationContext getApplicationContext() {
		checkApplicationContext();
		return applicationContext;
	}

	public static Object getBean(String beanName){
		checkApplicationContext();
		return applicationContext.getBean(beanName);
	}

	private static void checkApplicationContext(){
		if(applicationContext == null){
			throw new IllegalStateException("applicationContext未注入,请在applicationContext.xml中定义SpringContextHolder");
		}
	}

}
