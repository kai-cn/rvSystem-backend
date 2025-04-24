package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * @Descrption:中介机构附件列表
 * @Author: zhuxiao
 * @Data: 2020/1/9 15:27
 */
@Entity
@Table(name = "imall_agency_yw_file")
public class AgencyMaterialDirectory extends BaseEntity {

    /**
     * 材料名称
     */
    private String fileName;

    /**
     * 示例材料
     */
    private String fileId;

    /**
     * 是否必须上传
     */
    private Boolean important;

    /**
     * 排序
     */
    private String sort;

    /**
     * 页面的类型(1表示是机构注册，2表示是资质注册)
     */
    private String pageType;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 是否删除（1｜是，0｜否）
     */
    private Boolean deleted = false;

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

    @Column(name = "is_important")
    public Boolean getImportant() {
        return important;
    }

    public void setImportant(Boolean important) {
        this.important = important;
    }

    @Column(name = "sort")
    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Column(name = "page_type")
    public String getPageType() {
        return pageType;
    }

    public void setPageType(String pageType) {
        this.pageType = pageType;
    }
}
