package com.workplat.project.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.file.service.FileEntityService;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.EvaluateInfo;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.record.ProvinceApiCallCondition;
import com.workplat.imall.service.EvaluateInfoService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.service.record.ProvinceApiCallConditionService;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.project.constant.ImallGlobal;
import com.workplat.project.entity.provinceApiEntity.*;
import com.workplat.project.service.AgencyBaseService;
import com.workplat.project.service.ProvinceProjectRecordSyncService;
import com.workplat.project.utils.StringUtil;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import okhttp3.*;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Transactional
public class ProvinceProjectRecordSyncServiceImpl implements ProvinceProjectRecordSyncService {

    @Autowired
    private ProvinceLoginYsService provinceLoginService;

    @Autowired
    private AgencyBaseService agencyBaseYsService;

    @Autowired
    private ProjectPublicService projectPublicService;

    @Autowired
    private LoginInfoService loginInfoServiceYs;

    @Autowired
    private ProjectInviteService projectInviteService;

    @Autowired
    private ProvinceApiCallConditionService provinceApiCallConditionService;

    @Autowired
    private ProjectAnnexService projectAnnexService;

    @Autowired
    private FileEntityService fileEntityService;

    @Autowired
    private EvaluateInfoService evaluateInfoService;

    @Override
    public GenericResult publish(ProjectPublic projectPublic){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        //获取基本信息
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.PURCHASE_ITEM_RELEASE);
        sb.append("?access_token=").append(accessToken);

        PurProject purProject = new PurProject();
        purProject.setProjectCode(projectPublic.getPurchaseNumber());//采购项目编码
        purProject.setProjectName(projectPublic.getProjectName());//采购项目名称
        purProject.setConfirmPrice(true);//是否确认金额
        purProject.setConsultPhone(projectPublic.getUnitLinkManPhone());//项目业主业务咨询电话
        purProject.setCreatorCellPhone(projectPublic.getUnitLinkManPhone());//联系电话
        purProject.setDataSource("JXSRSYSX");//数据来源
        purProject.setDivisionCode("361123");//行政区划代码
        purProject.setPriceDescription(projectPublic.getServiceAmountExplain());//金额说明
        purProject.setPublic(projectPublic.getShowSelectInfo());//中选机构公示
        purProject.setTyshxydm(projectPublic.getAgencyRegisterBase().getSocialCreditCode());//项目业主统一社会信用代码
        purProject.setPurOrgName(projectPublic.getAgencyRegisterBase().getUnitName());//项目业主名称
        purProject.setPurPerson(projectPublic.getUnitLinkMan());//项目联系人

        purProject.setRestrictionsForeheadType("other");//项目规模类型
        purProject.setRestrictionsForehead(1);//项目规模值,项目规模类型不为“其他”类型，非空。
        purProject.setRestrictionsDescription("无");//限制额说明,项目规模类型为“其他”类型，非空

        String selectModeType = "";
        if (projectPublic.getSelectionMode().equals("1")){
            selectModeType = "SJCQ";
        }else if (projectPublic.getSelectionMode().equals("2")){
            selectModeType = "ZJXQ";
        }else if (projectPublic.getSelectionMode().equals("3")){
            selectModeType = "WSJJ";
        }
        purProject.setSelectModeType(selectModeType);//选取模式类型

        if(selectModeType.equals("WSJJ")||selectModeType.equals("SJCQ")){
            purProject.setBiddingMode("MONEY");//报价方式,当“选取模式类型”为“WSJJ”，非空
            try{
                purProject.setLowPrice(Integer.parseInt(projectPublic.getServiceAmount()));//最低限价,当选取模式类型为“WSJJ”，非空
                purProject.setHighPrice(Integer.parseInt(projectPublic.getServiceAmount()));//最高限价,当选取模式类型为“WSJJ”，非空
            }catch (Exception e){
                e.printStackTrace();
            }
            purProject.setSelectAddress("玉山县网上中介超市");//现场见证地址,采购项目模式为“WSJJ”，“SJCQ”不为空
        }

