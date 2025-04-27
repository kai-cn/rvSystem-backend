package com.workplat.utils;

import com.workplat.cache.CacheProperties;
import net.sf.json.JSONObject;

import java.net.URLEncoder;

public class YsMessageUtil {

    /**
     * 外网短信接口（不动产外网提供）
     */
    private static final String YS_SMS_URL = "YS.SMS.BDC.URL";

    private String url = CacheProperties.propertiesMap.get(YS_SMS_URL);

    public String sendMessage(String mobile,String templateId,JSONObject paramJson){
        //从map中获取发送短信需要的参数
        return sendSms(url, mobile,templateId, paramJson);
    }

    private String sendSms(String url,String mobile,String templateId, JSONObject paramJson) {

        try {
            String param = "phone=" + mobile + "&templateId=" + templateId + "&params=" + URLEncoder.encode(paramJson.toString(), "UTF-8");
//            param = URLEncoder.encode(param,"UTF-8");
            /*Map<String,Object> smsParams = new HashMap<>();
            smsParams.put("phone",mobile);
            smsParams.put("templateId",templateId);
            smsParams.put("params", com.alibaba.fastjson.JSONObject.toJSONString(paramJson));*/
            String queueResult = HttpUtil.sendGet(url,param);
            // 返回值结果
            JSONObject queueJson = JSONObject.fromObject(queueResult);

            // 调用服务是否成功
            if(queueJson.getBoolean("success")){
                return "";
            }else{
                return queueJson.getString("message");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "未发送，编码异常";
        }
    }
}
