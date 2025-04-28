package com.workplat.approval.manage.system.utils;

import com.workplat.approval.base.ApplicationContextFactory;
import com.workplat.approval.entity.Bureau;
import com.workplat.approval.manage.system.BureauService;
import com.workplat.cache.CacheOrg;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Descrption: 部门信息缓存
 * @Author: zhanghui
 * @Data: 2018/2/7  16:26
 */
public class BureauCacheUtil {

    protected static Logger logger = LoggerFactory.getLogger(BureauCacheUtil.class);

    public static void cache() {

        BureauService bureauService = (BureauService) ApplicationContextFactory.getApplicationContext().getBean("bureauServiceImpl");

        Map<String,Object> params = new HashMap<>(16);
        params.put("disabled",false);

        List<Bureau> bureauList = bureauService.listBureau(params);
        for (Bureau bureau : bureauList){
            CacheOrg.bureauMap.put(bureau.getId(),bureau.getBureauShortName());
            CacheOrg.bureauFullNameMap.put(bureau.getId(),bureau.getBureauName());
            CacheOrg.bureauArea.put(bureau.getId(),bureau.getParentId());
        }
    }
}
