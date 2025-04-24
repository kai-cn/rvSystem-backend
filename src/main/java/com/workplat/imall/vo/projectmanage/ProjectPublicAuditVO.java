package com.workplat.imall.vo.projectmanage;

import lombok.Data;

import java.util.Date;

@Data
public class ProjectPublicAuditVO {

    /**
     * 是否通过（0等待审核，1审核通过，2审核不通过）
     */
    private String adopt = "0";

    /**
     * 审核不通过原因
     */
    private String reason;

    /**
     * 审核人员ID
     */
    private String personId;

    /**
     * 审核人员姓名
     */
    private String personName;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 审核时间
     */
    private Date  auditTime = new Date();



}
