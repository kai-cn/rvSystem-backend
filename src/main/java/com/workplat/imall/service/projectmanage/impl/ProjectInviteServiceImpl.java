package com.workplat.imall.service.projectmanage.impl;

import com.workplat.imall.dao.projectmanage.ProjectInviteDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.imallenum.BidEnum;
import com.workplat.imall.imallenum.SelectEnum;
import com.workplat.imall.imallenum.SignUpEnum;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicAuditService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.MessageUtil;
import com.workplat.imall.vo.projectmanage.ProjectInviteVO;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
@Transactional(rollbackFor = Exception.class)
public class ProjectInviteServiceImpl implements ProjectInviteService {

    @Autowired
    private ProjectInviteDao projectInviteDao;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private MessageUtil messageUtil;
    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private ProjectPublicAuditService projectPublicAuditService;

    @Override
    public List<ProjectInvite> queryByParams(Map<String, Object> paramsMap) {
        return projectInviteDao.queryForList(paramsMap);
    }

    @Override
    public void save(ProjectInvite projectInvite){
        projectInviteDao.save(projectInvite);
    }

    /**
     * 更具选取方式保存邀请表信息
     * @param projectPublic
     * @throws Exception
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveInviteBySelect(ProjectPublic projectPublic){
        //保存邀请表信息
        //根据选取模式进行判断
        try{
            if(projectPublic.getSelectionMode().equals(SelectEnum.DIRECT_SELECTION.getCode())){
                //直接选取
                ProjectInvite projectInvite = new ProjectInvite();
                projectInvite.setAgencyId(projectPublic.getDirectAgencyId());
                projectInvite.setProjectPublicId(projectPublic.getId());
                //直接选取要修改状态，加上中选时间
                projectInvite.setWinBid("1");
                projectInvite.setApplyTime(new Date());
                projectInvite.setEnrollmentStatus("1");
                save(projectInvite);
                //更新项目状态为已选取 更新选取时间
                projectPublic.setState(StateEnum.IN_PROCESS.getState());
                projectPublic.setSelectTime(new Date());
                projectPublicService.updateInfo(projectPublic);
                //给机构端发送选取信息
                AgencyBase agencyBase = agencyService.findById(projectPublic.getDirectAgencyId());
                messageUtil.sendMessageToAgency(agencyBase,projectPublic);
            }else {
                //查询出推荐的中介机构
                Map<String,Object> params = new HashMap<>();
                params.put("levelCode",projectPublic.getQualification().getLevelCode());
                params.put("qualificationLevel",projectPublic.getQualificationLevel());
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
                Boolean preferential = projectPublic.getPreferential();
                if(preferential!= null){
                    params.put("preferential",preferential);
                }
                List<AgencyBase> list = agencyService.selectAgencyList(params);
                if(!CollectionUtils.isEmpty(list)){
                    for(AgencyBase agencyBase :list){
                        ProjectInvite projectInvite = new ProjectInvite();
                        projectInvite.setAgencyId(agencyBase.getId());
                        projectInvite.setProjectPublicId(projectPublic.getId());
                        save(projectInvite);
                    }
                }

                //最后对受邀机构发送请求
                list.forEach(e-> messageUtil.sendMessageToAgency(e,projectPublic));
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }


    /**
     * 报名
     * @param projectInvite
     */
    @Override
    public void signUp(ProjectInvite projectInvite) throws Exception {
        try{
            ProjectInvite invite = projectInviteDao.findLoad(projectInvite.getId());
            invite.setEnrollmentStatus(SignUpEnum.HAS_SIGN_UP.getState());
            invite.setQuotedPrice(projectInvite.getQuotedPrice());
            invite.setApplyTime(new Date());
            projectInviteDao.update(invite);

            //报名机构同步省平台
//            OkHttpClient client = new OkHttpClient().newBuilder()
//                    .build();
//            MediaType mediaType = MediaType.parse("text/plain");
//            RequestBody body = RequestBody.create(mediaType, "");
//            Request request = new Request.Builder()
//                    .url("http://10.175.106.11/api/provice/project/sync/signUp?projectInviteId="+projectInvite.getId())
//                    .method("POST", body)
//                    .build();
//            try{
//                Response response = client.newCall(request).execute();
//            }catch (Exception e){
//                e.printStackTrace();
//            }

            // 新需求（竞价报名）：1.如果在结束前5分钟内又有机构报名且是最低价，报名时间延长3分钟
            ProjectPublic projectPublic = projectPublicService.findById(invite.getProjectPublicId());
            if(projectPublic.getSelectionMode().equals(SelectEnum.BIDDING_SELECTION.getCode())){
                // 获取过期时间
                ProjectPublicAudit projectPublicAudit = projectPublic.getProjectPublicAudit();
                Date auditTime = projectPublicAudit.getAuditTime();
                String entryClose = projectPublic.getAgencyItem().getEntryClose();
                int entryCloseNum = Integer.parseInt(entryClose);
                Date expireTime = DateUtils.addDays(auditTime,entryCloseNum);
                // 判断是否快过期
                Date now = new Date();
                Date beginTime = DateUtils.addMinutes(expireTime,-5);
                if(now.after(beginTime)&&now.before(expireTime)){
                    // 判断是否是出价最低的公司
                    List<ProjectInvite> projectInvites = findByProjectPublicId(projectPublic.getId());
                    ProjectInvite pi = projectInvites.stream().min(Comparator.comparing(e -> Integer.parseInt(e.getQuotedPrice()))).get();
                    // 判断当前报名的是否是报价最低的公司
                    if(invite.getId().equals(pi.getId())){
                        // 延长报名时间3分钟
                        Date newAuditTime = DateUtils.addMinutes(auditTime,3);
                        projectPublicAudit.setAuditTime(newAuditTime);
                        projectPublicAuditService.update(projectPublicAudit);
                    }
                }
            }
        }catch (Exception e){
            throw new Exception("报名失败！");
        }
    }

