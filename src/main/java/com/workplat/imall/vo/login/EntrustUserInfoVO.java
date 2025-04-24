package com.workplat.imall.vo.login;

import lombok.Data;

/**
 * 委托端用户信息展示
 */
@Data
public class EntrustUserInfoVO {

    /**
     * 单位名称
     */
    private String unitName;

    /**
     * 社会信用代码
     */
    private String socialCreditCode;

    /**
     * 机构类型（名称）
     */
    private String organizationName;

    /**
     * 法定代表人
     */
    private String legalRepresentative;

    /**
     * 经营有效期起
     */
    private String workDateStart;

    /**
     * 经营有效期止
     */
    private String workDateEnd;

    /**
     * 注册资本（万元）
     */
    private String registCapital;


    /**
     * 审核状态
     */
    private String auditStatus;




}