        if(selectModeType.equals("ZJXQ")){
            AgencyBase agencyBase = agencyBaseYsService.findById(projectPublic.getDirectAgencyId());
            if(agencyBase != null){
                purProject.setDirectAgentOrgCode(agencyBase.getShxydm());//指定中介机构组织机构代码或信用代码,采购项目模式为“ZJXQ”不为空
                purProject.setDirectAgentName(agencyBase.getName());//指定中介机构名称,采购项目模式为“ZJXQ”不为空
            }
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(projectPublic.getProjectPublicAudit().getAuditTime());
        calendar.add(Calendar.DAY_OF_MONTH, 2);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        purProject.setSelectTime(sdf.format(calendar.getTime()));//选取中介时间
        purProject.setServcieContent(projectPublic.getServiceContent());//服务内容
        purProject.setServiceTimeLimit(projectPublic.getCompleteTimeLimit());//服务时限
        purProject.setShowBidResultNotice(true);//中选公告公示

        purProject.setSignUpEndTime(sdf.format(calendar.getTime()));//报名截止时间
        purProject.setSignUpStartTime(sdf.format(projectPublic.getProjectPublicAudit().getAuditTime()));//报名开始时间

        purProject.setSfyzzyq(true);//是否有资质（资格）要求
        purProject.setQualItemRelation("and");//资质项关系,当sfyzzyq为true，非空
        purProject.setQualRequire(projectPublic.getQualificationRequire());//资质要求说明,当sfyzzyq为true，非空

        Qualification qualification = projectPublic.getQualification();
        if(qualification != null){
            QualityRelation qualityRelation = new QualityRelation();
            qualityRelation.setLevelCode(qualification.getLevel().toString());
            qualityRelation.setQualItemCode(qualification.getQualityCode());
            if(!StringUtil.isEmpty(qualification.getQualityCode())){
                String qualItemCodes[] = qualification.getQualityCode().split("-");
                List<String> serviceTypeList = new ArrayList<>();
                serviceTypeList.add(qualItemCodes[0]);
                purProject.setServiceTypeList(serviceTypeList);//服务类型
            }else {
                purProject.setServiceTypeList(new ArrayList<>());
            }
            List<QualityRelation> qualityRelations = new ArrayList<>();
            qualityRelations.add(qualityRelation);
            purProject.setQualItemLists(qualityRelations);//资质树,当“是否有资质（资格）要求”为true，非空
        }else {
            purProject.setQualItemLists(new ArrayList<>());
        }

        UserInfo userInfo = new UserInfo();
        LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(projectPublic.getAgencyRegisterBase().getId());
        if (loginInfo != null){
            userInfo.setAccount(loginInfo.getUsername());
        }
        userInfo.setName(projectPublic.getAgencyRegisterBase().getUnitName());
        userInfo.setIdentityNum(projectPublic.getAgencyRegisterBase().getSocialCreditCode());

        Map<String,Object> map = new HashMap<>();
        map.put("purProject",purProject);
        map.put("operator",userInfo);
        String s1 = JSONObject.toJSONString(map);
        String s2 = s1.replaceAll("confirmPrice","isConfirmPrice");
        String s3 = s2.replaceAll("showBidResultNotice","isShowBidResultNotice");
        String s4 = s3.replaceAll("public","isPublic");

        HttpPost httpPost = new HttpPost(sb.toString());
        CloseableHttpClient httpClient = HttpClients.createDefault();
        httpPost.addHeader("Content-Type", "application/json");
        try{
            httpPost.setEntity(new StringEntity(s4,"UTF-8"));
            CloseableHttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();
            JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
            String ack_code = result.getString("ack_code");
            ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
            provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
            provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
            provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
            provinceApiCallCondition.setApiAddress(sb.toString());
            provinceApiCallCondition.setApiName("采购项目发布");
            provinceApiCallCondition.setParameter(s4);
            if(("FAILURE").equals(ack_code)){
                provinceApiCallCondition.setType(ack_code);
                provinceApiCallCondition.setMessage(result.getString("errors"));
                provinceApiCallConditionService.save(provinceApiCallCondition);
            }else if(("SUCCESS").equals(ack_code)){
                provinceApiCallCondition.setType(ack_code);
                provinceApiCallConditionService.save(provinceApiCallCondition);
            }
        }catch (IOException e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    @Override
    public GenericResult updateProject(ProjectPublic projectPublic){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        //获取基本信息
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.PURCHASE_ITEM_UPDATEPROJECT);
        sb.append(projectPublic.getPurchaseNumber());
        sb.append("?access_token=").append(accessToken);

        PurProject purProject = new PurProject();
        purProject.setProjectCode(projectPublic.getPurchaseNumber());//采购项目编码
        purProject.setProjectName(projectPublic.getProjectName());//采购项目名称
        purProject.setConfirmPrice(true);//是否确认金额
        purProject.setConsultPhone(projectPublic.getUnitLinkManPhone());//项目业主业务咨询电话
        purProject.setCreatorCellPhone(projectPublic.getUnitLinkManPhone());//联系电话
        purProject.setDataSource("JXSRSYSX");//数据来源
        purProject.setDivisionCode("361123");//行政区划代码
        purProject.setPriceDescription(projectPublic.getServiceAmountExplain());//金额说明
        purProject.setPublic(projectPublic.getShowSelectInfo());//中选机构公示
        purProject.setTyshxydm(projectPublic.getAgencyRegisterBase().getSocialCreditCode());//项目业主统一社会信用代码
        purProject.setPurOrgName(projectPublic.getAgencyRegisterBase().getUnitName());//项目业主名称
        purProject.setPurPerson(projectPublic.getUnitLinkMan());//项目联系人

        purProject.setRestrictionsForeheadType("other");//项目规模类型
        purProject.setRestrictionsForehead(1);//项目规模值,项目规模类型不为“其他”类型，非空。
        purProject.setRestrictionsDescription("无");//限制额说明,项目规模类型为“其他”类型，非空

        String selectModeType = "";
        if (projectPublic.getSelectionMode().equals("1")){
            selectModeType = "SJCQ";
        }else if (projectPublic.getSelectionMode().equals("2")){
            selectModeType = "ZJXQ";
        }else if (projectPublic.getSelectionMode().equals("3")){
            selectModeType = "WSJJ";
        }
        purProject.setSelectModeType(selectModeType);//选取模式类型

        if(selectModeType.equals("WSJJ")||selectModeType.equals("SJCQ")){
            purProject.setBiddingMode("MONEY");//报价方式,当“选取模式类型”为“WSJJ”，非空
            try{
                purProject.setLowPrice(Integer.parseInt(projectPublic.getServiceAmount()));//最低限价,当选取模式类型为“WSJJ”，非空
                purProject.setHighPrice(Integer.parseInt(projectPublic.getServiceAmount()));//最高限价,当选取模式类型为“WSJJ”，非空
            }catch (Exception e){
                e.printStackTrace();
            }
            purProject.setSelectAddress("玉山县网上中介超市");//现场见证地址,采购项目模式为“WSJJ”，“SJCQ”不为空
        }

        if(selectModeType.equals("ZJXQ")){
            AgencyBase agencyBase = agencyBaseYsService.findById(projectPublic.getDirectAgencyId());
            if(agencyBase != null){
                purProject.setDirectAgentOrgCode(agencyBase.getShxydm());//指定中介机构组织机构代码或信用代码,采购项目模式为“ZJXQ”不为空
                purProject.setDirectAgentName(agencyBase.getName());//指定中介机构名称,采购项目模式为“ZJXQ”不为空
            }
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(projectPublic.getProjectPublicAudit().getAuditTime());
        calendar.add(Calendar.DAY_OF_MONTH, 2);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        purProject.setSelectTime(sdf.format(calendar.getTime()));//选取中介时间
        purProject.setServcieContent(projectPublic.getServiceContent());//服务内容
        purProject.setServiceTimeLimit(projectPublic.getCompleteTimeLimit());//服务时限
        purProject.setShowBidResultNotice(true);//中选公告公示

        purProject.setSignUpEndTime(sdf.format(calendar.getTime()));//报名截止时间
        purProject.setSignUpStartTime(sdf.format(projectPublic.getProjectPublicAudit().getAuditTime()));//报名开始时间

        purProject.setSfyzzyq(true);//是否有资质（资格）要求
        purProject.setQualItemRelation("and");//资质项关系,当sfyzzyq为true，非空
        purProject.setQualRequire(projectPublic.getQualificationRequire());//资质要求说明,当sfyzzyq为true，非空

        Qualification qualification = projectPublic.getQualification();
        if(qualification != null){
            QualityRelation qualityRelation = new QualityRelation();
            qualityRelation.setLevelCode(qualification.getLevel().toString());
            qualityRelation.setQualItemCode(qualification.getQualityCode());
            if(!StringUtil.isEmpty(qualification.getQualityCode())){
                String qualItemCodes[] = qualification.getQualityCode().split("-");
                List<String> serviceTypeList = new ArrayList<>();
                serviceTypeList.add(qualItemCodes[0]);
                purProject.setServiceTypeList(serviceTypeList);//服务类型
            }else {
                purProject.setServiceTypeList(new ArrayList<>());
            }
            List<QualityRelation> qualityRelations = new ArrayList<>();
            qualityRelations.add(qualityRelation);
            purProject.setQualItemLists(qualityRelations);//资质树,当“是否有资质（资格）要求”为true，非空
        }else {
            purProject.setQualItemLists(new ArrayList<>());
        }

        UserInfo userInfo = new UserInfo();
        LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(projectPublic.getAgencyRegisterBase().getId());
        if (loginInfo != null){
            userInfo.setAccount(loginInfo.getUsername());
        }
        userInfo.setName(projectPublic.getAgencyRegisterBase().getUnitName());
        userInfo.setIdentityNum(projectPublic.getAgencyRegisterBase().getSocialCreditCode());

        Map<String,Object> map = new HashMap<>();
        map.put("purProject",purProject);
        map.put("operator",userInfo);
        String s1 = JSONObject.toJSONString(map);
        String s2 = s1.replaceAll("confirmPrice","isConfirmPrice");
        String s3 = s2.replaceAll("showBidResultNotice","isShowBidResultNotice");
        String s4 = s3.replaceAll("public","isPublic");

        HttpPost httpPost = new HttpPost(sb.toString());
        CloseableHttpClient httpClient = HttpClients.createDefault();
        httpPost.addHeader("Content-Type", "application/json");
        try{
            httpPost.setEntity(new StringEntity(s4,"UTF-8"));
            CloseableHttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();
            JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
            String ack_code = result.getString("ack_code");
            ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
            provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
            provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
            provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
            provinceApiCallCondition.setApiAddress(sb.toString());
            provinceApiCallCondition.setApiName("采购项目修改");
            provinceApiCallCondition.setParameter(s4);
            if(("FAILURE").equals(ack_code)){
                provinceApiCallCondition.setType(ack_code);
                provinceApiCallCondition.setMessage(result.getString("errors"));
                provinceApiCallConditionService.save(provinceApiCallCondition);
            }else if(("SUCCESS").equals(ack_code)){
                provinceApiCallCondition.setType(ack_code);
                provinceApiCallConditionService.save(provinceApiCallCondition);
            }
        }catch (IOException e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    @Override
    public GenericResult signUp(String projectInviteId){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        ProjectInvite projectInvite = projectInviteService.findById(projectInviteId);
        if(projectInvite != null){
            ProjectPublic projectPublic = projectPublicService.findById(projectInvite.getProjectPublicId());
            if (projectPublic != null){

                StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
                sb.append(ImallGlobal.PURCHASE_ITEM_SIGNUP);
                sb.append(projectPublic.getPurchaseNumber());
                sb.append("?access_token=").append(accessToken);

                List<SignUpRecord> signUpRecords = new ArrayList<>();
                AgencyBase agencyBase = agencyBaseYsService.findById(projectInvite.getAgencyId());
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                if(agencyBase != null){
                    SignUpRecord signUpRecord = new SignUpRecord();
                    signUpRecord.setAgentName(agencyBase.getName());//中介企业名称
                    signUpRecord.setAddress(agencyBase.getBgAddr());//联系地址
                    signUpRecord.setAgentOrgCode(agencyBase.getShxydm());//中介企业组织机构代码或信用代码
                    signUpRecord.setBsContactCellphone(agencyBase.getLinkManPhone());//业务联系人电话
                    signUpRecord.setBsContactName(agencyBase.getLinkManName());//业务联系人姓名
                    signUpRecord.setCellphone(agencyBase.getLinkManName());//移动电话
                    signUpRecord.setEmail(agencyBase.getLinkManEmail());//联系邮箱
                    signUpRecord.setEnterBiding(false);//是否参与现场投标
                    signUpRecord.setProjectCode(projectPublic.getPurchaseNumber());//项目编码
                    signUpRecord.setPostalCode(agencyBase.getOfficeEmail());//邮编
                    signUpRecord.setSignUpTime(sdf.format(projectInvite.getApplyTime()));//报名时间
                    signUpRecord.setTelephone(agencyBase.getLinkManName());//固定电话
                    signUpRecords.add(signUpRecord);
                }

                UserInfo userInfo = new UserInfo();
                LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(projectPublic.getAgencyRegisterBase().getId());
                if (loginInfo != null){
                    userInfo.setAccount(loginInfo.getUsername());
                }
                userInfo.setName(projectPublic.getAgencyRegisterBase().getUnitName());
                userInfo.setIdentityNum(projectPublic.getAgencyRegisterBase().getSocialCreditCode());

                Map<String,Object> map = new HashMap<>();
                map.put("bsSignUpList",signUpRecords);
                map.put("operator",userInfo);
                Map<String,Object> dataMap = new HashMap<>();
                String s1 = JSONObject.toJSONString(map);
                String s2 = s1.replaceAll("enterBiding","isEnterBiding");

                HttpPost httpPost = new HttpPost(sb.toString());
                CloseableHttpClient httpClient = HttpClients.createDefault();
                httpPost.addHeader("Content-Type", "application/json");
                try{
                    httpPost.setEntity(new StringEntity(s2,"UTF-8"));
                    CloseableHttpResponse response = httpClient.execute(httpPost);
                    HttpEntity entity = response.getEntity();
                    JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
                    String ack_code = result.getString("ack_code");
                    ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
                    provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
                    provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
                    provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
                    provinceApiCallCondition.setApiAddress(sb.toString());
                    provinceApiCallCondition.setApiName("采购项目报名");
                    provinceApiCallCondition.setParameter(s2);
                    if(("FAILURE").equals(ack_code)){
                        provinceApiCallCondition.setType(ack_code);
                        provinceApiCallCondition.setMessage(result.getString("errors"));
                        provinceApiCallConditionService.save(provinceApiCallCondition);
                    }else if(("SUCCESS").equals(ack_code)){
                        provinceApiCallCondition.setType(ack_code);
                        provinceApiCallConditionService.save(provinceApiCallCondition);
                    }
                }catch (IOException e){
                    return FailureResult.create(e.getMessage());
                }
            }
        }
        return SuccessResult.create();
    }

    @Override
    public GenericResult bidResult(String projectInviteId){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        ProjectInvite projectInvite = projectInviteService.findById(projectInviteId);
        if(projectInvite != null){
            ProjectPublic projectPublic = projectPublicService.findById(projectInvite.getProjectPublicId());
            if (projectPublic != null){
                //获取基本信息
                StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
                sb.append(ImallGlobal.PURCHASE_ITEM_BIDRESULT);
                sb.append(projectPublic.getPurchaseNumber());
                sb.append("?access_token=").append(accessToken);
                AgencyBase agencyBase = agencyBaseYsService.findById(projectInvite.getAgencyId());
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                List<BidWinRecord> bidWinRecords = new ArrayList<>();
                if(agencyBase != null){
                    BidWinRecord bidWinRecord = new BidWinRecord();
                    bidWinRecord.setAgentName(agencyBase.getName());//中选中介企业名称
                    bidWinRecord.setAgentOrgCode(agencyBase.getShxydm());//中选中介企业组织机构代码或信用代码
                    if(StringUtil.isNotEmpty(projectInvite.getQuotedPrice())){
                        bidWinRecord.setPrice(Integer.parseInt(projectInvite.getQuotedPrice()));//中选金额
                    }else{
                        bidWinRecord.setPrice(0);//中选金额
                    }
                    bidWinRecord.setProjectCode(projectPublic.getPurchaseNumber());//项目编码
                    bidWinRecord.setRegisterTime(sdf.format(projectInvite.getRegistrationTime()));//登记中选时间
                    bidWinRecords.add(bidWinRecord);
                }
                UserInfo userInfo = new UserInfo();
                LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(projectPublic.getAgencyRegisterBase().getId());
                if (loginInfo != null){
                    userInfo.setAccount(loginInfo.getUsername());
                }
                userInfo.setName(projectPublic.getAgencyRegisterBase().getUnitName());
                userInfo.setIdentityNum(projectPublic.getAgencyRegisterBase().getSocialCreditCode());

                Map<String,Object> map = new HashMap<>();
                map.put("bsBidResultList",bidWinRecords);
                map.put("operator",userInfo);
                String s1 = JSONObject.toJSONString(map);

                HttpPost httpPost = new HttpPost(sb.toString());
                CloseableHttpClient httpClient = HttpClients.createDefault();
                httpPost.addHeader("Content-Type", "application/json");
                try{
                    httpPost.setEntity(new StringEntity(s1,"UTF-8"));
                    CloseableHttpResponse response = httpClient.execute(httpPost);
                    HttpEntity entity = response.getEntity();
                    JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
                    String ack_code = result.getString("ack_code");
                    ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
                    provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
                    provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
                    provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
                    provinceApiCallCondition.setApiAddress(sb.toString());
                    provinceApiCallCondition.setApiName("采购项目登记中选");
                    provinceApiCallCondition.setParameter(s1);
                    if(("FAILURE").equals(ack_code)){
                        provinceApiCallCondition.setType(ack_code);
                        provinceApiCallCondition.setMessage(result.getString("errors"));
                        provinceApiCallConditionService.save(provinceApiCallCondition);
                    }else if(("SUCCESS").equals(ack_code)){
                        provinceApiCallCondition.setType(ack_code);
                        provinceApiCallConditionService.save(provinceApiCallCondition);
                    }
                }catch (IOException e){
                    return FailureResult.create(e.getMessage());
                }
            }
        }
        return SuccessResult.create();
    }

    @Override
    public GenericResult submitContractRecord(String purchaseNumber){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        //获取基本信息
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.PURCHASE_ITEM_CONTRACT);
        sb.append(purchaseNumber);
        sb.append("?access_token=").append(accessToken);

        List<ProjectPublic> list = projectPublicService.findByPurchaseNumber(purchaseNumber);
        if(list != null && list.size() > 0){
            ProjectPublic projectPublic = list.get(0);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_MONTH, Integer.parseInt(projectPublic.getCompleteTimeLimit()));
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            ContractRecord contractRecord = new ContractRecord();
            contractRecord.setContractCode(projectPublic.getPurchaseNumber());
            contractRecord.setProjectCode(projectPublic.getPurchaseNumber());
            contractRecord.setServiceContent(projectPublic.getServiceContent());
            contractRecord.setContractServiceBeginTime(sdf.format(new Date()));
            contractRecord.setContractServiceEndTime(sdf.format(calendar.getTime()));
            contractRecord.setContractSignTime(sdf.format(new Date()));
            contractRecord.setSubmitTime(sdf.format(new Date()));
            contractRecord.setRegistrationMaterials(projectPublic.getProjectName());

            UserInfo userInfo = new UserInfo();
            LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(projectPublic.getAgencyRegisterBase().getId());
            if (loginInfo != null){
                userInfo.setAccount(loginInfo.getUsername());
            }
            userInfo.setName(projectPublic.getAgencyRegisterBase().getUnitName());
            userInfo.setIdentityNum(projectPublic.getAgencyRegisterBase().getSocialCreditCode());

            Map<String,Object> map = new HashMap<>();
            map.put("bsContract",contractRecord);
            map.put("operator",userInfo);
            String s1 = JSONObject.toJSONString(map);

            HttpPost httpPost = new HttpPost(sb.toString());
            CloseableHttpClient httpClient = HttpClients.createDefault();
            httpPost.addHeader("Content-Type", "application/json");
            try{
                httpPost.setEntity(new StringEntity(s1,"UTF-8"));
                CloseableHttpResponse response = httpClient.execute(httpPost);
                HttpEntity entity = response.getEntity();
                JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
                String ack_code = result.getString("ack_code");
                ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
                provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
                provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
                provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
                provinceApiCallCondition.setApiAddress(sb.toString());
                provinceApiCallCondition.setApiName("采购项目登记合同");
                provinceApiCallCondition.setParameter(s1);
                if(("FAILURE").equals(ack_code)){
                    provinceApiCallCondition.setType(ack_code);
                    provinceApiCallCondition.setMessage(result.getString("errors"));
                    provinceApiCallConditionService.save(provinceApiCallCondition);
                }else if(("SUCCESS").equals(ack_code)){
                    provinceApiCallCondition.setType(ack_code);
                    provinceApiCallConditionService.save(provinceApiCallCondition);
                }
            }catch (IOException e){
                return FailureResult.create(e.getMessage());
            }
        }
        return SuccessResult.create();
    }

    @Override
    public GenericResult finish(String projectId){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        if(projectPublic != null){
            //获取基本信息
            StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
            sb.append(ImallGlobal.PURCHASE_ITEM_FINISH);
            sb.append(projectPublic.getPurchaseNumber());
            sb.append("?access_token=").append(accessToken);

            List<ProjectInvite> projectInviteList = projectInviteService.findWinAgencyByProjectPublicId(projectPublic.getId());
            FinishRecord finishRecord = new FinishRecord();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if(projectInviteList != null && projectInviteList.size() > 0) {
                ProjectInvite projectInvite = projectInviteList.get(0);
                finishRecord.setProjectCode(projectPublic.getPurchaseNumber());
                finishRecord.setEndTime(sdf.format(new Date()));//projectPublic.getFinishTime();
                if (StringUtil.isNotEmpty(projectInvite.getQuotedPrice())) {
                    finishRecord.setPrice(Integer.parseInt(projectInvite.getQuotedPrice()));//中选金额
                } else {
                    finishRecord.setPrice(0);//中选金额
                }
                finishRecord.setStatus("serviceFinish");
                finishRecord.setSubmitTime(sdf.format(new Date()));
            }

            UserInfo userInfo = new UserInfo();
            LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(projectPublic.getAgencyRegisterBase().getId());
            if (loginInfo != null){
                userInfo.setAccount(loginInfo.getUsername());
            }
            userInfo.setName(projectPublic.getAgencyRegisterBase().getUnitName());
            userInfo.setIdentityNum(projectPublic.getAgencyRegisterBase().getSocialCreditCode());

            Map<String,Object> map = new HashMap<>();
            map.put("bsFinish",finishRecord);
            map.put("operator",userInfo);
            String s1 = JSONObject.toJSONString(map);

            HttpPost httpPost = new HttpPost(sb.toString());
            CloseableHttpClient httpClient = HttpClients.createDefault();
            httpPost.addHeader("Content-Type", "application/json");
            try{
                httpPost.setEntity(new StringEntity(s1,"UTF-8"));
                CloseableHttpResponse response = httpClient.execute(httpPost);
                HttpEntity entity = response.getEntity();
                JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
                String ack_code = result.getString("ack_code");
                ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
                provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
                provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
                provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
                provinceApiCallCondition.setApiAddress(sb.toString());
                provinceApiCallCondition.setApiName("采购项目结束服务");
                provinceApiCallCondition.setParameter(s1);
                if(("FAILURE").equals(ack_code)){
                    provinceApiCallCondition.setType(ack_code);
                    provinceApiCallCondition.setMessage(result.getString("errors"));
                    provinceApiCallConditionService.save(provinceApiCallCondition);
                }else if(("SUCCESS").equals(ack_code)){
                    provinceApiCallCondition.setType(ack_code);
                    provinceApiCallConditionService.save(provinceApiCallCondition);
                }
            }catch (IOException e){
                return FailureResult.create(e.getMessage());
            }
        }
        return SuccessResult.create();
    }

    @Override
    public GenericResult evaluation(String projectInviteId){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        ProjectInvite projectInvite = projectInviteService.findById(projectInviteId);
        ProjectPublic projectPublic = projectPublicService.findById(projectInvite.getProjectPublicId());
        EvaluateInfo evaluateInfo = evaluateInfoService.findByProjectInviteId(projectInviteId);

        if(projectPublic != null) {
            //获取基本信息
            StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
            sb.append(ImallGlobal.PURCHASE_ITEM_EVALUATION);
            sb.append(projectPublic.getPurchaseNumber());
            sb.append("?access_token=").append(accessToken);

            ServiceEvalution serviceEvaluation = new ServiceEvalution();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            serviceEvaluation.setProjectCode(projectPublic.getPurchaseNumber());
            serviceEvaluation.setSubmitTime(sdf.format(new Date()));
            serviceEvaluation.setEvaluationContent(evaluateInfo.getComprehensiveEvaluation());
            try{
                serviceEvaluation.setServicePrice(Integer.parseInt(evaluateInfo.getTollEvaluation()));
                serviceEvaluation.setServiceQuality(Integer.parseInt(evaluateInfo.getQualityEvaluation()));
                serviceEvaluation.setServiceTimeLimit(Integer.parseInt(evaluateInfo.getTimeLimitEvaluation()));
                serviceEvaluation.setServicManner(Integer.parseInt(evaluateInfo.getAttitudeEvaluation()));
                serviceEvaluation.setServiceStandard(Integer.parseInt(evaluateInfo.getComprehensiveEvaluation()));
            }catch (Exception e){
                e.printStackTrace();
            }

            UserInfo userInfo = new UserInfo();
            LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(projectPublic.getAgencyRegisterBase().getId());
            if (loginInfo != null){
                userInfo.setAccount(loginInfo.getUsername());
            }
            userInfo.setName(projectPublic.getAgencyRegisterBase().getUnitName());
            userInfo.setIdentityNum(projectPublic.getAgencyRegisterBase().getSocialCreditCode());

            Map<String,Object> map = new HashMap<>();
            map.put("serviceEvaluation",serviceEvaluation);
            map.put("operator",userInfo);
            String s1 = JSONObject.toJSONString(map);

            HttpPost httpPost = new HttpPost(sb.toString());
            CloseableHttpClient httpClient = HttpClients.createDefault();
            httpPost.addHeader("Content-Type", "application/json");
            try{
                httpPost.setEntity(new StringEntity(s1,"UTF-8"));
                CloseableHttpResponse response = httpClient.execute(httpPost);
                HttpEntity entity = response.getEntity();
                JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
                String ack_code = result.getString("ack_code");
                ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
                provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
                provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
                provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
                provinceApiCallCondition.setApiAddress(sb.toString());
                provinceApiCallCondition.setApiName("采购项目服务评价");
                provinceApiCallCondition.setParameter(s1);
                if(("FAILURE").equals(ack_code)){
                    provinceApiCallCondition.setType(ack_code);
                    provinceApiCallCondition.setMessage(result.getString("errors"));
                    provinceApiCallConditionService.save(provinceApiCallCondition);
                }else if(("SUCCESS").equals(ack_code)){
                    provinceApiCallCondition.setType(ack_code);
                    provinceApiCallConditionService.save(provinceApiCallCondition);
                }
            }catch (IOException e){
                return FailureResult.create(e.getMessage());
            }
        }
        return SuccessResult.create();
    }

    @Override
    public GenericResult invalid(String projectPublicId){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        ProjectPublic projectPublic = projectPublicService.findById(projectPublicId);

        //获取基本信息
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.PURCHASE_ITEM_INVALID);
        sb.append(projectPublic.getPurchaseNumber());
        sb.append("?access_token=").append(accessToken);

        InvalidRecord invalidRecord = new InvalidRecord();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        invalidRecord.setProjectCode(projectPublic.getPurchaseNumber());
        invalidRecord.setSubmitTime(sdf.format(new Date()));
        invalidRecord.setReason("无");

        UserInfo userInfo = new UserInfo();
        LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(projectPublic.getAgencyRegisterBase().getId());
        if (loginInfo != null){
            userInfo.setAccount(loginInfo.getUsername());
        }
        userInfo.setName(projectPublic.getAgencyRegisterBase().getUnitName());
        userInfo.setIdentityNum(projectPublic.getAgencyRegisterBase().getSocialCreditCode());

        Map<String,Object> map = new HashMap<>();
        map.put("bsZwwx",invalidRecord);
        map.put("operator",userInfo);
        String s1 = JSONObject.toJSONString(map);

        HttpPost httpPost = new HttpPost(sb.toString());
        CloseableHttpClient httpClient = HttpClients.createDefault();
        httpPost.addHeader("Content-Type", "application/json");
        try{
            httpPost.setEntity(new StringEntity(s1,"UTF-8"));
            CloseableHttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();
            JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
            String ack_code = result.getString("ack_code");
            ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
            provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
            provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
            provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
            provinceApiCallCondition.setApiAddress(sb.toString());
            provinceApiCallCondition.setApiName("采购项目置为无效");
            provinceApiCallCondition.setParameter(s1);
            if(("FAILURE").equals(ack_code)){
                provinceApiCallCondition.setType(ack_code);
                provinceApiCallCondition.setMessage(result.getString("errors"));
                provinceApiCallConditionService.save(provinceApiCallCondition);
            }else if(("SUCCESS").equals(ack_code)){
                provinceApiCallCondition.setType(ack_code);
                provinceApiCallConditionService.save(provinceApiCallCondition);
            }
        }catch (IOException e){
            return FailureResult.create(e.getMessage());
        }

        return SuccessResult.create();
    }

    @Override
    public GenericResult updateAttachment(String purchaseNumber){
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }

        //获取基本信息
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.PURCHASE_ITEM_UPDATE);
        sb.append(purchaseNumber);
        sb.append("/contract");
        sb.append("?access_token=").append(accessToken);

