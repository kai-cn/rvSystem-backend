package com.workplat.approval.imall.vo;

import com.workplat.approval.imall.entity.ImallMessageFile;

import java.util.List;

public class ImallMessageInfoVo {

    private String id;

    /**
     * 接收者
     */
    private List<String> receiverId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 接收者名称
     */
    private String receiverName;

    /**
     * 发送者
     */
    private String sender;

    /**
     * 发送者ID
     */
    private String senderId;

    /**
     * 创建日期
     */
    private String createDate;

    /**
     * 状态 1已读 0未读
     */
    private String status;

    /**
     * 附件
     */
    private List<ImallMessageFileVO> messageFiles;

    private String messageId;

    private String fileId;

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<String> getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(List<String> receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getCreateDate() {
        return createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ImallMessageFileVO> getMessageFiles() {
        return messageFiles;
    }

    public void setMessageFiles(List<ImallMessageFileVO> messageFiles) {
        this.messageFiles = messageFiles;
    }
}
