package com.workplat.base.parser;/**
 * Created by atlantisholic on 2018/9/28.
 */

import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Pageable;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @ClassName HqlQueryBuilder
 * @Description TODO
 * @Author 郁晓勇
 * @Date 2018/9/28 21:32
 * @Version 1.0.0
 **/
public class HqlQueryBuilder {

    private final String SQL_STRING = "SQLSTRING";

    private final Pattern pattern = Pattern.compile("(.+)\\((.+)\\)", Pattern.CASE_INSENSITIVE);

    private final Map<String, String> operatorMap = ImmutableMap.<String, String>builder()
            .put("LIKE", "like")
            .put("NOT_LIKE", "not like")
            .put("CONTAIN", "like")
            .put("NOT_CONTAIN", "not like")
            .put("START", "like")
            .put("NOT_START", "not like")
            .put("END", "like")
            .put("NOT_END", "not like")
            .put("EQ", "=")
            .put("NOT_EQ", "<>")
            .put("IN", "in")
            .put("NOT_IN", "not in")
            .put("GT", ">")
            .put("GTE", ">=")
            .put("LT", "<")
            .put("LTE", "<=")
            .put("NULL", "is null")
            .put("NOT_NULL", "is not null").build();

    private EntityManager entityManager;

    public HqlQueryBuilder(){}

    public HqlQueryBuilder(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public TypedQuery<Long> buildCountQuery(Class clazz, Map<String, Object> dslParamMap) {
        StringBuffer hql = new StringBuffer("select count(*) from " + clazz.getSimpleName() + " t1 ");
        List<Condition> conditions = getQueryConditions(dslParamMap);
        String whereFragment = buildHQLWhereFragment(conditions);
        TypedQuery<Long> query = entityManager.createQuery(hql.toString() + whereFragment, Long.class);
        setQueryParameters(query, conditions);
        return query;
    }

    public Query buildListQuery(Class clazz, Map<String, Object> dslParamMap, Pageable pageable) {
        StringBuffer hql = new StringBuffer("from " + clazz.getSimpleName() + " t1 ");
        List<Condition> conditions = getQueryConditions(dslParamMap);
        String whereFragment = buildHQLWhereFragment(conditions);
        String orderFragment = buildHQLOrderFragment(pageable);
        Query query = entityManager.createQuery(hql.toString() + whereFragment + orderFragment);
        setQueryParameters(query, conditions);
        if (pageable != null) {
            return query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize()).setMaxResults(pageable.getPageSize());
        }
        return query;
    }

    /**
     * 设置查询参数
     * @param query
     * @param conditions
     */
    private void setQueryParameters(Query query, List<Condition> conditions){
        conditions.forEach( condition -> setQueryParameter(query, condition));
    }

    private void setQueryParameter(Query query, Condition condition){
        if(condition instanceof ConditionComplex){
            ((ConditionComplex) condition).getConditions().forEach(subcondition -> {
                setQueryParameter(query, subcondition);
            });
            return;
        }
        //如果是sqlstring则特殊处理
        if(StringUtils.equalsIgnoreCase(condition.getOperator(), SQL_STRING) && condition.getValue() instanceof SqlString){
            SqlString string = (SqlString)condition.getValue();
            string.getParams().forEach((key, value) -> query.setParameter(key, value));
        }
        if (condition.getPlaceholder() != null) {
            query.setParameter(condition.getPlaceholder(), condition.getValue());
        }
    }

    private String buildHQLOrderFragment(Pageable pageable){
        if(pageable == null || pageable.getSort() == null){
            return "";
        }
        String buffer = "";
        StringBuilder hql = new StringBuilder(buffer);
        pageable.getSort().forEach( ( order ) -> {
            if(hql.toString().isEmpty()) {
                hql.append(order.getProperty() + " " + order.getDirection().name());
            }else{
                hql.append("," + order.getProperty() + " " + order.getDirection().name());
            }
        });
        if(hql.toString().isEmpty()){
            return "";
        }
        return " order by " + hql.toString();
    }

    private String buildHQLWhereFragment(List<Condition> conditions){
        int i = 0;
        StringBuilder hql = new StringBuilder();
        for(Condition condition: conditions){
            appendCondition(condition, hql, i++);
        }
        if(StringUtils.isEmpty(hql.toString())){
            return "";
        }
        return "where " + hql.toString();
    }

