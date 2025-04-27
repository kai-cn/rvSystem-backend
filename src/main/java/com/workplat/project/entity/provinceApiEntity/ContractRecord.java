package com.workplat.project.entity.provinceApiEntity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContractRecord {
    //项目编码
    private String projectCode;
    //提交时间
    private String submitTime;
    //合同编号
    private String contractCode;
    //合同签订时间
    private String contractSignTime;
    //合同名称
    private String registrationMaterials;
    //合同服务期限起
    private String contractServiceBeginTime;
    //合同服务期限止
    private String contractServiceEndTime;
    //服务内容
    private String serviceContent;

}
