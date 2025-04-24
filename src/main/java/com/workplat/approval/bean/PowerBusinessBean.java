package com.workplat.approval.bean;

import java.io.Serializable;

/**
 * Project Name approval
 * User: ChenMengchao
 * Date: 2017/8/21
 * Time: 14:32
 */
public class PowerBusinessBean implements Serializable{

    private static final long serialVersionUID = -8098907803427800933L;

    private String ywId;
    private String updateType;
    private String qlDept;
    private String deptYwNum;
    private String deptYwRegNo;
    private String ywName;
    private String createDate;
    private String ywType;
    private String promiseDay;
    private String promiseType;
    private String qlId;
    private String qlName;
    private String deptName;
    private String powerType;
    // 电子样表ID
    private String stId;
    // 电子样表数量
    private int stNum;

    public String getYwId() {
        return ywId;
    }

    public void setYwId(String ywId) {
        this.ywId = ywId;
    }

    public String getUpdateType() {
        return updateType;
    }

    public void setUpdateType(String updateType) {
        this.updateType = updateType;
    }

    public String getQlDept() {
        return qlDept;
    }

    public void setQlDept(String qlDept) {
        this.qlDept = qlDept;
    }

    public String getDeptYwNum() {
        return deptYwNum;
    }

    public void setDeptYwNum(String deptYwNum) {
        this.deptYwNum = deptYwNum;
    }

    public String getDeptYwRegNo() {
        return deptYwRegNo;
    }

    public void setDeptYwRegNo(String deptYwRegNo) {
        this.deptYwRegNo = deptYwRegNo;
    }

    public String getYwName() {
        return ywName;
    }

    public void setYwName(String ywName) {
        this.ywName = ywName;
    }

    public String getCreateDate() {
        return createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public String getYwType() {
        return ywType;
    }

    public void setYwType(String ywType) {
        this.ywType = ywType;
    }

    public String getPromiseDay() {
        return promiseDay;
    }

    public void setPromiseDay(String promiseDay) {
        this.promiseDay = promiseDay;
    }

    public String getPromiseType() {
        return promiseType;
    }

    public void setPromiseType(String promiseType) {
        this.promiseType = promiseType;
    }

    public String getQlId() {
        return qlId;
    }

    public void setQlId(String qlId) {
        this.qlId = qlId;
    }

    public String getQlName() {
        return qlName;
    }

    public void setQlName(String qlName) {
        this.qlName = qlName;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getPowerType() {
        return powerType;
    }

    public void setPowerType(String powerType) {
        this.powerType = powerType;
    }

    public String getStId() {
        return stId;
    }

    public void setStId(String stId) {
        this.stId = stId;
    }

    public int getStNum() { return stNum; }

    public void setStNum(int stNum) { this.stNum = stNum; }
}
