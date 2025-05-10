package com.workplat.imall.controller;

import com.ruoyi.common.utils.SecurityUtils;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.file.service.FileEntityService;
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
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 项目审核页面
 */
@Slf4j
@Controller
@RequestMapping(value = "/project/public/audit")
public class ProjectAuditController extends BaseWebController {


    @Autowired
    private ProjectPublicService projectPublicService;

    @Autowired
    private ProjectAnnexService projectAnnexService;

    @Autowired
    private FileEntityService fileEntityService;

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private ProjectPublicAuditService projectPublicAuditService;

    @Autowired
    private ProjectInviteService projectInviteService;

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
        List<ProjectPublic> result = projectPublicService.findPageInfo(page, params);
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
        //中选机构
        String agencyName = projectInviteService.findAgencyNameByProjectPublicId(id);
        model.addAttribute("agencyName",agencyName);
        ProjectPublic projectPublic = projectPublicService.findById(id);
        model.addAttribute("projectPublic", projectPublic);
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(id);
        model.addAttribute("projectAnnexes", projectAnnexes);
        Integer annexNum = projectAnnexes.size();
        model.addAttribute("annexNum", annexNum);
        String agencyNames = agencyName(projectPublic.getAgencyIds());
        model.addAttribute("agencyNames", agencyNames);
        return "imall/projectpublicaudit/public_detail";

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

    /**
     * 材料预览
     *
     * @param id
     * @param model
     * @return
     */
    @RequestMapping(value = "/material/preview/{id}")
    public String materialPreview(@PathVariable String id, Model model) {
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(id);
        model.addAttribute("projectAnnexes", projectAnnexes);
        return "imall/projectpublicaudit/public_audit_annex_list";
    }

    /**
     * 图片打印
     *
     * @param fileIds
     * @param model
     * @return
     */
    @RequestMapping("/image/print")
    public String toImgPrint(String fileIds, Model model) {
        List<Map<String, String>> fileidList = new ArrayList<>();
        if (fileIds.contains(",")) {
            String f[] = fileIds.split(",");
            for (int i = 0; i < f.length; i++) {
                if (f[i] != null && !f[i].equals("")) {
                    FileEntity fileEntity = fileEntityService.findById(f[i]);
                    Map<String, String> map = new HashMap<>();
                    map.put("id", fileEntity.getId());
                    map.put("name", fileEntity.getFileName());
                    fileidList.add(map);
                }
            }
        }
        model.addAttribute("list", fileidList);
        return "imall/audit/audit_image_print";
    }


    /**
     * 机构审核通过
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
            projectPublicAuditService.audit(projectPublicAudit);
            //1.发送邀请
            ProjectPublic projectPublic = projectPublicService.findById(projectPublicId);
            projectInviteService.saveInviteBySelect(projectPublic);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }




    /**
     * 机构审核不通过弹窗
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/failed/win")
    public String failed(Page page, HttpServletRequest request, Model model){
        String auditId = request.getParameter("auditId");
        model.addAttribute("auditId",auditId);
        return "imall/projectpublicaudit/public_fail_reason";
    }


    /**
     * 机构审核不通过
     * @param auditId
     * @return
     */
    @RequestMapping(value = "/fail", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult failedReason(@RequestParam(value = "auditId") String auditId,
                                      @RequestParam(value = "failReason") String failReason){
        ProjectPublicAudit projectPublicAudit = projectPublicAuditService.findById(auditId);
        projectPublicAudit.setPersonId(SecurityUtils.getUserId().toString());
        projectPublicAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        projectPublicAudit.setAdopt(AuditEnum.AUDIT_FAIL.getState());
        projectPublicAudit.setReason(failReason);
        try{
            projectPublicAuditService.audit(projectPublicAudit);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    @RequestMapping(value = "/info")
    public String auditInfo(Page page, HttpServletRequest request, Model model){
        String auditId = request.getParameter("auditId");
        ProjectPublicAudit projectPublicAudit = projectPublicAuditService.findById(auditId);
        model.addAttribute("projectPublicAudit",projectPublicAudit);
        return "imall/projectpublicaudit/public_audit_detail";
    }


}
