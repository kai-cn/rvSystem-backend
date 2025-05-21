package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.time.Instant;
import java.util.Date;

@Entity
@Table(name = "IMALL_TECHNICIAN_PERSONNEL")
public class TechnicianPersonnel extends BaseEntity {

    /**
     * 中介机构
     */
    private AgencyBase agencyBase;

    private Date createDate;

    /**
     * 删除
     */
    private Boolean deleted = false;

    private String personnelName;

    private String phoneNumber;

    private String attachments;

    @ManyToOne
    @JoinColumn(name = "agency_id")
    public AgencyBase getAgencyBase() {
        return agencyBase;
    }

    public void setAgencyBase(AgencyBase agencyBase) {
        this.agencyBase = agencyBase;
    }

    @Column(name = "CREATE_DATE")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "IS_DELETED")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Column(name = "PERSONNEL_NAME")
    public String getPersonnelName() {
        return personnelName;
    }

    public void setPersonnelName(String personnelName) {
        this.personnelName = personnelName;
    }

    @Column(name = "PHONE_NUMBER")
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Column(name = "ATTACHMENTS", length = 4000)
    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }
}
