package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;

/**
 * @Descrption:中介机构上传附件材料
 * @Author: zhuxiao
 * @Data: 2020/1/9 15:36
 */
@Entity
@Table(name = "imall_agency_annex")
public class AgencyAnnex extends BaseEntity {

    /**
     * 文件ID
     */
    private String fileId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件类型
     */
    private String fileType;


    /**
     * 文件大小
     */
    private long fileSize;

    /**
     * 附件排序
     */
    private String sort;

    /**
     * 是否有效
     */
    private boolean deleted = false;

    //关联目录
    private BaseInfoDirectory baseInfoDirectory;

    @ManyToOne
    @JoinColumn(name = "baseInfo_Directory_id")
    public BaseInfoDirectory getBaseInfoDirectory() {
        return baseInfoDirectory;
    }

    public void setBaseInfoDirectory(BaseInfoDirectory baseInfoDirectory) {
        this.baseInfoDirectory = baseInfoDirectory;
    }


    @Column(name = "file_id")
    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    @Column(name = "file_name")
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Column(name = "file_type")
    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    @Column(name = "file_size")
    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    @Column(name = "sort")
    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    @Column(name = "is_deleted")
    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

}
