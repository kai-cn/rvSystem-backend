package com.workplat.imall.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * @Descrption:中介机构资质
 * @Author: zhuxiao
 * @Data: 2020/1/9 14:01
 */
@Entity
@Table(name = "imall_agency_qualify_info")
public class AgencyQualification extends BaseEntity {

    private AgencyBase agencyBase;

    /**
     * 根资质
     */
    private Qualification parentQualification;


    /**
     * 资质证书编号
     */
    private String certificateNumber;

    /**
     * 部门
     */
    private String department;

    /**
     * 出证部门行政区划分
     */
    private String areaDivide;

    /**
     * 证书有效期
     */
    private String validityStartTime;

    /**
     * 证书有效终止日期
     */
    private String validityEndTime;


    /**
     * 业务范围
     */
    private String businessScope;

    /**
     * 收费标准
     */
    private String charges;

    /**
     * 服务承诺
     */
    private String servicePromise;


    /**
     * 子资质
     */
    private String childQualification;

    /**
     * 资质等级
     */
    private String grade;

    /**
     * 资质审核机关
     */
    private String zzshjg;

    /**
     * 批准文号
     */
    private String pzwh;

    /**
     * 批准时间
     */
    private Date pzsj;

    /**
     * 有效日期
     */
    private Date yxrq;

    /**
     * 状态状态 0-待审核 1-不通过  2-通过 3 过期
     */
    private Integer state = 0;

    /**
     * 删除
     */
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 创建时间
     */
    private Date updateDate;

    /**
     * 资质审核
     */
    private AgencyQualityAudit agencyQualityAudit;

    /**
     * 资质等级（甲级，乙级，丙级，丁级）
     */
    private String qualificationLevel;


    /**
     * 是否需要补全信息（0:否，1:是）
     */
    private String completion = "0";

    /**
     * 评价星级
     */
    private String starRating = "3";

    @Column(name = "star_rating")
    public String getStarRating() {
        return starRating;
    }

    public void setStarRating(String starRating) {
        this.starRating = starRating;
    }

    @ManyToOne
    @JoinColumn(name = "agency_id")
    public AgencyBase getAgencyBase() {
        return agencyBase;
    }

    public void setAgencyBase(AgencyBase agencyBase) {
        this.agencyBase = agencyBase;
    }

    @OneToOne
    @JoinColumn(name = "quali_id")
    public Qualification getParentQualification() {
        return parentQualification;
    }

    public void setParentQualification(Qualification parentQualification) {
        this.parentQualification = parentQualification;
    }

    @Column(name = "child_qualification",columnDefinition="CLOB")
    public String getChildQualification() {
        return childQualification;
    }

    public void setChildQualification(String childQualification) {
        this.childQualification = childQualification;
    }

    @Column(name = "grade")
    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    @Column(name = "zzshjg")
    public String getZzshjg() {
        return zzshjg;
    }

    public void setZzshjg(String zzshjg) {
        this.zzshjg = zzshjg;
    }

    @Column(name = "pzwh")
    public String getPzwh() {
        return pzwh;
    }

    public void setPzwh(String pzwh) {
        this.pzwh = pzwh;
    }

    @Column(name = "pzzj")
    public Date getPzsj() {
        return pzsj;
    }

    public void setPzsj(Date pzsj) {
        this.pzsj = pzsj;
    }

    @Column(name = "yxrq")
    public Date getYxrq() {
        return yxrq;
    }

    public void setYxrq(Date yxrq) {
        this.yxrq = yxrq;
    }

    @Column(name = "state")
    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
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

    @Column(name = "update_date")
    public Date getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Date updateDate) {
        this.updateDate = updateDate;
    }

    @Column(name = "certificate_number")
    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    @Column(name = "department")
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Column(name = "area_divide")
    public String getAreaDivide() {
        return areaDivide;
    }

    public void setAreaDivide(String areaDivide) {
        this.areaDivide = areaDivide;
    }

    @Column(name = "validity_startTime")
    public String getValidityStartTime() {
        return validityStartTime;
    }

    public void setValidityStartTime(String validityStartTime) {
        this.validityStartTime = validityStartTime;
    }

    @Column(name = "validity_endTime")
    public String getValidityEndTime() {
        return validityEndTime;
    }

    public void setValidityEndTime(String validityEndTime) {
        this.validityEndTime = validityEndTime;
    }

    @Column(name = "business_scope")
    public String getBusinessScope() {
        return businessScope;
    }

    public void setBusinessScope(String businessScope) {
        this.businessScope = businessScope;
    }

    @Column(name = "charges")
    public String getCharges() {
        return charges;
    }

    public void setCharges(String charges) {
        this.charges = charges;
    }


    @Column(name = "service_promise")
    public String getServicePromise() {
        return servicePromise;
    }

    public void setServicePromise(String servicePromise) {
        this.servicePromise = servicePromise;
    }

    @OneToOne
    @JoinColumn(name = "quality_audit_id")
    public AgencyQualityAudit getAgencyQualityAudit() {
        return agencyQualityAudit;
    }

    public void setAgencyQualityAudit(AgencyQualityAudit agencyQualityAudit) {
        this.agencyQualityAudit = agencyQualityAudit;
    }

    @Column(name = "qualification_level")
    public String getQualificationLevel() {
        return qualificationLevel;
    }

    public void setQualificationLevel(String qualificationLevel) {
        this.qualificationLevel = qualificationLevel;
    }

    @Column(name = "completion")
    public String getCompletion() {
        return completion;
    }

    public void setCompletion(String completion) {
        this.completion = completion;
    }
}
