package com.workplat.imall.vo.evalaute;

import lombok.Data;

/**
 * @ClassName: agencyBaseEvaluateVo
 * @Description:评论机构信息
 * @Author: Yang Fan
 * @Date: 2021-07-27 10:17
 * @Version v1.0.0
 **/
@Data
public class AgencyBaseEvaluateVo {

    private String id;

    /**
     * 机构单位
     */
    private String agencyType;

    /**
     * 机构名称
     */
    private String name;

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
     * 注册资本(万元)
     */
    private String regCapital;

    /**
     * 经营有效期
     */
    private String validityDate;

    /**
     * 营业有效期止
     */
    private String validityEndDate;

    /**
     * 经营范围
     */
    private String businessScope;

    /**
     * 评价方
     */
    private String evaluator;

    /**
     * 评价人手机号码
     */
    private String evaluatorMobile;

    /**
     * 评论时间
     */
    private String evaluatorTime;

    /**
     * 评价内容
     */
    private String evaluateComment;

    /**
     * 注册资本币种
     */
    private String currency;
}
