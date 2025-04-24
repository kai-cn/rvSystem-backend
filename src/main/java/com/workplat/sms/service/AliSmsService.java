package com.workplat.sms.service;

import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.plumelog.core.util.LogExceptionStackTrace;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.sms.util.SMSToolsConfig;
import com.workplat.sms.vo.ResponseModel;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.LinkedHashMap;

/**
 * @ClassName AliSmsService
 * @Description 浏河短信网关（阿里云短信）
 * @Author 朱孝
 * @Date 2021/1/26 14:24
 * @Version 1.0
 */
@Slf4j
@Component
public class AliSmsService {
    private static final String LH_SMS_USERNAME = "LH.SMS.ACCESSKEYID";
    private static final String LH_SMS_PASSWORD = "LH.SMS.ACCESSSECRET";
    private static final String LH_SMS_REGIONID = "LH.SMS.REGIONID";
    private static final String LH_SMS_SIGNNAME = "LH.SMS.NEWSIGNNAME";
    /**
     * 判断接口是否初始化标志
     */
    private static boolean isInit = false;
    private static SMSToolsConfig conf;

    private static void initialize(String tenant){
        conf = new SMSToolsConfig();
        if(Constants.TENANT_LH.equals(tenant)){
            conf.setUserName(CacheProperties.propertiesMap.get(LH_SMS_USERNAME));
            conf.setPassword(CacheProperties.propertiesMap.get(LH_SMS_PASSWORD));
            conf.setRegionId(CacheProperties.propertiesMap.get(LH_SMS_REGIONID));
            conf.setSignName(CacheProperties.propertiesMap.get(LH_SMS_SIGNNAME));
        }
        isInit = true;
    }

    /**
     * 阿里云短信发送
     * @param tenant
     * @param phone
     * @param params
     * @param templateCode
     * @return
     */
    public ResponseModel sendMsg(String tenant,String phone, String params,String templateCode) {
        //初始化
        initialize(tenant);
        if(!isInit){
            throw new RuntimeException("短信接口未进行初始化操作");
        }
        ResponseModel responseModel = new ResponseModel();
        JSONObject paramJson = new JSONObject();
        try {
            paramJson = JSONObject.fromObject(params);
        } catch (JSONException e) {
            log.error("{}",LogExceptionStackTrace.erroStackTrace(e));
        }
        DefaultProfile profile = DefaultProfile.getProfile(conf.getRegionId(), conf.getUserName(), conf.getPassword());
        IAcsClient client = new DefaultAcsClient(profile);
        CommonRequest request = new CommonRequest();
        request.setSysMethod(MethodType.POST);
        request.setSysDomain("dysmsapi.aliyuncs.com");
        // API 的版本号，格式为 YYYY-MM-DD。取值范围：2017-05-25
        request.setSysVersion("2017-05-25");
        request.setSysAction("SendSms");
        request.putQueryParameter("RegionId", conf.getRegionId());
        request.putQueryParameter("PhoneNumbers", phone);
        request.putQueryParameter("SignName", conf.getSignName());
        //遍历params，每个变量不能超过20个字符
        com.alibaba.fastjson.JSONObject paramsResult = new com.alibaba.fastjson.JSONObject(new LinkedHashMap());
        Iterator<String> iterator = paramJson.keys();
        while (iterator.hasNext()) {
            String key = iterator.next();
            if (paramJson.getString(key).length() > 20){
                paramJson.put(key,paramJson.getString(key).substring(0,18) + "..") ;
            }
            String value = paramJson.getString(key);
            paramsResult.put(key.replace("mobile","phone"),value);
        }
        request.putQueryParameter("TemplateCode", templateCode);
        request.putQueryParameter("TemplateParam", paramsResult.toJSONString());
        try {
            CommonResponse response = client.getCommonResponse(request);
            responseModel.setSuccess(true);
        } catch (Exception e) {
            log.error("{}",LogExceptionStackTrace.erroStackTrace(e));
            responseModel.setRequestSuccess(false);
        }
        return responseModel;
    }

}
