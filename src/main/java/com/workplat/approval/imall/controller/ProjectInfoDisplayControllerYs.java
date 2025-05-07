package com.workplat.approval.imall.controller;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.imall.service.ProjectInviteServiceYs;
import com.workplat.approval.imall.service.ProjectPublicYsService;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.approval.imall.utils.ProjectConvertYs;
import com.workplat.approval.imall.vo.ProjectPublicVOYs;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.project.service.ProvinceProjectRecordSyncService;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "/information/display/ys")
public class ProjectInfoDisplayControllerYs extends BaseWebController {

    @Autowired
    private ProjectPublicYsService projectPublicYsService;

    @Autowired
    private ProjectPublicService projectPublicService;

    @Autowired
    private ProjectAnnexService projectAnnexService;

    @Autowired
    private QualityLevelService qualityLevelService;

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private ProjectInviteServiceYs projectInviteServiceYs;

    @Autowired
    private ProvinceProjectRecordSyncService provinceProjectRecordSyncService;

    /**
     * 项目信息展示页
     * @param page
     * @param request
//     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/index")
    public GenericResult index(Page page, HttpServletRequest request/*, Model model*/) throws ParseException {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String curPage = request.getParameter("curPage");
        if (StringUtils.isNotBlank(curPage)) {
            page.setCurPage(Integer.valueOf(curPage));
        }
        String perPage = request.getParameter("perPage");
        if (StringUtils.isNotBlank(perPage)) {
            page.setPer(Integer.valueOf(perPage));
        } else {
            page.setPer(15);
        }
        Map<String,Object> params = new HashMap<>(16);
        String projectName = request.getParameter("projectName");
        String purchaseNumber = request.getParameter("purchaseNumber");
        String state = request.getParameter("state");
        String publishTimeStart = request.getParameter("publishTimeStart");
        String publishTimeEnd = request.getParameter("publishTimeEnd");

        if(StringUtils.isNotBlank(projectName)){
            params.put("like(projectName)","%"+projectName+"%");
        }
        if(StringUtils.isNotBlank(purchaseNumber)){
            params.put("like(purchaseNumber)","%"+purchaseNumber+"%");
        }
        if(StringUtils.isNotBlank(state)){
            params.put("state",state);
        }
        if(StringUtils.isNotBlank(publishTimeStart)){
            params.put(">=(projectPublicAudit.auditTime)", dateTimeFormat.parse(publishTimeStart + " 00:00:00"));
        }
        if(StringUtils.isNotBlank(publishTimeEnd)){
            params.put("<=(projectPublicAudit.auditTime)", dateTimeFormat.parse(publishTimeEnd + " 23:59:59"));
        }
        params.put("agencyRegisterBase.state", AgencyEnum.ENABLE.getState());
        Page<ProjectPublicVOYs> resultList = projectPublicYsService.projectPublicInfos(page,params);
        resultMap.put("resultList", resultList);
//        model.addAttribute("resultList",resultList);
//        return "imall/projectinfo/project_info_display";
        return SuccessResult.create().setData(resultMap);
    }

    /**
     * 项目信息展示页
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/overdue/project")
    public String overdueProject(Page page, HttpServletRequest request, Model model) throws ParseException {
        page.setPer(15);
        String curPage = request.getParameter("curPage");
        if(StringUtils.isNotBlank(curPage)){
            page.setCurPage(Integer.valueOf(curPage));
        }
        Page<ProjectPublicVOYs> projectPublicVOYsPage = projectPublicYsService.overdueProject(page, request);
        model.addAttribute("resultList",projectPublicVOYsPage);
        return "imall/projectinfo/overdue_project";
    }

    @RequestMapping(value = "/annex/viewContract/{projectPublicId}")
    public String viewContract(@PathVariable String projectPublicId, Model model) {

        ProjectInvite projectInvite = projectInviteServiceYs.findWinBidRecordByProjectPublicId(projectPublicId);
        String inviteId = "";
        if(null != projectInvite){
            inviteId = projectInvite.getId();
        }
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(inviteId);

        model.addAttribute("instanceAnnex", projectAnnexes);
        return "/imall/projectinfo/view_contract_file";
    }

    /**
     * 查询机构详情
     * @param page
     * @param request
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/query/project")
    public GenericResult queryProject(Page page, HttpServletRequest request, Model model){
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String id = request.getParameter("id");
        String purchaseNumber = request.getParameter("purchaseNumber");
        String projectName = request.getParameter("projectName");
        String state = request.getParameter("state");
        ProjectPublic projectPublic = projectPublicService.findById(id);
//        String qualificationLevel = projectPublic.getQualificationLevel();
        ProjectPublicVOYs projectVO = ProjectConvertYs.convertProjectPublicVO(projectPublic);
        ProjectPublicVOYs projectPublicVOYs = projectPublicYsService.convertToVO(projectVO,projectPublic);
        /*String qualityId = projectPublic.getQualification().getId();
        Map<String, String> map = new HashMap<>();
        map.put("id",qualityId);
        map.put("qualificationLevel",qualificationLevel);
        Map<String, String> qualityName = qualityLevelService.findQualityName(map);
        projectPublicVOYs.setQualificationLevelName(qualityName.get(qualificationLevel));*/
        resultMap.put("projectPublic", projectPublicVOYs);
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(id);
        resultMap.put("projectAnnexes", projectAnnexes);
        Integer annexNum = projectAnnexes.size();
        resultMap.put("annexNum", annexNum);
        String agencyNames = agencyName(projectPublic.getAgencyIds());
        resultMap.put("agencyNames", agencyNames);

        //查询条件
        resultMap.put("purchaseNumber", purchaseNumber);
        resultMap.put("projectName", projectName);
        resultMap.put("state", state);

        return SuccessResult.create().setData(resultMap);
