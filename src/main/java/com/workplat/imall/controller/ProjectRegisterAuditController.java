package com.workplat.imall.controller;

import com.ruoyi.common.utils.SecurityUtils;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.common.Page;
import com.workplat.imall.entity.BaseInfoDirectory;
import com.workplat.imall.entity.trustregister.AgencyAuthorizedPerson;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.entity.trustregister.ProjectAudit;
import com.workplat.imall.service.BaseInfoDirectoryService;
import com.workplat.imall.service.trustregister.AgencyAuthorizedPersonService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.service.trustregister.ProjectAuditService;
import com.workplat.imall.vo.UnitAgentInfoVO;
import com.workplat.imall.vo.manage.BaseInfoVO;
import com.workplat.imall.vo.register.UnitBaseInfoVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.util.*;

@Controller
@RequestMapping(value = "/project/register/audit")
@Slf4j
public class ProjectRegisterAuditController extends BaseWebController {

    @Autowired
    private AgencyRegisterService agencyRegisterService;

    @Autowired
    private ProjectAuditService projectAuditService;

    @Autowired
    private AgencyAuthorizedPersonService agencyAuthorizedPersonService;

    @Autowired
    private BaseInfoDirectoryService  baseInfoDirectoryService;

    @RequestMapping(value = "/index")
    public String manage(Page page, HttpServletRequest request, Model model)throws ParseException {
        // todo 中介超市管理员重置密码
        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        String adminsStr = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        if (StringUtils.isNotBlank(adminsStr) && adminsStr.contains(sessionModel.getId())) {
            model.addAttribute("isAdmin", true);
        } else {
            model.addAttribute("isAdmin", false);
        }

        page.setPer(10);
        Map<String,Object> params = new HashMap<>(16);
        String unitName = request.getParameter("unitName");
        if(StringUtils.isNotBlank(unitName)){
            params.put("like(unitName)","%" +unitName+ "%");
        }
        String socialCreditCode = request.getParameter("socialCreditCode");
        if(StringUtils.isNotBlank(socialCreditCode)){
            params.put("like(socialCreditCode)","%" +socialCreditCode+ "%");
        }
        String adopt = request.getParameter("adopt");
        if(StringUtils.isNotBlank(adopt)){
            params.put("projectAudit.adopt",adopt);
        }else {
            List<String> list = new ArrayList<>();
            list.add("0");
            list.add("1");
            list.add("2");
            list.add("3");
            params.put("in(projectAudit.adopt)",list);
        }
        String startTime = request.getParameter("startTime");
        if(StringUtils.isNotBlank(startTime)){
            params.put(">=(projectAudit.auditTime)",dateTimeFormat.parse(startTime + " 00:00:00"));
        }
        String endTime = request.getParameter("endTime");
        if(StringUtils.isNotBlank(endTime)){
            params.put("<=(projectAudit.auditTime)",dateTimeFormat.parse(endTime + " 23:59:59"));
        }
        String operator = request.getParameter("operator");
        if(StringUtils.isNotBlank(operator)){
            params.put("like(projectAudit.personName)","%" +operator+ "%");
        }
        params.put("sort(projectAudit.createDate)","desc");
        List<AgencyRegisterBase> result = agencyRegisterService.findPageInfo(page,params);
        page.page(agencyRegisterService.countNum(params));
        page.setResultList(result);
        model.addAttribute("page",page);
        return "imall/audit/trust_register_audit";
    }

    /**
     * 审核通过接口
     * @param id  id-----对应委托方id
     * @return
     */
    @RequestMapping(value = "/pass")
    @ResponseBody
    @CrossOrigin
    public GenericResult auditPass(String id){
        AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(id);
        ProjectAudit projectAudit = agencyRegisterBase.getProjectAudit();
        //审核通过
        projectAudit.setAdopt("1");
        projectAudit.setAuditTime(new Date());
        projectAudit.setPersonId(SecurityUtils.getUserId().toString());
        projectAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        projectAuditService.update(projectAudit);
        return SuccessResult.create();
    }

