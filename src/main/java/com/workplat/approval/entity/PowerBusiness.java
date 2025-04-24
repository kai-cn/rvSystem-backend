package com.workplat.approval.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * 部门行政权力业务表
 */
@Entity
@Table(name = "CONF_DEPT_YW_INF")
public class PowerBusiness {

    private String id;

    /**
     * 对应权力事项
     */
    private PowerItem item;

    /**
     * 业务序号
     */
    private String businessSerial;

    /**
     * 业务编码
     */
    private String businessCode;

    /**
     * 业务名称
     */
    private String businessName;

    /**
     * 办件类型
     * J即办件,C承诺件
     */
    private String businessType;

    /**
     * 行使层级内容
     */
    private String useLevelContent;

    /**
     * 是否委托行使
     * TRUE：是、FALSE：否
     */
    private String entrust;

    /**
     * 受委托机构
     */
    private String entrustName;

    /**
     * 委托书
     * 通过该字段获取文件夹的文件展示，只有一个文件夹子
     */
    private String entrustFile;

    /**
     * 受理机构
     * 见代码字典“机构部门”，单选
     */
    private String acceptDept;

    /**
     * 决定机构
     */
    private String decideDept;

    /**
     * 其他共同办理部门
     * 见字典“机构部门”，可多选，用逗号隔开。若空，请展示“无其他共同办理部门”
     */
    private String assistDept;

    /**
     * 其他共同办理处室
     * 用逗号隔开。若无，请填写“无其他共同办理处室”
     */
    private String assistOffice;

    /**
     * 行政相对人性质
     * 见代码字典“行政相对人性质”，可多选，用逗号隔开
     */
    private String objectNature;

    /**
     * 行政相对人权利和义务
     * 可注明查询或查看行政相对人权利和义务的途径
     */
    private String objectRemark;

    /**
     * 承诺办结期限
     */
    private String promiseLimit;

    /**
     * 承诺办结期限单位
     * 见代码字典“时间类型”，单选
     */
    private String promiseLimitUnit;

    /**
     * 法定办结期限
     */
    private String lowLimit;

    /**
     * 法定办结期限单位
     * 见代码字典“时间类型”，单选
     */
    private String lowLimitUnit;

    /**
     * 咨询方式
     * 应注明电话、信件、邮件等多种咨询方式。号码前加上区号，如有多个用逗号隔开，如025-85085323、……
     */
    private String consultWay;

    /**
     * 办理进程及结果查询途径
     */
    private String searchWay;

    /**
     * 监督投诉渠道
     */
    private String superviseWay;

    /**
     * 网上办理链接
     */
    private String handleLink;

    /**
     * 办公地址
     * 事项办理的详细地址，如:南京市XX区XX路XX号。接收申请材料办公地点与审批结果送达办公地点不一致的分别填写
     */
    private String handlePlace;

    /**
     * 办公时间
     * 与办公地址对应，对办理接待时间作详细说明。如：上午8:30-11:30，下午13:30-17:00。如果冬夏接待时间不同，则夏季：上午8:30-11:30，下午13:30-17:00；冬季：上午8:30-11:00，下午13:00-17:00。如有特殊时间要求请详细描述
     */
    private String handleTime;

    /**
     * 业务设定依据
     */
    private String byLow;

    /**
     * 申请条件
     * 应注明提出申请之前行政相对人需具备的条件。用序号一、二、三、……分别说明。如：一、年龄在25周岁以上；二、户籍地在杭州；三、工作满三年、……
     */
    private String condition;

    /**
     * 禁止性规定
     */
    private String prohibitLaw;

    /**
     * 数量限制
     * 说明。1无数量限制 2有数量限制
     */
    private String limitNum;

    /**
     * 数量限制具体内容
     * 如果有数量限制，应注明“有数量限制”，并标出月限额和年限额。如果无法标出月限额、年限额，应注明查询的途径或数量设定的出处。
     */
    private String limitNumContent;

    /**
     * 是否收费
     * 是否收费(1：是、0：否)
     */
    private String charge;

    /**
     * 行政程序
     * 只有C类行政强制，行政裁决，行政征收，行政征用时必填
     */
    private String procedure;

