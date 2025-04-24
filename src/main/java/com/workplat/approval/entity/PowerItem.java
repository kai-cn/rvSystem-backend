package com.workplat.approval.entity;


import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * 部门行政权力事项清单
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-19 11:50
 **/
@Entity
@Table(name = "CONF_DEPT_QL_INF")
public class PowerItem {

    private String id;
    /**
     * 部门权力事项内部PARENT_ID
     */
    private String parentId;
    /**
     * 权力类型代码
     * 见代码字典“权力类型”，单选
     */
    private String powerType;
    /**
     * 权力基本编码
     * 10位基本码,参照发文《江苏省行政权力事项编码规则》
     */
    private String powerCode;
    /**
     * 事项编码
     * 32位事项编码后台自动生成
     */
    private String itemCode;
    /**
     * 权力名称
     */
    private String itemName;
    /**
     * 事项名称简称
     * 为了方便取号机以及大屏展示使用，可以给事项名称取相应的简称
     */
    private String itemShortName;
    /**
     * 实施主体
     * 见代码字典“机构部门”，单选
     */
    private String implementSubject;
    /**
     * 实施主体性质
     * 见代码字典“实施主体性质”，单选
     */
    private String implementSubjectNature;
    /**
     * 委托机关
     * 委托机关(当实施主体性质为受委托时填写)
     */
    private String entrustName;
    /**
     * 实施主体行政区划代码
     */
    private String deptAreano;
    /**
     * 实施主体组织机构代码/统一信用代码
     */
    private String deptOrganization;
    /**
     * 设定依据(非行政处罚时为必填项)
     */
    private String byLow;
    /**
     * 行使层级
     * 见代码字典表”行使层级”，可多选，用逗号隔开
     */
    private String useLevel;
    /**
     * 行使层级部门及内容
     */
    private String useLevelContent;
    /**
     * 用来确定分类关联关系字段
     */
    private String classifyValue;
    /**
     * 备注
     */
    private String remark;
    /**
     * 事项行使状态
     * 见代码字典“行使状态”，单选
     */
    private String itemStatus;
    /**
     * 生效时间
     * 时间精确到时分秒
     */
    private Date effectTime;
    /**
     * 取消时间
     * 时间精确到时分秒
     */
    private Date abolishTime;
    /**
     * 取消原因
     * 见代码字典“取消原因”，单选
     */
    private String abolishReason;
    /**
     * 取消具体原因
     */
    private String abolishReasonRemark;
    /**
     * 版本
     * 对于变更的事项，需要提供变更版本记录
     * 从0数值开始编写，每变更一次+1，页面显示V+版本
     */
    private String version;
    /**
     * 创建时间
     */
    private Date createDateTime;
    /**
     * 是否是审核转报事项
     * 1是，0否
     */
    private String auditTransfer;
    /**
     * 审核转报类型
     * 1转报国家部委；2转报省级机关；3转报市级机关
     */
    private String auditTransferType;
    /**
     * 是否国务院、省政府部门公开的事项
     * 1是，0否
     */
    private String publicItem;
    /**
     * 是否进驻政务大厅
     * 1是，0否
     */
    private String govHall;
    private String updateType;
    /**
     * 是否本地权力事项（本地/省网）
     */
    private boolean localData;

    /**
     * 权力子项数量
     */
    private String qlSubCount;

    /**
     * 业务项
     */
    private List<PowerBusiness> powerBusinessList;

    /**
     * 是否系统内办理false不是/true是
     */
    private boolean sysHandle = false;

    /**
     * 省网事项类型（字典）
     */
    private String swTaskType;

    /**
     * 省网行使层级（字典）
     */
    private String swUseLevel;

    /**
     * 省网事项状态（1-在用，2-暂停，3-取消）
     */
    private String swTaskState;

    /**
     * 省网事项版本
     */
    private Integer swTaskVersion;

    /**
     * 基本编码
     */
    private String taskCode;

    /**
     * 计划生效日期
     */
    private Date effectPlan;

    /**
     * 计划取消日期
     */
    private Date cancelPlan;

    /**
     * 版本标识  目录版本唯一标识，此值在版本变更中不会改变
     */
    private String catalogId;

    /**
     * 业务条线编码
     */
    private String businessCodes;

    /**
     * 排序号
     */
    private Integer orderNumber;

    /**
     * 公共服务分类
     */
    private String publicType;

    /**
     * 增补依据
     */
    private String addBasis;

    /**
     * 行使层级国家填写内容
     */
    private String userLevelNatC;

