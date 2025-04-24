package com.workplat.imall.entity.projectmanage;

import com.workplat.approval.entity.BaseEntity;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;

import javax.persistence.*;
import java.util.Date;

/**
 * 项目发布
 */
@Entity
@Table(name = "imall_project_public")
public class ProjectPublic extends BaseEntity {

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目地址
     */
    private String projectAddress;

    /**
     * 项目单位
     */
    private String projectUnit;

    /**
     * 项目单位联系人
     */
    private String unitLinkMan;

    /**
     * 项目单位联系人电话
     */
    private String unitLinkManPhone;

    /**
     * 项目概算金额
     */
    private String estimatedAmount;

    /**
     * 项目预算金额
     */
    private String budgetAmount;

    /**
     * 项目结算金额
     */
    private String settlementAmount;

    /**
     * 总投资额
     */
    private String totalInvestment;


    /**
     * 项目建设内容
     */
    private String constructionContent;

    /**
     * 项目编码
     */
    private String projectNumber;

    /**
     * 土地/建筑面积
     */
    private String area;


    /**
     * 服务采购编号
     */
    private String purchaseNumber;

    /**
     * 服务类型（资质跟节点）
     */
    private Qualification qualification;

    /**
     * 资质等级
     */
    private String qualificationLevel;

    /**
     * 资质要求说明
     */
    private String qualificationRequire;

    /**
     * 服务金额
     */
    private String serviceAmount;

    /**
     * 服务金额说明
     */
    private String serviceAmountExplain;

    /**
     * 付款方式
     */
    private String payType;

    /**
     * 合同约定完成时限单位
     */
    private String timeUnit;

    /**
     * 合同约定完成时限
     */
    private String  completeTimeLimit;

    /**
     * 合同完成说明
     */
    private String completeExplain;

    /**
     * 服务内容
     */
    private String serviceContent;

    /**
     * 备注
     */
    private String remark;

    /**
     * 选取中介方式
     */
    private String selectionMode;

    /**
     * 排除的中介机构的id
     */
    private String agencyIds;


    /**
     * 关联项目表
     */
    private AgencyRegisterBase agencyRegisterBase;

    /**
     * 是否编辑完成(默认草稿)
     */
    private Boolean editCompleted = false;

    /**
     * 状态，（0|无效，1|有效）
     */
    private Boolean effect = false;

    /**
     * 状态（等待选取结果:0,
     *      进行中:1,
     *      已结束:2，
     *      签约: 3，
     *      逾期:4,
     *      已终止:5）
     */
    private String state = "0";

    /**
     * 是否删除（1|是，0|否）
     */
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 选取项目时间
     */
    private Date selectTime;

    /**
     * 关联项目审核表
     */
    private ProjectPublicAudit projectPublicAudit;

    /**
     * 关联中介事项
     */
    private AgencyItem agencyItem;

    /**
     * 直接选取的中介机构
     */
    private String directAgencyId;

    /**
     * 中介机构上传合同即可确定合同生效时间
     */
    private Date effectTime;

    /**
     * 项目完结时间
     */
    private Date finishTime;

    /**
     *
     * 是否指定本地机构
     */
    private Boolean isLocalCompany;

    /**
     *
     * 是否指定已备案机构
     */
    private Boolean isRecordedCompany;

    /**
     * 推迟天数
     */
    private String delayDay;

    /***
     * 项目终止原因
     * @return
     */
    private String terminateReason;

    /***
     * 项目终止时间
     * @return
     */
    private Date terminateDate;

    /**
     * 推送状态（0成功，1失败）
     */
    private String pushState;

    /**
     * 逾期次数
     */
    private Integer expireTimes;

    /***
     * 是否显示中选机构信息
     */
    private Boolean showSelectInfo;

    /**
     * 项目所需机构星级
     */
    private String starRating;

    private Boolean preferential = false;

    @Column(name = "star_rating")
    public String getStarRating() {
        return starRating;
    }

    public void setStarRating(String starRating) {
        this.starRating = starRating;
    }

    @Column(name = "show_select_info")
    public Boolean getShowSelectInfo() {
        return showSelectInfo;
    }

