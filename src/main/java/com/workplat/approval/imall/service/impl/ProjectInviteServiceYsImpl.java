package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.dao.ProjectInviteDaoYs;
import com.workplat.approval.imall.service.AgencyServiceYs;
import com.workplat.approval.imall.service.ProjectInviteServiceYs;
import com.workplat.imall.dao.projectmanage.ProjectInviteDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.BidEnum;
import com.workplat.imall.imallenum.SelectEnum;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.MessageUtil;
import com.workplat.project.utils.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
@Transactional
public class ProjectInviteServiceYsImpl implements ProjectInviteServiceYs {

    @Autowired
    ProjectInviteDaoYs projectInviteDaoYs;
    @Autowired
    private MessageUtil messageUtil;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private AgencyServiceYs agencyServiceYs;
    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private ProjectInviteDao projectInviteDao;
    @Autowired
    private ProjectInviteService projectInviteService;

    @Override
    public void updateStatusByProjectId(String projectId,Integer status) {
        projectInviteDaoYs.updateStatusByProjectIdAndAgencyId(projectId,status);
    }

    @Override
    public void saveInviteBySelect(ProjectPublic projectPublic) throws Exception {
        //保存邀请表信息
        //根据选取模式进行判断
        try{
            if(projectPublic.getSelectionMode().equals(SelectEnum.DIRECT_SELECTION.getCode())){
                //直接选取
                ProjectInvite projectInvite = new ProjectInvite();
                projectInvite.setAgencyId(projectPublic.getDirectAgencyId());
                projectInvite.setProjectPublicId(projectPublic.getId());
                //发布之前先把邀请表历史数据逻辑删除
                List<ProjectInvite> inviteList = projectInviteService.findByProjectPublicId(projectPublic.getId());
                for (ProjectInvite invite : inviteList) {
                    invite.setDeleted(true);
                    projectInviteService.update(invite);
                }
                //直接选取要修改状态，加上中选时间
                projectInvite.setWinBid("1");
                projectInvite.setApplyTime(new Date());
                projectInvite.setEnrollmentStatus("1");
                projectInvite.setQuotedPrice(projectPublic.getServiceAmount());
                projectInviteDao.save(projectInvite);
                //更新项目状态为已选取 更新选取时间
                projectPublic.setState(StateEnum.IN_PROCESS.getState());
                projectPublic.setSelectTime(new Date());
                projectPublicService.updateInfo(projectPublic);
                //给机构端发送选取信息
                AgencyBase agencyBase = agencyService.findById(projectPublic.getDirectAgencyId());
//                messageUtil.sendMessageToAgency(agencyBase,projectPublic);
            }else {
                //查询出推荐的中介机构
                Map<String,Object> params = new HashMap<>();
                if(projectPublic.getQualification() != null){
                    params.put("levelCode",projectPublic.getQualification().getLevelCode());
                }
                if(com.ruoyi.common.utils.StringUtils.isNotEmpty(projectPublic.getQualificationLevel())){
                    params.put("qualificationLevel", projectPublic.getQualificationLevel());
                }
                List<String> ids = new ArrayList<>();
                String agencyIds = projectPublic.getAgencyIds();
                if(!StringUtils.isEmpty(agencyIds)){
                    String []idArr = agencyIds.split(",");
                    for(int i=0;i<idArr.length;i++){
                        ids.add(idArr[i]);
                    }
                }
                if(!CollectionUtils.isEmpty(ids)){
                    params.put("ids",ids);
                }
                Boolean localCompany = projectPublic.getLocalCompany();
                if(localCompany!=null && localCompany){
                    params.put("isLocalCompany",1);
                }
                Boolean isRecordedCompany = projectPublic.getIsRecordedCompany();
                if(isRecordedCompany!=null && isRecordedCompany){
                    params.put("isRecordedCompany",1);
                }
                /*String starRating = projectPublic.getStarRating();
                if(StringUtil.isNotEmpty(starRating)){
                    params.put("starRating",starRating);
                }*/
                List<AgencyBase> list = agencyServiceYs.selectAgencyList(params);
                if(!CollectionUtils.isEmpty(list)){
                    for(AgencyBase agencyBase :list){
                        ProjectInvite projectInvite = new ProjectInvite();
                        projectInvite.setAgencyId(agencyBase.getId());
                        projectInvite.setProjectPublicId(projectPublic.getId());
                        projectInviteDao.save(projectInvite);
                    }
                }
                //最后对受邀机构发送请求
//                list.forEach(e->{
//                    messageUtil.sendMessageToAgency(e,projectPublic);
//                });
            }
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception("发送机构邀请失败！");
        }
    }

    @Override
    public ProjectInvite findWinBidRecordByProjectPublicId(String projectPublicId) {
        Map<String,Object> params = new HashMap<>();
        params.put("deleted",false);
        params.put("projectPublicId",projectPublicId);
        params.put("winBid",BidEnum.WIN_BID.getState());
        List<ProjectInvite> projectInvites = projectInviteDao.queryForList(params);
        if(CollectionUtils.isEmpty(projectInvites)){
            return null;
        }
        return projectInvites.get(0);
    }

    @Override
    public List<ProjectInvite> findRecordByProjectPublicId(String projectPublicId) {
        Map<String,Object> params = new HashMap<>();
        params.put("deleted",false);
        params.put("projectPublicId",projectPublicId);
        params.put("enrollmentStatus", "1");
        List<ProjectInvite> projectInvites = projectInviteDao.queryForList(params);
        if(CollectionUtils.isEmpty(projectInvites)){
            return new ArrayList<>();
        }
        return projectInvites;
    }

    @Override
    public void updateStatusByAgencyId(String agencyId, Integer status) {
        projectInviteDaoYs.updateStatusByAgencyId(agencyId,status);
    }
}
