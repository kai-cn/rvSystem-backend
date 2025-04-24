package com.workplat.message;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * @Descrption: 短信发送日志
 * @Author: zhanghui
 * @Data: 2019/3/25  12:57
 */
@Entity
@Table(name = "sys_sms_log")
public class SmsRecordLog extends BaseEntity{

    /**
     * 发送时间
     */
    private Date sendTime;

    /**
     * 手机号
     */
    private String mobileNumber;

    /**
     * 消息内容
     */
    private String smsContent;

    /**
     * 消息发送状态
     */
    private String status;

    /**
     * 错误消息内容
     */
    private String errContent;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "sendTime")
    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }

    @Column(name = "mobile_number")
    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    @Column(name = "sms_content")
    public String getSmsContent() {
        return smsContent;
    }

    public void setSmsContent(String smsContent) {
        this.smsContent = smsContent;
    }

    @Column(name = "status")
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Column(name = "error_content")
    public String getErrContent() {
        return errContent;
    }

    public void setErrContent(String errContent) {
        this.errContent = errContent;
    }
}
