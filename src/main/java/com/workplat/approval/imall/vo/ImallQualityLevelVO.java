package com.workplat.approval.imall.vo;

import lombok.Data;

@Data
public class ImallQualityLevelVO {
    private String id;
    /**
     * 资质等级名称
     */
    private String qualityLevelName;

    /**
     * 资质等级编码
     */
    private String qualityLevelCode;

    /**
     * 资质
     */
    private String qualificationName;
}
