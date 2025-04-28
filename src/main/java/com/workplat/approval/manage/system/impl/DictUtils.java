package com.workplat.approval.manage.system.impl;

import com.workplat.approval.entity.GlobalDictionary;
import com.workplat.approval.entity.GlobalDictionarySub;
import com.workplat.approval.manage.system.DictionaryService;
import com.workplat.approval.utils.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据字典工具
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-20 19:41
 **/
@Component
public class DictUtils {

    protected Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private DictionaryService dictionaryService;
    @Resource
    private RedisUtil redisUtil;

    /**
     * 查询字典内容
     * @return
     */
    public List<DictModel> queryList(String dictCode){

        GlobalDictionary dictInfo = dictionaryService.findDictByCode(dictCode);

        if(dictInfo ==null){
            logger.error("字典代码存在问题，未查询到对应的字典信息");
            return  null;
        }else{
            List<DictModel> dictsModels = new ArrayList<>();
            for (GlobalDictionarySub sub : dictInfo.getSubDicts()){
                DictModel model = new DictModel();
                model.setId(sub.getId());
                model.setKey(sub.getDictCode());
                model.setValue(sub.getDictName());
                dictsModels.add(model);
            }
            return dictsModels;
        }
    }

    /**
     * 不使用缓存，直接查询字典
     * @param dictCode
     * @return
     */
    public  Map<String,String> loadDictMap(String dictCode){

        GlobalDictionary dictInfo = dictionaryService.findDictByCode(dictCode);
        LinkedHashMap<String,String> dictMap = new LinkedHashMap<>();
        if(dictInfo ==null){
            logger.error("字典代码存在问题，未查询到对应的字典信息");
            return  null;
        }else{
            for(GlobalDictionarySub subdict : dictInfo.getSubDicts()){
                dictMap.put(subdict.getDictCode(),subdict.getDictName());
            }

        }
        return dictMap;
    }

    /**
     * 通过redis缓存字典信息
     */
    public void  cacheDictionaryRedis(){
        if (!redisUtil.hasKey("IsCacheDict")){
            List<GlobalDictionary> globalDictionaries = dictionaryService.getDictList();
            /**
             * 迭代
             */
            logger.debug("共缓存{}项",globalDictionaries.size());
            for(GlobalDictionary dict : globalDictionaries){
                List<GlobalDictionarySub> subDicts = dict.getSubDicts();
                if(subDicts == null){
                    continue;
                }
                Map<Object, Object> dictMap = new LinkedHashMap<>();
                for(GlobalDictionarySub subdict : subDicts){
                    dictMap.put(subdict.getDictCode(),subdict.getDictName());
                }
                redisUtil.set("IsCacheDict", true, 604800);
                redisUtil.del(dict.getDictCode());
                redisUtil.hmset(dict.getDictCode(), dictMap);
            }
        }
    }

    /**
     * 通过redis更新缓存字典信息
     */
    public void updateDictionaryRedis(){
        List<GlobalDictionary> globalDictionaries = dictionaryService.getDictList();
        /**
         * 迭代
         */
        logger.debug("共缓存{}项",globalDictionaries.size());

        for(GlobalDictionary dict : globalDictionaries){
            List<GlobalDictionarySub> subDictList = dict.getSubDicts();
            //过滤停用
            List<GlobalDictionarySub> subDicts = subDictList.stream().filter(a->a.isIsabled()==true).collect(Collectors.toList());
            if(subDicts == null){
                continue;
            }
            Map<Object, Object> dictMap = new LinkedHashMap<>();
            for(GlobalDictionarySub subdict : subDicts){
                dictMap.put(subdict.getDictCode(),subdict.getDictName());
            }
            redisUtil.del(dict.getDictCode());
            redisUtil.hmset(dict.getDictCode(), dictMap);
        }
    }

    /**
     * 根据字段code获取文本
     * @param value
     * @param code
     */
    public String getTextByCode(String code,String value) {
        Map<String,String> dictMap = CacheDict.dictMap.get(code);
        if(dictMap.containsKey(value)){
            return dictMap.get(value);
        }else {
            return "";
        }
    }
    /**
     * 根据字段code获取文本
     * @param value
     * @param code
     */
    public GlobalDictionarySub loadByDictCode(String code,String value) {
        return dictionaryService.loadByDictCode(code,value);
    }


    public String buildMultiDictCodeToName(String parentDictCode, String targetCodes){
        if (StringUtils.isEmpty(parentDictCode) || StringUtils.isEmpty(targetCodes)) {
            return "";
        }
        List<String> resultValues = new ArrayList<>();
        String[] split = targetCodes.split(",");
        for (String dictCode : split) {
            String dictValue = getTextByCode(parentDictCode, dictCode);
            resultValues.add(dictValue);
        }
        return String.join(",", resultValues);
    }
}
