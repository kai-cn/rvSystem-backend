package com.workplat.base.parser;/**
 * Created by atlantisholic on 2019/4/2.
 */

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;

/**
 * @ClassName ConditionComplex
 * @Description TODO
 * @Author 郁晓勇
 * @Date 2019/4/2 14:56
 * @Version 1.0.0
 **/
@Setter
@Getter
public class ConditionComplex extends ConditionAnd{

    private List<Condition> conditions = Lists.newArrayList();

    public static ConditionComplex of(Condition... conditions){
        ConditionComplex complexCondition = new ConditionComplex();
        if(conditions == null){
            return complexCondition;
        }
        Arrays.stream(conditions).forEach(condition -> {
            complexCondition.addCondition(condition);
        });
        return complexCondition;
    }

    public ConditionComplex addCondition(Condition condition){
        conditions.add(condition);
        return this;
    }

    public boolean isEmpty(){
        return conditions.isEmpty();
    }

}