        List<ProjectPublic> projectPublicList = projectPublicService.findByPurchaseNumber(purchaseNumber);
        if(projectPublicList != null && projectPublicList.size() > 0){

            ProjectPublic projectPublic = projectPublicList.get(0);
            List<ProjectAnnex> projectAnnexList = projectAnnexService.findByRelationId(projectPublic.getId());

            if(projectAnnexList != null && projectAnnexList.size() > 0){
                for(ProjectAnnex projectAnnex : projectAnnexList) {
                    FileEntity fileEntity = fileEntityService.findById(projectAnnex.getFileId());
                    File file = new File("/workspace/filetemp/"+fileEntity.getFileName());
                    if(!file.getParentFile().exists()){
                        file.getParentFile().mkdirs();
                    }
                    if(!file.exists()){
                        try{
                            file.createNewFile();
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    FileOutputStream fos = null;
                    try{
                        fos = new FileOutputStream(file);
                        fos.write(fileEntity.getContent(),0,fileEntity.getContent().length);
                        fos.flush();

                        OkHttpClient client = new OkHttpClient().newBuilder()
                                .build();
                        MediaType mediaType = MediaType.parse("text/plain");

                        RequestBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                                .addFormDataPart("file",file.getName(), RequestBody.create(MediaType.parse("application/octet-stream"), file))
                                .build();

                        Request request = new Request.Builder()
                                .url(sb.toString())
                                .method("POST", body)
                                .build();

                        Response response = client.newCall(request).execute();
                        JSONObject result = JSONObject.parseObject(response.body().string());
                        String ack_code = result.getString("ack_code");
                        ProvinceApiCallCondition provinceApiCallCondition = new ProvinceApiCallCondition();
                        provinceApiCallCondition.setProjectPublicId(projectPublic.getId());
                        provinceApiCallCondition.setPurchaseNumber(projectPublic.getPurchaseNumber());
                        provinceApiCallCondition.setEntryDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now()));
                        provinceApiCallCondition.setApiAddress(sb.toString());
                        provinceApiCallCondition.setApiName("采购项目上传附件");
                        provinceApiCallCondition.setParameter(projectAnnex.getFileName());
                        if(("FAILURE").equals(ack_code)){
                            provinceApiCallCondition.setType(ack_code);
                            provinceApiCallCondition.setMessage(result.getString("errors"));
                            provinceApiCallConditionService.save(provinceApiCallCondition);
                        }else if(("SUCCESS").equals(ack_code)){
                            provinceApiCallCondition.setType(ack_code);
                            provinceApiCallConditionService.save(provinceApiCallCondition);
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }finally {
                        if (null != fos){
                            try {
                                fos.close();
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        file.delete();
                    }

                }
            }
        }
        return SuccessResult.create();
    }

}
