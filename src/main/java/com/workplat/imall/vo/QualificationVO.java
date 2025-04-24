package com.workplat.imall.vo;

import lombok.Data;

@Data
public class QualificationVO {

    /**
     * 资质层级代码（0001 0001 0001）
     */
    private String levelCode;

    /**
     * 资质名称
     */
    private String qualityName;

    /**
     * 资质图标（fileId）
     */
    private String catalogImage;

    /**
     * 选中的资质图标（fileId）
     */
    private String selectImage;

    /**
     * 综合评价
     */
    private String overallMerit;

    /**
     * 资质要求说明
     */
    private String requireExplain;





}
