package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.ruoyi.common.utils.job.AbstractQuartzJob;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.dao.AgencyDao;
import com.workplat.imall.dao.BaseInfoDirectoryDao;
import com.workplat.imall.entity.*;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.service.*;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.vo.AgencyBaseListVO;
import com.workplat.imall.vo.AgencyBasePageVO;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.AgencyMaterialDirectoryVO;
import com.workplat.imall.vo.projectmanage.ProjectInviteVO;
import com.workplat.project.PropertiesConstants;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;

import static com.workplat.imall.imallenum.TypeEnum.AGENCY_TYPE;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyServiceImpl implements AgencyService{

    /**
     * 需要补全信息标识
     */
    public static final String COMPLETION = "1";

    /**
     * 已经补全信息标识
     */
    public static final String HAS_COMPLETED = "0";

    private static final Logger logger = LoggerFactory.getLogger(AgencyServiceImpl.class);

    public static final String INSTITUTIONAL_REGISTRATION = "1";

    @Autowired
    private AgencyAnnexService agencyAnnexService;

    @Autowired
    private AgencyMaterialDirectoryService agencyMaterialDirectoryService;

    @Autowired
    private AgencyDao agencyDao;

    @Autowired
    private AgencyQualificationService agencyQualificationService;

    @Autowired
    private QualificationCategoryService qualificationCategoryService;

    @Autowired
    private AgencyReviewInfoService agencyReviewInfoService;

    @Autowired
    private BaseInfoDirectoryDao baseInfoDirectoryDao;

    @Autowired
    private LoginInfoService loginInfoService;
    @Autowired
    private ProjectInviteService projectInviteService;
    @Autowired
    private ProjectPublicService projectPublicService;

    //审核标识
    public static final String AUDIT_PASS = "1";

    /**
     * 展示注册页面上的数据
     *
     * @return
     */
    @Override
    public Map<String, Object> showEditInfo() {
        Map<String,Object> result = Maps.newLinkedHashMap();
        //机构代码类型
        Map<String,String> organizationCodeMap = CacheDict.dictMap.get(DictionaryConstants.IMALL_ORGANIZATION_CODE);
        //法定代表人证件号
        Map<String,String> certificateMap  = CacheDict.dictMap.get(DictionaryConstants.CACHE_IDENTITY_TYPE_ID);
        //币种
        Map<String,String> currencyMap  = CacheDict.dictMap.get(PropertiesConstants.PROJECT_CURRENCY);
        //上传材料目录
        Map<String,Object> params = Maps.newLinkedHashMap();
        params.put("pageType",INSTITUTIONAL_REGISTRATION);
        List<AgencyMaterialDirectory> agencyMaterialDirectoryList = agencyMaterialDirectoryService.findList(params);
        result.put("organizationCodeMap",organizationCodeMap);
        result.put("certificateMap",certificateMap);
        result.put("currencyMap",currencyMap);
        result.put("agencyMaterialDirectoryList",agencyMaterialDirectoryList);
        return result;
    }

    @Override
    public AgencyBase save(AgencyBaseVO agencyBaseVO) {
        //保存默认的审核信息
        AgencyReviewInfo agencyReviewInfo = new AgencyReviewInfo();
        agencyReviewInfo.setAdopt("1");
        agencyReviewInfoService.save(agencyReviewInfo);
        //转换
        AgencyBase agencyBase = Convert.convertAgencyBaseDao(agencyBaseVO);
        agencyBase.setAgencyReviewInfo(agencyReviewInfo);
        agencyBase.setAgencyType(AGENCY_TYPE.getValue());//机构
        //保存主表信息
        agencyDao.save(agencyBase);
        //保存每个目录下的上传文件
        agencyBaseVO.getAgencyMaterialDirectoryVOS().forEach(e->{
            //保存目录文件和对应机构的关系表
            BaseInfoDirectory baseInfoDirectory = new BaseInfoDirectory();
            baseInfoDirectory.setBaseInfoId(agencyBase.getId());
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
        return agencyBase;
    }

    @Override
    public void update(AgencyBaseVO agencyBaseVO) throws Exception {
        try{
            //更新信息
            agencyBaseVO.setCompletion(HAS_COMPLETED);
            AgencyBase agencyBase = findById(agencyBaseVO.getId());
            BeanUtils.copyProperties(agencyBaseVO,agencyBase);
            AgencyReviewInfo agencyReviewInfo = agencyBase.getAgencyReviewInfo();
            if(agencyReviewInfo == null){
                agencyReviewInfo = new AgencyReviewInfo();
                agencyReviewInfoService.save(agencyReviewInfo);
                agencyBase.setAgencyReviewInfo(agencyReviewInfo);
            }else{
                agencyReviewInfo.setAdopt(AuditEnum.WAIT_AUDIT.getState());
                agencyReviewInfoService.update(agencyReviewInfo);
            }
            agencyDao.update(agencyBase);
            //添加修改联系电话字段，同时修改登录表的联系电话，如果以后添加手机号码登录功能。
            LoginInfo loginInfo = loginInfoService.findByRelationId(agencyBaseVO.getId());
            String phone = agencyBaseVO.getLinkManPhone();
            if(StringUtils.isNotBlank(phone)){
                loginInfo.setLinkManPhone(phone);
                loginInfoService.update(loginInfo);
            }
            //************删除服务器上的文件************
            //查询目录与附件的关联关系
            List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS= agencyBaseVO.getAgencyMaterialDirectoryVOS();
            if(!CollectionUtils.isEmpty(agencyMaterialDirectoryVOS)){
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
                //*************重新上传文件***********
                //保存目录文件和对应机构的关系表
                agencyMaterialDirectoryVOS.forEach(e->{
                    //保存目录文件和对应机构的关系表
                    BaseInfoDirectory baseInfoDirectory = new BaseInfoDirectory();
                    baseInfoDirectory.setBaseInfoId(agencyBase.getId());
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
        }catch (Exception e){
            throw new Exception("修改机构信息失败");
        }
    }


    @Override
    public AgencyBase findById(String id) {
        return agencyDao.findLoad(id);
    }

    @Override
    public AgencyBasePageVO findPageInfo(AgencyBasePageVO agencyBasePageVO) {
        Map<String,Object> params = new HashMap<>(16);
        String name = agencyBasePageVO.getName();
        if(StringUtils.isNotBlank(name)){
            params.put("name",name);
        }
        String levelCode = agencyBasePageVO.getLevelCode();
        if(StringUtils.isNotBlank(levelCode)){
            params.put("levelCode",levelCode);
        }
        params.put("deleted", false);
        if(StringUtils.isNotBlank(agencyBasePageVO.getIsLocalCompany()) && "1".equals(agencyBasePageVO.getIsLocalCompany())){
            params.put("isLocalCompany","1");
        }
        /*if(StringUtils.isNotBlank(agencyBasePageVO.getStarRating())){
            params.put("starRating", agencyBasePageVO.getStarRating());
        }*/
        List<AgencyBaseListVO> agencyBaseListVOS = splicingServiceType(agencyDao.queryForPageSql(agencyBasePageVO,params));
        agencyBasePageVO.setResultList(agencyBaseListVOS);
        Integer pageNum = agencyDao.queryForCountSql(params);
        agencyBasePageVO.page(pageNum);
        return agencyBasePageVO;
    }

    @Override
    public List<AgencyBaseListVO> findList() {
        Map<String,Object> params = new HashMap<>(16);
        params.put("deleted", false);
        params.put("state", AgencyEnum.ENABLE.getState());
        params.put("agencyReviewInfo.adopt", AUDIT_PASS);
        params.put("sort(to_number(NVL(starRating,0)))","desc");
        List<AgencyBase> agencyBases = agencyDao.queryForList(params);
        List<AgencyBaseListVO> agencyBaseListVOS = new ArrayList<>();
        if(!CollectionUtils.isEmpty(agencyBases)){
            for(AgencyBase e:agencyBases){
                AgencyBaseListVO agencyBaseListVO = new AgencyBaseListVO();
                BeanUtils.copyProperties(e,agencyBaseListVO);
                agencyBaseListVOS.add(agencyBaseListVO);
            }
        }
        return splicingServiceType(agencyBaseListVOS);
    }


    @Override
    public AgencyBaseVO findDetailById(AgencyBaseVO agencyBaseVO) {
        AgencyBase agencyBase = findById(agencyBaseVO.getId());
        agencyBaseVO  = Convert.convertAgencyBaseVO(agencyBase);
        List<ProjectInvite> invites = projectInviteService.findWinBidInfoByAgencyId(agencyBase.getId());
        List<ProjectInviteVO> list = new ArrayList<>();
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (ProjectInvite invite : invites) {
            ProjectInviteVO projectInviteVO = new ProjectInviteVO();
            ProjectPublic projectPublic = projectPublicService.findById(invite.getProjectPublicId());
            projectInviteVO.setId(invite.getId());
            projectInviteVO.setProjectId(projectPublic.getId());
            projectInviteVO.setReleaseTime(dateTimeFormat.format(projectPublic.getProjectPublicAudit().getAuditTime()));
            projectInviteVO.setProjectName(projectPublic.getProjectName());
            if(projectPublic.getAgencyRegisterBase() != null) {
                projectInviteVO.setUnitName(projectPublic.getAgencyRegisterBase().getUnitName());
            }
//            projectInviteVO.setWinBidTime(dateTimeFormat.format(invite.getApplyTime()));
            list.add(projectInviteVO);
        }
        agencyBaseVO.setBidInfoList(list);
        agencyBaseVO.getAuthPersonnelVOS().forEach(e-> e.setServiceName(serviceName(e.getServiceType())));
        return agencyBaseVO;
    }

    /**
     * 对服务类型进行拼接显示
     */
    private String serviceName(String serviceType){
        StringBuffer serviceName = new StringBuffer();
        String[] strArray = serviceType.split(",");
        for(int i = 0; i < strArray.length; i++){
            Qualification qualification = qualificationCategoryService.findByLevelCode(strArray[i]);
            serviceName.append(qualification.getQualityName()).append(",");
        }
        String serviceNameStr = serviceName.toString();
        return serviceNameStr.substring(0,serviceNameStr.length()-1);
    }

    /**
     * 进驻机构数量
     *
     * @return
     */
    @Override
    public Integer registerNum() {
        Map<String,Object> params = new HashMap<>(16);
        params.put("deleted", false);
        params.put("state", AgencyEnum.ENABLE.getState());
        params.put("agencyReviewInfo.adopt", AUDIT_PASS);
        return agencyDao.queryForCount(params);
    }

    /**
     * 用于审核页面
     * @param page
     * @param params
     * @return
     */
    @Override
    public Page<AgencyBase> findPageInfo(Page page, Map<String, Object> params) {
        int total = agencyDao.queryForCount(params);
        List<AgencyBase> list = agencyDao.queryForPage(page, params);
        return new Page(page.getCurPage(), page.getPer(), total, list);
    }

    @Override
    public Integer countNum(Map<String, Object> params) {
        params.put("deleted", false);
        params.put("state", AgencyEnum.ENABLE.getState());
        return agencyDao.queryForCount(params);
    }

    /**
     * 统计该中介机构下没有通过审核的资质的数量
     *
     * @param params
     * @return
     */
    @Override
    public Integer queryNum(Map<String, Object> params) {
        return agencyDao.queryNum(params);
    }

    @Override
    public void changeState(AgencyBase agencyBase) {
        agencyDao.update(agencyBase);
    }

    @Override
    public Integer queryOperationAuth(Map<String, Object> params) {
        return agencyDao.queryOperationAuth(params);
    }

    /**
     * 展示可供选择的中介机构
     *
     * @param agencyBasePageVO
     * @return
     */
    @Override
    public AgencyBasePageVO showSelectAgency(AgencyBasePageVO agencyBasePageVO) {
        Map<String,Object> params = new HashMap<>(16);
        String qualificationId = agencyBasePageVO.getQualificationId();
        String qualificationLevel = agencyBasePageVO.getQualificationLevel();
        String isLocalCompany = agencyBasePageVO.getIsLocalCompany();
        /*Boolean preferential = agencyBasePageVO.getPreferential();
        String starRating = agencyBasePageVO.getStarRating();
        if(StringUtils.isNotBlank(starRating)){
            params.put("starRating",starRating);
        }*/
        if(StringUtils.isNotBlank(isLocalCompany) && "1".equals(isLocalCompany)){
            params.put("isLocalCompany","1");
        }
        Qualification qualification = qualificationCategoryService.findById(qualificationId);
        if(qualification != null){
            params.put("levelCode",qualification.getLevelCode());
            if(StringUtils.isNotBlank(qualificationLevel)) {
                params.put("qualificationLevel",qualificationLevel);
            }
        } else if(StringUtils.isNotBlank(agencyBasePageVO.getLevelCode())) {
            params.put("levelCode", agencyBasePageVO.getLevelCode());
        }
        List<String> ids = new ArrayList<>();
        List<AgencyBaseVO> agencyBaseVOS = agencyBasePageVO.getExcludeAgency();
        if(!CollectionUtils.isEmpty(agencyBaseVOS)){
            agencyBasePageVO.getExcludeAgency().forEach(e-> ids.add(e.getId()));
        }
        if(!CollectionUtils.isEmpty(ids)){
            params.put("ids",ids);
        } else if(!CollectionUtils.isEmpty(agencyBasePageVO.getIds())){
            params.put("ids",agencyBasePageVO.getIds());
        }
        // 择优选取
        /*if(preferential){
            params.put("preferential",preferential);
        }*/
        List<AgencyBaseListVO> agencyBaseListVOS = agencyDao.showSelectAgencySql(agencyBasePageVO,params);
        Integer num = agencyDao.countSelectAgency(params);
        agencyBasePageVO.setResultList(agencyBaseListVOS);
        agencyBasePageVO.page(num);
        return agencyBasePageVO;
    }


    @Override
    public List<AgencyBase> selectAgencyList(Map<String, Object> params) {
        return agencyDao.showSelectAgencySql(params);
    }

    /**
     * 查询所有机构信息
     */
    @Override
    public List<AgencyBase> findAllList() {
        Map<String, Object> params = new HashMap<>();
        params.put("deleted", false);
        params.put("state", AgencyEnum.ENABLE.getState());
        return agencyDao.queryForList(params);
    }

    /**
     * 查询项目下报名的机构
     *
     * @param params
     * @return
     */
    @Override
    public List<AgencyBaseVO> signUpAgencys(Map<String, Object> params) {
        return agencyDao.signUpAgencys(params);
    }

    @Override
    public void saveAgencyInfo(AgencyBase agencyBase) {
        agencyDao.save(agencyBase);
    }

    /**
     * 只更新机构的基础信息
     *
     * @param agencyBase
     */
    @Override
    public void updateAgencyInfo(AgencyBase agencyBase) {
        agencyDao.update(agencyBase);
    }

    /**
     * 参加机构的数量
     *
     * @param projectId
     * @return
     */
    @Override
    public Integer joinAgencysNum(String projectId) {
        return agencyDao.joinAgencysNum(projectId);
    }

    /**
     * 参加机构的列表
     *
     * @param projectId
     * @return
     */
    @Override
    public List<AgencyBaseVO> joinAgencys(String projectId) {
        return agencyDao.joinAgencys(projectId);
    }

    /**
     * 删除机构及下面的所有信息
     *
     *
     */
    @Override
    public void deleteAgency(AgencyBase agencyBase) {
        try{
            agencyBase.setDeleted(true);
            agencyDao.update(agencyBase);
        }catch (Exception e){
            logger.error(e.getMessage());
        }
    }


    /**
     * 整理服务类型
     * @param agencyBaseListVOS
     * @return
     */
    private List<AgencyBaseListVO> splicingServiceType(List<AgencyBaseListVO> agencyBaseListVOS){
        agencyBaseListVOS.forEach(e->{
            List<String> serviceTypes = new ArrayList<>();
            //获取与机构关联的资质信息在根据资质信息找到对应的服务信息
            List<AgencyQualification> agencyQualifications = agencyQualificationService.findByAgencyId(e.getId());
            if(agencyQualifications==null ||agencyQualifications.size()==0){
                return;
            }
            agencyQualifications.forEach(item->{
                // 增加null判断
                if(null != item.getParentQualification() /*&& item.getAgencyQualityAudit().getAdopt().equals(AuditEnum.AUDIT_PASS.getState())*/){
                    String serviceType = item.getParentQualification().getQualityName();
                    serviceTypes.add(serviceType);
                }
            });
            StringBuilder buf=new StringBuilder();
            //去掉重复的服务类型，将服务类型进行拼接
            HashSet set = new HashSet(serviceTypes);
            set.forEach(s-> buf.append(s).append(","));
            String bufString = buf.toString();
            String serviceType =null;
            if (bufString.length()!=0){
                serviceType = bufString.substring(0,bufString.length()-1);
            }
            e.setServiceType(serviceType);
        });
        return agencyBaseListVOS;
    }

    /**
     * 条件查询列表
     * @param params
     * @return
     */
    @Override
    public List<AgencyBase> queryForList(Map<String, Object> params) {
        return agencyDao.queryForList(params);

    }

    @Override
    public List<AgencyBase> findByAgencyReviewInfo(AgencyReviewInfo agencyReviewInfo){
        Map<String,Object> map = new HashMap<>();
        map.put("review_info_id",agencyReviewInfo);
        return agencyDao.queryForList(map);
    }
}
