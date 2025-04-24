package com.workplat.imall.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/2/20 14:50
 * Description: 中介超市通知公告附件类
 */
@Entity
@Table(name = "imall_notice_file")
public class ImallNoticeFile extends BaseEntity {

    /**
     * 附件名称
     */
    private String fileName;

    /**
     * 附件Id
     */
    private String fileId;

    /**
     * 通知公告
     */
    private ImallNotice notice;

    @Column
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Column
    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    @ManyToOne
    @JoinColumn(name = "notice_id")
    @JsonIgnore
    public ImallNotice getNotice() {
        return notice;
    }

    public void setNotice(ImallNotice notice) {
        this.notice = notice;
    }
}
