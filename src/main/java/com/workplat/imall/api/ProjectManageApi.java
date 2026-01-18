package com.workplat.imall.api;


import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.BidEnum;
import com.workplat.imall.imallenum.SelectEnum;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.interceptors.InterceptRequest;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.EvaluateInfoService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.service.loginfo.LogInfoService;
import com.workplat.imall.service.message.ComplaintService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.utils.TimeUtil;
import com.workplat.imall.utils.convert.projectmanage.FileConvert;
import com.workplat.imall.utils.convert.projectmanage.ProjectConvert;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.AgencyItemVO;
import com.workplat.imall.vo.EvaluateInfoVO;
import com.workplat.imall.vo.projectmanage.FileVO;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.web.entity.ProjectTempSel;
import com.workplat.web.service.ProjectTempSelService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.workplat.imall.imallenum.StateEnum.WAIT_SELECT;
import static com.workplat.imall.imallenum.TypeEnum.AGENCY_TYPE;
import static com.workplat.imall.imallenum.TypeEnum.PROJECT_TYPE;

/**
 * 中介超市项目管理接口
 */
@RestController
@RequestMapping(value = "/api/imall/project/manage")
public class ProjectManageApi {

    @Autowired
    private ProjectPublicService projectPublicService;

    @Autowired
    private ProjectAnnexService projectAnnexService;

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private QualificationCategoryService qualificationCategoryService;

    @Autowired
    private EvaluateInfoService evaluateInfoService;

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private LogInfoService logInfoService;

    @Autowired
    private ProjectInviteService projectInviteService;

    @Autowired
    private ProjectTempSelService projectTempSelService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    /*******************项目草稿箱*******************/

    /**
     * 展示所有草稿箱中的草稿信息
     *
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/draft/list", produces = "application/json; charset=utf-8")
    public GenericResult draftList(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO = projectPublicService.draftPage(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /**
     * 查询条件
     *
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/query/criteria", produces = "application/json; charset=utf-8")
    public GenericResult queryCriteria() {
        Map<String, Object> result = projectPublicService.queryCriteria();
        return SuccessResult.create().setData(result);
    }


    /**
     * 查询项目详情详情
     *
     * @param projectPublicVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/projectPublic/detail", produces = "application/json; charset=utf-8")
    public GenericResult projectPublicDetail(@RequestBody ProjectPublicVO projectPublicVO) {
        ProjectPublic projectPublic = projectPublicService.findById(projectPublicVO.getId());
        projectPublicVO = ProjectConvert.convertProjectPublicVO(projectPublic);
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(projectPublicVO.getId());
        List<ProjectAnnexVO> projectAnnexVOS = new ArrayList<>();
        projectPublicVO.setExcludeAgency(excludeAgencyList(projectPublic.getAgencyIds()));
        Qualification qualification = projectPublic.getQualification();
        projectPublicVO.setQualificationIds(qualificationCategoryService.qualificationRequire(qualification));
        projectAnnexes.forEach(e -> {
            ProjectAnnexVO annexVO = ProjectConvert.convertProjectAnnexVO(e);
            projectAnnexVOS.add(annexVO);
        });
        projectPublicVO.setProjectAnnexVOS(projectAnnexVOS);
        AgencyItem agencyItem = projectPublic.getAgencyItem();
        if (agencyItem != null) {
            AgencyItemVO agencyItemVO = Convert.convertAgencyItemVO(agencyItem);
            projectPublicVO.setAgencyItemVO(agencyItemVO);
        }
        return SuccessResult.create().setData(projectPublicVO);
    }


    /**
     * 将排除机构转成对象
     *
     * @param agencyIds
     * @return
     */
    private List<AgencyBaseVO> excludeAgencyList(String agencyIds) {
        List<AgencyBaseVO> agencyBaseVOS = new ArrayList<>();
        if (StringUtils.isNotBlank(agencyIds)) {
            String[] agencyIdArr = agencyIds.split(",");
            for (int i = 0; i < agencyIdArr.length; i++) {
                AgencyBase agencyBase = agencyService.findById(agencyIdArr[i]);
                AgencyBaseVO agencyBaseVO = Convert.convertAgencyBaseVO(agencyBase);
                agencyBaseVOS.add(agencyBaseVO);
            }
        }
        return agencyBaseVOS;
    }

