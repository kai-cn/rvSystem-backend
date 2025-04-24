package com.workplat.base.convert;

import com.workplat.utils.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName PlatConverter
 * @Description
 * @Author 张淳
 * @Date 2021/7/19 17:18
 * @Version 1.0.0
 **/
@Component
public class PlatConverter<S, T> {

    public T convert(S s, Class<T> clazz) {

        if (s == null) {
            return null;
        }
        T t = null;
        try {
            t = clazz.newInstance();
        } catch (Exception ignore) {
        }
        BeanUtils.copyProperties(s, t);
        return t;
    }

    /**
     * @param sList
     * @return
     */
    public List<T> convertList(List<S> sList, Class<T> clazz) {
        List<T> tList = new ArrayList();
        sList.forEach(s -> {
            tList.add(convert(s, clazz));
        });
        return tList;
    }
}