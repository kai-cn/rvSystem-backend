package com.workplat.imall.utils;

import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.vo.manage.AuditAgencyBaseVO;
import com.workplat.message.SysMessageReceiver;
import com.workplat.sms.SendMessageUtil;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

@Component
@Slf4j
public class MessageUtil {

    Logger logger = LoggerFactory.getLogger(MessageUtil.class);

    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Autowired
    SendMessageUtil sendMessageUtil;
    @Autowired
    SmsToolYs smsToolYs;

    /**
     * 机构审核通过是发送信息
     * @param auditAgencyBaseVO
     */
    public void agencyApprovalMessage(AuditAgencyBaseVO auditAgencyBaseVO){
        try{
            //玉山项目发送消息
            switch (CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION")){
                case "ys" :
                    String appId = CacheProperties.propertiesMap.get("YS.ZJCS.APPID");
                    String appKey = CacheProperties.propertiesMap.get("YS.ZJCS.APPKEY");
                    smsToolYs.sendSingleSms(generateAuditMessage(auditAgencyBaseVO,"",""),auditAgencyBaseVO.getLinkManPhone(),appId,appKey);
                    break;
                default:
                    SysMessageReceiver receiver = SysMessageReceiver.builder().receiverMobile(auditAgencyBaseVO.getLinkManPhone()).receiverName(auditAgencyBaseVO.getLinkManName()).build();
                    List<SysMessageReceiver> receivers = new ArrayList<>();
                    receivers.add(receiver);
                    JSONObject smsJson = new JSONObject();
                    smsJson.put("agencyName",auditAgencyBaseVO.getName());
                    smsJson.put("result", AuditEnum.AUDIT_PASS.getName());
                    sendMessageUtil.sendMobile("1012",smsJson.toString(), receivers, Constants.TENANT_TC);
                    // todo 并且给部门下的工作人员发送消息
            }
        }catch (Exception e){
            logger.error(e.getMessage());
        }
    }

    /**
     * 机构发布项目后向审核人员发送短信
     */
    public void approvalMessage(ProjectPublic projectPublic){
        String appId = CacheProperties.propertiesMap.get("YS.ZJCS.APPID");
        String appKey = CacheProperties.propertiesMap.get("YS.ZJCS.APPKEY");
        String message = auditInvitationMessage(projectPublic);
        String phoneNum = CacheProperties.propertiesMap.get("IMALL.MANAGER.PHONENUMBER");
        String phoneNums[] = phoneNum.split(",");
        for(int i = 0;i < phoneNums.length; i++){
            smsToolYs.sendSingleSms(message,phoneNums[i],appId,appKey);
        }
    }

    /**
     * 机构审核失败是发送信息
     * @param auditAgencyBaseVO
     */
    public void agencyFailMessage(AuditAgencyBaseVO auditAgencyBaseVO,String failReason){
        try{
            switch (CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION")){
                case "ys" :
                    String appId = CacheProperties.propertiesMap.get("YS.ZJCS.APPID");
                    String appKey = CacheProperties.propertiesMap.get("YS.ZJCS.APPKEY");
                    smsToolYs.sendSingleSms(generateAuditMessage(auditAgencyBaseVO,"",failReason),auditAgencyBaseVO.getLinkManPhone(),appId,appKey);
                    break;
                default:
                    SysMessageReceiver receiver = SysMessageReceiver.builder().receiverMobile(auditAgencyBaseVO.getLinkManPhone()).receiverName(auditAgencyBaseVO.getLinkManName()).build();
                    List<SysMessageReceiver> receivers = new ArrayList<>();
                    receivers.add(receiver);
                    JSONObject smsJson = new JSONObject();
                    smsJson.put("agencyName",auditAgencyBaseVO.getName());
                    smsJson.put("result",AuditEnum.AUDIT_FAIL.getName());
                    smsJson.put("failReason",failReason);
                    sendMessageUtil.sendMobile("1014",smsJson.toString(), receivers, Constants.TENANT_TC);
            }
        }catch (Exception e){
            logger.error(e.getMessage());
        }

    }

