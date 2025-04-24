package com.workplat.imall.vo.evalaute;

import lombok.Data;

/**
 * @ClassName: CommonEvaluateScoreVo
 * @Description:机构评论评价详情
 * @Author: Yang Fan
 * @Date: 2021-07-30 14:42
 * @Version v1.0.0
 **/
@Data
public class CommonEvaluateScoreVo {
    /**
     * 中介机构id
     */
    private String agencyId;

    /**
     * 评价类型
     */
    private String evaluateType;

    /**
     * 指标id
     */
    private String quotaId;

    /**
     * 指标名称
     */
    private String quotaName;

    /**
     * 平均得分
     */
    private Double avgScore;

    /**
     * 平均得分
     */
    private Double typeSumScore;

    /**
     * 综合分数
     */
    private Double compositeScore;
}
