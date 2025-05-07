package com.ruoyi.project.system.controller;

import java.util.*;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.security.LoginUser;
import com.workplat.approval.business.estate.utils.MacAddressUtilController;
import com.workplat.approval.entity.Bureau;
import com.workplat.approval.imall.entity.JxLoginRecord;
import com.workplat.approval.imall.security.JxAuthenticateConstant;
import com.workplat.approval.imall.service.AgencyBaseYsService;
import com.workplat.approval.manage.system.BureauService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.utils.convert.login.LoginConvert;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.AgencyQualificationVO;
import com.workplat.imall.vo.AuthPersonnelVO;
import com.workplat.imall.vo.RegisterVO;
import com.workplat.imall.vo.login.EntrustUserInfoVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.framework.security.LoginBody;
import com.ruoyi.framework.security.service.SysLoginService;
import com.ruoyi.framework.security.service.SysPermissionService;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.project.system.domain.SysMenu;
import com.ruoyi.project.system.domain.SysUser;
import com.ruoyi.project.system.service.ISysMenuService;

/**
 * 登录验证
 *
 * @author ruoyi
 */
@RestController
public class SysLoginController
{
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;
    @Autowired
    private AgencyBaseYsService agencyBaseYsService;
    @Autowired
    private BureauService bureauService;

    /**
     * 登录方法
     *
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody loginBody)
    {
        AjaxResult ajax = AjaxResult.success();
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                loginBody.getUuid());
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo()
    {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);

        AgencyBase agencyBase = agencyBaseYsService.findById(user.getAgencyId());
        if(null != agencyBase) {
//            EntrustUserInfoVO entrustUserInfoVO = LoginConvert.convertAgencyUserInfoVO(agencyBase);
            Map<String,Object> result = new HashMap<>();
            //机构用户id
            result.put("agencyId", agencyBase.getId());

            if(StringUtils.isNotBlank(agencyBase.getAgencyType()) && "1".equals(agencyBase.getAgencyType())) {
                Bureau bureau = bureauService.getBureauByAgencyId(agencyBase.getId());
                if (bureau != null) {
                    result.put("bureauDeptId", bureau.getId());
                    result.put("auditStatus", "1");
                    loginUser.setBureauCode(bureau.getId());
                }
            } else {
                result.put("auditStatus", agencyBase.getAgencyReviewInfo().getAdopt());
            }
            //机构用户名

//            result.put("userInfo", entrustUserInfoVO);
            //是否补全标识
            result.put("completion", agencyBase.getCompletion());
            //类型区分是机构端还是委托端
//            result.put("type", "1");
            //登录账号用户名
            result.put("username", user.getUserName());
            //登录联系人电话
            result.put("linkManPhone", agencyBase.getLinkManPhone());
            result.put("name", agencyBase.getName());
            result.put("faren", agencyBase.getFaren());
            result.put("shxydm", agencyBase.getShxydm());
            result.put("validityDate", agencyBase.getValidityDate());
            result.put("validityEndDate", agencyBase.getValidityEndDate());
            result.put("organizationName", CacheDict.dictMap.get(DictionaryConstants.ZJCS_ORGAN_TYPE).get(agencyBase.getUnitType()));

            result.put("token", loginUser.getToken());

            ajax.put("agencyInfo", result);
        }
        return ajax;
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters()
    {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return AjaxResult.success(menuService.buildMenus(menus));
    }
}
