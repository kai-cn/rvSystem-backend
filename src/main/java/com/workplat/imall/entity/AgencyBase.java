package com.workplat.imall.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.workplat.approval.entity.BaseEntity;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * @Descrption:中介机构
 * @Author: zhuxiao
 * @Data: 2020/1/7 16:52
 */
@Entity
@Table(name = "imall_agency_base_info")
public class AgencyBase extends BaseEntity  {


    /**
     * 机构单位
     */
    private String agencyType;

    public String getAgencyType() {
        return agencyType;
    }

    public void setAgencyType(String agencyType) {
        this.agencyType = agencyType;
    }

    /**
     * 机构名称
     */
    private String name;


    /**
     * 机构代码类型
     */
    private String organizationCode;


    /**
     * 网址
     */
    private String webSite;

    /**
     * 社会信用代码
     */
    private String shxydm;

    /**
     * 单位性质（企业|）
     */
    private String unitType;

    /**
     * 法人代表
     */
    private String faren;


    /**
     * 法人代表身份证类型
     */
    private String idCardType;

    /**
     * 法人代表身份证号码
     */
    private String idCardNo;

    /**
     * 注册资本币种
     */
    private String currency;


    /**
     * 经营有效期
     */
    private String validityDate;

    /**
     * 营业有效期止
     */
    private String validityEndDate;

    /**
     * 企业介绍
     */
    private String companyProfile;

    /**
     * 经营范围
     */
    private String businessScope;

    /**
     * 注册地行政区划
     */
    private String registerRegion;


    /**
     * 注册地邮件
     */
    private String registerEmail;

    /**
     * 注册地址
     */
    private String registerAddr;

    /**
     *登记部门行政区划
     */
    private String registerDeptArea;

    /**
     *登记部门
     */
    private String registerDept;

    /**
     * 办公地行政区划
     */
    private String officeRegionArea;

    /**
     * 办公地邮编
     */
    private String officeEmail;

    /**
     * 注册资本(万元)
     */
    private String regCapital;

    /**
     * 办公地址
     */
    private String bgAddr;

    /**
     * 联系人
     */
    private String linkManName;

    /**
     * 联系电话
     */
    private String linkManPhone;

    /**
     * 固定电话
     */
    private String fixedTelephone;

    /**
     * 传真
     */
    private String fax;

    /**
     * 联系邮箱
     */
    private String linkManEmail;

    /**
     * 状态，（0|停运，1|正常）
     */
    private Boolean effect;

    /**
     * 是否删除（1|是，0|否）
     */
    private Boolean deleted = false;

    /**
     * 资质
     */
    @JsonManagedReference
    private List<AgencyQualification> qualificationList;

    /**
     * 授权人
     */
    private List<AuthorizedPersonnel> authorizedPersonnels;

    /**
     * 技术人员
     */
    private List<TechnicianPersonnel> technicianPersonnels;

    /**
     * 审核信息
     */
    private AgencyReviewInfo agencyReviewInfo;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 更新时间
     */
    private Date updateDate = new Date();

    /**
     * 机构状态
     */
    private String state="0";


    /**
     * 是否需要补全信息（0:否，1:是）
     */
    private String completion = "0";

    /**
     * 星级评价
     */
    private String starRating = "3";

    /**
     * 本地化
     */
    private Boolean isLocalCompany;

    /**
     * 本地化
     */
    private Boolean isRecordedCompany;

    /**
     * 是否从省系统同步（玉山中介超市）
     */
    private Boolean syncFromProvince;

    private String deptInCharge;

    private String deptInChargeName;

    @Column(name = "DEPT_IN_CHARGE_NAME")
    public String getDeptInChargeName() {
        return deptInChargeName;
    }

    public void setDeptInChargeName(String deptInChargeName) {
        this.deptInChargeName = deptInChargeName;
    }

    @Column(name = "DEPT_IN_CHARGE")
    public String getDeptInCharge() {
        return deptInCharge;
    }

    public void setDeptInCharge(String deptInCharge) {
        this.deptInCharge = deptInCharge;
    }

    @Column(name = "sync_from_province")
    public Boolean getSyncFromProvince() {
        return syncFromProvince;
    }

    public void setSyncFromProvince(Boolean syncFromProvince) {
        this.syncFromProvince = syncFromProvince;
    }

    @Column(name = "is_local_company")
    public Boolean getLocalCompany() {
        return isLocalCompany;
    }

    public void setLocalCompany(Boolean localCompany) {
        isLocalCompany = localCompany;
    }

    @Column(name = "is_recorded_company")
    public Boolean getIsRecordedCompany() {
        return isRecordedCompany;
    }

    public void setIsRecordedCompany(Boolean recordedCompany) {
        isRecordedCompany = recordedCompany;
    }

