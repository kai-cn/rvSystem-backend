package com.workplat.message;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * @Descrption: 个人消息设置
 * @Author: zhanghui
 * @Data: 2019/3/21  19:20
 */
@Entity
@Table(name = "sys_message_setting")
public class ApprovalMessageSetting extends BaseEntity {

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 消息模板
     */
    private ApprovalMessageTemplete templete;

    /**
     * 消息提醒方式
     */
    private String requiredType;

    /**
     * 是否发送短信
     */
    private boolean sendRequired;


    /**
     * 最后修改时间
     */
    private Date updateTime;

    @Column(name = "user_id")
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @OneToOne
    @JoinColumn(name = "templete_id")
    public ApprovalMessageTemplete getTemplete() {
        return templete;
    }

    public void setTemplete(ApprovalMessageTemplete templete) {
        this.templete = templete;
    }

    @Column(name = "required_type")
    public String getRequiredType() {
        return requiredType;
    }

    public void setRequiredType(String requiredType) {
        this.requiredType = requiredType;
    }

    @Column(name = "is_required")
    public boolean isSendRequired() {
        return sendRequired;
    }

    public void setSendRequired(boolean sendRequired) {
        this.sendRequired = sendRequired;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @JoinColumn(name = "updateTime")
    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
