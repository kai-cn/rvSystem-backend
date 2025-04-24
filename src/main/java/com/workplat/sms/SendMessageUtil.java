package com.workplat.sms;

import com.workplat.approval.base.ApplicationContextFactory;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.exception.BusinessException;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.cache.CacheOrg;
import com.workplat.common.Constants;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.SysMessageConstants;
import com.workplat.message.*;
import com.workplat.security.IPlatAuthenticateService;
import com.workplat.sms.service.ZWFWUtils;
import com.workplat.sms.util.SMSToolsService;
import com.workplat.sms.vo.ResponseModel;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Descrption: 消息发送工具类
 * @Author: zhanghui
 * @Data: 2019/3/7  17:26
 */
@Slf4j
@Component
public class SendMessageUtil {

    private final static String WECHAR_POST_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=ACCESS_TOKEN";

    @Resource
    private ApprovalMessageService approvalMessageService;
    @Resource
    private SMSToolsService smsToolsService;
    @Autowired
    private SMSRecordLogService smsRecordLogService;
    @Autowired
    private SendMessageFilterService sendMessageFilterService;

    //过滤特殊内容-如死亡、亡故 则不发短信
    private static final String[] excludeContent = {"死亡", "亡故"};

    /**
     * 发送消息 (平台内置用户使用，通过rmcUserId 发送)
     *
     * @param templeteCode 调用模板code
     * @param params       调用参数
     * @param receivers    发送用户
     * @return
     */
    public void send(String templeteCode, String params, String[] receivers) {

        ApprovalMessageTemplete templete = approvalMessageService.findApprovalMessageTempleteByCode(templeteCode);

        if (templete == null) {
            throw new BusinessException("未获取到模板消息");
        }

        JSONObject paramJson = new JSONObject();

        try {
            paramJson = JSONObject.fromObject(params);
        } catch (JSONException e) {
            throw new BusinessException("参数转换时发生异常");
        }

        //封装消息体
        ApprovalMessage message = new ApprovalMessage();
        message.setCode(templeteCode);
        message.setParams(params);
        message.setTotalCount(receivers.length);
        approvalMessageService.addMessage(message);

        long sendResult = 0;

        //判断是否需要发送站内信
        if (templete.isSiteRequired()) {
            //循环收件人信息，执行发送操作
            for (String receiver : receivers) {
                SessionModel sessionModel = cacheSessionModel(receiver);
                ApprovalMessageInbox inbox = new ApprovalMessageInbox();
                inbox.setMessage(message);
                inbox.setReceiverId(sessionModel.getId());
                inbox.setReceiverName(sessionModel.getName());
                inbox.setContact(sessionModel.getMobile());
                inbox.setType(SysMessageConstants.MESSAGE_TYPE_SITE);
                inbox.setMsgContent(convertSiteMessage(templete, paramJson, SysMessageConstants.MESSAGE_TYPE_SITE));
                inbox.setMsgTitle(templete.getTitle());
                inbox.setStatus(Constants.COMMONS_SIGN_SUCCESS);
                approvalMessageService.addApprovalMessageInbox(inbox);
                sendResult++;
            }
        }

        //判断是否需要发送短信消息提醒
        if (templete.isSmsRequired()) {
            //循环收件人信息，执行发送操作
            for (String receiver : receivers) {
                SessionModel sessionModel = cacheSessionModel(receiver);
                //判断个人消息设置中是否开启短信发送设置
                boolean isSendSMS = approvalMessageService.isSendMsg(sessionModel.getId(), templete.getId(), SysMessageConstants.MESSAGE_TYPE_SMS);
                if (isSendSMS) {
                    ApprovalMessageInbox inbox = new ApprovalMessageInbox();
                    inbox.setMessage(message);
                    inbox.setReceiverId(sessionModel.getId());
                    inbox.setReceiverName(sessionModel.getName());
                    inbox.setContact(sessionModel.getMobile());
                    inbox.setType(SysMessageConstants.MESSAGE_TYPE_SMS);
                    inbox.setMsgContent(convertSiteMessage(templete, paramJson, SysMessageConstants.MESSAGE_TYPE_SMS));
                    inbox.setMsgTitle(templete.getTitle());
                    approvalMessageService.addApprovalMessageInbox(inbox);

                    //判断所需使用的短信网关
                    String bureauCode = sessionModel.getBureauArea();
                    String tenantId = getTenantId(bureauCode);

                    //执行短信发送
                    boolean result = smsToolsService.sendSMS(inbox.getMsgContent(), sessionModel.getMobile(), tenantId, templeteCode, params).isSuccess();
                    //回调发送状态
                    if (result) {
                        inbox.setStatus(Constants.COMMONS_SIGN_SUCCESS);
                    } else {
                        inbox.setStatus(Constants.COMMONS_SIGN_FAILURE);
                    }
                    //刷新消息表状态信息
                    approvalMessageService.updateApprovalMessageInfo(inbox);
                }
            }
        }
        //判断是否发送小程序消息
        if (templete.isMiniProgramRequird()) {
            for (String receiver : receivers) {
                //执行消息发送
                SessionModel sessionModel = cacheSessionModel(receiver);
                ApprovalMessageInbox inbox = new ApprovalMessageInbox();
                inbox.setMessage(message);
                inbox.setReceiverId(sessionModel.getId());
                inbox.setReceiverName(sessionModel.getName());
                inbox.setContact(sessionModel.getMobile());
                inbox.setType(SysMessageConstants.MESSAGE_TYPE_WECHAT);
                inbox.setMsgContent(convertSiteMessage(templete, paramJson, SysMessageConstants.MESSAGE_TYPE_WECHAT));
                inbox.setMsgTitle(templete.getTitle());
                inbox.setStatus(Constants.COMMONS_SIGN_SUCCESS);
                approvalMessageService.addApprovalMessageInbox(inbox);
            }
        }
        message.setSuccessCount(sendResult);
        approvalMessageService.updateApprvalMessage(message);
    }

