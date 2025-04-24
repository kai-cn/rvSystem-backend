package com.workplat.base.parser;/**
 * Created by atlantisholic on 2019/4/2.
 */

import lombok.Getter;
import lombok.Setter;

/**
 * @ClassName Condition
 * @Description TODO
 * @Author 郁晓勇
 * @Date 2019/4/2 14:53
 * @Version 1.0.0
 **/
@Setter
@Getter
public abstract class Condition {

    /**
     *参数路径
     */
    private String paramName;
    /**
     * 操作符
     */
    private String operator;
    /**
     * 参数值
     */
    private Object value;
    /**
     * 参数占位符，默认值为空，只有在用到时才不为空
     */
    private String placeholder;

    @Override
    public String toString() {
        return "Condition{" +
                "paramName='" + paramName + '\'' +
                ", operator='" + operator + '\'' +
                ", value=" + value +
                '}';
    }

}
