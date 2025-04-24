package com.workplat.imall.entity.record;


import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 同步省平台调用接口失败记录
 */
@Entity
@Table(name = "imall_api_call_condition")
public class ProvinceApiCallCondition extends BaseEntity {

    private String entryDate;

    private String updateDate;

    private String projectPublicId;

    private String purchaseNumber;

    private String apiName;

    private String apiAddress;

    private String type;

    private String message;

    private String parameter;

    @Column(name = "parameter")
    public String getParameter() {
        return parameter;
    }

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    @Column(name = "entry_date")
    public String getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(String entryDate) {
        this.entryDate = entryDate;
    }

    @Column(name = "update_date")
    public String getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(String updateDate) {
        this.updateDate = updateDate;
    }

    @Column(name = "project_public_id")
    public String getProjectPublicId() {
        return projectPublicId;
    }

    public void setProjectPublicId(String projectPublicId) {
        this.projectPublicId = projectPublicId;
    }

    @Column(name = "purchase_number")
    public String getPurchaseNumber() {
        return purchaseNumber;
    }

    public void setPurchaseNumber(String purchaseNumber) {
        this.purchaseNumber = purchaseNumber;
    }

    @Column(name = "api_name")
    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    @Column(name = "api_address")
    public String getApiAddress() {
        return apiAddress;
    }

    public void setApiAddress(String apiAddress) {
        this.apiAddress = apiAddress;
    }

    @Column(name = "type")
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Column(name = "message")
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
