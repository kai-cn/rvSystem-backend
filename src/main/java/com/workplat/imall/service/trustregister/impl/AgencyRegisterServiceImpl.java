package com.workplat.imall.service.trustregister.impl;

import com.google.common.collect.Maps;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.dao.AgencyAnnexDao;
import com.workplat.imall.dao.BaseInfoDirectoryDao;
import com.workplat.imall.dao.login.LoginInfoDao;
import com.workplat.imall.dao.trustregister.AgencyAuthorizedPersonDao;
import com.workplat.imall.dao.trustregister.AgencyRegisterDao;
import com.workplat.imall.dao.trustregister.ProjectAuditDao;
import com.workplat.imall.entity.AgencyAnnex;
import com.workplat.imall.entity.AgencyMaterialDirectory;
import com.workplat.imall.entity.BaseInfoDirectory;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.trustregister.AgencyAuthorizedPerson;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.entity.trustregister.ProjectAudit;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.service.AgencyMaterialDirectoryService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.login.UserVerificationService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.utils.JwtToken;
import com.workplat.imall.utils.MD5Util;
import com.workplat.imall.utils.convert.login.LoginConvert;
import com.workplat.imall.vo.AgencyAnnexVO;
import com.workplat.imall.vo.AgencyMaterialDirectoryVO;
import com.workplat.imall.vo.UnitAgentInfoVO;
import com.workplat.imall.vo.login.EntrustUserInfoVO;
import com.workplat.imall.vo.register.PushRegisterVO;
import com.workplat.imall.vo.register.UnitBaseInfoVO;
import com.workplat.project.PropertiesConstants;
import com.workplat.project.utils.Base64Converter;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyRegisterServiceImpl implements AgencyRegisterService {

    /**
     * 委托注册页面第一页的上传材料目录种类
     */
    public static final String TRUST_REGISTRATION_FIRST = "4";
    /**
     * 审核标识
     */
    public static final String AUDIT_PASS = "1";

    @Autowired
    private AgencyMaterialDirectoryService agencyMaterialDirectoryService;

    @Autowired
    private AgencyRegisterDao agencyRegisterDao;

    @Autowired
    private AgencyAuthorizedPersonDao agencyAuthorizedPersonDao;

    @Autowired
    private BaseInfoDirectoryDao baseInfoDirectoryDao;

    @Autowired
    private AgencyAnnexDao agencyAnnexDao;

    @Autowired
    private ProjectAuditDao projectAuditDao;

    @Autowired
    private LoginInfoDao loginInfoDao;

    @Autowired
    private ProjectPublicService projectPublicService;

    @Autowired
    private UserVerificationService userVerificationService;

    @Autowired
    private LoginInfoService loginInfoService;


    @Override
    public Map<String, Object> registerDictFirst() {
        Map<String,Object> result = Maps.newLinkedHashMap();
        //机构代码类型
        Map<String,String> organizationCodeMap = CacheDict.dictMap.get(DictionaryConstants.IMALL_ORGANIZATION_CODE);
        //机构类型
        Map<String,String> organizationMap = CacheDict.dictMap.get(DictionaryConstants.ZJCS_ORGAN_TYPE);
        //机构经济类型
        Map<String,String> economyTypeMap = CacheDict.dictMap.get(DictionaryConstants.IMALL_ECONOMY_TYPE);
        //机构行业类型
        Map<String,String> industryTypeMap = CacheDict.dictMap.get(DictionaryConstants.ZJCS_INDUSTRY_TYPE);
        //证件类型
        Map<String,String> certificateMap  = CacheDict.dictMap.get(DictionaryConstants.CACHE_IDENTITY_TYPE_ID);
        //币种
        Map<String,String> currencyMap  = CacheDict.dictMap.get(PropertiesConstants.PROJECT_CURRENCY);
        //上传材料目录
        Map<String,Object> params = Maps.newLinkedHashMap();
        params.put("pageType",TRUST_REGISTRATION_FIRST);
        List<AgencyMaterialDirectory> agencyMaterialDirectoryList = agencyMaterialDirectoryService.findList(params);
        result.put("organizationCodeMap",organizationCodeMap);
        result.put("organizationMap",organizationMap);
        result.put("certificateMap",certificateMap);
        result.put("currencyMap",currencyMap);
        result.put("agencyMaterialDirectoryList",agencyMaterialDirectoryList);
        result.put("economyTypeMap",economyTypeMap);
        result.put("industryTypeMap",industryTypeMap);
        return result;
    }


    @Override
    public AgencyRegisterBase saveAgencyRegisterBase(AgencyRegisterBase agencyRegisterBase) {
        agencyRegisterDao.save(agencyRegisterBase);
        return agencyRegisterBase;
    }

    @Override
    public Map<String,Object> saveUnitBaseInfoVO(UnitBaseInfoVO unitBaseInfoVO) {
        Map<String,Object> result = new HashMap<>();
        if (unitBaseInfoVO.getUserName() == null || "".equals(unitBaseInfoVO.getUserName())){
            result.put("flag",false);
            result.put("message","用户名不能为空！");
            return result;
        }
        List<AgencyMaterialDirectoryVO> baseInfoMaterialDirectoryVOS = unitBaseInfoVO.getBaseInfoMaterialDirectoryVOS();
        List<UnitAgentInfoVO> unitAgentInfoVOS = unitBaseInfoVO.getUnitAgentInfoVOS();
        //验证 手机号、用户名、社会信用代码是否唯一
        Map<String,Object> params = new HashMap<>();
        params.put("deleted",false);
        params.put("mobilePhone",unitBaseInfoVO.getMobilePhone());
        List<AgencyRegisterBase> list = agencyRegisterDao.queryForList(params);
        if (!list.isEmpty()){
            result.put("flag",false);
            result.put("message","联系人手机号码已存在！");
            return result;
        }
        params.clear();
        params.put("deleted",false);
        params.put("socialCreditCode",unitBaseInfoVO.getSocialCreditCode());
        list = agencyRegisterDao.queryForList(params);
        if (!list.isEmpty()){
            result.put("flag",false);
            result.put("message","社会统一信用代码已存在！");
            return result;
        }
        params.clear();
        params.put("deleted",false);
        params.put("userName",unitBaseInfoVO.getUserName());
        List<LoginInfo> loginInfos = loginInfoDao.queryForList(params);
        if (!loginInfos.isEmpty()){
            result.put("flag",false);
            result.put("message","用户名已存在！");
            return result;
        }
        AgencyRegisterBase agencyRegisterBase = getAgencyBase(unitBaseInfoVO);
        //保存默认的审核信息
        ProjectAudit projectAudit = new ProjectAudit();
        projectAuditDao.save(projectAudit);
        agencyRegisterBase.setProjectAudit(projectAudit);
        String  agencyBaseId = saveAgencyRegisterBase(agencyRegisterBase).getId();

        //保存基本事项目录和材料入库 这边绑定的是AgencyBase的id
        saveMaterial(baseInfoMaterialDirectoryVOS,agencyBaseId);
        LoginInfo loginInfo = new LoginInfo();
        loginInfo.setUsername(unitBaseInfoVO.getUserName());
        String originPassword = unitBaseInfoVO.getPassword();
        String password = MD5Util.MD5Encode(originPassword);
        loginInfo.setPassword(password);
        loginInfo.setLinkManPhone(unitBaseInfoVO.getMobilePhone());
        loginInfo.setRelationId(agencyBaseId);
        loginInfo.setRelationType("1");
        loginInfoDao.save(loginInfo);
        //判断授权人信息是否为空 不为空保存授权人信息
        if (!unitAgentInfoVOS.isEmpty()){
            for (UnitAgentInfoVO unitAgentInfoVO:unitAgentInfoVOS){
                AgencyAuthorizedPerson agencyAuthorizedPerson = new AgencyAuthorizedPerson();
                BeanUtils.copyProperties(unitAgentInfoVO, agencyAuthorizedPerson);
                agencyAuthorizedPerson.setAgencyBaseId(agencyBaseId);
                //保存授权人信息
                agencyAuthorizedPersonDao.save(agencyAuthorizedPerson);
            }
        }
        result.put("flag",true);
        return  result;
    }

    @Override
    public AgencyRegisterBase findByMobilePhone(String mobilePhone) {
        Map<String,Object> params = new HashMap<>();
        params.put("deleted",false);
        params.put("mobilePhone",mobilePhone);
        List<AgencyRegisterBase> list = agencyRegisterDao.queryForList(params);
        AgencyRegisterBase agencyRegisterBase = null;
        if (!CollectionUtils.isEmpty(list)){
            agencyRegisterBase = list.get(0);
        }
        return agencyRegisterBase;
    }

    @Override
    public Map<String, Object> pushRegisterSave(PushRegisterVO pushRegisterVO) throws Exception {

        AgencyRegisterBase agencyRegisterBase = new AgencyRegisterBase();
        BeanUtils.copyProperties(pushRegisterVO,agencyRegisterBase);
        Map<String, Object> result = new HashMap<>();
        //保存审核信息
        ProjectAudit projectAudit = new ProjectAudit();
        //推送过来的信息 默认状态为补全信息
        projectAudit.setAdopt("3");
        projectAuditDao.save(projectAudit);
        agencyRegisterBase.setProjectAudit(projectAudit);
        saveAgencyRegisterBase(agencyRegisterBase);
        //同时要生成一条项目发布的数据放在草稿箱
        pushRegisterVO.setId(agencyRegisterBase.getId());
        String projectId = projectPublicService.saveProjectPublicByAgencyItem(pushRegisterVO);
        //默认生成一个111111的密码
        String pw = "111111";
        String password = MD5Util.MD5Encode(pw);
        LoginInfo loginInfo = new LoginInfo();
        String socialCreditCode = agencyRegisterBase.getSocialCreditCode();
        String username = socialCreditCode.substring(socialCreditCode.length()-8);
        loginInfo.setUsername(username);
        loginInfo.setPassword(password);
        loginInfo.setRelationId(agencyRegisterBase.getId());
        loginInfo.setRelationType("1");
        loginInfoDao.save(loginInfo);
        result.put("userName",username);
        result.put("password",password);
        result.put("projectId",projectId);
        return result;
    }

    @Override
    public AgencyRegisterBase findById(String id) {
        return agencyRegisterDao.findLoad(id);
    }

    @Override
    public void update(AgencyRegisterBase agencyRegisterBase) {
        agencyRegisterDao.update(agencyRegisterBase);
    }

    @Override
    public List<AgencyRegisterBase> findPageInfo(Page page, Map<String, Object> params) {
        params.put("deleted", false);
        params.put("state", AgencyEnum.ENABLE.getState());
        return agencyRegisterDao.queryForPage(page,params);
    }

    @Override
    public Integer countNum(Map<String, Object> params) {
        params.put("deleted", false);
        params.put("state", AgencyEnum.ENABLE.getState());
        return agencyRegisterDao.queryForCount(params);
    }

    /**
     * 根据社会信用代码查询业主信息
     *
     * @param socialCreditCode
     * @return
     */
    @Override
    public AgencyRegisterBase findBySocialCreditCode(String socialCreditCode) {
        Map<String, Object> params = new HashMap<>();
        params.put("deleted", false);
        params.put("socialCreditCode", socialCreditCode);
        List<AgencyRegisterBase> agencyRegisterBase = agencyRegisterDao.queryForList(params);
        if(CollectionUtils.isEmpty(agencyRegisterBase)){
            return null;
        }
        return agencyRegisterBase.get(0);
    }

    @Override
    public List<AgencyRegisterBase> queryAgencyRegisterBaseList(Map<String, Object> params) {
        return agencyRegisterDao.queryForList(params);
    }

    /**
     * 生成完账号直接登录方法
     *
     * @param map
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> singleSignOn(Map<String, Object> map) throws Exception {
        String username = map.get("userName").toString();
        String password = map.get("password").toString();
        LoginInfo loginInfo = userVerificationService.validateLogon(username,password);
        //用于委托端来区别注销信息是否完整的审核状态
        AgencyRegisterBase agencyRegisterBase = findById(loginInfo.getRelationId());
        //类型区分是机构端还是委托端
        map.put("type",loginInfo.getRelationType());
        //登录账号用户名
        map.put("username",loginInfo.getUsername());
        //登录联系人电话
        map.put("linkManPhone",loginInfo.getLinkManPhone());
        //保存token
        map.put("token", JwtToken.makeToken(agencyRegisterBase.getId(),loginInfo.getRelationType()));
        if(!StringUtils.isEmpty(agencyRegisterBase)){
            EntrustUserInfoVO entrustUserInfoVO = LoginConvert.convertEntrustUserInfoVO(agencyRegisterBase);
            map.put("userInfo",entrustUserInfoVO);
            map.put("agencyId",agencyRegisterBase.getId());
        }
        map.remove("userName");
        map.remove("password");
        return map;
    }

    /**
     * 已有账号跳过注册直接登录方法
     *
     * @param pushRegisterVO
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> singleSignWithAccount(PushRegisterVO pushRegisterVO) throws Exception {
        // 社会信用代码解密
        String socialCreditCode = pushRegisterVO.getSocialCreditCode();
        String decodeCode = Base64Converter.decode(socialCreditCode);
        Map<String,Object> params = new HashMap<>();
        Map<String,Object> map = new HashMap<>();
        params.put("deleted",false);
        params.put("socialCreditCode",decodeCode);
        List<AgencyRegisterBase> list = queryAgencyRegisterBaseList(params);
        if(!CollectionUtils.isEmpty(list)){
            AgencyRegisterBase agencyRegisterBase = list.get(0);
            //生成项目草稿
            pushRegisterVO.setId(agencyRegisterBase.getId());
            String projectId = projectPublicService.saveProjectPublicByAgencyItem(pushRegisterVO);
            LoginInfo loginInfo = loginInfoService.findByRelationId(agencyRegisterBase.getId());
            EntrustUserInfoVO entrustUserInfoVO = LoginConvert.convertEntrustUserInfoVO(agencyRegisterBase);
            map.put("userInfo",entrustUserInfoVO);
            map.put("agencyId",agencyRegisterBase.getId());
            map.put("projectId",projectId);
            if(!StringUtils.isEmpty(loginInfo)){
                //类型区分是机构端还是委托端
                map.put("type",loginInfo.getRelationType());
                //登录账号用户名
                map.put("username",loginInfo.getUsername());
                //登录联系人电话
                map.put("linkManPhone",loginInfo.getLinkManPhone());
                //保存token
                map.put("token", JwtToken.makeToken(agencyRegisterBase.getId(),loginInfo.getRelationType()));
            }
        }else{
            map=null;
        }
        return map;
    }

    /**
     * 删除
     *
     * @param agencyRegisterBase
     */
    @Override
    public void delete(AgencyRegisterBase agencyRegisterBase) {
        agencyRegisterBase.setDeleted(true);
        agencyRegisterDao.update(agencyRegisterBase);
    }

    @Override
    public List<AgencyRegisterBase> registers() {
        Map<String,Object> params = Maps.newHashMap();
        params.put("deleted", false);
        params.put("state", AgencyEnum.ENABLE.getState());
        params.put("projectAudit.adopt", AUDIT_PASS);
        return agencyRegisterDao.queryForList(params);
    }


    public AgencyRegisterBase getAgencyBase(UnitBaseInfoVO unitBaseInfoVO){
        AgencyRegisterBase agencyRegisterBase = new AgencyRegisterBase();
        BeanUtils.copyProperties(unitBaseInfoVO,agencyRegisterBase);
        return agencyRegisterBase;
    }


    public void saveMaterial(List<AgencyMaterialDirectoryVO> baseInfoMaterialDirectoryVOS,String agencyBaseId){
        //遍历基本事项目录
        if (!baseInfoMaterialDirectoryVOS.isEmpty()){
            //存入数据
            for (AgencyMaterialDirectoryVO agencyMaterialDirectoryVO : baseInfoMaterialDirectoryVOS){
                //根据id查询到对应目录基本信息
                AgencyMaterialDirectory agencyMaterialDirectory = agencyMaterialDirectoryService.findById(agencyMaterialDirectoryVO.getId());
                BaseInfoDirectory baseInfoDirectory = new BaseInfoDirectory();
                //设置目录基本信息
                baseInfoDirectory.setAgencyMaterialDirectory(agencyMaterialDirectory);
                //设置对应事项id
                baseInfoDirectory.setBaseInfoId(agencyBaseId);
                baseInfoDirectoryDao.save(baseInfoDirectory);
                //获取传过来的对应目录下的文件集合
                List<AgencyAnnexVO> agencyAnnexVOS = agencyMaterialDirectoryVO.getAgencyAnnexVOS();
                //遍历传回来的文件
                if (!agencyAnnexVOS.isEmpty()){
                    //给材料文件实体赋值
                    for (AgencyAnnexVO agencyAnnexVO:agencyAnnexVOS){
                        AgencyAnnex agencyAnnex = new AgencyAnnex();
                        agencyAnnex.setFileId(agencyAnnexVO.getFileId());
                        agencyAnnex.setFileName(agencyAnnexVO.getFileName());
                        agencyAnnex.setFileSize(agencyAnnexVO.getFileSize());
                        agencyAnnex.setFileType(agencyAnnexVO.getFileType());
                        agencyAnnex.setSort(agencyAnnexVO.getSort());
                        agencyAnnex.setBaseInfoDirectory(baseInfoDirectory);
                        //保存上传材料信息
                        agencyAnnexDao.save(agencyAnnex);
                    }
                }
            }
        }
    }
}
