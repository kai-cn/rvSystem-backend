package com.workplat.imall.vo;

import lombok.Data;

@Data
public class AuditVO {

    /**
     * 审核的机构/项目名称
     */
    private String name;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 区分是机构还是资质
     */
    private String state;




}
