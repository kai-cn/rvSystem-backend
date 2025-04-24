package com.workplat.cache;

import com.workplat.approval.base.SessionModel;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/1/20  11:57
 */
public class CacheOrg {
    /**
     * 组织架构数据字典
     */
    public static Map<String,SessionModel> orgMap = new LinkedHashMap<>(16);

    /**
     * 部门集合（部门缩写）
     */
    public static Map<String,String> bureauMap = new LinkedHashMap(16);

    /**
     * 部门集合（部门全拼）
     */
    public static Map<String,String> bureauFullNameMap = new LinkedHashMap<>(16);

    /**
     * 部门区域（）
     */
    public static Map<String,String> bureauArea = new LinkedHashMap<>(16);
}
