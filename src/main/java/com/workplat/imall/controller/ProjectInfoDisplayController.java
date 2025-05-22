package com.workplat.imall.controller;


import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.BaseInfoDirectory;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.BaseInfoDirectoryService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.manage.AuditAgencyBaseVO;
import com.workplat.imall.vo.manage.AuditAuthVO;
import com.workplat.imall.vo.manage.AuditQualityVO;
import com.workplat.imall.vo.manage.BaseInfoVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 项目信息展示
 */
@Controller
@RequestMapping(value = "/information/display")
public class ProjectInfoDisplayController {

    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private ProjectAnnexService projectAnnexService;
    @Autowired
    private BaseInfoDirectoryService baseInfoDirectoryService;
    @Autowired
    private QualificationCategoryService qualificationCategoryService;
    @Autowired
    private ProjectInviteService projectInviteService;

    /**
     * 在tab切换时减少查询
     */
    private AuditAgencyBaseVO auditAgencyBaseVO;

    /**
     * 项目信息展示页
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/index")
    public String index(Page page, HttpServletRequest request, Model model){
        page.setPer(10);
        Map<String,Object> params = new HashMap<>(16);
        String projectName = request.getParameter("projectName");
        String purchaseNumber = request.getParameter("purchaseNumber");
        String state = request.getParameter("state");
        if(StringUtils.isNotBlank(projectName)){
            params.put("like(projectName)","%"+projectName+"%");
        }
        if(StringUtils.isNotBlank(purchaseNumber)){
            params.put("like(purchaseNumber)","%"+purchaseNumber+"%");
        }
        if(StringUtils.isNotBlank(state)){
            params.put("state",state);
        }
        params.put("agencyRegisterBase.state", AgencyEnum.ENABLE.getState());
        Page<ProjectPublic> resultList = projectPublicService.projectPublicInfos(page,params);
        model.addAttribute("resultList",resultList);
        return "imall/projectinfo/project_info_display";
    }

    /**
     * 查询机构详情
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/query/project")
    public String queryProject(Page page, HttpServletRequest request, Model model){
        String id = request.getParameter("id");
        ProjectPublic projectPublic = projectPublicService.findById(id);
        model.addAttribute("projectPublic", projectPublic);
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(id);
        model.addAttribute("projectAnnexes", projectAnnexes);
        Integer annexNum = projectAnnexes.size();
        model.addAttribute("annexNum", annexNum);
        String agencyNames = agencyName(projectPublic.getAgencyIds());
        model.addAttribute("agencyNames", agencyNames);
        return "imall/projectinfo/project_detail";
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
     * 参与的机构
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/join/agency")
    public String joinAgency(Page page, HttpServletRequest request, Model model){
        String projectId = request.getParameter("projectId");
        //1.查询项目下的报名表
        Map<String,Object> map = new HashMap<>();
        map.put("projectId",projectId);
        List<AgencyBaseVO> resultList = agencyService.signUpAgencys(map);
        model.addAttribute("resultList",resultList);
        return "imall/projectinfo/join_agency";
    }


    /**
     * 取消报名
     */
    @Log(title = "取消报名", businessType = BusinessType.UPDATE)
    @ResponseBody
    @RequestMapping("/agency/update/enrollmentStatus")
    public GenericResult updateEnrollmentStatus(Page page, HttpServletRequest request, Model model) {
        String projectInviteId = request.getParameter("projectInviteId");
        ProjectInvite projectInvite = projectInviteService.findById(projectInviteId);
        projectInvite.setEnrollmentStatus("0");
        projectInviteService.update(projectInvite);
       return SuccessResult.create();
    }


