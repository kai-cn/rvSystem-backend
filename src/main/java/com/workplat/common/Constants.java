package com.workplat.common;

/**
 * 平台常量
 *
 * @author 张辉     E-mail:zhanghui@workplat.com
 * @version v1.0
 * @package net.risesoft.base.util
 * @className Constants
 * @date Jun 3, 2013 3:14:41 PM
 * @description:
 */
public interface Constants {
    /**
     * 平台用户
     */
    String RISEUSER = "riseuser";
    /**
     * 文件所属模块常量
     */
    String FILE_APPNAME_ONILE_DECLARE = "online_declare";
    /**
     * 太仓政务服务中心代码
     */
    String TC_CENTER_CODE = "320585";
    String SX_CENTER_CODE = "320585SX";
    String GQ_CENTER_CODE = "320585GQ";
    String LH_CENTER_CODE = "320585LH";
    String FQ_CENTER_CODE = "320585FQ";
    String HJ_CENTER_CODE = "320585HJ";
    String LD_CENTER_CODE = "320585LUDU";
    String KS_CENTER_CODE = "320585KS";
    String CXZ_CENTER_CODE = "320585CXZ";
    String LDJD_CENTER_CODE = "320585LDJD";
    String SF_CENTER_CODE = "320585SFZ";
    String CJ_CENTER_CODE = "360202";

    /**
     * 地税用户组id
     */
    String BDC_GROUP_ID = "0a23000a000000003147ea03000018f6";
    /**
     * 自助柜用户组id
     */
    String CABINET_GROUP_ID = "0a23000a000000001f6960b800000046";
    /**
     * 地税挂起用户组
     */
    String TAX_GROUP_ID = "0a23000affffffffee007c6900000051";
    /**
     * 全局通用常量 —— 是、否
     */
    String COMMONS_SIGN_TRUE = "1";
    String COMMONS_SIGN_FALSE = "0";
    /**
     * 全局通用常量 —— success
     */
    String COMMONS_SIGN_SUCCESS = "success";
    /**
     * 全局通用常量 —— failure
     */
    String COMMONS_SIGN_FAILURE = "failure";
    /**
     * 平台多租户标志 —— 太仓
     */
    String TENANT_TC = "TC";
    /**
     * 平台多租户标志 —— 沙溪
     */
    String TENANT_SX = "SX";
    /**
     * 平台多租户标志 —— 昆山
     */
    String TENANT_KS = "KS";
    /**
     * 平台多租户标志 —— 港区
     */
    String TENANT_GQ = "GQ";
    /**
     * 平台多租户标志 —— 浏河
     */
    String TENANT_LH = "LH";
    /**
     * 平台多租户标志 —— 横泾
     */
    String TENANT_HJ = "HJ";
    /**
     * 平台多租户标志 —— 陆渡街道
     */
    String TENANT_LD = "LD";
    /**
     * 平台多租户标志 —— 城厢镇
     */
    String TENANT_CXZ = "CXZ";
    /**
     * 平台多租户标志 —— 昌江
     */
    String TENANT_CJ = "CJ";
    /**
     * 平台多租户标志 —— 娄东街道
     */
    String TENANT_LDJD = "LDJD";
    /**
     * 平台多租户标志 —— 双凤
     */
    String TENANT_SF = "SF";
    /**
     * redis 缓存失效时间 600秒
     */
    Long REDIS_TIMEOUT_600 = 600L;
    /**
     * redis 缓存失效时间 600秒
     */
    Long REDIS_TIMEOUT_24_HOUR = 86400L;

    /**
     * redis 缓存失效时间 永久
     */
    Long REDIS_TIMEOUT_FOREVER = 0L;

    String SEARCH_SCOPE_YEAR = "year";
    String SEARCH_SCOPE_MONTH = "month";
    String SEARCH_SCOPE_DAY = "day";
    String HTTP = "http://";
    String HTTPS = "https://";

    /**
     * 申请人类型 —— 自然人
     */
    String NATURAL_PERSON_TYPE_ENTERPRISE = "1";
    /**
     * 申请人类型 —— 企业
     */
    String APPLICAENT_PERSON_TYPE_ENTERPRISE = "2";

    /**
     * 申请人类型 —— 事业法人
     */
    String APPLICAENT_PERSON_TYPE_FAREN = "3";

}
