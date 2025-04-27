package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.dao.QualityLevelDao;
import com.workplat.approval.imall.entity.ImallQualityLevel;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.entity.Qualification;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class QualityLevelServiceImpl implements QualityLevelService {

    @Autowired
    QualityLevelDao qualityLevelDao;

    @Override
    public void save(ImallQualityLevel imallQualityLevel) {
        qualityLevelDao.save(imallQualityLevel);
    }

    @Override
    public Page<ImallQualityLevel> queryAll(Page page, Map<String, Object> params) {
        params.put("sort(qualification.levelCode)","asc");
        List<ImallQualityLevel> list = qualityLevelDao.queryForPage(page, params);
        int count = qualityLevelDao.queryForCount(params);
        page.page(count);
        page.setResultList(list);
        return page;
    }

    @Override
    public ImallQualityLevel findById(String id) {
        return qualityLevelDao.findLoad(id);
    }

    @Override
    public void deleteQualityLevel(ImallQualityLevel imallQualityLevel) {
        qualityLevelDao.remove(imallQualityLevel);
    }

    @Override
    public void update(ImallQualityLevel imallQualityLevel) {
        qualityLevelDao.update(imallQualityLevel);
    }

    @Override
    public List<ImallQualityLevel> findByQualificationId(String id) {
        Map<String, Object> params = new HashMap<>();
        params.put("qualification.id",id);
        List<ImallQualityLevel> imallQualityLevels = qualityLevelDao.queryForList(params);
        return imallQualityLevels;
    }

    @Override
    public Map<String, String> findQualificationLevel(Qualification qualification) {
        String levelCode = qualification.getLevelCode();
        String id = qualification.getId();
        Map<String, Object> params = new HashMap<>();
        if(StringUtils.isNotBlank(levelCode)){
            params.put("qualification.levelCode",levelCode);
        }
        if(StringUtils.isNotBlank(id)){
            params.put("qualification.id",id);
        }
        List<ImallQualityLevel> imallQualityLevels = qualityLevelDao.queryForList(params);
        Map<String, String> qualificationLevel;
        //如果资质等级定义表能找到对应的记录，则取资质等级定义表中的数据，否则取数据字典的数据。
        if(imallQualityLevels!=null && imallQualityLevels.size()>0){
            qualificationLevel = imallQualityLevels.stream().collect(Collectors.toMap(ImallQualityLevel::getQualityLevelCode, ImallQualityLevel::getQualityLevelName, (key1, key2) -> key2));
        }else {
            qualificationLevel = CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL);
        }
        return qualificationLevel;
    }

    @Override
    public Map<String, String> findQualityName(Map<String, String> map) {
        Map<String, String> result = new HashMap<>();
        String id = map.get("id");
        String qualificationLevel = map.get("qualificationLevel");
        Map<String, Object> params = new HashMap<>();
        params.put("qualification.id",id);
        params.put("qualityLevelCode",qualificationLevel);
        List<ImallQualityLevel> imallQualityLevels = qualityLevelDao.queryForList(params);
        if(imallQualityLevels!=null && imallQualityLevels.size()>0){
            String qualityLevelName = imallQualityLevels.get(0).getQualityLevelName();
            result.put(qualificationLevel,qualityLevelName);
            return result;
        }
        Map<String,String> qualificationLevelMap= CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL);
        String levelName = qualificationLevelMap.get(qualificationLevel);
        result.put(qualificationLevel,levelName);
        return result;
    }

    public static String replaceBlank(String str) {
        String dest = "";
        if (str!=null) {
            Pattern p = Pattern.compile("\\s*|\t|\r|\n");
            Matcher m = p.matcher(str);
            dest = m.replaceAll("");
        }
        return dest;
    }
}
