package com.workplat.sms.util;


import lombok.Data;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/5/7  11:30
 */
@Data
public class SMSToolsConfig {

    /**
     * 短信网关企业code
     */
    private String spCode;

    /**
     * 短信网关用户名
     */
    private String userName;

    /**
     * 短信网关密码
     */
    private String password;

    /**
     * 发送短信方式
     */
    private String postWay;

    /**
     * 发送地址
     */
    private String postUrl;

    /**
     * 电信网关IP
     */
    private String telecomIp;

    /**
     * 阿里云RegionId
     * @return
     */
    private String RegionId;
    /**
     * 阿里云短信签名名称
     */
    private String SignName;

    /**
     * 业务受理短信提醒
     * @return
     */
    private String accept;

    /**
     * 业务办理短信提醒
     * @return
     */
    private String handle;
    /**
     * 业务批准短信提醒
     * @return
     */
    private String ratify;

    /**
     * 业务不批准短信提醒
     * @return
     */
    private String noRatify;

    /**
     * 融合云信key
     */
    private String rhyxAccessKey;

}
