package com.workplat.sms.service;

import com.alibaba.fastjson.JSON;
import com.plumelog.core.util.LogExceptionStackTrace;
import com.workplat.approval.utils.MacMD5Util;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.message.vo.SubmitVo;
import com.workplat.sms.util.SMSToolsConfig;
import com.workplat.sms.vo.ResponseModel;
import com.workplat.utils.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.util.Base64;

/**
 * @ClassName YdSmsService
 * @Description 璜泾镇、陆渡街道（移动）
 * @Author 朱孝
 * @Date 2021/1/26 14:11
 * @Version 1.0
 */
@Slf4j
@Component
public class YdSmsService {

    /**
     * 璜泾
     */
    private static final String HJ_SMS_USERNAME = "HJ.SMS.USERNAME";
    private static final String HJ_SMS_PASSWORD = "HJ.SMS.PASSWORD";
    private static final String HJ_SMS_URL = "HJ.SMS.URL";
    private static final String HJ_SMS_SIGNNAME = "HJ.SMS.ECNAME";
    private static final String HJ_SMS_BM = "HJ.SMS.BM";

    /**
     * 陆渡
     */
    private static final String LD_SMS_USERNAME = "LD.SMS.USERNAME";
    private static final String LD_SMS_PASSWORD = "LD.SMS.PASSWORD";
    private static final String LD_SMS_URL = "LD.SMS.URL";
    private static final String LD_SMS_SIGNNAME = "LD.SMS.ECNAME";
    private static final String LD_SMS_BM = "LD.SMS.BM";

    private static SMSToolsConfig conf;

    /**
     * 判断接口是否初始化标志
     */
    private static boolean isInit = false;

    private static void initialize(String tenant){
        conf = new SMSToolsConfig();
        if(Constants.TENANT_HJ.equals(tenant)){
            conf.setTelecomIp(CacheProperties.propertiesMap.get(HJ_SMS_URL));
            conf.setUserName(CacheProperties.propertiesMap.get(HJ_SMS_USERNAME));
            conf.setPassword(CacheProperties.propertiesMap.get(HJ_SMS_PASSWORD));
            conf.setSignName(CacheProperties.propertiesMap.get(HJ_SMS_SIGNNAME));
            conf.setSpCode(CacheProperties.propertiesMap.get(HJ_SMS_BM));
        }
        else if(Constants.TENANT_LD.equals(tenant)){
            conf.setTelecomIp(CacheProperties.propertiesMap.get(LD_SMS_URL));
            conf.setUserName(CacheProperties.propertiesMap.get(LD_SMS_USERNAME));
            conf.setPassword(CacheProperties.propertiesMap.get(LD_SMS_PASSWORD));
            conf.setSignName(CacheProperties.propertiesMap.get(LD_SMS_SIGNNAME));
            conf.setSpCode(CacheProperties.propertiesMap.get(LD_SMS_BM));
        }
        isInit = true;
    }

    /**
     * 移动短信发送
     * @param tenant
     * @param phone
     * @param content
     * @return
     */
    public ResponseModel sendMsg(String tenant,String phone,String content) {
        //初始化
        initialize(tenant);
        if(!isInit){
            throw new RuntimeException("短信接口未进行初始化操作");
        }
        StringBuffer stringBuffer = new StringBuffer();
        SubmitVo submit = new SubmitVo();
        submit.setEcName(conf.getSignName());
        submit.setApId(conf.getUserName());
        submit.setSecretKey(conf.getPassword());
        submit.setMobiles(phone);
        submit.setContent(content);
        submit.setSign(conf.getSpCode());
        submit.setAddSerial("");
        stringBuffer.append(submit.getEcName());
        stringBuffer.append(submit.getApId());
        stringBuffer.append(submit.getSecretKey());
        stringBuffer.append(submit.getMobiles());
        stringBuffer.append(submit.getContent());
        stringBuffer.append(submit.getSign());
        stringBuffer.append(submit.getAddSerial());
        String sel = MacMD5Util.md5(stringBuffer.toString());
        submit.setMac(sel);
        String param = JSON.toJSONString(submit);
        String encode = null;
        try {
            encode = Base64.getEncoder().encodeToString(param.getBytes("UTF-8"));
        } catch (UnsupportedEncodingException e) {
            log.error("{}",LogExceptionStackTrace.erroStackTrace(e));
        }
        String discounts = HttpUtil.sendPost(conf.getTelecomIp(), encode, "application/json;charset=UTF-8");
        com.alibaba.fastjson.JSONObject discountsJSON = com.alibaba.fastjson.JSONObject.parseObject(discounts);
        ResponseModel responseModel = new ResponseModel();
        responseModel.setResultString(discountsJSON.toJSONString());
        if (discountsJSON.getBoolean("success")) {
            responseModel.setSuccess(true);
        } else {
            responseModel.setRequestSuccess(false);
        }
        return responseModel;
    }
}
