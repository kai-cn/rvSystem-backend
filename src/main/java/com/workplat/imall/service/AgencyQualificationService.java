package com.workplat.imall.service;


import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyQualification;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.vo.AgencyQualificationVO;

import java.util.List;
import java.util.Map;

public interface AgencyQualificationService {

    /**
     * 初始化页面时所需要展示的数据
     */
    Map<String,Object> showInitData();

    /**
     * 保存资质信息
     * @param agencyQualificationVO
     */
    void save(AgencyQualificationVO agencyQualificationVO);

    /**
     * 更新机构资质信息
     * @param agencyQualificationVO
     */
    void update(AgencyQualificationVO agencyQualificationVO) throws Exception;

    void update(AgencyQualification agencyQualification);

    /**
     * 逻辑删除资质信息
     * @param agencyQualificationVO
     * @throws Exception
     */
    void delete(AgencyQualificationVO agencyQualificationVO) throws Exception;

    /**
     * 逻辑删除资质信息
     * @throws Exception
     */
    void delete(AgencyQualification agencyQualification) ;

    /**
     * 查询资质的详细信息
     * @param agencyQualificationVO
     * @return
     */
    AgencyQualificationVO findById(AgencyQualificationVO agencyQualificationVO);

    AgencyQualification findById(String id);

    /**
     * 用于显示授权服务类型
     * @param agencyQualificationVOs
     * @return
     */
    Map<String,List<Qualification>> serviceTypeList(List<AgencyQualificationVO> agencyQualificationVOs);

    /**
     * 更具机构id查询相关的资质信息
     * @param agencyQualificationVO
     * @return
     */
    List<AgencyQualificationVO> findByAgencyId(AgencyQualificationVO agencyQualificationVO);

    List<AgencyQualification> findByAgencyId(String agencyId);

    List<String> findAgencyIdByBureauCode(String bureauCode);


    /**
     * 根据条件查询资质信息
     */
    List<AgencyQualification> queryForParams(Map<String,Object> params);

    List<AgencyQualificationVO> queryForStarRating(Page page, Map<String,Object> params);

    int queryForStarRatingCount(Map<String, Object> params);

    List<String> findAllAgencyId();
}
