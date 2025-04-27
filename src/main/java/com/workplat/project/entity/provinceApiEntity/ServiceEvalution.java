package com.workplat.project.entity.provinceApiEntity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServiceEvalution {
    //项目编码
    private String projectCode;
    //提交时间
    private String submitTime;
    //服务质量,取值范围为1星-5星
    private Integer serviceQuality;
    //服务时效,取值范围为1星-5星
    private Integer serviceTimeLimit;
    //服务态度,取值范围为1星-5星
    private Integer servicManner;
    //服务收费,取值范围为1星-5星
    private Integer servicePrice;
    //服务规范,取值范围为1星-5星
    private Integer serviceStandard;
    //总体评价
    private String evaluationContent;
}

