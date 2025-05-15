package com.workplat.approval.imall.controller;

import com.ruoyi.common.utils.SecurityUtils;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.imall.service.ProjectInviteServiceYs;
import com.workplat.approval.imall.service.ProjectPublicYsService;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.approval.imall.utils.ProjectConvertYs;
import com.workplat.approval.imall.vo.ProjectPublicVOYs;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicAuditService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.project.service.ProvinceProjectRecordSyncService;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.util.*;

/**
 * 项目审核页面
 */
@Slf4j
@Controller
@RequestMapping(value = "/project/public/audit/ys")
public class ProjectAuditControllerYs extends BaseWebController {

    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private QualityLevelService qualityLevelService;

    @Autowired
    private ProjectAnnexService projectAnnexService;

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private ProjectInviteService projectInviteService;

    @Autowired
    private ProjectPublicYsService projectPublicYsService;

    @Autowired
    private ProjectPublicAuditService projectPublicAuditService;

    @Autowired
    private ProjectInviteServiceYs projectInviteServiceYs;

    @Autowired
    private ProvinceProjectRecordSyncService provinceProjectRecordSyncService;

    /**
     * 审核首页
     *
     * @param page
     * @param request
     * @param model
     * @return
     * @throws ParseException
     */
    @RequestMapping(value = "/index")
    public String index(Page page, HttpServletRequest request, Model model) throws ParseException {
        page.setPer(10);
        String curPage = request.getParameter("curPage");
        if(StringUtils.isNotBlank(curPage)){
            page.setCurPage(Integer.valueOf(curPage));
        }
        Map<String, Object> params = new HashMap<>(16);
        String purchaseNumber = request.getParameter("purchaseNumber");
        if (StringUtils.isNotBlank(purchaseNumber)) {
            params.put("purchaseNumber", purchaseNumber);
        }
        String adopt = request.getParameter("adopt");
        if (StringUtils.isNotBlank(adopt)) {
            params.put("projectPublicAudit.adopt", adopt);
        }
        String startTime = request.getParameter("startTime");
        if (StringUtils.isNotBlank(startTime)) {
            params.put(">=(projectPublicAudit.auditTime)", dateTimeFormat.parse(startTime + " 00:00:00"));
        }
        String endTime = request.getParameter("endTime");
        if (StringUtils.isNotBlank(endTime)) {
            params.put("<=(projectPublicAudit.auditTime)", dateTimeFormat.parse(endTime + " 23:59:59"));
        }
        String operator = request.getParameter("operator");
        if (StringUtils.isNotBlank(operator)) {
            params.put("like(projectPublicAudit.personName)", "%" + operator + "%");
        }
        String selectionMode = request.getParameter("selectionMode");
        if (StringUtils.isNotBlank(selectionMode)) {
            params.put("selectionMode", selectionMode);
        }
        String projectName = request.getParameter("projectName");
        if (StringUtils.isNotBlank(projectName)) {
            params.put("like(projectName)", "%"+projectName+"%");
        }
        params.put("deleted", false);
        params.put("sort(projectPublicAudit.createDate)", "desc");
        params.put("editCompleted",true);
        params.put("agencyRegisterBase.state", AgencyEnum.ENABLE.getState());
        List<ProjectPublic> projectPublics = projectPublicService.findPageInfo(page, params);
        List<ProjectPublicVOYs> result = new ArrayList<>();
        for (ProjectPublic projectPublic : projectPublics) {
            String qualificationLevel = projectPublic.getQualificationLevel();
            if(StringUtils.isNotBlank(qualificationLevel)){
                ProjectPublicVOYs projectPublicVOYs = convertToVO(projectPublic);

                String id = projectPublic.getQualification().getId();
                Map<String, String> map = new HashMap<>();
                map.put("id",id);
                map.put("qualificationLevel",qualificationLevel);
                Map<String, String> qualityName = qualityLevelService.findQualityName(map);
                projectPublicVOYs.setQualificationLevelName(qualityName.get(qualificationLevel));
                result.add(projectPublicVOYs);
            }
        }
        page.page(projectPublicService.countNum(params));
        page.setResultList(result);
        model.addAttribute("page", page);
        return "imall/projectpublicaudit/project_public_audit";
    }