    /**
     * 发送短信通过手机号码发送
     * @param templeteCode
     * @param params
     * @param receivers
     * @param tenantId
     */
    public void sendMobile(String templeteCode, String params, List<SysMessageReceiver> receivers, String tenantId) {
        sendMobile(templeteCode, params, receivers, tenantId, "");
    }

    /**
     * 发送短信（通过手机号码发送）
     *
     * @param templeteCode
     * @param params
     * @param receivers
     * @param tenantId
     */
    public void sendMobile(String templeteCode, String params, List<SysMessageReceiver> receivers, String tenantId, String businessId) {
        // 获取模板内容
        ApprovalMessageTemplete templete = approvalMessageService.findApprovalMessageTempleteByCode(templeteCode);
        if (templete == null) {
            throw new BusinessException("未获取到模板消息");
        }
        // 转换参数
        JSONObject paramJson = new JSONObject();
        try {
            paramJson = JSONObject.fromObject(params);
        } catch (JSONException e) {
            throw new BusinessException("参数转换时发生异常");
        }
        // 拼接内容
        String content = convertSiteMessage(templete, paramJson, SysMessageConstants.MESSAGE_TYPE_SMS);
        ResponseModel responseModel = new ResponseModel();

        // 是否支持发送短信 && 是否拦截短信 && 是否出现敏感词
        if (templete.isSmsRequired() && getItemPower(businessId) && filterSMSContent(content)) {
            for (SysMessageReceiver receiver : receivers) {
                // 拦截工作人员是否发送短信
                boolean isSendSMS = true;

                //判断是否需要防止爆破
                if (templete.isPreventBlast()) {
                    //查询最新发送给接受者短信的时间与当前时间的差值
                    Map<String, Object> logParams = new HashMap<>();
                    logParams.put("mobileNumber", receiver.getReceiverMobile());
                    long newestSendTime = smsRecordLogService.getNewestSendTime(logParams);
                    long currentTime = System.currentTimeMillis();
                    //没有配置时间间隔 则默认60
                    if (newestSendTime != 0) {
                        if (templete.getIntervalTime() == null) {
                            if (newestSendTime + (60 * 1000) > currentTime) {
                                return;
                            }
                        } else if (newestSendTime + (Long.parseLong(templete.getIntervalTime()) * 1000) > currentTime) {
                            return;
                        }
                    }
                }
                //判断是否需要限制次数
                if (templete.isLimitTime()) {
                    Map<String, Object> ltParams = new HashMap<>();
                    ltParams.put("mobileNumber", receiver.getReceiverMobile());
                    long sendTimesInday = smsRecordLogService.getSendTimesInday(ltParams);
                    if (templete.getMaxTime() == null) {
                        if (sendTimesInday >= 50) {
                            return;
                        }
                    } else if (Long.parseLong(templete.getMaxTime()) >= 0 && sendTimesInday >= Long.parseLong(templete.getMaxTime())) {
                        return;
                    }
                }

                if (StringUtils.isNotEmpty(receiver.getReceiverId())) {
                    SessionModel sessionModel = cacheSessionModel(receiver.getReceiverId());
                    // 判断是否拦截
                    List<ApprovalMessageTemplete> templeteList = new ArrayList<>();
                    Map<String, String> msgTypeMap = CacheDict.dictMap.get(DictionaryConstants.SYS_MESSAGE_TYPE);
                    for (Map.Entry<String, String> entry : msgTypeMap.entrySet()) {
                        Map<String, Object> paramsTemplete = new HashMap<>(16);
                        paramsTemplete.put("is_delete", false);
                        paramsTemplete.put("sort(createTime)", "asc");
                        paramsTemplete.put("msgType", entry.getKey());
                        List<ApprovalMessageTemplete> result = approvalMessageService.listTempletes(paramsTemplete);
                        templeteList.addAll(result);
                    }
                    for (ApprovalMessageTemplete hasTemplete : templeteList) {
                        if (hasTemplete.getCode().equals(templeteCode)) {
                            isSendSMS = approvalMessageService.isSendMsg(sessionModel.getId(), templete.getId(), SysMessageConstants.MESSAGE_TYPE_SMS);
                            break;
                        }
                    }
                }

                // 转换模板编码
                if (isSendSMS) {
                    // 转换模板编码
                    templeteCode = getTempleteCode(tenantId, templete);
                    responseModel = smsToolsService.sendSMS(content, receiver.getReceiverMobile(), tenantId, templeteCode, params);
                    //判断消息模板配置的是否需要往小程序发送的消息  如果需要往小程序发送消息
                    if (templete.isMiniProgramRequird()) {
                        sendMsgToMiniprogram(receiver.getReceiverMobile(), content, templete);
                    }
                }

                //封装消息体
                ApprovalMessage message = new ApprovalMessage();
                message.setCode(templeteCode);
                message.setParams(params);
                message.setTotalCount(receivers.size());
                approvalMessageService.addMessage(message);

                // 记录日志
                ApprovalMessageInbox inbox = new ApprovalMessageInbox();
                inbox.setReceiverId(receiver.getReceiverId());
                inbox.setReceiverName(receiver.getReceiverName());
                inbox.setContact(receiver.getReceiverMobile());
                inbox.setType(SysMessageConstants.MESSAGE_TYPE_SMS);
                inbox.setMsgContent(convertSiteMessage(templete, paramJson, SysMessageConstants.MESSAGE_TYPE_SMS));
                inbox.setMsgTitle(templete.getTitle());
                inbox.setStatus(responseModel.isSuccess() ? "成功" : "失败");
                inbox.setFailureMsg(responseModel.getErrorMsg());
                inbox.setMessage(message);
                approvalMessageService.addApprovalMessageInbox(inbox);
            }
        }
    }

