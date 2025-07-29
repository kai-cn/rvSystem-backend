package com.workplat.imall.service.projectmanage.impl;

import com.google.common.collect.Maps;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.cache.CacheProperties;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.dao.projectmanage.ProjectPublicDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.EvaluateInfo;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.imallenum.BidEnum;
import com.workplat.imall.imallenum.SelectEnum;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.EvaluateInfoService;
import com.workplat.imall.service.IntermediaryService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.service.loginfo.LogInfoService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicAuditService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.utils.FileUtil;
import com.workplat.imall.utils.MessageUtil;
import com.workplat.imall.utils.TimeUtil;
import com.workplat.imall.utils.convert.projectmanage.ProjectConvert;
import com.workplat.imall.vo.AgencyItemVO;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import com.workplat.imall.vo.register.PushRegisterVO;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.sms.SendMessageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ProjectPublicServiceImpl implements ProjectPublicService {

    SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    private IntermediaryService intermediaryService;
    @Autowired
    private ProjectPublicDao projectPublicDao;
    @Autowired
    private AgencyRegisterService agencyRegisterService;
    @Autowired
    private QualificationCategoryService qualificationCategoryService;
    @Autowired
    private ProjectPublicAuditService projectPublicAuditService;
    @Autowired
    private FileUtil fileUtil;
    @Autowired
    private ProjectAnnexService projectAnnexService;
    @Autowired
    private ProjectInviteService projectInviteService;
    @Autowired
    private SendMessageUtil sendMessageUtil;

    @Autowired
    private MessageUtil messageUtil;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private LogInfoService logInfoService;
    @Autowired
    private EvaluateInfoService evaluateInfoService;

    @Override
    public List<ProjectPublic> findByPurchaseNumber(String purchaseNumber){
        Map<String,Object> map = new HashMap<>();
        map.put("purchase_number",purchaseNumber);
        map.put("is_deleted",false);
        return projectPublicDao.queryForList(map);
    }

    @Override
    public List<ProjectPublic> findBySelectionMode(String selectionMode){
        Map<String,Object> map = new HashMap<>();
        map.put("selection_mode",selectionMode);
        map.put("is_deleted",false);
        return projectPublicDao.queryForList(map);
    }

    /**
     * 初始化发布表信息
     * @return
     */
    @Override
    public Map<String, Object> index() {
        Map<String,Object> result = Maps.newLinkedHashMap();
        //资质等级
        Map<String,String> qualificationLevel = CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL);
        //完成时限单位
        Map<String,String> limitTime = CacheDict.dictMap.get(DictionaryConstants.ZJCS_COMPLETE_TIME_LIMIT);
        //选取模式
        Map<String,String> selectMode = CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE);
        //服务类型
        List<Qualification> qualifications = qualificationCategoryService.findAllList();
        List<Object> qualificationRequire =  qualificationRequire(qualifications);
        result.put("qualificationLevel",qualificationLevel);
        result.put("limitTime",limitTime);
        result.put("selectMode",selectMode);
        result.put("qualificationRequire",qualificationRequire);
        return result;
    }

    /**
     * 封装资质要求数据以级联方式显示
     * @param qualifications
     * @return
     */
    public static List<Object> qualificationRequire(List<Qualification> qualifications){
        List<Object> resultList = new ArrayList<>();
        qualifications.forEach(e->{
            if(e.getLevelOne()){
                Map<String,Object> resultMap = new HashMap<>();
                resultMap.put("value",e.getId());
                resultMap.put("label",e.getQualityName());
                List<Object> list = childrenQualificationRequire(qualifications,e.getLevelCode(),e.getLevel()+1);
                if(list!=null){
                    resultMap.put("children",list);
                }
                resultList.add(resultMap);
            }
        });
        return resultList;
    }

    /**
     * 使用递归的方式封装子集的信息
     * @param qualifications
     * @param levelCode
     * @param level
     * @return
     */
    public static List<Object> childrenQualificationRequire(List<Qualification> qualifications,String levelCode,Integer level){
        List<Object> resultList = new ArrayList<>();
        for(Qualification qualification:qualifications){
            //限制同一等级下
            if(level==qualification.getLevel()){
                String levelCodeStr = qualification.getLevelCode().substring(0,level*4);
                if(levelCodeStr.equals(levelCode)){
                    Map<String,Object> resultMap = new HashMap<>();
                    resultMap.put("value",qualification.getId());
                    resultMap.put("label",qualification.getQualityName());
                    List<Object> list = childrenQualificationRequire(qualifications,qualification.getLevelCode(),qualification.getLevel()+1);
                    if(list!=null){
                        resultMap.put("children",list);
                    }
                    resultList.add(resultMap);
                }
            }
        }
        if (resultList.size()==0){
            return null;
        }
        return resultList;
    }

    /**
     * 对发布的项目进行保存
     *
     * @param
     */
    @Override
    public String saveProjectPublic() throws Exception {
        try{

            ProjectPublic projectPublic = new ProjectPublic();
            //生成服务采购编码
            String code = ServicePurchaseCode();
            projectPublic.setPurchaseNumber(code);

            //保存项目发布信息
            projectPublicDao.save(projectPublic);
            return projectPublic.getId();
        }catch (Exception e){
            throw new Exception("发布项目初始化信息失败！");
        }
    }

    /**
     * 根据中介事项生成项目信息保存在草稿箱中
     *
     * @param pushRegisterVO
     * @return
     * @throws Exception
     */
    @Override
    public String saveProjectPublicByAgencyItem(PushRegisterVO pushRegisterVO) throws Exception {
        try{
            ProjectPublic projectPublic = new ProjectPublic();
            //与机构进行绑定
            AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(pushRegisterVO.getId());
            projectPublic.setAgencyRegisterBase(agencyRegisterBase);
            AgencyItem agencyItem = intermediaryService.queryById(pushRegisterVO.getAgencyItemId());
            projectPublic.setAgencyItem(agencyItem);
            //生成服务采购编码
            String code = ServicePurchaseCode();
            projectPublic.setPurchaseNumber(code);
            //设置成有效
            projectPublic.setEffect(true);
            String projectName = pushRegisterVO.getProjectName();
            if(StringUtils.isNotBlank(projectName)){
                projectPublic.setProjectName(projectName);
            }
            String projectAddress = pushRegisterVO.getProjectAddress();
            if(StringUtils.isNotBlank(projectAddress)){
                projectPublic.setProjectAddress(projectAddress);
            }
            String unitLinkMan = pushRegisterVO.getUnitLinkMan();
            if(StringUtils.isNotBlank(unitLinkMan)){
                projectPublic.setUnitLinkMan(unitLinkMan);
            }
            String unitLinkManPhone = pushRegisterVO.getUnitLinkManPhone();
            if(StringUtils.isNotBlank(unitLinkManPhone)){
                projectPublic.setUnitLinkManPhone(unitLinkManPhone);
            }
            String budgetAmount = pushRegisterVO.getBudgetAmount();
            if(StringUtils.isNotBlank(budgetAmount)){
                projectPublic.setBudgetAmount(budgetAmount);
            }
            String totalInvestment = pushRegisterVO.getTotalInvestment();
            if(StringUtils.isNotBlank(totalInvestment)){
                projectPublic.setTotalInvestment(totalInvestment);
            }
            String projectNumber = pushRegisterVO.getProjectNumber();
            if(StringUtils.isNotBlank(projectNumber)){
                projectPublic.setProjectNumber(projectNumber);
            }
            String area = pushRegisterVO.getArea();
            if(StringUtils.isNotBlank(area)){
                projectPublic.setArea(area);
            }
            String constructionContent =  pushRegisterVO.getConstructionContent();
            if(StringUtils.isNotBlank(constructionContent)){
                projectPublic.setConstructionContent(constructionContent);
            }
            //保存项目发布信息
            projectPublicDao.save(projectPublic);
            return projectPublic.getId();
        }catch (Exception e){
            throw new Exception(e.getMessage());
        }
    }


    /**
     * 查询发布信息
     * @param page
     * @param params
     * @return
     */
    @Override
    public List<ProjectPublic> findPageInfo(Page page, Map<String, Object> params) {
        return projectPublicDao.queryForPage(page,params);
    }

    /**
     * 统计页数
     *
     * @param params
     * @return
     */
    @Override
    public Integer countNum(Map<String, Object> params) {
        return projectPublicDao.queryForCount(params);
    }


    /**
     * 根据id查询详情
     * @param id
     * @return
     */
    @Override
    public ProjectPublic findById(String id) {
        return projectPublicDao.findLoad(id);
    }

    /**
     * 草稿列表
     *
     * @return
     */
    @Override
    public ProjectPublicPageVO draftPage(ProjectPublicPageVO projectPublicPageVO) {
        Map<String,Object> params = new HashMap<>(16);
        String projectName = projectPublicPageVO.getProjectName();
        String selectionMode = projectPublicPageVO.getSelectionMode();
        String qualificationName = projectPublicPageVO.getQualificationName();
        if(StringUtils.isNotBlank(projectName)){
            params.put("like(projectName)", "%" +projectName+ "%" );
        }
        if(StringUtils.isNotBlank(selectionMode)){
            params.put("selectionMode", selectionMode);
        }
        if(StringUtils.isNotBlank(qualificationName)){
            params.put("like(qualification.qualityName)", "%" +qualificationName+ "%");
        }
        params.put("agencyRegisterBase.id", projectPublicPageVO.getEntrustId());
        params.put("editCompleted",false);
        params.put("deleted",false);
        params.put("effect",true);
        params.put("sort(createDate)", "desc");
        List<ProjectPublic> projectPublics = projectPublicDao.queryForPage(projectPublicPageVO,params);
        List<ProjectPublicVO> projectPublicVOS = new ArrayList<>();
        projectPublics.forEach(e->{
            ProjectPublicVO projectVO = ProjectConvert.convertProjectPublicVO(e);
            projectPublicVOS.add(projectVO);
        });
        projectPublicPageVO.setResultList(projectPublicVOS);
        Integer num = projectPublicDao.queryForCount(params);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }

    /**
     * 更新发布信息
     *
     * @param projectPublicVO
     * @throws Exception
     */
    @Override
    public void update(ProjectPublicVO projectPublicVO) throws Exception {
        try{
            ProjectPublic projectPublic = findById(projectPublicVO.getId());
            //记录关联的中介事项
            AgencyItemVO agencyItemVO = projectPublicVO.getAgencyItemVO();
            if(!org.springframework.util.StringUtils.isEmpty(agencyItemVO)){
                String agencyItemId = agencyItemVO.getId();
                AgencyItem agencyItem = intermediaryService.queryById(agencyItemId);
                projectPublic.setAgencyItem(agencyItem);
            }
            //设置服务采购编码不然会被覆盖
            projectPublicVO.setPurchaseNumber(projectPublic.getPurchaseNumber());
            //当保存完毕时生成审核信息
            Boolean editCompleted = projectPublicVO.getEditCompleted();
            if(editCompleted){
                //生成默认的审核信息
                ProjectPublicAudit projectPublicAudit = new ProjectPublicAudit();
                projectPublicAuditService.saveAudit(projectPublicAudit);
                projectPublic.setProjectPublicAudit(projectPublicAudit);
            }
            BeanUtils.copyProperties(projectPublicVO,projectPublic);
            //获取委托方的id
            String entrustId = projectPublicVO.getEntrustId();
            AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(entrustId);
            projectPublic.setAgencyRegisterBase(agencyRegisterBase);
            //更新资质
            Qualification qualification = qualificationCategoryService.findById(projectPublicVO.getQualificationId());
            projectPublic.setQualification(qualification);
            //设置生效
            projectPublic.setEffect(true);
            projectPublicDao.update(projectPublic);
            //附件更新(先删除该发布的项目下的所有附件信息，重新插入)
            List<ProjectAnnex> projectAnnexes = projectAnnexService.findAnnexByRelationId(projectPublic.getId());
            if(!CollectionUtils.isEmpty(projectAnnexes)){
                for(ProjectAnnex projectAnnex: projectAnnexes){
                    projectAnnexService.deleteAnnex(projectAnnex);
                }
            }
            List<ProjectAnnexVO> projectAnnexVOS = projectPublicVO.getProjectAnnexVOS();
            if(!CollectionUtils.isEmpty(projectAnnexVOS)){
                for(ProjectAnnexVO projectAnnexVO:projectAnnexVOS){
                    //保存材料信息
                    ProjectAnnex projectAnnex = ProjectConvert.convertProjectAnnexDao(projectAnnexVO);
                    projectAnnex.setRelationId(projectPublic.getId());
                    FileEntity fileEntity = fileUtil.saveFile(projectAnnexVO.getFileBase64(),projectAnnexVO.getFileName());
                    if (fileEntity!=null){
                        projectAnnex.setFileId(fileEntity.getId());
                    }
                    projectAnnexService.saveAnnex(projectAnnex);
                }
            }
        }catch (Exception e){
            throw new Exception("保存信息失败！");
        }
    }

    /**
     * 我发布的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @Override
    public ProjectPublicPageVO findByEntrustId(ProjectPublicPageVO projectPublicPageVO) {
        Map<String,Object> params = new HashMap<>(16);
        String projectName = projectPublicPageVO.getProjectName();
        String selectionMode = projectPublicPageVO.getSelectionMode();
        String qualificationName = projectPublicPageVO.getQualificationName();
        if(StringUtils.isNotBlank(projectName)){
            params.put("like(projectName)", "%" +projectName+ "%" );
        }
        if(StringUtils.isNotBlank(selectionMode)){
            params.put("selectionMode", selectionMode);
        }
        if(StringUtils.isNotBlank(qualificationName)){
            params.put("like(qualification.qualityName)", "%" +qualificationName+ "%");
        }
        params.put("agencyRegisterBase.id",projectPublicPageVO.getEntrustId());
        params.put("editCompleted",true);
        params.put("deleted",false);
        params.put("sort(createDate)", "desc");
        List<ProjectPublic> projectPublics = projectPublicDao.queryForPage(projectPublicPageVO,params);
        Integer num = projectPublicDao.queryForCount(params);
        List<ProjectPublicVO> projectPublicVOS = new ArrayList<>();
        projectPublics.forEach(e->{
            ProjectPublicVO projectPublicVO = ProjectConvert.convertProjectPublicVO(e);
            projectPublicVOS.add(projectPublicVO);
        });
        projectPublicPageVO.setResultList(projectPublicVOS);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }

    @Override
    public List<ProjectPublic> findListByEntrustId(String entrustId) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("agencyRegisterBase.id",entrustId);
        params.put("editCompleted",true);
        params.put("deleted",false);
        List<ProjectPublic> projectPublics = projectPublicDao.queryForList(params);
        return projectPublics;
    }

    /**
     * 查询所有已被删除的项目信息用于恢复操作
     *
     * @param entrustId
     * @return
     */
    @Override
    public List<ProjectPublic> findDeleteList(String entrustId) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("agencyRegisterBase.id",entrustId);
        params.put("editCompleted",true);
        params.put("deleted",true);
        return projectPublicDao.queryForList(params);
    }

    /**
     * 删除
     *
     * @param projectPublic
     */
    @Override
    public void delete(ProjectPublic projectPublic) {
        projectPublic.setDeleted(true);
        projectPublicDao.update(projectPublic);
    }

    /**
     * 恢复操作
     *
     * @param projectPublic
     */
    @Override
    public void reset(ProjectPublic projectPublic) {
        projectPublic.setDeleted(false);
        projectPublicDao.update(projectPublic);
    }

    /**
     * 选取的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @Override
    public ProjectPublicPageVO selectedProject(ProjectPublicPageVO projectPublicPageVO) {
        List<ProjectPublicVO> projectPublicVOS = projectPublicDao.selectedProjectSql(projectPublicPageVO);
        //设置报名结束时间
        projectPublicVOS.forEach(e->{
            e.setExpireTime(TimeUtil.timeCalculationStr(e));
        });
        Integer num = projectPublicDao.countSelectedProject(projectPublicPageVO);
        projectPublicPageVO.setResultList(projectPublicVOS);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }

    @Override
    public ProjectPublicPageVO expireProject(ProjectPublicPageVO projectPublicPageVO) {
        List<ProjectPublicVO> projectPublicVOS = projectPublicDao.expireProjectSql(projectPublicPageVO);
        //设置报名结束时间
        projectPublicVOS.forEach(e->{
            e.setExpireTime(TimeUtil.timeCalculationStr(e));
        });
        Integer num = projectPublicDao.countExpireProject(projectPublicPageVO);
        projectPublicPageVO.setResultList(projectPublicVOS);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }

    /**
     * 查询可选择的发布的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @Override
    public ProjectPublicPageVO queryOptionalProject(ProjectPublicPageVO projectPublicPageVO) {
        Map<String,String> params = new HashMap<>(16);
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            params.put("projectName",projectName);
        }
        String purchaseNumber = projectPublicPageVO.getPurchaseNumber();
        if(StringUtils.isNotBlank(purchaseNumber)){
            params.put("purchaseNumber",purchaseNumber);
        }
        params.put("agencyId",projectPublicPageVO.getAgencyId());
        List<ProjectPublicVO> projectPublicVOS = projectPublicDao.optionalProjectSql(projectPublicPageVO,params);
        Integer num = projectPublicDao.countOptionalProject(params);
        projectPublicPageVO.setResultList(projectPublicVOS);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }


    /**
     * 查询中标的项目
     * @param projectPublicPageVO
     * @return
     */
    @Override
    public ProjectPublicPageVO queryWinBidProject(ProjectPublicPageVO projectPublicPageVO) {
        Map<String,String> params = new HashMap<>(16);
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            params.put("projectName",projectName);
        }
        String purchaseNumber = projectPublicPageVO.getPurchaseNumber();
        if(StringUtils.isNotBlank(purchaseNumber)){
            params.put("purchaseNumber",purchaseNumber);
        }
        //查询中标的项目
        params.put("state",StateEnum.IN_PROCESS.getState());
        params.put("winBid",BidEnum.WIN_BID.getState());
        params.put("agencyId",projectPublicPageVO.getAgencyId());
        List<ProjectPublicVO> projectPublicVOS = projectPublicDao.optionalProjectSql(projectPublicPageVO,params);
        Integer num = projectPublicDao.countOptionalProject(params);
        projectPublicPageVO.setResultList(projectPublicVOS);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }

    /**
     * 查询完结的项目
     *
     * @param projectPublicPageVO
     * @return
     */
    @Override
    public ProjectPublicPageVO queryFinishProject(ProjectPublicPageVO projectPublicPageVO) {
        Map<String,String> params = new HashMap<>(16);
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            params.put("projectName",projectName);
        }
        String purchaseNumber = projectPublicPageVO.getPurchaseNumber();
        if(StringUtils.isNotBlank(purchaseNumber)){
            params.put("purchaseNumber",purchaseNumber);
        }
        params.put("state",StateEnum.CLOSE_PROJECT.getState());
        params.put("winBid",BidEnum.WIN_BID.getState());
        params.put("agencyId",projectPublicPageVO.getAgencyId());
        List<ProjectPublicVO> projectPublicVOS = projectPublicDao.optionalProjectSql(projectPublicPageVO,params);
        for (ProjectPublicVO projectPublicVO : projectPublicVOS) {
            String projectInviteId = projectPublicVO.getProjectInviteId();
            EvaluateInfo evaluateInfo = evaluateInfoService.findByProjectInviteId(projectInviteId);
            if(evaluateInfo!=null){
                projectPublicVO.setEvaluated(true);
            }else {
                projectPublicVO.setEvaluated(false);
            }
        }
        Integer num = projectPublicDao.countOptionalProject(params);
        projectPublicPageVO.setResultList(projectPublicVOS);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }


    /**
     * 查询条件接口
     *
     * @return
     */
    @Override
    public Map<String, Object> queryCriteria() {
        Map<String,Object> result = Maps.newLinkedHashMap();
        //选取模式
        Map<String,String> selectMode = CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE);
        result.put("selectMode",selectMode);
        return result;
    }

    /**
     * 批量删除
     *
     * @param ids
     * @throws Exception
     */
    @Override
    public void batchDelete(List<String> ids) throws Exception {
        try {
            ids.forEach(e->{
                ProjectPublic projectPublic = projectPublicDao.findLoad(e);
                projectPublic.setDeleted(true);
                projectPublicDao.update(projectPublic);
            });
        }catch (Exception e){
            throw new Exception("删除失败");
        }
    }

    /**
     * 查询具体的文件信息
     *
     * @param fileId
     * @return
     */
    @Override
    public FileEntity findFileById(String fileId) {
        return fileUtil.findFileById(fileId);
    }

    /**
     * 选取项目
     *
     */
    @Override
    public void selectAgency(ProjectPublic projectPublic, String inviteId) throws  Exception {
        try{
            //1.更新项目状态为进行中 > 选取结束
            this.updateProjectState(projectPublic);
            //2.更新项目状态为中标
            HashMap<String, Object> map = new HashMap<>();
            map.put("IS_DELETED", "0");
            map.put("WIN_BID", BidEnum.WIN_BID.getState());
            map.put("PROJECT_PUBLIC_ID", projectPublic.getId());
            int size = projectInviteService.queryByParams(map).size();
            if(size > 0) {
                StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
                for (int i = 0; i < stackTraceElements.length; i++) {
                    StackTraceElement ste = stackTraceElements[i];
                    log.error("当前项目" + projectPublic.getPurchaseNumber() + projectPublic.getProjectName() + "已经有机构中选!");
                    log.error("Class: " + ste.getClassName());
                    log.error("Method: " + ste.getMethodName());
                    log.error("File: " + ste.getFileName());
                    log.error("Line Number: " + ste.getLineNumber());
                    log.error("---------");
                }
                return;
            }
            projectInviteService.updateWinBid(inviteId);
            //发送消息给机构 暂时不发短信
            /*ProjectInvite projectInvite = projectInviteService.findById(inviteId);
            AgencyBase agencyBase = agencyService.findById(projectInvite.getAgencyId());
            messageUtil.sendSelectedMessageToAgency(agencyBase,projectPublic);*/


        }catch (Exception e){
            throw new Exception("选取项目失败！");
        }
    }

    /**
     * 随机抽取校验
     *
     * @param projectPublic
     */
    @Override
    public Map<String,String> randomSelectCheck(ProjectPublic projectPublic) {
        Map<String,String> resultMap = new HashMap<>();
        String num = CacheProperties.propertiesMap.get("IMALL.RANDOM.SELECT.AGENCYS.NUM");
        String selectMode = projectPublic.getSelectionMode();
        //直接选取不需要做校验
        if(!SelectEnum.DIRECT_SELECTION.getCode().equals(selectMode)){
            //判断选取的机构数目如果小于三家
            List<ProjectInvite> projectInvites  = projectInviteService.findSignUpByProjectPublicId(projectPublic.getId());
            if(projectInvites.size()<Integer.parseInt(num)){
                //更新项目状态为超期项目
                this.expireProject(projectPublic);
                resultMap.put("errMsg","报名该项目的机构少于三家，并且已过报名时间，请到过期项目界面对该项目重新进行操作！");
            }
        }
        return resultMap;
    }

    /**
     * 更新逾期的项目
     *
     * @param projectPublic
     */
    @Override
    public void expireProject(ProjectPublic projectPublic) {
        projectPublic.setState(StateEnum.EXPIRE.getState());
        List<ProjectInvite> projectInvites = projectInviteService.findByProjectPublicId(projectPublic.getId());
        //逾期的项目删除邀请信息
        for (ProjectInvite projectInvite : projectInvites) {
            projectInvite.setDeleted(true);
            projectInviteService.update(projectInvite);
        }
        projectPublicDao.update(projectPublic);
    }


    /**
     * 更新项目状态
     *
     */
    @Override
    public void updateProjectState(ProjectPublic projectPublic) throws Exception{
        try{
            projectPublic.setState(StateEnum.IN_PROCESS.getState());
            //设置选取时间
            projectPublic.setSelectTime(new Date());
            projectPublicDao.update(projectPublic);
        }catch (Exception e){
            throw new Exception("更新项目状态失败");
        }
    }

    /**
     * 完结项目
     *
     * @param projectId
     */
    @Override
    public void finishProject(String projectId) throws Exception{
        try{
            ProjectPublic projectPublic = findById(projectId);
            projectPublic.setState(StateEnum.CLOSE_PROJECT.getState());
            projectPublic.setFinishTime(new Date());
            projectPublicDao.update(projectPublic);
        }catch (Exception e){
            throw new Exception("完结项目失败！");
        }


    }

    /**
     * 查询所有审核通过的竞价项目
     *
     * @return
     */
    @Override
    public List<ProjectPublic> findPriceCompeteProject() {
//        Map<String,Object> params = new HashMap<>();
//        //选取模式为竞价
//        params.put("selectionMode",SelectEnum.BIDDING_SELECTION.getCode());
//        //审核通过
//        params.put("projectPublicAudit.adopt", AuditEnum.AUDIT_PASS.getState());
//        //状态待选取的
//        params.put("state",StateEnum.WAIT_SELECT.getState());
//        // projectPublicAudit.auditTime 审核时间->开始时间
//        // agencyItem.entryClose   报名天数
//        params.put("agencyItem.entryClose","");
//        params.put("deleted",false);
//        return projectPublicDao.queryForList(params);
        return projectPublicDao.getMin();
    }

    /**
     * 查询所有审核通过的随机项目
     *
     * @return
     */
    @Override
    public List<ProjectPublic> getRandomProjects() {
        return projectPublicDao.getRandomProjects();
    }

    /**
     * 查询所有审核通过的随机选取项目
     *
     * @return
     */
    @Override
    public List<ProjectPublicVO> findRandomSelectProject(ProjectPublicPageVO projectPublicPageVO) {
        return projectPublicDao.selectRandomSelectProject(projectPublicPageVO);
    }

    /**
     * 查询随机选取项目的个数分页处理
     *
     * @return
     */
    @Override
    public Integer countRandomSelectProject(ProjectPublicPageVO projectPublicPageVO) {
        return projectPublicDao.countRandomSelectProject(projectPublicPageVO);
    }

    /**
     * 业务成交公告
     *
     * @param projectPublicPageVO
     * @return
     */
    @Override
    public ProjectPublicPageVO projectNotice(ProjectPublicPageVO projectPublicPageVO,String state) {
        Map<String, Object> params = new HashMap<>();
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            params.put("like(projectName)","%"+projectName+"%");
        }
        //1.必须是审核通过
        params.put("projectPublicAudit.adopt",AuditEnum.AUDIT_PASS.getState());
        //2.显示中选的项目
        params.put("state",state);
        //3.未删除的
        params.put("deleted",false);
        params.put("showSelectInfo", true);//显示不隐藏的
        //4.根据选取时间倒叙排序
        params.put("sort(selectTime)", "desc");
        List<ProjectPublic> projectPublics = projectPublicDao.queryForPage(projectPublicPageVO,params);
        List<ProjectPublicVO> projectPublicVOS = new ArrayList<>();
        projectPublics.forEach(e->{
            ProjectPublicVO projectPublicVO = ProjectConvert.convertProjectPublicVO(e);
            projectPublicVOS.add(projectPublicVO);
        });
        Integer num = projectPublicDao.queryForCount(params);
        projectPublicPageVO.setResultList(projectPublicVOS);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }

    /**
     * 业务成交详细信息
     *
     * @param projectId
     * @return
     */
    @Override
    public BusinessNoticeDetailVO projectNoticeDetail(String projectId,String state) {
        return projectPublicDao.businessNoticeDetail(projectId, state);
    }

    /**
     * 项目需求公告
     *
     * @param projectPublicPageVO
     * @return
     */
    @Override
    public ProjectPublicPageVO projectRequire(ProjectPublicPageVO projectPublicPageVO) {
        Map<String, Object> params = new HashMap<>();
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            params.put("like(projectName)","%"+projectName+"%");
        }
        //1.必须是审核通过
        params.put("projectPublicAudit.adopt",AuditEnum.AUDIT_PASS.getState());
        //2.显示等待选取的项目
        params.put("state",StateEnum.WAIT_SELECT.getState());
        //3.未删除的
        params.put("deleted",false);
        //4.根据选取时间倒叙排序
        params.put("sort(projectPublicAudit.auditTime)", "desc");
        List<ProjectPublic> projectPublics = projectPublicDao.queryForPage(projectPublicPageVO,params);
        List<ProjectPublicVO> projectPublicVOS = new ArrayList<>();
        projectPublics.forEach(e->{
            ProjectPublicVO projectPublicVO = ProjectConvert.convertProjectPublicVO(e);
            projectPublicVOS.add(projectPublicVO);
        });
        Integer num = projectPublicDao.queryForCount(params);
        projectPublicPageVO.setResultList(projectPublicVOS);
        projectPublicPageVO.page(num);
        return projectPublicPageVO;
    }

    /**
     * 项目信息
     *
     * @param page
     * @param params
     * @return
     */
    @Override
    public Page<ProjectPublic> projectPublicInfos(Page page, Map<String, Object> params) {
        params.put("deleted",false);
        params.put("projectPublicAudit.adopt", AuditEnum.AUDIT_PASS.getState());
        params.put("sort(createDate)", "desc");
        List<ProjectPublic> projectPublics = projectPublicDao.queryForPage(page,params);
        Integer num = projectPublicDao.queryForCount(params);
        page.setResultList(projectPublics);
        page.page(num);
        return page;
    }

    @Override
    public List<ProjectPublic> projectsInProgressByAgency(String agencyId) {
        return projectPublicDao.projectsInProgressByAgency(agencyId);
    }

    /**
     * 根据委托方 查询正在进行的项目
     *
     * @param entrustId
     * @return
     */
    @Override
    public List<ProjectPublic> projectsInProgressByentrust(String entrustId) {
        Map<String,Object> params = new HashMap<>();
        //1.委托方id
        params.put("agencyRegisterBase.id",entrustId);
        //2.显示正在进行的项目
        params.put("sqlstring","(state='1' or state='3')");
        //3.未删除的
        params.put("deleted",false);
        return projectPublicDao.queryForList(params);
    }

    /**
     * 更新项目的基本信息
     *
     * @param projectPublic
     */
    @Override
    public void updateInfo(ProjectPublic projectPublic) throws Exception{
        try {
            projectPublicDao.update(projectPublic);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 发布的项目数量
     *
     * @param keyWord
     * @return
     */
    @Override
    public Integer projectPublishNum(String keyWord) {
        return projectPublicDao.projectPublishNum(keyWord);
    }

    /**
     * 选取项目数量
     *
     * @param keyWord
     * @return
     */
    @Override
    public Integer projectSelectedNum(String keyWord) {
        return projectPublicDao.projectSelectedNum(keyWord);
    }

    /**
     * 签约项目
     *
     * @param keyWord
     * @return
     */
    @Override
    public Integer signProjectNum(String keyWord) {
        return projectPublicDao.signProjectNum(keyWord);
    }

    /**
     * 完结项目
     *
     * @param keyWord
     * @return
     */
    @Override
    public Integer finishProjectNum(String keyWord) {
        return projectPublicDao.finishProjectNum(keyWord);
    }

    /**
     * 签约项目
     *
     * @param projectPublicVO
     * @throws Exception
     */
    @Override
    public void signProject(ProjectPublicVO projectPublicVO) throws Exception {
        ProjectPublic projectPublic = findById(projectPublicVO.getId());
        projectPublic.setState(StateEnum.SIGNED.getState());
        projectPublic.setEffectTime(format.parse(projectPublicVO.getEffectTime()));
        updateInfo(projectPublic);
    }

    /**
     * 推迟项目报名时间
     *
     * @param projectPublic
     */
    @Override
    public void delayProject(ProjectPublic projectPublic) throws Exception {
        //1.重新设置项目状态为等待选取
        projectPublic.setState(StateEnum.WAIT_SELECT.getState());
        updateInfo(projectPublic);
    }

    /**
     * 改变项目状态为直接选取
     *
     * @param projectPublic
     * @throws Exception
     */
    @Override
    public void changeDirect(ProjectPublic projectPublic) throws Exception {
        //1.删除所有的邀请信息
        List<ProjectInvite> projectInvites = projectInviteService.findByProjectPublicId(projectPublic.getId());
        projectInvites.forEach(e->{
            projectInviteService.remove(e);
        });
        //2.改变项目的状态
        projectPublic.setState(StateEnum.WAIT_SELECT.getState());
        //3.设置直接选取
        projectPublic.setSelectionMode(SelectEnum.DIRECT_SELECTION.getCode());
        updateInfo(projectPublic);
        //4.重新发送邀请
        projectInviteService.saveInviteBySelect(projectPublic);
    }

    /**
     * 对逾期的项目信息进行修改
     *
     * @param projectPublicVO
     */
    @Override
    public void modifyInfo(ProjectPublicVO projectPublicVO) throws Exception {
        //1.删除所有的邀请信息
        List<ProjectInvite> projectInvites = projectInviteService.findByProjectPublicId(projectPublicVO.getId());
        projectInvites.forEach(e->{
            projectInviteService.remove(e);
        });
        //2.保存项目信息
        ProjectPublic projectPublic = findById(projectPublicVO.getId());
        BeanUtils.copyProperties(projectPublicVO,projectPublic);
        //记录关联的中介事项
        AgencyItemVO agencyItemVO = projectPublicVO.getAgencyItemVO();
        if(!org.springframework.util.StringUtils.isEmpty(agencyItemVO)){
            String agencyItemId = agencyItemVO.getId();
            AgencyItem agencyItem = intermediaryService.queryById(agencyItemId);
            projectPublic.setAgencyItem(agencyItem);
        }
        //设置服务采购编码不然会被覆盖
        projectPublicVO.setPurchaseNumber(projectPublic.getPurchaseNumber());
        //初始化审核状态
        ProjectPublicAudit projectPublicAudit = projectPublic.getProjectPublicAudit();
        projectPublicAudit.setAdopt(AuditEnum.WAIT_AUDIT.getState());
        projectPublicAudit.setReason("");
        projectPublicAudit.setPersonName("");
        projectPublicAudit.setPersonId("");
        projectPublicAuditService.update(projectPublicAudit);
        //更新资质
        Qualification qualification = qualificationCategoryService.findById(projectPublicVO.getQualificationId());
        projectPublic.setQualification(qualification);
        projectPublic.setCreateDate(new Date());
        //更新项目状态为待选取
        projectPublic.setState(StateEnum.WAIT_SELECT.getState());
        projectPublicDao.update(projectPublic);
        //附件更新(先删除该发布的项目下的所有附件信息，重新插入)
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findAnnexByRelationId(projectPublic.getId());
        if(!CollectionUtils.isEmpty(projectAnnexes)){
            for(ProjectAnnex projectAnnex: projectAnnexes){
                projectAnnexService.deleteAnnex(projectAnnex);
            }
        }
        List<ProjectAnnexVO> projectAnnexVOS = projectPublicVO.getProjectAnnexVOS();
        if(!CollectionUtils.isEmpty(projectAnnexVOS)){
            for(ProjectAnnexVO projectAnnexVO:projectAnnexVOS){
                //保存材料信息
                ProjectAnnex projectAnnex = ProjectConvert.convertProjectAnnexDao(projectAnnexVO);
                projectAnnex.setRelationId(projectPublic.getId());
                FileEntity fileEntity = fileUtil.saveFile(projectAnnexVO.getFileBase64(),projectAnnexVO.getFileName());
                if (fileEntity!=null){
                    projectAnnex.setFileId(fileEntity.getId());
                }
                projectAnnexService.saveAnnex(projectAnnex);
            }
        }
    }


    /**
     * 生成服务采购编码
     * @return
     */
    private String ServicePurchaseCode(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String code = sdf.format(new Date());
        StringBuilder codeB = new StringBuilder();
        codeB.append("TCZG").append(code);
        return codeB.toString();
    }

    @Override
    public List<ProjectPublic> queryByParams(Map<String, Object> params) {
        params.put("deleted",false);
        return projectPublicDao.queryForList(params);
    }

}
