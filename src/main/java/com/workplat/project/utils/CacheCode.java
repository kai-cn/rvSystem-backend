package com.workplat.project.utils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author 顾俊杰
 * @ClassName CacheCode
 * @Description 验证码本地缓存
 * @Date 2020/3/18 9:51
 * @Version 1.0.0
 **/
public class CacheCode {

    /**
     * 登录验证码<时间戳/验证码>
     */
    public static Map<String,String> codeMap = new LinkedHashMap(16);

}
