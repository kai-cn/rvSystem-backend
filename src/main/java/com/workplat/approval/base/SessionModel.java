package com.workplat.approval.base;

import java.io.Serializable;


/**
 * 项目名称：Imall
 * 类名称：SessionModel
 * 类描述：   session 工具类
 * 创建人：Mr.Zhanghui Email:zhanghui@workplat.com
 * 创建时间：2017年2月22日 下午8:50:50
 */
public class SessionModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private long createTime;

    private String sessionId;
    /**
     * 用户ID
     */
    private String id;
    /**
     * 用户姓名
     */
    private String name;
    /**
     * 用户头像
     */
    private String logo;
    /**
     * 用户登录名
     */
    private String loginname;
    /**
     * 用户登录名
     */
    private String idNumber;
    /**
     * 手机号码
     */
    private String mobile;
    /**
     * 电子邮箱
     */
    private String email;
    /**
     * 所属部门ID
     */
    private String deptId;
    /**
     * 所属部门名称
     */
    private String deptName;
    /**
     * 窗口电话
     */
    private String deptPhone;
    /**
     * 委办局ID
     */
    private String bureauId;
    /**
     * 委办局名称
     */
    private String bureauName;
    /**
     * 委办局编号
     */
    private String bureauCode;

    private String bureauArea;
    /**
     * 用户职务
     */
    private String title;
    /**
     * 考勤人员工号
     */
    private String attendanceId;
    /**
     * 部门DN
     */
    private String dn;
    /**
     * 人员描述
     */
    private String description;
    /**
     * 外网登录人员类型  1个人 2法人
     */
    private String userType;

    /**
     * 审批区域id
     */
    private String approvalAreaId;

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getLoginname() {
        return loginname;
    }

    public void setLoginname(String loginname) {
        this.loginname = loginname;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getBureauId() {
        return bureauId;
    }

    public void setBureauId(String bureauId) {
        this.bureauId = bureauId;
    }

    public String getBureauName() {
        return bureauName;
    }

    public void setBureauName(String bureauName) {
        this.bureauName = bureauName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBureauCode() {
        return bureauCode;
    }

    public void setBureauCode(String bureauCode) {
        this.bureauCode = bureauCode;
    }

    public String getBureauArea() {
        return bureauArea;
    }

    public void setBureauArea(String bureauArea) {
        this.bureauArea = bureauArea;
    }

    public String getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(String attendanceId) {
        this.attendanceId = attendanceId;
    }

    public String getDn() {
        return dn;
    }

    public void setDn(String dn) {
        this.dn = dn;
    }

    public String getDeptPhone() {
        return deptPhone;
    }

    public void setDeptPhone(String deptPhone) {
        this.deptPhone = deptPhone;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getApprovalAreaId() {
        return approvalAreaId;
    }

    public void setApprovalAreaId(String approvalAreaId) {
        this.approvalAreaId = approvalAreaId;
    }
}
