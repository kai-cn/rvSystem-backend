package com.workplat.imall.vo;

import lombok.Data;

@Data
public class EvaluateInfoVO {

    /**
     * 机构id
     */
    private String agencyId;

    /**
     * 报名表
     */
    private String projectInviteId;

    /**
     * 综合评价
     */
    private String comprehensiveEvaluation;

    /**
     * 质量评价
     */
    private String qualityEvaluation;

    /**
     * 时限评价
     */
    private String timeLimitEvaluation;

    /**
     * 态度评价
     */
    private String attitudeEvaluation;

    /**
     * 收费评价
     */
    private String tollEvaluation;

    /*********************投诉信息***********************/

    /**
     * 投诉内容
     */
    private String complaintContent;

    /**
     * 投诉的委托方id
     */
    private String entrustId;

    /**
     * 投诉的委托方名称
     */
    private String entrustName;

    /**
     * 涉及项目
     */
    private String projectName;

    /**
     * 涉及项目id
     */
    private String projectId;



}
