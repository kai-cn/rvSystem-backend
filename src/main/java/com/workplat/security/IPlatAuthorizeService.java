package com.workplat.security;

import java.util.List;

/**
 * @Desc 用户资源、角色权限校验接口
 * @ClassName IPlatAuthorizeService
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/8 21:00
 * @Version 1.0
 */
public interface IPlatAuthorizeService {

    /**
     * 获得资源权限
     * @param ssoid 用户id
     * @param resourceId
     * @return
     */
    List<PlatResourcePermission> getAuthorizedPermission(String ssoid, String resourceId);

    /**
     * 获取应用权限
     * @param ssoid 用户id
     * @return
     */
    List<PlatResourcePermission> getApplicationPermission(String ssoid);

    /**
     * 判断用户是否有某个角色权限
     * @param ssoid 用户id
     * @param groupId 用户组id
     * @return
     */
    boolean hasRole(String ssoid,String groupId);

    /**
     * 判断是否有某个资源权限
     * @param ssoid 用户id
     * @param groupCode 用户组编码
     * @return
     */
    boolean hasPermission(String ssoid,String groupCode);
}
