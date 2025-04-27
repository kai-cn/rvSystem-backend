package com.workplat.approval.imall.entity.provinceentity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 下拉省中介机构错误日志
 */
@Entity
@Table(name = "imall_pull_agency_err_record")
public class PullAgencyErrRecord extends BaseEntity {

    public PullAgencyErrRecord(String reason, String creditCode, String agencyName, String itemCode,Date createDate) {
        this.reason = reason;
        this.creditCode = creditCode;
        this.agencyName = agencyName;
        this.itemCode = itemCode;
        this.createDate = createDate;
    }

    private Date createDate;

    private String reason;

    private String creditCode;

    private String agencyName;

    private String itemCode;

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getCreditCode() {
        return creditCode;
    }

    public void setCreditCode(String creditCode) {
        this.creditCode = creditCode;
    }

    public String getAgencyName() {
        return agencyName;
    }

    public void setAgencyName(String agencyName) {
        this.agencyName = agencyName;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }
}