    /**
     * 发布详情
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/detail")
    public String projectAuditDetail(HttpServletRequest request, Model model) {
        String id = request.getParameter("id");
        String purchaseNumber = request.getParameter("purchaseNumber");
        String adopt = request.getParameter("adopt");
        String startTime = request.getParameter("startTime");
        String endTime= request.getParameter("endTime");
        String selectionMode = request.getParameter("selectionMode");
        String projectName = request.getParameter("projectName");
        String curPage = request.getParameter("curPage");
        //中选机构
        String agencyName = projectInviteService.findAgencyNameByProjectPublicId(id);
        model.addAttribute("agencyName",agencyName);
        ProjectPublic projectPublic = projectPublicService.findById(id);
        String qualificationLevel = projectPublic.getQualificationLevel();
        Boolean showSelectInfo = projectPublic.getShowSelectInfo();
        ProjectPublicVOYs projectVO = ProjectConvertYs.convertProjectPublicVO(projectPublic);
        ProjectPublicVOYs projectPublicVOYs = projectPublicYsService.convertToVO(projectVO,projectPublic);
        String qualityId = projectPublic.getQualification().getId();
        Map<String, String> map = new HashMap<>();
        map.put("id",qualityId);
        map.put("qualificationLevel",qualificationLevel);
        Map<String, String> qualityName = qualityLevelService.findQualityName(map);
        projectPublicVOYs.setQualificationLevelName(qualityName.get(qualificationLevel));
        if(showSelectInfo){
            projectPublicVOYs.setShowSelectInfo("1");
        }else {
            projectPublicVOYs.setShowSelectInfo("0");
        }
        model.addAttribute("projectPublic", projectPublicVOYs);
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(id);
        model.addAttribute("projectAnnexes", projectAnnexes);
        Integer annexNum = projectAnnexes.size();
        model.addAttribute("annexNum", annexNum);
        String agencyNames = agencyName(projectPublic.getAgencyIds());
        model.addAttribute("agencyNames", agencyNames);

        //查询条件
        model.addAttribute("purchaseNumber", purchaseNumber);
        model.addAttribute("adopt", adopt);
        model.addAttribute("startTime", startTime);
        model.addAttribute("endTime", endTime);
        model.addAttribute("selectionMode", selectionMode);
        model.addAttribute("projectName", projectName);

        model.addAttribute("curPage",curPage);

        return "imall/projectpublicaudit/public_detail";

    }

    /**
     * 项目审核通过
     *
     * @param auditId
     * @return
     */
    @RequestMapping(value = "/approval", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult approval(@RequestParam(value = "auditId") String auditId,
                                  @RequestParam(value = "projectPublicId") String projectPublicId) {
        ProjectPublicAudit projectPublicAudit = projectPublicAuditService.findById(auditId);
        projectPublicAudit.setPersonId(SecurityUtils.getUserId().toString());
        projectPublicAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        projectPublicAudit.setAdopt(AuditEnum.AUDIT_PASS.getState());
        try{
            ProjectPublic projectPublic = projectPublicService.findById(projectPublicId);
            //1.同步省平台
//            provinceProjectRecordSyncService.publish(projectPublic);
            //2.审核通过
            projectPublicAuditService.audit(projectPublicAudit);
            log.info(projectPublic.getProjectAddress(), "审核完成", "开始生成邀请信息！");
            //3.发送邀请
            projectInviteServiceYs.saveInviteBySelect(projectPublic);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    private String agencyName(String agencyIds) {
        StringBuilder stringBuilder = new StringBuilder();
        String agencyNames = "暂无";
        if (StringUtils.isNotBlank(agencyIds)) {
            String[] agencyIdArr = agencyIds.split(",");
            for (int i = 0; i < agencyIdArr.length; i++) {
                AgencyBase agencyBase = agencyService.findById(agencyIdArr[i]);
                stringBuilder.append(agencyBase.getName()).append(",");
            }
            agencyNames = stringBuilder.toString();
            agencyNames = agencyNames.substring(0, agencyNames.length() - 1);
        }

        return agencyNames;
    }

    private ProjectPublicVOYs convertToVO(ProjectPublic projectPublic){
        ProjectPublicVOYs projectPublicVOYs = new ProjectPublicVOYs();
        String id = projectPublic.getId();
        projectPublicVOYs.setId(id);
        String unitName = "";
        if(projectPublic.getAgencyRegisterBase() != null) {
            unitName = projectPublic.getAgencyRegisterBase().getUnitName();
        }
        projectPublicVOYs.setUnitName(unitName);
        String projectName = projectPublic.getProjectName();
        projectPublicVOYs.setProjectName(projectName);
        String purchaseNumber = projectPublic.getPurchaseNumber();
        projectPublicVOYs.setPurchaseNumber(purchaseNumber);
        String qualityName = projectPublic.getQualification().getQualityName();
        projectPublicVOYs.setQualityName(qualityName);
        String selectionMode = projectPublic.getSelectionMode();
        projectPublicVOYs.setSelectionMode(selectionMode);
        String serviceAmount = projectPublic.getServiceAmount();
        projectPublicVOYs.setServiceAmount(serviceAmount);
        String adopt = projectPublic.getProjectPublicAudit().getAdopt();
        projectPublicVOYs.setAdopt(adopt);
        String personName = projectPublic.getProjectPublicAudit().getPersonName();
        projectPublicVOYs.setPersonName(personName);
        Date auditTime = projectPublic.getProjectPublicAudit().getAuditTime();
        projectPublicVOYs.setAuditTime(auditTime);
        Date createDate = projectPublic.getProjectPublicAudit().getCreateDate();
        projectPublicVOYs.setCreateDate(createDate);

        return projectPublicVOYs;
    }
}
