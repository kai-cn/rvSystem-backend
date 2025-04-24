package com.workplat.approval.manage.system;

import com.workplat.approval.entity.GlobalDictionary;
import com.workplat.approval.entity.GlobalDictionarySub;
import com.workplat.common.Page;

import java.util.List;
import java.util.Map;

/**
 * 全局字典管理
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-20 10:31
 **/
public interface DictionaryService {

    /**
     * 保存字典
     * @param dict
     */
    public void saveDict(GlobalDictionary dict);

    /**
     * 保存字典子项
     * @param dictSub
     */
    public void saveDictSub(GlobalDictionarySub dictSub);

    /**
     * 获取字典子项
     * @param id
     * @return
     */
    public GlobalDictionary findDict(String id);

    /**
     * 根据code获取字典信息
     * @param code
     * @return
     */
    public GlobalDictionary findDictByCode(String code);

    /**
     * 获取字典集合
     * @return
     */
    public List<GlobalDictionary> getDictList();


    /**
     * 获取字典集合
     * @param page
     * @return
     */
    public List<GlobalDictionary> getDictList(Page page,Map<String, Object> params);

    List<GlobalDictionary> getDictList(Map<String, Object> params);

    /**
     * 获取字典详情
     * @param dictCode
     * @return
     */
    List<GlobalDictionarySub> getDictSubList(String dictCode);

    /**
     * 获取字典详情
     * @param dictCode dictSubCode
     * @return
     */
    GlobalDictionarySub loadByDictCode(String dictCode,String dictSubCode);

    /**
     * 字典数量
     * @param params
     * @return
     */
    int countDictList(Map<String,Object> params);

    /**
     * 字典数量
     * @return
     */
    public int countDicts();

    /**
     * 导入字典
     * @return
     */
    public void importDict(List<GlobalDictionary> dict);
    
    /**
     * 字典排序
     * @param id
     * @param sort
     */
    void sort(String id, Integer sort);

}