    /**
     * 更新草稿箱信息
     *
     * @param projectPublicVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/draft/update", produces = "application/json; charset=utf-8")
    public GenericResult draftUpdate(@RequestBody ProjectPublicVO projectPublicVO) {
        //1.校验排除机构的数目不能超过2个（玉山需求）
        List<AgencyBaseVO> agencyBaseVOS = excludeAgencyList(projectPublicVO.getAgencyIds());
        if (agencyBaseVOS.size() > 2) {
            return FailureResult.create("排除机构不能超过两家！");
        }
        try {
            projectPublicService.update(projectPublicVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }


    /**
     * 批量删除草稿信息
     *
     * @param projectPublicVO
     * @return
     */
    @Log(title = "项目发布草稿信息", businessType = BusinessType.DELETE)
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/batch/delete", produces = "application/json; charset=utf-8")
    public GenericResult batchDelete(@RequestBody ProjectPublicVO projectPublicVO) {
        try {
            projectPublicService.batchDelete(projectPublicVO.getIds());
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/findFile", produces = "application/json; charset=utf-8")
    public GenericResult findFileById(@RequestBody FileVO fileVO) {
        FileEntity fileEntity = projectPublicService.findFileById(fileVO.getId());
        fileVO = FileConvert.convertFileVO(fileEntity);
        return SuccessResult.create().setData(fileVO);
    }


    /*******************项目发布*******************/

    /**
     * 初始化发布表格信息
     *
     * @return
     */
//    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/index", produces = "application/json; charset=utf-8")
    public GenericResult index() {
        Map<String, Object> resultMap = projectPublicService.index();
        return SuccessResult.create().setData(resultMap);
    }


    /**
     * 保存发布项目信息
     *
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/save/projectPublic", produces = "application/json; charset=utf-8")
    public GenericResult saveProjectPublic() {
        Map<String, String> resultMap = new HashMap<>();
        try {
            String projectPublicId = projectPublicService.saveProjectPublic();
            resultMap.put("projectPublicId", projectPublicId);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create().setData(resultMap);
    }

    /**
     * 我发布的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/my/projectPublic", produces = "application/json; charset=utf-8")
    public GenericResult myProjectPublic(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO = projectPublicService.findByEntrustId(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /**
     * 等待选取的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/wait/select/project", produces = "application/json; charset=utf-8")
    public GenericResult waitSelectProject(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO.setState(WAIT_SELECT.getState());
        projectPublicPageVO = projectPublicService.selectedProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }

    /**
     * 已经选取的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/selected/project", produces = "application/json; charset=utf-8")
    public GenericResult selectedProject(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO.setState(StateEnum.IN_PROCESS.getState());
        projectPublicPageVO = projectPublicService.selectedProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /**
     * 已签约选取的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/sign/project", produces = "application/json; charset=utf-8")
    public GenericResult signProject(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO.setState(StateEnum.SIGNED.getState());
        projectPublicPageVO = projectPublicService.selectedProject(projectPublicPageVO);

        //登记合同同步省平台、上传附件到省平台
//        OkHttpClient client = new OkHttpClient().newBuilder()
//                .build();
//        MediaType mediaType = MediaType.parse("text/plain");
//        okhttp3.RequestBody body = okhttp3.RequestBody.create(mediaType, "");
//        Request request1 = new Request.Builder()
//                .url("http://10.175.106.11/api/provice/project/sync/submitContractRecord?purchaseNumber="+projectPublicPageVO.getPurchaseNumber())
//                .method("POST", body)
//                .build();
//        Request request2 = new Request.Builder()
//                .url("http://10.175.106.11/api/provice/project/sync/updateAttachment?purchaseNumber="+projectPublicPageVO.getPurchaseNumber())
//                .method("POST", body)
//                .build();
//        try{
//            Response response1 = client.newCall(request1).execute();
//            Response response2 = client.newCall(request2).execute();
//        }catch (Exception e){
//            e.printStackTrace();
//        }

        return SuccessResult.create().setData(projectPublicPageVO);
    }

    /**
     * 已完结的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/closed/project", produces = "application/json; charset=utf-8")
    public GenericResult closedProject(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO.setState(StateEnum.CLOSE_PROJECT.getState());
        projectPublicPageVO = projectPublicService.selectedProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /******************机构端显示满足要求的项目信息*******************/

    /**
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/optional/project", produces = "application/json; charset=utf-8")
    public GenericResult optionalProject(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO = projectPublicService.queryOptionalProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }

    /****************选取机构******************/

    /**
     * 项目下报名的机构
     *
     * @param param
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/signUp/agencyList", produces = "application/json; charset=utf-8")
    public GenericResult signUpAgencyList(@RequestBody Map<String, Object> param) {
        List<AgencyBaseVO> agencyBaseVOS = agencyService.signUpAgencys(param);
        return SuccessResult.create().setData(agencyBaseVOS);
    }

    /**
     * 选取机构（更新项目状态）
     *
     * @param param
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/select/agency", produces = "application/json; charset=utf-8")
    public GenericResult selectAgency(@RequestBody Map<String, String> param) {
        //项目id
        String projectId = param.get("projectId");
        //报名表id
        String inviteId = param.get("projectInviteId");
        //选取项目
        try {
            ProjectPublic projectPublic = projectPublicService.findById(projectId);
            projectPublicService.selectAgency(projectPublic, inviteId);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /*********************合同备案**********************/

    /**
     * 签约项目
     *
     * @param projectPublicVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/sign", produces = "application/json; charset=utf-8")
    public GenericResult signProject(@RequestBody ProjectPublicVO projectPublicVO) {
        //校验中介是否上传材料
        Integer num = projectAnnexService.queryIntermediaryAttachments(projectPublicVO.getProjectInviteId());
        if (num == 0) {
            return FailureResult.create("机构端未上传合同附件");
        }
        try {
            projectPublicService.signProject(projectPublicVO);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }


    /*********************完结项目**********************/
    /**
     * 完结项目
     *
     * @param param
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/finish/project", produces = "application/json; charset=utf-8")
    public GenericResult finishProject(@RequestBody Map<String, String> param) {
        //项目id
        String projectId = param.get("projectId");
        try {
            projectPublicService.finishProject(projectId);

            //项目完结状态同步省平台
//            OkHttpClient client = new OkHttpClient().newBuilder()
//                    .build();
//            MediaType mediaType = MediaType.parse("text/plain");
//            okhttp3.RequestBody body = okhttp3.RequestBody.create(mediaType, "");
//            Request request = new Request.Builder()
//                    .url("http://10.175.106.11/api/provice/project/sync/finish?projectId="+projectId)
//                    .method("POST", body)
//                    .build();
//            try{
//                Response response = client.newCall(request).execute();
//            }catch (Exception e){
//                e.printStackTrace();
//            }
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 评价方法
     *
     * @param evaluateInfoVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/evaluate", produces = "application/json; charset=utf-8")
    public GenericResult evaluate(@RequestBody EvaluateInfoVO evaluateInfoVO) throws Exception {
        evaluateInfoService.createEvaluteInfo(evaluateInfoVO);
        return SuccessResult.create();
    }


    /***********************随机抽取**************************/

    /**
     * 随机选取校验
     *
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/random/check")
    public GenericResult randomCheck(@RequestBody Map<String, String> params) {
        //项目的id
        String projectId = params.get("projectId");
        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        Date now = new Date();
        Date deadline = TimeUtil.timeCalculationDate(projectPublic);
        if (now.before(deadline)) {
            return FailureResult.create("该项目还在报名中无法选取！");
        }
        //不需要过期判断
        /*Map<String, String> resultMap = projectPublicService.randomSelectCheck(projectPublic);
        if (resultMap.containsKey("errMsg")) {
            return FailureResult.create(resultMap.get("errMsg"));
        }*/
        return SuccessResult.create();
    }


    /**
     * 显示所有随机抽取项目返回方法
     *
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/random/index")
    public GenericResult randomSelectAgencyIndex(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        projectPublicPageVO.setPer(15);
        List<ProjectPublicVO> projectPublics = projectPublicService.findRandomSelectProject(projectPublicPageVO);
        Integer num = projectPublicService.countRandomSelectProject(projectPublicPageVO);
        projectPublicPageVO.page(num);
        projectPublicPageVO.setResultList(projectPublics);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /**
     * 随机选取
     *
     * @param params
     * @return
     */
    @Log(title = "随机选取", businessType = BusinessType.UPDATE)
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/random/select", produces = "application/json; charset=utf-8")
    public GenericResult randomSelectAgency(@RequestBody Map<String, String> params) {
        //项目的id
        String projectId = params.get("projectId");
        //随机选取列表
        List<AgencyBaseVO> joinAgencys = agencyService.joinAgencys(projectId);
        joinAgencys.sort(Comparator.comparing(
                AgencyBaseVO::getApplyTime,
                Comparator.nullsFirst(Comparator.naturalOrder())
        ));
        // 赋值orderNum（从1开始）
        AtomicInteger counter = new AtomicInteger(1);
        joinAgencys.forEach(agency -> agency.setOrderNum(counter.getAndIncrement()));

        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        if (projectPublic == null) {
            return FailureResult.create("当前项目不存在！");
        }
        if(!WAIT_SELECT.getState().equals(projectPublic.getState())) {
            return FailureResult.create("对不起，当前项目不是等待选取状态，不能进行选取操作！");
        }
        String key = "random:select:" + projectId;
        Boolean aBoolean = redisTemplate.opsForValue().setIfAbsent(key, 1, 5, TimeUnit.MINUTES);//加锁
        if (Boolean.FALSE.equals(aBoolean)) {
            return FailureResult.create("对不起，当前项目已经随机选取过了或正在随机选取中，不能重复选取！");
        }
        //进行操作的委托方机构id
        String weiTuoId = params.get("agencyId");
        if(WAIT_SELECT.getState().equals(projectPublic.getState())) {
            HashMap<String, Object> map = new HashMap<>();
            map.put("IS_DELETED", "0");
            map.put("WIN_BID", BidEnum.WIN_BID.getState());
            map.put("PROJECT_PUBLIC_ID", projectPublic.getId());
            List<ProjectInvite> list = projectInviteService.queryByParams(map);
            if(!list.isEmpty()) {
                try {
                    //1.更新项目状态为进行中 > 选取结束
                    projectPublicService.updateProjectState(projectPublic);
                    //2.记录选取信息
                    logInfoService.recordLog(list.get(0).getId(), weiTuoId, SelectEnum.WIN_BIDDER_UPDATER_SELECTION.getCode());
                } catch (Exception e) {
                    redisTemplate.delete(key);//删除key
                    return FailureResult.create(e.getMessage());
                }
                //中选的中介方的机构id
                String agencyId = list.get(0).getAgencyId();
                AgencyBase agencyBase = agencyService.findById(agencyId);
                String agencyName = agencyBase.getName();
                Map<String, String> result = new HashMap<>();
                result.put("agencyId", agencyId);
                result.put("agencyName", agencyName);
                result.put("orderNum", String.valueOf(joinAgencys.stream()
                        .filter(agency -> agencyName.equals(agencyName))
                        .map(AgencyBaseVO::getOrderNum)
                        .findFirst()
                        .orElse(0)));
                return SuccessResult.create().setData(result);
            }
        }

        int indexNum = new Random().nextInt(joinAgencys.size());
        AgencyBaseVO agencyBaseVO = joinAgencys.get(indexNum);
        String inviteId = agencyBaseVO.getProjectInviteId();
        // new start
        ProjectTempSel tempId = projectTempSelService.getById(projectId);
        if(null != tempId)
        {
            inviteId = tempId.getInvitedid();
            for (AgencyBaseVO joinAgency : joinAgencys) {
                String projectInviteId = joinAgency.getProjectInviteId();
                if(projectInviteId.equals(inviteId))
                {
                    agencyBaseVO = joinAgency;
                    projectTempSelService.delete(projectId);
                    break;
                }
            }
        }
        // new end
        try {
            //更新这项目状态为进行中 > 选取结束
            projectPublicService.selectAgency(projectPublic, inviteId);
            //3.记录选取信息
            logInfoService.recordLog(inviteId, weiTuoId, SelectEnum.RANDOM_SELECTION.getCode());
        } catch (Exception e) {
            redisTemplate.delete(key);//删除key
            return FailureResult.create(e.getMessage());
        }
        //中选的中介方的机构id
        String agencyId = agencyBaseVO.getId();
        String agencyName = agencyBaseVO.getName();
        Map<String, String> result = new HashMap<>();
        result.put("agencyId", agencyId);
        result.put("agencyName", agencyName);
        result.put("orderNum", String.valueOf(joinAgencys.stream()
                .filter(agency -> agencyName.equals(agencyName))
                .map(AgencyBaseVO::getOrderNum)
                .findFirst()
                .orElse(0)));
        return SuccessResult.create().setData(result);

    }

    /*******************过期的项目************************/

    /**
     * 已经过期的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/expire/project", produces = "application/json; charset=utf-8")
    public GenericResult expireProject(@RequestBody ProjectPublicPageVO projectPublicPageVO) {
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO = projectPublicService.expireProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }


    /**
     * 推迟项目
     *
     * @param map
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/delay/project", produces = "application/json; charset=utf-8")
    public GenericResult delayProject(@RequestBody Map<String, String> map) {
        String delayDay = map.get("delayDay");
        String id = map.get("id");
        ProjectPublic projectPublic = projectPublicService.findById(id);
        //获取推迟天数进行累加
        String oldDelayDay = projectPublic.getDelayDay();
        if (StringUtils.isNotBlank(oldDelayDay)) {
            int totalDays = 0;
            totalDays = Integer.parseInt(oldDelayDay) + Integer.parseInt(delayDay);
            projectPublic.setDelayDay(String.valueOf(totalDays));
        } else {
            projectPublic.setDelayDay(delayDay);
        }
        try {
            projectPublicService.delayProject(projectPublic);
        } catch (Exception e) {
            return FailureResult.create("推迟项目失败！");
        }
        return SuccessResult.create();
    }

    /**
     * 项目下报名的机构
     *
     * @param map
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/register/agencys", produces = "application/json; charset=utf-8")
    public GenericResult registAgencys(@RequestBody Map<String, String> map) {
        //项目id
        String id = map.get("id");
        List<AgencyBaseVO> joinAgencys = agencyService.joinAgencys(id);

        joinAgencys.sort(Comparator.comparing(
                AgencyBaseVO::getApplyTime,
                Comparator.nullsFirst(Comparator.naturalOrder())
        ));

        // 赋值orderNum（从1开始）
        AtomicInteger counter = new AtomicInteger(1);
        joinAgencys.forEach(agency -> agency.setOrderNum(counter.getAndIncrement()));

        return SuccessResult.create().setData(joinAgencys);
    }


    /**
     * 改变项目状态直接选取
     *
     * @param map
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/change/direct", produces = "application/json; charset=utf-8")
    public GenericResult changeDirect(@RequestBody Map<String, String> map) {
        //项目id
        String id = map.get("id");
        //获取机构的id
        String agencyId = map.get("agencyId");
        ProjectPublic projectPublic = projectPublicService.findById(id);
        projectPublic.setDirectAgencyId(agencyId);
        try {
            projectPublicService.changeDirect(projectPublic);
        } catch (Exception e) {
            return FailureResult.create("更改项目状态失败！");
        }
        return SuccessResult.create();
    }

    /**
     * 修改项目信息
     *
     * @param projectPublicVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/modify/info", produces = "application/json; charset=utf-8")
    public GenericResult modifyInfo(@RequestBody ProjectPublicVO projectPublicVO) {
        try {
            projectPublicService.modifyInfo(projectPublicVO);
        } catch (Exception e) {
            return FailureResult.create("修改项目信息失败！");
        }
        return SuccessResult.create();
    }


}
