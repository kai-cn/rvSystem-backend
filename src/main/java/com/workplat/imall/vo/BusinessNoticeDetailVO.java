package com.workplat.imall.vo;

import lombok.Data;

@Data
public class BusinessNoticeDetailVO {

    /**
     * 采购编号
     */
    private String purchaseNumber;
    /**
     * 选取时间
     */
    private String  selectTime;

    /**
     * 项目编号
     */
    private String projectNumber;

    /**
     * 项目业主
     */
    private String projectOwner;


    /**
     * 项目地点
     */
    private String projectAddress;

    /**
     * 项目预算金额
     */
    private String budgetAmount;

    /**
     * 采购项目名称
     */
    private String projectName;

    /**
     * 中介服务事项
     */
    private String agencyItemName;

    /**
     * 服务金额说明
     */
    private String serviceAmountExplain;

    /**
     * 选取中介方式
     */
    private String selectionMode;

    /**
     * 中选机构名称
     */
    private String agencyName;

    /**
     * 中选机构联系地址
     */
    private String registerAddr;

    /**
     * 中选报价
     */
    private String quotedPrice;

    /**
     * 业主单位咨询电话
     */
    private String mobilePhone;

    /**
     * 项目单位联系人电话(项目发布的时候填写的联系人电话)
     */
    private String unitLinkManPhone;

    /**
     * 服务金额
     */
    private String serviceAmount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 机构的社会信用代码
     */
    private String agencyShxydm;

    /**
     * 服务时限单位
     */
    private String timeUnit;

    /**
     * 合同约定完成时限
     */
    private String completeTimeLimit;

    /***
     * 是否显示中选机构信息
     */
    private String showSelectInfo;
}
