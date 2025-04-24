package com.workplat.imall.service;

import com.workplat.imall.entity.BaseInfoDirectory;

import java.util.List;

public interface BaseInfoDirectoryService {

    List<BaseInfoDirectory> findByBaseInfoId(String baseInfoId);

    /**
     * 保存baseInfoDirectory实体
     * @param baseInfoDirectory
     */
    void save(BaseInfoDirectory baseInfoDirectory);


    BaseInfoDirectory findById(String id);
}
