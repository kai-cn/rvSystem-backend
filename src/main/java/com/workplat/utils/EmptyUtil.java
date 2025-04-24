package com.workplat.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.io.Serializable;
import java.util.Collection;

/**
 * 非空判断工具类
 *
 * @author RuwenZhang
 * @version 1.0.0
 * @description EmptyUtil
 * @since 2022/3/25 14:41
 */
public class EmptyUtil implements Serializable {

    /**
     * Object为null判断
     *
     * @param obj
     * @return 为null返回true
     */
    public static boolean isNull(Object obj) {
        return obj == null;
    }

    /**
     * Object非null判断
     *
     * @param obj
     * @return
     */
    public static boolean isNotNull(Object obj) {
        return !isNull(obj);
    }

    /**
     * String,StrBuilder,StringBuffer为空判断
     *
     * @param cs
     * @return true:为null或空或\t或\n或空格
     */
    public static boolean isEmpty(CharSequence cs) {
        int strLen;
        //长度不为0且至少含有一个非空字符，即返回true
        if (cs != null && (strLen = cs.length()) != 0) {
            for (int i = 0; i < strLen; ++i) {
                //如果是连续空格，或空格与换行符的组合，也是空
                if (!Character.isWhitespace(cs.charAt(i))) {
                    return false;
                }
            }
            return true;
        } else {
            return true;
        }
    }

    /**
     * String,StrBuilder,StringBuffer不为空判断
     *
     * @param cs
     * @return
     */
    public static boolean isNotEmpty(CharSequence cs) {
        return !isEmpty(cs);
    }

    /**
     * 集合类是否为空判断
     *
     * @param collection
     * @return
     */
    public static boolean isEmpty(Collection<?> collection) {
        return isNull(collection) || collection.isEmpty();
    }

    /**
     * 获取集合类是否不为空
     *
     * @param collection
     * @return
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }

    /**
     * json集合为空判断
     *
     * @param jsonArray
     * @return
     */
    public static boolean isEmpty(JSONArray jsonArray) {
        return isNull(jsonArray) || jsonArray.isEmpty();
    }

    /**
     * json集合非空判断
     *
     * @param jsonArray
     * @return
     */
    public static boolean isNotEmpty(JSONArray jsonArray) {
        return !isEmpty(jsonArray);

    }

    /**
     * json对象是否为空判断
     *
     * @param jsonObject
     * @return
     */
    public static boolean isEmpty(JSONObject jsonObject) {
        return isNull(jsonObject) || jsonObject.isEmpty();
    }

    /**
     * json对象非为空判断
     *
     * @param jsonObject
     * @return
     */
    public static boolean isNotEmpty(JSONObject jsonObject) {
        return !isEmpty(jsonObject);

    }
}
