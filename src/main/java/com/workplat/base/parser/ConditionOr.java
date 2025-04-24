package com.workplat.base.parser;/**
 * Created by atlantisholic on 2019/4/2.
 */

/**
 * @ClassName ConditionOr
 * @Description TODO
 * @Author 郁晓勇
 * @Date 2019/4/2 14:55
 * @Version 1.0.0
 **/
public class ConditionOr extends Condition{

    public ConditionOr(){}

    public ConditionOr(String paramName, String operator, Object value) {
        this.setParamName(paramName);
        this.setOperator(operator);
        this.setValue(value);
    }

}
