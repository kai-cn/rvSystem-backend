package com.workplat.imall.entity.projectmanage;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 项目邀请表（报名表）
 */
@Entity
@Table(name = "imall_project_invite")
public class ProjectInvite  extends BaseEntity {

    /**
     * 机构id
     */
    private String agencyId;

    /**
     * 项目发布id
     */
    private String projectPublicId;

    /**
     * 报名状态(未报名："0"，已报名："1")
     */
    private String enrollmentStatus = "0";

    /**
     * 报价
     */
    private String quotedPrice;

    /**
     * 中标(未中标："0"，已中标："1")
     */
    private String winBid = "0";

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 报名时间
     */
    private Date applyTime;

    /**
     * 中标时间
     */
    private Date  RegistrationTime;

    /**
     * 是否删除（1|是，0|否）
     */
    private Boolean deleted = false;

    @Column(name = "agency_id")
    public String getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(String agencyId) {
        this.agencyId = agencyId;
    }

    @Column(name = "project_public_id")
    public String getProjectPublicId() {
        return projectPublicId;
    }

    public void setProjectPublicId(String projectPublicId) {
        this.projectPublicId = projectPublicId;
    }

    @Column(name = "enrollment_status")
    public String getEnrollmentStatus() {
        return enrollmentStatus;
    }

    public void setEnrollmentStatus(String enrollmentStatus) {
        this.enrollmentStatus = enrollmentStatus;
    }

    @Column(name = "quoted_price")
    public String getQuotedPrice() {
        return quotedPrice;
    }

    public void setQuotedPrice(String quotedPrice) {
        this.quotedPrice = quotedPrice;
    }

    @Column(name = "win_bid")
    public String getWinBid() {
        return winBid;
    }

    public void setWinBid(String winBid) {
        this.winBid = winBid;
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

    @Column(name = "registration_time")
    public Date getRegistrationTime() {
        return RegistrationTime;
    }

    public void setRegistrationTime(Date registrationTime) {
        RegistrationTime = registrationTime;
    }

    @Column(name = "apply_time")
    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }
}
