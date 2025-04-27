package com.workplat.approval.imall.api.provinceapi;

import com.workplat.project.service.ProvinceProjectRecordSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/provice/project/sync")
public class ProvinceProjectRecordSyncApi {

    @Autowired
    private ProvinceProjectRecordSyncService provinceProjectRecordSyncService;

    @PostMapping(value = "/signUp",produces = "application/json; charset=utf-8")
    public void signUp(String projectInviteId){
        provinceProjectRecordSyncService.signUp(projectInviteId);
    }

    @PostMapping(value = "/bidResult",produces = "application/json; charset=utf-8")
    public void bidResult(String projectInviteId){
        provinceProjectRecordSyncService.bidResult(projectInviteId);
    }

    @PostMapping(value = "/submitContractRecord",produces = "application/json; charset=utf-8")
    public void submitContractRecord(String purchaseNumber){
        provinceProjectRecordSyncService.submitContractRecord(purchaseNumber);
    }

    @PostMapping(value = "/finish",produces = "application/json; charset=utf-8")
    public void finish(String projectId){
        provinceProjectRecordSyncService.finish(projectId);
    }

    @PostMapping(value = "/evaluation",produces = "application/json; charset=utf-8")
    public void evaluation(String projectInviteId){
        provinceProjectRecordSyncService.evaluation(projectInviteId);
    }

    @PostMapping(value = "/invalid",produces = "application/json; charset=utf-8")
    public void invalid(String projectPublicId){
        provinceProjectRecordSyncService.invalid(projectPublicId);
    }

    @PostMapping(value = "/updateAttachment",produces = "application/json; charset=utf-8")
    public void updateAttachment(String purchaseNumber){
        provinceProjectRecordSyncService.updateAttachment(purchaseNumber);
    }
}
