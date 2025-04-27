package com.workplat.approval.imall.controller;

import com.workplat.approval.base.SessionModel;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.imall.entity.*;
import com.workplat.imall.service.*;
import com.workplat.imall.utils.MessageUtil;
import com.workplat.imall.vo.manage.AuditAgencyBaseVO;
import com.workplat.imall.vo.manage.AuditAuthVO;
import com.workplat.imall.vo.manage.AuditQualityVO;
import com.workplat.imall.vo.manage.BaseInfoVO;
import com.workplat.project.PropertiesConstants;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "/agency/audit/ys")
public class AgencyAuditControllerYs extends BaseWebController {

    @Autowired
    private AgencyQualityAuditService agencyQualityAuditService;

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private BaseInfoDirectoryService baseInfoDirectoryService;

    @Autowired
    private QualificationCategoryService qualificationCategoryService;

    @Autowired
    private QualityLevelService qualityLevelService;

    @Autowired
    private MessageUtil messageUtil;

    //在tab切换时减少查询
    private AuditAgencyBaseVO auditAgencyBaseVO;

    @Autowired
    private AgencyReviewInfoService agencyReviewInfoService;

    private volatile Map<String,AuditAgencyBaseVO> auditAgencyBaseVOMap = new HashMap<>();


    /**
     * tab首页
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/detail/index")
    public String agencyDetailIndex(HttpServletRequest request, Model model) {
        String id = request.getParameter("id");
        String curPage = request.getParameter("curPage");
        AgencyBase agencyBase = agencyService.findById(id);
        auditAgencyBaseVO = convertToVO(agencyBase);
        String userId = getSessionModel().getId();
        synchronized (this){
            auditAgencyBaseVOMap.put(userId,auditAgencyBaseVO);
        }
        model.addAttribute("curPage",curPage);
        model.addAttribute("id",id);
        model.addAttribute("agencyBase",auditAgencyBaseVOMap.get(userId));
        model.addAttribute("deptId",getSessionModel().getBureauCode());
        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        String adminsStr = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        if (StringUtils.isNotBlank(adminsStr) && adminsStr.contains(sessionModel.getId())) {
            model.addAttribute("isAdmin", true);
        } else {
            model.addAttribute("isAdmin", false);
        }

        String sysLocation = CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION");
        if(StringUtils.isNotBlank(sysLocation)){
            model.addAttribute("sysLocation", sysLocation);
        }
        return "imall/audit/agency_detail_index";
    }

    /**
     * 查看审核具体信息
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/detail")
    public String auditDetail(HttpServletRequest request, Model model) {
        String userId = getSessionModel().getId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        model.addAttribute("agencyBase", auditAgencyBaseVO);
        return "imall/audit/audit_detail";
    }

    /**
     * 机构信息tab
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/agency/detail")
    public String agencyDetail(HttpServletRequest request,Model model){
        String id = getSessionModel().getId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(id);
//        String organizationCode = CacheDict.dictMap.get(DictionaryConstants.IMALL_ORGANIZATION_CODE).get(auditAgencyBaseVO.getOrganizationCode());
        String currency = CacheDict.dictMap.get(PropertiesConstants.PROJECT_CURRENCY).get(auditAgencyBaseVO.getCurrency());
        String departmentOfLogin = getSessionModel().getBureauCode();
        model.addAttribute("agencyBase", auditAgencyBaseVO);
//        model.addAttribute("organizationCode", organizationCode);
        model.addAttribute("currency", currency);
        model.addAttribute("departmentOfLogin", departmentOfLogin);
        return "imall/audit/audit_agency_detail";
    }

    /**
     * 资质详情tab
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/qualification/detail")
    public String qualificationDetail(HttpServletRequest request,Model model){
        String userId = getSessionModel().getId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        //需要更新数据状态
        String id = request.getParameter("id");
        if (StringUtils.isNotBlank(id)) {
            AgencyBase agencyBase = agencyService.findById(id);
            auditAgencyBaseVO = convertToVO(agencyBase);
        }
        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        String adminsStr = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        if (StringUtils.isNotBlank(adminsStr) && adminsStr.contains(sessionModel.getId())) {
            model.addAttribute("isAdmin", true);
        } else {
            model.addAttribute("isAdmin", false);
        }
        String departmentOfLogin = getSessionModel().getBureauCode();
        model.addAttribute("agencyBase", auditAgencyBaseVO);
        model.addAttribute("id", auditAgencyBaseVO.getId());
        model.addAttribute("departmentOfLogin", departmentOfLogin);
        return "imall/audit/audit_qualification_detail";
    }

    /**
     * 授权人信息tab
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/authPer/detail")
    public String authPerDetail(HttpServletRequest request,Model model){
        String userId = getSessionModel().getId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        model.addAttribute("agencyBase",auditAgencyBaseVO);
        return "imall/audit/audit_auth_detail";
    }

    /**
     * 返回所有的注册信息（包括附件信息）
     *
     * @param agencyBase
     * @return
     */
    private AuditAgencyBaseVO convertToVO(AgencyBase agencyBase) {
        AuditAgencyBaseVO auditAgencyBaseVO = new AuditAgencyBaseVO();
        BeanUtils.copyProperties(agencyBase, auditAgencyBaseVO);
        List<AuditQualityVO> auditQualityVOS = new ArrayList<>();
        agencyBase.getQualificationList().forEach(e -> {
            AuditQualityVO auditQualityVO = new AuditQualityVO();
            BeanUtils.copyProperties(e, auditQualityVO);
            String parentQualityId = e.getParentQualification().getId();
            String qualificationLevel = e.getQualificationLevel();
            Map<String,String> param = new HashMap<>();
            param.put("id",parentQualityId);
            param.put("qualificationLevel",qualificationLevel);
            Map<String, String> qualityNameMap = qualityLevelService.findQualityName(param);
            String qualityLevelName = qualityNameMap.get(qualificationLevel);
            auditQualityVO.setQualityLevelName(qualityLevelName);
            List<BaseInfoDirectory> baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(e.getId());
            List<BaseInfoVO> baseInfoVOS = convertBaseInfoVO(baseInfoDirectories);
            auditQualityVO.setBaseInfoDirectories(baseInfoVOS);
            auditQualityVOS.add(auditQualityVO);
        });
        auditAgencyBaseVO.setAuditQualityVOS(auditQualityVOS);
        List<AuditAuthVO> auditAuthVOS = new ArrayList<>();
        agencyBase.getAuthorizedPersonnels().forEach(e -> {
            AuditAuthVO auditAuthVO = new AuditAuthVO();
            BeanUtils.copyProperties(e, auditAuthVO);
            auditAuthVO.setServiceName(serviceName(e.getServiceType()));
            auditAuthVOS.add(auditAuthVO);
        });
        auditAgencyBaseVO.setAuditAuthVOS(auditAuthVOS);
        List<BaseInfoDirectory> baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(agencyBase.getId());
        List<BaseInfoVO> baseInfoVOS = convertBaseInfoVO(baseInfoDirectories);
        auditAgencyBaseVO.setBaseInfoDirectories(baseInfoVOS);
        return auditAgencyBaseVO;
    }

