package com.workplat.imall.vo.evalaute;

import lombok.Data;

/**
 * @ClassName: CommonEvaluateDataVo
 * @Description:评论详情
 * @Author: Yang Fan
 * @Date: 2021-07-28 17:00
 * @Version
 **/
@Data
public class CommonEvaluateDataVo {
    /**
     * 中介机构id
     */
    private String agencyId;

    /**
     * 机构名称
     */
    private String name;

    /**
     * 评价内容
     */
    private String evaluateComment;

    /**
     * 评价人
     */
    private String evaluator;

    /**
     * 评论人账号
     */
    private String account;

    /**
     * 所属单位
     */
    private String unit;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 评价人手机号码
     */
    private String evaluatorMobile;

    /**
     * 评论时间
     */
    private String evaluatorTime;

    /**
     * 评论总分
     */
    private Double sumScore;
}
