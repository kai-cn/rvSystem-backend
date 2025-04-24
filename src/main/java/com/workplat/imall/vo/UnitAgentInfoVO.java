package com.workplat.imall.vo;

/**
 * @author nijian
 * @Title: UnitBaseInfoVO
 * @ProjectName approval
 * @Description: TODO
 * @date 2020/2/2514:13
 */
public class UnitAgentInfoVO {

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
}
