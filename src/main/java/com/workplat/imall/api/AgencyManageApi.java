package com.workplat.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.workplat.direct.util.ImallDFUtil;
import com.workplat.imall.entity.*;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.message.Complaint;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.AgencyStateEnum;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.imallenum.SelectEnum;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.interceptors.InterceptRequest;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.BaseInfoDirectoryService;
import com.workplat.imall.service.EvaluateInfoService;
import com.workplat.imall.service.TechnicianPersonnelService;
import com.workplat.imall.service.agencymanage.AgencyManageService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.loginfo.LogInfoService;
import com.workplat.imall.service.message.ComplaintService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.utils.TimeUtil;
import com.workplat.imall.utils.convert.agencymanage.ApplicationNoticeConvert;
import com.workplat.imall.utils.convert.login.LoginConvert;
import com.workplat.imall.vo.*;
import com.workplat.imall.vo.agencymanage.ApplicationNoticeVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;

import static com.workplat.imall.imallenum.TypeEnum.AGENCY_TYPE;

/**
 * 机构端接口
 */
@RestController
@RequestMapping(value = "/api/agency/manage")
public class AgencyManageApi {

    Logger logger = LoggerFactory.getLogger(AgencyManageApi.class);

    //已经补全信息标识
    public static final String HAS_COMPLETED = "0";

    @Autowired
    private AgencyService agencyService;
    @Autowired
    private LoginInfoService loginInfoService;
    @Autowired
    private BaseInfoDirectoryService baseInfoDirectoryService;
    @Autowired
    private AgencyManageService agencyManageService;
    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private ProjectInviteService projectInviteService;
    @Autowired
    private EvaluateInfoService evaluateInfoService;
    @Autowired
    private ComplaintService complaintService;
    @Autowired
    private LogInfoService logInfoService;
    @Autowired
    private TechnicianPersonnelService technicianPersonnelService;


    /*************机构端显示审核不通的原因*************/
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/audit/Info", produces = "application/json; charset=utf-8")
    public GenericResult auditInfo(@RequestBody Map<String, String> params) {
        String id = params.get("agencyId");
        List<AuditVO> auditVOS = new ArrayList<>();
        AgencyBase agencyBase = agencyService.findById(id);
        String adopt = agencyBase.getAgencyReviewInfo().getAdopt();
        //1.如果机构有审核不通过的原因，进行添加
        if (adopt.equals(AuditEnum.AUDIT_FAIL.getState())) {
            AuditVO auditVO = new AuditVO();
            auditVO.setName(agencyBase.getName());
            auditVO.setFailReason(agencyBase.getAgencyReviewInfo().getReason());
            auditVO.setState(AgencyStateEnum.AGENCY_STATE.getCode());
            auditVOS.add(auditVO);
        }
        List<AgencyQualification> qualifications = agencyBase.getQualificationList();
        qualifications.forEach(e -> {
            AgencyQualityAudit agencyQualityAudit = e.getAgencyQualityAudit();
            String qualificationAdopt = agencyQualityAudit.getAdopt();
            //2.如果资质有审核不通过的原因，进行添加
            if (qualificationAdopt.equals(AuditEnum.AUDIT_FAIL.getState())) {
                AuditVO auditVO = new AuditVO();
                auditVO.setName(agencyBase.getName());
                auditVO.setFailReason(agencyBase.getAgencyReviewInfo().getReason());
                auditVO.setState(AgencyStateEnum.QUALIFICATIONS_STATE.getCode());
                auditVOS.add(auditVO);
            }
        });
        return SuccessResult.create().setData(auditVOS);
    }


    /*********************补全机构信息***************/

