package com.workplat.imall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.google.common.collect.Maps;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.dao.AgencyQualificationDao;
import com.workplat.imall.dao.AgencyQualityAuditDao;
import com.workplat.imall.dao.BaseInfoDirectoryDao;
import com.workplat.imall.entity.*;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.service.*;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import java.util.*;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyQualificationServiceImpl implements AgencyQualificationService {

    public static final String QUALIFICATION_REGISTRATION = "2";

    //需要补全信息标识
    public static final String COMPLETION = "1";

    //已经补全信息标识
    public static final String HAS_COMPLETED = "0";


    @Autowired
    private QualificationCategoryService qualificationCategoryService;

    @Autowired
    private AgencyMaterialDirectoryService agencyMaterialDirectoryService;

    @Autowired
    private AgencyQualificationDao agencyQualificationDao;

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private AgencyAnnexService agencyAnnexService;

    @Autowired
    private BaseInfoDirectoryDao baseInfoDirectoryDao;

    @Autowired
    private BaseInfoDirectoryService baseInfoDirectoryService;

    @Autowired
    private AgencyQualityAuditDao agencyQualityAuditDao;


    /**
     * 初始化页面时所需要展示的数据
     */
    @Override
    public Map<String, Object> showInitData() {
        Map<String,Object> result = Maps.newLinkedHashMap();
        //资质类型
        List<Qualification> qualifications = qualificationCategoryService.findAllRootQualifications();
        List<QualificationVO> qualificationVOS = new ArrayList<>();
        qualifications.forEach(e->{
            QualificationVO qualificationVO = Convert.convertQualificationVO(e);
            qualificationVOS.add(qualificationVO);
        });
        //材料目录
        Map<String,Object> params= new HashMap<>(16);
        params.put("pageType",QUALIFICATION_REGISTRATION);
        List<AgencyMaterialDirectory> agencyMaterialDirectoryList = agencyMaterialDirectoryService.findList(params);
        //资质等级
        Map<String,String> qualificationLevel = CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL);
        qualificationLevel.remove("6");
        result.put("qualificationLevel",qualificationLevel);
        result.put("qualifications",qualificationVOS);
        result.put("agencyMaterialDirectoryList",agencyMaterialDirectoryList);
        return result;
    }

    /**
     * 保存资质信息
     * @param agencyQualificationVO
     */
    @Override
    public void save(AgencyQualificationVO agencyQualificationVO) {
        AgencyQualityAudit agencyQualityAudit = new AgencyQualityAudit();
        if(COMPLETION.equals(agencyQualificationVO.getCompletion())){
            //填写内置机构下的资质信息默认通过
            agencyQualityAudit.setAdopt(AuditEnum.AUDIT_PASS.getState());
        }
        //保存默认的审核信息
        agencyQualityAuditDao.save(agencyQualityAudit);
        //转换成实体
        AgencyQualification agencyQualification = Convert.convertAgencyQualificationDao(agencyQualificationVO);
        AgencyBase agencyBase = agencyService.findById(agencyQualificationVO.getAgencyId());
        Qualification qualification = qualificationCategoryService.findByLevelCode(agencyQualificationVO.getLevelCode());
        agencyQualification.setAgencyBase(agencyBase);
        agencyQualification.setParentQualification(qualification);
        agencyQualification.setAgencyQualityAudit(agencyQualityAudit);
        agencyQualificationDao.save(agencyQualification);
        //保留上传材料的信息
        agencyQualificationVO.getAgencyMaterialDirectoryVOS().forEach(e->{
            //保存目录文件和对应资质的关系表
            BaseInfoDirectory baseInfoDirectory = new BaseInfoDirectory();
            baseInfoDirectory.setBaseInfoId(agencyQualification.getId());
            String dirtId = e.getId();
            AgencyMaterialDirectory agencyMaterialDirectory = agencyMaterialDirectoryService.findById(dirtId);
            baseInfoDirectory.setAgencyMaterialDirectory(agencyMaterialDirectory);
            baseInfoDirectoryDao.save(baseInfoDirectory);
            //保存文件到文件服务器，并保存图片信息到数据库
            if(!CollectionUtils.isEmpty(e.getAgencyAnnexVOS())){
                e.getAgencyAnnexVOS().forEach(a->{
                    //保存材料信息
                    AgencyAnnex agencyAnnex = Convert.convertAgencyAnnexDao(a);
                    agencyAnnex.setBaseInfoDirectory(baseInfoDirectory);
                    agencyAnnexService.save(agencyAnnex);
                });
            }
        });

    }

    /**
     * 更新
     * @param agencyQualificationVO
     */
    @Override
    public void update(AgencyQualificationVO agencyQualificationVO) throws Exception {
        try{
            //更新资质信息
            agencyQualificationVO.setCompletion(HAS_COMPLETED);
            AgencyQualification agencyQualification = agencyQualificationDao.findLoad(agencyQualificationVO.getId());
            agencyQualificationVO.setStarRating(agencyQualification.getStarRating());
            BeanUtils.copyProperties(agencyQualificationVO,agencyQualification);
            Qualification qualification = qualificationCategoryService.findByLevelCode(agencyQualificationVO.getLevelCode());
            agencyQualification.setParentQualification(qualification);
            agencyQualificationDao.update(agencyQualification);
            List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS= agencyQualificationVO.getAgencyMaterialDirectoryVOS();
            if(!CollectionUtils.isEmpty(agencyMaterialDirectoryVOS)){
                //***********删除服务器上的附件材料********
                //删除目录下的所有的附件信息
                for(AgencyMaterialDirectoryVO agencyMaterialDirectoryVO:agencyMaterialDirectoryVOS){
                    BaseInfoDirectory baseInfoDirectory = baseInfoDirectoryDao.findLoad(agencyMaterialDirectoryVO.getBaseInfoDirectoryId());
                    if(baseInfoDirectory!=null){
                        List<AgencyAnnex>agencyAnnexes = baseInfoDirectory.getAgencyAnnexes();
                        for(AgencyAnnex agencyAnnex : agencyAnnexes){
                            agencyAnnexService.deleteAnnex(agencyAnnex);
                        }
                        //删除目录关联关系
                        baseInfoDirectoryDao.remove(baseInfoDirectory);
                    }
                }
                //*********重新上传材料的信息**********
                //保存目录文件和对应机构的关系表
                agencyMaterialDirectoryVOS.forEach(e->{
                    //保存目录文件和对应机构的关系表
                    BaseInfoDirectory baseInfoDirectory = new BaseInfoDirectory();
                    baseInfoDirectory.setBaseInfoId(agencyQualification.getId());
                    String dirtId = e.getId();
                    AgencyMaterialDirectory agencyMaterialDirectory = agencyMaterialDirectoryService.findById(dirtId);
                    baseInfoDirectory.setAgencyMaterialDirectory(agencyMaterialDirectory);
                    baseInfoDirectoryDao.save(baseInfoDirectory);
                    //保存文件到文件服务器，并保存图片信息到数据库
                    if(!CollectionUtils.isEmpty(e.getAgencyAnnexVOS())){
                        e.getAgencyAnnexVOS().forEach(a->{
                            //保存材料信息
                            AgencyAnnex agencyAnnex = Convert.convertAgencyAnnexDao(a);
                            agencyAnnex.setId(null);
                            agencyAnnex.setBaseInfoDirectory(baseInfoDirectory);
                            agencyAnnexService.save(agencyAnnex);
                        });
                    }
                });
            }
            //********更新审核表******
            //如果不是内置数据需要重置审核信息
            if(!COMPLETION.equals(agencyQualificationVO.getCompletion())){
                String auditId = agencyQualification.getAgencyQualityAudit().getId();
                AgencyQualityAudit agencyQualityAudit = new AgencyQualityAudit();
                agencyQualityAudit.setId(auditId);
                if("2".equals(agencyQualification.getAgencyQualityAudit().getAdopt())) {
                    agencyQualityAudit.setAdopt("0");
                }
                agencyQualityAuditDao.update(agencyQualityAudit);
            }
        }catch (Exception e){
            throw new Exception("修改资质信息失败！");
        }

    }

    @Override
    public void update(AgencyQualification agencyQualification) {
        agencyQualificationDao.update(agencyQualification);
    }

    /**
     * 逻辑删除资质信息
     *
     * @param agencyQualificationVO
     * @throws Exception
     */
    @Override
    public void delete(AgencyQualificationVO agencyQualificationVO) throws Exception {
        AgencyQualification agencyQualification = agencyQualificationDao.findLoad(agencyQualificationVO.getId());
        agencyQualification.setDeleted(true);
        try{
            agencyQualificationDao.update(agencyQualification);
        }catch (Exception e){
            throw new Exception("删除资质信息失败！");
        }

    }

    @Override
    public void delete(AgencyQualification agencyQualification)  {
        agencyQualification.setDeleted(true);
        try{
            agencyQualificationDao.update(agencyQualification);
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    /**
     * 查询资质的详细信息
     *
     * @param agencyQualificationVO
     * @return
     */
    @Override
    public AgencyQualificationVO findById(AgencyQualificationVO agencyQualificationVO) {
        AgencyQualification agencyQualification = agencyQualificationDao.findLoad(agencyQualificationVO.getId());
        agencyQualificationVO = Convert.convertAgencyQualificationVO(agencyQualification);
        //获取目录关联表信息
        List<BaseInfoDirectory> baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(agencyQualification.getId());
        //从关联表中获取附件信息并转换成Vo
        List<AgencyAnnex> agencyAnnexes = new ArrayList<>();
        List<AgencyAnnexVO> agencyAnnexeVOS = new ArrayList<>();
        baseInfoDirectories.forEach(e->{
            agencyAnnexes.addAll(e.getAgencyAnnexes());
        });
        agencyAnnexes.forEach(e->{
            agencyAnnexeVOS.add(Convert.convertAgencyAnnexVO(e));
        });
        agencyQualificationVO.setAgencyAnnexVOS(agencyAnnexeVOS);
        agencyQualificationVO.setQualityName(agencyQualification.getParentQualification().getQualityName());
        agencyQualificationVO.setAgencyName(agencyQualification.getAgencyBase().getName());
        JSONObject jsonObject = JSON.parseObject("{\"data\":["+agencyQualificationVO.getChildQualification()+"]}");
        agencyQualificationVO.setChildQualificationJson(jsonObject);
        return agencyQualificationVO;
    }

    @Override
    public AgencyQualification findById(String id) {
        return agencyQualificationDao.findLoad(id);
    }

    @Override
    public Map<String,List<Qualification>> serviceTypeList(List<AgencyQualificationVO> agencyQualificationVOs) {
        Map<String,List<Qualification>> serviceTypeMap = new HashMap<>();
        List<Qualification> qualifications = new ArrayList<>();
        agencyQualificationVOs.forEach(e->{
            qualifications.add(qualificationCategoryService.findByLevelCode(e.getLevelCode()));
        });
        serviceTypeMap.put("serviceType",qualifications);
        return serviceTypeMap;
    }

    /**
     * 更具机构id查询相关的资质信息
     * @param agencyQualificationVO
     * @return
     */
    @Override
    public List<AgencyQualificationVO> findByAgencyId(AgencyQualificationVO agencyQualificationVO) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("agencyBase.id",agencyQualificationVO.getAgencyId());
        params.put("deleted",false);
        List<AgencyQualification> agencyQualifications = agencyQualificationDao.queryForList(params);
        List<AgencyQualificationVO> agencyQualificationVOS = new ArrayList<>();
        agencyQualifications.forEach(e->{
            AgencyQualificationVO qualificationVO = Convert.convertAgencyQualificationVO(e);
            agencyQualificationVOS.add(qualificationVO);
        });
        return agencyQualificationVOS;

    }

    @Override
    public List<AgencyQualification> findByAgencyId(String agencyId) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("agencyBase.id",agencyId);
        params.put("deleted",false);
        List<AgencyQualification> agencyQualifications = agencyQualificationDao.queryForList(params);
        return agencyQualifications;
    }

    @Override
    public List<String> findAgencyIdByBureauCode(String bureauCode){
        return agencyQualificationDao.findAgencyIdByBureauCode(bureauCode);
    }

    @Override
    public List<String> findAllAgencyId() {
        return agencyQualificationDao.findAllAgencyId();
    }

    @Override
    public List<AgencyQualification> queryForParams(Map<String, Object> params) {
        return agencyQualificationDao.queryForList(params);
    }

    @Override
    public List<AgencyQualificationVO> queryForStarRating(Page page, Map<String, Object> params) {
        return agencyQualificationDao.queryForStarRating(page,params);
    }

    @Override
    public int queryForStarRatingCount(Map<String, Object> params) {
        return agencyQualificationDao.queryForStarRatingCount(params);
    }

}
