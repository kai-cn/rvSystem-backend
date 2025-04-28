package com.workplat.approval.listener;

import com.workplat.approval.base.SpringContextHolder;
import com.workplat.approval.manage.system.impl.DictUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 数据字典缓存监听器
 */
@Component
public class DictionaryCacheListener implements ApplicationListener<ApplicationReadyEvent> {

    protected Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        logger.info("-开始缓存数据字典信息-");
        long start = System.currentTimeMillis();
        try {
            DictUtils dc = SpringContextHolder.getBean(DictUtils.class);
            dc.cacheDictionaryRedis();
        } catch (Exception e) {
            logger.error("缓存数据字典信息失败", e);
        }
        long end = System.currentTimeMillis();
        logger.info("-缓存结束,用时毫秒:" + (end - start));
    }
}
