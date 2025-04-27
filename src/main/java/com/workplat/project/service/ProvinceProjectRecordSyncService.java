package com.workplat.project.service;

import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.restapi.model.GenericResult;

public interface ProvinceProjectRecordSyncService {

    //采购项目发布
    GenericResult publish(ProjectPublic projectPublic);

    //采购项目修改
    GenericResult updateProject(ProjectPublic projectPublic);

    //采购项目报名
    GenericResult signUp(String projectInviteId);

    //采购项目登记中选
    GenericResult bidResult(String projectInviteId);

    //采购项目登记合同
    GenericResult submitContractRecord(String purchaseNumber);

    //采购项目结束服务
    GenericResult finish(String projectId);

    //采购项目服务评价
    GenericResult evaluation(String projectInviteId);//, EvaluateInfo evaluateInfo

    //采购项目置为无效
    GenericResult invalid(String projectPublicId);

    //采购项目上传附件
    GenericResult updateAttachment(String purchaseNumber);

}