    /**
     * 行使层级省级填写内容
     */
    private String userLevelProC;

    /**
     * 行使层级市级填写内容
     */
    private String useLevelCityC;

    /**
     * 行使层级县级填写内容
     */
    private String useLevelCountyC;

    /**
     * 条线分类具体内容
     */
    private String qlClassName;

    /**
     * 服务内容
     */
    private String gfwContent;

    /**
     * 服务方式（1-依申请服务，2-主动服务）
     */
    private String gfwMode;

    /**
     * 服务领域
     */
    private String gfwRange;

    /**
     * 目录编码  目录老的编码（星网）
     */
    private String xwTaskCode;

    /**
     * 同步时间
     */
    private Date syncDate;

    /**
     * 同步区域代码
     */
    private String syncAreaCode;

    /**
     * 同步部门标识
     */
    private String syncOuGuid;

    /**
     * 同步类型（I-新增，U-修改，D-删除）
     */
    private String swSyncSign;

    /**
     * 本地、老数据 为0 新点为1
     */
    private String dataType;

    /**
     * 基本实施编码
     */
    private String catalogCode;

    /**
     * 实施主体编码
     */
    private String deptCode;

    @Id
    @GeneratedValue(generator = "system-uuid")
    @GenericGenerator(name = "system-uuid", strategy = "com.workplat.approval.commons.GUIDStringGenerator")
    @Column(name = "IDDEPT_QL_INF", length = 32)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Column(name = "QL_SHORT_NAME", length = 4000)
    public String getItemShortName() {
        return itemShortName;
    }

    public void setItemShortName(String itemShortName) {
        this.itemShortName = itemShortName;
    }

    @Column(name = "QL_NAME", length = 4000)
    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    @Column(name = "DEPT_QL_REG_NO", length = 35)
    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    @Column(name = "QL_STATE", length = 1)
    public String getItemStatus() {
        return itemStatus;
    }

    public void setItemStatus(String itemStatus) {
        this.itemStatus = itemStatus;
    }

    @Column(name = "DEPT_ID", length = 32)
    public String getImplementSubject() {
        return implementSubject;
    }

    public void setImplementSubject(String implementSubject) {
        this.implementSubject = implementSubject;
    }

    @Column(name = "QL_DEPSTATE", length = 1)
    public String getImplementSubjectNature() {
        return implementSubjectNature;
    }

    public void setImplementSubjectNature(String implementSubjectNature) {
        this.implementSubjectNature = implementSubjectNature;
    }

    @Column(name = "START_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getEffectTime() {
        return effectTime;
    }

    public void setEffectTime(Date effectTime) {
        this.effectTime = effectTime;
    }

    @Column(name = "END_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getAbolishTime() {
        return abolishTime;
    }

    public void setAbolishTime(Date abolishTime) {
        this.abolishTime = abolishTime;
    }

    @Column(name = "QL_VERSION", length = 50)
    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @Column(name = "CREATE_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getCreateDateTime() {
        return createDateTime;
    }

    public void setCreateDateTime(Date createDateTime) {
        this.createDateTime = createDateTime;
    }

    @Column(name = "ENTRUST_NAME", length = 200)
    public String getEntrustName() {
        return entrustName;
    }

    public void setEntrustName(String entrustName) {
        this.entrustName = entrustName;
    }

    @Column(name = "DEPT_AREANO", length = 12)
    public String getDeptAreano() {
        return deptAreano;
    }

    public void setDeptAreano(String deptAreano) {
        this.deptAreano = deptAreano;
    }

    @Column(name = "DEPT_ORGANIZATION", length = 50)
    public String getDeptOrganization() {
        return deptOrganization;
    }

    public void setDeptOrganization(String deptOrganization) {
        this.deptOrganization = deptOrganization;
    }

    @Lob
    @Column(name = "QL_BY_LAW", columnDefinition = "CLOB")
    public String getByLow() {
        return byLow;
    }

    public void setByLow(String byLow) {
        this.byLow = byLow;
    }

    @Column(name = "USE_LEVEL", length = 32)
    public String getUseLevel() {
        return useLevel;
    }

    public void setUseLevel(String useLevel) {
        this.useLevel = useLevel;
    }

    @Column(name = "USE_LEVEL_C", length = 4000)
    public String getUseLevelContent() {
        return useLevelContent;
    }

    public void setUseLevelContent(String useLevelContent) {
        this.useLevelContent = useLevelContent;
    }

    @Column(name = "IDNEW_QL_INF", length = 32)
    public String getClassifyValue() {
        return classifyValue;
    }

