package com.workplat.approval.imall.entity;


import com.workplat.approval.entity.BaseEntity;
import org.hibernate.annotations.ColumnDefault;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * 消息实体
 */
@Entity
@Table(name = "imall_message_info")
public class ImallMessageInfo extends BaseEntity {

    /**
     * 消息内容
     */
    private String content;

    /**
     * 接收者
     */
    private String receiverId;

    /**
     * 发送者名称
     */
    private String senderName;

    /**
     * 发送者ID
     */
    private String senderId;

    /**
     * 创建日期
     */
    private Date createDate;

    /**
     * 状态 1已读 0未读
     */
    private String status;

    /**
     * 附件
     */
    private List<ImallMessageFile> messageFiles;

    /**
     * 消息状态 1撤回 0正常
     */
    private String state = "0";

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @Column
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Column(name = "receiver_id")
    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    @Column(name = "sender_name")
    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    @Column(name = "sender_id")
    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column
    @ColumnDefault("0")
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @OneToMany(mappedBy = "messageInfo", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    public List<ImallMessageFile> getMessageFiles() {
        return messageFiles;
    }

    public void setMessageFiles(List<ImallMessageFile> messageFiles) {
        this.messageFiles = messageFiles;
    }
}
