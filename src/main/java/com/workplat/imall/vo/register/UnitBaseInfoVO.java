package com.workplat.imall.vo.register;

import com.workplat.imall.vo.AgencyMaterialDirectoryVO;
import com.workplat.imall.vo.UnitAgentInfoVO;
import com.workplat.imall.vo.manage.BaseInfoVO;

import java.util.List;

/**
 * @author nijian
 * @Title: UnitBaseInfoVO
 * @ProjectName approval
 * @Description: TODO
 * @date 2020/2/2514:13
 */
public class UnitBaseInfoVO {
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
     * 法定代表人证件类型
     */
    private String legalRepresentativeCardType;

    /**
     * 法人代表证件号
     */
    private String legalRepresentativeCardNo;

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
     * 用户姓名
     */
    private String userName;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 基本信息目录集合
     */
    private List<AgencyMaterialDirectoryVO> baseInfoMaterialDirectoryVOS;

    private List<UnitAgentInfoVO> unitAgentInfoVOS;

    /**
     * 目录信息 -----用于审核页面
     */
    private List<BaseInfoVO> baseInfoDirectories;

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getOrganizationType() {
        return organizationType;
    }

    public void setOrganizationType(String organizationType) {
        this.organizationType = organizationType;
    }

    public String getOrganizationCodeType() {
        return organizationCodeType;
    }

    public void setOrganizationCodeType(String organizationCodeType) {
        this.organizationCodeType = organizationCodeType;
    }

    public String getSocialCreditCode() {
        return socialCreditCode;
    }

    public void setSocialCreditCode(String socialCreditCode) {
        this.socialCreditCode = socialCreditCode;
    }

    public String getRegistPlaceDistrict() {
        return registPlaceDistrict;
    }

    public void setRegistPlaceDistrict(String registPlaceDistrict) {
        this.registPlaceDistrict = registPlaceDistrict;
    }

    public String getEstablishDate() {
        return establishDate;
    }

    public void setEstablishDate(String establishDate) {
        this.establishDate = establishDate;
    }

    public String getLegalRepresentative() {
        return legalRepresentative;
    }

    public String getLegalRepresentativeCardType() {
        return legalRepresentativeCardType;
    }

    public void setLegalRepresentativeCardType(String legalRepresentativeCardType) {
        this.legalRepresentativeCardType = legalRepresentativeCardType;
    }

    public void setLegalRepresentative(String legalRepresentative) {
        this.legalRepresentative = legalRepresentative;
    }

    public String getLegalRepresentativeCardNo() {
        return legalRepresentativeCardNo;
    }

    public void setLegalRepresentativeCardNo(String legalRepresentativeCardNo) {
        this.legalRepresentativeCardNo = legalRepresentativeCardNo;
    }

    public String getRegistAddress() {
        return registAddress;
    }

    public void setRegistAddress(String registAddress) {
        this.registAddress = registAddress;
    }

    public String getWorkDateStart() {
        return workDateStart;
    }

    public void setWorkDateStart(String workDateStart) {
        this.workDateStart = workDateStart;
    }

    public String getWorkDateEnd() {
        return workDateEnd;
    }

    public void setWorkDateEnd(String workDateEnd) {
        this.workDateEnd = workDateEnd;
    }

    public String getBusinessRange() {
        return businessRange;
    }

    public void setBusinessRange(String businessRange) {
        this.businessRange = businessRange;
    }

    public String getEconomicsType() {
        return economicsType;
    }

    public void setEconomicsType(String economicsType) {
        this.economicsType = economicsType;
    }

    public String getIndustryType() {
        return industryType;
    }

    public void setIndustryType(String industryType) {
        this.industryType = industryType;
    }

    public String getRegistCurrency() {
        return registCurrency;
    }

    public void setRegistCurrency(String registCurrency) {
        this.registCurrency = registCurrency;
    }

    public String getRegistCapital() {
        return registCapital;
    }

    public void setRegistCapital(String registCapital) {
        this.registCapital = registCapital;
    }

