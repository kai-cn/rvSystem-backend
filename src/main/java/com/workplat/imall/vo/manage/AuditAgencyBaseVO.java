package com.workplat.imall.vo.manage;

import com.workplat.imall.entity.AgencyReviewInfo;
import com.workplat.imall.vo.TechnicianPersonnelVO;
import lombok.Data;

import java.util.List;

@Data
public class AuditAgencyBaseVO {

    private String id;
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
    private List<AuditQualityVO> auditQualityVOS;

    /**
     * 授权人
     */
    private List<AuditAuthVO> auditAuthVOS;

    /**
     * 授权人
     */
    private List<TechnicianPersonnelVO> techAuthVOS;

    /**
     * 审核信息
     */
    private AgencyReviewInfo agencyReviewInfo;

    /**
     * 目录信息
     */
    private List<BaseInfoVO> baseInfoDirectories;

    /*private String deptInCharge;

    private String deptInChargeName;*/


}
