package com.workplat.approval.listener;

import com.workplat.approval.manage.system.utils.BureauCacheUtil;
import com.workplat.approval.manage.system.utils.PlatformPropertiesCacheUtil;
import com.workplat.approval.manage.system.utils.WorkCalendarUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 门户缓存监听器
 */
@Component
public class PortalCacheListener implements ApplicationListener<ApplicationReadyEvent> {

    protected Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        logger.info("-开始缓存工作日历、委办局、系统参数信息");
        long start = System.currentTimeMillis();
        try {
            WorkCalendarUtil.cache();
            logger.info("缓存工作日信息成功");

            BureauCacheUtil.cache();
            logger.info("缓存委办局信息成功");

            PlatformPropertiesCacheUtil.cache();
            logger.info("缓存系统参数信息成功");
        } catch (Exception e) {
            logger.error("缓存失败", e);
        }
        long end = System.currentTimeMillis();
        logger.info("-缓存结束,用时毫秒:" + (end - start));
    }
}
