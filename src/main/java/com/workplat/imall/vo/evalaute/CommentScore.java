package com.workplat.imall.vo.evalaute;

import lombok.Data;

/**
 * @ClassName: CommentScore
 * @Description:评论分数
 * @Author: Yang Fan
 * @Date: 2021-07-23 11:09
 * @Version v1.0.0
 **/
@Data
public class CommentScore {

    /**
     * 中介机构信息
     */
    private String agencyBaseId;

    /**
     * 评价类型
     */
    private String evaluateType;

    /**
     * 得分
     */
    private Double score;

    /**
     * 累计次数
     */
    private Integer count;
}