    @Column(name = "name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Column(name = "shxydm")
    public String getShxydm() {
        return shxydm;
    }

    public void setShxydm(String shxydm) {
        this.shxydm = shxydm;
    }

    @Column(name = "unit_type")
    public String getUnitType() {
        return unitType;
    }

    public void setUnitType(String unitType) {
        this.unitType = unitType;
    }

    @Column(name = "faren")
    public String getFaren() {
        return faren;
    }

    public void setFaren(String faren) {
        this.faren = faren;
    }

    @Column(name = "validity_date")
    public String getValidityDate() {
        return validityDate;
    }

    public void setValidityDate(String validityDate) {
        this.validityDate = validityDate;
    }

    @Column(name = "reg_capital")
    public String getRegCapital() {
        return regCapital;
    }

    public void setRegCapital(String regCapital) {
        this.regCapital = regCapital;
    }

    @Column(name = "bg_addr")
    public String getBgAddr() {
        return bgAddr;
    }

    public void setBgAddr(String bgAddr) {
        this.bgAddr = bgAddr;
    }

    @Column(name = "linkman_name")
    public String getLinkManName() {
        return linkManName;
    }

    public void setLinkManName(String linkManName) {
        this.linkManName = linkManName;
    }

    @Column(name = "linkman_phone")
    public String getLinkManPhone() {
        return linkManPhone;
    }

    public void setLinkManPhone(String linkManPhone) {
        this.linkManPhone = linkManPhone;
    }

    @Column(name = "linkman_email")
    public String getLinkManEmail() {
        return linkManEmail;
    }

    public void setLinkManEmail(String linkManEmail) {
        this.linkManEmail = linkManEmail;
    }

    @Column(name = "is_effect")
    public Boolean getEffect() {
        return effect;
    }

    public void setEffect(Boolean effect) {
        this.effect = effect;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY,mappedBy = "agencyBase")
    @Where(clause = "is_deleted = 0")
    public List<AgencyQualification> getQualificationList() {
        return qualificationList;
    }

    public void setQualificationList(List<AgencyQualification> qualificationList) {
        this.qualificationList = qualificationList;
    }

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY,mappedBy = "agencyBase")
    @Where(clause = "is_deleted = 0")
    public List<AuthorizedPersonnel> getAuthorizedPersonnels() {
        return authorizedPersonnels;
    }

    public void setAuthorizedPersonnels(List<AuthorizedPersonnel> authorizedPersonnels) {
        this.authorizedPersonnels = authorizedPersonnels;
    }

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY,mappedBy = "agencyBase")
    @Where(clause = "is_deleted = 0")
    public List<TechnicianPersonnel> getTechnicianPersonnels() {
        return technicianPersonnels;
    }

    public void setTechnicianPersonnels(List<TechnicianPersonnel> technicianPersonnels) {
        this.technicianPersonnels = technicianPersonnels;
    }

    @OneToOne
    @JoinColumn(name = "review_info_id")
    public AgencyReviewInfo getAgencyReviewInfo() {
        return agencyReviewInfo;
    }

    public void setAgencyReviewInfo(AgencyReviewInfo agencyReviewInfo) {
        this.agencyReviewInfo = agencyReviewInfo;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "update_date")
    public Date getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Date updateDate) {
        this.updateDate = updateDate;
    }

    @Column(name = "id_card_type")
    public String getIdCardType() {
        return idCardType;
    }

    public void setIdCardType(String idCardType) {
        this.idCardType = idCardType;
    }

    @Column(name = "id_card_no")
    public String getIdCardNo() {
        return idCardNo;
    }

    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }

    @Column(name = "currency")
    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    @Column(name = "validity_end_date")
    public String getValidityEndDate() {
        return validityEndDate;
    }

    public void setValidityEndDate(String validityEndDate) {
        this.validityEndDate = validityEndDate;
    }

    @Column(name = "company_profile",length = 512)
    public String getCompanyProfile() {
        return companyProfile;
    }

    public void setCompanyProfile(String companyProfile) {
        this.companyProfile = companyProfile;
    }

    @Column(name = "business_scope",length = 512)
    public String getBusinessScope() {
        return businessScope;
    }

    public void setBusinessScope(String businessScope) {
        this.businessScope = businessScope;
    }

    @Column(name = "register_region")
    public String getRegisterRegion() {
        return registerRegion;
    }

    public void setRegisterRegion(String registerRegion) {
        this.registerRegion = registerRegion;
    }

    @Column(name = "register_email")
    public String getRegisterEmail() {
        return registerEmail;
    }

    public void setRegisterEmail(String registerEmail) {
        this.registerEmail = registerEmail;
    }

    @Column(name = "register_addr")
    public String getRegisterAddr() {
        return registerAddr;
    }

    public void setRegisterAddr(String registerAddr) {
        this.registerAddr = registerAddr;
    }

    @Column(name = "register_dept_area")
    public String getRegisterDeptArea() {
        return registerDeptArea;
    }

    public void setRegisterDeptArea(String registerDeptArea) {
        this.registerDeptArea = registerDeptArea;
    }

    @Column(name = "register_dept")
    public String getRegisterDept() {
        return registerDept;
    }

    public void setRegisterDept(String registerDept) {
        this.registerDept = registerDept;
    }

    @Column(name = "office_region_area")
    public String getOfficeRegionArea() {
        return officeRegionArea;
    }

    public void setOfficeRegionArea(String officeRegionArea) {
        this.officeRegionArea = officeRegionArea;
    }

    @Column(name = "office_email")
    public String getOfficeEmail() {
        return officeEmail;
    }

    public void setOfficeEmail(String officeEmail) {
        this.officeEmail = officeEmail;
    }

    @Column(name = "fixed_telephone")
    public String getFixedTelephone() {
        return fixedTelephone;
    }

    public void setFixedTelephone(String fixedTelephone) {
        this.fixedTelephone = fixedTelephone;
    }

    @Column(name = "fax")
    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    @Column(name = "organization_code")
    public String getOrganizationCode() {
        return organizationCode;
    }

    public void setOrganizationCode(String organizationCode) {
        this.organizationCode = organizationCode;
    }

    @Column(name = "web_site")
    public String getWebSite() {
        return webSite;
    }

    public void setWebSite(String webSite) {
        this.webSite = webSite;
    }

    @Column(name = "agency_state")
    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @Column(name = "completion")
    public String getCompletion() {
        return completion;
    }

    public void setCompletion(String completion) {
        this.completion = completion;
    }

    @Column(name = "star_rating")
    public String getStarRating() {
        return starRating;
    }

    public void setStarRating(String starRating) {
        this.starRating = starRating;
    }
}
