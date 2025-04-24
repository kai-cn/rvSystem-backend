package com.workplat.imall.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * @Descrption:中介事项
 * @Author: zhuxiao
 * @Data: 2020/1/9 14:54
 */
@Entity
@Table(name = "imall_agency_item")
public class AgencyItem extends BaseEntity {

    /**
     * 行政服务事项ID
     */
    private String itemId;

    /**
     * 行政服务事项名称
     */
    private String itemName;

    /**
     * 所属部门名称
     */
    private String deptName;

    /**
     * 资金来源
     */
    private String moneySource;

    /**
     * 设立依据
     */
    private PolicyBasis policyBasis;

    /**
     * 设立依据说明
     */
    private String policyBasisRemark;

    /**
     * 中介服务项目名称
     */
    private String serviceName;



    /**
     * 排序标识
     */
    private String sort;



    /**
     * 所属部门ID
     */
    private String deptId;

    /**
     * 需要条件
     */
    private boolean needCondition = true;

    /**
     * 是否需要上传结果文件
     */
    private boolean uploadResult = false;

    /**
     * 是否删除（1｜是，0｜否）
     */
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 关联服务类
     */
    @JsonIgnore
    private Qualification qualification;


    /**
     * 报名截止天数
     */
    private String entryClose;

    @Column(name = "ITEM_ID")
    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    @Column(name = "ITEM_NAME")
    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    @Column(name = "SERVICE_NAME")
    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name="POLICYBASIS_ID")
    public PolicyBasis getPolicyBasis() {
        return policyBasis;
    }

    public void setPolicyBasis(PolicyBasis policyBasis) {
        this.policyBasis = policyBasis;
    }

    @Column(name = "POLICYBASIS_REMARK")
    public String getPolicyBasisRemark() {
        return policyBasisRemark;
    }

    public void setPolicyBasisRemark(String policyBasisRemark) {
        this.policyBasisRemark = policyBasisRemark;
    }

    @Column(name = "SORT")
    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    @Column(name = "DEPT_NAME")
    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    @Column(name = "DEPT_ID")
    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    @Column(name = "ISNEEDCONDITION")
    public boolean isNeedCondition() {
        return needCondition;
    }

    public void setNeedCondition(boolean needCondition) {
        this.needCondition = needCondition;
    }

    @Column(name = "MONEY_SOURCE")
    public String getMoneySource() {
        return moneySource;
    }

    public void setMoneySource(String moneySource) {
        this.moneySource = moneySource;
    }

    @Column(name = "ISDELETE")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Column(name = "CREATE_DATE")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }


    @OneToOne
    @JoinColumn(name="service_type_id")
    public Qualification getQualification() {
        return qualification;
    }

    public void setQualification(Qualification qualification) {
        this.qualification = qualification;
    }

    @Column(name = "ENTRY_CLOSE")
    public String getEntryClose() {
        return entryClose;
    }

    public void setEntryClose(String entryClose) {
        this.entryClose = entryClose;
    }

    @Column(name = "ISUPLOADRESULT")
    public boolean isUploadResult() {
        return uploadResult;
    }

    public void setUploadResult(boolean uploadResult) {
        this.uploadResult = uploadResult;
    }
}