    /**
     * 机构审核不通过弹窗
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/not/pass/win")
    public String ontPass(Page page, HttpServletRequest request, Model model){
        String id = request.getParameter("id");
        model.addAttribute("id",id);
        return "imall/audit/trust_fail_reason";
    }

    /**
     * 审核不通过接口
     * @param   id-----对应委托方id
     *           reason-----不通过原因
     * @return
     */
    @RequestMapping(value = "/not/pass")
    @ResponseBody
    @CrossOrigin
    public GenericResult auditNotPass(String id,String reason){
        AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(id);
        ProjectAudit projectAudit = agencyRegisterBase.getProjectAudit();
        //审核通过
        projectAudit.setAdopt("2");
        projectAudit.setReason(reason);
        projectAudit.setAuditTime(new Date());
        projectAudit.setPersonId(SecurityUtils.getUserId().toString());
        projectAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        projectAuditService.update(projectAudit);
        return SuccessResult.create();
    }

    /**
     * 查看审核具体信息
     * @param id
     * @param model
     * @return
     */
    @RequestMapping(value = "/project/audit/detail")
    public String auditDetail(Model model,String id){
        AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(id);
        ProjectAudit projectAudit = agencyRegisterBase.getProjectAudit();
        model.addAttribute("projectAudit",projectAudit);
        return "imall/audit/truth_audit_detail";
    }

    /**
     * 详情首页
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/detail")
    public String agencyDetailIndex(HttpServletRequest request,Model model){
        String id = request.getParameter("id");
        AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(id);
        model.addAttribute("id",id);
        model.addAttribute("agencyRegisterBase",agencyRegisterBase);
        return "imall/audit/trust_register_detail_index";
    }

    /**
     * 企业信息tab
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/organ/detail")
    public String agencyDetail(HttpServletRequest request,Model model){
        String id = request.getParameter("id");
        AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(id);
        ProjectAudit projectAudit = agencyRegisterBase.getProjectAudit();
        UnitBaseInfoVO unitBaseInfoVO = new UnitBaseInfoVO();
        try {
            unitBaseInfoVO = convertToVO(agencyRegisterBase);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        model.addAttribute("unitBaseInfoVO",unitBaseInfoVO);
        model.addAttribute("projectAudit",projectAudit);
        return "imall/audit/trust_organ_detail";
    }

    /**
     * 授权人信息tab
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/authPer/detail")
    public String authPerDetail(HttpServletRequest request,Model model){
        String id = request.getParameter("id");
        Map<String,Object> map = new HashMap<>();
        map.put("agencyBaseId",id);
        List<AgencyAuthorizedPerson> agencyAuthorizedPeople = agencyAuthorizedPersonService.queryForList(map);
        model.addAttribute("agencyAuthorizedPeople",agencyAuthorizedPeople);
        return "imall/audit/trust_auth_detail";
    }

    /**
     * 返回所有的注册信息（包括附件信息）
     * @param agencyRegisterBase
     * @return
     */
    private UnitBaseInfoVO convertToVO(AgencyRegisterBase agencyRegisterBase){
        UnitBaseInfoVO unitBaseInfoVO = new UnitBaseInfoVO();
        BeanUtils.copyProperties(agencyRegisterBase, unitBaseInfoVO);

        //附件信息
        List<BaseInfoDirectory> baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(agencyRegisterBase.getId());
        if(!CollectionUtils.isEmpty(baseInfoDirectories)){
            List<BaseInfoVO> baseInfoVOS  = convertBaseInfoVO(baseInfoDirectories);
            unitBaseInfoVO.setBaseInfoDirectories(baseInfoVOS);
        }

        //授权人信息
        List<UnitAgentInfoVO> unitAgentInfoVOS = new ArrayList<>();
        Map<String,Object> personParam = new HashMap<>();
        personParam.put("agencyBaseId",agencyRegisterBase.getId());
        List<AgencyAuthorizedPerson> agencyAuthorizedPeople = agencyAuthorizedPersonService.queryForList(personParam);
        for (AgencyAuthorizedPerson agencyAuthorizedPerson: agencyAuthorizedPeople){
            UnitAgentInfoVO unitAgentInfoVO = new UnitAgentInfoVO();
            BeanUtils.copyProperties(agencyAuthorizedPerson,unitAgentInfoVO);
            unitAgentInfoVOS.add(unitAgentInfoVO);
        }
        unitBaseInfoVO.setUnitAgentInfoVOS(unitAgentInfoVOS);
        return unitBaseInfoVO;
    }

    /**
     * 材料预览
     * @param id
     * @param model
     * @return
     */
    @RequestMapping(value = "/material/preview/{id}")
    public String materialPreview(@PathVariable String id, Model model){
        BaseInfoDirectory baseInfoDirectory = baseInfoDirectoryService.findById(id);
        model.addAttribute("baseInfoDirectory",baseInfoDirectory);
        return "imall/audit/audit_annex_list";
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
}
