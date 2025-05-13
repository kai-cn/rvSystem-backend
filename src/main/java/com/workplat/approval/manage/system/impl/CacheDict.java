package com.workplat.approval.manage.system.impl;

import com.workplat.approval.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.text.CollationKey;
import java.text.Collator;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 缓存系统数据字典项
 * 如果不是用在List页面中其实数据字典无需缓存
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-21 9:35
 **/
@Component
public class CacheDict {

    @Autowired
    private RedisUtil redisUtil;

    private static RedisUtil redisUtilStatic;

    @PostConstruct
    public void init() {
        setRedisUtilStatic(redisUtil);
    }

    public static synchronized void setRedisUtilStatic(RedisUtil redisUtil){
        redisUtilStatic = redisUtil;
    }

    /**
     * 类型与字典项  由List 转成Map（key,value）
     */
    public static class dictMap{
        private dictMap() {
            throw new IllegalStateException("dictMap");
        }

        public static Map<String, String> get(String dictCode){
            Map<Object, Object> dictMap = redisUtilStatic.hmget(dictCode);
            Map<String, String> dictMapString = dictMap.entrySet().stream().collect(Collectors.toMap(o -> (String)o.getKey(), o -> (String)o.getValue()));
            Collator collator = Collator.getInstance();
            Map<String, String> sortedMap = new TreeMap<>((Comparator<Object>) (element1, element2) -> {
                CollationKey key1 = null;
                CollationKey key2 = null;
                try {
                    Integer int1 = Integer.parseInt(String.valueOf(element1));
                    Integer int2 = Integer.parseInt(String.valueOf(element2));
                    return int1.compareTo(int2);

                } catch (Exception e) {
                    e.printStackTrace();
                    if(element1 != null){
                        key1 = collator.getCollationKey(element1.toString().toLowerCase());
                    }
                    if(element2 != null){
                        key2 = collator.getCollationKey(element2.toString().toLowerCase());
                    }
                }
                if(key1 != null){
                    return key1.compareTo(key2);
                } else {
                    return 0;
                }
            });
            if(!dictMapString.isEmpty()) {
                sortedMap.putAll(dictMapString);
            }
            return sortedMap;
        }
    }
}
