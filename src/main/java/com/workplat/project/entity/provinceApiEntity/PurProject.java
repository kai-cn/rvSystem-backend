package com.workplat.project.entity.provinceApiEntity;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PurProject {

    //采购项目编码
    private String projectCode;

    //采购项目名称
    private String projectName;

    //项目业主组织机构代码
    private String purOrgCode;

    //项目业主统一社会信用代码
    private String tyshxydm;

    //项目业主名称
    private String purOrgName;

    //行政区划代码
    private String divisionCode;

    //项目联系人
    private String purPerson;

    //联系电话
    private String creatorCellPhone;

    //项目规模类型
    private String restrictionsForeheadType;

    //服务内容
    private String servcieContent;

    //选取模式类型
    private String selectModeType;

    //是否确认金额
    private boolean isConfirmPrice;

    //金额说明
    private String priceDescription;

    //中选机构公示
    private boolean isPublic;

    //中选公告公示
    private boolean isShowBidResultNotice;

    //项目业主业务咨询电话
    private String consultPhone;

    //报名开始时间
    private String signUpStartTime;

    //报名截止时间
    private String signUpEndTime;

    //选取中介时间
    private String selectTime;

    //服务时限
    private String serviceTimeLimit;

    //提交时间
    private String submitTime;

    //服务类型
    private List<String> serviceTypeList;

    //数据来源
    private String dataSource;

    //项目规模值
    private Integer restrictionsForehead;

    //限制额说明
    private String restrictionsDescription;

    //是否有资质（资格）要求
    private boolean sfyzzyq;

    //资质项关系,当sfyzzyq为true，非空
    private String qualItemRelation;

    //资质要求说明,当sfyzzyq为true，非空
    private String qualRequire;

    //报价方式,当“选取模式类型”为“WSJJ”，非空。
    private String biddingMode;

    //最低限价,当选取模式类型为“WSJJ”，非空
    private Integer lowPrice;

    //最高限价,当选取模式类型为“WSJJ”，非空
    private Integer highPrice;

    //现场见证地址,采购项目模式为“WSJJ”，“SJCQ”不为空
    private String selectAddress;

    //指定中介机构组织机构代码或信用代码,采购项目模式为“ZJXQ”不为空
    private String directAgentOrgCode;

    //指定中介机构名称,采购项目模式为“ZJXQ”不为空
    private String directAgentName;

    //资质树,当“是否有资质（资格）要求”为true，非空
    private List<QualityRelation> qualItemLists;


}