    /**
     * 发送太e办消息
     *
     * @param receiverMobile
     * @param content
     * @param templete
     */
    private void sendMsgToMiniprogram(String receiverMobile, String content, ApprovalMessageTemplete templete) {
        JSONObject payloadJson = new JSONObject();
        payloadJson.put("title", templete.getTitle());
        payloadJson.put("content", content);
        payloadJson.put("link", "");
        ZWFWUtils.sendMessage("system", "user",
                receiverMobile, "text", "inside",
                payloadJson);
    }


    /**
     * 消息内容转换
     *
     * @param templete
     * @param params
     * @return
     */
    public String convertSiteMessage(ApprovalMessageTemplete templete, JSONObject params, String msgType) {
        String templeteContent = "";
        //目前仅支持站内消息
        if (SysMessageConstants.MESSAGE_TYPE_SITE.equals(msgType)) {
            templeteContent = templete.getSiteTemplete();
        }
        if (SysMessageConstants.MESSAGE_TYPE_SMS.equals(msgType)) {
            templeteContent = templete.getSmsTemplete();
        }
        if (SysMessageConstants.MESSAGE_TYPE_WECHAT.equals(msgType)) {
            templeteContent = templete.getMiniProgramTemplete();
        }
        //遍历params 用于解析模板
        Iterator<String> iterator = params.keys();
        while (iterator.hasNext()) {
            String key = iterator.next();
            String value = params.getString(key);
            templeteContent = templeteContent.replace("#" + key + "#", value);
        }
        return templeteContent;
    }

