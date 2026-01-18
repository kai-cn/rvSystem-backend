package com.workplat.imall.vo;
import com.workplat.imall.vo.login.LoginInfoVO;
import com.workplat.imall.vo.projectmanage.ProjectInviteVO;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import java.util.Date;
import java.util.List;

@Data
public class AgencyBaseVO {


    private String id;

    /**
     * 机构单位
     */
//    @NotBlank(message = "机构单位不能为空")
    @Length(max = 127,message = "机构单位太长")
    private String agencyType;

    /**
     * 机构名称
     */
    @NotBlank(message = "机构名称不能为空")
    @Length(max = 127,message = "机构名称太长")
    private String name;


    /**
     * 机构代码类型
     */
    private String organizationCode;


    /**
     * 网址
     */
    @Length(max = 255,message = "网址太长")
    private String webSite;

    /**
     * 社会信用代码
     */
    @NotBlank(message = "社会信用代码不能为空")
    @Length(max = 255,message = "社会信用代码太长")
    private String shxydm;

    /**
     * 单位性质（企业|）
     */
    @NotBlank(message = "机构性质不能为空")
    private String unitType;

    /**
     * 法人代表
     */
    @NotBlank(message = "法定代表人不能为空")
    @Length(max = 127,message = "法定代表人太长")
    private String faren;


    /**
     * 法人代表身份证类型
     */
    @NotBlank(message = "法定代表人证件不能为空")
    private String idCardType;

    /**
     * 法人代表身份证号码
     */
    @Length(max = 255,message = "法定代表人证件太长")
    private String idCardNo;

    /**
     * 注册资本币种
     */
//    @NotBlank(message = "注册币种不能为空")
    private String currency;


    /**
     * 经营有效期
     */
    @NotBlank(message = "营业有效期起不能为空")
    private String validityDate;

    /**
     * 营业有效期止
     */
    private String validityEndDate;

    /**
     * 企业介绍
     */
    @Length(max = 256,message = "企业介绍太长")
    private String companyProfile;

    /**
     * 经营范围
     */
    @NotBlank(message = "经营范围不能为空")
    @Length(max = 256,message = "经营范围太长")
    private String businessScope;

    /**
     * 注册地行政区划
     */
//    @NotBlank(message = "注册地行政区划不能为空")
    private String registerRegion;


    /**
     * 注册地邮件
     */
//    @NotBlank(message = "注册地邮编不能为空")
//    @Length(max = 255,message = "注册地邮编太长")
    private String registerEmail;

    /**
     * 注册地址
     */
//    @NotBlank(message = "注册地址不能为空")
//    @Length(max = 127,message = "注册地址太长")
    private String registerAddr;

    /**
     *登记部门行政区划
     */
//    @NotBlank(message = "登记部门行政区划不能为空")
    private String registerDeptArea;

    /**
     *登记部门
     */
    @NotBlank(message = "登记部门不能为空")
    @Length(max = 127,message = "登记部门太长")
    private String registerDept;

    /**
     * 办公地行政区划
     */
//    @NotBlank(message = "办公地行政区划不能为空")
    private String officeRegionArea;

    /**
     * 办公地邮编
     */
//    @NotBlank(message = "办公地邮编不能为空")
//    @Length(max = 255,message = "办公地邮编太长")
    private String officeEmail;

    /**
     * 注册资本(万元)
     */
//    @NotBlank(message = "注册资本不能为空")
//    @Length(max = 255,message = "注册资本太长")
    private String regCapital;

    /**
     * 办公地址
     */
    @NotBlank(message = "办公地址不能为空")
    @Length(max = 127,message = "办公地址太长")
    private String bgAddr;

    /**
     * 联系人
     */
    @NotBlank(message = "联系人不能为空")
    @Length(max = 127,message = "联系人太长")
    private String linkManName;

    /**
     * 联系电话
     */
//    @NotBlank(message = "移动电话不能为空")
//    @Length(max = 255,message = "移动电话太长")
    private String linkManPhone;

    /**
     * 固定电话
     */
    @Length(max = 255,message = "固定电话太长")
    private String fixedTelephone;

    /**
     * 传真
     */
    @Length(max = 127,message = "传真太长")
    private String fax;

    /**
     * 联系邮箱
     */
    @Length(max = 255,message = "联系邮箱太长")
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
    private List<AgencyQualificationVO> qualificationVOList;

    /**
     * 审核信息
     */
//    private AgencyReviewInfo agencyReviewInfo;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

//    /**
//     * 上传材料
//     */
//    private List<AgencyAnnexVO> annexVOList;

    /**
     * 目录集合
     */
    private List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS;

    /**
     * 授权人信息
     */
    private List<AuthPersonnelVO> authPersonnelVOS;

    /**
     * 登录账号信息
     */
    private LoginInfoVO loginInfoVO;

    /**
     * 是否需要补全信息（0:否，1:是）
     */
    private String completion = "0";

    /**
     * 报名表的id
     */
    private String projectInviteId;


    /**
     * 服务等级
     */
    private String starRating;

    /**
     * 中标状态
     */
    private String winBid;

    /**
     * 竞价金额
     */
    private String quotedPrice;


    /**
     * 申请时间（报名时间）
     */
    private String applyTime;

    /**
     * 中选信息
     */
    private List<ProjectInviteVO> bidInfoList;

    /**
     * 报名状态
     */
    private String enrollmentStatus;

    /*@NotBlank(message = "主管部门id不能为空")
    private String deptInCharge;

    @NotBlank(message = "主管部门名称不能为空")
    private String deptInChargeName;*/

    /**
     * 是否提前指定机构
     */
    private boolean appointed;

    private int orderNum;
}
