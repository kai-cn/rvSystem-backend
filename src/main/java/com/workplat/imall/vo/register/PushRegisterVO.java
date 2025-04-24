package com.workplat.imall.vo.register;

public class PushRegisterVO {

    /**
     * 委托方id
     */
    private String id;


    /**
     * 单位名称
     */
    private String unitName;


    /**
     * 社会信用代码
     */
    private String socialCreditCode;


    /**
     * 法定代表人
     */
    private String legalRepresentative;

    /**
     * 法定代表人证件类型
     */
    private String legalRepresentativeCardType;

    /**
     * 法人代表证件号
     */
    private String legalRepresentativeCardNo;

    /**
     * 中介事项id
     */
    private String agencyItemId;

    /** 项目基本信息*/

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目地址
     */
    private String projectAddress;

    /**
     * 项目单位联系人
     */
    private String unitLinkMan;

    /**
     * 项目单位联系人电话
     */
    private String unitLinkManPhone;

    /**
     * 项目预算金额
     */
    private String budgetAmount;

    /**
     * 总投资额
     */
    private String totalInvestment;

    /**
     * 项目编码
     */
    private String projectNumber;

    /**
     * 土地/建筑面积
     */
    private String area;

    /**
     * 项目建设内容
     */
    private String constructionContent;


    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getSocialCreditCode() {
        return socialCreditCode;
    }

    public void setSocialCreditCode(String socialCreditCode) {
        this.socialCreditCode = socialCreditCode;
    }

    public String getLegalRepresentative() {
        return legalRepresentative;
    }

    public void setLegalRepresentative(String legalRepresentative) {
        this.legalRepresentative = legalRepresentative;
    }

    public String getLegalRepresentativeCardType() {
        return legalRepresentativeCardType;
    }

    public void setLegalRepresentativeCardType(String legalRepresentativeCardType) {
        this.legalRepresentativeCardType = legalRepresentativeCardType;
    }

    public String getLegalRepresentativeCardNo() {
        return legalRepresentativeCardNo;
    }

    public void setLegalRepresentativeCardNo(String legalRepresentativeCardNo) {
        this.legalRepresentativeCardNo = legalRepresentativeCardNo;
    }

    public String getAgencyItemId() {
        return agencyItemId;
    }

    public void setAgencyItemId(String agencyItemId) {
        this.agencyItemId = agencyItemId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectAddress() {
        return projectAddress;
    }

    public void setProjectAddress(String projectAddress) {
        this.projectAddress = projectAddress;
    }

    public String getUnitLinkMan() {
        return unitLinkMan;
    }

    public void setUnitLinkMan(String unitLinkMan) {
        this.unitLinkMan = unitLinkMan;
    }

    public String getUnitLinkManPhone() {
        return unitLinkManPhone;
    }

    public void setUnitLinkManPhone(String unitLinkManPhone) {
        this.unitLinkManPhone = unitLinkManPhone;
    }

    public String getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(String budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    public String getTotalInvestment() {
        return totalInvestment;
    }

    public void setTotalInvestment(String totalInvestment) {
        this.totalInvestment = totalInvestment;
    }

    public String getProjectNumber() {
        return projectNumber;
    }

    public void setProjectNumber(String projectNumber) {
        this.projectNumber = projectNumber;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getConstructionContent() {
        return constructionContent;
    }

    public void setConstructionContent(String constructionContent) {
        this.constructionContent = constructionContent;
    }
}
