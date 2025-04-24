package com.workplat.imall.service;

import com.workplat.imall.vo.QualificationVO;

import java.util.List;

public interface ServiceCatalogService {

    /**
     * 显示所有根资质
     * @return
     */
    List<QualificationVO> showAllCatalog();

}
