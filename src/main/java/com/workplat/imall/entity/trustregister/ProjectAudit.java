package com.workplat.imall.entity.trustregister;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 项目审核表
 */
@Entity
@Table(name = "imall_project_audit")
public class ProjectAudit extends BaseEntity {

    /**
     * 是否通过（0等待审核，1审核通过，2审核不通过，3需要补全信息）
     */
    private String adopt = "0";

    /**
     * 审核不通过原因
     */
    private String reason;

    /**
     * 审核人员ID
     */
    private String personId;

    /**
     * 审核人员姓名
     */
    private String personName;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 审核时间
     */
    private Date  auditTime;

    /**
     * 备注
     */
    private String remark;


    @Column(name = "is_adopt")
    public String getAdopt() {
        return adopt;
    }

    public void setAdopt(String adopt) {
        this.adopt = adopt;
    }

    @Column(name = "reason")
    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Column(name = "person_id")
    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    @Column(name = "person_name")
    public String getPersonName() {
        return personName;
    }

    public void setPersonName(String personName) {
        this.personName = personName;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }


    @Column(name = "audit_time")
    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    @Column(name = "remark")
    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
