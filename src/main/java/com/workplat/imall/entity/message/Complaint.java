package com.workplat.imall.entity.message;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 投诉意见
 */
@Entity
@Table(name = "imall_complaint")
public class Complaint extends BaseEntity {

    /**
     * 被投诉的机构id
     */
    private String agencyId;

    /**
     * 被投诉的机构名称
     */
    private String agencyName;

    /**
     * 投诉的委托方id
     */
    private String entrustId;

    /**
     * 投诉的委托方名称
     */
    private String entrustName;

    /**
     * 涉及项目
     */
    private String projectName;

    /**
     * 涉及项目id
     */
    private String projectId;

    /**
     * 投诉内容
     */
    private String complaintContent;

    /**
     * 是否删除（1|是，0|否）
     */
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    @Column(name = "agency_id")
    public String getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(String agencyId) {
        this.agencyId = agencyId;
    }

    @Column(name = "agency_name")
    public String getAgencyName() {
        return agencyName;
    }

    public void setAgencyName(String agencyName) {
        this.agencyName = agencyName;
    }

    @Column(name = "entrust_id")
    public String getEntrustId() {
        return entrustId;
    }

    public void setEntrustId(String entrustId) {
        this.entrustId = entrustId;
    }

    @Column(name = "entrust_name")
    public String getEntrustName() {
        return entrustName;
    }

    public void setEntrustName(String entrustName) {
        this.entrustName = entrustName;
    }

    @Column(name = "complaint_content")
    public String getComplaintContent() {
        return complaintContent;
    }

    public void setComplaintContent(String complaintContent) {
        this.complaintContent = complaintContent;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "project_name")
    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    @Column(name = "project_id")
    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
}
