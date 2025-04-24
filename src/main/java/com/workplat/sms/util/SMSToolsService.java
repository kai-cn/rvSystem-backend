package com.workplat.sms.util;

import com.google.gson.Gson;
import com.workplat.common.Constants;
import com.workplat.message.SMSRecordLogService;
import com.workplat.message.SmsRecordLog;
import com.workplat.sms.resulthandler.factory.MessageResultFactory;
import com.workplat.sms.service.*;
import com.workplat.sms.vo.ResponseModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @Descrption: 联通短信工具接口
 * @Author: zhanghui
 * @Data: 2018/5/7  11:26
 */
@Component
@Slf4j
public class SMSToolsService {

    @Resource
    private DxSmsService dxSmsService;
    @Resource
    private YdSmsService ydSmsService;
    @Resource
    private AliSmsService aliSmsService;
    @Resource
    private RhyxSmsService rhyxSmsService;
    @Resource
    private LtSmsService ltSmsService;
    @Resource
    private SMSRecordLogService smsRecordLogService;

    @Autowired
    private MessageResultFactory messageResultFactory;

    /**
     * 发送短信
     *
     * @param content
     * @param phone
     * @param tenant  租户标志
     */
    public ResponseModel sendSMS(String content, String phone, String tenant, String templeteCode, String params) {
        ResponseModel sendResult = null;
        if (Constants.TENANT_GQ.equals(tenant)) {
            // 电信网关（港区和浮桥）
            sendResult = dxSmsService.sendMsg(tenant, phone, content);

        } else if (Constants.TENANT_HJ.equals(tenant) || Constants.TENANT_LD.equals(tenant)) {
            // 移动网关（璜泾镇、陆渡街道）
            sendResult = ydSmsService.sendMsg(tenant, phone, content);
            if (sendResult.isSuccess() == false) {
                sendResult = messageResultFactory.getByGateWay("yd").getMessageResult(sendResult);
            }
        } else if (Constants.TENANT_LH.equals(tenant)) {
            // 阿里网关（浏河镇）
            sendResult = aliSmsService.sendMsg(tenant, phone, params, templeteCode);
        } else if (Constants.TENANT_TC.equals(tenant) || Constants.TENANT_CXZ.equals(tenant) || Constants.TENANT_CJ.equals(tenant)) {
            // 融合云信网关（太仓、城厢镇、昌江）
            sendResult = rhyxSmsService.sendMsg(tenant, phone, params, templeteCode);
            if (sendResult.isSuccess() == false) {
                sendResult = messageResultFactory.getByGateWay("rhyx").getMessageResult(sendResult);
            }
        } else if (Constants.TENANT_SX.equals(tenant)) {
            // 联通网关（沙溪）
            sendResult = ltSmsService.sendMsg(tenant, phone, content);
            if (sendResult.isSuccess() == false) {
                sendResult = messageResultFactory.getByGateWay("lt").getMessageResult(sendResult);
            }
        } else {
            // 未开通短信网关（双凤、娄东街道）
        }
        //短信日志记录
        saveSmsLog(content, phone, sendResult);
        return sendResult;
    }

    private void saveSmsLog(String msgContent, String phone, ResponseModel sendResult) {
        SmsRecordLog smsLog = new SmsRecordLog();
        smsLog.setSendTime(new Date());
        smsLog.setSmsContent(msgContent);
        smsLog.setMobileNumber(phone);
        smsLog.setStatus(sendResult.isSuccess() + "");
        if (!sendResult.isSuccess()) {
            smsLog.setErrContent(sendResult + "");
            log.error("短信发送失败！内容：{}", new Gson().toJson(smsLog));
        }
        smsRecordLogService.saveLog(smsLog);
    }
}
