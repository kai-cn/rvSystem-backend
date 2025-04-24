package com.workplat.base.convert;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @Descrption: DO、VO转换基类
 * @Author: zhanghui
 * @Data: 2018/1/6  12:50
 */
public class BaseConverter<DO, VO> {

    protected Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 单个对象转换 DO convert VO
     *
     * @param from  DO 对象
     * @param clazz VO 对象
     * @return
     */
    public VO convert(DO from, Class<VO> clazz) {

        if (from == null) {
            return null;
        }

        VO to = null;

        try {
            to = clazz.newInstance();
        } catch (Exception e) {
            logger.error("初始化对象{}失败.", clazz, e);
        }
        convert(from, to);
        return to;
    }

    /**
     * 批量转换
     *
     * @param fromList
     * @param clazz
     * @return
     */
    public List<VO> convert(List<DO> fromList, Class<VO> clazz) {

        if (CollectionUtils.isEmpty(fromList)) {
            return new ArrayList<>();
        }
        List<VO> toList = new ArrayList<VO>();
        for (DO from : fromList) {
            toList.add(convert(from, clazz));
        }
        return toList;
    }

    /**
     * 属性拷贝方法，有特殊需求时子类覆写此方法
     */
    protected void convert(DO from, VO to) {
        BeanUtils.copyProperties(from, to);
    }
}
