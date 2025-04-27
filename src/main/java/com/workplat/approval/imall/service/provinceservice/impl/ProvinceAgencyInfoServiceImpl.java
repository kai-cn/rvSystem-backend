package com.workplat.approval.imall.service.provinceservice.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.imall.api.provinceapi.ProvinceLoginService;
import com.workplat.approval.imall.constant.ImallGlobal;
import com.workplat.approval.imall.entity.provinceentity.PullAgencyErrRecord;
import com.workplat.approval.imall.service.*;
import com.workplat.approval.imall.service.provinceservice.ProvinceAgencyInfoService;
import com.workplat.approval.imall.service.provinceservice.PullAgencyErrRecordService;
import com.workplat.approval.plat.utils.YsHttpUtils;
import com.workplat.imall.entity.*;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.service.AgencyReviewInfoService;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.utils.MD5Util;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Transactional
public class ProvinceAgencyInfoServiceImpl implements ProvinceAgencyInfoService {

    @Autowired
    private ProvinceLoginService provinceLoginService;
    @Autowired
    private AgencyBaseYsService agencyBaseYsService;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private QualificationCategoryServiceYs qualificationCategoryServiceYs;
    @Autowired
    private AgencyReviewInfoService agencyReviewInfoService;
    @Autowired
    private AgencyQualityAuditServiceYs agencyQualityAuditServiceYs;
    @Autowired
    private AgencyQualificationServiceYs agencyQualificationServiceYs;
    @Autowired
    private PullAgencyErrRecordService pullAgencyErrRecordService;
    @Autowired
    private AuthorizedPersonnelYsService authorizedPersonnelYsService;
    @Autowired
    private LoginInfoServiceYs loginInfoServiceYs;

    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    /**
     * 查询中介机构变更日志
     * @return
     */
    @Override
    public GenericResult agentChangeLog(String tyshxydm) {
        String accessToken ;
        try {
            accessToken = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            return FailureResult.create("获取accessToken失败");
        }
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.AGENT_ARCHIVES_CHANGELOGLIST);
        sb.append("?access_token=").append(accessToken);
        sb.append("&lastModifiedDate=").append("2021-07-08");
        sb.append("&creditCode=" + tyshxydm);