    public String getOfficeDivision() {
        return officeDivision;
    }

    public void setOfficeDivision(String officeDivision) {
        this.officeDivision = officeDivision;
    }

    public String getOfficeAddress() {
        return officeAddress;
    }

    public void setOfficeAddress(String officeAddress) {
        this.officeAddress = officeAddress;
    }

    public String getInvestmentArea() {
        return investmentArea;
    }

    public void setInvestmentArea(String investmentArea) {
        this.investmentArea = investmentArea;
    }

    public String getEngagedCount() {
        return engagedCount;
    }

    public void setEngagedCount(String engagedCount) {
        this.engagedCount = engagedCount;
    }

    public String getContactCardType() {
        return contactCardType;
    }

    public void setContactCardType(String contactCardType) {
        this.contactCardType = contactCardType;
    }

    public String getContactCardNo() {
        return contactCardNo;
    }

    public void setContactCardNo(String contactCardNo) {
        this.contactCardNo = contactCardNo;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<AgencyMaterialDirectoryVO> getBaseInfoMaterialDirectoryVOS() {
        return baseInfoMaterialDirectoryVOS;
    }

    public void setBaseInfoMaterialDirectoryVOS(List<AgencyMaterialDirectoryVO> baseInfoMaterialDirectoryVOS) {
        this.baseInfoMaterialDirectoryVOS = baseInfoMaterialDirectoryVOS;
    }

    public List<UnitAgentInfoVO> getUnitAgentInfoVOS() {
        return unitAgentInfoVOS;
    }

    public void setUnitAgentInfoVOS(List<UnitAgentInfoVO> unitAgentInfoVOS) {
        this.unitAgentInfoVOS = unitAgentInfoVOS;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<BaseInfoVO> getBaseInfoDirectories() {
        return baseInfoDirectories;
    }

    public void setBaseInfoDirectories(List<BaseInfoVO> baseInfoDirectories) {
        this.baseInfoDirectories = baseInfoDirectories;
    }

    @Override
    public String toString() {
        return "UnitBaseInfoVO{" +
                "unitName='" + unitName + '\'' +
                ", organizationType='" + organizationType + '\'' +
                ", organizationCodeType='" + organizationCodeType + '\'' +
                ", socialCreditCode='" + socialCreditCode + '\'' +
                ", registPlaceDistrict='" + registPlaceDistrict + '\'' +
                ", establishDate='" + establishDate + '\'' +
                ", legalRepresentative='" + legalRepresentative + '\'' +
                ", legalRepresentativeCardType='" + legalRepresentativeCardType + '\'' +
                ", legalRepresentativeCardNo='" + legalRepresentativeCardNo + '\'' +
                ", registAddress='" + registAddress + '\'' +
                ", workDateStart='" + workDateStart + '\'' +
                ", workDateEnd='" + workDateEnd + '\'' +
                ", businessRange='" + businessRange + '\'' +
                ", economicsType='" + economicsType + '\'' +
                ", industryType='" + industryType + '\'' +
                ", registCurrency='" + registCurrency + '\'' +
                ", registCapital='" + registCapital + '\'' +
                ", officeDivision='" + officeDivision + '\'' +
                ", officeAddress='" + officeAddress + '\'' +
                ", investmentArea='" + investmentArea + '\'' +
                ", engagedCount='" + engagedCount + '\'' +
                ", contactName='" + contactName + '\'' +
                ", contactCardType='" + contactCardType + '\'' +
                ", contactCardNo='" + contactCardNo + '\'' +
                ", mobilePhone='" + mobilePhone + '\'' +
                ", email='" + email + '\'' +
                ", telephone='" + telephone + '\'' +
                ", fax='" + fax + '\'' +
                ", remark='" + remark + '\'' +
                ", userName='" + userName + '\'' +
                ", password='" + password + '\'' +
                ", baseInfoMaterialDirectoryVOS=" + baseInfoMaterialDirectoryVOS +
                ", unitAgentInfoVOS=" + unitAgentInfoVOS +
                '}';
    }
}
