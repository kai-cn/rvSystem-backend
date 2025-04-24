package com.workplat.utils;/**
 * Created by atlantisholic on 2019/2/15.
 */

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;

/**
 * @ClassName BeanUtils
 * @Description TODO
 * @Author 郁晓勇
 * @Date 2019/2/15 10:25
 * @Version 1.0.0
 **/
@Slf4j
public final class BeanUtils {

    private BeanUtils(){}

    /**
     * 拷贝指定属性到另一个对象
     * @param source
     * @param target
     * @param properties
     */
    public static void copyProperties(Object source, Object target, String...properties){
        if(ArrayUtils.isEmpty(properties)){
            try {
                PropertyUtils.copyProperties(target, source);
            } catch (Exception e) {}
            return;
        }
        Arrays.stream(properties).forEach(property -> {
            try {
                Object value = PropertyUtils.getProperty(source, property);
                PropertyUtils.setProperty(target, property, value);
            }catch(Exception ex){}
        });
    }
}
