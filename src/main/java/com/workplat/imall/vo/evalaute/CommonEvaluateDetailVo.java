package com.workplat.imall.vo.evalaute;

import lombok.Data;

/**
 * @ClassName: CommonEvaluateDetail
 * @Description:机构评分明细
 * @Author: Yang Fan
 * @Date: 2021-07-21 15:37
 * @Version
 **/
@Data
public class CommonEvaluateDetailVo {

    /**
     * 序号
     */
    private String rowNo;
    /**
     * 中介机构id
     */
    private String agencyBaseId;

    /**
     * 机构名称
     */
    private String name;

    /**
     * 社会信用代码
     */
    private String shxydm;

    /**
     * 法人代表
     */
    private String faren;

    /**
     * 联系人
     */
    private String linkManName;

    /**
     * 联系电话
     */
    private String linkManPhone;


    /**
     * 业主评分
     */
    private Double ownerRating;

    /**
     * 业主评分次数
     */
    private Integer ownerRatingCount;


    /**
     * 行业评分
     */
    private Double industryRating;

    /**
     * 行业评分次数
     */
    private Integer industryRatingCount;

    /**
     * 工改办评分
     */
    private Double workReformRating;

    /**
     * 工改办评分次数
     */
    private Integer workReformRatingCount;

    /**
     * 等级（A,B,C,D）
     */
    private String grade;

    /**
     * 评论总分
     */
    private Double sumScore;
}
