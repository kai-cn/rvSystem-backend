package com.workplat.utils;

import com.workplat.cache.CacheProperties;
import com.workplat.common.SendRequestUtil;
import com.workplat.singleSignOn.util.SsoRSAUtil;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.net.URLEncoder;

/**
 * @author 陆燚恺
 * @ClassName com.workplat.utils
 * @Description RMC调用地址工具类
 * @Date 2020/5/26 9:11 上午
 * @Version 1.0.0
 **/
public class RMCUtils {
    //系统参数授权地址
    private static final String RMC_ADDR = CacheProperties.propertiesMap.get("RMC.API");
    //RMC RSA公钥
    private static final String RMC_RSA_PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCCR108s3KIaaArf6fB+Fy4jNvQg5diM03mBgbTlH/Q5iYiy/cyNOb69COCzn58XT5DcTEpsoibisfMGq8znEjHpgShPd6iZvPB8hDkIll8/XPH6yvia66boNM6aWy2H5P9+Q9ZKQ1C9nN+PzrQbIdhr7H+XcuWo+PkvlhYUKEDhwIDAQAB";

    /**
     * 登录系统
     *
     * @param loginName
     * @param password
     * @return
     */
    public static String authenticateBase(String loginName, String password) {
        //认证调用地址
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/authenticateBase");
        authenteAddr.append("/" + loginName);
        authenteAddr.append("/" + password);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据token获取userInfo信息
     *
     * @param accessToken
     * @return
     */
    public static String ssoInfo(String accessToken) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/ssoInfo");
        authenteAddr.append("/" + accessToken);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据userId获取userInfo信息
     *
     * @param userId
     * @return
     */
    public static String userInfo(String userId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/userInfo");
        authenteAddr.append("/" + userId);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据考勤号获取userInfo信息
     *
     * @param attendanceId
     * @return
     */
    public static String userInfoWithAttendanceId(String attendanceId, String bureauCode) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/userInfo/withAttendanceId");
        authenteAddr.append("?attendanceId=" + attendanceId);
        authenteAddr.append("&bureauCode=" + bureauCode);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据用户名获得用户列表
     *
     * @param loginName
     * @return
     */
    public static String userInfoWithLoginName(String loginName) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/queryForList");
        authenteAddr.append("?loginName=" + loginName);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据用户身份证号码获得用户列表
     *
     * @param cardNum
     * @return
     */
    public static String userInfoWithCardNum(String cardNum) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/queryForList");
        authenteAddr.append("?idNum=" + cardNum);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据手机号码获得用户信息
     *
     * @param mobileNumber
     * @return
     */
    public static String userInfoWithMobileNumber(String mobileNumber) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/user/findByMobile");
        authenteAddr.append("?mobile=" + mobileNumber);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 强制更新密码
     *
     * @param userId
     * @param password
     * @return
     */
    public static String passwordForceUpdate(String userId, String password) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/password/force/update");
        authenteAddr.append("/" + userId);
        authenteAddr.append("/" + password);
        return SendRequestUtil.sendPostRequest(authenteAddr.toString(), null);
    }

    /**
     * 获取用户应用权限列表
     *
     * @param ssoid
     * @return
     */
    public static String applicationPermit(String ssoid) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/permit/applicationPermit");
        authenteAddr.append("/" + ssoid);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 获取资源权限列表
     *
     * @param ssoid
     * @param resourceId
     * @return
     */
    public static String getResourcePermit(String ssoid, String resourceId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/permit/get");
        authenteAddr.append("/" + resourceId);
        authenteAddr.append("/" + ssoid);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据资源ID获取资源信息
     *
     * @param resourceId
     * @return
     */
    public static String getResourceDetail(String resourceId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/resource/findById");
        authenteAddr.append("?resourceId=" + resourceId);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 判断用户是否在某个用户组下
     *
     * @param ssoid
     * @param groupId
     * @return
     */
    public static String hasGroupMember(String ssoid, String groupId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/permit/hasGroupMember");
        authenteAddr.append("/" + groupId);
        authenteAddr.append("/" + ssoid);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 判断用户是否有某个用户组的权限
     *
     * @param userId    用户编号
     * @param groupCode 用户组编码
     * @return
     */
    public static Boolean hasGroupPermission(String userId, String groupCode) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/authorize/hasRole");
        authenteAddr.append("?userId=" + userId);
        authenteAddr.append("&groupCode=" + groupCode);
        return Boolean.valueOf(SendRequestUtil.sendGetRequest(authenteAddr.toString()));
    }


    /**
     * 根据用户组ID获取用户列表
     *
     * @param groupId
     * @return
     */
    public static String findUserListByGroupId(String groupId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/group/members");
        authenteAddr.append("?groupId=" + groupId);
        authenteAddr.append("&limit=999");
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据部门ID获取用户列表
     *
     * @param deptId
     * @param pageSize
     * @param pageNo
     * @return
     */
    public static String findUserByDept(String deptId, int pageSize, int pageNo) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/user/findByParentId");
        authenteAddr.append("?parentId=" + deptId);
        authenteAddr.append("&page=" + pageNo);
        authenteAddr.append("&limit=" + pageSize);
        authenteAddr.append("&sort=order");
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 图片压缩
     *
     * @param fileId
     * @param width
     * @param height
     * @return
     */
    public static String compressImageURL(String fileId, int width, int height) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/file/compressPicture");
        authenteAddr.append("?fileId=" + fileId);
        authenteAddr.append("&width=" + width);
        authenteAddr.append("&height=" + height);
        return authenteAddr.toString();
    }

    /**
     * 根据文件ID生成图片URL
     *
     * @param fileId
     * @return
     */
    public static String imageURL(String fileId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/file/download");
        if (StringUtils.isEmpty(fileId)) {
            authenteAddr.append("?fileId=5f2e221af40145d585c9f2cf34a0e067");
        } else {
            authenteAddr.append("?fileId=" + fileId);
        }
        return authenteAddr.toString();
    }

    /**
     * 根据部门ID获取部门信息
     *
     * @param deptId
     * @return
     */
    public static String deptInfoById(String deptId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/department/findById");
        authenteAddr.append("?departmentId=" + deptId);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId
     * @return
     */
    public static String userInfoByUserId(String userId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/user/findById");
        authenteAddr.append("?userId=" + userId);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据手机号获取用户信息
     *
     * @param mobile
     * @return
     */
    public static String userInfoByMobile(String mobile) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/user/findByMobile");
        authenteAddr.append("?mobile=" + mobile);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据部门ID获取tree node
     *
     * @param deptId
     * @return
     */
    public static String treeNodeList(String deptId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/contacts/getAuthorizedTreeNodeList");
        if (StringUtils.isNotEmpty(deptId)) {
            authenteAddr.append("?parentId=" + deptId + "&sort=order");
        }
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 获取工作流权限
     *
     * @param postJson
     * @return
     */
    public static String workflowPermission(String postJson) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/permit/tcsp/workflow/permissions");
        return SendRequestUtil.sendPostRequest(authenteAddr.toString(), postJson);
    }

    /**
     * 根据姓名搜索用户信息
     *
     * @param searchName
     * @return
     */
    public static String searchUserByName(String searchName) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/userSearch");
        authenteAddr.append("?searchName=" + searchName);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据userId获取用户头像
     *
     * @param userId
     * @return
     */
    public static String findUserIconByUserId(String userId) {
        if (StringUtils.isNotEmpty(userId)) {
            StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/user/findById");
            authenteAddr.append("?userId=" + userId);
            String result = SendRequestUtil.sendGetRequest(authenteAddr.toString());
            JSONObject obj = JSONObject.fromObject(result);
            if (!"null".equals(obj.getString("avatar"))) {
                return imageURL(obj.getString("avatar"));
            }
        }
        return "";
    }

    /**
     * 手机号码登录 - 外网
     *
     * @param mobile
     * @return
     */
    public static String loginByMobile(String mobile) {
        String result = userInfoByMobile(mobile);
        if (StringUtils.isNotEmpty(result)) {
            JSONObject resultObj = JSONObject.fromObject(result);
            String id = resultObj.getString("id");
            return userInfo(id);
        }
        return "";
    }

    /**
     * 账号密码登录 - 外网
     *
     * @param username
     * @param password
     * @return
     * @throws Exception
     */
    public static String loginByUsernameAndPassword(String username, String password) throws Exception {
        String result = authenticateBase(username, password);
        JSONObject tokenJson = JSONObject.fromObject(result);
        if (tokenJson.getBoolean("success")) {
            String token = tokenJson.getString("token");
            return ssoInfo(token);
        }
        return "";
    }

    /**
     * 查询组织结构树 - 全部
     *
     * @return
     */
    public static String orgTreeJsonParent() {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/contacts/loadTreeJson");
        authenteAddr.append("?scopes=organization");
        authenteAddr.append("&parentId=0a22fb7effffffffb3ac338c00000001");
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据父id和查询类型查询组织结构树
     *
     * @param scope
     * @param parentId
     * @return
     */
    public static String orgTreeJsonChild(String scope, String parentId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/contacts/loadTreeJson");
        authenteAddr.append("?scopes=" + scope);
        authenteAddr.append("&parentId=" + parentId);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 查看密码
     *
     * @param userId
     * @return
     */
    public static String viewPwd(String userId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/view/password/" + userId);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据身份证或者登录账号查询用户信息
     *
     * @param loginName
     * @param cardId
     * @return
     */
    public static String findUserIdByCardIdOrLoginName(String loginName, String cardId) {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/queryForList");
        authenteAddr.append("?loginName=" + loginName);
        authenteAddr.append("&idNum=" + cardId);
        if (StringUtils.isNotEmpty(loginName) && StringUtils.isNotEmpty(cardId)) {
            return "不允许同时存在身份证和登录名";
        }
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据userId(RSA加密后)单点登录
     *
     * @param userId
     * @return
     */
    public static String ssoLogin(String userId) throws Exception {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/authByUserId");
        authenteAddr.append("?userId=" + URLEncoder.encode(SsoRSAUtil.encrypt(userId, RMC_RSA_PUBLIC_KEY)));
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 获取用户组列表
     *
     * @return
     */
    public static String findGroupList() {
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/group/findList");
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

    /**
     * 根据用户id解锁用户账户
     * @param userId
     * @return
     * @throws Exception
     */
    public static String unlockUser(String userId){
        StringBuffer authenteAddr = new StringBuffer(RMC_ADDR + "/sso/unlock");
        authenteAddr.append("?userId=" + userId);
        return SendRequestUtil.sendGetRequest(authenteAddr.toString());
    }

}
