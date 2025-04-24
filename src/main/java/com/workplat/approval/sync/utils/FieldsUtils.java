package com.workplat.approval.sync.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author  Created by chenk on 2017/9/29.
 */
@Slf4j
public class FieldsUtils {
    /**
     * 通过反射，获取bean 中的属性和值
     */
    public static  Map<String,String> getFields(Object object) throws Exception {

        Map<String,String> result= new HashMap<>();
        String columns = "";
        String values = "";
        Field[] fields = object.getClass().getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            String classType = field.getType().toString();
            int lastIndex = classType.lastIndexOf(".");
            classType = classType.substring(lastIndex + 1);

            columns += field.getName() + ",";
            if (field.get(object) != null) {
                if (classType.equalsIgnoreCase("date")) {
                    values += "to_date('" + field.get(object) + "','yyyy-MM-dd'),";
                } else {
                    values += "'" + field.get(object) + "',";
                }
            } else {
                values += "'',";
            }


        }
        if (columns.indexOf(",") > -1) {
            columns = columns.substring(0, columns.length() - 1);
            values = values.substring(0, values.length() - 1);
        }
        result.put("columns",columns);
        result.put("values",values);

        return result;
    }

    /**
     * 通过反射，获取bean 中的属性和值
     */
    public static  Map<String,Object> getFieldsMap(Object object) throws Exception {

        Map<String,Object> result= new HashMap<>();
        Field[] fields = object.getClass().getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            if (field.get(object) != null){
                result.put(field.getName(),field.get(object));
            }else{
                result.put(field.getName(),"");
            }

        }
        return result;
    }

    /**
     * 通过反射，获取bean 中的属性
     */
    public static  <T> List<String> getColumnList(Class<T> cls) throws Exception {
        List<String> columnList = new ArrayList<>();
        Field[] fields = cls.getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            columnList.add(field.getName());
        }

        return columnList;
    }
    /**
     * 通过反射，获取bean 中的属性和类型
     */
    public static  <T> Map getColumnMap(Class<T> cls) throws Exception {
        Map<String,String> columnMap = new HashMap<>(16);
        Field[] fields = cls.getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            columnMap.put(field.getName(),field.getClass().getName());
        }

        return columnMap;
    }

    /**
     * 通过反射给实体赋值
     * @param cls
     * @param params
     * @param <T>
     * @return
     * @throws Exception
     */
    public static <T> T encapsulationResult( Class<T> cls,Map<String,Object> params)throws Exception{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfAll = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        T resultObject = null;
        List<String> columnList = getColumnList(cls);
        //通过反射机制创建一个实例
        resultObject = cls.newInstance();
        Object cols_value = "";
        for(int i = 0; i<columnList.size(); i++){
            String cols_name = columnList.get(i);
            cols_value = "";
            //TODO 考虑属性类型 做类型转换 暂时都定义为String型
            if(params.containsKey(cols_name)) {
                cols_value = params.get(cols_name);

                Field field = cls.getDeclaredField(cols_name);
                //打开javabean的访问权限
                field.setAccessible(true);
                //时间类型转换
                if(field.getType().getName().equals(Date.class.getName())){
                    try {
                        if(cols_value!=null && StringUtils.hasText(cols_value+"")){
                            Date time = (Date)cols_value;
                            time = sdfAll.parse(sdfAll.format(time));
                            field.set(resultObject, time);
                        }
                    } catch (IllegalArgumentException e) {
                        log.info("错误内容:"+cols_value);
                    } catch (IllegalAccessException e) {
                        log.info("错误内容:"+cols_value);
                    }
                }else {
                    field.set(resultObject, cols_value+"");
                }
            }
        }
        return resultObject;
    }

    /**
     * 添加搜索条件
     * @param paramMap
     * @return
     */
    public static String caculateSqlParams(Map<String,Object> paramMap){

        StringBuffer hql = new StringBuffer();
        String sort_ = "";
        for(String key:paramMap.keySet()){

            Object paramString = paramMap.get(key);

            if(key.toLowerCase().startsWith("like(")){
                //like
                String key_ = key.substring(5,key.length()-1);
                hql.append(" and "+key_+" like '%"+paramString+"%'");
            }else if(key.toLowerCase().startsWith("in(")){
                //in
                String key_ = key.substring(3,key.length()-1);
                hql.append(" and "+key_+" in ("+paramString+")");
            }else if(key.toLowerCase().startsWith(">(")){
                String key_ = key.substring(2,key.length()-1);
                hql.append(" and "+key_+" > "+paramString+"");
            }else if(key.toLowerCase().startsWith(">=(")){
                String key_ = key.substring(3,key.length()-1);
                hql.append(" and "+key_+" >="+paramString+"");
            }else if(key.toLowerCase().startsWith("<(")){
                String key_ = key.substring(2,key.length()-1);
                hql.append(" and "+key_+" <"+paramString+"");
            }else if(key.toLowerCase().startsWith("<=(")){
                String key_ = key.substring(3,key.length()-1);
                hql.append(" and "+key_+" <="+paramString+"");
            }else if(key.toLowerCase().startsWith("<>(")){
                String key_ = key.substring(3,key.length()-1);
                hql.append(" and "+key_+" <>"+paramString+"");
            }else if(key.toLowerCase().startsWith("null(")){
                String key_ = key.substring(5,key.length()-1);
                hql.append(" and "+key_+" IS NULL");
            }else if(key.toLowerCase().startsWith("notnull(")){
                String key_ = key.substring(8,key.length()-1);
                hql.append(" and "+key_+" IS NOT NULL");
            }else if(key.toLowerCase().equals("sqlstring")){
                hql.append(" and "+paramString);
            }else if(key.toLowerCase().startsWith("sort(")){
                String key_ = key.substring(5,key.length()-1);
                sort_ = " order by "+key_ +" "+paramString;
            }else{//=
                hql.append(" and "+key+" ='"+paramString+"'");
            }

        }
        String result = hql.toString() + sort_;
        return result;
    }

    /**
     * 添加搜索条件,防止sql 注入
     * @param paramMap
     * @return
     */
    public static List<Object> caculateSqlParamList(Map<String,Object> paramMap){
        Map<String,Object> params = new TreeMap<>();
        List<Object> paramList = new ArrayList<>();
        StringBuffer hql = new StringBuffer();
        String sort_ = "";
        for(String key:paramMap.keySet()){

            Object paramString = paramMap.get(key);

            if(key.toLowerCase().startsWith("like(")){
                //like
                String key_ = key.substring(5,key.length()-1);
                hql.append(" and "+key_+" like '%?%'");
                paramList.add(paramString);
            }else if(key.toLowerCase().startsWith("in(")){
                //in
                String key_ = key.substring(3,key.length()-1);
                hql.append(" and "+key_+" in (?)");
                paramList.add(paramString);
            }else if(key.toLowerCase().startsWith(">(")){
                String key_ = key.substring(2,key.length()-1);
                hql.append(" and "+key_+" > ?");
                paramList.add(paramString);
            }else if(key.toLowerCase().startsWith(">=(")){
                String key_ = key.substring(3,key.length()-1);
                hql.append(" and "+key_+" >=?");
                paramList.add(paramString);
            }else if(key.toLowerCase().startsWith("<(")){
                String key_ = key.substring(2,key.length()-1);
                hql.append(" and "+key_+" <? ");
                paramList.add(paramString);
            }else if(key.toLowerCase().startsWith("<=(")){
                String key_ = key.substring(3,key.length()-1);
                hql.append(" and "+key_+" <=?");
                paramList.add(paramString);
            }else if(key.toLowerCase().startsWith("<>(")){
                String key_ = key.substring(3,key.length()-1);
                hql.append(" and "+key_+" <>?");
                paramList.add(paramString);
            }else if(key.toLowerCase().startsWith("null(")){
                String key_ = key.substring(5,key.length()-1);
                hql.append(" and "+key_+" IS NULL");
            }else if(key.toLowerCase().startsWith("notnull(")){
                String key_ = key.substring(8,key.length()-1);
                hql.append(" and "+key_+" IS NOT NULL");
            }else if(key.toLowerCase().equals("sqlstring")){
                hql.append(" and "+paramString);
            }else if(key.toLowerCase().startsWith("sort(")){
                String key_ = key.substring(5,key.length()-1);
                sort_ = " order by "+key_ +" "+paramString;
            }else{//=
                hql.append(" and "+key+" =?");
                paramList.add(paramString);
            }

        }
        String result = hql.toString() + sort_;
        paramList.add(result);
        return paramList;
    }

    /**
     * 从resultSet中结果封装到map中
     * @param rs
     * @param cls
     * @param <T>
     * @return
     * @throws Exception
     */
    public static <T> Map<String,Object> getResutSetVal(ResultSet rs,Class<T> cls) throws Exception {
        Map<String,Object> resultMap = new HashMap<>();
        Map<String,String> columnMap = getColumnMap(cls);
        for (String column:columnMap.keySet()) {
            //判断是否有索引
            if(rs.findColumn(column)>0) {
                try {
                    if (columnMap.get(column).equals(Date.class.getName())) {
                        resultMap.put(column, rs.getDate(column));
                    } else {
                        Object val = rs.getObject(column) == null ? "" : rs.getObject(column);
                        resultMap.put(column, val);
                    }
                } catch (SQLException e) {
                    log.info(e.toString());
                }
            }
        }
        return resultMap;
    }

    /**
     * createNativeQuery 查询后List<Object> 映射到实体中，需class中字段信息与sql中保持一致
     * @param cls
     * @param list
     * @param <T>
     * @return
     * @throws Exception
     */
    public static <T> List<T> encapsulationObject( Class<T> cls,List list)throws Exception{
        List<String> columnList = FieldsUtils.getColumnList(cls);
        Map<String,Object> map_ = new LinkedHashMap<>();
        List<T> list_ = new ArrayList<>();
        for (Object obj: list) {
            Object[] obj_ = (Object[]) obj;
            int size = obj_.length;
            for (int i = 0; i < columnList.size(); i++) {
                try {
                    if(i<=size){
                        map_.put(columnList.get(i),obj_[i]);
                    }
                } catch (Exception e) {
                    log.error("字段映射时发生错误，可能影响字段对应");
                }
            }
            T resultObject = (T) FieldsUtils.encapsulationResult(cls,map_);
            list_.add(resultObject);
        }
        return list_;

    }


    /**
     * 对比两个相同类型实体哪些值不同
     * @param obj1
     * @param obj2
     * @param ignoreArr
     * @return
     */
    public static Map<String, Object> compareFields(Object obj1, Object obj2, String[] ignoreArr) {
        try{
            Map<String, Object> map = new HashMap<String, Object>();
            List<String> ignoreList = null;
            String columnDesc = "";
            if(ignoreArr != null && ignoreArr.length > 0){
                // array转化为list
                ignoreList = Arrays.asList(ignoreArr);
            }
            // 只有两个对象都是同一类型的才有可比性
            if (obj1.getClass() == obj2.getClass()) {
                Class clazz = obj1.getClass();
                // 获取object的属性描述
                PropertyDescriptor[] pds = Introspector.getBeanInfo(clazz,Object.class).getPropertyDescriptors();
                // 这里就是所有的属性了
                for (PropertyDescriptor pd : pds) {
                    // 属性名
                    String name = pd.getName();
                    // 如果当前属性选择忽略比较，跳到下一次循环
                    if(ignoreList != null && ignoreList.contains(name)){
                        continue;
                    }
                    // 获取自定义属性注解
/*                    Field field = clazz.getDeclaredField(name);
                    OneParamAnnotation param = field.getAnnotation(OneParamAnnotation.class);*/

/*                    if (param!=null){
                        loger.info("-------"+param.value());
                    }else {
                        loger.info("-------无注解");
                    }*/
                    // get方法
                    Method readMethod = pd.getReadMethod();
                    if(null != readMethod.getDeclaredAnnotations()){
                        Annotation[] ano = readMethod.getDeclaredAnnotations();
                    }
                    // 在obj1上调用get方法等同于获得obj1的属性值
                    Object o1 = readMethod.invoke(obj1);
                    // 在obj2上调用get方法等同于获得obj2的属性值
                    Object o2 = readMethod.invoke(obj2);
                    if(o1 instanceof Timestamp){
                        o1 = new Date(((Timestamp) o1).getTime());
                    }
                    if(o2 instanceof Timestamp){
                        o2 = new Date(((Timestamp) o2).getTime());
                    }
                    if(o1 == null && o2 == null){
                        continue;
                    }else if(o1 == null && o2 != null){
                        map.put(name, "");
                        continue;
                    }
                    // 比较这两个值是否相等,不等就可以放入map了
                    if (!o1.equals(o2)) {
                        map.put(name, "");
                    }
                }
            }
            return map;
        }catch(Exception e){
            log.info(e.toString());
            return null;
        }
    }

}
