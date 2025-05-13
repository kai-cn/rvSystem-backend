package com.workplat.imall.vo;

import com.workplat.common.Page;
import lombok.Data;

import java.util.List;

@Data
public class AgencyBasePageVO extends Page {

    /**
     * 机构名称
     */
    private String name;

    /**
     * 服务分类
     */
    private String levelCode;

    /**
     * 服务类型id（根节点）
     */
    private String qualificationId;

    /**
     * 服务等级
     */
    private String qualificationLevel;

    /**
     * 排除的中介机构
     */
    private List<AgencyBaseVO> excludeAgency;

    private List<String> ids;

    /**
     * 是否本地化
     */
    private String isLocalCompany;

    /**
     * 是否择优选取
     */
    private Boolean preferential = false;

    /**
     * 星级评价
     */
    private String starRating;

    private Integer perPage;

}
