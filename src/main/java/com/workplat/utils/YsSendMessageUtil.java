package com.workplat.utils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.business.register.utils.OperatorCacheUtil;
import com.workplat.approval.exception.BusinessException;
import com.workplat.common.Constants;
import com.workplat.common.SysMessageConstants;
import com.workplat.message.*;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.*;

/**
 * @Descrption: 消息发送工具类
 * @Author: zhanghui
 * @Data: 2019/3/7  17:26
 */
@Component
public class YsSendMessageUtil {

    @Resource
    private ApprovalMessageService approvalMessageService;

    /**
     * 发送消息 (平台内置用户使用，通过rmcUserId 发送)
     * @param templeteCode 调用模板code
     * @param params 调用参数
     * @param receivers 发送用户
     * @return
     */
    public void send(String templeteCode,String params,String[] receivers){

        ApprovalMessageTemplete templete = approvalMessageService.findApprovalMessageTempleteByCode(templeteCode);

        if(templete == null){
            throw new BusinessException("未获取到模板消息");
        }

        JSONObject paramJson = new JSONObject();

        try{
            paramJson = JSONObject.fromObject(params);
        }catch (JSONException e){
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
        if(templete.isSiteRequired()){
            //循环收件人信息，执行发送操作
            for(String receiver : receivers){
                SessionModel sessionModel = OperatorCacheUtil.loadSessionModel(receiver);
                ApprovalMessageInbox inbox = new ApprovalMessageInbox();
                inbox.setMessage(message);
                inbox.setReceiverId(sessionModel.getId());
                inbox.setReceiverName(sessionModel.getName());
                inbox.setContact(sessionModel.getMobile());
                inbox.setType(SysMessageConstants.MESSAGE_TYPE_SITE);
                inbox.setMsgContent(convertSiteMessage(templete,paramJson,SysMessageConstants.MESSAGE_TYPE_SITE));
                inbox.setMsgTitle(templete.getTitle());
                inbox.setStatus(Constants.COMMONS_SIGN_SUCCESS);
                approvalMessageService.addApprovalMessageInbox(inbox);
                sendResult++;
            }
        }

        //判断是否需要发送短信消息提醒
        if(templete.isSmsRequired()){
            //循环收件人信息，执行发送操作
            for (String receiver : receivers){
                SessionModel sessionModel = OperatorCacheUtil.loadSessionModel(receiver);
                //判断个人消息设置中是否开启短信发送设置
                boolean isSendSMS = approvalMessageService.isSendMsg(sessionModel.getId(),templete.getId(),SysMessageConstants.MESSAGE_TYPE_SMS);
                if(isSendSMS){
                    ApprovalMessageInbox inbox = new ApprovalMessageInbox();
                    inbox.setMessage(message);
                    inbox.setReceiverId(sessionModel.getId());
                    inbox.setReceiverName(sessionModel.getName());
                    inbox.setContact(sessionModel.getMobile());
                    inbox.setType(SysMessageConstants.MESSAGE_TYPE_SMS);
                    inbox.setMsgContent(convertSiteMessage(templete,paramJson,SysMessageConstants.MESSAGE_TYPE_SMS));
                    inbox.setMsgTitle(templete.getTitle());
                    approvalMessageService.addApprovalMessageInbox(inbox);

                    //另开线程，执行短信发送
                    ThreadFactory smsThreadFactory = new ThreadFactoryBuilder().setNameFormat("SendSMS").build();
                    ExecutorService singleThreadPool = new ThreadPoolExecutor(1,1,0L, TimeUnit.MILLISECONDS,new LinkedBlockingQueue<Runnable>(1024),smsThreadFactory,new ThreadPoolExecutor.AbortPolicy());
                    singleThreadPool.execute(()->{
                        YsMessageUtil ysMessageUtil = new YsMessageUtil();
                        String result = ysMessageUtil.sendMessage(sessionModel.getMobile(),templeteCode,JSONObject.fromObject(params));
                        //回调发送状态
                        if (result.equals("")) {
                            inbox.setStatus(Constants.COMMONS_SIGN_SUCCESS);
                        } else {
                            inbox.setStatus(Constants.COMMONS_SIGN_FAILURE);
                            inbox.setFailureMsg(result);
                        }
                        //刷新消息表状态信息
                        approvalMessageService.updateApprovalMessageInfo(inbox);
                    });

                }
            }
        }

        message.setSuccessCount(sendResult);
        approvalMessageService.updateApprvalMessage(message);

    }

    /**
     * 发送短信（通过手机号码发送）
     * @param templeteCode
     * @param params
     * @param receivers
     * @param tenantId
     */
    public void sendMobile(String templeteCode, String params, List<SysMessageReceiver> receivers, String tenantId) {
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
        message.setTotalCount(receivers.size());
        approvalMessageService.addMessage(message);
        if (templete.isSmsRequired()) {
            for (SysMessageReceiver receiver : receivers) {
                ApprovalMessageInbox inbox = new ApprovalMessageInbox();
                inbox.setMessage(message);
                inbox.setReceiverId(receiver.getReceiverId());
                inbox.setReceiverName(receiver.getReceiverName());
                inbox.setContact(receiver.getReceiverMobile());
                inbox.setType(SysMessageConstants.MESSAGE_TYPE_SMS);
                inbox.setMsgContent(convertSiteMessage(templete, paramJson, SysMessageConstants.MESSAGE_TYPE_SMS));
                inbox.setMsgTitle(templete.getTitle());
                approvalMessageService.addApprovalMessageInbox(inbox);
                //另开线程，执行短信发送
                ThreadFactory smsThreadFactory = new ThreadFactoryBuilder().setNameFormat("SendSMS").build();
                ExecutorService singleThreadPool = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(1024), smsThreadFactory, new ThreadPoolExecutor.AbortPolicy());

                singleThreadPool.execute(() -> {
                            //执行短信发送
                            YsMessageUtil ysMessageUtil = new YsMessageUtil();
                            String result = ysMessageUtil.sendMessage(receiver.getReceiverMobile(),templeteCode,JSONObject.fromObject(params));
                            //回调发送状态
                            if (result.equals("")) {
                                inbox.setStatus(Constants.COMMONS_SIGN_SUCCESS);
                            } else {
                                inbox.setStatus(Constants.COMMONS_SIGN_FAILURE);
                                inbox.setFailureMsg(result);
                            }
                            //刷新消息表状态信息
                            approvalMessageService.updateApprovalMessageInfo(inbox);
                        }
                );
            }
        }

    }

