package com.workplat.imall.entity.trustregister;


import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 委托注册页面授权人信息实体
 */
@Entity
@Table(name = "imall_agency_authorized_info")
public class AgencyAuthorizedPerson extends BaseEntity {

    /**
     * AgencyBase 实体id 绑定
     */
    private String agencyBaseId;

    /**
     * 所属单位
     */
    private String unit;

    /**
     * 所属科室
     */
    private String department;

    /**
     * 业务授权代理人姓名
     */
    private String name;


    /**
     * 移动电话
     */
    private String mobilePhone;

    /**
     * 职务
     */
    private String job;

    /**
     * 邮箱
     */
    private String mail;

    /**
     * 是否删除（1|是，0|否）
     */
    private Boolean deleted = false;

    @Column(name = "agency_id")
    public String getAgencyBaseId() {
        return agencyBaseId;
    }

    public void setAgencyBaseId(String agencyBaseId) {
        this.agencyBaseId = agencyBaseId;
    }


    @Column(name = "unit")
    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Column(name = "department")
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Column(name = "name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    @Column(name = "mobile_phone")
    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    @Column(name = "hob")
    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    @Column(name = "mail")
    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
