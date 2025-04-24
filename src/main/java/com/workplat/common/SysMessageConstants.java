package com.workplat.common;

/**
 * @Descrption: 消息中心常量
 * @Author: zhanghui
 * @Data: 2019/3/8  15:44
 */
public interface SysMessageConstants extends Constants {

    /**
     * 站内消息
     */
    String MESSAGE_TYPE_SITE = "site";

    /**
     * 短信消息
     */
    String MESSAGE_TYPE_SMS = "sms";

    /**
     * 邮件消息
     */
    String MESSAGE_TYPE_EMAIL = "email";

    /**
     * 微信消息
     */
    String MESSAGE_TYPE_WECHAT = "wechat";

    /**
     * 消息发送类型
     */
    String SYS_MESSAGE_FORWARD_TYPE = "SYS_MESSAGE_FORWARD_TYPE";

}
