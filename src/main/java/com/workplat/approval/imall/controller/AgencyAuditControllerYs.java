package com.workplat.approval.imall.controller;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.security.LoginUser;
import com.ruoyi.project.system.domain.SysUser;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.cache.CacheProperties;
import com.workplat.imall.dao.PrincipalQualificationDao;
import com.workplat.imall.entity.*;
import com.workplat.imall.service.*;
import com.workplat.imall.utils.MessageUtil;
import com.workplat.imall.vo.AgencyAnnexVO;
import com.workplat.imall.vo.AttachmentVO;
import com.workplat.imall.vo.TechnicianPersonnelVO;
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
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

import static com.ruoyi.common.utils.SecurityUtils.isAdminByRole;
import static com.workplat.imall.utils.Convert.convertToAttachmentVOList;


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

    @Autowired
    private PrincipalQualificationDao principalQualificationDao;

    private volatile Map<String,AuditAgencyBaseVO> auditAgencyBaseVOMap = new HashMap<>();


    /**
     * tab首页
     *
     * @param request
//     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/detail/index")
    public GenericResult agencyDetailIndex(HttpServletRequest request) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String id = request.getParameter("id");
        String curPage = request.getParameter("curPage");
        AgencyBase agencyBase = agencyService.findById(id);
        AuditAgencyBaseVO auditAgencyBaseVO = convertToVO(agencyBase);

        //处理json死循环
        /*agencyBase.getQualificationList().forEach(qualification -> {
            qualification.setAgencyBase(null);
        });
        agencyBase.getAuthorizedPersonnels().forEach(authorizedPersonnel -> {
            authorizedPersonnel.setAgencyBase(null);
        });*/

        /*auditAgencyBaseVO.getBaseInfoDirectories().forEach(item -> {
            item.getAgencyAnnexes().forEach(item1 -> {
                item1.setBaseInfoDirectory(null);
            });
        });*/

        auditAgencyBaseVO.getAuditAuthVOS().forEach(qualification -> {
            qualification.setAgencyBase(null);
        });
        auditAgencyBaseVO.getAuditQualityVOS().forEach(authorizedPersonnel -> {
            authorizedPersonnel.setAgencyBase(null);
        });

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        Long userId = user.getUserId();


//        String userId = SecurityUtils.getUserId().toString();
        /*synchronized (this){
            auditAgencyBaseVOMap.put(String.valueOf(userId), auditAgencyBaseVO);
        }*/
        resultMap.put("curPage",curPage);
        resultMap.put("id", id);
        resultMap.put("agencyBase", auditAgencyBaseVO);
        resultMap.put("bureauDeptId", loginUser.getBureauCode());//deptId 是bureauCode
        resultMap.put("isAdmin", isAdminByRole(user.getRoles()));

        /*model.addAttribute("curPage",curPage);
        model.addAttribute("id",id);
        model.addAttribute("agencyBase",auditAgencyBaseVOMap.get(userId));
        model.addAttribute("deptId",getSessionModel().getBureauCode());
        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        String adminsStr = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        if (StringUtils.isNotBlank(adminsStr) && adminsStr.contains(sessionModel.getId())) {
            model.addAttribute("isAdmin", true);
        } else {
            model.addAttribute("isAdmin", false);
        }*/

        String sysLocation = CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION");
        if(StringUtils.isNotBlank(sysLocation)){
            resultMap.put("sysLocation", sysLocation);
//            model.addAttribute("sysLocation", sysLocation);
        }


        return SuccessResult.create().setData(resultMap);
