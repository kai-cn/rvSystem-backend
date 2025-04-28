package com.workplat.imall.vo.projectmanage;

import com.workplat.common.Page;
import lombok.Data;

@Data
public class ProjectPublicPageVO extends Page {

    /**
     * 委托id
     */
    private String entrustId;

    /**
     * 机构id
     */
    private String agencyId;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 选取模式
     */
    private String selectionMode;

    /**
     * 资质名称
     */
    private String qualificationName;

    /**
     * 项目编码
     */
    private String purchaseNumber;

    /**
     * 状态
     */
    private String state;

    /**
     * 是否中标
     */
    private String winBid;

    private Integer perPage;
}