//        return "imall/projectinfo/project_detail";
    }

    /**
     * 参与的机构
     * @param page
     * @param request
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/join/agency")
    public GenericResult joinAgency(Page page, HttpServletRequest request, Model model){
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String projectId = request.getParameter("projectId");
        String purchaseNumber = request.getParameter("purchaseNumber");
        String projectName = request.getParameter("projectName");
        String state = request.getParameter("state");
        String PPstate = request.getParameter("PPstate");
        String selectionMode = request.getParameter("selectionMode");
        //1.查询项目下的报名表
        Map<String,Object> map = new HashMap<>();
        map.put("projectId",projectId);
        List<AgencyBaseVO> resultList = agencyService.signUpAgencys(map);
        resultMap.put("resultList",resultList);

        String curPage = request.getParameter("curPage");
        resultMap.put("curPage",curPage);

        //查询条件
        resultMap.put("purchaseNumber", purchaseNumber);
        resultMap.put("projectName", projectName);
        resultMap.put("state", state);
        resultMap.put("PPstate", PPstate);
        resultMap.put("selectionMode", selectionMode);
        return SuccessResult.create().setData(resultMap);
//        return "imall/projectinfo/join_agency";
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
     * 终止项目
     * @param projectPublic
     * @return
     */
    @RequestMapping(value = "/terminate/project")
    @ResponseBody
    public GenericResult terminateProject(ProjectPublic projectPublic){
        if (projectPublic == null || projectPublic.getId() == null) {
            return FailureResult.create("未找到该条记录,请刷新重试");
        }
        projectPublicYsService.terminateProject(projectPublic);

        //项目终止状态同步省平台
//        OkHttpClient client = new OkHttpClient().newBuilder()
//                .build();
//        MediaType mediaType = MediaType.parse("text/plain");
//        okhttp3.RequestBody body = okhttp3.RequestBody.create(mediaType, "");
//        Request request = new Request.Builder()
//                .url("http://10.175.106.11/api/provice/project/sync/invalid?projectPublicId="+projectPublic.getId())
//                .method("POST", body)
//                .build();
//        try{
//            Response response = client.newCall(request).execute();
//        }catch (Exception e){
//            e.printStackTrace();
//        }
        return SuccessResult.create().setAttr("message", "终止项目成功。");
    }

    /**
     * 终止项目页面
     * @param request
     * @return
     */
    @RequestMapping(value = "/terminate/project/dialog")
    public String terminateProjectDialog(HttpServletRequest request, Model model){
        String id = request.getParameter("id");
        model.addAttribute("id", id);
        return "imall/projectinfo/terminate_project_dialog";
    }
}
