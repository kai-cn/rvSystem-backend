package com.workplat.message;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2019/3/6  16:36
 */
@Entity
@Table(name = "sys_message_templete")
public class ApprovalMessageTemplete extends BaseEntity{

    /**
     * 模板编号
     */
    private String code;

    /**
     * 标题
     */
    private String title;

    /**
     * 创建时间
     */
    private Date createTime = new Date();

    /**
     * 是否删除
     */
    private boolean delete = false;

    /**
     * 消息类型-字典
     */
    private String msgType;

    /**
     * 消息指向类型（内对消息、对外消息）
     */
    private String forward;

    /**
     * 站内消息模板
     */
    private String siteTemplete;

    /**
     * 短信消息
     */
    private String smsTemplete;

    /**
     *  小程序消息
     */
    private String miniProgramTemplete;

    /**
     * 小程序模板id
     */
    private String miniProgramTempleteId;

    /**
     * 是否发送站内信息
     */
    private boolean siteRequired;

    /**
     * 是否发送短信消息
     */
    private boolean smsRequired;

    /**
     * 是否发送小程序消息
     */
    private boolean miniProgramRequird = false;

    /**
     * 太仓短信网关的模板编号
     */
    private String smsTempleteId;

    /**
     * 城厢镇短信网关的模板编号
     */
    private String cxzSmsTempleteId;

    /**
     * 浏河短信网关的模板编号
     */
    private String lhSmsTempleteId;

    /**
     * 是否限制次数（针对一个号码每天发送次数的上线）
     */
    private boolean isLimitTime = false;
    /**
     * 每天最多的发送次数
     */
    private String maxTime;
    /**
     * 是否开启防止短信爆破的功能
     */
    private boolean isPreventBlast = false;
    /**
     * 短信之间的发送间隔
     */
    private String intervalTime;

    @Column(name = "code")
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Column(name = "title")
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "createTime")
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Column(name = "is_delete")
    public boolean isDelete() {
        return delete;
    }

    public void setDelete(boolean delete) {
        this.delete = delete;
    }

    @Column(name = "site_templete",length = 1000)
    public String getSiteTemplete() {
        return siteTemplete;
    }

    public void setSiteTemplete(String siteTemplete) {
        this.siteTemplete = siteTemplete;
    }

    @Column(name = "sms_templete",length = 1000)
    public String getSmsTemplete() {
        return smsTemplete;
    }

    public void setSmsTemplete(String smsTemplete) {
        this.smsTemplete = smsTemplete;
    }

    @Column(name = "is_site_required")
    public boolean isSiteRequired() {
        return siteRequired;
    }

    public void setSiteRequired(boolean siteRequired) {
        this.siteRequired = siteRequired;
    }

    @Column(name = "is_sms_required")
    public boolean isSmsRequired() {
        return smsRequired;
    }

    public void setSmsRequired(boolean smsRequired) {
        this.smsRequired = smsRequired;
    }

    @Column(name = "message_type")
    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    @Column(name = "forward_type")
    public String getForward() {
        return forward;
    }

    public void setForward(String forward) {
        this.forward = forward;
    }

    @Column(name = "mini_program_templete")
    public String getMiniProgramTemplete() {
        return miniProgramTemplete;
    }

    public void setMiniProgramTemplete(String miniProgramTemplete) {
        this.miniProgramTemplete = miniProgramTemplete;
    }

    @Column(name = "is_miniprogrem_required",columnDefinition = "INT default 0")
    public boolean isMiniProgramRequird() {
        return miniProgramRequird;
    }

    public void setMiniProgramRequird(boolean miniProgramRequird) {
        this.miniProgramRequird = miniProgramRequird;
    }

    @Column(name = "mini_program_templete_id")
    public String getMiniProgramTempleteId() {
        return miniProgramTempleteId;
    }

    public void setMiniProgramTempleteId(String miniProgramTempleteId) {
        this.miniProgramTempleteId = miniProgramTempleteId;
    }

    @Column(name = "sms_templete_id")
    public String getSmsTempleteId() {
        return smsTempleteId;
    }

    public void setSmsTempleteId(String smsTempleteId) {
        this.smsTempleteId = smsTempleteId;
    }

    @Column(name = "cxz_sms_templete_id")
    public String getCxzSmsTempleteId() {
        return cxzSmsTempleteId;
    }

    public void setCxzSmsTempleteId(String cxzSmsTempleteId) {
        this.cxzSmsTempleteId = cxzSmsTempleteId;
    }

    @Column(name = "lh_sms_templete_id")
    public String getLhSmsTempleteId() {
        return lhSmsTempleteId;
    }

    public void setLhSmsTempleteId(String lhSmsTempleteId) {
        this.lhSmsTempleteId = lhSmsTempleteId;
    }

    @Column(name = "is_limittime",columnDefinition = "INT default 0")
    public boolean isLimitTime() {
        return isLimitTime;
    }

    public void setLimitTime(boolean limitTime) {
        isLimitTime = limitTime;
    }

    @Column(name = "max_time")
    public String getMaxTime() {
        return maxTime;
    }

    public void setMaxTime(String maxTime) {
        this.maxTime = maxTime;
    }

    @Column(name = "is_preventblast",columnDefinition = "INT default 0")
    public boolean isPreventBlast() {
        return isPreventBlast;
    }

    public void setPreventBlast(boolean preventBlast) {
        isPreventBlast = preventBlast;
    }

    @Column(name = "inberval_time")
    public String getIntervalTime() {
        return intervalTime;
    }

    public void setIntervalTime(String intervalTime) {
        this.intervalTime = intervalTime;
    }
}
