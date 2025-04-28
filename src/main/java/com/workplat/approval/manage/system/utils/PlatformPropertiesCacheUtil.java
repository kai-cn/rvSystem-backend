package com.workplat.approval.manage.system.utils;

import com.workplat.approval.base.ApplicationContextFactory;
import com.workplat.approval.entity.PlatformProperties;
import com.workplat.approval.manage.system.PlatformPropertiesService;
import com.workplat.cache.CacheProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Descrption: 平台参数缓存
 * @Author: zhanghui
 * @Data: 2018/2/11  9:15
 */
public class PlatformPropertiesCacheUtil {

    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 缓存
     */
    public static void cache(){

        PlatformPropertiesService platformPropertiesService = (PlatformPropertiesService) ApplicationContextFactory.getApplicationContext().getBean("platformPropertiesServiceImpl");

        Map<String,Object> params = new HashMap<>(16);
        List<PlatformProperties> properties = platformPropertiesService.listProperties(params);

        for (PlatformProperties p : properties){
            CacheProperties.propertiesMap.put(p.getPropertiesName(),p.getPropertiesValue());
        }
//        CacheProperties.propertiesMap.put("TTS.ADDR", "http://10.161.197.135:8089/tts/");
//        CacheProperties.propertiesMap.put("RMC.API", "http://10.161.197.135:8082/rmc/api");
//        CacheProperties.propertiesMap.put("EFORM.DATABASE.URL", "jdbc:oracle:thin:@10.161.197.136:1521:yssp");

//        CacheProperties.propertiesMap.put("TTS.ADDR", "http://10.161.197.135:8089/tts/");
//        CacheProperties.propertiesMap.put("RMC.API", "http://10.161.197.135:8082/rmc/api");
//        CacheProperties.propertiesMap.put("EFORM.DATABASE.URL", "jdbc:oracle:thin:@10.161.197.136:1521:yssp");


    }

    /**
     * 清除缓存
     */
    public static void destory(){
        //清除
        CacheProperties.propertiesMap.clear();

    }
}
