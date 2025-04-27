package com.workplat.approval.imall.service.impl;

import com.google.common.collect.Maps;
import com.workplat.approval.imall.service.AgencyQualificationServiceYs;
import com.workplat.imall.dao.AgencyQualificationDao;
import com.workplat.imall.entity.AgencyMaterialDirectory;
import com.workplat.imall.entity.AgencyQualification;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.service.AgencyMaterialDirectoryService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.vo.QualificationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AgencyQualificationServiceYsImpl implements AgencyQualificationServiceYs {

    public static final String QUALIFICATION_REGISTRATION = "2";

    //需要补全信息标识
    public static final String COMPLETION = "1";

    //已经补全信息标识
    public static final String HAS_COMPLETED = "0";

    @Autowired
    private QualificationCategoryService qualificationCategoryService;

    @Autowired
    private AgencyMaterialDirectoryService agencyMaterialDirectoryService;
    @Autowired
    private AgencyQualificationDao agencyQualificationDao;

    /**
     * 初始化页面时所需要展示的数据
     */
    @Override
    public Map<String, Object> showInitData() {
        Map<String,Object> result = Maps.newLinkedHashMap();
        //资质类型
        List<Qualification> qualifications = qualificationCategoryService.findAllRootQualifications();
        List<QualificationVO> qualificationVOS = new ArrayList<>();
        qualifications.forEach(e->{
            QualificationVO qualificationVO = Convert.convertQualificationVO(e);
            qualificationVOS.add(qualificationVO);
        });
        //材料目录
        Map<String,Object> params= new HashMap<>(16);
        params.put("pageType",QUALIFICATION_REGISTRATION);
        List<AgencyMaterialDirectory> agencyMaterialDirectoryList = agencyMaterialDirectoryService.findList(params);
        //资质等级
//        Map<String,String> qualificationLevel = CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL);
//        qualificationLevel.remove("6");
//        result.put("qualificationLevel",qualificationLevel);
        result.put("qualifications",qualificationVOS);
        result.put("agencyMaterialDirectoryList",agencyMaterialDirectoryList);
        return result;
    }

    @Override
    public void save(AgencyQualification agencyQualification) {
        agencyQualificationDao.save(agencyQualification);
    }

    @Override
    public void update(AgencyQualification agencyQualification) {
        agencyQualificationDao.update(agencyQualification);
    }

    @Override
    public List<AgencyQualification> findByAgencyId(String agencyId) {
        Map<String,Object> map = new HashMap<>();
        map.put("agency_id",agencyId);
        map.put("is_deleted",false);
        return agencyQualificationDao.queryForList(map);
    }
}