    /**
     * 回显机构信息
     *
     * @param agencyBaseVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/find/agencyBaseInfo", produces = "application/json; charset=utf-8")
    public GenericResult findAgencyBaseInfo(@RequestBody AgencyBaseVO agencyBaseVO) {
        AgencyBase agencyBase = agencyService.findById(agencyBaseVO.getId());
        Map<String, Object> result = convertToVO(agencyBase);
        return SuccessResult.create().setData(result);
    }

    /**
     * 返回具体的注册信息（包括附件信息）
     *
     * @param agencyBase
     * @return
     */
    private Map<String, Object> convertToVO(AgencyBase agencyBase) {
        Map<String, Object> resultMap = new HashMap<>();
        AgencyBaseVO agencyBaseVO = new AgencyBaseVO();
        BeanUtils.copyProperties(agencyBase, agencyBaseVO);
        List<AgencyQualificationVO> agencyQualificationVOS = new ArrayList<>();
        agencyBase.getQualificationList().forEach(e -> {
            List<BaseInfoDirectory> baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(e.getId());
            List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS = convertDirectoryVO(baseInfoDirectories);
            AgencyQualificationVO agencyQualificationVO = Convert.convertAgencyQualificationVO(e);
            agencyQualificationVO.setAgencyMaterialDirectoryVOS(agencyMaterialDirectoryVOS);
            agencyQualificationVO.setLevelCode(e.getParentQualification().getLevelCode());
            agencyQualificationVOS.add(agencyQualificationVO);
        });
        List<AuthPersonnelVO> authPersonnelVOS = new ArrayList<>();
        agencyBase.getAuthorizedPersonnels().forEach(e -> {
            AuthPersonnelVO authPersonnelVO = new AuthPersonnelVO();
            BeanUtils.copyProperties(e, authPersonnelVO);
            authPersonnelVOS.add(authPersonnelVO);
        });
        List<BaseInfoDirectory> baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(agencyBase.getId());
        List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS = convertDirectoryVO(baseInfoDirectories);
        agencyBaseVO.setAgencyMaterialDirectoryVOS(agencyMaterialDirectoryVOS);
        LoginInfo loginInfo = loginInfoService.findByRelationId(agencyBase.getId());
        LoginInfoVO loginInfoVO = LoginConvert.convertLoginInfoVO(loginInfo);
        resultMap.put("agencyBaseVO", agencyBaseVO);
        resultMap.put("agencyQualificationVOS", agencyQualificationVOS);
        resultMap.put("authPersonnelVOS", authPersonnelVOS);
        resultMap.put("loginInfoVO", loginInfoVO);
        return resultMap;
    }


    /**
     * 获取目录及附件信息
     *
     * @param baseInfoDirectories
     * @return
     */
    private List<AgencyMaterialDirectoryVO> convertDirectoryVO(List<BaseInfoDirectory> baseInfoDirectories) {
        List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS = new ArrayList<>();
        baseInfoDirectories.forEach(e -> {
            AgencyMaterialDirectoryVO agencyMaterialDirectoryVO = new AgencyMaterialDirectoryVO();
            List<AgencyAnnex> agencyAnnexes = e.getAgencyAnnexes();
            List<AgencyAnnexVO> agencyAnnexVOS = new ArrayList<>();
            agencyAnnexes.forEach(a -> {
                AgencyAnnexVO agencyAnnexVO = Convert.convertAgencyAnnexVO(a);
                agencyAnnexVOS.add(agencyAnnexVO);
            });
            agencyMaterialDirectoryVO.setAgencyAnnexVOS(agencyAnnexVOS);
            agencyMaterialDirectoryVO.setId(e.getAgencyMaterialDirectory().getId());
            agencyMaterialDirectoryVO.setBaseInfoDirectoryId(e.getId());
            agencyMaterialDirectoryVOS.add(agencyMaterialDirectoryVO);
        });
        return agencyMaterialDirectoryVOS;
    }


