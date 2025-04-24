package com.workplat.sms.service;

import com.plumelog.core.util.LogExceptionStackTrace;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.sms.util.MyX509TrustManager;
import com.workplat.sms.util.SMSToolsConfig;
import com.workplat.sms.util.SmsConfig;
import com.workplat.sms.vo.MsgSendHttpModel;
import com.workplat.sms.vo.ResponseModel;
import com.workplat.utils.DateTimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Date;

/**
 * @ClassName LtSmsService
 * @Description 沙溪短信网关（联通）
 * @Author 朱孝
 * @Date 2021/1/26 16:42
 * @Version 1.0
 */
@Service
@Slf4j
public class LtSmsService {

    /**
     * 判断接口是否初始化标志
     */
    private static boolean isInit = false;

    private static SMSToolsConfig conf;

    private static final String SX_SMS_ECODE = "SX.SMS.ECODE";
    private static final String SX_SMS_USERNAME = "SX.SMS.USERNAME";
    private static final String SX_SMS_PASSWORD = "SX.SMS.PASSWORD";

    private static final String POST_WAY = "https";
    private static final String POST_URL = "https://api.ums86.com:9600/sms/Api/Send.do";

    private static void initialize(String tenant){
        conf = new SMSToolsConfig();
        if(Constants.TENANT_SX.equals(tenant)){
            conf.setSpCode(CacheProperties.propertiesMap.get(SX_SMS_ECODE));
            conf.setUserName(CacheProperties.propertiesMap.get(SX_SMS_USERNAME));
            conf.setPassword(CacheProperties.propertiesMap.get(SX_SMS_PASSWORD));
        }
        conf.setPostWay(POST_WAY);
        conf.setPostUrl(POST_URL);
        isInit = true;
    }

    @Resource
    public SmsConfig config;

    @SuppressWarnings("rawtypes")
    public ResponseModel sendMsg(String tenant,String phone, String content) {
        //初始化
        initialize(tenant);
        if(!isInit){
            throw new RuntimeException("短信接口未进行初始化操作");
        }
        MsgSendHttpModel model = new MsgSendHttpModel();
        model.setSpCode(conf.getSpCode());
        model.setLoginName(conf.getUserName());
        model.setPassword(conf.getPassword());
        //定时任务
        model.setScheduleTime("");
        model.setF("1");
        model.setMessageContent(content);
        model.setUserNumber(phone);
        model.setSerialNumber(DateTimeUtils.format(new Date(),DateTimeUtils.YYYYMMDDHHMMSSSSSSSS_NOTCHAR_EN));
        String result = "";
        String sendUrl = config.getMsgSendUrl();
        HttpsURLConnection connection = null;
        OutputStreamWriter out = null;
        BufferedReader ins = null;
        try {
            SSLSocketFactory ssf = MyX509TrustManager.getSSFactory();
            URL url = new URL(sendUrl);
            connection = (HttpsURLConnection) url.openConnection();
            connection.setSSLSocketFactory(ssf);
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setUseCaches(false);
            connection.setRequestMethod("POST");
            StringBuffer postString = new StringBuffer();
            Class c = (Class) model.getClass();
            Field[] fields = c.getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                String fieldValue = "" + field.get(model);
                if (postString.length() == 0) {
                    postString.append(fieldName + "=" + fieldValue);
                } else {
                    postString.append("&" + fieldName + "=" + fieldValue);
                }
            }
            connection.setRequestProperty("accept", "*/*");
            connection.setRequestProperty("connection", "Keep-Alive");
            connection.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            out = new OutputStreamWriter(connection.getOutputStream(), "GBK");
            out.write(postString.toString());
            out.flush();
            ins = new BufferedReader(new InputStreamReader(connection.getInputStream(), "GBK"));
            String line = "";
            while ((line = ins.readLine()) != null) {
                result += line;
            }
            return formateResult(result);
        } catch (Exception e) {
            log.error("{}",LogExceptionStackTrace.erroStackTrace(e));
            ResponseModel responseModel = new ResponseModel();
            responseModel.setRequestSuccess(false);
            return responseModel;
        } finally {
            try {
                if (ins != null) {
                    ins.close();
                }
                if (out != null) {
                    out.close();
                }
                if (connection != null) {
                    connection.disconnect();
                }
            } catch (IOException e) {
                log.error("{}",LogExceptionStackTrace.erroStackTrace(e));
            }
        }
    }

    private ResponseModel formateResult(String result) {
        ResponseModel responseModel = new ResponseModel();
        responseModel.setRequestSuccess(false);
        String[] resultArray = result.split("&");
        for (String resultString : resultArray) {
            int i = resultString.indexOf("=");
            if (i > 0) {
                String key = resultString.substring(0, i);
                String value = resultString.substring(i + 1, resultString.length());
                if ("result".equals(key) && "0".equals(value)) {
                    responseModel.setSuccess(true);
                }
                responseModel.getResultMap().put(key, value);
            }
        }
        return responseModel;
    }
}
