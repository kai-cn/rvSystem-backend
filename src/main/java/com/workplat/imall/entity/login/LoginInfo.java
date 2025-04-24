package com.workplat.imall.entity.login;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 登录表
 */
@Entity
@Table(name = "imall_login")
public class LoginInfo extends BaseEntity {

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 关联机构或者是项目的id
     */
    private String relationId;

    /**
     * 关联类型（为0时代表机构的账号，为1时代表项目委托的账号）
     */
    private String relationType;

    /**
     * 是否有效
     */
    private boolean deleted = false;

    /**
     * 账号状态(0正常，1停用)
     */
    private String state = "0";

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 联系电话
     */
    private String linkManPhone;

    private Date lastUpdatePwdDate;

    @Column(name = "last_update_pwd_date")
    public Date getLastUpdatePwdDate() {
        return lastUpdatePwdDate;
    }

    public void setLastUpdatePwdDate(Date lastUpdatePwdDate) {
        this.lastUpdatePwdDate = lastUpdatePwdDate;
    }

    @Column(name = "username")
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Column(name = "password")
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Column(name = "relation_id")
    public String getRelationId() {
        return relationId;
    }

    public void setRelationId(String relationId) {
        this.relationId = relationId;
    }

    @Column(name = "relation_type")
    public String getRelationType() {
        return relationType;
    }

    public void setRelationType(String relationType) {
        this.relationType = relationType;
    }

    @Column(name = "is_deleted")
    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "linkManPhone")
    public String getLinkManPhone() {
        return linkManPhone;
    }

    public void setLinkManPhone(String linkManPhone) {
        this.linkManPhone = linkManPhone;
    }

    @Column(name = "state")
    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