    /**
     * 资质审核通过是发送信息
     * @param auditAgencyBaseVO
     */
    public void qualificationApprovalMessage(AuditAgencyBaseVO auditAgencyBaseVO,String qualificationName){
        try{
            switch (CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION")){
                case "ys" :
                    String appId = CacheProperties.propertiesMap.get("YS.ZJCS.APPID");
                    String appKey = CacheProperties.propertiesMap.get("YS.ZJCS.APPKEY");
                    smsToolYs.sendSingleSms(generateAuditMessage(auditAgencyBaseVO,qualificationName,""),auditAgencyBaseVO.getLinkManPhone(),appId,appKey);
                    break;
                default:
                    SysMessageReceiver receiver = SysMessageReceiver.builder().receiverMobile(auditAgencyBaseVO.getLinkManPhone()).receiverName(auditAgencyBaseVO.getLinkManName()).build();
                    List<SysMessageReceiver> receivers = new ArrayList<>();
                    receivers.add(receiver);
                    JSONObject smsJson = new JSONObject();
                    smsJson.put("qualificationName",qualificationName);
                    smsJson.put("result",AuditEnum.AUDIT_PASS.getName());
                    sendMessageUtil.sendMobile("1013",smsJson.toString(), receivers, Constants.TENANT_TC);
            }
        }catch (Exception e){
            logger.error(e.getMessage());
        }
    }

    /**
     * 资质审核失败是发送信息
     * @param auditAgencyBaseVO
     */
    public void qualificationFailMessage(AuditAgencyBaseVO auditAgencyBaseVO,String qualificationName,String failReason){
        try{
            switch (CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION")){
                case "ys" :
                    String appId = CacheProperties.propertiesMap.get("YS.ZJCS.APPID");
                    String appKey = CacheProperties.propertiesMap.get("YS.ZJCS.APPKEY");
                    smsToolYs.sendSingleSms(generateAuditMessage(auditAgencyBaseVO,qualificationName,failReason),auditAgencyBaseVO.getLinkManPhone(),appId,appKey);
                    break;
                default:
                    SysMessageReceiver receiver = SysMessageReceiver.builder().receiverMobile(auditAgencyBaseVO.getLinkManPhone()).receiverName(auditAgencyBaseVO.getLinkManName()).build();
                    List<SysMessageReceiver> receivers = new ArrayList<>();
                    receivers.add(receiver);
                    JSONObject smsJson = new JSONObject();
                    smsJson.put("qualificationName",qualificationName);
                    smsJson.put("result",AuditEnum.AUDIT_FAIL.getName());
                    smsJson.put("failReason",failReason);
                    sendMessageUtil.sendMobile("1015",smsJson.toString(), receivers, Constants.TENANT_TC);
            }
        }catch (Exception e){
            logger.error(e.getMessage());
        }
    }

    /**
     * 生成机构审核短信
     * @param auditAgencyBaseVO
     * @param qualificationName
     * @param failReason
     * @return
     */
    private String generateAuditMessage(AuditAgencyBaseVO auditAgencyBaseVO,String qualificationName,String failReason){
        StringBuilder sb = new StringBuilder();
        sb.append(auditAgencyBaseVO.getName());
        sb.append(",您好,您的机构");
        //如果传入了资质，则拼接资质短信
        if(StringUtils.isNotBlank(qualificationName)){
            sb.append("资质：").append(qualificationName).append(" ");
        }
        //如果传入
        if(StringUtils.isNotBlank(failReason)){
            sb.append(AuditEnum.AUDIT_FAIL.getName()).append("。失败原因：").append(failReason);
        }else {
            sb.append(AuditEnum.AUDIT_PASS.getName());
        }
        return sb.toString();
    }

