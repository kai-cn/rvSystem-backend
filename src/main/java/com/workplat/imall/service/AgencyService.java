package com.workplat.imall.service;

import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyReviewInfo;
import com.workplat.imall.vo.AgencyBaseListVO;
import com.workplat.imall.vo.AgencyBasePageVO;
import com.workplat.imall.vo.AgencyBaseVO;

import java.util.List;
import java.util.Map;

public interface AgencyService {

    /**
     * 展示注册页面上的数据
     * @return
     */
    Map<String,Object> showEditInfo();

    AgencyBase save(AgencyBaseVO agencyBaseVO);

    void update(AgencyBaseVO agencyBaseVO) throws Exception;

    AgencyBase findById(String id);

    AgencyBasePageVO findPageInfo(AgencyBasePageVO agencyBasePageVO);

    List<AgencyBaseListVO> findList();


    AgencyBaseVO findDetailById(AgencyBaseVO agencyBaseVO);


    /**
     * 进驻机构数量
     * @return
     */
    Integer registerNum();

    /**
     * 用于审核页面
     * @param page
     * @param params
     * @return
     */
    Page<AgencyBase> findPageInfo(Page page, Map<String,Object> params);


    Integer countNum (Map<String,Object> params);

    /**
     * 统计该中介机构下没有通过审核的机构或者资质
     * @param params
     * @return
     */
    Integer queryNum(Map<String,Object> params);

    void changeState(AgencyBase agencyBase);

    Integer queryOperationAuth(Map<String,Object> params);

    /**
     * 展示可供选择的中介机构
     * @param agencyBasePageVO
     * @return
     */
    AgencyBasePageVO showSelectAgency(AgencyBasePageVO agencyBasePageVO);

    /**
     * 展示可供选择的中介机构集合
     * @param params
     * @return
     */
    List<AgencyBase> selectAgencyList(Map<String,Object> params);

    /**
     * 查询所有机构信息
     */
    List<AgencyBase> findAllList();


    /**
     * 查询项目下报名的机构
     * @param params
     * @return
     */
    List<AgencyBaseVO> signUpAgencys(Map<String,Object> params);


    /**
     * 只更新机构的基础信息
     * @param agencyBase
     */
    void saveAgencyInfo(AgencyBase agencyBase);

    /**
     * 只更新机构的基础信息
     * @param agencyBase
     */
    void updateAgencyInfo(AgencyBase agencyBase);

    /**
     * 一个项目下参加机构的数量
     * @param projectId
     * @return
     */
    Integer joinAgencysNum(String projectId);

    /**
     * 一个项目下参加机构的列表
     * @param projectId
     * @return
     */
    List<AgencyBaseVO> joinAgencys(String projectId);

    /**
     * 删除机构及下面的所有信息
     */
    void deleteAgency(AgencyBase agencyBase);

    /**
     * 条件查询列表
     * @param params
     * @return
     */
    List<AgencyBase> queryForList(Map<String,Object> params);


    List<AgencyBase> findByAgencyReviewInfo(AgencyReviewInfo agencyReviewInfo);


}
