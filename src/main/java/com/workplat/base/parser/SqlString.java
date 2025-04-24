package com.workplat.base.parser;

import com.google.common.collect.Maps;
import lombok.Data;

import java.util.Map;

/**
 * @ClassName SqlString
 * @Description TODO
 * @Author yuxiaoyong
 * @Date 2021/6/29 11:17
 * @Version V1.0
 **/
@Data
public class SqlString {

    /** sqlstring字符串 */
    private String sqlstring;
    /** sqlstring中用到的参数信息 */
    private Map<String, Object> params;

    /**
     * 带参数的sqlstring
     * @param sqlstring
     * @param params
     * @return
     */
    public static SqlString of(String sqlstring, Map<String, Object> params){
        SqlString string = new SqlString();
        string.setSqlstring(sqlstring);
        string.setParams(params);
        return string;
    }

    /**
     * 不带参数的sqlstring
     * @param sqlstring
     * @return
     */
    public static SqlString of(String sqlstring){
        SqlString string = new SqlString();
        string.setSqlstring(sqlstring);
        string.setParams(Maps.newHashMap());
        return string;
    }

}
