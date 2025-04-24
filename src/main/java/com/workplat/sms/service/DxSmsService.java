package com.workplat.sms.service;

import com.linkage.netmsg.NetMsgclient;
import com.linkage.netmsg.server.ReceiveMsg;
import com.plumelog.core.util.LogExceptionStackTrace;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.sms.util.ReceiveDemo;
import com.workplat.sms.util.SMSToolsConfig;
import com.workplat.sms.vo.ResponseModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @ClassName GqSmsService
 * @Description 港区短信网关（电信）
 * @Author 朱孝
 * @Date 2021/1/26 13:47
 * @Version 1.0
 */
@Slf4j
@Component
public class DxSmsService {
    private static final String GQ_SMS_ECODE = "GQ.SMS.ECODE";
    private static final String GQ_SMS_USERNAME = "GQ.SMS.USERNAME";
    private static final String GQ_SMS_PASSWORD = "GQ.SMS.PASSWORD";
    private static final String GQ_SMS_IP = "GQ.SMS.IP";
    /**
     * 判断接口是否初始化标志
     */
    private static boolean isInit = false;
    private static SMSToolsConfig conf;

    private static void initialize(String tenant){
        conf = new SMSToolsConfig();
        if(Constants.TENANT_GQ.equals(tenant)) {
            conf.setTelecomIp(CacheProperties.propertiesMap.get(GQ_SMS_IP));
            conf.setSpCode(CacheProperties.propertiesMap.get(GQ_SMS_ECODE));
            conf.setUserName(CacheProperties.propertiesMap.get(GQ_SMS_USERNAME));
            conf.setPassword(CacheProperties.propertiesMap.get(GQ_SMS_PASSWORD));
        }
        isInit = true;
    }

    /**
     * 电信短信发送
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
        NetMsgclient client = new NetMsgclient();
        ReceiveMsg receiveMsg = new ReceiveDemo();
        int code = Integer.parseInt(conf.getSpCode());
        ResponseModel responseModel = new ResponseModel();
        try {
            // 登录认证
            client.initParameters(conf.getTelecomIp(), code, conf.getUserName(), conf.getPassword(), receiveMsg);
            boolean isLogin = client.anthenMsg(client);
            if (isLogin) {
                // 发送下行短信
                client.sendMsg(client, 0, phone, "【太仓港经济开发区政务服务管理】" + content, 1);
                responseModel.setSuccess(true);
            }
            client.closeConn();
            return responseModel;
        } catch (IOException e) {
            log.error("{}",LogExceptionStackTrace.erroStackTrace(e));
            responseModel.setRequestSuccess(false);
            return responseModel;
        }
    }
}
