package com.workplat.imall.controller;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.security.LoginUser;
import com.ruoyi.framework.security.service.SysRegisterService;
import com.ruoyi.project.system.domain.SysUser;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.entity.GlobalDictionary;
import com.workplat.approval.file.service.FileEntityService;
import com.workplat.approval.imall.vo.UpdatePasswordVO;
import com.workplat.approval.manage.system.DictionaryService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Page;
import com.workplat.imall.dao.AgencyQualificationDao;
import com.workplat.imall.dao.PrincipalQualificationDao;
import com.workplat.imall.entity.*;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.service.*;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.utils.ExportUtils;
import com.workplat.imall.utils.JsonUtil;
import com.workplat.imall.utils.MD5Util;
import com.workplat.imall.utils.MessageUtil;
import com.workplat.imall.vo.manage.AuditAgencyBaseVO;
import com.workplat.imall.vo.manage.AuditAuthVO;
import com.workplat.imall.vo.manage.AuditQualityVO;
import com.workplat.imall.vo.manage.BaseInfoVO;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.project.PropertiesConstants;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.security.IPlatAuthenticateService;
import com.alibaba.fastjson2.JSONArray;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.joda.time.LocalDate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

import static com.ruoyi.common.utils.SecurityUtils.isAdmin;
import static com.ruoyi.common.utils.SecurityUtils.isAdminByRole;

/**
 * 机构审查页面
 */
@Controller
@RequestMapping(value = "/agency/audit")
public class AgencyAuditController extends BaseWebController {

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private AgencyReviewInfoService agencyReviewInfoService;

    @Autowired
    private BaseInfoDirectoryService baseInfoDirectoryService;
    @Autowired
    private AgencyQualificationDao agencyQualificationDao;

    @Autowired
    private FileEntityService fileEntityService;

    @Autowired
    private AgencyQualityAuditService agencyQualityAuditService;

    @Autowired
    private QualificationCategoryService qualificationCategoryService;
    @Autowired
    private MessageUtil messageUtil;

    @Autowired
    private AgencyQualificationService agencyQualificationService;

    @Autowired
    IPlatAuthenticateService authenticateService;

    @Resource
    private DictionaryService dictionaryService;

    /**
     * 中介超市账号
     */
    @Autowired
    private LoginInfoService loginInfoService;

    @Autowired
    private SysRegisterService sysRegisterService;

    @Autowired
    private PrincipalQualificationDao principalQualificationDao;

    //审核标识
    public static final String AUDIT_PASS = "1";
    public static final String FAIL_PASS = "2";

    //在tab切换时减少查询
    private AuditAgencyBaseVO auditAgencyBaseVO;


    private volatile Map<String, AuditAgencyBaseVO> auditAgencyBaseVOMap = new HashMap<>();