        String s = YsHttpUtils.doGet(sb.toString());
        JSONObject jsonObject = JSON.parseObject(s);
        JSONArray data = jsonObject.getJSONArray("data");
        if(data == null || data.size() == 0){
            return FailureResult.create("未查询到该机构的变更日志，请联系省平台同步变更日志！");
        }else{
            GenericResult agentArchivesSyncResult = agentArchivesSync(accessToken,tyshxydm);
            if(agentArchivesSyncResult.isSuccess()){
                GenericResult qualificationInfoSyncResult = qualificationInfoSync(accessToken,tyshxydm);
                if(qualificationInfoSyncResult.isSuccess()){
                    GenericResult agentBizAuthorizedSyncResult = agentBizAuthorizedSync(tyshxydm);
                    if(!agentBizAuthorizedSyncResult.isSuccess()){
                        return agentBizAuthorizedSyncResult;
                    }
                }else{
                    return qualificationInfoSyncResult;
                }
            }else{
                return agentArchivesSyncResult;
            }
        }
        return SuccessResult.create();
    }

    private GenericResult agentArchivesSync(String accessToken, String creditCode){
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.AGENT_ARCHIVES_LIST);
        sb.append("?access_token=").append(accessToken);
        sb.append("&creditCode=").append(creditCode);
        String s = YsHttpUtils.doGet(sb.toString());
        JSONObject jsonObject = JSON.parseObject(s);
        JSONObject data = jsonObject.getJSONObject("data");
        if(data == null){
            return FailureResult.create("未查询到该机构的基本信息，请联系省平台同步！");
        }
        String name = data.getString("name");
        String inTime = data.getString("inTime");
        //注册地址
        String registeredAddress = data.getString("registeredAddress");
        //法定代表人
        String representativeName = data.getString("representativeName");
        //法定代表人（或负责人）身份证类型
        String representativeIdType = data.getString("representativeIdType");
        //法定代表人（或负责人）身份证号码
        String representativeIdNumber = data.getString("representativeIdNumber");
        //注册资本
        String registeredCapital = data.getString("registeredCapital");
        //注册资本币种代码
        String registeredCapitalCurrency = data.getString("registeredCapitalCurrency");
        //营业有效期限起始日期
        String businessBeginDate = data.getString("businessBeginDate");
        //营业有效期限终止日期  null表示长期
        String businessEndDate = data.getString("businessEndDate");
        //经营范围
        String businessScope = data.getString("businessScope");
        //办公地详细地址
        String officeAddress = data.getString("officeAddress");
        //联系人姓名
        String contactName = data.getString("contactName");
        String email = data.getString("email");
        //手机
        String cellphone = data.getString("cellphone");
        String telephone = data.getString("telephone");
        //注册地行政区划代码
        String registeredDivisioncode = data.getString("registeredDivisioncode");
        //办公地行政区划代码
        String officeDivisionCode = data.getString("officeDivisionCode");
        //登记机关行政区划代码
        String regDeptDivision = data.getString("regDeptDivision");
        //登记部门名称
        String adminOrgName = data.getString("adminOrgName");
        //机构类型代码
        String organizationType = data.getString("organizationType");
        //注册地行政区划
        String registeredAddressDivision = data.getString("registeredAddressDivision");
        //注册地址门牌号码
        String registeredAddressNumber = data.getString("registeredAddressNumber");

        Date inDate;
        try {
            inDate = sdf.parse(inTime);
        } catch (ParseException e) {
            e.printStackTrace();
            return FailureResult.create("入驻时间格式错误");
        }

        AgencyBase agencyBase = agencyBaseYsService.findByCreditCode(creditCode);
        AgencyReviewInfo agencyReviewInfo = null;
        if(agencyBase == null){
            agencyBase = new AgencyBase();
            agencyReviewInfo = new AgencyReviewInfo();
            agencyReviewInfoService.save(agencyReviewInfo);
            agencyBaseYsService.save(agencyBase);
        }else{
            agencyReviewInfo = agencyBase.getAgencyReviewInfo();
            if(agencyReviewInfo == null){
                agencyReviewInfo = new AgencyReviewInfo();
                agencyReviewInfoService.save(agencyReviewInfo);
            }
        }

        agencyReviewInfo.setAdopt("1");
        agencyReviewInfo.setPersonId("");
        agencyReviewInfo.setPersonName("省系统同步");
        agencyReviewInfo.setCreateDate(inDate);
        agencyReviewInfo.setAuditTime(inDate);

        agencyBase.setAgencyReviewInfo(agencyReviewInfo);
        agencyBase.setName(name);
        agencyBase.setCreateDate(inDate);
        agencyBase.setBgAddr(officeAddress);
        agencyBase.setBusinessScope(businessScope);
        agencyBase.setCurrency("1");
        agencyBase.setFaren(representativeName);
        agencyBase.setIdCardNo(representativeIdNumber);
        agencyBase.setIdCardType("1");
        agencyBase.setLinkManEmail(email);
        agencyBase.setLinkManName(contactName);
        agencyBase.setLinkManPhone(cellphone);
        agencyBase.setOfficeEmail(officeDivisionCode);
        agencyBase.setOfficeRegionArea(officeDivisionCode);
        agencyBase.setOrganizationCode(organizationType);
        agencyBase.setRegCapital(registeredCapital);
        agencyBase.setRegisterAddr(registeredDivisioncode);
        agencyBase.setRegisterDept(adminOrgName);
        agencyBase.setRegisterDeptArea(registeredDivisioncode);
        agencyBase.setRegisterEmail(registeredDivisioncode);
        agencyBase.setRegisterRegion(registeredDivisioncode);
        agencyBase.setShxydm(creditCode);
        agencyBase.setState("0");
        agencyBase.setUnitType("1");
        agencyBase.setValidityDate(businessBeginDate);
        agencyBase.setValidityEndDate(businessEndDate);
        agencyBase.setCompletion("0");
        agencyBase.setLocalCompany(false);
        agencyBase.setSyncFromProvince(true);
        agencyReviewInfoService.update(agencyReviewInfo);
        agencyBaseYsService.update(agencyBase);
        return SuccessResult.create();
    }

    private GenericResult qualificationInfoSync(String accessToken, String creditCode){
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.AGENT_ARCHIVES_QUALIFICATION_LIST);
        sb.append("?access_token=").append(accessToken);
        sb.append("&creditCode=").append(creditCode);
        String s = YsHttpUtils.doGet(sb.toString());
        JSONObject jsonObject = JSON.parseObject(s);
        JSONArray jsonArray = jsonObject.getJSONArray("data");
        if(jsonArray != null && jsonArray.size() > 0){
            AgencyBase agencyBase = agencyBaseYsService.findByCreditCode(creditCode);
            String name = agencyBase.getName();
            Date inDate = agencyBase.getCreateDate();
            List<AgencyQualification> agencyQualificationList = agencyQualificationServiceYs.findByAgencyId(agencyBase.getId());
            for(AgencyQualification agencyQualification : agencyQualificationList){
                agencyQualification.setDeleted(true);
                agencyQualificationServiceYs.update(agencyQualification);
            }
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject qualificationObj = jsonArray.getJSONObject(i);
                //资格证书编号
                String licenseCode = qualificationObj.getString("licenseCode");
                String beginDate = qualificationObj.getString("beginDate");
                String endDate = qualificationObj.getString("endDate");
                //服务类型编码
                String serviceType = qualificationObj.getString("serviceType");
                //出证部门
                String certificationUnit = qualificationObj.getString("certificationUnit");
                //业务范围
                String qualificationBusinessScope = qualificationObj.getString("businessScope");

                //子资质
                JSONArray items = qualificationObj.getJSONArray("items");
                if(items==null && serviceType==null){
                    PullAgencyErrRecord pullAgencyErrRecord = new PullAgencyErrRecord("没有子资质", creditCode, name, "",new Date());
                    pullAgencyErrRecordService.save(pullAgencyErrRecord);
                    continue;
                }
                Qualification root = null;
                String itemLevelCode = "";
                JSONArray ja = new JSONArray();
                root = qualificationCategoryServiceYs.findByQualityCode(serviceType);
                if(items !=null && items.size()>0){
                    JSONObject rootJson = new JSONObject();
                    rootJson.put("id",root.getLevelCode());
                    rootJson.put("pId",null);
                    rootJson.put("name",root.getQualityName());
                    ja.add(rootJson);
                    for (int j = 0; j < items.size(); j++) {
                        JSONObject item = items.getJSONObject(j);
                        String itemCode = item.getString("itemCode");
                        Qualification qualification = qualificationCategoryServiceYs.findByQualityCode(itemCode);
                        if(qualification==null){
                            PullAgencyErrRecord pullAgencyErrRecord = new PullAgencyErrRecord("子资质不存在", creditCode, name, itemCode,new Date());
                            pullAgencyErrRecordService.save(pullAgencyErrRecord);
                            continue;
                        }
                        itemLevelCode = item.getString("itemLevelCode");
                        JSONObject child = new JSONObject();
                        child.put("id",qualification.getLevelCode());
                        child.put("name",qualification.getQualityName());
                        child.put("pId",root.getLevelCode());
                        child.put("icon","/zjcs-api/resources/global/images/organization.png");
                        ja.add(child);
                    }
                }else {
                    Qualification qualification = qualificationCategoryServiceYs.findByQualityCode(serviceType);
                    if(qualification==null){
                        PullAgencyErrRecord pullAgencyErrRecord = new PullAgencyErrRecord("子资质不存在", creditCode, name, serviceType,new Date());
                        pullAgencyErrRecordService.save(pullAgencyErrRecord);
                        continue;
                    }
                    itemLevelCode = "1";
                    JSONObject child = new JSONObject();
                    child.put("id",qualification.getLevelCode());
                    child.put("name",qualification.getQualityName());
                    child.put("icon","/zjcs-api/resources/global/images/organization.png");
                    ja.add(child);
                }

                //插入资质审核信息
                AgencyQualityAudit agencyQualityAudit = new AgencyQualityAudit();
                agencyQualityAudit.setAdopt("1");
                agencyQualityAudit.setAuditTime(inDate);
                agencyQualityAudit.setCreateDate(inDate);
                agencyQualityAudit.setPersonName("市级系统同步");
                agencyQualityAuditServiceYs.save(agencyQualityAudit);

                String childStr = ja.toString().replace("[", "").replace("]", "");
                //插入机构资质信息
                AgencyQualification agencyQualification = new AgencyQualification();
                agencyQualification.setAgencyBase(agencyBase);
                agencyQualification.setParentQualification(root);
                agencyQualification.setCertificateNumber(licenseCode);
                agencyQualification.setDepartment(certificationUnit);
                agencyQualification.setAreaDivide("");
                agencyQualification.setValidityStartTime(beginDate);
                agencyQualification.setValidityEndTime(endDate);
                agencyQualification.setBusinessScope(qualificationBusinessScope);
                agencyQualification.setChildQualification(childStr);
                agencyQualification.setQualificationLevel(itemLevelCode);
                agencyQualification.setState(0);
                agencyQualification.setCreateDate(new Date());
                agencyQualification.setAgencyQualityAudit(agencyQualityAudit);
                agencyQualificationServiceYs.save(agencyQualification);
            }
        }else{
            return FailureResult.create("未查询到该机构的资质信息，请联系省平台同步！");
        }
        return SuccessResult.create();
    }

    private GenericResult agentBizAuthorizedSync(String creditCode){
        StringBuilder sb = new StringBuilder(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.AGENT_ARCHIVES_BIZ_AUTHORIZED_LIST);
        sb.append("?creditCode=").append(creditCode);
        String s = YsHttpUtils.doGet(sb.toString());
        JSONObject jsonObject = JSON.parseObject(s);
        JSONArray jsonArray = jsonObject.getJSONArray("data");
        if(null != jsonArray && jsonArray.size() > 0){
            AgencyBase agencyBase = agencyBaseYsService.findByCreditCode(creditCode);
            List<AuthorizedPersonnel> authorizedPersonnels = new ArrayList<>();
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject bizauthorizedObj = jsonArray.getJSONObject(i);
                AuthorizedPersonnel ap = new AuthorizedPersonnel();
                ap.setAgencyBase(agencyBase);
                ap.setPersonnelName(bizauthorizedObj.getString("serviceContactName"));
                ap.setPhoneNumber(bizauthorizedObj.getString("serviceContactPhone"));
                ap.setCertificateType(bizauthorizedObj.getString("serviceContactIdType"));
                ap.setCertificateNumber(bizauthorizedObj.getString("serviceContactIdNumber"));
                String serviceType = bizauthorizedObj.getString("serviceType");
                if(StringUtils.isEmpty(serviceType))
                    continue;
                else{
                    String serviceTypes[] = serviceType.split(",");
                    String serviceType1 = new String();
                    for(String str:serviceTypes){
                        Qualification qualification = qualificationCategoryServiceYs.findByQualityCode(str);
                        serviceType1 += qualification.getLevelCode() + ",";
                    }
                    String serviceType2 = serviceType1.substring(0,serviceType1.length()-1);
                    ap.setServiceType(serviceType2);
                    authorizedPersonnelYsService.save(ap);
                    authorizedPersonnels.add(ap);
                }
            }
            agencyBase.setAuthorizedPersonnels(authorizedPersonnels);
            agencyBaseYsService.update(agencyBase);
            LoginInfo loginInfo = loginInfoServiceYs.findByRelationId(agencyBase.getId());
            if(loginInfo == null){
                loginInfo = new LoginInfo();
                loginInfoServiceYs.save(loginInfo);
            }
            loginInfo.setUsername(creditCode);
            loginInfo.setPassword(MD5Util.MD5Encode("111111"));
            loginInfo.setRelationId(agencyBase.getId());
            loginInfo.setRelationType("0");
            loginInfo.setLinkManPhone(agencyBase.getLinkManPhone());
            loginInfoServiceYs.update(loginInfo);
        }else{
            return FailureResult.create("未查询到该机构的业务受托人信息，请联系省平台同步！");
        }
        return SuccessResult.create();
    }

}