    /**
     * 审批结果通知方式和送达方式/处罚结果送达方式/结果送达方式
     */
    private String resultSendMode;

    /**
     * 是否支持物流快递
     * 1：是、0：否
     */
    private String express;

    /**
     * 物流快递内容
     * 1：申报材料快递
     * 2：证照批文快递
     * 支持多选，多个用逗号隔开
     */
    private String expressContent;

    /**
     * 快递送达方式
     * 1：EMS快递
     * 2：自取
     * 支持多选，多个用逗号隔开
     */
    private String expressType;

    /**
     * 快递费用
     * 1．受理机关承担
     * 2．申请人承担
     */
    private String expressFee;

    /**
     * 快递费用说明
     * 对于快递收取费用金额的具体说明
     */
    private String expressFeeRemark;

    /**
     * 涉及的中介服务
     * 若无，请填写“此业务无中介服务机构”
     */
    private String midService;

    /**
     * 服务表格下载
     * 通过该字段获取文件夹的文件展示，该文件夹下一般会有多个文件，展示按照文件名称升序排序
     */
    private String serviceFile;

    /**
     * 流程图
     * 通过该字段获取文件夹的文件展示，只有一个文件夹
     */
    private String flowChart;

    /**
     * 审批结果文件
     * 通过该字段获取文件夹的文件展示，该文件夹下一般会有多个文件，展示按照文件名称升序排序
     */
    private String resultFile;

    /**
     * 业务运行状态
     * 见代码字典“行使状态”，单选
     */
    private String businessStatus;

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
     * 统建还是自建（1-统建，2-自建）
     * 给单点登录在线申请使用
     */
    private String uniOrOWn;

    /**
     * 是否需要登录（1-是，2-否）
     * 给单点登录在线申请使用
     * 默认为“否2”
     */
    private String needLogin;

    /**
     * 更新类型
     * 1新增，2修改，3删除
     */
    private String updateType;

	/**
	 * 是否是本地数据 true本地 false外部导入
	 */
	private Boolean localData = true;

    /**
     * 是否窗口直接办理
     */
    private boolean isDirectSend;

    /**
     * 申请材料
     */
    private List<MaterialDirectory> annexes;

    /**
     * 推送至其他系统标识 add by cmc 2019/3/7
     */
    private String pushFlag;

    //同步省网扩展开始 2020/03/20
    /**
     * 办理项/实施清单名称  当 ywcode 为空时为实施清单，当ywcode 不为空时为业务办理项（业务名称？）
     */
    private String taskName;

    /**
     * 目录编码  基本目录编码（权力编码？）
     */
    private String catalogCode;

    /**
     * 事项类型（字典）（是否与权力事项类型一致？）
     */
    private String taskType;

    /**
     * 扩展依据
     */
    private String byLawExtend;

    /**
     * 实施编码
     */
    private String taskCode;

    /**
	 * 行使层级
	 * 见代码字典表”行使层级”，可多选，用逗号隔开
	 */
	private String useLevel;

	/**
	 * 省网事项状态（1-在用，2-暂停，3-取消）
	 */
	private String swTaskState;

	/**
	 * 版本号
	 */
	private Integer taskVersion;

	/**
	 * 受理条件
	 */
	private String acceptCondition;

	/**
	 * 流程图  流程图下载链接
	 */
	private String swFlowChart;

	/**
	 * 收费依据
	 */
	private String chargeByLaw;

	/**
	 * 省网办件类型（1-即办件，2-承诺件）
	 */
	private String projectType;

	/**
	 * 实施主体性质（1-法定机关，2-授权组织，3-受委托组织）
	 */
	private String deptType;

	/**
	 * 实施主体编码（统一社会信用代码）
	 */
	private String deptCode;

	/**
	 * 服务对象（字典）
	 */
	private String serveType;

	/**
	 * 办理形式（1-窗口办理，2-网上办理，3-快递申请）
	 */
	private String handleType;

	/**
	 * 服务门户办理地址
	 */
	private String transactWebUrl;

	/**
	 * 移动端办理地址
	 */
	private String transactAppUrl;

	/**
	 * 电脑端是否对接单点登录
	 */
	private String needEntry;

	/**
	 * 电脑端在线办理跳转地址
	 */
	private String loginUrl;

