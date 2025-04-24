package com.workplat.message.vo;

import com.workplat.message.ApprovalMessageTemplete;

import java.util.Date;

/**
 * @Desc
 * @ClassName ApprovalMessageSettingVO
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/4/29 16:11
 * @Version 1.0
 */
public class ApprovalMessageSettingVO {

    /**
     * 主键
     */
    private String id;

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

    /**
     * 自定义-用户ID
     */
    private String userId;

    /**
     * 自定义-用户名称
     */
    private String userName;

    /**
     * 自定义-用户DN
     */
    private String userDN;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ApprovalMessageTemplete getTemplete() {
        return templete;
    }

    public void setTemplete(ApprovalMessageTemplete templete) {
        this.templete = templete;
    }

    public String getRequiredType() {
        return requiredType;
    }

    public void setRequiredType(String requiredType) {
        this.requiredType = requiredType;
    }

    public boolean isSendRequired() {
        return sendRequired;
    }

    public void setSendRequired(boolean sendRequired) {
        this.sendRequired = sendRequired;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserDN() {
        return userDN;
    }

    public void setUserDN(String userDN) {
        this.userDN = userDN;
    }
}
