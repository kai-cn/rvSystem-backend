package com.workplat.imall.entity.projectunit;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author nijian
 * @Title: UnitAgentInfo
 * @ProjectName approval
 * @Description: TODO
 * @date 2020/2/2516:49
 */
@Entity
@Table(name = "unit_agent_info")
public class UnitAgentInfo extends BaseEntity {
    /**
     * 用户类型
     */
    private String userType;

    /**
     * 行政区划
     */
    private String divisionArea;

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
     * 业务授权代理人证件类型
     */
    private String cardType;

    /**
     * 业务授权代理人证件号
     */
    private String cardNo;

    /**
     * 业务授权代理人账号
     */
    private String accountNo;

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
     * 授权有效期起
     */
    private String workDateStart;

    /**
     * 授权有效期止
     */
    private String workDateEnd;

    /**
     * 备注
     */
    private String remark;

    private UnitBaseInfo unitBaseInfo;

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getDivisionArea() {
        return divisionArea;
    }

    public void setDivisionArea(String divisionArea) {
        this.divisionArea = divisionArea;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getWorkDateStart() {
        return workDateStart;
    }

    public void setWorkDateStart(String workDateStart) {
        this.workDateStart = workDateStart;
    }

    public String getWorkDateEnd() {
        return workDateEnd;
    }

    public void setWorkDateEnd(String workDateEnd) {
        this.workDateEnd = workDateEnd;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public UnitBaseInfo getUnitBaseInfo() {
        return unitBaseInfo;
    }

    public void setUnitBaseInfo(UnitBaseInfo unitBaseInfo) {
        this.unitBaseInfo = unitBaseInfo;
    }
}