	/**
	 * 实施主体
	 */
	private String deptName;

	/**
	 * 计划生效日期
	 */
	private Date effectPlan;

	/**
	 * 计划取消日期
	 */
	private Date cancelPlan;

	/**
	 * 版本时间
	 */
	private Date versionDate;

	/**
	 * 实施清单版本唯一标识  实施清单版本唯一标识，此值在版本变更中不会改变
	 */
	private String itemId;

	/**
	 * 基本目录版本唯一标识  目录版本唯一标识，此值在版本变更中不会改变
	 */
	private String catalogId;

	/**
	 * 权力来源（字典）
	 */
	private String itemSource;

	/**
	 * 到现场次数
	 */
	private Integer limitSceneNum;

	/**
	 * 特别程序
	 */
	private String specialProgram;

	/**
	 * 移动端是否对接单点登录
	 */
	private String mobileEntry;

	/**
	 * 办理流程说明
	 */
	private String flowDesc;

	/**
	 * 发布状态
	 */
	private String publishStatus;

	/**
	 * 发布时间
	 */
	private Date publishDate;

	/**
	 * 承诺办结时限说明
	 */
	private String promiseDayExplain;

	/**
	 * 法定办结时限说明
	 */
	private String anticipateDayExplain;

	/**
	 * 区划代码  12 位区划编码
	 */
	private String areaCode;

	/**
	 * 省网是否委托行使 （1-是，0-否）（原数据表中有该字段，但值的表达形式不同）
	 */
	private String swIfEntrust;

	/**
	 * 经办处室
	 */
	private String transactDep;

	/**
	 * 事项名称简称
	 */
	private String qlShortName;

	/**
	 * 是否是审核转报事项（1-是，0-否）
	 */
	private String ifAuditTransfer;

	/**
	 * 审核转报类型
	 * 1转报国家部委；2转报省级机关；3转报市级机关
	 */
	private String auditTransferType;

	/**
	 * 行政相对人性质说明
	 */
	private String ywQlObjectRemark1;

	/**
	 * 业务编码  事项老的业务编码（星网）
	 */
	private String swDeptYwRegNo;

	/**
	 * 权力基本编码  事项老的权力编码（星网）
	 */
	private String qlRegNo;

	/**
	 * 事项编码  事项老的编码（星网）
	 */
	private String deptQlRegNo;

	/**
	 * 事项唯一值  新增事项复用星网数据时，保存事项 id
	 */
	private String xwItemId;

	/**
	 * 同步时间  同步至前置库时间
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
	 * 流程图  流程图fileIds（为处理文件新增，与业务无关，与省网字段无关）
	 */
	private String swFlowChartFileIds;

	/**
	 * 部门标识（实施主体）
	 */
	private String swOuGuid;

	/**
	 * 本地、老数据 为0 新点为1
	 */
	private String dataType;



