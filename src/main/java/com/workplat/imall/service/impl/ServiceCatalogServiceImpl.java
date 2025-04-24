package com.workplat.imall.service.impl;

import com.workplat.imall.service.AgencyQualificationService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.service.ServiceCatalogService;
import com.workplat.imall.vo.QualificationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class ServiceCatalogServiceImpl implements ServiceCatalogService {


    @Autowired
    private QualificationCategoryService qualificationCategoryService;
    @Autowired
    private AgencyQualificationService agencyQualificationService;

    @Override
    public List<QualificationVO> showAllCatalog() {
        return qualificationCategoryService.getAllRootQualifications();
    }
}
