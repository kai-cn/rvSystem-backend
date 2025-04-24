package com.workplat.imall.service;

import com.workplat.imall.entity.AuthorizedPersonnel;
import com.workplat.imall.vo.AuthPersonnelVO;

import java.util.Map;

public interface AuthPersonnelService {

    /**
     * 初始化页面时需要加载的数据
     * @return
     */
    Map<String, Object> initIndex();

    /**
     * 保存填写的信息
     * @param authPersonnelVO
     */
    void save(AuthPersonnelVO authPersonnelVO);

    /**
     * 更新授权人信息
     * @param authPersonnelVO
     */
    void update(AuthPersonnelVO authPersonnelVO) throws Exception;

    /**
     * 逻辑删除授权人信息
     * @param authPersonnelVO
     */
    void delete(AuthPersonnelVO authPersonnelVO) throws Exception;

    void delete(AuthorizedPersonnel authorizedPersonnel) ;


}
