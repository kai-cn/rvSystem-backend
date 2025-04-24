package com.workplat.imall.vo.projectmanage;

import lombok.Data;

/**
 * 报名表VO
 */
@Data
public class ProjectInviteVO {
    /**
     * 邀请表的id
     */
    private String id;

    /**
     * 机构名称
     */
    private String agencyName;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目id
     */
    private String projectId;

    /**
     * 发布时间
     */
    private String releaseTime;

    /**
     * 业主单位名称
     */
    private String unitName;

    /**
     * 中选时间
     */
    private String winBidTime;
}
