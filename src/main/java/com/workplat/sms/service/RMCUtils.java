package com.workplat.sms.service;

import com.workplat.cache.CacheProperties;
import com.workplat.common.SendRequestUtil;

/**
 * @author 陆燚恺
 * @ClassName com.workplat.utils
 * @Description RMC调用地址工具类
 * @Date 2020/5/26 9:11 上午
 * @Version 1.0.0
 **/
public class RMCUtils {

    /**
     * 系统参数授权地址
     */
    private static final String RMC_ADDR = CacheProperties.propertiesMap.get("RMC.API");

    /**
     * 根据手机号获取用户信息
     * @param mobile
     * @return
     */
    public static String userInfoByMobile(String mobile){
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/user/findByMobile");
        authenteAddr.append("?mobile=" + mobile);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

}