    /**
     * 更新中标状态
     *
     * @param projectInviteId
     * @throws Exception
     */
    @Override
    public void updateWinBid(String projectInviteId) throws Exception {
        try{
            ProjectInvite projectInvite = projectInviteDao.findLoad(projectInviteId);
            projectInvite.setWinBid(BidEnum.WIN_BID.getState());
            //设置报名时间
            projectInvite.setRegistrationTime(new Date());
            projectInviteDao.update(projectInvite);

            //中标机构同步省平台
//            OkHttpClient client = new OkHttpClient().newBuilder()
//                    .build();
//            MediaType mediaType = MediaType.parse("text/plain");
//            RequestBody body = RequestBody.create(mediaType, "");
//            Request request = new Request.Builder()
//                    .url("http://10.175.106.11/api/provice/project/sync/bidResult?projectInviteId="+projectInvite.getId())
//                    .method("POST", body)
//                    .build();
//            try{
//                Response response = client.newCall(request).execute();
//            }catch (Exception e){
//                e.printStackTrace();
//            }
        }catch (Exception e){
            throw new Exception("更新报名信息失败！");
        }

    }

    /**
     * 根据项目id查询所有报名信息
     *
     * @param projectPublicId
     * @return
     */
    @Override
    public List<ProjectInvite> findByProjectPublicId(String projectPublicId) {
        Map<String,Object> params = new HashMap<>();
        params.put("projectPublicId",projectPublicId);
        params.put("enrollmentStatus",SignUpEnum.HAS_SIGN_UP.getState());
        params.put("deleted",false);
        return projectInviteDao.queryForList(params);
    }

    /**
     * 查询已经报名的所有报名信息
     *
     * @param projectPublicId
     * @return
     */
    @Override
    public List<ProjectInvite> findSignUpByProjectPublicId(String projectPublicId) {
        Map<String,Object> params = new HashMap<>();
        params.put("projectPublicId",projectPublicId);
        params.put("enrollmentStatus", SignUpEnum.HAS_SIGN_UP.getState());
        params.put("deleted",false);
        return projectInviteDao.queryForList(params);
    }

    /**
     * 查询已经中选的机构ID
     *
     * @param projectPublicId
     * @return
     */
    @Override
    public List<ProjectInvite> findWinAgencyByProjectPublicId(String projectPublicId) {
        Map<String,Object> params = new HashMap<>();
        params.put("projectPublicId",projectPublicId);
        params.put("enrollmentStatus", SignUpEnum.HAS_SIGN_UP.getState());
        params.put("winBid", "1");
        params.put("deleted",false);
        return projectInviteDao.queryForList(params);
    }

    /**
     * 根据项目id查询中选的机构名称
     *
     * @param projectPublicId
     * @return
     */
    @Override
    public String findAgencyNameByProjectPublicId(String projectPublicId) {
        ProjectPublic projectPublic = projectPublicService.findById(projectPublicId);
        String directAgencyId = projectPublic.getDirectAgencyId();
        if(!StringUtils.isEmpty(directAgencyId)){
            AgencyBase agencyBase = agencyService.findById(directAgencyId);
            return agencyBase.getName();
        }
        return "";
    }

    /**
     * 根据机构id查询所有报名信息
     *
     * @param agencyId
     * @return
     */
    @Override
    public List<ProjectInvite> findByAgencyId(String agencyId) {
        Map<String,Object> params = new HashMap<>();
        params.put("agencyId",agencyId);
        params.put("enrollmentStatus", SignUpEnum.HAS_SIGN_UP.getState());
        params.put("deleted",false);
        return projectInviteDao.queryForList(params);
    }

    @Override
    public List<ProjectInvite> findWinBidInfoByAgencyId(String agencyId) {
        Map<String,Object> params = new HashMap<>();
        params.put("agencyId",agencyId);
        params.put("enrollmentStatus", SignUpEnum.HAS_SIGN_UP.getState());
        params.put("deleted",false);
        params.put("winBid","1");
        return projectInviteDao.queryForList(params);
    }


    /**
     * 查询所有被删除的报名信息
     *
     * @param agencyId
     * @return
     */
    @Override
    public List<ProjectInvite> findDeleteProjectInvites(String agencyId) {
        Map<String,Object> params = new HashMap<>();
        params.put("agencyId",agencyId);
        params.put("enrollmentStatus", SignUpEnum.HAS_SIGN_UP.getState());
        params.put("deleted",true);
        return projectInviteDao.queryForList(params);
    }

    /**
     * 根据项目查询报名的机构
     *
     * @param projectId
     * @return
     */
    @Override
    public List<ProjectInviteVO> queryForProjectInviteSql(String projectId) {
        return projectInviteDao.queryForProjectInviteSql(projectId);
    }

    /**
     * 查询最少竞价的报名信息
     *
     * @param projectId
     * @return
     */
    @Override
    public String minPriceInvite(String projectId) {
        List<String> ids = projectInviteDao.minPriceInvite(projectId);
        if(!CollectionUtils.isEmpty(ids)){
            return ids.get(0);
        }
        return null;
    }

    /**
     * 更新
     * @param projectInvite
     */
    @Override
    public void update(ProjectInvite projectInvite) {
        projectInviteDao.update(projectInvite);
    }

    @Override
    public void remove(ProjectInvite projectInvite) {
        projectInviteDao.remove(projectInvite);
    }

    @Override
    public ProjectInvite findById(String inviteId) {
        return projectInviteDao.findLoad(inviteId);
    }


}