    /**
     * 根据报名时间给业主发送消息
     * @param projectPublic
     */
    public void sendMessageToEntrust(ProjectPublic projectPublic){
        try{
            Date deadlineDate = TimeUtil.timeCalculationDate(projectPublic);
            Timer timer = new Timer();
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    //业主信息
                    AgencyRegisterBase agencyRegisterBase = projectPublic.getAgencyRegisterBase();
                    SysMessageReceiver receiver = SysMessageReceiver.builder().receiverMobile(projectPublic.getAgencyRegisterBase().getMobilePhone()).receiverName(agencyRegisterBase.getContactName()).build();
                    List<SysMessageReceiver> receivers = new ArrayList<>();
                    receivers.add(receiver);
                    JSONObject smsJson = new JSONObject();
                    smsJson.put("entrustName",agencyRegisterBase.getUnitName());
                    smsJson.put("projectName", projectPublic.getProjectName());
                    smsJson.put("releaseTime", simpleDateFormat.format(projectPublic.getCreateDate()));
                    sendMessageUtil.sendMobile("1020",smsJson.toString(), receivers, Constants.TENANT_TC);
                }
            },deadlineDate);
        }catch (Exception e){
            logger.error(e.getMessage());
        }

    }

    /**
     * 给机构发送短信
     * @param agencyBase
     */
    public void sendMessageToAgency(AgencyBase agencyBase, ProjectPublic projectPublic){
        try{
            switch (CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION")){
                case "ys":
                    String appId = CacheProperties.propertiesMap.get("YS.ZJCS.APPID");
                    String appKey = CacheProperties.propertiesMap.get("YS.ZJCS.APPKEY");
                    smsToolYs.sendSingleSms(generateInviteMessage(projectPublic),agencyBase.getLinkManPhone(),appId,appKey);
                    break;
                default:
                    SysMessageReceiver receiver = SysMessageReceiver.builder().receiverMobile(agencyBase.getLinkManPhone()).receiverName(agencyBase.getLinkManName()).build();
                    List<SysMessageReceiver> receivers = new ArrayList<>();
                    receivers.add(receiver);
                    JSONObject smsJson = new JSONObject();
                    smsJson.put("agencyName",agencyBase.getName());
                    smsJson.put("entrustName",projectPublic.getAgencyRegisterBase().getUnitName());
                    smsJson.put("projectName",projectPublic.getProjectName());
                    smsJson.put("time",simpleDateFormat.format(new Date()));
                    sendMessageUtil.sendMobile("1019",smsJson.toString(), receivers, Constants.TENANT_TC);
            }
        }catch (Exception e){
            logger.error(e.getMessage());
        }
    }

    /**
     * 给中选机构发送短信
     * @param agencyBase
     */
    public void sendSelectedMessageToAgency(AgencyBase agencyBase,ProjectPublic projectPublic){
        try{
            switch (CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION")){
                case "ys":
                    String appId = CacheProperties.propertiesMap.get("YS.ZJCS.APPID");
                    String appKey = CacheProperties.propertiesMap.get("YS.ZJCS.APPKEY");
                    smsToolYs.sendSingleSms(generateSelectedMessage(projectPublic),agencyBase.getLinkManPhone(),appId,appKey);
                    break;
                default:
                    SysMessageReceiver receiver = SysMessageReceiver.builder().receiverMobile(agencyBase.getLinkManPhone()).receiverName(agencyBase.getLinkManName()).build();
                    List<SysMessageReceiver> receivers = new ArrayList<>();
                    receivers.add(receiver);
                    JSONObject smsJson = new JSONObject();
                    smsJson.put("projectName",projectPublic.getProjectName());
                    sendMessageUtil.sendMobile("1030",smsJson.toString(), receivers, Constants.TENANT_TC);
            }
        }catch (Exception e){
            logger.error(e.getMessage());
        }
    }


    /**
     * 生成项目邀请短信
     * @param projectPublic
     * @return
     */
    private String generateInviteMessage(ProjectPublic projectPublic){
        StringBuilder sb = new StringBuilder();
        sb.append(projectPublic.getAgencyRegisterBase().getUnitName()).append("委托方发布了一个");
        sb.append(projectPublic.getProjectName()).append("项目需求，");
        sb.append("符合资质的可在http://zjcs.zgys.gov.cn登陆你的中介账号进行报名参加。");
        return sb.toString();
    }


    private String generateSelectedMessage(ProjectPublic projectPublic){
        StringBuilder sb = new StringBuilder();
        sb.append("您好，您已中选").append(projectPublic.getProjectName());
        sb.append("项目的委托，请及时和委托方联系，可在http://zjcs.zgys.gov.cn登陆你的中介账号进行查看。");
        return sb.toString();
    }

    /**
     * 生成审核邀请短信
     */
    private String auditInvitationMessage(ProjectPublic projectPublic){
        StringBuilder sb = new StringBuilder();
        sb.append("审核人员您好，委托方").append(projectPublic.getAgencyRegisterBase().getUnitName()).append("发布了一个新的项目:");
        sb.append(projectPublic.getProjectName()).append("，项目编号:").append(projectPublic.getPurchaseNumber());
        sb.append("，请您前往http://zjcs.zgys.gov.cn 登陆您的账号进行审核。");
        return sb.toString();
    }
}