//        return "imall/audit/agency_detail_index";
    }

    /**
     * 查看机构审核具体信息
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/detail")
    public GenericResult auditDetail(@RequestParam("auditId") String auditId) {
        if (StringUtils.isNotBlank(auditId)) {
            AgencyReviewInfo agencyReviewInfo = agencyReviewInfoService.findById(auditId);
            if (agencyReviewInfo != null) {
                return SuccessResult.create().setData(agencyReviewInfo);
            }
        }
        return SuccessResult.create();
    }


    /**
     * 查看资质审核具体信息
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/QualityDetail")
    public GenericResult QualityDetail(@RequestParam("auditId") String auditId) {
        if (StringUtils.isNotBlank(auditId)) {
            AgencyQualityAudit qualityAudit = agencyQualityAuditService.findById(auditId);
            if (qualityAudit != null) {
                return SuccessResult.create().setData(qualityAudit);
            }
        }
        return SuccessResult.create();
    }

    /**
     * 机构信息tab
     *
     * @param request
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/agency/detail")
    public GenericResult agencyDetail(HttpServletRequest request,Model model){
        Map<String, Object> resultMap = new LinkedHashMap<>();
        LoginUser loginUser = SecurityUtils.getLoginUser();
        String agencyId = loginUser.getUser().getAgencyId();
        AgencyBase agencyBase = agencyService.findById(agencyId);
        AuditAgencyBaseVO auditAgencyBaseVO = convertToVO(agencyBase);
        resultMap.put("agencyBase", auditAgencyBaseVO);
        resultMap.put("departmentOfLogin", loginUser.getBureauCode());//deptId改为bureauCode

        String currency = CacheDict.dictMap.get(PropertiesConstants.PROJECT_CURRENCY).get(auditAgencyBaseVO.getCurrency());
        resultMap.put("currency", currency);
        return SuccessResult.create().setData(resultMap);


        /*String id = SecurityUtils.getUserId().toString();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(id);
//        String organizationCode = CacheDict.dictMap.get(DictionaryConstants.IMALL_ORGANIZATION_CODE).get(auditAgencyBaseVO.getOrganizationCode());
        String currency = CacheDict.dictMap.get(PropertiesConstants.PROJECT_CURRENCY).get(auditAgencyBaseVO.getCurrency());
        String departmentOfLogin = getSessionModel().getBureauCode();
        model.addAttribute("agencyBase", auditAgencyBaseVO);
//        model.addAttribute("organizationCode", organizationCode);
        model.addAttribute("currency", currency);
        model.addAttribute("departmentOfLogin", departmentOfLogin);
        return "imall/audit/audit_agency_detail";*/
    }

    /**
     * 资质详情tab
     *
     * @param request
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/qualification/detail")
    public GenericResult qualificationDetail(HttpServletRequest request,Model model){
//        String userId = SecurityUtils.getUserId().toString();
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(user.getUserId().toString());
        //需要更新数据状态
        String id = request.getParameter("id");
        if (StringUtils.isNotBlank(id)) {
            AgencyBase agencyBase = agencyService.findById(id);
            auditAgencyBaseVO = convertToVO(agencyBase);
        }

        Map<String, Object> resultMap = new LinkedHashMap<>();

//        String agencyId = loginUser.getUser().getAgencyId();
//        AgencyBase agencyBase = agencyService.findById(agencyId);
//        AuditAgencyBaseVO auditAgencyBaseVO = convertToVO(agencyBase);
        resultMap.put("id", auditAgencyBaseVO.getId());
        resultMap.put("agencyBase", auditAgencyBaseVO);
        resultMap.put("isAdmin", isAdminByRole(user.getRoles()));
        resultMap.put("departmentOfLogin", loginUser.getBureauCode());//deptId改为bureauCode
        return SuccessResult.create().setData(resultMap);

        /*SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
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
        return "imall/audit/audit_qualification_detail";*/
    }

    /**
     * 授权人信息tab
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/authPer/detail")
    @ResponseBody
    public GenericResult authPerDetail(HttpServletRequest request,Model model){
//        String userId = SecurityUtils.getUserId().toString();
        Long userId = SecurityUtils.getLoginUser().getUser().getUserId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId.toString());
        Map<String, Object> resultMap = new LinkedHashMap<>();
        /*LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        String agencyId = loginUser.getUser().getAgencyId();
        AgencyBase agencyBase = agencyService.findById(agencyId);
        AuditAgencyBaseVO auditAgencyBaseVO = convertToVO(agencyBase);*/
        resultMap.put("agencyBase", auditAgencyBaseVO);
        return SuccessResult.create().setData(resultMap);
        /*model.addAttribute("agencyBase",auditAgencyBaseVO);
        return "imall/audit/audit_auth_detail";*/
    }

    /**
     * 返回所有的注册信息（包括附件信息）
     *
     * @param agencyBase
     * @return
     */
    private AuditAgencyBaseVO convertToVO(AgencyBase agencyBase) {
        if(agencyBase == null) throw new NullPointerException("机构不存在！请联系管理员");
        AuditAgencyBaseVO auditAgencyBaseVO = new AuditAgencyBaseVO();
        BeanUtils.copyProperties(agencyBase, auditAgencyBaseVO);
        List<AuditQualityVO> auditQualityVOS = new ArrayList<>();
        String agencyId = SecurityUtils.getLoginUser().getUser().getAgencyId();//当前业主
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
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("ISDELETE", "0");
            queryParams.put("principal_id", agencyId);
            queryParams.put("SERVICE_TYPE_ID", parentQualityId);
            List<PrincipalQualification> principalQualificationList = principalQualificationDao.queryForList(queryParams);
            if(principalQualificationList != null && !principalQualificationList.isEmpty()) {
                auditQualityVO.setCanAudit(true);//资质是否可以审核
            }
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

        List<TechnicianPersonnelVO> techAuthVOS = new ArrayList<>();
        agencyBase.getTechnicianPersonnels().forEach(technicianPersonnel -> {
            TechnicianPersonnelVO technicianPersonnelVO = new TechnicianPersonnelVO();
            BeanUtils.copyProperties(technicianPersonnel, technicianPersonnelVO);
            List<AttachmentVO> attachmentVOS = convertToAttachmentVOList(technicianPersonnel.getAttachments());
            technicianPersonnelVO.setAttachmentVOList(attachmentVOS);
            techAuthVOS.add(technicianPersonnelVO);
        });
        auditAgencyBaseVO.setTechAuthVOS(techAuthVOS);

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
            List<AgencyAnnexVO> annexVOList = new ArrayList<>();
            a.getAgencyAnnexes().forEach(agencyAnnex -> {
                AgencyAnnexVO agencyAnnexVO = new AgencyAnnexVO();
                BeanUtils.copyProperties(agencyAnnex, agencyAnnexVO);
                annexVOList.add(agencyAnnexVO);
                baseInfoVO.setAgencyAnnexes(annexVOList);
            });
            baseInfoVOS.add(baseInfoVO);
        });
        /*baseInfoDirectories.forEach(item -> {
            item.getAgencyAnnexes().forEach(item1 -> {
                item1.setBaseInfoDirectory(null);
            });
        });*/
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
            if(StringUtils.isNotBlank(qualification.getQualityName())) {
                serviceName.append(qualification.getQualityName()).append(",");
            }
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
                                          @RequestParam(value = "failReason") String failReason){
//        String userId = SecurityUtils.getUserId().toString();
//        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        agencyQualityAudit.setPersonId(SecurityUtils.getUserId().toString());
        agencyQualityAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        agencyQualityAudit.setReason(failReason);
        agencyQualityAuditService.failed(agencyQualityAudit);
//        messageUtil.qualificationFailMessage(auditAgencyBaseVO, qualificationName, failReason);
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
    public GenericResult qualityApproval(@RequestParam(value = "auditId") String auditId){
//        String userId = SecurityUtils.getUserId().toString();
//        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        agencyQualityAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        agencyQualityAudit.setPersonId(SecurityUtils.getUserId().toString());
        agencyQualityAuditService.approval(agencyQualityAudit);
//        messageUtil.qualificationApprovalMessage(auditAgencyBaseVO, qualificationName);
        return SuccessResult.create();
    }

    /**
     * 机构审核通过
     *
     * @param auditId
     * @return
     */
    @Log(title = "机构审核通过", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/approval", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult approval(@RequestParam(value = "auditId") String auditId){
//        String userId = SecurityUtils.getUserId().toString();
//        auditAgencyBaseVO = auditAgencyBaseVOMap.get(SecurityUtils.getUserId().toString());
        AgencyReviewInfo agencyReviewInfo = agencyReviewInfoService.findById(auditId);
        agencyReviewInfo.setPersonId(SecurityUtils.getUserId().toString());
        agencyReviewInfo.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        agencyReviewInfoService.approval(agencyReviewInfo);
//        messageUtil.agencyApprovalMessage(auditAgencyBaseVO); //不需要发送短信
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
        agencyReviewInfo.setPersonId(SecurityUtils.getUserId().toString());
        agencyReviewInfo.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        agencyReviewInfo.setReason(failReason);
        agencyReviewInfoService.failed(agencyReviewInfo);
//        messageUtil.agencyFailMessage(auditAgencyBaseVO, failReason);//不发短信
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
//        String userId = SecurityUtils.getUserId().toString();
        String userId = SecurityUtils.getUserId().toString();
        String username = SecurityUtils.getLoginUser().getUser().getNickName();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        agencyQualityAudit.setPersonName(username);
        agencyQualityAudit.setPersonId(userId);
        agencyQualityAuditService.deactivated(agencyQualityAudit);
//        messageUtil.qualificationApprovalMessage(auditAgencyBaseVO, qualificationName);
        return SuccessResult.create();
    }

    /**
     * 年审通过或者不通过
     * 2026-02-05变更新增
     * @param qualityAuditId 资质审核id
     * @param flag 1.年审通过  2.年审不通过
     * @return gr
     */
    @GetMapping(value = "/quality/reviewAudit", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult reviewAudit(@RequestParam("flag") int flag,
                                     @RequestParam("qualityAuditId") String qualityAuditId){
        String userId = SecurityUtils.getUserId().toString();
        String username = SecurityUtils.getLoginUser().getUser().getNickName();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(qualityAuditId);
        agencyQualityAudit.setPersonName(username);
        agencyQualityAudit.setPersonId(userId);
        agencyQualityAuditService.review(agencyQualityAudit, flag);
        return SuccessResult.create();
    }
}