    /**
     * 处理复合条件
     * @param conditions
     * @param paramIndex
     * @return
     */
    private String processComplexConditions(List<Condition> conditions, int paramIndex){
        int i = 0;
        StringBuilder hql = new StringBuilder();
        if(paramIndex > 0){
            hql.append(" and ");
        }
        hql.append(" (");
        for (Condition condition : conditions) {
            appendCondition(condition, hql, (paramIndex+1)*100 + i++);
        }
        hql.append(") ");
        return hql.toString();
    }

    private StringBuilder appendCondition(Condition condition, StringBuilder hql, int paramIndex){
        //处理复合条件
        if(condition instanceof ConditionComplex){
            hql.append(processComplexConditions(((ConditionComplex) condition).getConditions(), paramIndex));
            return hql;
        }
        //处理单一条件
        String logical;
        if(condition instanceof ConditionAnd){
            logical = " and ";
        }else{
            logical = " or ";
        }
        if(paramIndex % 100 == 0){
            logical = " ";
        }
        if(condition.getValue() == null
                && !StringUtils.equalsIgnoreCase(condition.getOperator(), "NULL")
                && !StringUtils.equalsIgnoreCase(condition.getOperator(), "NOT_NULL")) {
            return hql;
        }

        String placeholder = "parameter" + paramIndex;
        switch(condition.getOperator()){
            case "CONTAIN":
            case "NOT_CONTAIN":
            case "START":
            case "NOT_START":
            case "END":
            case "NOT_END":
            case "LIKE":
            case "NOT_LIKE":
            case "EQ":
            case "NOT_EQ":
            case "IN":
            case "NOT_IN":
            case "GT":
            case "GTE":
            case "LT":
            case "LTE":
                hql.append(logical + condition.getParamName() + " " + operatorMap.get(condition.getOperator()) + " :" + placeholder);
                condition.setPlaceholder(placeholder);
                break;
            case "NULL":
            case "NOT_NULL":
                hql.append(logical + condition.getParamName() + " " + operatorMap.get(condition.getOperator()));
                break;
            case SQL_STRING:
                if(condition.getValue() instanceof SqlString){
                    SqlString string = (SqlString)condition.getValue();
                    hql.append(logical + string.getSqlstring());
                }else {
                    hql.append(logical + condition.getValue());
                }
                break;
            default:
                break;
        }
        return hql;
    }

    /**
     * 解析查询条件表达式
     * @param dslParamMap
     * @return
     */
    private List<Condition> getQueryConditions(Map<String, Object> dslParamMap){
        List<Condition> conditions = new ArrayList<>(8);
        for(String key: dslParamMap.keySet()){
            Condition condition = processMapKey(key, dslParamMap.get(key));
            if(condition != null) {
                conditions.add(condition);
            }
        }
        return conditions;
    }

    /**
     * 处理单个条件
     * @param mapKey
     * @param value
     * @return
     */
    private Condition processMapKey(String mapKey, Object value){
        //处理sqlstring
        if(StringUtils.equalsIgnoreCase(SQL_STRING, mapKey)){
            return new ConditionAnd(SQL_STRING, SQL_STRING, value);
        }
        String logical = "AND";
        String[] keys = StringUtils.split(mapKey);
        //处理单一条件
        if(keys.length == 1){
            return processSingleKey(mapKey, value, logical);
        }
        //处理复合条件
        ConditionComplex conditionComplex = new ConditionComplex();
        for (String key : keys) {
            if(key.toUpperCase().equals("AND") || key.toUpperCase().equals("OR")){
                logical = key.toUpperCase();
                continue;
            }
            Condition condition = processSingleKey(key, value, logical);
            if(condition != null){
                conditionComplex.addCondition(condition);
            }
        }
        if(conditionComplex.isEmpty()){
            return null;
        }
        return conditionComplex;
    }

    private Condition processSingleKey(String key, Object value, String logical){
        Matcher matcher = pattern.matcher(key);
        if(matcher.groupCount() != 2 || !matcher.find()){
            return null;
        }
        String paramName = matcher.group(2);
        String operator = matcher.group(1).toUpperCase();
        switch(operator){
            case "CONTAIN":
            case "NOT_CONTAIN":
                value = "%" + value + "%";
                break;
            case "START":
            case "NOT_START":
                value = value + "%";
                break;
            case "END":
            case "NOT_END":
                value = "%" + value;
                break;
            default:
                break;
        }
        if("AND".equals(logical)){
            return new ConditionAnd(paramName, operator, value);
        }else{
            return new ConditionOr(paramName, operator, value);
        }
    }

}