    @Id
    @GeneratedValue(generator = "system-uuid")
    @GenericGenerator(name = "system-uuid", strategy = "com.workplat.approval.commons.GUIDStringGenerator")
    @Column(name = "IDDEPT_YW_INF", length = 32)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "DEPT_QL_ID")
    public PowerItem getItem() {
        return item;
    }

    public void setItem(PowerItem item) {
        this.item = item;
    }

    @Column(name = "DEPT_YW_NUM", length = 2)
    public String getBusinessSerial() {
        return businessSerial;
    }

    public void setBusinessSerial(String businessSerial) {
        this.businessSerial = businessSerial;
    }

    @Column(name = "DEPT_YW_REG_NO", length = 37)
    public String getBusinessCode() {
        return businessCode;
    }

    public void setBusinessCode(String businessCode) {
        this.businessCode = businessCode;
    }

    @Column(name = "YW_NAME", length = 1000)
    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    @Column(name = "YW_TYPE", length = 32)
    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    @Column(name = "USE_LEVEL_C", length = 4000)
    public String getUseLevelContent() {
        return useLevelContent;
    }

    public void setUseLevelContent(String useLevelContent) {
        this.useLevelContent = useLevelContent;
    }

    @Column(name = "IF_ENTRUST", length = 5)
    public String getEntrust() {
        return entrust;
    }

    public void setEntrust(String entrust) {
        this.entrust = entrust;
    }

    @Column(name = "ENTRUST_NAME", length = 200)
    public String getEntrustName() {
        return entrustName;
    }

    public void setEntrustName(String entrustName) {
        this.entrustName = entrustName;
    }

    @Column(name = "ENTRUST_FILE_URL", length = 1000)
    public String getEntrustFile() {
        return entrustFile;
    }

    public void setEntrustFile(String entrustFile) {
        this.entrustFile = entrustFile;
    }

    @Column(name = "QL_DEPT", length = 400)
    public String getAcceptDept() {
        return acceptDept;
    }

    public void setAcceptDept(String acceptDept) {
        this.acceptDept = acceptDept;
    }

    @Column(name = "DECISION_DEP", length = 400)
    public String getDecideDept() {
        return decideDept;
    }

    public void setDecideDept(String decideDept) {
        this.decideDept = decideDept;
    }

    @Column(name = "OTHER_TOGETDEPT", length = 400)
    public String getAssistDept() {
        return assistDept;
    }

    public void setAssistDept(String assistDept) {
        this.assistDept = assistDept;
    }

    @Column(name = "OTHER_TOGETOFFICE", length = 400)
    public String getAssistOffice() {
        return assistOffice;
    }

    public void setAssistOffice(String assistOffice) {
        this.assistOffice = assistOffice;
    }

    @Column(name = "YW_QL_OBJECT", length = 10)
    public String getObjectNature() {
        return objectNature;
    }

    public void setObjectNature(String objectNature) {
        this.objectNature = objectNature;
    }

    @Column(name = "YW_QL_OBJECT_REMARK", length = 4000)
    public String getObjectRemark() {
        return objectRemark;
    }

    public void setObjectRemark(String objectRemark) {
        this.objectRemark = objectRemark;
    }

    @Column(name = "PROMISE_DAY", length = 8)
    public String getPromiseLimit() {
        return promiseLimit;
    }

    public void setPromiseLimit(String promiseLimit) {
        this.promiseLimit = promiseLimit;
    }

    @Column(name = "PROMISE_TYPE", length = 32)
    public String getPromiseLimitUnit() {
        return promiseLimitUnit;
    }

    public void setPromiseLimitUnit(String promiseLimitUnit) {
        this.promiseLimitUnit = promiseLimitUnit;
    }

    @Column(name = "ANTICIPATE_DAY", length = 8)
    public String getLowLimit() {
        return lowLimit;
    }

    public void setLowLimit(String lowLimit) {
        this.lowLimit = lowLimit;
    }

    @Column(name = "ANTICIPATE_TYPE", length = 32)
    public String getLowLimitUnit() {
        return lowLimitUnit;
    }

    public void setLowLimitUnit(String lowLimitUnit) {
        this.lowLimitUnit = lowLimitUnit;
    }

    @Column(name = "LINK_TEL", length = 400)
    public String getConsultWay() {
        return consultWay;
    }

    public void setConsultWay(String consultWay) {
        this.consultWay = consultWay;
    }

    @Column(name = "QUERY_METHOD", length = 4000)
    public String getSearchWay() {
        return searchWay;
    }

    public void setSearchWay(String searchWay) {
        this.searchWay = searchWay;
    }

    @Column(name = "SUPERVISE_TEL", length = 400)
    public String getSuperviseWay() {
        return superviseWay;
    }

    public void setSuperviseWay(String superviseWay) {
        this.superviseWay = superviseWay;
    }

    @Column(name = "TRANSACT_URL", length = 4000)
    public String getHandleLink() {
        return handleLink;
    }

    public void setHandleLink(String handleLink) {
        this.handleLink = handleLink;
    }

    @Column(name = "TRANSACT_ADDR", length = 400)
    public String getHandlePlace() {
        return handlePlace;
    }

    public void setHandlePlace(String handlePlace) {
        this.handlePlace = handlePlace;
    }

    @Column(name = "TRANSACT_TIME", length = 400)
    public String getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(String handleTime) {
        this.handleTime = handleTime;
    }

    @Lob
    @Column(name = "YW_BY_LAW", columnDefinition = "CLOB")
    public String getByLow() {
        return byLow;
    }

    public void setByLow(String byLow) {
        this.byLow = byLow;
    }

    @Lob
    @Column(name = "CONDITION", columnDefinition = "CLOB")
    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    @Lob
    @Column(name = "PROHIBIT_LAW", columnDefinition = "CLOB")
    public String getProhibitLaw() {
        return prohibitLaw;
    }

    public void setProhibitLaw(String prohibitLaw) {
        this.prohibitLaw = prohibitLaw;
    }

    @Column(name = "LIMIT_NUM", length = 1)
    public String getLimitNum() {
        return limitNum;
    }

    public void setLimitNum(String limitNum) {
        this.limitNum = limitNum;
    }

    @Column(name = "LIMIT_NUM_C", length = 4000)
    public String getLimitNumContent() {
        return limitNumContent;
    }

    public void setLimitNumContent(String limitNumContent) {
        this.limitNumContent = limitNumContent;
    }

    @Column(name = "CHARGE_FLAG", length = 1)
    public String getCharge() {
        return charge;
    }

    public void setCharge(String charge) {
        this.charge = charge;
    }

    @Lob
    @Column(name = "XZ_PROCEDURE", columnDefinition = "CLOB")
    public String getProcedure() {
        return procedure;
    }

    public void setProcedure(String procedure) {
        this.procedure = procedure;
    }

    @Column(name = "RESULT_SEND_MODE", length = 1000)
    public String getResultSendMode() {
        return resultSendMode;
    }

    public void setResultSendMode(String resultSendMode) {
        this.resultSendMode = resultSendMode;
    }

    @Column(name = "IF_EXPRESS", length = 1)
    public String getExpress() {
        return express;
    }

    public void setExpress(String express) {
        this.express = express;
    }

    @Column(name = "EXPRESS_CONTENT", length = 5)
    public String getExpressContent() {
        return expressContent;
    }

    public void setExpressContent(String expressContent) {
        this.expressContent = expressContent;
    }

    @Column(name = "EXPRESS_SEND_TYPE", length = 5)
    public String getExpressType() {
        return expressType;
    }

    public void setExpressType(String expressType) {
        this.expressType = expressType;
    }

    @Column(name = "EXPRESS_FEE_OBJECT", length = 5)
    public String getExpressFee() {
        return expressFee;
    }

    public void setExpressFee(String expressFee) {
        this.expressFee = expressFee;
    }

    @Column(name = "EXPRESS_FEE", length = 500)
    public String getExpressFeeRemark() {
        return expressFeeRemark;
    }

    public void setExpressFeeRemark(String expressFeeRemark) {
        this.expressFeeRemark = expressFeeRemark;
    }

    @Lob
    @Column(name = "SERVICE_DEPT", columnDefinition = "CLOB")
    public String getMidService() {
        return midService;
    }

    public void setMidService(String midService) {
        this.midService = midService;
    }

    @Column(name = "SERVICE_FILE_URL", length = 4000)
    public String getServiceFile() {
        return serviceFile;
    }

    public void setServiceFile(String serviceFile) {
        this.serviceFile = serviceFile;
    }

    @Column(name = "ACT_FILE_URL", length = 4000)
    public String getFlowChart() {
        return flowChart;
    }

    public void setFlowChart(String flowChart) {
        this.flowChart = flowChart;
    }

    @Column(name = "RESULT_FILE_URL", length = 4000)
    public String getResultFile() {
        return resultFile;
    }

    public void setResultFile(String resultFile) {
        this.resultFile = resultFile;
    }

    @Column(name = "YW_STATE", length = 1)
    public String getBusinessStatus() {
        return businessStatus;
    }

    public void setBusinessStatus(String businessStatus) {
        this.businessStatus = businessStatus;
    }

    @Column(name = "YW_START_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getEffectTime() {
        return effectTime;
    }

    public void setEffectTime(Date effectTime) {
        this.effectTime = effectTime;
    }

    @Column(name = "YW_END_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getAbolishTime() {
        return abolishTime;
    }

    public void setAbolishTime(Date abolishTime) {
        this.abolishTime = abolishTime;
    }

    @Column(name = "YW_END_REASON", length = 1)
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

    @Column(name = "YW_VERSION", length = 50)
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

    @Column(name = "UNI_OR_OWN", length = 1)
    public String getUniOrOWn() {
        return uniOrOWn;
    }

    public void setUniOrOWn(String uniOrOWn) {
        this.uniOrOWn = uniOrOWn;
    }

    @Column(name = "NEED_LOGIN", length = 1)
    public String getNeedLogin() {
        return needLogin;
    }

    public void setNeedLogin(String needLogin) {
        this.needLogin = needLogin;
    }

    @Column(name = "UPDATE_TYPE", length = 1)
    public String getUpdateType() {
        return updateType;
    }

    public void setUpdateType(String updateType) {
        this.updateType = updateType;
    }

	@Column(name = "IS_LOCALDATA", length = 1)
	public Boolean getLocalData() {
		return localData;
	}

	public void setLocalData(Boolean localData) {
		this.localData = localData;
	}

    @Transient
    public boolean isDirectSend() {
        return isDirectSend;
    }

    public void setDirectSend(boolean directSend) {
        isDirectSend = directSend;
    }

    @OneToMany(mappedBy = "business",fetch = FetchType.LAZY,cascade = CascadeType.ALL)
    @Where(clause = "UPDATE_TYPE in('1','2')")
    @OrderBy("ORD asc")
    public List<MaterialDirectory> getAnnexes() {
        return annexes;
    }

    public void setAnnexes(List<MaterialDirectory> annexes) {
        this.annexes = annexes;
    }

    @Column(name = "PUSH_FLAG")
    public String getPushFlag() {
        return pushFlag;
    }

    public void setPushFlag(String pushFlag) {
        this.pushFlag = pushFlag;
    }

    @Column(name = "task_name", length = 1000)
	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	@Column(name = "catalog_code")
	public String getCatalogCode() {
		return catalogCode;
	}

	public void setCatalogCode(String catalogCode) {
		this.catalogCode = catalogCode;
	}

	@Column(name = "task_type")
	public String getTaskType() {
		return taskType;
	}

	public void setTaskType(String taskType) {
		this.taskType = taskType;
	}

	@Lob
    @Column(name = "by_law_extend", columnDefinition = "CLOB")
	public String getByLawExtend() {
		return byLawExtend;
	}

	public void setByLawExtend(String byLawExtend) {
		this.byLawExtend = byLawExtend;
	}

	@Column(name = "task_code")
	public String getTaskCode() {
		return taskCode;
	}

	public void setTaskCode(String taskCode) {
		this.taskCode = taskCode;
	}

	@Column(name = "use_level")
	public String getUseLevel() {
		return useLevel;
	}

	public void setUseLevel(String useLevel) {
		this.useLevel = useLevel;
	}

	@Column(name = "sw_task_state")
	public String getSwTaskState() {
		return swTaskState;
	}

	public void setSwTaskState(String swTaskState) {
		this.swTaskState = swTaskState;
	}

	@Column(name = "task_version")
	public Integer getTaskVersion() {
		return taskVersion;
	}

	public void setTaskVersion(Integer taskVersion) {
		this.taskVersion = taskVersion;
	}

	@Lob
    @Column(name = "accept_condition", columnDefinition = "CLOB")
	public String getAcceptCondition() {
		return acceptCondition;
	}

	public void setAcceptCondition(String acceptCondition) {
		this.acceptCondition = acceptCondition;
	}

	@Column(name = "sw_flow_chart", length = 500)
	public String getSwFlowChart() {
		return swFlowChart;
	}

	public void setSwFlowChart(String swFlowChart) {
		this.swFlowChart = swFlowChart;
	}

	@Lob
    @Column(name = "charge_by_law", columnDefinition = "CLOB")
	public String getChargeByLaw() {
		return chargeByLaw;
	}

	public void setChargeByLaw(String chargeByLaw) {
		this.chargeByLaw = chargeByLaw;
	}

	@Column(name = "project_type")
	public String getProjectType() {
		return projectType;
	}

	public void setProjectType(String projectType) {
		this.projectType = projectType;
	}

	@Column(name = "dept_type")
	public String getDeptType() {
		return deptType;
	}

	public void setDeptType(String deptType) {
		this.deptType = deptType;
	}

	@Column(name = "dept_code")
	public String getDeptCode() {
		return deptCode;
	}

	public void setDeptCode(String deptCode) {
		this.deptCode = deptCode;
	}

	@Column(name = "serve_type")
	public String getServeType() {
		return serveType;
	}

	public void setServeType(String serveType) {
		this.serveType = serveType;
	}

	@Column(name = "handle_type")
	public String getHandleType() {
		return handleType;
	}

	public void setHandleType(String handleType) {
		this.handleType = handleType;
	}

	@Column(name = "transact_web_url", length = 500)
	public String getTransactWebUrl() {
		return transactWebUrl;
	}

	public void setTransactWebUrl(String transactWebUrl) {
		this.transactWebUrl = transactWebUrl;
	}

	@Column(name = "transact_app_url", length = 500)
	public String getTransactAppUrl() {
		return transactAppUrl;
	}

	public void setTransactAppUrl(String transactAppUrl) {
		this.transactAppUrl = transactAppUrl;
	}

	@Column(name = "need_entry")
	public String getNeedEntry() {
		return needEntry;
	}

	public void setNeedEntry(String needEntry) {
		this.needEntry = needEntry;
	}

	@Lob
    @Column(name = "login_url", columnDefinition = "CLOB")
	public String getLoginUrl() {
		return loginUrl;
	}

	public void setLoginUrl(String loginUrl) {
		this.loginUrl = loginUrl;
	}

	@Column(name = "dept_name")
	public String getDeptName() {
		return deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

	@Column(name="effect_plan")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getEffectPlan() {
		return effectPlan;
	}

	public void setEffectPlan(Date effectPlan) {
		this.effectPlan = effectPlan;
	}

	@Column(name="cancel_plan")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getCancelPlan() {
		return cancelPlan;
	}

	public void setCancelPlan(Date cancelPlan) {
		this.cancelPlan = cancelPlan;
	}

	@Column(name="version_date")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getVersionDate() {
		return versionDate;
	}

	public void setVersionDate(Date versionDate) {
		this.versionDate = versionDate;
	}

	@Column(name = "item_id")
	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	@Column(name = "catalog_id")
	public String getCatalogId() {
		return catalogId;
	}

	public void setCatalogId(String catalogId) {
		this.catalogId = catalogId;
	}

	@Column(name = "item_source")
	public String getItemSource() {
		return itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	@Column(name = "limit_scene_num")
	public Integer getLimitSceneNum() {
		return limitSceneNum;
	}

	public void setLimitSceneNum(Integer limitSceneNum) {
		this.limitSceneNum = limitSceneNum;
	}

	@Column(name = "special_program", length = 500)
	public String getSpecialProgram() {
		return specialProgram;
	}

	public void setSpecialProgram(String specialProgram) {
		this.specialProgram = specialProgram;
	}

	@Column(name = "mobile_entry")
	public String getMobileEntry() {
		return mobileEntry;
	}

	public void setMobileEntry(String mobileEntry) {
		this.mobileEntry = mobileEntry;
	}

	@Lob
    @Column(name = "flow_desc", columnDefinition = "CLOB")
	public String getFlowDesc() {
		return flowDesc;
	}

	public void setFlowDesc(String flowDesc) {
		this.flowDesc = flowDesc;
	}

	@Column(name = "publish_status")
	public String getPublishStatus() {
		return publishStatus;
	}

	public void setPublishStatus(String publishStatus) {
		this.publishStatus = publishStatus;
	}

	@Column(name="publish_date")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getPublishDate() {
		return publishDate;
	}

	public void setPublishDate(Date publishDate) {
		this.publishDate = publishDate;
	}

	@Lob
    @Column(name = "promise_day_explain", columnDefinition = "CLOB")
	public String getPromiseDayExplain() {
		return promiseDayExplain;
	}

	public void setPromiseDayExplain(String promiseDayExplain) {
		this.promiseDayExplain = promiseDayExplain;
	}

	@Lob
    @Column(name = "anticipate_day_explain", columnDefinition = "CLOB")
	public String getAnticipateDayExplain() {
		return anticipateDayExplain;
	}

	public void setAnticipateDayExplain(String anticipateDayExplain) {
		this.anticipateDayExplain = anticipateDayExplain;
	}

	@Column(name="area_code")
	public String getAreaCode() {
		return areaCode;
	}

	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}

	@Column(name="sw_if_entrust")
	public String getSwIfEntrust() {
		return swIfEntrust;
	}

	public void setSwIfEntrust(String swIfEntrust) {
		this.swIfEntrust = swIfEntrust;
	}

	@Column(name = "transact_dep", length = 400)
	public String getTransactDep() {
		return transactDep;
	}

	public void setTransactDep(String transactDep) {
		this.transactDep = transactDep;
	}

	@Column(name="ql_short_name")
	public String getQlShortName() {
		return qlShortName;
	}

	public void setQlShortName(String qlShortName) {
		this.qlShortName = qlShortName;
	}

	@Column(name = "if_aduit_transfer")
	public String getIfAuditTransfer() {
		return ifAuditTransfer;
	}

	public void setIfAuditTransfer(String ifAuditTransfer) {
		this.ifAuditTransfer = ifAuditTransfer;
	}

	@Column(name = "audit_transfer_type")
	public String getAuditTransferType() {
		return auditTransferType;
	}

	public void setAuditTransferType(String auditTransferType) {
		this.auditTransferType = auditTransferType;
	}

	@Column(name = "yw_ql_object_remark1",length = 600)
	public String getYwQlObjectRemark1() {
		return ywQlObjectRemark1;
	}

	public void setYwQlObjectRemark1(String ywQlObjectRemark1) {
		this.ywQlObjectRemark1 = ywQlObjectRemark1;
	}

	@Column(name = "sw_dept_yw_reg_no")
	public String getSwDeptYwRegNo() {
		return swDeptYwRegNo;
	}

	public void setSwDeptYwRegNo(String swDeptYwRegNo) {
		this.swDeptYwRegNo = swDeptYwRegNo;
	}

	@Column(name = "ql_reg_no")
	public String getQlRegNo() {
		return qlRegNo;
	}

	public void setQlRegNo(String qlRegNo) {
		this.qlRegNo = qlRegNo;
	}

	@Column(name = "dept_ql_reg_no")
	public String getDeptQlRegNo() {
		return deptQlRegNo;
	}

	public void setDeptQlRegNo(String deptQlRegNo) {
		this.deptQlRegNo = deptQlRegNo;
	}

	@Column(name = "xw_item_id")
	public String getXwItemId() {
		return xwItemId;
	}

	public void setXwItemId(String xwItemId) {
		this.xwItemId = xwItemId;
	}

	@Column(name="sync_date")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getSyncDate() {
		return syncDate;
	}

	public void setSyncDate(Date syncDate) {
		this.syncDate = syncDate;
	}

	@Column(name="sync_area_code")
	public String getSyncAreaCode() {
		return syncAreaCode;
	}

	public void setSyncAreaCode(String syncAreaCode) {
		this.syncAreaCode = syncAreaCode;
	}

	@Column(name="sync_ou_guid")
	public String getSyncOuGuid() {
		return syncOuGuid;
	}

	public void setSyncOuGuid(String syncOuGuid) {
		this.syncOuGuid = syncOuGuid;
	}

	@Column(name="sw_sync_sign")
	public String getSwSyncSign() {
		return swSyncSign;
	}

	public void setSwSyncSign(String swSyncSign) {
		this.swSyncSign = swSyncSign;
	}

	@Column(name = "sw_flow_chart_fileids", length = 500)
	public String getSwFlowChartFileIds() {
		return swFlowChartFileIds;
	}

	public void setSwFlowChartFileIds(String swFlowChartFileIds) {
		this.swFlowChartFileIds = swFlowChartFileIds;
	}

	@Column(name="sw_ou_guid")
	public String getSwOuGuid() {
		return swOuGuid;
	}

	public void setSwOuGuid(String swOuGuid) {
		this.swOuGuid = swOuGuid;
	}

	@Column(name = "data_type", columnDefinition = "varchar(5) default '0'")
	public String getDataType() {
		return dataType;
	}

	public void setDataType(String dataType) {
		this.dataType = dataType;
	}

}
