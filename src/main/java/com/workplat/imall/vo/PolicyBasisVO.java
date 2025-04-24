package com.workplat.imall.vo;

import lombok.Data;

@Data
public class PolicyBasisVO {

    /**
     * 法律法规名称
     */
    private String name;

    /**
     * 依据文号
     */
    private String wenhao;

    /**
     * 颁布机关
     */
    private String deptName;

    /**
     * 条款号
     */
    private String clauseNo;

    /**
     * 条款具体内容
     */
    private String context;



}
