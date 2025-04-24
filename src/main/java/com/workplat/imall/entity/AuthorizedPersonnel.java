package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * 授权人信息表
 */
@Entity
@Table(name = "imall_auth_personnel")
public class AuthorizedPersonnel extends BaseEntity {

    /**
     * 中介机构
     */
    private AgencyBase agencyBase;

    /**
     * 姓名
     */
    private String personnelName;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件号
     */
    private String certificateNumber;

    /**
     * 手机号码
     */
    private String phoneNumber;

    /**
     * 服务类型
     */
    private String serviceType;

    /**
     * 删除
     */
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    private Date createDate = new Date();



    @ManyToOne
    @JoinColumn(name = "agency_id")
    public AgencyBase getAgencyBase() {
        return agencyBase;
    }

    public void setAgencyBase(AgencyBase agencyBase) {
        this.agencyBase = agencyBase;
    }

    @Column(name = "personnel_name")
    public String getPersonnelName() {
        return personnelName;
    }

    public void setPersonnelName(String personnelName) {
        this.personnelName = personnelName;
    }

    @Column(name = "certificate_type")
    public String getCertificateType() {
        return certificateType;
    }

    public void setCertificateType(String certificateType) {
        this.certificateType = certificateType;
    }

    @Column(name = "certificate_number")
    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    @Column(name = "phone_number")
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Column(name = "service_type")
    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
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

}