    @ResponseBody
    @RequestMapping(value = "/index")
    public GenericResult manage(Page page, HttpServletRequest request/*, Model model*/) throws ParseException {
        //  中介超市管理员重置密码
        Map<String, Object> resultMap = new LinkedHashMap<>();
//        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
//        String adminsStr = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        String curPage = request.getParameter("curPage");
        if (StringUtils.isNotBlank(curPage)) {
            page.setCurPage(Integer.valueOf(curPage));
        }
        String perPage = request.getParameter("perPage");
        if (StringUtils.isNotBlank(perPage)) {
            page.setPer(Integer.valueOf(perPage));
        } else {
            page.setPer(10);
        }

        Map<String, Object> params = new HashMap<>(16);
        params.put("deleted",false);
        String agencyName = request.getParameter("agencyName");
        if (StringUtils.isNotBlank(agencyName)) {
            params.put("like(name)", "%" + agencyName + "%");
        }
        String adopt = request.getParameter("adopt");
        if (StringUtils.isNotBlank(adopt)) {
            params.put("agencyReviewInfo.adopt", adopt);
        }
        String startTime = request.getParameter("startTime");
        if (StringUtils.isNotBlank(startTime)) {
            params.put(">=(agencyReviewInfo.auditTime)", dateTimeFormat.parse(startTime + " 00:00:00"));
        }
        String endTime = request.getParameter("endTime");
        if (StringUtils.isNotBlank(endTime)) {
            params.put("<=(agencyReviewInfo.auditTime)", dateTimeFormat.parse(endTime + " 23:59:59"));
        }
        String operator = request.getParameter("operator");
        if (StringUtils.isNotBlank(operator)) {
            params.put("like(agencyReviewInfo.personName)", "%" + operator + "%");
        }
        SysUser user = SecurityUtils.getLoginUser().getUser();
        String agencyId = user.getAgencyId();
        /*if(!isAdmin(user.getUserId())) {
            params.put("deptInCharge", agencyId);
        }*/
        String sql = "select a.agencyBase.id from AgencyQualification a where a.deleted=0 ";
        StringBuffer sb = new StringBuffer();
        String zzSwitch = request.getParameter("zzSwitch");
        String qualityName = request.getParameter("qualityName");
        String qualityAdopt = request.getParameter("qualityAdopt");
        String qualityType = request.getParameter("qualityType");
        if (StringUtils.isNotBlank(qualityName) || StringUtils.isNotBlank(qualityAdopt) || StringUtils.isNotBlank(zzSwitch) || StringUtils.isNotBlank(qualityType)) {
            if(StringUtils.isNotBlank(qualityAdopt)){
                if(StringUtils.isBlank(sb.toString()))
                {
                    sb.append(sql);
                }
                sb.append("and a.agencyQualityAudit.adopt='").append(qualityAdopt).append("' ");
            }
            if(StringUtils.isNotBlank(zzSwitch)){
                if("true".equals(zzSwitch))
                {
                    if(StringUtils.isBlank(sb.toString()))
                    {
                        sb.append(sql);
                    }
                    sb.append("and to_date(nvl(substr(a.validityEndTime, 1, 10), '2999-12-31'), 'yyyy-MM-dd') < sysdate ");
                }
            }
            if(StringUtils.isNotBlank(qualityType)){
                if(StringUtils.isBlank(sb.toString()))
                {
                    sb.append(sql);
                }
                sb.append("and a.parentQualification.levelCode='").append(qualityType).append("' ");
            }

        }



//        sb.append("and EXISTS(select 1 from IMALL_PRINCIPAL_QUALIFICATION b where ")
//                .append(" b.ISDELETE=0 and b.id = a.parentQualification.id and b.principal_id = '" + agencyId + "' ) ");
        if(!isAdmin(user.getUserId())) {
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("ISDELETE", "0");
            queryParams.put("principal_id", agencyId);
            List<PrincipalQualification> principalQualificationList = principalQualificationDao.queryForList(queryParams);
            if(principalQualificationList != null && !principalQualificationList.isEmpty()) {
                List<String> qualiIds = principalQualificationList.stream().map(PrincipalQualification::getServiceTypeId).collect(Collectors.toList());
                if(StringUtils.isBlank(sb.toString()))
                {
                    sb.append(sql);
                }
                sb.append("and a.parentQualification in ('" + String.join("','", qualiIds) + "')");
            }
        }


        boolean isAdmin = isAdminByRole(user.getRoles());
        resultMap.put("isAdmin", isAdmin);
        //当前登录人所属部门的code 用于过滤不属于这个部门审核的机构
        /*if (!isAdmin) {
            *//*model.addAttribute("isAdmin", false);
            String bureauCode = getSessionModel().getBureauCode();
            List<String> agencyIds = agencyQualificationService.findAgencyIdByBureauCode(bureauCode);*//*
            //先查询所有
            List<String> agencyIds = agencyQualificationService.findAllAgencyId();
            if (!CollectionUtils.isEmpty(agencyIds)) {
                if(StringUtils.isBlank(sb.toString()))
                {
                    sb.append(sql);
                }
                *//*sb.append("and EXISTS(select 1 from Qualification b where b.deptId = '").append(bureauCode)
                        .append("' and b.deleted=0 and b.id = a.parentQualification.id) ");*//*
                sb.append("and EXISTS(select 1 from Qualification b where ")
                        .append(" b.deleted=0 and b.id = a.parentQualification.id) ");
            }
        }*/
        if(StringUtils.isNotBlank(sb.toString()))
        {
            params.put("sqlstring", " id in ("+sb.toString()+")");
        }
//        params.put("sort(create_date)","desc");
        Page<AgencyBase> result = agencyService.findPageInfo(page, params);
        result.getResultList().forEach(agencyBase -> {
            agencyBase.getQualificationList().forEach(qualification -> {
                qualification.setAgencyBase(null);
            });
            agencyBase.getAuthorizedPersonnels().forEach(authorizedPersonnel -> {
                authorizedPersonnel.setAgencyBase(null);
            });
            agencyBase.getTechnicianPersonnels().forEach(technicianPersonnel -> {
                technicianPersonnel.setAgencyBase(null);
            });
        });
//        model.addAttribute("page", result);
//        return "imall/audit/agency_audit";
        resultMap.put("page", result);
        return SuccessResult.create().setData(resultMap);
    }



