package com.workplat.approval.entity;

import com.workplat.approval.base.SessionModel;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 用户登录统计
 * @author chenk
 * @Discription:
 * @date 2018/11/29.
 */
@Entity
@Table(name = "User_Login_Record")
public class UserLoginRecord extends BaseEntity{
    public UserLoginRecord(){};
    public UserLoginRecord(SessionModel sessionModel, String ip){
        this.userName = sessionModel.getLoginname();
        this.logSuc = true;
        this.personName = sessionModel.getName();
        this.deptName = sessionModel.getDeptName();
        this.bureauName = sessionModel.getBureauName();
        this.ipAddress = ip;
    }

    public UserLoginRecord(SessionModel sessionModel, String sendParam, String resultInfo){
        this.userName = sessionModel.getLoginname();
        this.logSuc = true;
        this.personName = sessionModel.getName();
        this.deptName = sessionModel.getDeptName();
        this.bureauName = sessionModel.getBureauName();
        this.sendParam = sendParam;
        this.resultInfo = resultInfo;
    }
    /**
     * 使用的用户名
     */
    private String userName;


    /**
     * 登录的时间
     */
    private Date createDate = new Date();
    /**
     * 错误次数
     */
    private Integer errorTimes = 0;
    /**
     * 是否登录成功
     */
    private boolean logSuc = false;

    private String personName;
    private String deptName;
    private String bureauName;
    private String ipAddress;
    /**
     * 行为 1登录 2退出
     */
    private String behaviorLog="1";

    private String sendParam;
    private String resultInfo;



    @Column(name = "user_Name")
    public String getUserName() {
        return userName;
    }


    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Column(name = "createDate")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "error_Times")
    public Integer getErrorTimes() {
        return errorTimes;
    }

    public void setErrorTimes(Integer errorTimes) {
        this.errorTimes = errorTimes;
    }

    @Column(name = "logSuc")
    public boolean isLogSuc() {
        return logSuc;
    }

    public void setLogSuc(boolean logSuc) {
        this.logSuc = logSuc;
    }

    @Column(name = "personName")
    public String getPersonName() {
        return personName;
    }

    public void setPersonName(String personName) {
        this.personName = personName;
    }

    @Column(name = "deptName")
    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    @Column(name = "ipAddress")
    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    @Column(name = "behaviorLog")
    public String getBehaviorLog() {
        return behaviorLog;
    }

    public void setBehaviorLog(String behaviorLog) {
        this.behaviorLog = behaviorLog;
    }

    @Column(name = "bureauName")
    public String getBureauName() {
        return bureauName;
    }

    public void setBureauName(String bureauName) {
        this.bureauName = bureauName;
    }

    @Column(name = "send_Param")
    public String getSendParam() {
        return sendParam;
    }

    public void setSendParam(String sendParam) {
        this.sendParam = sendParam;
    }

    @Column(name = "result_Info", columnDefinition = "CLOB")
    public String getResultInfo() {
        return resultInfo;
    }

    public void setResultInfo(String resultInfo) {
        this.resultInfo = resultInfo;
    }
}