    /**
     * 机构详情首页
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/agency/detail/index")
    public String gencyDetailIndex(Page page, HttpServletRequest request, Model model){
        String id = request.getParameter("id");
        model.addAttribute("id",id);
        return "imall/projectinfo/detail_index";
    }


    /**
     * 机构详情
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/query/agency")
    public String queryAgency(Page page, HttpServletRequest request, Model model){
        String id = request.getParameter("id");
        AgencyBase agencyBase = agencyService.findById(id);
        auditAgencyBaseVO = convertToVO(agencyBase);
        model.addAttribute("id",id);
        model.addAttribute("agencyBase",auditAgencyBaseVO);
        return "imall/projectinfo/agency_detail";
    }

    /**
     * 资质详情tab
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/query/qualification")
    public String queryQualification(HttpServletRequest request,Model model){
        //需要更新数据状态
        String id = request.getParameter("id");
        if(StringUtils.isNotBlank(id)){
            AgencyBase agencyBase = agencyService.findById(id);
            auditAgencyBaseVO = convertToVO(agencyBase);
        }
        model.addAttribute("agencyBase",auditAgencyBaseVO);
        model.addAttribute("id",auditAgencyBaseVO.getId());
        return "imall/projectinfo/qualification_detail";
    }

    /**
     * 授权人信息tab
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/query/authPer")
    public String authPerDetail(HttpServletRequest request,Model model){
        model.addAttribute("agencyBase",auditAgencyBaseVO);
        return "imall/projectinfo/auth_detail";
    }

    /**
     * 返回所有的注册信息（包括附件信息）
     * @param agencyBase
     * @return
     */
    private AuditAgencyBaseVO convertToVO(AgencyBase agencyBase) {
        AuditAgencyBaseVO auditAgencyBaseVO = new AuditAgencyBaseVO();
        BeanUtils.copyProperties(agencyBase, auditAgencyBaseVO);
        List<AuditQualityVO> auditQualityVOS = new ArrayList<>();
        agencyBase.getQualificationList().forEach(e->{
            AuditQualityVO auditQualityVO = new AuditQualityVO();
            BeanUtils.copyProperties(e,auditQualityVO);
            List<BaseInfoDirectory>baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(e.getId());
            List<BaseInfoVO> baseInfoVOS = convertBaseInfoVO(baseInfoDirectories);
            auditQualityVO.setBaseInfoDirectories(baseInfoVOS);
            auditQualityVOS.add(auditQualityVO);
        });
        auditAgencyBaseVO.setAuditQualityVOS(auditQualityVOS);
        List<AuditAuthVO> auditAuthVOS = new ArrayList<>();
        agencyBase.getAuthorizedPersonnels().forEach(e->{
            AuditAuthVO auditAuthVO = new AuditAuthVO();
            BeanUtils.copyProperties(e,auditAuthVO);
            auditAuthVO.setServiceName(serviceName(e.getServiceType()));
            auditAuthVOS.add(auditAuthVO);
        });
        auditAgencyBaseVO.setAuditAuthVOS(auditAuthVOS);
        List<BaseInfoDirectory>baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(agencyBase.getId());
        List<BaseInfoVO> baseInfoVOS = convertBaseInfoVO(baseInfoDirectories);
        auditAgencyBaseVO.setBaseInfoDirectories(baseInfoVOS);
        return auditAgencyBaseVO;
    }

    private List<BaseInfoVO> convertBaseInfoVO(List<BaseInfoDirectory> baseInfoDirectories) {
        List<BaseInfoVO> baseInfoVOS = new ArrayList<>();
        baseInfoDirectories.forEach(a->{
            BaseInfoVO baseInfoVO = new BaseInfoVO();
            BeanUtils.copyProperties(a,baseInfoVO);
            baseInfoVO.setAgencyAnnexeNum(a.getAgencyAnnexes().size());
            baseInfoVOS.add(baseInfoVO);
        });
        return baseInfoVOS;
    }

    /**
     * 对服务类型进行拼接显示
     */
    private String serviceName(String serviceType){
        StringBuffer serviceName = new StringBuffer();
        String[] strArray = serviceType.split(",");
        for(int i = 0; i < strArray.length; i++){
            Qualification qualification = qualificationCategoryService.findByLevelCode(strArray[i]);
            serviceName.append(qualification.getQualityName()).append(",");
        }
        String serviceNameStr = serviceName.toString();
        return serviceNameStr.substring(0,serviceNameStr.length()-1);
    }



}
