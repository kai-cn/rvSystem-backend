package com.workplat.approval.manage.system.impl;

import com.google.common.collect.Maps;
import com.workplat.approval.entity.GlobalDictionary;
import com.workplat.approval.entity.GlobalDictionarySub;
import com.workplat.approval.manage.system.DictionaryDao;
import com.workplat.approval.manage.system.DictionaryService;
import com.workplat.approval.manage.system.DictionarySubDao;
import com.workplat.common.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-20 10:35
 **/
@Service
@Transactional
public class DictionaryServiceImpl implements DictionaryService {

    @Resource
    private DictionaryDao dictionaryDao;

    @Resource
    private DictionarySubDao dictionarySubDao;

    @Override
    public void saveDict(GlobalDictionary dict) {
        dictionaryDao.save(dict);
    }

    @Override
    public void saveDictSub(GlobalDictionarySub dictSub) {
        dictionarySubDao.save(dictSub);
    }

    @Override
    public GlobalDictionary findDict(String id) {
        return dictionaryDao.findLoad(id);
    }

    @Override
    public GlobalDictionary findDictByCode(String code) {
        return dictionaryDao.findDictByCode(code);
    }

    @Override
    public List<GlobalDictionary> getDictList() {
        return dictionaryDao.getDictList();
    }

    @Override
    public List<GlobalDictionary> getDictList(Page page,Map<String, Object> params) {
        return dictionaryDao.queryForPage(page, params);
    }

    @Override
    public List<GlobalDictionary> getDictList(Map<String, Object> params) {
        return dictionaryDao.queryForList(params);
    }

    @Override
    public List<GlobalDictionarySub> getDictSubList(String dictCode) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("dict.dictCode", dictCode);
        params.put("sort(sortid)", "asc");
        return dictionarySubDao.queryForList(params);
    }

    @Override
    public GlobalDictionarySub loadByDictCode(String dictCode, String dictSubCode) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("dict.dictCode", dictCode);
        params.put("dictCode", dictSubCode);
        params.put("sort(sortid)", "asc");
        List<GlobalDictionarySub> globalDictionarySubs = dictionarySubDao.queryForList(params);
        if(globalDictionarySubs!=null&&globalDictionarySubs.size()==1) {
            return globalDictionarySubs.get(0);
        }else {
            return null;
        }
    }

    @Override
    public int countDictList(Map<String, Object> params) {
        return dictionaryDao.queryForCount(params);
    }

    @Override
    public int countDicts() {
        return dictionaryDao.countDicts();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importDict(List<GlobalDictionary> dict) {
        for (GlobalDictionary temp: dict) {
            Map<String,Object> map =new HashMap<>();
            map.put("dictCode",temp.getDictCode());
            List<GlobalDictionary> list =getDictList(map);

            if (list.size()>0) {
                GlobalDictionary data = findDictByCode(temp.getDictCode());
                data.setDictName(temp.getDictName());
                dictionaryDao.save(data);

                Map<String,Object> params = new HashMap<>();
                params.put("dict.id",data.getId());
                List<GlobalDictionarySub> globalDictionarySubList = dictionarySubDao.queryForList(params);

                //删除原有字典项
                for (GlobalDictionarySub subDict: globalDictionarySubList) {
                    dictionarySubDao.deleteById(subDict.getId());
                }
                //创建字典项
               for (GlobalDictionarySub subDict: temp.getSubDicts()) {
                    subDict.setId(null);
                    subDict.setDict(data);
                   dictionarySubDao.save(subDict);
                }
            } else {
                GlobalDictionary dictType = new GlobalDictionary();
                BeanUtils.copyProperties(temp, dictType);
                dictType.setId(null);
                dictType.setSubDicts(null);
                dictionaryDao.save(dictType);
                for (GlobalDictionarySub subDict: temp.getSubDicts()) {
                    subDict.setId(null);
                    subDict.setDict(dictType);
                    dictionarySubDao.save(subDict);
                }
            }
        }
    }

	@Override
	public void sort(String id, Integer sort) {
		dictionaryDao.sort(id, sort);		
	}

}