    /**
     * 完善内置机构信息
     *
     * @param registerVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/supply/agencyBaseInfo", produces = "application/json; charset=utf-8")
    public GenericResult supplyAgencyInfo(@RequestBody RegisterVO registerVO) {
        Map<String, String> result = new HashMap<>();
        try {
            agencyManageService.supplyAgencyInfo(registerVO);
            result.put("completion", HAS_COMPLETED);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create().setData(result);
    }


    /*********************修改机构信息***************/

    /**
     * 修改机构信息模块
     *
     * @param agencyBaseVO
     * @return
     */
    @Log(title = "中介机构基本信息", businessType = BusinessType.UPDATE)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/update/agencyBaseInfo", produces = "application/json; charset=utf-8")
    public GenericResult updateAgencyInfo(@RequestBody AgencyBaseVO agencyBaseVO) {
        try {
            agencyManageService.updateAgencyInfo(agencyBaseVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

//    /**
//     * 修改资质信息
//     * @param agencyQualificationVOS
//     * @return
//     */
//    @CrossOrigin
//    @PostMapping(value = "/update/agencyQualificationInfo",produces = "application/json; charset=utf-8")
//    public GenericResult updateAgencyQualificationInfo(@RequestBody AgencyQualificationVOS agencyQualificationVOS){
//        try{
//            agencyManageService.updateAgencyQualification(agencyQualificationVOS);
//        }catch (Exception e){
//            return FailureResult.create(e.getMessage());
//        }
//        return SuccessResult.create();
//    }

    /**
     * 更新机构的资质信息
     *
     * @param agencyQualificationVO
     * @return
     */
    @Log(title = "中介机构资质信息", businessType = BusinessType.UPDATE)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/update/agencyQualificationInfo", produces = "application/json; charset=utf-8")
    public GenericResult updateAgencyQualificationInfo(@RequestBody AgencyQualificationVO agencyQualificationVO) {
        try {
            agencyManageService.updateAgencyQualification(agencyQualificationVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 保存机构的资质信息
     *
     * @param agencyQualificationVO
     * @return
     */
    @Log(title = "中介机构资质信息", businessType = BusinessType.INSERT)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/save/agencyQualificationInfo", produces = "application/json; charset=utf-8")
    public GenericResult saveAgencyQualificationInfo(@RequestBody AgencyQualificationVO agencyQualificationVO) {
        try {
            agencyManageService.saveAgencyQualification(agencyQualificationVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 删除机构的资质信息
     *
     * @param agencyQualificationVO
     * @return
     */
    @Log(title = "中介机构资质信息", businessType = BusinessType.DELETE)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/delete/agencyQualificationInfo", produces = "application/json; charset=utf-8")
    public GenericResult deleteAgencyQualificationInfo(@RequestBody AgencyQualificationVO agencyQualificationVO) {
        try {
            agencyManageService.deleteAgencyQualification(agencyQualificationVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }


//    /**
//     * 修改授权人信息
//     * @param authPersonnelVOS
//     * @return
//     */
//    @CrossOrigin
//    @PostMapping(value = "/update/AuthPersonnelInfo",produces = "application/json; charset=utf-8")
//    public GenericResult updateAuthPersonnelInfo(@RequestBody AuthPersonnelVOS authPersonnelVOS){
//        try{
//            agencyManageService.updateAuthPersonnel(authPersonnelVOS);
//        }catch (Exception e){
//            return FailureResult.create(e.getMessage());
//        }
//        return SuccessResult.create();
//    }

    /**
     * 修改授权人信息
     *
     * @param authPersonnelVO
     * @return
     */
    @Log(title = "中介机构授权人信息", businessType = BusinessType.UPDATE)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/update/AuthPersonnelInfo", produces = "application/json; charset=utf-8")
    public GenericResult updateAuthPersonnelInfo(@RequestBody AuthPersonnelVO authPersonnelVO) {
        try {
            agencyManageService.updateAuthPersonnel(authPersonnelVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 保存授权人信息
     *
     * @param authPersonnelVO
     * @return
     */
    @Log(title = "中介机构授权人信息", businessType = BusinessType.INSERT)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/save/AuthPersonnelInfo", produces = "application/json; charset=utf-8")
    public GenericResult saveAuthPersonnelInfo(@RequestBody AuthPersonnelVO authPersonnelVO) {
        try {
            agencyManageService.saveAuthPersonnel(authPersonnelVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 删除授权人信息
     *
     * @param authPersonnelVO
     * @return
     */
    @Log(title = "中介机构授权人信息", businessType = BusinessType.DELETE)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/delete/AuthPersonnelInfo", produces = "application/json; charset=utf-8")
    public GenericResult deleteAuthPersonnelInfo(@RequestBody AuthPersonnelVO authPersonnelVO) {
        try {
            agencyManageService.deleteAuthPersonnel(authPersonnelVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }


    /**
     * 修改技术人员信息
     *
     * @param technicianPersonnelVO
     * @return
     */
    @Log(title = "中介机构技术人员信息", businessType = BusinessType.UPDATE)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/update/TechPersonnelInfo", produces = "application/json; charset=utf-8")
    public GenericResult updateTechPersonnelInfo(@RequestBody TechnicianPersonnelVO technicianPersonnelVO) {
        try {
            technicianPersonnelService.update(technicianPersonnelVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 保存技术人员信息
     *
     * @param technicianPersonnelVO
     * @return
     */
    @Log(title = "中介机构技术人员信息", businessType = BusinessType.INSERT)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/save/TechPersonnelInfo", produces = "application/json; charset=utf-8")
    public GenericResult saveTechPersonnelInfo(@RequestBody TechnicianPersonnelVO technicianPersonnelVO) {
        try {
            technicianPersonnelService.save(technicianPersonnelVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 删除技术人员信息
     *
     * @param technicianPersonnelVO
     * @return
     */
    @Log(title = "中介机构技术人员信息", businessType = BusinessType.DELETE)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/delete/TechPersonnelInfo", produces = "application/json; charset=utf-8")
    public GenericResult deleteTechPersonnelInfo(@RequestBody TechnicianPersonnelVO technicianPersonnelVO) {
        try {
            technicianPersonnelService.delete(technicianPersonnelVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }


    /**
     * 修改登录信息
     *
     * @param loginInfoVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/update/loginInfo", produces = "application/json; charset=utf-8")
    public GenericResult updateLoginInfo(@RequestBody LoginInfoVO loginInfoVO) {
        try {
            agencyManageService.updateLoginInfo(loginInfoVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /****************报名*****************/

    /**
     * 查询项目信息
     *
     * @param param
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/query/projectInfo", produces = "application/json; charset=utf-8")
    public GenericResult queryProjectInfo(@RequestBody Map<String, String> param) {
        String projectId = param.get("projectId");
        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        ApplicationNoticeVO applicationNoticeVO = ApplicationNoticeConvert.convertApplicationNoticeVO(projectPublic);
        return SuccessResult.create().setData(applicationNoticeVO);
    }

    /**
     * 直接选取（信息确认）
     *
     * @param param
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/confirm/info", produces = "application/json; charset=utf-8")
    public GenericResult confirmInfo(@RequestBody Map<String, String> param) {
        //邀请表id
        String projectInviteId = param.get("projectInviteId");
        //项目id
        String projectId = param.get("projectId");
        //操作中介机构id
        String agencyId = param.get("agencyId");
        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        //进行报名
        ProjectInvite projectInvite = new ProjectInvite();
        projectInvite.setId(projectInviteId);
        projectInvite.setQuotedPrice(projectPublic.getServiceAmount());
        try {
            //报名
            projectInviteService.signUp(projectInvite);
            //直接选取的机构报名后直接选取
            projectPublicService.selectAgency(projectPublic, projectInviteId);
            //记录选取信息方便追踪
            logInfoService.recordLog(projectInviteId, agencyId, SelectEnum.DIRECT_SELECTION.getCode());
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 竞价报名如果低于服务金额的50%进行提示
     *
     * @param param
     * @return
     */
//    @InterceptRequest(type = AGENCY_TYPE)
//    @CrossOrigin
//    @PostMapping(value = "/Bidding/check", produces = "application/json; charset=utf-8")
//    public GenericResult biddingCheck(@RequestBody Map<String, String> param) {
//        String projectInviteId = param.get("projectInviteId");
//        // 报价金额
//        String quotedPrice = param.get("quotedPrice");
//        if (org.apache.commons.lang.StringUtils.isNotBlank(quotedPrice)) {
//            return FailureResult.create("竞价金额不能为空！");
//        }
//        ProjectInvite projectInvite = projectInviteService.findById(projectInviteId);
//        String projectId = projectInvite.getProjectPublicId();
//        ProjectPublic projectPublic = projectPublicService.findById(projectId);
//        // 服务金额
//        String serviceAmount = projectPublic.getServiceAmount();
//        BigDecimal quotedPriceBD = new BigDecimal(quotedPrice);
//        BigDecimal serviceAmountBD = new BigDecimal(serviceAmount);
//        serviceAmountBD = serviceAmountBD.divide(new BigDecimal("2"), 0, BigDecimal.ROUND_HALF_UP);
//        if (serviceAmountBD.compareTo(quotedPriceBD) > -1) {
//            return SuccessResult.create().setData("提醒：您本次的竞价已低于本次标的金额的50%以下，有可能对服务质量和诚信履约造成影响，请您确保您的竞价在贵司所能承担的合理范围内，否则，贵司将承担影响服务质量和无法诚信履约所造成的一切后果。");
//        }
//        return SuccessResult.create();
//    }


    /**
     * 项目报名功能
     *
     * @param param
     * @return 新需求（竞价报名）：1.如果在结束前5分钟内又有机构报名且是最低价，报名时间延长3分钟
     */
    @Log(title = "机构报名项目", businessType = BusinessType.UPDATE)
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/project/signUp", produces = "application/json; charset=utf-8")
    public GenericResult projectSignUp(@RequestBody Map<String, String> param) {
        String projectInviteId = param.get("projectInviteId");
        String quotedPrice = param.get("quotedPrice");
        try {
            ProjectInvite projectInvite = new ProjectInvite();
            projectInvite.setId(projectInviteId);
            if (org.apache.commons.lang.StringUtils.isNotBlank(quotedPrice)) {
                projectInvite.setQuotedPrice(quotedPrice);
            }
            projectInviteService.signUp(projectInvite);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 报名校验（在报名时间之后禁止报名）
     *
     * @param param
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/valid/signUp", produces = "application/json; charset=utf-8")
    public GenericResult validSignUp(@RequestBody Map<String, String> param) {
        String projectId = param.get("projectId");
        //1.查询该项目的截止时间
        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        Date deadlineDate = TimeUtil.timeCalculationDate(projectPublic);
        //2.获取当前时间
        Date nowDate = new Date();
        //3.判断是否能够报名
        Boolean result = nowDate.before(deadlineDate);
        if (result) {
            return SuccessResult.create();
        }
        return FailureResult.create("超出报名时间");
    }

    /**
     * 竞价校验
     *
     * @param projectId
     * @param quotedPrice
     * @return
     */
    private Boolean bidValid(String projectId, String quotedPrice) {
        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        BigDecimal validPrice = new BigDecimal(quotedPrice);
        BigDecimal amount = new BigDecimal(projectPublic.getServiceAmount());
        if (validPrice.compareTo(amount) >= 0) {
            //1.可以进行竞价
            return true;
        }
        return false;
    }

    /**
     * 一个项目下参加报名机构的数量
     *
     * @param params
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/agencys/number", produces = "application/json; charset=utf-8")
    public GenericResult numOfAgencys(@RequestBody Map<String, String> params) {
        String projectId = params.get("projectId");
        Integer num = agencyService.joinAgencysNum(projectId);
        return SuccessResult.create().setData(num);

    }

    /**
     * 一个项目下参加报名机构的列表
     *
     * @param params
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/join/agencys", produces = "application/json; charset=utf-8")
    public GenericResult joinAgencys(@RequestBody Map<String, String> params) {
        String projectId = params.get("projectId");
        List<AgencyBaseVO> agencyBaseVOS = agencyService.joinAgencys(projectId);
        return SuccessResult.create().setData(agencyBaseVOS);

    }


    /***************上传合同模块******************/

    /**
     * 显示中标的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/winBid/project", produces = "application/json; charset=utf-8")
    public GenericResult winBidProject(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        projectPublicPageVO = projectPublicService.queryWinBidProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /****************查看评价信息*****************/

    /**
     * 查询完结的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/query/finishProject", produces = "application/json; charset=utf-8")
    public GenericResult queryFinishProject(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        projectPublicPageVO = projectPublicService.queryFinishProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /**
     * 查看评价信息
     *
     * @param params
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/check/evaluateInfo", produces = "application/json; charset=utf-8")
    public GenericResult checkEvaluateInfo(@RequestBody Map<String, String> params) {
        String projectInviteId = params.get("projectInviteId");
        String projectId = params.get("projectId");
        EvaluateInfo evaluateInfo = evaluateInfoService.findByProjectInviteId(projectInviteId);
        if (StringUtils.isEmpty(evaluateInfo)) {
            return FailureResult.create("暂未进行评价！");
        }
        Complaint complaint = new Complaint();
        complaint.setProjectId(projectId);
        complaint = complaintService.queryComplaint(complaint);
        EvaluateInfoVO evaluateInfoVO = Convert.convertEvaluateInfoVO(evaluateInfo);
        //如果存在投诉信息，显示投诉信息
        if (complaint != null) {
            evaluateInfoVO.setComplaintContent(complaint.getComplaintContent());
        }
        return SuccessResult.create().setData(evaluateInfoVO);
    }


    /**
     *  机构端显示满足要求的项目信息
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/optional/project",produces = "application/json; charset=utf-8")
    public GenericResult  optionalProject(@RequestBody ProjectPublicPageVO projectPublicPageVO){
        projectPublicPageVO.setPer(10);
        projectPublicPageVO = projectPublicService.queryOptionalProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /*********************中介超市中选告知书*************************/


    /**
     * 中选通知书（弃用）
     *
     * @param params
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/advice/note", produces = "application/json; charset=utf-8")
    public GenericResult adviceNote(@RequestBody Map<String, String> params) {
        String projectId = params.get("projectId");
        BusinessNoticeDetailVO businessNoticeDetailVO = projectPublicService.projectNoticeDetail(projectId, StateEnum.CLOSE_PROJECT.getState());
        return SuccessResult.create().setData(businessNoticeDetailVO);
    }

    /**
     * 中选通知书下载
     *
     * @param
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @GetMapping(value = "/download/pdf")
    public GenericResult downloadPdf(String projectId,
                                     String projectInviteId,
                                     HttpServletRequest request,
                                     HttpServletResponse response) {
        // 判断是否进行评价
        EvaluateInfo evaluateInfo = evaluateInfoService.findByProjectInviteId(projectInviteId);
        if(evaluateInfo==null){
            return FailureResult.create("未进行评价，无法下载！");
        }
        BusinessNoticeDetailVO businessNoticeDetailVO = projectPublicService.projectNoticeDetail(projectId, StateEnum.CLOSE_PROJECT.getState());
        ImallDFUtil imallDFUtil = new ImallDFUtil();
        byte[] result = imallDFUtil.downloadPDF(businessNoticeDetailVO,response);
        return SuccessResult.create().setData(result);
    }



}
