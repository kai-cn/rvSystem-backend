package com.workplat.imall.vo;

import lombok.Data;

@Data
public class StatisticsVO {


    /**
     * 进驻机构数量
     */
    private Integer numberOfEntryAgencies = 0;

    /**
     * 项目单位数量
     */
    private Integer projectNum = 0;


    /**
     * 当天发布项目数
     */
    private Integer dayProjectNum = 0;

    /**
     * 当天选中数量
     */
    private Integer daySelectNum = 0;

    /**
     * 当月选中数量
     */
    private Integer monthSelectNum = 0;

    /**
     * 共完成选取总数
     */
    private Integer totalNumber = 0;

}
