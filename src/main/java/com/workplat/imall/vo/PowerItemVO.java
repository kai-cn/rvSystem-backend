package com.workplat.imall.vo;

import lombok.Data;

@Data
public class PowerItemVO {

    /**
     * 权力名称
     */
    private String itemName;

    /**
     * 权力类型代码
     * 见代码字典“权力类型”，单选
     */
    private String powerType;

    /**
     * 实施主体
     * 见代码字典“机构部门”，单选
     */
    private String implementSubject;

    /**
     * 行使层级部门及内容
     */
    private String useLevelContent;

    /**
     * 行使层级
     * 见代码字典表”行使层级”，可多选，用逗号隔开
     */
    private String useLevel;

    /**
     * 备注
     */
    private String remark;

    /**
     * 价格管理方式
     */
    private String priceControl;

    /**
     * 时限说明
     */
    private String timeLimitExplain;

    /**
     * 时限要求
     */
    private String timeLimitRequire;

    /**
     * 服务结果
     */
    private String serviceResult;

    /**
     * 关系说明
     */
    private String relationExplain;
}
