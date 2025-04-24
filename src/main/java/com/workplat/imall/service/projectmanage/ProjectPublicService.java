package com.workplat.imall.service.projectmanage;

import com.workplat.common.Page;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import com.workplat.imall.vo.register.PushRegisterVO;
import com.workplat.nosql.entity.FileEntity;

import java.util.List;
import java.util.Map;

public interface ProjectPublicService  {

    List<ProjectPublic> findByPurchaseNumber(String purchaseNumber);

    List<ProjectPublic> findBySelectionMode(String selectionMode);

    /**
     * 初始化发布表信息
     * @return
     */
    Map<String, Object> index();


    /**
     * 对发布的项目进行保存
     * @param
     */
    String saveProjectPublic() throws Exception;


    /**
     * 根据中介事项生成项目信息保存在草稿箱中
     * @param pushRegisterVO
     * @return
     * @throws Exception
     */
    String saveProjectPublicByAgencyItem(PushRegisterVO pushRegisterVO) throws  Exception;


    /**
     * 查询发布信息
     * @param page
     * @param params
     * @return
     */
    List<ProjectPublic> findPageInfo(Page page, Map<String,Object> params);


    /**
     * 统计页数
     * @param params
     * @return
     */
    Integer countNum (Map<String,Object> params);


    /**
     * 根据id查询详情
     * @param id
     * @return
     */
    ProjectPublic findById(String id);

    /**
     * 草稿列表
     * @return
     */
    ProjectPublicPageVO draftPage(ProjectPublicPageVO projectPublicPageVO);


    /**
     * 更新发布信息
     * @param projectPublicVO
     * @throws Exception
     */
    void update(ProjectPublicVO projectPublicVO) throws Exception;

    /**
     * 我发布的项目
     * @param projectPublicPageVO
     * @return
     */
    ProjectPublicPageVO findByEntrustId(ProjectPublicPageVO projectPublicPageVO);

    List<ProjectPublic> findListByEntrustId(String entrustId);

    /**
     * 查询所有已被删除的项目信息用于恢复操作
     * @param entrustId
     * @return
     */
    List<ProjectPublic> findDeleteList(String entrustId);



    /**
     * 删除
     * @param projectPublic
     */
    void delete(ProjectPublic projectPublic);

    /**
     * 恢复操作
     * @param projectPublic
     */
    void reset(ProjectPublic projectPublic);

    /**
     * 选取的项目
     * @param projectPublicPageVO
     * @return
     */
    ProjectPublicPageVO selectedProject(ProjectPublicPageVO projectPublicPageVO);

    /**
     * 过期项目
     * @param projectPublicPageVO
     * @return
     */
    ProjectPublicPageVO expireProject(ProjectPublicPageVO projectPublicPageVO);

    /**
     * 查询可选择的发布的项目
     * @param projectPublicPageVO
     * @return
     */
    ProjectPublicPageVO queryOptionalProject(ProjectPublicPageVO projectPublicPageVO);

    /**
     * 查询中标的项目
     * @param projectPublicPageVO
     * @return
     */
    ProjectPublicPageVO queryWinBidProject(ProjectPublicPageVO projectPublicPageVO);

    /**
     * 查询完结的项目
     * @param projectPublicPageVO
     * @return
     */
    ProjectPublicPageVO queryFinishProject(ProjectPublicPageVO projectPublicPageVO);


    /**
     * 查询条件接口
     * @return
     */
    Map<String, Object> queryCriteria();


    /**
     * 批量删除
     * @param ids
     * @throws Exception
     */
    void batchDelete(List<String> ids) throws Exception;

    /**
     * 查询具体的文件信息
     * @param fileId
     * @return
     */
    FileEntity findFileById(String fileId);

    /**
     * 选取项目
     */
    void selectAgency(ProjectPublic projectPublic,String inviteId) throws  Exception;

    /**
     * 随机抽取校验
     */
    Map<String,String> randomSelectCheck(ProjectPublic projectPublic);

    /**
     * 更新逾期的项目
     */
    void expireProject(ProjectPublic projectPublic);

    /**
     * 更新项目状态
     */
    void updateProjectState(ProjectPublic projectPublic) throws  Exception;

    /**
     * 完结项目
     * @param projectId
     */
    void finishProject(String projectId) throws Exception;

    /**
     * 查询所有审核通过的竞价项目
     * @return
     */
    List<ProjectPublic> findPriceCompeteProject();

    /**
     * 查询所有审核通过的随机项目
     * @return
     */
    List<ProjectPublic> getRandomProjects();

    /**
     * 查询所有审核通过的随机选取项目
     * @return
     */
    List<ProjectPublicVO> findRandomSelectProject(ProjectPublicPageVO projectPublicPageVO);

    /**
     * 查询随机选取项目的个数分页处理
     * @return
     */
    Integer countRandomSelectProject(ProjectPublicPageVO projectPublicPageVO);


    /**
     * 业务成交公告(传入不同state,获取不同状态的业务列表)
     * @return
     */
    ProjectPublicPageVO projectNotice(ProjectPublicPageVO projectPublicPageVO,String state);

    /**
     * 业务成交详细信息
     * @param projectId
     * @return
     */
    BusinessNoticeDetailVO projectNoticeDetail(String projectId,String state);

    /**
     * 项目需求公告
     * @param projectPublicPageVO
     * @return
     */
    ProjectPublicPageVO projectRequire(ProjectPublicPageVO projectPublicPageVO);

    /**
     * 项目信息
     * @param page
     * @param params
     * @return
     */
    Page<ProjectPublic> projectPublicInfos(Page page,Map<String,Object> params);


    /**
     * 根据机构id 查询正在进行的项目
     * @param agencyId
     * @return
     */
    List<ProjectPublic> projectsInProgressByAgency(String agencyId);


    /**
     * 根据委托方 查询正在进行的项目
     * @param entrustId
     * @return
     */
    List<ProjectPublic> projectsInProgressByentrust(String entrustId);

    /**
     * 更新项目的基本信息
     * @param projectPublic
     */
    void updateInfo(ProjectPublic projectPublic) throws Exception;

    /**
     * 发布的项目数量
     * @param keyWord
     * @return
     */
    Integer projectPublishNum(String keyWord);

    /**
     * 选取项目数量
     * @param keyWord
     * @return
     */
    Integer projectSelectedNum(String keyWord);

    /**
     * 签约项目
     * @param keyWord
     * @return
     */
    Integer signProjectNum(String keyWord);

    /**
     * 完结项目
     * @param keyWord
     * @return
     */
    Integer finishProjectNum(String keyWord);

    /**
     * 签约项目
     * @param projectPublicVO
     * @throws Exception
     */
    void signProject (ProjectPublicVO projectPublicVO) throws Exception;


    /**
     * 推迟项目报名时间
     * @param projectPublic
     */
    void delayProject(ProjectPublic projectPublic) throws Exception;


    /**
     * 改变项目状态为直接选取
     * @param projectPublic
     * @throws Exception
     */
    void changeDirect(ProjectPublic projectPublic) throws Exception;


    /**
     * 对逾期的项目信息进行修改
     * @param projectPublicVO
     */
    void modifyInfo(ProjectPublicVO projectPublicVO) throws Exception ;

    /**
     * 根据条件查询
     */
    List<ProjectPublic> queryByParams(Map<String,Object> params);
}
