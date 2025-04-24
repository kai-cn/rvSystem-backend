package com.workplat.imall.vo.login;

import java.util.Date;

public class LoginRecordVo {

    /**
     * 账号
     */
    private String account;

    /**
     * 单位名称
     */
    private String unitName;

    /**
     * ip
     */
    private String ipAddr;

    /**
     * 登录时间
     */
    private Date createDate;

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getIpAddr() {
        return ipAddr;
    }

    public void setIpAddr(String ipAddr) {
        this.ipAddr = ipAddr;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }
}
