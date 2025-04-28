package com.workplat.approval.manage.system;

import com.workplat.approval.entity.PlatformProperties;

import java.util.List;
import java.util.Map;

/**
 * @Descrption: 平台系统参数设置
 * @Author: zhanghui
 * @Data: 2018/2/8  10:30
 */
public interface PlatformPropertiesService {

    /**
     * 添加参数
     * @param properties
     */
    void addProperties(PlatformProperties properties);

    /**
     * 删除参数
     * @param id
     */
    void removeProperties(String id);

    /**
     * 参数集合
     * @param params
     * @return
     */
    List<PlatformProperties> listProperties(Map<String,Object> params);

    /**
     * 根据ID 查询
     * @param id
     * @return
     */
    PlatformProperties findById(String id);

    /**
     * 编辑参数
     * @param properties
     */
    void updateProperties(PlatformProperties properties);
}
