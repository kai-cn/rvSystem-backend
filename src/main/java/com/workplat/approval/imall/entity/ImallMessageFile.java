package com.workplat.approval.imall.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;

/**
 * 消息文件
 */
@Entity
@Table(name="imall_message_file")
public class ImallMessageFile extends BaseEntity {

    /**
     * 附件名称
     */
    private String fileName;

    /**
     * 附件Id
     */
    private String fileId;

    /**
     *
     */
    private ImallMessageInfo messageInfo;

    @Column(name = "file_name")
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Column(name = "file_id")
    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    @ManyToOne
    @JoinColumn(name = "message_id")
    @JsonIgnore
    public ImallMessageInfo getMessageInfo() {
        return messageInfo;
    }

    public void setMessageInfo(ImallMessageInfo messageInfo) {
        this.messageInfo = messageInfo;
    }
}
