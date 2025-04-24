package com.workplat.imall.service.impl;

import com.workplat.approval.entity.PowerBusiness;
import com.workplat.approval.entity.PowerItem;
import com.workplat.approval.manage.power.service.PowerBusinessService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.cache.CacheOrg;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.dao.IntermediaryDao;
import com.workplat.imall.entity.*;
import com.workplat.imall.service.*;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.vo.AgencyItemPageVO;
import com.workplat.imall.vo.AgencyItemVO;
import com.workplat.imall.vo.PolicyBasisVO;
import com.workplat.imall.vo.PowerItemVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class IntermediaryServiceImpl implements IntermediaryService{

    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd ");

    @Autowired
    private IntermediaryDao intermediaryDao;
    @Autowired
    private PowerBusinessService powerBusinessService;
    @Autowired
    private QualificationCategoryService qualificationCategoryService;
    @Autowired
    private PolicyBasisService policyBasisService;
    @Autowired
    private ItemRelationService itemRelationService;
    @Autowired
    private LawRelationService lawRelationService;

    @Override
    public List<AgencyItem> pagByAgencyItem(Page page, Map<String, Object> params) {
        return intermediaryDao.queryForPage(page,params);
    }

    @Override
    public List<AgencyItem> queryAgencyItems(Map<String, Object> params) {
        return intermediaryDao.queryForList(params);
    }

    @Override
    public int countByAgencyItem(Map<String, Object> params) {
        return intermediaryDao.queryForCount(params);
    }

    @Override
    public void save(AgencyItem agencyItem,String serviceTypeId) {
        Map<String, String> bureauMap = CacheOrg.bureauMap;
        String deptName = bureauMap.get(agencyItem.getDeptId());
        agencyItem.setDeptName(deptName);
        agencyItem.setCreateDate(new Date());
        Qualification qualification = qualificationCategoryService.findById(serviceTypeId);
        if(!org.springframework.util.StringUtils.isEmpty(qualification)){
            agencyItem.setQualification(qualification);
        }
        try{
            intermediaryDao.save(agencyItem);
        }catch (Exception e){
            log.error(e.getMessage());
        }
    }

    @Override
    public AgencyItem queryById(String id) {
        return intermediaryDao.findLoad(id);
    }

    @Override
    public AgencyItem findById(String id) {
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);
        params.put("deleted", false);
        List<AgencyItem> itemList = intermediaryDao.queryForList(params);
        return itemList.size() > 0 ? itemList.get(0) : null;
    }

    @Override
    public PowerBusiness queryPowerBusinessByAgencyId(String agencyItemId) {
        AgencyItem agencyItem = intermediaryDao.findLoad(agencyItemId);
        PowerBusiness powerBusiness = null;
        if(StringUtils.isNotBlank(agencyItem.getItemId())){
            powerBusiness = powerBusinessService.getPowerBusiness(agencyItem.getItemId());
        }
        return powerBusiness;
    }

    @Override
    public void bindingItem(String intermediaryId,String itemId) throws Exception{
        try{
            PowerBusiness powerBusiness = powerBusinessService.getPowerBusiness(itemId);
            ItemRelation itemRelation = new ItemRelation();
            itemRelation.setAgencyItemId(intermediaryId);
            itemRelation.setPowerBusinessId(powerBusiness.getId());
            itemRelationService.save(itemRelation);
        }catch (Exception e){
            throw new Exception("绑定关系失败！");
        }
    }

    @Override
    public void unbindingItem(String intermediaryId,String itemId) throws Exception {
        ItemRelation itemRelation = itemRelationService.findRelation(intermediaryId,itemId);
        try{
            itemRelationService.delete(itemRelation);
        }catch (Exception e){
            throw new Exception("解除绑定关系失败！");
        }
    }

    @Override
    public void update(AgencyItem agencyItem,String serviceTypeId) {
        AgencyItem entity = intermediaryDao.findLoad(agencyItem.getId());
        Qualification qualification = qualificationCategoryService.findById(serviceTypeId);
        entity.setServiceName(agencyItem.getServiceName());
        entity.setNeedCondition(agencyItem.isNeedCondition());
        entity.setPolicyBasisRemark(agencyItem.getPolicyBasisRemark());
        entity.setMoneySource(agencyItem.getMoneySource());
        entity.setEntryClose(agencyItem.getEntryClose());
        entity.setDeptName(agencyItem.getDeptName());
        entity.setDeptId(agencyItem.getDeptId());
        entity.setUploadResult(agencyItem.isUploadResult());
        if(!org.springframework.util.StringUtils.isEmpty(qualification)){
            entity.setQualification(qualification);
        }
        intermediaryDao.update(entity);
    }

    @Override
    public void delete(String intermediaryId) {
        AgencyItem entity = intermediaryDao.findLoad(intermediaryId);
        entity.setDeleted(true);
        intermediaryDao.update(entity);
    }

    @Override
    public void bindingPolicy(String itemId,String policyBasisId) {
        AgencyItem agencyItem = queryById(itemId);
        PolicyBasis policyBasis = policyBasisService.loadPolicy(policyBasisId);
        agencyItem.setPolicyBasis(policyBasis);
        intermediaryDao.update(agencyItem);
    }

    /**
     * api使用
     * @param agencyItemPageVO
     * @return
     */
    @Override
    public AgencyItemPageVO findPageInfo(AgencyItemPageVO agencyItemPageVO) {
        Map<String,Object> params = new HashMap<>(16);
        String serviceName = agencyItemPageVO.getServiceName();
        String levelCode = agencyItemPageVO.getLevelCode();
        if(StringUtils.isNotBlank(serviceName)){
            params.put("sqlString"," ( serviceName like '%"+serviceName+"%' or deptName like '%"+serviceName+"%')");
        }
        if(StringUtils.isNotBlank(levelCode)){
            params.put("qualification.levelCode",levelCode);
        }
        params.put("deleted",false);
        params.put("sort(createDate)", "desc");
        List<AgencyItem> agencyItems = intermediaryDao.queryForPage(agencyItemPageVO,params);
        Integer num = intermediaryDao.queryForCount(params);
        List<AgencyItemVO> agencyItemVOS = new ArrayList<>();
        agencyItems.forEach(e->{
            AgencyItemVO agencyItemVO = Convert.convertAgencyItemVO(e);
            agencyItemVO.setReleaseTime(timeFormat(e.getCreateDate()));
            List<ItemRelation> itemRelations = itemRelationService.findByAgencyItemId(e.getId());
            StringBuilder itemNames = new StringBuilder();
            itemRelations.forEach(i->{
                PowerBusiness powerBusiness = powerBusinessService.loadById(i.getPowerBusinessId());
                itemNames.append(powerBusiness.getBusinessName()).append(",");
            });
            String itemnames = itemNames.toString();
            if(!StringUtils.isEmpty(itemnames)){
                itemnames = itemnames.substring(0,itemnames.length()-1);
                agencyItemVO.setItemName(itemnames);
            }
            agencyItemVOS.add(agencyItemVO);
        });
        agencyItemPageVO.setResultList(agencyItemVOS);
        agencyItemPageVO.page(num);
        return agencyItemPageVO;
    }

    String timeFormat(Object object){
        Date date = (Date) object;
        return sdf.format(date);
    }

    @Override
    public AgencyItemVO findDetailById(AgencyItemVO agencyItemVO) {
        Map<String, String> bureauMap = CacheOrg.bureauMap;
        AgencyItem agencyItem = queryById(agencyItemVO.getId());
        agencyItemVO = Convert.convertAgencyItemVO(agencyItem);
        List<PowerItemVO> powerItemVOS = new ArrayList<>();
        //查询事项关联关系
        List<ItemRelation> itemRelations = itemRelationService.findByAgencyItemId(agencyItemVO.getId());
        //一个中介服务下如果有多个事项，要对事项中的字段进行拼接
        //服务内容
        String useLevelContents = "";
        //行使层级
        String useLevels = "";
        //备注
        String remarks = "";
        for(ItemRelation e:itemRelations){
            PowerBusiness powerBusiness = powerBusinessService.getPowerBusiness(e.getPowerBusinessId());
            PowerItem powerItem = powerBusiness.getItem();
            PowerItemVO powerItemVO = Convert.convertAgencyItemVO(powerItem);
            //获取字典中的事项类型
            powerItemVO.setPowerType(CacheDict.dictMap.get(DictionaryConstants.CACHE_POWER_TYPE_ID).get(powerItem.getPowerType()));
            //获取字典中的实施部门名称
            powerItemVO.setImplementSubject(bureauMap.get(powerItem.getImplementSubject()));
            powerItemVOS.add(powerItemVO);
            String useLevelContent = powerItem.getUseLevelContent();
            if(StringUtils.isNotBlank(useLevelContent)){
                useLevelContents =useLevelContents+useLevelContent+",";
            }
            String useLevel = powerItem.getUseLevel();
            if(StringUtils.isNotBlank(useLevel)){
                useLevels = useLevels+useLevel+",";
            }
            String remark = powerItem.getRemark();
            if(StringUtils.isNotBlank(remark)){
                remarks = remarks+powerItem.getRemark()+",";
            }
        }
        if(!"".equals(useLevelContents)){
            agencyItemVO.setUseLevelContents(useLevelContents.substring(0,useLevelContents.length()-1));
        }
        if(!"".equals(useLevels)){
            agencyItemVO.setUseLevels(useLevels.substring(0,useLevels.length()-1));
        }
        if(!"".equals(remarks)){
            agencyItemVO.setRemarks(remarks.substring(0,remarks.length()-1));
        }
        //涉及的行政事项
        agencyItemVO.setPowerItemVOS(powerItemVOS);
        //涉及依据信息
        List<PolicyBasisVO> policyBasisVOS = new ArrayList<>();
        List<LawRelation> lawRelations = lawRelationService.findByIntermediaryId(agencyItemVO.getId());
        for(LawRelation lawRelation: lawRelations){
            PolicyBasis policyBasis = policyBasisService.loadPolicy(lawRelation.getPolicyBasisId());
            PolicyBasisVO policyBasisVO = Convert.convertPolicyBasisVO(policyBasis);
            policyBasisVOS.add(policyBasisVO);
        }
        agencyItemVO.setPolicyBasisVOS(policyBasisVOS);
        Qualification qualification = agencyItem.getQualification();
        if(!org.springframework.util.StringUtils.isEmpty(qualification)){
            agencyItemVO.setQualificationVO(Convert.convertQualificationVO(qualification));
            agencyItemVO.setServiceType(qualification.getQualityName());
        }
        return agencyItemVO;
    }

    @Override
    public AgencyItemPageVO findPageByLevelCode(AgencyItemPageVO agencyItemPageVO) {
        Map<String,Object> params = new HashMap<>(16);
        String levelCode = agencyItemPageVO.getLevelCode();
        if(StringUtils.isNotBlank(levelCode)){
            params.put("qualification.levelCode",levelCode);
        }
        params.put("deleted",false);
        params.put("sort(createDate)","desc");
        List<AgencyItem> agencyItems = intermediaryDao.queryForPage(agencyItemPageVO,params);
        Integer num = intermediaryDao.queryForCount(params);
        List<AgencyItemVO> agencyItemVOS = new ArrayList<>();
        agencyItems.forEach(e-> agencyItemVOS.add(Convert.convertAgencyItemVO(e)));
        agencyItemPageVO.setResultList(agencyItemVOS);
        agencyItemPageVO.page(num);
        return agencyItemPageVO;
    }

}
