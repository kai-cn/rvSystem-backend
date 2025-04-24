package com.workplat.imall.entity.trustregister;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;


@Entity
@Table(name = "imall_agency_register_info")
public class AgencyRegisterBase extends BaseEntity  {



    /**
     * 单位名称
     */
    private String unitName;

    /**
     * 机构类型
     */
    private String organizationType;

    /**
     * 机构代码类型
     */
    private String organizationCodeType;

    /**
     * 社会信用代码
     */
    private String socialCreditCode;

    /**
     * 注册地行政区划
     */
    private String registPlaceDistrict;

    /**
     * 成立日期
     */
    private String establishDate;

    /**
     * 法定代表人
     */
    private String legalRepresentative;

    /**
     * 法人代表证件号
     */
    private String legalRepresentativeCardNo;

    /**
     * 法人代表证件类型
     */
    private String legalRepresentativeCardType;

    /**
     * 注册地址
     */
    private String registAddress;

    /**
     * 经营有效期起
     */
    private String workDateStart;

    /**
     * 经营有效期止
     */
    private String workDateEnd;

    /**
     * 经营或业务范围
     */
    private String businessRange;

    /**
     * 经济类型
     */
    private String economicsType;

    /**
     * 行业类型
     */
    private String industryType;

    /**
     * 注册资本币种
     */
    private String registCurrency;

    /**
     * 注册资本（万元）
     */
    private String registCapital;

    /**
     * 办公地行政区划
     */
    private String officeDivision;

    /**
     * 办公地址
     */
    private String officeAddress;

    /**
     * 投资国别（地区）
     */
    private String investmentArea;

    /**
     * 从业人数
     */
    private String engagedCount;


    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系人证件类型
     */
    private String contactCardType;

    /**
     * 联系人证件号
     */
    private String contactCardNo;

    /**
     * 移动电话
     */
    private String mobilePhone;

    /**
     * 电子邮箱
     */
    private String email;

    /**
     * 固定电话
     */
    private String telephone;

    /**
     * 传真
     */
    private String fax;

    /**
     * 备注
     */
    private String remark;

    /**
     * 关联项目审核
     */
    private ProjectAudit projectAudit;

    /**
     * 是否删除（1|是，0|否）
     */
    private Boolean deleted = false;

    /**
     * 委托状态
     */
    private String state="0";

    @Column(name = "unit_Name")
    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    @Column(name = "organization_Type")
    public String getOrganizationType() {
        return organizationType;
    }

    public void setOrganizationType(String organizationType) {
        this.organizationType = organizationType;
    }

    @Column(name = "organization_Code_Type")
    public String getOrganizationCodeType() {
        return organizationCodeType;
    }

    public void setOrganizationCodeType(String organizationCodeType) {
        this.organizationCodeType = organizationCodeType;
    }

    @Column(name = "social_Credit_Code")
    public String getSocialCreditCode() {
        return socialCreditCode;
    }

    public void setSocialCreditCode(String socialCreditCode) {
        this.socialCreditCode = socialCreditCode;
    }

    @Column(name = "regist_Place_District")
    public String getRegistPlaceDistrict() {
        return registPlaceDistrict;
    }

    public void setRegistPlaceDistrict(String registPlaceDistrict) {
        this.registPlaceDistrict = registPlaceDistrict;
    }

    @Column(name = "establish_Date")
    public String getEstablishDate() {
        return establishDate;
    }

    public void setEstablishDate(String establishDate) {
        this.establishDate = establishDate;
    }

    @Column(name = "legal_Representative")
    public String getLegalRepresentative() {
        return legalRepresentative;
    }

    public void setLegalRepresentative(String legalRepresentative) {
        this.legalRepresentative = legalRepresentative;
    }

    @Column(name = "legal_Representative_CardNo")
    public String getLegalRepresentativeCardNo() {
        return legalRepresentativeCardNo;
    }

    public void setLegalRepresentativeCardNo(String legalRepresentativeCardNo) {
        this.legalRepresentativeCardNo = legalRepresentativeCardNo;
    }

    @Column(name = "regist_Address")
    public String getRegistAddress() {
        return registAddress;
    }

    public void setRegistAddress(String registAddress) {
        this.registAddress = registAddress;
    }

    @Column(name = "workDate_Start")
    public String getWorkDateStart() {
        return workDateStart;
    }

    public void setWorkDateStart(String workDateStart) {
        this.workDateStart = workDateStart;
    }

    @Column(name = "workDate_End")
    public String getWorkDateEnd() {
        return workDateEnd;
    }

    public void setWorkDateEnd(String workDateEnd) {
        this.workDateEnd = workDateEnd;
    }

    @Column(name = "business_Range")
    public String getBusinessRange() {
        return businessRange;
    }

    public void setBusinessRange(String businessRange) {
        this.businessRange = businessRange;
    }

    @Column(name = "economics_Type")
    public String getEconomicsType() {
        return economicsType;
    }

    public void setEconomicsType(String economicsType) {
        this.economicsType = economicsType;
    }

    @Column(name = "industry_Type")
    public String getIndustryType() {
        return industryType;
    }

    public void setIndustryType(String industryType) {
        this.industryType = industryType;
    }

    @Column(name = "regist_Currency")
    public String getRegistCurrency() {
        return registCurrency;
    }

    public void setRegistCurrency(String registCurrency) {
        this.registCurrency = registCurrency;
    }

    @Column(name = "regist_Capital")
    public String getRegistCapital() {
        return registCapital;
    }

    public void setRegistCapital(String registCapital) {
        this.registCapital = registCapital;
    }

    @Column(name = "office_Division")
    public String getOfficeDivision() {
        return officeDivision;
    }

    public void setOfficeDivision(String officeDivision) {
        this.officeDivision = officeDivision;
    }

    @Column(name = "office_Address")
    public String getOfficeAddress() {
        return officeAddress;
    }

    public void setOfficeAddress(String officeAddress) {
        this.officeAddress = officeAddress;
    }

    @Column(name = "investment_Area")
    public String getInvestmentArea() {
        return investmentArea;
    }

    public void setInvestmentArea(String investmentArea) {
        this.investmentArea = investmentArea;
    }

    @Column(name = "engaged_Count")
    public String getEngagedCount() {
        return engagedCount;
    }

    public void setEngagedCount(String engagedCount) {
        this.engagedCount = engagedCount;
    }

    @Column(name = "contact_Card_Type")
    public String getContactCardType() {
        return contactCardType;
    }

    public void setContactCardType(String contactCardType) {
        this.contactCardType = contactCardType;
    }

    @Column(name = "contact_CardNo")
    public String getContactCardNo() {
        return contactCardNo;
    }

    public void setContactCardNo(String contactCardNo) {
        this.contactCardNo = contactCardNo;
    }

    @Column(name = "mobilePhone")
    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    @Column(name = "email")
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Column(name = "telephone")
    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    @Column(name = "fax")
    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    @Column(name = "remark")
    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Column(name = "legal_representative_card_type")
    public String getLegalRepresentativeCardType() {
        return legalRepresentativeCardType;
    }

    public void setLegalRepresentativeCardType(String legalRepresentativeCardType) {
        this.legalRepresentativeCardType = legalRepresentativeCardType;
    }

    @Column(name = "contact_name")
    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    @OneToOne
    @JoinColumn(name = "project_audit_id")
    public ProjectAudit getProjectAudit() {
        return projectAudit;
    }

    public void setProjectAudit(ProjectAudit projectAudit) {
        this.projectAudit = projectAudit;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Column(name = "state")
    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