    /**
     * 发送短信（通过手机号码发送）（不通过消息中心）
     * @param templeteCode
     * @param mobile
     * @param jsonParams
     */
    public void sendMobileQueue(String templeteCode,String mobile, JSONObject jsonParams) {
        //另开线程，执行短信发送
        ThreadFactory smsThreadFactory = new ThreadFactoryBuilder().setNameFormat("SendSMS").build();
        ExecutorService singleThreadPool = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(1024), smsThreadFactory, new ThreadPoolExecutor.AbortPolicy());
        singleThreadPool.execute(() -> {
            //执行短信发送
            YsMessageUtil ysMessageUtil = new YsMessageUtil();
            String result = ysMessageUtil.sendMessage(mobile,templeteCode,jsonParams);
        });
    }


    /**
     * 消息内容转换
     * @param templete
     * @param params
     * @param msgType
     * @return
     */
    public String convertSiteMessage(ApprovalMessageTemplete templete,JSONObject params,String msgType){

        String templeteContent = "";

        //目前仅支持站内消息
        if(SysMessageConstants.MESSAGE_TYPE_SITE.equals(msgType)){
            templeteContent = templete.getSiteTemplete();
        }

        if(SysMessageConstants.MESSAGE_TYPE_SMS.equals(msgType)){
            templeteContent = templete.getSmsTemplete();
        }


        //遍历params 用于解析模板
        Iterator<String> iterator = params.keys();

        while (iterator.hasNext()){
            String key = iterator.next();
            String value = params.getString(key);
            templeteContent = templeteContent.replace("#" + key + "#", value);
        }

        return templeteContent;
    }



}
