package com.workplat.imall.vo.evalaute;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @ClassName: AgencyBaseDataVO
 * @Description:主题目录下的机构
 * @Author: Yang Fan
 * @Date: 2021-07-26 14:28
 * @Version
 **/
@Data
public class AgencyBaseDataVO implements Comparable<AgencyBaseDataVO>{
    private String id;

    /**
     * 机构名称
     */
    private String name;

    /**
     * 法人代表
     */
    private String faren;

    /**
     * 注册资本(万元)
     */
    private String regCapital;

    /**
     * 业主评分
     */
    private Double ownerRating;

    /**
     * 注册资本币种
     */
    private String currency;

    @Override
    public int compareTo(@NotNull AgencyBaseDataVO o) {
        return this.ownerRating.compareTo(o.getOwnerRating());
    }
}