    public void setShowSelectInfo(Boolean showSelectInfo) {
        this.showSelectInfo = showSelectInfo;
    }

    @Column(name = "expire_times",columnDefinition = "int default 0")
    public Integer getExpireTimes() {
        return expireTimes;
    }

    public void setExpireTimes(Integer expireTimes) {
        this.expireTimes = expireTimes;
    }

    @Column(name = "terminate_reason" )
    public String getTerminateReason() {
        return terminateReason;
    }

    public void setTerminateReason(String terminateReason) {
        this.terminateReason = terminateReason;
    }

    @Column(name = "terminate_date")
    public Date getTerminateDate() {
        return terminateDate;
    }

    public void setTerminateDate(Date terminateDate) {
        this.terminateDate = terminateDate;
    }

    @Column(name = "is_local_company")
    public Boolean getLocalCompany() {
        return isLocalCompany;
    }

    @Transient
    public Boolean getIsLocalCompany() {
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

    @Column(name = "project_name")
    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    @Column(name = "project_address")
    public String getProjectAddress() {
        return projectAddress;
    }

    public void setProjectAddress(String projectAddress) {
        this.projectAddress = projectAddress;
    }

    @Column(name = "project_unit")
    public String getProjectUnit() {
        return projectUnit;
    }

    public void setProjectUnit(String projectUnit) {
        this.projectUnit = projectUnit;
    }

    @Column(name = "unit_link_man")
    public String getUnitLinkMan() {
        return unitLinkMan;
    }

    public void setUnitLinkMan(String unitLinkMan) {
        this.unitLinkMan = unitLinkMan;
    }
    @Column(name = "unit_link_man_phone")
    public String getUnitLinkManPhone() {
        return unitLinkManPhone;
    }

    public void setUnitLinkManPhone(String unitLinkManPhone) {
        this.unitLinkManPhone = unitLinkManPhone;
    }

    @Column(name = "estimated_amount")
    public String getEstimatedAmount() {
        return estimatedAmount;
    }

    public void setEstimatedAmount(String estimatedAmount) {
        this.estimatedAmount = estimatedAmount;
    }

    @Column(name = "budget_amount")
    public String getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(String budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    @Column(name = "settlement_amount")
    public String getSettlementAmount() {
        return settlementAmount;
    }

    public void setSettlementAmount(String settlementAmount) {
        this.settlementAmount = settlementAmount;
    }

    @Column(name = "total_investment")
    public String getTotalInvestment() {
        return totalInvestment;
    }

    public void setTotalInvestment(String totalInvestment) {
        this.totalInvestment = totalInvestment;
    }

    @Column(name = "construction_content")
    public String getConstructionContent() {
        return constructionContent;
    }

    public void setConstructionContent(String constructionContent) {
        this.constructionContent = constructionContent;
    }

    @Column(name = "project_number")
    public String getProjectNumber() {
        return projectNumber;
    }

    public void setProjectNumber(String projectNumber) {
        this.projectNumber = projectNumber;
    }

    @Column(name = "area")
    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    @Column(name = "purchase_number")
    public String getPurchaseNumber() {
        return purchaseNumber;
    }

    public void setPurchaseNumber(String purchaseNumber) {
        this.purchaseNumber = purchaseNumber;
    }

    @OneToOne
    @JoinColumn(name = "qualification_id")
    public Qualification getQualification() {
        return qualification;
    }

    public void setQualification(Qualification qualification) {
        this.qualification = qualification;
    }

    @Column(name = "qualification_level")
    public String getQualificationLevel() {
        return qualificationLevel;
    }

    public void setQualificationLevel(String qualificationLevel) {
        this.qualificationLevel = qualificationLevel;
    }

    @Column(name = "qualification_require")
    public String getQualificationRequire() {
        return qualificationRequire;
    }

    public void setQualificationRequire(String qualificationRequire) {
        this.qualificationRequire = qualificationRequire;
    }

    @Column(name = "service_amount")
    public String getServiceAmount() {
        return serviceAmount;
    }

    public void setServiceAmount(String serviceAmount) {
        this.serviceAmount = serviceAmount;
    }

    @Column(name = "Service_amount_explain")
    public String getServiceAmountExplain() {
        return serviceAmountExplain;
    }

    public void setServiceAmountExplain(String serviceAmountExplain) {
        this.serviceAmountExplain = serviceAmountExplain;
    }

    @Column(name = "pay_type")
    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    @Column(name = "time_unit")
    public String getTimeUnit() {
        return timeUnit;
    }

    public void setTimeUnit(String timeUnit) {
        this.timeUnit = timeUnit;
    }

    @Column(name = "complete_time_limit")
    public String getCompleteTimeLimit() {
        return completeTimeLimit;
    }

    public void setCompleteTimeLimit(String completeTimeLimit) {
        this.completeTimeLimit = completeTimeLimit;
    }

    @Column(name = "complete_explain")
    public String getCompleteExplain() {
        return completeExplain;
    }

    public void setCompleteExplain(String completeExplain) {
        this.completeExplain = completeExplain;
    }

    @Column(name = "service_content")
    public String getServiceContent() {
        return serviceContent;
    }

    public void setServiceContent(String serviceContent) {
        this.serviceContent = serviceContent;
    }

    @Column(name = "remark")
    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Column(name = "selection_mode")
    public String getSelectionMode() {
        return selectionMode;
    }

    public void setSelectionMode(String selectionMode) {
        this.selectionMode = selectionMode;
    }

    @Column(name = "agencyIds")
    public String getAgencyIds() {
        return agencyIds;
    }

    public void setAgencyIds(String agencyIds) {
        this.agencyIds = agencyIds;
    }

    @OneToOne
    @JoinColumn(name = "register_base_id")
    public AgencyRegisterBase getAgencyRegisterBase() {
        return agencyRegisterBase;
    }

    public void setAgencyRegisterBase(AgencyRegisterBase agencyRegisterBase) {
        this.agencyRegisterBase = agencyRegisterBase;
    }


    @Column(name = "edit_completed")
    public Boolean getEditCompleted() {
        return editCompleted;
    }

    public void setEditCompleted(Boolean editCompleted) {
        this.editCompleted = editCompleted;
    }




    @Column(name = "state")
    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @OneToOne
    @JoinColumn(name = "public_audit_id")
    public ProjectPublicAudit getProjectPublicAudit() {
        return projectPublicAudit;
    }

    public void setProjectPublicAudit(ProjectPublicAudit projectPublicAudit) {
        this.projectPublicAudit = projectPublicAudit;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "is_effect")
    public Boolean getEffect() {
        return effect;
    }

    public void setEffect(Boolean effect) {
        this.effect = effect;
    }

    @OneToOne
    @JoinColumn(name = "agency_item_id")
    public AgencyItem getAgencyItem() {
        return agencyItem;
    }

    public void setAgencyItem(AgencyItem agencyItem) {
        this.agencyItem = agencyItem;
    }

    @Column(name = "select_time")
    public Date getSelectTime() {
        return selectTime;
    }

    public void setSelectTime(Date selectTime) {
        this.selectTime = selectTime;
    }

    @Column(name = "direct_agency_id")
    public String getDirectAgencyId() {
        return directAgencyId;
    }

    public void setDirectAgencyId(String directAgencyId) {
        this.directAgencyId = directAgencyId;
    }

    @Column(name = "effect_time")
    public Date getEffectTime() {
        return effectTime;
    }

    public void setEffectTime(Date effectTime) {
        this.effectTime = effectTime;
    }

    @Column(name = "finish_time")
    public Date getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(Date finishTime) {
        this.finishTime = finishTime;
    }

    @Column(name = "delay_day")
    public String getDelayDay() {
        return delayDay;
    }

    public void setDelayDay(String delayDay) {
        this.delayDay = delayDay;
    }

    @Column(name = "push_state")
    public String getPushState() {
        return pushState;
    }

    public void setPushState(String pushState) {
        this.pushState = pushState;
    }

    @Column(name = "preferential")
    public Boolean getPreferential() {
        return preferential;
    }

    public void setPreferential(Boolean preferential) {
        this.preferential = preferential;
    }
}
