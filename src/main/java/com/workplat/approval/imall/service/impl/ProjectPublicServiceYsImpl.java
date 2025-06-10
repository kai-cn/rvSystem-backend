package com.workplat.approval.imall.service.impl;

import com.ruoyi.common.utils.SecurityUtils;
import com.workplat.approval.imall.dao.ProjectPublicDaoYs;
import com.workplat.approval.imall.service.ProjectInviteServiceYs;
import com.workplat.approval.imall.service.ProjectPublicYsService;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.approval.imall.vo.ProjectPublicVOYs;
import com.workplat.common.Page;
import com.workplat.imall.dao.projectmanage.ProjectPublicDao;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.service.IntermediaryService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicAuditService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.utils.FileUtil;
import com.workplat.imall.utils.MessageUtil;
import com.workplat.imall.utils.convert.projectmanage.ProjectConvert;
import com.workplat.imall.vo.AgencyItemVO;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.FailureResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ProjectPublicServiceYsImpl implements ProjectPublicYsService {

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
    private ProjectInviteServiceYs projectInviteServiceYs;
    @Autowired
    private QualityLevelService qualityLevelService;
    @Autowired
    private ProjectPublicDaoYs projectPublicDaoYs;
    @Autowired
    private MessageUtil messageUtil;
    @Autowired
    private ProjectPublicService projectPublicService;

    @Override
    public void update(ProjectPublicVO projectPublicVO) throws Exception {
        try{
            ProjectPublic projectPublic = findById(projectPublicVO.getId());
            if(projectPublic == null){
                throw new RuntimeException("项目信息不存在!请重新发布项目");
            }
            //记录关联的中介事项
            AgencyItemVO agencyItemVO = projectPublicVO.getAgencyItemVO();
            if(agencyItemVO != null && StringUtils.isNotBlank(agencyItemVO.getId())) {
                AgencyItem agencyItem = intermediaryService.queryById(agencyItemVO.getId());
                if(agencyItem == null) {
                    throw new RuntimeException("选择的中介服务事项不存在，请重新发布项目或联系管理员！");
                }
                projectPublic.setAgencyItem(agencyItem);
                //更新资质
                Qualification qualification = agencyItem.getQualification();
//              Qualification qualification = qualificationCategoryService.findById(projectPublicVO.getQualificationId());
                projectPublic.setQualification(qualification);
            } else {
                throw new RuntimeException("中介服务事项不能为空，请重新发布项目！");
            }
            //设置服务采购编码不然会被覆盖
            projectPublicVO.setPurchaseNumber(projectPublic.getPurchaseNumber());

            BeanUtils.copyProperties(projectPublicVO,projectPublic);
            projectPublic.setTimeUnit("2");
            String isLocalCompany = projectPublicVO.getIsLocalCompany();
            if(StringUtils.isNotEmpty(isLocalCompany)){
                if("1".equals(isLocalCompany)){
                    projectPublic.setLocalCompany(Boolean.TRUE);
                }else {
                    projectPublic.setLocalCompany(Boolean.FALSE);
                }
            }
            String showSelectInfo = projectPublicVO.getShowSelectInfo();
            if(StringUtils.isNotEmpty(showSelectInfo) && "0".equals(showSelectInfo)){
                projectPublic.setShowSelectInfo(Boolean.FALSE);
            }else {
                //字段为空的情况下，也默认为显示中选信息
                projectPublic.setShowSelectInfo(Boolean.TRUE);
            }
            String isRecordedCompany = projectPublicVO.getIsRecordedCompany();
            if(StringUtils.isNotEmpty(isRecordedCompany)){
                if("1".equals(isRecordedCompany)){
                    projectPublic.setIsRecordedCompany(Boolean.TRUE);
                }else {
                    projectPublic.setIsRecordedCompany(Boolean.FALSE);
                }
            }
            //获取委托方的id
            String entrustId = projectPublicVO.getEntrustId();
            AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(entrustId);
            projectPublic.setAgencyRegisterBase(agencyRegisterBase);
            projectPublic.setCreateDate(new Date());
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

            //如果状态改变为完成并且选取方式为随机选取或者竞价选取，则直接审核通过并发送邀请
            //当保存完毕时生成审核信息
            Boolean editCompleted = projectPublicVO.getEditCompleted();
            String selectionMode = projectPublic.getSelectionMode();
            if(editCompleted){

                //2.审核通过
                ProjectPublicAudit projectPublicAudit = new ProjectPublicAudit();
                projectPublicAudit.setPersonId(SecurityUtils.getUserId().toString());
                projectPublicAudit.setPersonName(SecurityUtils.getLoginUser().getUser().getNickName());
                projectPublicAudit.setAdopt(AuditEnum.AUDIT_PASS.getState());
                projectPublicAudit.setAuditTime(new Date());//审核时间
                projectPublicAuditService.saveAudit(projectPublicAudit);

                projectPublic.setProjectPublicAudit(projectPublicAudit);
                projectPublicService.updateInfo(projectPublic);
                log.info(projectPublic.getProjectAddress(), "审核完成", "开始生成邀请信息！");
                try{
                    //3.发送邀请
                    projectInviteServiceYs.saveInviteBySelect(projectPublic);
                }catch (Exception e){
                    e.printStackTrace();
                    log.error(Arrays.toString(e.getStackTrace()));
                    throw e;
                }

                //生成默认的审核信息
                /*ProjectPublicAudit projectPublicAudit = new ProjectPublicAudit();
                projectPublicAuditService.saveAudit(projectPublicAudit);
                projectPublic.setProjectPublicAudit(projectPublicAudit);
                projectPublicService.updateInfo(projectPublic);*/
//                if(("1".equals(selectionMode) || "3".equals(selectionMode))){
//                    //审核通过 审核人为委托机构本人
//                    projectPublicAudit.setPersonId(projectPublicVO.getEntrustId());
//                    projectPublicAudit.setPersonName(projectPublicVO.getEntrustName());
//                    projectPublicAudit.setAdopt(AuditEnum.AUDIT_PASS.getState());
//                    projectPublicAuditService.audit(projectPublicAudit);
//                }else{
                    //通知管理员进行审核
//                    sendMessageToManager();
//                }
//                //发送邀请
//                projectInviteServiceYs.saveInviteBySelect(projectPublic);
//                sendMessageToManager(projectPublic);//不需要发送短信
            }

        }catch (Exception e){
            e.printStackTrace();
            log.error(Arrays.toString(e.getStackTrace()));
            throw e;
        }
    }

    /***
     * 给管理员发送审核短信
     */
    private void sendMessageToManager(ProjectPublic projectPublic){
        messageUtil.approvalMessage(projectPublic);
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

    @Override
    public void modifyInfo(ProjectPublicVO projectPublicVO) throws Exception{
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
        if(agencyItemVO != null && StringUtils.isNotBlank(agencyItemVO.getId())) {
            AgencyItem agencyItem = intermediaryService.queryById(agencyItemVO.getId());
            if(agencyItem == null) {
                throw new RuntimeException("选择的中介服务事项不存在，请重新发布项目或联系管理员！");
            }
            projectPublic.setAgencyItem(agencyItem);
            //更新资质
            Qualification qualification = agencyItem.getQualification();
            projectPublic.setQualification(qualification);
        } else {
            throw new RuntimeException("中介服务事项不能为空，请重新发布项目！");
        }
        //设置服务采购编码不然会被覆盖
        projectPublicVO.setPurchaseNumber(projectPublic.getPurchaseNumber());
        //初始化审核状态
        ProjectPublicAudit projectPublicAudit = projectPublic.getProjectPublicAudit();
        String selectionMode = projectPublic.getSelectionMode();
        //随机选取跟竞价选取自动审核完成
        if(("1".equals(selectionMode) || "3".equals(selectionMode))){
            //审核通过 审核人为委托机构本人
            projectPublicAudit.setPersonId(projectPublicVO.getEntrustId());
            projectPublicAudit.setPersonName(projectPublicVO.getEntrustName());
            projectPublicAudit.setAdopt(AuditEnum.AUDIT_PASS.getState());
            projectPublicAudit.setReason("");
            projectPublicAuditService.audit(projectPublicAudit);
            //发送邀请
            projectInviteService.saveInviteBySelect(projectPublic);
        }else{
            //直接选取需要重新审核
            projectPublicAudit.setAdopt(AuditEnum.WAIT_AUDIT.getState());
            projectPublicAudit.setReason("");
            projectPublicAudit.setPersonName("");
            projectPublicAudit.setPersonId("");
            projectPublicAuditService.update(projectPublicAudit);
        }
        //更新资质
        Qualification qualification = qualificationCategoryService.findById(projectPublicVO.getQualificationId());
        projectPublic.setQualification(qualification);
        //更新项目状态为待选取
        projectPublic.setState(StateEnum.WAIT_SELECT.getState());
        projectPublic.setCreateDate(new Date());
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

    /***
     * 终止项目
     * @param projectPublic
     */
    @Override
    public void terminateProject(ProjectPublic projectPublic) {
        ProjectPublic project = projectPublicDao.findLoad(projectPublic.getId());
        //设置终止理由，终止时间，状态改为已终止
        project.setTerminateReason(projectPublic.getTerminateReason());
        project.setTerminateDate(new Date());
        project.setState(StateEnum.TERMINATED.getState());
        projectPublicDao.update(project);
        //修改邀请表状态为 1已删除
        //注释原因：（客户要求终止后还需要看到报名的机构）
//        projectInviteServiceYs.updateStatusByProjectId(project.getId(),1);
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
        List<ProjectPublicVO> projectPublicVOS = projectPublicDaoYs.optionalProjectSql(projectPublicPageVO,params);
        Integer num = projectPublicDaoYs.countOptionalProject(params);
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
    public BusinessNoticeDetailVO projectNoticeDetail(String projectId, String state) {
        return projectPublicDaoYs.businessNoticeDetail(projectId, state);
    }

    /**
     * 项目信息
     *
     * @param page
     * @param params
     * @return
     */
    @Override
    public Page<ProjectPublicVOYs> projectPublicInfos(Page page, Map<String, Object> params) {
        params.put("deleted",false);
        params.put("projectPublicAudit.adopt", AuditEnum.AUDIT_PASS.getState());
        params.put("sort(createDate)", "desc");
        List<ProjectPublic> projectPublics = projectPublicDao.queryForPage(page,params);
        List<ProjectPublicVOYs> result = new ArrayList<>();
        for (ProjectPublic projectPublic : projectPublics) {
            ProjectPublicVOYs projectVO = new ProjectPublicVOYs();
            ProjectPublicVOYs projectPublicVOYs = convertToVO(projectVO,projectPublic);
            String qualificationLevel = projectPublic.getQualificationLevel();
            if(StringUtils.isNotBlank(qualificationLevel)){
                String id = projectPublic.getQualification().getId();
                Map<String, String> map = new HashMap<>();
                map.put("id",id);
                map.put("qualificationLevel",qualificationLevel);
                Map<String, String> qualityName = qualityLevelService.findQualityName(map);
                projectPublicVOYs.setQualificationLevelName(qualityName.get(qualificationLevel));
            }
            result.add(projectPublicVOYs);
        }
        Integer num = projectPublicDao.queryForCount(params);
        page.setResultList(result);
        page.page(num);
        return page;
    }

    @Override
    public ProjectPublicVOYs convertToVO(ProjectPublicVOYs projectPublicVOYs,ProjectPublic projectPublic){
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
        if(projectPublic.getQualification() != null){
            String qualityName = projectPublic.getQualification().getQualityName();
            projectPublicVOYs.setQualityName(qualityName);
        }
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
        Boolean isLocalCompany = projectPublic.getIsLocalCompany();
        projectPublicVOYs.setIsLocalCompany(isLocalCompany);
        String terminateReason = projectPublic.getTerminateReason();
        projectPublicVOYs.setTerminateReason(terminateReason);
        String state = projectPublic.getState();
        projectPublicVOYs.setState(state);
        String starRating = projectPublic.getStarRating();
        projectPublicVOYs.setStarRating(starRating);
        return projectPublicVOYs;
    }

    @Override
    public Page<ProjectPublicVOYs> overdueProject(Page page, HttpServletRequest request) {
        Map<String,String> params = new HashMap<>();
        String projectName = request.getParameter("projectName");
        String purchaseNumber = request.getParameter("purchaseNumber");
        String state = request.getParameter("state");
        String publishTimeStart = request.getParameter("publishTimeStart");
        String publishTimeEnd = request.getParameter("publishTimeEnd");
        String agencyName = request.getParameter("agencyName");

        if(StringUtils.isNotBlank(projectName)){
            params.put("projectName",projectName);
        }
        if(StringUtils.isNotBlank(purchaseNumber)){
            params.put("purchaseNumber",purchaseNumber);
        }
        if(StringUtils.isNotBlank(state)){
            params.put("state",state);
        }
        if(StringUtils.isNotBlank(publishTimeStart)){
            params.put("startTime", publishTimeStart);
        }
        if(StringUtils.isNotBlank(publishTimeEnd)){
            params.put("endTime", publishTimeEnd);
        }
        if(StringUtils.isNotBlank(agencyName)){
            params.put("agencyName",agencyName);
        }

        List<ProjectPublicVOYs> projectPublicVOYs = projectPublicDaoYs.overdueProject(page, params);
        Integer num = projectPublicDaoYs.overdueProjectCount(params);
        page.setResultList(projectPublicVOYs);
        page.page(num);
        return page;
    }


    @Override
    public void projectDelete(List<String> ids) throws Exception {
        try {
            ids.forEach(e->{
                List<ProjectInvite> list = projectInviteServiceYs.findRecordByProjectPublicId(e);
                if(!CollectionUtils.isEmpty(list)){
                    throw new RuntimeException("当前项目已经有中介机构报名了，无法删除！");
                }
                //附件更新(先删除该发布的项目下的所有附件信息，重新插入)
                List<ProjectAnnex> projectAnnexes = projectAnnexService.findAnnexByRelationId(e);
                if(!CollectionUtils.isEmpty(projectAnnexes)){
                    for(ProjectAnnex projectAnnex: projectAnnexes){
                        try {
                            projectAnnexService.deleteAnnex(projectAnnex);
                        } catch (Exception ex) {
                        }
                    }
                }
                //删除邀请
                projectInviteServiceYs.updateStatusByProjectId(e,1);

                ProjectPublic projectPublic = projectPublicDao.findLoad(e);
                projectPublic.setDeleted(true);
                projectPublicDao.update(projectPublic);

            });
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception("删除失败: " + e.getMessage());
        }
    }
}
