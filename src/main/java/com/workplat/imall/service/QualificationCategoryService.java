package com.workplat.imall.service;

import com.workplat.imall.entity.Qualification;
import com.workplat.imall.vo.QualificationVO;

import java.util.List;

public interface QualificationCategoryService {


    List<Qualification> findAllList();

    String getMaxLevelCode();

    void save(Qualification qualification);

    void edit(Qualification qualification);

    Qualification findByLevelCode(String levelCode);

    Qualification findByLevelCodeForQuery(String levelCode);

    void delete(String levelCode);

    String autoIncreateStore();

    Qualification findById(String id);


    /**
     * 查询根节点
     */
    List<Qualification> findAllRootQualifications();


    /**
     * 查询有机构的栏目节点
     */
    List<QualificationVO> getAllRootQualifications();

    /**
     * 查询根节点根据关键字
     */
    List<Qualification> findAllRootQualifications(String keyWork);


    /**
     * 查询选中节点及其子节点
     * @param levelCode
     * @return
     */
    List<Qualification> findListByLevelCode(String levelCode);


    /**
     * 资质要求数据拼接
     * @param qualification
     * @return
     */
    List<String> qualificationRequire(Qualification qualification);



}
