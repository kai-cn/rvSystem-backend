package com.workplat.imall.service.projectmanage;

import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.vo.projectmanage.ProjectInviteVO;

import java.util.List;
import java.util.Map;

public interface ProjectInviteService {

    List<ProjectInvite> queryByParams(Map<String,Object> paramsMap);

    void save(ProjectInvite projectInvite) throws Exception;

    /**
     * 更具选取方式保存邀请表信息
     * @param projectPublic
     * @throws Exception
     */
    void saveInviteBySelect(ProjectPublic projectPublic) throws Exception;

    /**
     * 报名
     * @param projectInvite
     */
    void signUp(ProjectInvite projectInvite) throws Exception;


    /**
     * 更新中标状态
     * @param projectInviteId
     * @throws Exception
     */
    void updateWinBid(String projectInviteId) throws Exception;

    /**
     * 根据项目id查询所有报名信息
     * @param projectPublicId
     * @return
     */
    List<ProjectInvite> findByProjectPublicId(String projectPublicId);

    /**
     * 根据项目id查询中选的机构名称
     * @param projectPublicId
     * @return
     */
    String findAgencyNameByProjectPublicId(String projectPublicId);

    /**
     * 查询已经报名的所有报名信息
     * @param projectPublicId
     * @return
     */
    List<ProjectInvite> findSignUpByProjectPublicId(String projectPublicId);

    /**
     * 根据机构id查询所有报名信息
     * @param agencyId
     * @return
     */
    List<ProjectInvite> findByAgencyId(String agencyId);

    /**
     * 根据机构id查询所有报名信息
     * @param agencyId
     * @return
     */
    List<ProjectInvite> findWinBidInfoByAgencyId(String agencyId);


    /**
     * 查询所有被删除的报名信息
     * @param agencyId
     * @return
     */
    List<ProjectInvite> findDeleteProjectInvites(String agencyId);

    /**
     * 根据项目查询报名的机构
     * @param projectId
     * @return
     */
    List<ProjectInviteVO> queryForProjectInviteSql(String projectId);

    /**
     * 根据项目ID查询中标机构
     * @param projectPublicId
     * @return
     */
    List<ProjectInvite> findWinAgencyByProjectPublicId(String projectPublicId);


    /**
     * 查询最少竞价的报名信息
     * @param projectId
     * @return
     */
    String minPriceInvite(String projectId);

    /**
     * 更新
     * @param projectInvite
     */
    void update(ProjectInvite projectInvite);


    /**
     * 真删除邀请信息（关联信息）
     * @param projectInvite
     */
    void remove(ProjectInvite projectInvite);


    ProjectInvite findById(String inviteId);


    /**
     *  竞价选取报名
     * 新需求：1.如果在结束前5分钟内又有机构报名且是最低价，报名时间延长3分钟
     *         2.如果低于服务金额的
     */
//    void signupBiddingSelect(String projectInviteId,String quotedPrice);

}
