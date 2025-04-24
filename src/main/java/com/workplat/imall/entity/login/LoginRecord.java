package com.workplat.imall.entity.login;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * 登录记录表 记录用户登录的ip
 */
@Entity
@Table(name = "imall_login_record")
public class LoginRecord extends BaseEntity {

    /**
     * 登录信息
     */
    private LoginInfo loginInfo;

    /**
     * ip
     */
    private String ipAddr;

    /**
     * 创建时间（登录时间）
     */
    private Date createDate;

    @ManyToOne
    @JoinColumn(name = "login_info_id")
    public LoginInfo getLoginInfo() {
        return loginInfo;
    }

    public void setLoginInfo(LoginInfo loginInfo) {
        this.loginInfo = loginInfo;
    }

    @Column(name = "ip_addr")
    public String getIpAddr() {
        return ipAddr;
    }

    public void setIpAddr(String ipAddr) {
        this.ipAddr = ipAddr;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }
}
