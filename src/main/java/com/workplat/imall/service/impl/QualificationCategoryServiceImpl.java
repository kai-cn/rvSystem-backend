package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.workplat.imall.dao.AgencyQualificationDao;
import com.workplat.imall.dao.QualificationCategoryDao;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.utils.LevelCodeGenerate;
import com.workplat.imall.vo.QualificationVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class QualificationCategoryServiceImpl implements QualificationCategoryService {

    @Autowired
    private QualificationCategoryDao qualificationCategoryDao;

    @Autowired
    private AgencyQualificationDao agencyQualificationDao;

    public static final String DEFAULT_MAX_LEVEL_CODE = "0";
    public static final Integer ROOT_QUALIFICATION_CATEGORY = 0;

    @Override
    public List<Qualification> findAllList() {
        Map<String,Object> params = Maps.newHashMap();
        params.put("deleted",false);
        params.put("sort(cast(sort as integer))","asc");
        return qualificationCategoryDao.queryForList(params);
    }

    @Override
    public String getMaxLevelCode() {
        return qualificationCategoryDao.maxLevelCode();
    }

    @Override
    public void save(Qualification qualification) {
        Boolean isLevelOne = qualification.getLevelOne();
        //最大的levelcode
        String maxLevelCode = this.getMaxLevelCode();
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


    /**
     * 计算层级
     * @param levelCode
     * @return
     */
    private Integer calculateLevel(String levelCode){
        Integer level =levelCode.length();
        return level/4;
    }

    @Override
    public void edit(Qualification qualification) {
        Qualification oldQualification = this.findByLevelCode(qualification.getLevelCode());
        oldQualification.setQualityName(qualification.getQualityName());
        oldQualification.setCatalogImage(qualification.getCatalogImage());
        oldQualification.setDeptId(qualification.getDeptId());
        oldQualification.setDeptName(qualification.getDeptName());
        oldQualification.setSelectImage(qualification.getSelectImage());
        oldQualification.setSort(qualification.getSort());
        oldQualification.setRequireExplain(qualification.getRequireExplain());
        qualificationCategoryDao.update(oldQualification);
    }

    @Override
    public Qualification findByLevelCode(String levelCode) {
        Map<String,Object> params = Maps.newHashMap();
        if(StringUtils.isNotBlank(levelCode)){
            params.put("levelCode",levelCode);
        }
        params.put("deleted",false);
        List<Qualification> qualifications = qualificationCategoryDao.queryForList(params);
        if(!qualifications.isEmpty()){
            return qualifications.get(0);
        }
        return new Qualification();
//        throw new RuntimeException("资质不存在！");
    }

    @Override
    public Qualification findByLevelCodeForQuery(String levelCode) {
        Map<String,Object> params = Maps.newHashMap();
        if(StringUtils.isNotBlank(levelCode)){
            params.put("levelCode",levelCode);
        }
        List<Qualification> qualifications = qualificationCategoryDao.queryForList(params);
        if(!qualifications.isEmpty()){
            return qualifications.get(0);
        }
        return new Qualification();
//        throw new RuntimeException("资质不存在！");
    }

    @Override
    public void delete(String levelCode) {
        Map<String,Object> params = Maps.newHashMap();
        //查询选中及以下所有的子集
        params.put("like(levelCode)","%" +levelCode+ "%");
        params.put("deleted",false);
        List<Qualification> qualifications = qualificationCategoryDao.queryForList(params);
        //进行逻辑删除
        qualifications.forEach(e->{
            e.setDeleted(true);
            qualificationCategoryDao.update(e);
        });
    }

    @Override
    public String autoIncreateStore() {
        //最大的levelcode
        return this.getMaxLevelCode();
    }

    @Override
    public Qualification findById(String id) {
        return qualificationCategoryDao.findLoad(id);
    }

    /**
     * 查询根节点
     */
    @Override
    public List<Qualification> findAllRootQualifications() {
        Map<String,Object> params = Maps.newHashMap();
        params.put("deleted",false);
        params.put("level",ROOT_QUALIFICATION_CATEGORY);
        params.put("sort(cast(sort as integer))","asc");
        return qualificationCategoryDao.queryForList(params);
    }

    @Override
    public List<QualificationVO> getAllRootQualifications() {
        return qualificationCategoryDao.queryQualificationCategory();
    }

    /**
     * 查询根节点根据关键字
     */
    @Override
    public List<Qualification> findAllRootQualifications(String keyWord) {
        Map<String,Object> params = Maps.newHashMap();
        params.put("deleted",false);
        if(StringUtils.isNotBlank(keyWord)){
            params.put("like(qualityName)", "%" + keyWord + "%");
        }
        params.put("level",ROOT_QUALIFICATION_CATEGORY);
        params.put("sort(cast(sort as integer))","asc");
        return qualificationCategoryDao.queryForList(params);
    }

    /**
     * 查询选中节点及其子节点
     *
     * @param levelCode
     * @return
     */
    @Override
    public List<Qualification> findListByLevelCode(String levelCode) {
        Map<String,Object> params = Maps.newHashMap();
        params.put("deleted",false);
        params.put("like(levelCode)",levelCode + "%");
        params.put("sort(cast(sort as integer))","asc");
        return qualificationCategoryDao.queryForList(params);
    }

    /**
     * 资质要求数据拼接父级资质
     * @param qualification
     * @return
     */
    @Override
    public List<String> qualificationRequire(Qualification qualification){
        List<String> qualificationRequireids = new ArrayList<>();
        if(!org.springframework.util.StringUtils.isEmpty(qualification)){
            String levelCode = qualification.getLevelCode();
            Integer level = qualification.getLevel();
            for(int i=1;i<level+2;i++){
                String codeStr = levelCode.substring(0,i*4);
                Qualification qual = findByLevelCode(codeStr);
                qualificationRequireids.add(qual.getId());
            }
        }
        return qualificationRequireids;
    }

}
