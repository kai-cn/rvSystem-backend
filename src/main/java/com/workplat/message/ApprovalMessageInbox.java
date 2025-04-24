package com.workplat.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * @author chenk
 * @Discription:
 * @date 2019/2/19.
 */
@Entity
@Table(name = "sys_message_inbox")
public class ApprovalMessageInbox extends BaseEntity {

    /**
     * 消息表
     */
    private ApprovalMessage message;

    /**
     * 接收人ID
     */
    private String receiverId;

    /**
     * 接收人姓名
     */
    private String receiverName;

    /**
     * 消息类型
     */
    private String type;

    /**
     * 标题
     */
    private String msgTitle;

    /**
     * 消息内容
     */
    private String msgContent;

    /**
     * 联系方式
     */
    private String contact;

    /**
     * 发送状态
     */
    private String status;

    /**
     * 失败原因
     */
    private String failureMsg;

    /**
     * 是否已读
     */
    private boolean read = false;

    /**
     * 是否提醒
     */
    private boolean remind = false;

    /**
     * 阅读时间
     */
    private Date readTime;

    /**
     * 是否删除
     */
    private boolean delete = false;

    /**
     * 删除时间
     */
    private Date deleteTime;
    /**
     * 实体创建时间
     */
    private Date createTime = new Date();

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "sys_msg_id")
    public ApprovalMessage getMessage() {
        return message;
    }

    public void setMessage(ApprovalMessage message) {
        this.message = message;
    }

    @Column(name = "receiver_id")
    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    @Column(name = "receiver_name")
    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    @Column(name = "type")
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Column(name = "contact")
    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    @Column(name = "status")
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Column(name = "failure_msg")
    public String getFailureMsg() {
        return failureMsg;
    }

    public void setFailureMsg(String failureMsg) {
        this.failureMsg = failureMsg;
    }

    @Column(name = "is_read")
    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    @Column(name = "read_time")
    public Date getReadTime() {
        return readTime;
    }

    public void setReadTime(Date readTime) {
        this.readTime = readTime;
    }

    @Column(name = "is_delete")
    public boolean isDelete() {
        return delete;
    }

    public void setDelete(boolean delete) {
        this.delete = delete;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "deleteTime")
    public Date getDeleteTime() {
        return deleteTime;
    }

    public void setDeleteTime(Date deleteTime) {
        this.deleteTime = deleteTime;
    }

    @Column(name = "message_content")
    public String getMsgContent() {
        return msgContent;
    }

    public void setMsgContent(String msgContent) {
        this.msgContent = msgContent;
    }

    @Column(name = "message_title")
    public String getMsgTitle() {
        return msgTitle;
    }

    public void setMsgTitle(String msgTitle) {
        this.msgTitle = msgTitle;
    }

    @Column(name = "is_remind")
    public boolean isRemind() {
        return remind;
    }

    public void setRemind(boolean remind) {
        this.remind = remind;
    }
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

}