    public void setClassifyValue(String classifyValue) {
        this.classifyValue = classifyValue;
    }

    @Column(name = "REMAER", length = 4000)
    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }


    @Column(name = "END_REASON", length = 1)
    public String getAbolishReason() {
        return abolishReason;
    }

    public void setAbolishReason(String abolishReason) {
        this.abolishReason = abolishReason;
    }

    @Column(name = "END_REASON_REMARK", length = 1000)
    public String getAbolishReasonRemark() {
        return abolishReasonRemark;
    }

    public void setAbolishReasonRemark(String abolishReasonRemark) {
        this.abolishReasonRemark = abolishReasonRemark;
    }

    @Column(name = "DEPT_QL_PARENT_ID", length = 32)
    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    @Column(name = "QL_KIND", length = 32)
    public String getPowerType() {
        return powerType;
    }

    public void setPowerType(String powerType) {
        this.powerType = powerType;
    }

    @Column(name = "QL_REG_NO", length = 18)
    public String getPowerCode() {
        return powerCode;
    }

    public void setPowerCode(String powerCode) {
        this.powerCode = powerCode;
    }

    @Column(name = "IF_AUDIT_TRANSFER", length = 1)
    public String getAuditTransfer() {
        return auditTransfer;
    }

    public void setAuditTransfer(String auditTransfer) {
        this.auditTransfer = auditTransfer;
    }

    @Column(name = "AUDIT_TRANSFER_TYPE", length = 1)
    public String getAuditTransferType() {
        return auditTransferType;
    }

    public void setAuditTransferType(String auditTransferType) {
        this.auditTransferType = auditTransferType;
    }

    @Column(name = "IF_N_P_PUBLIC", length = 1)
    public String getPublicItem() {
        return publicItem;
    }

    public void setPublicItem(String publicItem) {
        this.publicItem = publicItem;
    }

    @Column(name = "IF_ENTER_GOV_HALL", length = 1)
    public String getGovHall() {
        return govHall;
    }

    public void setGovHall(String govHall) {
        this.govHall = govHall;
    }

    @Column(name = "UPDATE_TYPE", length = 1)
    public String getUpdateType() {
        return updateType;
    }

    public void setUpdateType(String updateType) {
        this.updateType = updateType;
    }

    @Column(name = "QL_SUB_COUNT ", length = 4)
    public String getQlSubCount() {
        return qlSubCount;
    }

    public void setQlSubCount(String qlSubCount) {
        this.qlSubCount = qlSubCount;
    }

    @OneToMany(mappedBy = "item", cascade = {CascadeType.ALL}, fetch     = FetchType.LAZY)
    @Where(clause = "UPDATE_TYPE in('1','2') AND YW_STATE = 'A'")
    @OrderBy("businessSerial ASC")
    public List<PowerBusiness> getPowerBusinessList() {
        return powerBusinessList;
    }

    public void setPowerBusinessList(List<PowerBusiness> powerBusinessList) {
        this.powerBusinessList = powerBusinessList;
    }

    @Column(name = "is_sys_handle", nullable = false)
    public boolean isSysHandle() {
        return sysHandle;
    }

    public void setSysHandle(boolean sysHandle) {
        this.sysHandle = sysHandle;
    }

    @Column(name = "is_local_data")
    public boolean isLocalData() {
        return localData;
    }

    public void setLocalData(boolean localData) {
        this.localData = localData;
    }

    @Column(name = "sw_task_type")
    public String getSwTaskType() {
        return swTaskType;
    }

    public void setSwTaskType(String swTaskType) {
        this.swTaskType = swTaskType;
    }

    @Column(name = "sw_use_level")
    public String getSwUseLevel() {
        return swUseLevel;
    }

    public void setSwUseLevel(String swUseLevel) {
        this.swUseLevel = swUseLevel;
    }

    @Column(name = "sw_task_state")
    public String getSwTaskState() {
        return swTaskState;
    }

    public void setSwTaskState(String swTaskState) {
        this.swTaskState = swTaskState;
    }

    @Column(name = "sw_task_version")
    public Integer getSwTaskVersion() {
        return swTaskVersion;
    }

    public void setSwTaskVersion(Integer swTaskVersion) {
        this.swTaskVersion = swTaskVersion;
    }

    @Column(name = "task_code")
    public String getTaskCode() {
        return taskCode;
    }

    public void setTaskCode(String taskCode) {
        this.taskCode = taskCode;
    }

    @Column(name = "effect_plan")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getEffectPlan() {
        return effectPlan;
    }

    public void setEffectPlan(Date effectPlan) {
        this.effectPlan = effectPlan;
    }

    @Column(name = "cancel_plan")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getCancelPlan() {
        return cancelPlan;
    }

    public void setCancelPlan(Date cancelPlan) {
        this.cancelPlan = cancelPlan;
    }

    @Column(name = "catalog_id")
    public String getCatalogId() {
        return catalogId;
    }

    public void setCatalogId(String catalogId) {
        this.catalogId = catalogId;
    }

    @Column(name = "business_codes")
    public String getBusinessCodes() {
        return businessCodes;
    }

    public void setBusinessCodes(String businessCodes) {
        this.businessCodes = businessCodes;
    }

    @Column(name = "order_number")
    public Integer getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(Integer orderNumber) {
        this.orderNumber = orderNumber;
    }

    @Column(name = "public_type")
    public String getPublicType() {
        return publicType;
    }

    public void setPublicType(String publicType) {
        this.publicType = publicType;
    }

    @Column(name = "add_basis", length = 4000)
    public String getAddBasis() {
        return addBasis;
    }

    public void setAddBasis(String addBasis) {
        this.addBasis = addBasis;
    }

    @Column(name = "user_level_nat_c", length = 4000)
    public String getUserLevelNatC() {
        return userLevelNatC;
    }

    public void setUserLevelNatC(String userLevelNatC) {
        this.userLevelNatC = userLevelNatC;
    }

    @Column(name = "user_level_pro_c", length = 4000)
    public String getUserLevelProC() {
        return userLevelProC;
    }

    public void setUserLevelProC(String userLevelProC) {
        this.userLevelProC = userLevelProC;
    }

    @Column(name = "use_level_city_c", length = 4000)
    public String getUseLevelCityC() {
        return useLevelCityC;
    }

    public void setUseLevelCityC(String useLevelCityC) {
        this.useLevelCityC = useLevelCityC;
    }

    @Lob
    @Column(name = "use_level_county_c", columnDefinition = "CLOB")
    public String getUseLevelCountyC() {
        return useLevelCountyC;
    }

    public void setUseLevelCountyC(String useLevelCountyC) {
        this.useLevelCountyC = useLevelCountyC;
    }

    @Column(name = "ql_class_name")
    public String getQlClassName() {
        return qlClassName;
    }

    public void setQlClassName(String qlClassName) {
        this.qlClassName = qlClassName;
    }

    @Lob
    @Column(name = "g_fw_content", columnDefinition = "CLOB")
    public String getGfwContent() {
        return gfwContent;
    }

    public void setGfwContent(String gfwContent) {
        this.gfwContent = gfwContent;
    }

    @Column(name = "g_fw_mode")
    public String getGfwMode() {
        return gfwMode;
    }

    public void setGfwMode(String gfwMode) {
        this.gfwMode = gfwMode;
    }

    @Column(name = "g_fw_range")
    public String getGfwRange() {
        return gfwRange;
    }

    public void setGfwRange(String gfwRange) {
        this.gfwRange = gfwRange;
    }

    @Column(name = "xw_task_code")
    public String getXwTaskCode() {
        return xwTaskCode;
    }

    public void setXwTaskCode(String xwTaskCode) {
        this.xwTaskCode = xwTaskCode;
    }

    @Column(name = "sync_date")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getSyncDate() {
        return syncDate;
    }

    public void setSyncDate(Date syncDate) {
        this.syncDate = syncDate;
    }

    @Column(name = "sync_area_code")
    public String getSyncAreaCode() {
        return syncAreaCode;
    }

    public void setSyncAreaCode(String syncAreaCode) {
        this.syncAreaCode = syncAreaCode;
    }

    @Column(name = "sync_ou_guid")
    public String getSyncOuGuid() {
        return syncOuGuid;
    }

    public void setSyncOuGuid(String syncOuGuid) {
        this.syncOuGuid = syncOuGuid;
    }

    @Column(name = "sw_sync_sign")
    public String getSwSyncSign() {
        return swSyncSign;
    }

    public void setSwSyncSign(String swSyncSign) {
        this.swSyncSign = swSyncSign;
    }

    @Column(name = "data_type", columnDefinition = "varchar(5) default '0'")
    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    @Column(name = "catalog_code")
    public String getCatalogCode() {
        return catalogCode;
    }

    public void setCatalogCode(String catalogCode) {
        this.catalogCode = catalogCode;
    }

    @Column(name = "dept_code")
    public String getDeptCode() {
        return deptCode;
    }

    public void setDeptCode(String deptCode) {
        this.deptCode = deptCode;
    }
}
