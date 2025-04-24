package com.workplat.imall.vo;

import lombok.Data;

/**
 * 用于中介服务事项的列表页展示
 */
@Data
public class AgencyItemListVO {

    private String id;

    /**
     * 中介服务项目名称
     */
    private String serviceName;

    /**
     * 涉及行政事项
     */
    private String itemName;

    /**
     * 对应部门
     */
    private String deptName;

    /**
     * 发布时间
     */
    private String releaseTime;

}
