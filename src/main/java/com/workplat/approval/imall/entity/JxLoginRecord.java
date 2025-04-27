package com.workplat.approval.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 登录记录表 记录用户登录的ip
 */
@Entity
@Table(name = "imall_login_record")
public class JxLoginRecord extends BaseEntity {

    /**江西可信平台认证信息*/
    private String jxUniteLoginInfo;

    /**
     * ip
     */
    private String ipAddr;

    /**
     * 创建时间（登录时间）
     */
    private Date createDate;

    @Column(name = "JX_UNITE_LOGIN_INFO")
    public String getJxUniteLoginInfo() {
        return jxUniteLoginInfo;
    }

    public void setJxUniteLoginInfo(String jxUniteLoginInfo) {
        this.jxUniteLoginInfo = jxUniteLoginInfo;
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
