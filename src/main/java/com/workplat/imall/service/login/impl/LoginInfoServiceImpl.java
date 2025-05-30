package com.workplat.imall.service.login.impl;

import com.google.common.collect.Maps;
import com.ruoyi.common.enums.UserStatus;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.project.system.domain.SysDept;
import com.ruoyi.project.system.domain.SysUser;
import com.ruoyi.project.system.mapper.SysDeptMapper;
import com.ruoyi.project.system.service.ISysUserService;
import com.workplat.approval.exception.BusinessException;
import com.workplat.approval.imall.service.ForbiddenRecordService;
import com.workplat.common.Page;
import com.workplat.imall.dao.login.LoginInfoDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.trustregister.AgencyAuthorizedPerson;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.imallenum.AccountStateEnum;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.imallenum.TypeEnum;
import com.workplat.imall.service.AgencyQualificationService;
import com.workplat.imall.service.AgencyReviewInfoService;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.AuthPersonnelService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.service.trustregister.AgencyAuthorizedPersonService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.utils.JwtToken;
import com.workplat.imall.utils.MD5Util;
import com.workplat.imall.utils.convert.login.LoginConvert;
import com.workplat.imall.vo.accountmanage.AccountVO;
import com.workplat.imall.vo.login.AioLoginInfoVO;
import com.workplat.imall.vo.login.AioLoginResultVO;
import com.workplat.imall.vo.login.EntrustUserInfoVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class LoginInfoServiceImpl implements LoginInfoService{

    public final static String YES = "1";
    public final static String NO = "0";

    @Autowired
    private LoginInfoDao loginInfoDao;

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private AgencyRegisterService agencyRegisterService;

    @Autowired
    private AgencyQualificationService agencyQualificationService;

    @Autowired
    private AuthPersonnelService authPersonnelService;

    @Autowired
    private AgencyAuthorizedPersonService agencyAuthorizedPersonService;

    @Autowired
    private ProjectPublicService projectPublicService;

    @Autowired
    private ProjectInviteService projectInviteService;
    @Autowired
    private AgencyReviewInfoService agencyReviewInfoService;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private SysDeptMapper sysDeptMapper;
    @Autowired
    private ForbiddenRecordService forbiddenRecordService;

    @Override
    public void save(LoginInfoVO loginInfoVO) {
        LoginInfo loginInfo = LoginConvert.convertLoginInfoDao(loginInfoVO);

        loginInfoDao.save(loginInfo);
    }

    @Override
    public LoginInfo findByUsername(String username) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("deleted",false);
        params.put("username",username);
        params.put("state",AccountStateEnum.ENABLE.getState());
        LoginInfo loginInfo = null;
        List<LoginInfo>loginInfos = loginInfoDao.queryForList(params);
        if(!CollectionUtils.isEmpty(loginInfos)){
            loginInfo = loginInfos.get(0);
        }
        return loginInfo;
    }

    @Override
    public int getUsernameLength(String username) {
        return loginInfoDao.getUsernameLength(username);
    }

    /**
     * 校验用户名唯一性
     *
     * @param loginInfoVO
     */
    @Override
    public void checkLoginInfo(LoginInfoVO loginInfoVO) throws Exception {
       if(!checkUsername(loginInfoVO)){
           throw new Exception("用户名已存在");
       }
       /*if(!checkLinkManPhone(loginInfoVO)){
           throw new Exception("联系电话已存在");
       }*/
    }

    @Override
    public void update(LoginInfo loginInfo) {
        loginInfoDao.update(loginInfo);
    }

    /**
     * 根据关系id查询
     *
     * @param relationId
     */
    @Override
    public LoginInfo findByRelationId(String relationId) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("deleted",false);
        params.put("relationId",relationId);
        List<LoginInfo> loginInfos = loginInfoDao.queryForList(params);
        if(CollectionUtils.isEmpty(loginInfos)){
            return null;
        }
        return loginInfos.get(0);
    }

    /**
     * 查询所有的账户信息
     *
     * @param page
     * @param params
     * @return
     */
    @Override
    public Page<AccountVO> queryAllAccounts(Page page, Map<String, Object> params) {
        List<AccountVO> accountVOS = loginInfoDao.queryForPageSql(page,params);
        Integer num = loginInfoDao.countForAccount(params);
        page.setResultList(accountVOS);
        page.page(num);
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void doForbidden(String accountId, String forbiddenDuration, String forbiddenReason, String userName) throws Exception {
        this.accountForbidden(accountId);
        forbiddenRecordService.save(accountId, forbiddenDuration, forbiddenReason, userName);
    }

    /**
     * 禁用账号
     *
     * @param accountId
     * @return
     */
    @Override
    public void accountForbidden(String accountId) throws Exception {
        try{
            //1.禁用账号。
            LoginInfo loginInfo = loginInfoDao.findLoad(accountId);
            loginInfo.setState(AccountStateEnum.FORBIDDEN.getState());
            loginInfoDao.update(loginInfo);
            //禁用用户
            updateSysUserStatus(loginInfo.getRelationId(), UserStatus.DISABLE, false);

            //2.将机构设置成失效
            String type = loginInfo.getRelationType();
            if(TypeEnum.AGENCY_TYPE.getValue().equals(type)){
                AgencyBase agencyBase = agencyService.findById(loginInfo.getRelationId());
                agencyBase.setState(AgencyEnum.FORBIDDEN.getState());
                agencyService.updateAgencyInfo(agencyBase);
                //禁用账号下面的报名信息应该也被禁用进行逻辑删除
                List<ProjectInvite> projectInvites = projectInviteService.findByAgencyId(agencyBase.getId());
                projectInvites.forEach(e->{
                    e.setDeleted(true);
                    projectInviteService.update(e);
                });
            }
            if(TypeEnum.PROJECT_TYPE.getValue().equals(type)){
                AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(loginInfo.getRelationId());
                agencyRegisterBase.setState(AgencyEnum.FORBIDDEN.getState());
                agencyRegisterService.update(agencyRegisterBase);
                //禁用委托方的发布项目应该也被禁用进行逻辑删除
                List<ProjectPublic> projectPublics = projectPublicService.findListByEntrustId(agencyRegisterBase.getId());
                projectPublics.forEach(e->{
                    projectPublicService.delete(e);
                });
            }

            //禁用部门
            updateDeptStatus(loginInfo.getRelationId(), UserStatus.DISABLE, false);
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception("禁用账号失败！");
        }

    }

    private void updateDeptStatus(String agencyId, UserStatus status, boolean delete) {
        SysDept sysDept = new SysDept();
        SysDept dept = sysDeptMapper.selectDeptByAgencyId(agencyId);
        if(dept == null){
            return;
        }
        sysDept.setDeptId(dept.getDeptId());
        if(delete){
            sysDept.setDelFlag("1");
        } else {
            sysDept.setStatus(status.getCode());
        }
        sysDept.setUpdateBy(SecurityUtils.getLoginUser().getUser().getNickName());
        sysDeptMapper.updateDept(sysDept);
    }

    private void updateSysUserStatus(String agencyId, UserStatus status, boolean delete) {
        SysUser sysUser = new SysUser();
        SysUser user = sysUserService.selectUserByAgencyId(agencyId);
        sysUser.setUserId(user.getUserId());
        if(delete){
            sysUser.setDelFlag("2");
        } else {
            sysUser.setStatus(status.getCode());
        }
        sysUser.setUpdateBy(SecurityUtils.getLoginUser().getUser().getNickName());
        sysUserService.updateUserStatus(sysUser);
    }

    /**
     * 启用账号
     *
     * @param accountId
     * @return
     */
    @Override
    public void accountEnable(String accountId) throws Exception {
        try{
            //1.启用账号。
            LoginInfo loginInfo = loginInfoDao.findLoad(accountId);
            loginInfo.setState(AccountStateEnum.ENABLE.getState());
            loginInfoDao.update(loginInfo);

            //启用用户
            updateSysUserStatus(loginInfo.getRelationId(), UserStatus.OK, false);
            //2.将机构设置成生效
            String type = loginInfo.getRelationType();
            if(TypeEnum.AGENCY_TYPE.getValue().equals(type)){
                AgencyBase agencyBase = agencyService.findById(loginInfo.getRelationId());
                agencyBase.setState(AgencyEnum.ENABLE.getState());
                agencyService.updateAgencyInfo(agencyBase);
                //恢复所有被删除报名信息
                List<ProjectInvite>projectInvites = projectInviteService.findDeleteProjectInvites(agencyBase.getId());
                projectInvites.forEach(e->{
                    e.setDeleted(false);
                    projectInviteService.update(e);
                });
            }
            if(TypeEnum.PROJECT_TYPE.getValue().equals(type)){
                AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(loginInfo.getRelationId());
                agencyRegisterBase.setState(AgencyEnum.ENABLE.getState());
                agencyRegisterService.update(agencyRegisterBase);
                //恢复所有发布的项目信息
                List<ProjectPublic> projectPublics = projectPublicService.findDeleteList(agencyRegisterBase.getId());
                projectPublics.forEach(e->{
                    projectPublicService.reset(e);
                });
            }

            updateDeptStatus(loginInfo.getRelationId(), UserStatus.OK, false);
            //启用部门
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception("启用账号失败！");
        }
    }

    /**
     * 删除账号
     *
     * @param accountId
     * @throws Exception
     */
    @Override
    public void deleteAccount(String accountId) throws Exception {
        try{
            //1.删除账号。
            LoginInfo loginInfo = loginInfoDao.findLoad(accountId);
            loginInfo.setDeleted(true);
            loginInfoDao.update(loginInfo);

            SysUser sysUser = sysUserService.selectUserByAgencyId(loginInfo.getRelationId());
            Long[] arr = new Long[1];
            arr[0] = sysUser.getUserId();
            sysUserService.deleteUserByIds(arr);

            //2.删除账号下所有的机构/业主信息
            String type = loginInfo.getRelationType();
            if(TypeEnum.AGENCY_TYPE.getValue().equals(type)){
                //删除所有机构信息
                AgencyBase agencyBase = agencyService.findById(loginInfo.getRelationId());
                agencyService.deleteAgency(agencyBase);
                agencyBase.getQualificationList().forEach(e->{
                    agencyQualificationService.delete(e);
                });
                agencyBase.getAuthorizedPersonnels().forEach(e->{
                    authPersonnelService.delete(e);
                });
                //删除报名信息
                List<ProjectInvite> projectInvites = projectInviteService.findByAgencyId(agencyBase.getId());
                projectInvites.forEach(e->{
                    e.setDeleted(true);
                    projectInviteService.update(e);
                });
            }
            if(TypeEnum.PROJECT_TYPE.getValue().equals(type)){
                //删除所有业主信息
                AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(loginInfo.getRelationId());
                agencyRegisterService.delete(agencyRegisterBase);
                List<AgencyAuthorizedPerson> agencyAuthorizedPeople = agencyAuthorizedPersonService.queryByAgencyId(agencyRegisterBase.getId());
                agencyAuthorizedPeople.forEach(e->{
                    agencyAuthorizedPersonService.delete(e);
                });
                //删除发布的项目
                List<ProjectPublic> projectPublics = projectPublicService.findListByEntrustId(agencyRegisterBase.getId());
                if(!CollectionUtils.isEmpty(projectPublics)){
                    projectPublics.forEach(e->{
                        projectPublicService.delete(e);
                    });
                }
            }

            SysDept sysDept = sysDeptMapper.selectDeptByAgencyId(loginInfo.getRelationId());
            sysDeptMapper.deleteDeptById(sysDept.getDeptId());

        }catch (Exception e){
            e.printStackTrace();
            throw new Exception("账号删除失败！");
        }
    }

    /**
     * 正在进行的项目无法被删除或者禁用
     *
     * @param accountId
     * @return
     */
    @Override
    public Boolean verification(String accountId) {
        LoginInfo loginInfo = loginInfoDao.findLoad(accountId);
        String type = loginInfo.getRelationType();
        if(TypeEnum.AGENCY_TYPE.getValue().equals(type)){
            //判断机构下是否有正在进行的项目
            List<ProjectPublic> projectPublics = projectPublicService.projectsInProgressByAgency(loginInfo.getRelationId());
            if (!CollectionUtils.isEmpty(projectPublics)){
                //存在正在进行的项目
                return true;
            }
        }
        if(TypeEnum.PROJECT_TYPE.getValue().equals(type)){
            //判断委托方是否有正在进行的项目
            List<ProjectPublic> projectPublics =projectPublicService.projectsInProgressByentrust(loginInfo.getRelationId());
            if(!CollectionUtils.isEmpty(projectPublics)){
                //存在正在进行的项目
                return true;
            }
        }
        return false;
    }

    /**
     * 检查用户名是否存在
     * @param loginInfoVO
     * @return
     */
    public Boolean checkUsername(LoginInfoVO loginInfoVO){
        Map<String,Object> params = new HashMap<>(16);
        String username = loginInfoVO.getUsername();
        params.put("deleted",false);
        params.put("username",username);
        List<LoginInfo> loginInfos = loginInfoDao.queryForList(params);
        if(loginInfos.size()>0){
            return false;
        }
        return true;
    }

    /**
     * 检查联系电话是否存在
     * @param loginInfoVO
     * @return
     */
    public Boolean checkLinkManPhone(LoginInfoVO loginInfoVO){
        Map<String,Object> params = new HashMap<>(16);
        String linkManPhone = loginInfoVO.getLinkManPhone();
        params.put("deleted",false);
        params.put("linkManPhone",linkManPhone);
        List<LoginInfo> loginInfos = loginInfoDao.queryForList(params);
        if(loginInfos.size()>0){
            return false;
        }
        return true;
    }


    /**
     * 查询所有的账户信息
     *
     * @param page
     * @param params
     * @return
     */
    @Override
    public Page<AccountVO> queryAllAccountsYs(Page page, Map<String, Object> params) {
        List<AccountVO> accountVOS = loginInfoDao.queryForPageSqlYs(page,params);
        Integer num = loginInfoDao.countForAccountYs(params);
        page.setResultList(accountVOS);
        page.page(num);
        return page;
    }

    @Override
    public LoginInfo findById(String id) {
        return loginInfoDao.findLoad(id);
    }

    @Override
    public LoginInfo findNotDeletedByUsername(String username) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("deleted",false);
        params.put("username",username);
        LoginInfo loginInfo = null;
        List<LoginInfo>loginInfos = loginInfoDao.queryForList(params);
        if(!CollectionUtils.isEmpty(loginInfos)){
            loginInfo = loginInfos.get(0);
        }
        return loginInfo;
    }

    @Override
    public void reset(String accountId) {
        LoginInfo loginInfo = findById(accountId);
        String password = MD5Util.MD5Encode("111111");
        loginInfo.setPassword(password);
        update(loginInfo);
    }

    @Override
    public AioLoginResultVO aioLogin(AioLoginInfoVO aioLoginInfoVO) {
        AioLoginResultVO aioLoginResultVO = new AioLoginResultVO();
        String shxydm = aioLoginInfoVO.getShxydm();
        String linkManPhone = aioLoginInfoVO.getLinkManPhone();
        Map<String,Object> paramsMap = Maps.newHashMap();
        paramsMap.put("deleted",false);
        paramsMap.put("shxydm",shxydm);
        List<AgencyBase> list = agencyService.queryForList(paramsMap);
        AgencyBase agencyBase = null;
        LoginInfo loginInfo = null;
        if(!CollectionUtils.isEmpty(list)){
            agencyBase = list.get(0);
        }
        // 1.判断用户是否授权企业
        // 1.查询关联的企业下是否存在账号，存在则不创建，不存在则创建
        if(agencyBase == null){
            // 创建机构信息
            agencyBase = new AgencyBase();
            BeanUtils.copyProperties(aioLoginInfoVO,agencyBase);
            agencyBase.setCompletion(YES);
            agencyService.saveAgencyInfo(agencyBase);
            // 创建用户登录信息
            loginInfo = addAgencyAccount(agencyBase,linkManPhone);
        }else{
            loginInfo = findByRelationId(agencyBase.getId());
            if(loginInfo == null){
                loginInfo = addAgencyAccount(agencyBase,linkManPhone);
            }
        }
        // 2.登录校验
        if(loginInfo == null){
            throw new BusinessException("登录失败！");
        }
        EntrustUserInfoVO entrustUserInfoVO = LoginConvert.convertAgencyUserInfoVO(agencyBase);
        Map<String,Object> resultMap = Maps.newHashMap();
        resultMap.put("type",loginInfo.getRelationType());
        resultMap.put("username",loginInfo.getUsername());
        resultMap.put("linkManPhone",loginInfo.getLinkManPhone());
        resultMap.put("token", JwtToken.makeToken(agencyBase.getId(),loginInfo.getRelationType()));
        resultMap.put("agencyId",agencyBase.getId());
        resultMap.put("userInfo",entrustUserInfoVO);
        resultMap.put("completion",agencyBase.getCompletion());
        aioLoginResultVO.setData(resultMap);
        return aioLoginResultVO;
    }

    // 添加机构的账号
    LoginInfo addAgencyAccount(AgencyBase agencyBase,String linkManPhone){
        // 随机生成一个6位数密码之后第一次登陆需要修改
        String pw = "111111";
        String password = MD5Util.MD5Encode(pw);
        String shxydm = agencyBase.getShxydm();
        String username = shxydm.substring(shxydm.length()-8);
        LoginInfo loginInfo = new LoginInfo();
        loginInfo.setUsername(username);
        loginInfo.setPassword(password);
        loginInfo.setRelationId(agencyBase.getId());
        loginInfo.setRelationType(TypeEnum.AGENCY_TYPE.getValue());
        loginInfo.setLinkManPhone(linkManPhone);
        loginInfoDao.save(loginInfo);
        return loginInfo;
    }



    @Override
    public void completeAccount(String userId, String username, String password) {
        LoginInfo loginInfo = loginInfoDao.findLoad(userId);
        if(loginInfo == null){
            throw new BusinessException("登录失败！");
        }
        loginInfo.setUsername(username);
        loginInfo.setPassword(password);
        loginInfo.setState(AccountStateEnum.ENABLE.getState());
        loginInfoDao.update(loginInfo);
    }

    @Override
    public void updateLoginInfo(LoginInfo loginInfo) {
        loginInfoDao.update(loginInfo);
    }

}
