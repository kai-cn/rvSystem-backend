package com.workplat.approval.plat.api;

import com.workplat.approval.plat.utils.YsSmsTool;
import com.workplat.cache.CacheProperties;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/plat/message")
public class YsSmsApi {

    @Autowired
    private YsSmsTool ysSmsTool;

    @PostMapping(value = "/sendSingleSms",produces = "application/json; charset=utf-8")
    public GenericResult sendSingleSms(@RequestBody Map<String,String> params){
        String message = params.get("message");
        String phoneNum = params.get("phoneNum");
        String appId = CacheProperties.propertiesMap.get("YS.ZX.APPID");
        String appKey = CacheProperties.propertiesMap.get("YS.ZX.APPKEY");

        ysSmsTool.sendSingleSms(message,phoneNum,appId,appKey);
        return SuccessResult.create();
    }
}
