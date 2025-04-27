package com.workplat.approval.business.register.utils;

import com.workplat.approval.base.ApplicationContextFactory;
import com.workplat.approval.base.SessionModel;
import com.workplat.cache.CacheOrg;
import com.workplat.security.IPlatAuthenticateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author chenk
 * @Discription:
 * @date 2018/5/19.
 */
public class OperatorCacheUtil {

    protected static Logger logger = LoggerFactory.getLogger(OperatorCacheUtil.class);

    /**
     * 缓存用户属性
     * @param ssoid
     */
    public static void cacheOrg(String ssoid){
        try {
            SessionModel sessionModel;
            IPlatAuthenticateService platAuthenticateService = (IPlatAuthenticateService) ApplicationContextFactory.getApplicationContext().getBean("platAuthenticateServiceImpl");
            sessionModel = platAuthenticateService.getPrincipalsBySsoId(ssoid);
            CacheOrg.orgMap.put(sessionModel.getId(), sessionModel);
        } catch (Exception ignore) {
        }
    }


    public static SessionModel loadSessionModel(String operaterId){
        SessionModel sessionModel;
        if(!CacheOrg.orgMap.containsKey(operaterId)){
            cacheOrg(operaterId);
        }
        sessionModel = CacheOrg.orgMap.get(operaterId);
        return sessionModel;
    }
}
