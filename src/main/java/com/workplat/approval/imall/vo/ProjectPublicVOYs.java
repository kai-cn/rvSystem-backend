package com.workplat.approval.imall.vo;

import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.AgencyItemVO;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicAuditVO;
import com.workplat.imall.vo.register.UnitBaseInfoVO;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.Date;
import java.util.List;

@Data
public class ProjectPublicVOYs {

    /**
     * id
     */
    private String id;

    /**
     * 项目名称
     */
    private String unitName;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 服务采购编号
     */
    private String purchaseNumber;

    /**
     * 资质名称
     */
    private String qualityName;

    /**
     * 选取方式
     */
    private String selectionMode;

    /**
     * 服务金额
     */
    private String serviceAmount;

    /**
     * 资质等级名称
     */
    private String qualificationLevelName;

    /**
     * 是否审核
     */
    private String adopt;

    /**
     * 审核人名
     */
    private String personName;

    /**
     * 审核日期
     */
    private Date auditTime;

    /**
     * 创建日期
     */
    private Date createDate;

    /**
     * 是否本地化
     */
    private Boolean isLocalCompany;

    /**
     * 是否选取已备案机构
     */
    private Boolean isRecordedCompany;

    /**
     * 终止原因
     */
    private String terminateReason;

    /**
     * 逾期次数
     */
    private Integer expireTimes;

    private String state;


    /**
     * 中介事项id
     */
    private String agencyItemId;

    /**
     * 中介事项名称（展示用）
     */
    private String agencyItemName;


    /**
     * 项目地址
     */

    @Length(max = 127,message = "项目地址太长")
    private String projectAddress;

    /**
     * 项目单位
     */

    @Length(max = 127,message = "项目单位太长")
    private String projectUnit;

    /**
     * 项目单位联系人
     */

    @Length(max = 127,message = "项目单位联系人太长")
    private String unitLinkMan;

    /**
     * 项目单位联系人电话
     */

    @Length(max = 255,message = "项目单位联系人电话太长")
    private String unitLinkManPhone;

    /**
     * 项目概算金额
     */
    @Length(max = 255,message = "项目概算金额太长")
    private String estimatedAmount;

    /**
     * 项目预算金额
     */
    @Length(max = 255,message = "项目预算金额太长")
    private String budgetAmount;

    /**
     * 项目结算金额
     */
    @Length(max = 255,message = "项目结算金额太长")
    private String settlementAmount;

    /**
     * 总投资额
     */

    @Length(max = 255,message = "总投资额太长")
    private String totalInvestment;


    /**
     * 项目建设内容
     */

    @Length(max = 255,message = "项目建设内容太长")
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
     * 委托机构id
     */
    private String entrustId;

    /**
     * 委托机构名
     */
    private String entrustName;


    /**
     * 服务类型Id
     */

    private String qualificationId;

    /**
     * 服务名称（展示用）
     */
    private String qualificationName;

    /**
     * 等级编码
     */
    private String levelCode;

    /**
     * 资质等级
     */

    private String qualificationLevel;

    /**
     * 资质要求说明
     */

    @Length(max = 127,message = "资质要求说明太长")
    private String qualificationRequire;


    /**
     * 服务金额说明
     */
    @Length(max = 127,message = "服务金额说明太长")
    private String serviceAmountExplain;

    /**
     * 付款方式
     */
    @Length(max = 127,message = "付款方式太长")
    private String payType;

    /**
     * 合同约定完成时限单位
     */

    private String timeUnit;

    /**
     * 合同约定完成时限
     */

    @Length(max = 255,message = "合同约定完成时限太长")
    private String  completeTimeLimit;

    /**
     * 合同完成说明
     */

    @Length(max = 127,message = "合同完成说明太长")
    private String completeExplain;

    /**
     * 服务内容
     */

    @Length(max = 127,message = "服务内容太长")
    private String serviceContent;

    /**
     * 备注
     */
    private String remark;


    /**
     * 选取方式（展示用）
     */
    private String selectionModeName;

    /**
     * 排除的中介机构的id
     */
    private String agencyIds;

    /**
     * 排除中介机构对象（编辑展示使用）
     */
    private List<AgencyBaseVO> excludeAgency;

    /**
     * 关联材料表
     */
    List<ProjectAnnexVO> projectAnnexVOS;

    /**
     * 关联项目表
     */
    private UnitBaseInfoVO unitBaseInfoVO;


    /**
     * 状态名称
     */
    private String stateName;

    /**
     * 关联项目审核表
     */
    private ProjectPublicAuditVO projectPublicAuditVO;


    /**
     * 日期(date类型不与实体类中名字一样使用copy方法时会被覆盖成null)
     */
    private String createTime;


    /**
     * 用于批量删除
     */
    private List<String> ids;

    /**
     * 直接选取时指定的机构id
     */
    private String directAgencyId;

    /**
     * 是否编辑完成
     */
    private Boolean editCompleted = false;


    /**
     * 审核状态（0等待审核，1审核通过，2审核不通过）展示用
     */
    private String auditState;

    /**
     * 资质ids
     */
    List<String> qualificationIds;

    /**
     * 邀请表id（报名表id）
     */
    private String projectInviteId;

    /**
     * 选取时间
     */
    private String selectTime;

    /**
     * 合同生效时间
     */
    private String effectTime;

    /**
     * 到期时间
     */
    private String expireTime;

    /**
     * 发布时间（审核通过时间）
     */
    private Date publishTime;

    /**
     * 报名时限
     */
    private String registTimeLimit;

    /**
     * 推迟时间
     */
    private String delayTime;

    /**
     * 推送状态
     */
    private String pushState;

    /*******保存时使用********/

    /**
     * 中介事项
     */
    private AgencyItemVO agencyItemVO;


    /**
     * 报名状态
     */
    private String enrollmentStatus;

    /**
     * 报名数目
     */
    private Integer enrollmentNum;

    /**
     * 关联项目审核表
     */
    private ProjectPublicAudit projectPublicAudit;



    /********用于前台逻辑操作*********/
    /**
     * 选取的机构id
     */
    private String agencyId;

    /**
     * 玉山新增，用于判断项目是否显示中选机构信息
     */
    private String showSelectInfo;

    private String bidAgencyName;

    private String starRating;
}
