package com.workplat.imall.vo;

import lombok.Data;

/**
 * 用于列表展示
 */
@Data
public class AgencyBaseListVO {

    private String id;

    /**
     * 机构名称
     */
    private String name;

    /**
     * 单位性质（企业|）
     */
    private String unitType;

    /**
     * 归属地
     */
    private String registerAddr;

    /**
     * 服务类型
     */
    private String serviceType;

    /**
     * 星级评价
     */
    private String starRating;

    /**
     * 一般失信行为
     */
    private String breakPromise;

    /**
     * 社会信用代码
     */
    private String shxydm;

    /**
     * 联系人
     */
    private String linkManName;

    /**
     * 联系电话
     */
    private String linkManPhone;

}
