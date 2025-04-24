package com.workplat.sms.service;

import com.plumelog.core.util.LogExceptionStackTrace;
import com.workplat.approval.utils.MacMD5Util;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.sms.util.SMSToolsConfig;
import com.workplat.sms.vo.ResponseModel;
import com.workplat.utils.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @ClassName RhyxSmsService
 * @Description 太仓、城厢镇短信网关（融合云信）
 * @Author 朱孝
 * @Date 2021/1/26 15:09
 * @Version 1.0
 */
@Slf4j
@Component
public class RhyxSmsService {

    private static SMSToolsConfig conf;

    private static final String TC_SMS_BM = "TC.SMS.BM";
    private static final String TC_SMS_ACCESSKEY = "TC.SMS.ACCESSKEY";

    private static final String CXZ_SMS_URL = "CXZ.SMS.URL";
    private static final String CXZ_SMS_BM = "CXZ.SMS.BM";
    private static final String CXZ_SMS_ACCESSKEY = "CXZ.SMS.ACCESSKEY";

    private static final String CJ_SMS_BM = "CJ.SMS.BM";
    private static final String CJ_SMS_ACCESSKEY = "CJ.SMS.ACCESSKEY";

    /**
     * 判断接口是否初始化标志
     */
    private static boolean isInit = false;

    private static void initialize(String tenant){
        conf = new SMSToolsConfig();
        if(Constants.TENANT_TC.equals(tenant)){
            conf.setTelecomIp(CacheProperties.propertiesMap.get(CXZ_SMS_URL));
            conf.setSignName(CacheProperties.propertiesMap.get(TC_SMS_BM));
            conf.setRhyxAccessKey(CacheProperties.propertiesMap.get(TC_SMS_ACCESSKEY));
        }else if(Constants.TENANT_CXZ.equals(tenant)){
            conf.setTelecomIp(CacheProperties.propertiesMap.get(CXZ_SMS_URL));
            conf.setSignName(CacheProperties.propertiesMap.get(CXZ_SMS_BM));
            conf.setRhyxAccessKey(CacheProperties.propertiesMap.get(CXZ_SMS_ACCESSKEY));
        }else if(Constants.TENANT_CJ.equals(tenant)){
            conf.setTelecomIp(CacheProperties.propertiesMap.get(CXZ_SMS_URL));
            conf.setSignName(CacheProperties.propertiesMap.get(CJ_SMS_BM));
            conf.setRhyxAccessKey(CacheProperties.propertiesMap.get(CJ_SMS_ACCESSKEY));
        }
        isInit = true;
    }

    /**
     * 融合云信发送短信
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
        JSONObject json = new JSONObject();
        json.put("cpcode", conf.getSignName());
        //遍历params 用于解析模板
        Iterator<String> iterator = paramJson.keys();
        List<String> valList = new ArrayList<>();
        while (iterator.hasNext()) {
            String key = iterator.next();
            String value = paramJson.getString(key);
            valList.add(value);
        }
        json.put("templetid",templateCode);
        String param = "";
        if (valList.size() == 1){
            param = valList.get(0);
        }else if (valList.size() > 1) {
            param = valList.get(0);
            for (int i = 1; i < valList.size(); i++) {
                param += "," + valList.get(i);
            }
        }
        json.put("msg",param);
        json.put("mobiles", phone);
        json.put("excode", "");
        String md5source = String.format("%s%s%s%s%s%s", json.getString("cpcode"), json.getString("msg"), json.getString("mobiles"),
                json.getString("excode"), json.getString("templetid"), conf.getRhyxAccessKey());
        try {
            // MD5签名，签名字符串为cpcode+ msg+mobiles+excode+templetid+key，其中key为融合云信平台分配的私钥，生成签名后转换为小写字符串。
            json.put("sign", MacMD5Util.makeMD5(new String(md5source.getBytes("UTF-8"), "UTF-8")).toLowerCase());
            String res = HttpClientUtils.post(conf.getTelecomIp(), json.toString(), "UTF-8");
            JSONObject jsonResult = JSONObject.fromObject(res);
            String resultcode = jsonResult.get("resultcode").toString();
            String resultmsg = jsonResult.get("resultmsg").toString();

            responseModel.setResultString(jsonResult.toString());
            if("0".equals(resultcode)){
                responseModel.setSuccess(true);
            }else {
                responseModel.setSuccess(false);
            }
            Map<String,String> msgMap = new HashMap<>();
            msgMap.put("resultcodemsg",resultmsg);
            responseModel.setResultMap(msgMap);
        }catch (Exception e){
            log.error("{}",LogExceptionStackTrace.erroStackTrace(e));
            responseModel.setRequestSuccess(false);
        }
        return responseModel;
    }

}
