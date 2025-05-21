package com.workplat.imall.service;

import com.workplat.imall.entity.TechnicianPersonnel;
import com.workplat.imall.vo.TechnicianPersonnelVO;


public interface TechnicianPersonnelService {

    /**
     * 保存填写的信息
     * @param technicianPersonnelVO
     */
    void save(TechnicianPersonnelVO technicianPersonnelVO);

    /**
     * 更新技术人员信息
     * @param technicianPersonnelVO
     */
    void update(TechnicianPersonnelVO technicianPersonnelVO) throws Exception;

    /**
     * 逻辑删除技术人员信息
     * @param technicianPersonnelVO
     */
    void delete(TechnicianPersonnelVO technicianPersonnelVO) throws Exception;

    void delete(TechnicianPersonnel technicianPersonnel) ;


}