    /**
     * 机构审核通过
     *
     * @param auditId
     * @return
     */
    @RequestMapping(value = "/approval", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult approval(@RequestParam(value = "auditId") String auditId) {
        String userId = SecurityUtils.getUserId().toString();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyReviewInfo agencyReviewInfo = agencyReviewInfoService.findById(auditId);
        agencyReviewInfo.setPersonId(SecurityUtils.getUserId().toString());
        agencyReviewInfo.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        agencyReviewInfoService.approval(agencyReviewInfo);
        messageUtil.agencyApprovalMessage(auditAgencyBaseVO);
        return SuccessResult.create();
    }


    /**
     * 重置机构密码
     *
     * @param
     * @return
     */
    @Log(title = "重置机构密码", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/reset/password")
    @ResponseBody
    public GenericResult resetPassword(@RequestBody UpdatePasswordVO updatePasswordVO) {
        updatePasswordVO.setPassword("111111");
        return setPassword(updatePasswordVO);
    }

    /**
     * 重置机构密码
     *
     * @param
     * @return
     */
    @Log(title = "修改机构密码", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/set/password")
    @ResponseBody
    public GenericResult setPassword(@RequestBody UpdatePasswordVO updatePasswordVO) {
        LoginInfo loginInfo = loginInfoService.findByRelationId(updatePasswordVO.getAgencyId());
        if (loginInfo == null) {
            return FailureResult.create("未找到该用户。");
        } else {
            String encodedPassword = MD5Util.MD5Encode(updatePasswordVO.getPassword());
            loginInfo.setPassword(encodedPassword);
            loginInfoService.update(loginInfo);
            //更新user表
            sysRegisterService.updateAgencyUser(updatePasswordVO.getAgencyId(), updatePasswordVO.getPassword());
            return SuccessResult.create();
        }
    }


    /**
     * 机构审核不通过弹窗
     *
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/failed/win")
    public String failed(Page page, HttpServletRequest request, Model model) {
        String auditId = request.getParameter("auditId");
        model.addAttribute("auditId", auditId);
        return "imall/audit/fail_reason";
    }


    /**
     * 机构审核不通过
     *
     * @param auditId
     * @return
     */
    @Log(title = "机构审核不通过", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/failed/reason", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult failedReason(@RequestParam(value = "auditId") String auditId,
                                      @RequestParam(value = "failReason") String failReason) {
        AgencyReviewInfo agencyReviewInfo = agencyReviewInfoService.findById(auditId);
        agencyReviewInfo.setPersonId(SecurityUtils.getUserId().toString());
        agencyReviewInfo.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        agencyReviewInfo.setReason(failReason);
        agencyReviewInfoService.failed(agencyReviewInfo);
//        messageUtil.agencyFailMessage(auditAgencyBaseVO, failReason);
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
                                         @RequestParam(value = "qualificationName") String qualificationName) {
        String userId = SecurityUtils.getUserId().toString();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        agencyQualityAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        agencyQualityAudit.setPersonId(SecurityUtils.getUserId().toString());
        agencyQualityAuditService.approval(agencyQualityAudit);
        messageUtil.qualificationApprovalMessage(auditAgencyBaseVO, qualificationName);
        return SuccessResult.create();
    }


    /**
     * 资质不通过原因窗口
     *
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/qual/failed/win")
    public String qualFailed(Page page, HttpServletRequest request, Model model) {
        String auditId = request.getParameter("auditId");
        String qualificationName = request.getParameter("qualificationName");
        model.addAttribute("auditId", auditId);
        model.addAttribute("qualificationName", qualificationName);
        return "imall/audit/qual_fail_reason";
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
                                          @RequestParam(value = "qualificationName") String qualificationName) {
        String userId = SecurityUtils.getUserId().toString();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        agencyQualityAudit.setPersonId(SecurityUtils.getUserId().toString());
        agencyQualityAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
        agencyQualityAudit.setReason(failReason);
        agencyQualityAuditService.failed(agencyQualityAudit);
        messageUtil.qualificationFailMessage(auditAgencyBaseVO, qualificationName, failReason);
        return SuccessResult.create();
    }

    /**
     * 材料预览
     *
     * @param id
     * @param model
     * @return
     */
    @RequestMapping(value = "/material/preview/{id}")
    @ResponseBody
    public GenericResult materialPreview(@PathVariable String id, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        BaseInfoDirectory baseInfoDirectory = baseInfoDirectoryService.findById(id);
        resultMap.put("baseInfoDirectory", baseInfoDirectory);
        return SuccessResult.create().setData(resultMap);
//        model.addAttribute("baseInfoDirectory", baseInfoDirectory);
//        return "imall/audit/audit_annex_list";
    }

    /**
     * 图片打印
     *
     * @param fileIds
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping("/image/print")
    public GenericResult toImgPrint(String fileIds, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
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
        resultMap.put("list", fileidList);
        return SuccessResult.create().setData(resultMap);
//        return "imall/audit/audit_image_print";
    }


    /**
     * 判断该机构下所有的资质是否通过审核
     *
     * @param id
     * @return
     */
    @RequestMapping(value = "/judge/qualifications/pass", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult judgeQualPass(@RequestParam(value = "id") String id) {
        String auditStatus = AuditEnum.WAIT_AUDIT.getState();
        AgencyBase agencyBase = agencyService.findById(id);
        List<AgencyQualification> agencyQualifications = agencyBase.getQualificationList();
        //进行校验如果机构下存在没通过的资质那机构只能驳回
        List<AgencyQualification> failAgencyQualifications = agencyQualifications.stream().filter(e -> AuditEnum.AUDIT_FAIL.getState().equals(e.getAgencyQualityAudit().getAdopt())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(failAgencyQualifications)) {
            auditStatus = AuditEnum.AUDIT_FAIL.getState();
        }
        //进行机构下的资质全部为通过,可以审核通过机构
        Boolean exist = agencyQualifications.stream().anyMatch(e -> AuditEnum.AUDIT_FAIL.getState().equals(e.getAgencyQualityAudit().getAdopt()) || AuditEnum.WAIT_AUDIT.getState().equals(e.getAgencyQualityAudit().getAdopt()));
        if (!exist) {
            auditStatus = AuditEnum.AUDIT_PASS.getState();
        }
        return SuccessResult.create().setData(auditStatus);
    }


    /**
     * 判断登录人是否有资质的操作权限
     *
     * @param id
     * @param deptId
     * @return
     */
    @RequestMapping(value = "/qualifications/operation/auth", produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult operationAuth(@RequestParam(value = "id") String id,
                                       @RequestParam(value = "deptId") String deptId) {
        Map<String, Object> params = new HashMap<>(16);
        params.put("id", id);
        params.put("deptId", deptId);
        //如果查询到资质对应的部门消息不为0说明有操作资质的权限
        Integer num = agencyService.queryOperationAuth(params);
        if (num != 0) {
            return SuccessResult.create();
        } else {
            return FailureResult.create("没有操作权限");
        }

    }

    /**
     * tab首页
     *
     * @param request
//     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/detail/index")
    public GenericResult agencyDetailIndex(HttpServletRequest request /*,Model model*/) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String id = request.getParameter("id");
        AgencyBase agencyBase = agencyService.findById(id);
        AuditAgencyBaseVO auditAgencyBaseVO = convertToVO(agencyBase);
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
//        String userId = SecurityUtils.getUserId().toString();
//        synchronized (this) {
//            auditAgencyBaseVOMap.put(userId, auditAgencyBaseVO);
//        }
        resultMap.put("id", id);
        resultMap.put("agencyBase", auditAgencyBaseVO);
        resultMap.put("bureauDeptId", loginUser.getBureauCode());//deptId改为bureauCode

        resultMap.put("isAdmin", isAdminByRole(user.getRoles()));
        /*model.addAttribute("id", id);
        model.addAttribute("agencyBase", auditAgencyBaseVOMap.get(userId));
        model.addAttribute("deptId", getSessionModel().getBureauCode());
        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        String adminsStr = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        if (StringUtils.isNotBlank(adminsStr) && adminsStr.contains(sessionModel.getId())) {
            model.addAttribute("isAdmin", true);
        } else {
            model.addAttribute("isAdmin", false);
        }*/

        String sysLocation = CacheProperties.propertiesMap.get("SYSTEM.RUNTIME.LOCATION");
        if (StringUtils.isNotBlank(sysLocation)) {
            resultMap.put("sysLocation", sysLocation);
//            model.addAttribute("sysLocation", sysLocation);
        }
        return SuccessResult.create().setData(resultMap);
//        return "imall/audit/agency_detail_index";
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
    public GenericResult agencyDetail(HttpServletRequest request, Model model) {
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

//        String id = SecurityUtils.getUserId().toString();
//        auditAgencyBaseVO = auditAgencyBaseVOMap.get(id);

        /*String departmentOfLogin = getSessionModel().getBureauCode();
        model.addAttribute("agencyBase", auditAgencyBaseVO);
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
    public GenericResult qualificationDetail(HttpServletRequest request, Model model) {
//        String userId = SecurityUtils.getUserId().toString();
//        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        //需要更新数据状态
        /*String id = request.getParameter("id");
        if (StringUtils.isNotBlank(id)) {
            AgencyBase agencyBase = agencyService.findById(id);
            auditAgencyBaseVO = convertToVO(agencyBase);
        }*/
        Map<String, Object> resultMap = new LinkedHashMap<>();
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        String agencyId = loginUser.getUser().getAgencyId();
        AgencyBase agencyBase = agencyService.findById(agencyId);
        AuditAgencyBaseVO auditAgencyBaseVO = convertToVO(agencyBase);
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
    @ResponseBody
    @RequestMapping(value = "/authPer/detail")
    public GenericResult authPerDetail(HttpServletRequest request, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        String agencyId = loginUser.getUser().getAgencyId();
        AgencyBase agencyBase = agencyService.findById(agencyId);
        AuditAgencyBaseVO auditAgencyBaseVO = convertToVO(agencyBase);
        resultMap.put("agencyBase", auditAgencyBaseVO);
        return SuccessResult.create().setData(resultMap);
        /*String userId = SecurityUtils.getUserId().toString();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        model.addAttribute("agencyBase", auditAgencyBaseVO);
        return "imall/audit/audit_auth_detail";*/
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
     * 子资质查询
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/child/qualification")
    public GenericResult subQualification(HttpServletRequest request, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String childQualification = request.getParameter("childQualification");
        resultMap.put("childQualification", childQualification);
        return SuccessResult.create().setData(resultMap);
//        model.addAttribute("childQualification", childQualification);
//        return "imall/audit/sub_qualification";
    }

    /**
     * 子资质查询
     *
     * @return
     */
    @RequestMapping(value = "/child/qualification1")
    public String subQualification1(HttpServletRequest request, Model model) {
        String childQualification = request.getParameter("childQualification");
        AgencyQualification load = agencyQualificationDao.findLoad(childQualification);
        List<Qualification> qualificationList = qualificationCategoryService.findListByLevelCode(load.getParentQualification().getLevelCode());
        JSONArray array = JsonUtil.qualificationToJson(qualificationList,request);
        String result = array.toString();
        StringBuilder sb = new StringBuilder();
        String substring = result.substring(1, result.length() - 1);
        model.addAttribute("childQualification",substring);
        return "imall/audit/sub_qualification_1";
    }

    /**
     * 修改子资质
     *
     * @return
     */
    @RequestMapping(value = "/child/qualification11")
    @ResponseBody
    public GenericResult subQualification11(String childQualification,String a,HttpServletRequest request, Model model) {
        AgencyQualification load = agencyQualificationDao.findLoad(childQualification);
        String substring = a.substring(1, a.length() - 1);
        load.setChildQualification(substring);
        agencyQualificationService.update(load);
        return SuccessResult.create();
    }
    /**
     * 查看审核具体信息
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/detail")
    @ResponseBody
    public GenericResult auditDetail(HttpServletRequest request, Model model) {
        /*String userId = SecurityUtils.getUserId().toString();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        model.addAttribute("agencyBase", auditAgencyBaseVO);
        return "imall/audit/audit_detail";*/

        Long userId = SecurityUtils.getLoginUser().getUser().getUserId();
        auditAgencyBaseVO = auditAgencyBaseVOMap.get(userId);
        Map<String, Object> resultMap = new LinkedHashMap<>();
        /*LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        String agencyId = loginUser.getUser().getAgencyId();
        AgencyBase agencyBase = agencyService.findById(agencyId);
        AuditAgencyBaseVO auditAgencyBaseVO = convertToVO(agencyBase);*/
        resultMap.put("agencyBase", auditAgencyBaseVO);
        return SuccessResult.create().setData(resultMap);
    }


    /**
     * 查看资质审核具体信息
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/qualityAuditDetail")
    public String qualityAuditDetail(HttpServletRequest request, Model model) {
        String auditId = request.getParameter("auditId");
        AgencyQualityAudit agencyQualityAudit = agencyQualityAuditService.findById(auditId);
        model.addAttribute("agencyQualityAudit", agencyQualityAudit);
        return "imall/audit/quality_audit_detail";
    }

    /**
     * 导出通过审核的机构信息
     */
    @RequestMapping("/export/excel")
    public void exportExcel(HttpServletRequest request, HttpServletResponse response) throws ParseException {
        LocalDate localDate = new LocalDate();
        int currentYear = localDate.getYear();
        int currentMouth = localDate.getMonthOfYear();
        String title = "太仓市涉审中介服务机构名录（部分）截至" + currentYear + "年" + currentMouth + "月底";
        String[] rowsName = {"序号", "资质部门名称", "机构名称", "机构地址", "联系人", "联系电话", "资质名称", "资质等级", "资质有效日期"};
        Map<String, Object> params = new HashMap<>(16);
        String agencyName = request.getParameter("agencyName");
        if (StringUtils.isNotBlank(agencyName)) {
            params.put("like(agencyBase.name)", "%" + agencyName + "%");
        }
        String adopt = request.getParameter("adopt");
        if (StringUtils.isNotBlank(adopt)) {
            params.put("agencyBase.agencyReviewInfo.adopt", adopt);
        }
        String startTime = request.getParameter("startTime");
        if (StringUtils.isNotBlank(startTime)) {
            params.put(">=(agencyBase.agencyReviewInfo.auditTime)", dateTimeFormat.parse(startTime + " 00:00:00"));
        }
        String endTime = request.getParameter("endTime");
        if (StringUtils.isNotBlank(endTime)) {
            params.put("<=(agencyBase.agencyReviewInfo.auditTime)", dateTimeFormat.parse(endTime + " 23:59:59"));
        }
        String operator = request.getParameter("operator");
        if (StringUtils.isNotBlank(operator)) {
            params.put("like(agencyBase.agencyReviewInfo.personName)", "%" + operator + "%");
        }
        params.put("agencyBase.deleted", false);
        params.put("deleted", false);
        List<AgencyQualification> agencyQualifications = agencyQualificationService.queryForParams(params);
        ExportUtils.ExportAgencyExecl(response, title, rowsName, agencyQualifications);
    }

    /**
     * 导入中介机构
     *
     * @param file
     * @return
     * @throws Exception
     */
    @RequestMapping("/import")
    @ResponseBody
    public GenericResult importData(@RequestParam MultipartFile file) throws Exception {

        try {
            String fileName = file.getOriginalFilename();
            String extString = fileName.substring(fileName.lastIndexOf("."));
            InputStream inputStream = file.getInputStream();
            Workbook workbook = null;
            Sheet sheet = null;
            //解析.xls .xlsx文件
            if (".xls".equals(extString)) {
                workbook = new HSSFWorkbook(inputStream);
                sheet = workbook.getSheetAt(0);
            } else if (".xlsx".equals(extString)) {
                workbook = new XSSFWorkbook(inputStream);
                sheet = workbook.getSheetAt(0);
            } else {
                return FailureResult.create("请上传Excel格式文件");
            }

            int colNum = sheet.getRow(0).getPhysicalNumberOfCells();
            /*if (colNum != 27) {
                return FailureResult.create("表格列数错误");
            }*/
            int rowNum = sheet.getPhysicalNumberOfRows(); //行数
            List<AgencyBase> agencyBaseList = new ArrayList<>();
            //币种map
            GlobalDictionary establishCurrency = dictionaryService.findDict("bfa800670000000018611c440000004c");
            Map<String, Object> currencyMap = new HashMap<>();
            establishCurrency.getSubDicts().forEach(obj -> currencyMap.put(obj.getDictName(), obj.getDictCode()));
            // 第二行开始循环读取
            for (int i = 1; i < rowNum; i++) {
                // 读取每一行的单元格
                Cell cell0 = sheet.getRow(i).getCell(0);
                String agencyType = ""; // 机构单位
                if (cell0 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(0).setCellType(CellType.STRING);
                    agencyType = sheet.getRow(i).getCell(0).getStringCellValue();
                }

                Cell cell1 = sheet.getRow(i).getCell(1);
                String name = ""; // 项目名称
                if (cell1 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(1).setCellType(CellType.STRING);
                    name = sheet.getRow(i).getCell(1).getStringCellValue();
                }

                Cell cell2 = sheet.getRow(i).getCell(2);
                String webSite = ""; // 网址
                if (cell2 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(2).setCellType(CellType.STRING);
                    webSite = sheet.getRow(i).getCell(2).getStringCellValue();
                }

                Cell cell3 = sheet.getRow(i).getCell(3);
                String shxydm = ""; // 社会信用代码
                if (cell3 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(3).setCellType(CellType.STRING);
                    shxydm = sheet.getRow(i).getCell(3).getStringCellValue();
                }

                Cell cell4 = sheet.getRow(i).getCell(4);
                String faren = ""; // 法人代表
                if (cell4 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(4).setCellType(CellType.STRING);
                    faren = sheet.getRow(i).getCell(4).getStringCellValue();
                }

                Cell cell5 = sheet.getRow(i).getCell(5);
                String currency = ""; // 资本币种
                if (cell5 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(5).setCellType(CellType.STRING);
                    currency = sheet.getRow(i).getCell(5).getStringCellValue();
                }

                Cell cell6 = sheet.getRow(i).getCell(6);
                String validityDate = ""; // 经营有效期
                if (cell6 != null) {
                    if (sheet.getRow(i).getCell(6).getCellTypeEnum() == CellType.NUMERIC) {
                        if (DateUtil.isCellDateFormatted(sheet.getRow(i).getCell(6))) {
                            validityDate = DateFormatUtils.format(sheet.getRow(i).getCell(6).getDateCellValue(), "yyyy-MM-dd");
                        } else {
                            NumberFormat nf = NumberFormat.getInstance();
                            validityDate = String.valueOf(nf.format(sheet.getRow(i).getCell(6).getNumericCellValue())).replace(",", "");
                        }
                    } else if (sheet.getRow(i).getCell(6).getCellTypeEnum() == CellType.STRING) {
                        validityDate = String.valueOf(sheet.getRow(i).getCell(6).getStringCellValue());
                    }
                }

                Cell cell7 = sheet.getRow(i).getCell(7);
                String validityEndDate = ""; // 经营有效期
                if (cell7 != null) {
                    if (sheet.getRow(i).getCell(7).getCellTypeEnum() == CellType.NUMERIC) {
                        if (DateUtil.isCellDateFormatted(sheet.getRow(i).getCell(7))) {
                            validityEndDate = DateFormatUtils.format(sheet.getRow(i).getCell(7).getDateCellValue(), "yyyy-MM-dd");
                        } else {
                            NumberFormat nf = NumberFormat.getInstance();
                            validityEndDate = String.valueOf(nf.format(sheet.getRow(i).getCell(7).getNumericCellValue())).replace(",", "");
                        }
                    } else if (sheet.getRow(i).getCell(7).getCellTypeEnum() == CellType.STRING) {
                        validityEndDate = String.valueOf(sheet.getRow(i).getCell(7).getStringCellValue());
                    }
                }

                Cell cell8 = sheet.getRow(i).getCell(8);
                String companyProfile = ""; // 企业介绍
                if (cell8 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(8).setCellType(CellType.STRING);
                    companyProfile = sheet.getRow(i).getCell(8).getStringCellValue();
                }

                Cell cell9 = sheet.getRow(i).getCell(9);
                String businessScope = ""; // 经营范围
                if (cell9 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(9).setCellType(CellType.STRING);
                    businessScope = sheet.getRow(i).getCell(9).getStringCellValue();
                }

                Cell cell10 = sheet.getRow(i).getCell(10);
                String registerRegion = ""; // 注册地行政区划
                if (cell10 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(10).setCellType(CellType.STRING);
                    registerRegion = sheet.getRow(i).getCell(10).getStringCellValue();
                }

                Cell cell11 = sheet.getRow(i).getCell(11);
                String registerEmail = ""; // 注册地邮件
                if (cell11 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(11).setCellType(CellType.STRING);
                    registerEmail = sheet.getRow(i).getCell(11).getStringCellValue();
                }

                Cell cell12 = sheet.getRow(i).getCell(12);
                String registerAddr = ""; // 注册地址
                if (cell12 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(12).setCellType(CellType.STRING);
                    registerAddr = sheet.getRow(i).getCell(12).getStringCellValue();
                }

                Cell cell13 = sheet.getRow(i).getCell(13);
                String registerDeptArea = ""; // 登记部门行政区划
                if (cell13 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(13).setCellType(CellType.STRING);
                    registerDeptArea = sheet.getRow(i).getCell(13).getStringCellValue();
                }

                Cell cell14 = sheet.getRow(i).getCell(14);
                String registerDept = ""; // 登记部门
                if (cell14 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(14).setCellType(CellType.STRING);
                    registerDept = sheet.getRow(i).getCell(14).getStringCellValue();
                }

                Cell cell15 = sheet.getRow(i).getCell(15);
                String officeRegionArea = ""; // 办公地行政区划
                if (cell15 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(15).setCellType(CellType.STRING);
                    officeRegionArea = sheet.getRow(i).getCell(15).getStringCellValue();
                }


                Cell cell16 = sheet.getRow(i).getCell(16);
                String officeEmail = ""; // 办公地邮编
                if (cell16 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(16).setCellType(CellType.STRING);
                    officeEmail = sheet.getRow(i).getCell(16).getStringCellValue();
                }

                Cell cell17 = sheet.getRow(i).getCell(17);
                String regCapital = ""; // 注册资本(万元)
                if (cell17 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(17).setCellType(CellType.STRING);
                    regCapital = sheet.getRow(i).getCell(17).getStringCellValue();
                }

                Cell cell18 = sheet.getRow(i).getCell(18);
                String bgAddr = ""; // 办公地址
                if (cell18 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(18).setCellType(CellType.STRING);
                    bgAddr = sheet.getRow(i).getCell(18).getStringCellValue();
                }

                Cell cell19 = sheet.getRow(i).getCell(19);
                String linkManName = ""; // 联系人
                if (cell19 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(19).setCellType(CellType.STRING);
                    linkManName = sheet.getRow(i).getCell(19).getStringCellValue();
                }

                Cell cell20 = sheet.getRow(i).getCell(20);
                String linkManPhone = ""; // 联系电话
                if (cell20 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(20).setCellType(CellType.STRING);
                    linkManPhone = sheet.getRow(i).getCell(20).getStringCellValue();
                }

                Cell cell21 = sheet.getRow(i).getCell(21);
                String fixedTelephone = ""; // 固定电话
                if (cell21 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(21).setCellType(CellType.STRING);
                    fixedTelephone = sheet.getRow(i).getCell(21).getStringCellValue();
                }

                Cell cell22 = sheet.getRow(i).getCell(22);
                String fax = ""; // 传真
                if (cell22 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(22).setCellType(CellType.STRING);
                    fax = sheet.getRow(i).getCell(22).getStringCellValue();
                }

                Cell cell23 = sheet.getRow(i).getCell(23);
                String linkManEmail = ""; // 联系邮箱
                if (cell23 != null) {
                    //cell转换成string type
                    sheet.getRow(i).getCell(23).setCellType(CellType.STRING);
                    linkManEmail = sheet.getRow(i).getCell(23).getStringCellValue();
                }

                AgencyBase agencyBase = new AgencyBase();
                agencyBase.setAgencyType(agencyType);
                agencyBase.setName(name);
                agencyBase.setOrganizationCode("1");
                agencyBase.setWebSite(webSite);
                agencyBase.setShxydm(shxydm);
                agencyBase.setFaren(faren);
                //币种
                agencyBase.setCurrency(Optional.ofNullable(currencyMap.get(currency)).orElse("1").toString());
                agencyBase.setValidityDate(validityDate);
                agencyBase.setValidityEndDate(validityEndDate);
                agencyBase.setCompletion(companyProfile);
                agencyBase.setBusinessScope(businessScope);
                agencyBase.setRegisterRegion(registerRegion);
                agencyBase.setRegisterEmail(registerEmail);
                agencyBase.setRegisterAddr(registerAddr);
                agencyBase.setRegisterDept(registerDept);
                agencyBase.setRegisterDeptArea(registerDeptArea);
                agencyBase.setOfficeEmail(officeEmail);
                agencyBase.setOfficeRegionArea(officeRegionArea);
                agencyBase.setRegCapital(regCapital);
                agencyBase.setBgAddr(bgAddr);
                agencyBase.setLinkManPhone(linkManPhone);
                agencyBase.setLinkManEmail(linkManEmail);
                agencyBase.setLinkManName(linkManName);
                agencyBase.setFax(fax);
                agencyBase.setFixedTelephone(fixedTelephone);
                agencyBaseList.add(agencyBase);
            }
            List<AgencyBase> allList = agencyService.findAllList();
            List<String> Shxydm = new ArrayList<>();
            allList.forEach(obj -> Shxydm.add(obj.getShxydm()));

            List<AgencyBase> collect = agencyBaseList.stream().filter(o -> !Shxydm.contains(o.getShxydm())).collect(Collectors.toList());
            for (AgencyBase agencyBase : collect) {
                agencyService.saveAgencyInfo(agencyBase);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return FailureResult.create("导入失败");
        }
        return SuccessResult.create();
    }
}
