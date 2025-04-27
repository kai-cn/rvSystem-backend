package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.service.QualificationCategoryServiceYs;
import com.workplat.imall.dao.QualificationCategoryDao;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.utils.LevelCodeGenerate;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.workplat.imall.service.impl.QualificationCategoryServiceImpl.DEFAULT_MAX_LEVEL_CODE;

@Service
@Transactional(rollbackFor = Exception.class)
public class QualificationCategoryServiceImplYs implements QualificationCategoryServiceYs {

    @Autowired
    private QualificationCategoryService qualificationCategoryService;
    @Autowired
    private QualificationCategoryDao qualificationCategoryDao;

    @Override
    public void save(Qualification qualification) {
        Boolean isLevelOne = qualification.getLevelOne();
        //最大的levelcode
        String maxLevelCode = qualificationCategoryService.getMaxLevelCode();
        //初始没有最大LevelCode要默认添加
        if(StringUtils.isBlank(maxLevelCode)){
            maxLevelCode = DEFAULT_MAX_LEVEL_CODE;
        }
        String newlevelCode="";
        if(isLevelOne){
            newlevelCode = LevelCodeGenerate.getConteactNo(null,maxLevelCode);
        }else{
            String levelCode = qualification.getLevelCode();
            newlevelCode = LevelCodeGenerate.getConteactNo(levelCode,maxLevelCode);
            //并且要计算是第几层
            qualification.setLevel(this.calculateLevel(levelCode));
        }
        qualification.setLevelCode(newlevelCode);
        qualificationCategoryDao.save(qualification);
    }

    @Override
    public List<Qualification> findChild() {
        Map<String, Object> params = new HashMap<>();
        params.put("levelOne",false);
        params.put("deleted",false);
        List<Qualification> qualifications = qualificationCategoryDao.queryForList(params);
        return qualifications;
    }

    @Override
    public Qualification findByQualityCode(String qualityCode) {
        Map<String,Object> map = new HashMap<>();
        map.put("qualityCode",qualityCode);
        List<Qualification> qualifications = qualificationCategoryDao.queryForList(map);
        if(qualifications!=null && qualifications.size()>0){
            return qualifications.get(0);
        }
        return null;
    }

    @Override
    public Qualification findRootByQualityCode(String qualityCode) {
        Qualification qualification = findByQualityCode(qualityCode);
        Map<String,Object> map = new HashMap<>();
        if(qualification!=null){
            String levelCode = qualification.getLevelCode();
            String substring = levelCode.substring(0, 4);
            map.put("levelCode",substring);
            List<Qualification> result = qualificationCategoryDao.queryForList(map);
            if(result!=null && result.size()>0){
                return result.get(0);
            }
        }
        return null;
    }

    /**
     * 计算层级
     * @param levelCode
     * @return
     */
    private Integer calculateLevel(String levelCode){
        Integer level =levelCode.length();
        return level/3;
    }

}
