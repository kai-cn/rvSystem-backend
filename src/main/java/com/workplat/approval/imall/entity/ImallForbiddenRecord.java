package com.workplat.approval.imall.entity;


import com.workplat.approval.entity.BaseEntity;
import com.workplat.imall.entity.login.LoginInfo;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "imall_forbidden_record")
public class ImallForbiddenRecord extends BaseEntity {

    //是否删除 0：否 1：是
    private Boolean isDeleted;

    //解封时间
    private Date releaseDate;

    private Date createDate;

    //禁用时长 1：三个月(一般失信) 2：六个月(中度失信) 3：一年(严重失信) 4: 永久(禁用)
    private String forbiddenDuration;

    //操作人员
    private String forbiddenPerson;

    //禁用理由
    private String forbiddenReason;

    //账号信息
    private LoginInfo loginInfo;

    @Column(name = "forbidden_duration")
    public String getForbiddenDuration() {
        return forbiddenDuration;
    }

    public void setForbiddenDuration(String forbiddenDuration) {
        this.forbiddenDuration = forbiddenDuration;
    }

    @Column(name = "forbidden_reason")
    public String getForbiddenReason() {
        return forbiddenReason;
    }

    public void setForbiddenReason(String forbiddenReason) {
        this.forbiddenReason = forbiddenReason;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
    }

    @Column(name = "release_date")
    public Date getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(Date releaseDate) {
        this.releaseDate = releaseDate;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "forbidden_person")
    public String getForbiddenPerson() {
        return forbiddenPerson;
    }

    public void setForbiddenPerson(String forbiddenPerson) {
        this.forbiddenPerson = forbiddenPerson;
    }

    @ManyToOne
    @JoinColumn(name = "login_info_id")
    public LoginInfo getLoginInfo() {
        return loginInfo;
    }

    public void setLoginInfo(LoginInfo loginInfo) {
        this.loginInfo = loginInfo;
    }
}