    /**
     * 缓存用户属性
     *
     * @param ssoid
     */
    public SessionModel cacheSessionModel(String ssoid) {
        IPlatAuthenticateService platAuthenticateService = (IPlatAuthenticateService) ApplicationContextFactory.getApplicationContext().getBean("platAuthenticateServiceImpl");
        SessionModel sessionModel = platAuthenticateService.getPrincipalsBySsoId(ssoid);
        CacheOrg.orgMap.put(sessionModel.getId(), sessionModel);
        sessionModel = CacheOrg.orgMap.get(ssoid);
        return sessionModel;
    }

    /**
     * 根据当前操作人员获取TenantId信息
     *
     * @param bureauCode
     * @return
     */
    public String getTenantId(String bureauCode) {
        String tenantId = Constants.TENANT_TC;
        //判断所需使用的短信网关
        if (Constants.TC_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_TC;
        } else if (Constants.SX_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_SX;
        } else if (Constants.GQ_CENTER_CODE.equals(bureauCode) || Constants.FQ_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_GQ;
        } else if (Constants.LH_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_LH;
        } else if (Constants.HJ_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_HJ;
        } else if (Constants.LD_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_LD;
        } else if (Constants.CXZ_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_CXZ;
        } else if (Constants.LDJD_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_LDJD;
        } else if (Constants.SF_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_SF;
        } else if (Constants.CJ_CENTER_CODE.equals(bureauCode)) {
            tenantId = Constants.TENANT_CJ;
        }
        return tenantId;
    }

    public String getTempleteCode(String tenantId, ApprovalMessageTemplete templete) {
        //判断所需使用的短信网关
        if (Constants.TENANT_CXZ.equals(tenantId)) {
            return templete.getCxzSmsTempleteId();
        } else if (Constants.TENANT_TC.equals(tenantId)) {
            return templete.getSmsTempleteId();
        } else if (Constants.TENANT_LH.equals(tenantId)) {
            return templete.getLhSmsTempleteId();
        } else if (Constants.TENANT_CJ.equals(tenantId)) {
            return templete.getSmsTempleteId();
        }
        return templete.getCode();
    }

    /**
     * 根据事项拦截短信
     *
     * @param businessId
     * @return
     */
    private Boolean getItemPower(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return true;
        }

        Map<String, Object> params = new HashMap<>();
        params.put("ywId", businessId);
        List<SendMessageFilter> sendMessageFilters = sendMessageFilterService.queryForList(params);

        if (!CollectionUtils.isEmpty(sendMessageFilters)) {
            return false;
        }
        return true;
    }

    /**
     * 过滤短信内容，若短信content中发现有敏感词语，则return false
     *
     * @return
     */
    protected boolean filterSMSContent(String content) {
        for (String s : excludeContent) {
            //出现敏感词汇
            if (content.indexOf(s) > -1) {
                return false;
            }
        }
        return true;
    }

}