    private List<BaseInfoVO> convertBaseInfoVO(List<BaseInfoDirectory> baseInfoDirectories) {
        List<BaseInfoVO> baseInfoVOS = new ArrayList<>();
        baseInfoDirectories.forEach(a -> {
            BaseInfoVO baseInfoVO = new BaseInfoVO();
            BeanUtils.copyProperties(a, baseInfoVO);
            baseInfoVO.setAgencyAnnexeNum(a.getAgencyAnnexes().size());
            baseInfoVOS.add(baseInfoVO);
        });
        return baseInfoVOS;
    }

    /**
     * 对服务类型进行拼接显示
     */
    private String serviceName(String serviceType) {
        StringBuffer serviceName = new StringBuffer();
        String[] strArray = serviceType.split(",");
        for (int i = 0; i < strArray.length; i++) {
            Qualification qualification = qualificationCategoryService.findByLevelCode(strArray[i]);
            serviceName.append(qualification.getQualityName()).append(",");
        }
        String serviceNameStr = serviceName.toString();
        return serviceNameStr.substring(0, serviceNameStr.length() - 1);
    }

    /**
     * 资质核不通过
     *
     * @param auditId
     * @return
     */
    @RequestMapping(value = "/qual/failed/reason", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult qualFailedReason(@RequestParam(value = "auditId") String auditId,
                                          @RequestParam(value = "failReason") String failReason,
                                          @RequestParam(value = "qualificationName") String qualificationName){
        String userId = getSessionModel().getId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        agencyQualityAudit.setPersonId(getSessionModel().getId());
        agencyQualityAudit.setPersonName(getSessionModel().getName());
        agencyQualityAudit.setReason(failReason);
        agencyQualityAuditService.failed(agencyQualityAudit);
        messageUtil.qualificationFailMessage(auditAgencyBaseVO, qualificationName, failReason);
        return SuccessResult.create();
    }

    /**
     * 资质审核通过
     *
     * @param auditId
     * @return
     */
    @RequestMapping(value = "/quality/approval", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult qualityApproval(@RequestParam(value = "auditId") String auditId,
                                         @RequestParam(value = "qualificationName") String qualificationName){
        String userId = getSessionModel().getId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        agencyQualityAudit.setPersonName(getSessionModel().getName());
        agencyQualityAudit.setPersonId(getSessionModel().getId());
        agencyQualityAuditService.approval(agencyQualityAudit);
        messageUtil.qualificationApprovalMessage(auditAgencyBaseVO, qualificationName);
        return SuccessResult.create();
    }

    /**
     * 机构审核通过
     *
     * @param auditId
     * @return
     */
    @RequestMapping(value = "/approval", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult approval(@RequestParam(value = "auditId") String auditId){
        String userId = getSessionModel().getId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyReviewInfo agencyReviewInfo = agencyReviewInfoService.findById(auditId);
        agencyReviewInfo.setPersonId(getSessionModel().getId());
        agencyReviewInfo.setPersonName(getSessionModel().getName());
        agencyReviewInfoService.approval(agencyReviewInfo);
        messageUtil.agencyApprovalMessage(auditAgencyBaseVO);
        return SuccessResult.create();
    }

    /**
     * 机构审核不通过
     *
     * @param auditId
     * @return
     */
    @RequestMapping(value = "/failed/reason", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult failedReason(@RequestParam(value = "auditId") String auditId,
                                      @RequestParam(value = "failReason") String failReason) {
        AgencyReviewInfo agencyReviewInfo = agencyReviewInfoService.findById(auditId);
        agencyReviewInfo.setPersonId(getSessionModel().getId());
        agencyReviewInfo.setPersonName(getSessionModel().getName());
        agencyReviewInfo.setReason(failReason);
        agencyReviewInfoService.failed(agencyReviewInfo);
        messageUtil.agencyFailMessage(auditAgencyBaseVO, failReason);
        return SuccessResult.create();
    }

    /**
     * 资质停用
     * 2023-07-25变更新增
     * @param auditId id
     * @return gr
     */
    @RequestMapping(value = "/quality/stopQualification", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult stopQualification(@RequestParam(value = "auditId") String auditId,
                                         @RequestParam(value = "qualificationName") String qualificationName){
        String userId = getSessionModel().getId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        agencyQualityAudit.setPersonName(getSessionModel().getName());
        agencyQualityAudit.setPersonId(getSessionModel().getId());
        agencyQualityAuditService.deactivated(agencyQualityAudit);
//        messageUtil.qualificationApprovalMessage(auditAgencyBaseVO, qualificationName);
        return SuccessResult.create();
    }
}
