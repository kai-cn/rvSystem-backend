package com.workplat.sms.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class SmsConfig {
	
	public final static String SMS_SPCODE = "sms.base.spcode";
	public final static String SMS_LOGINNAME = "sms.base.loginname";
	public final static String SMS_PASSWORD = "sms.base.password";
	
	public final static String SENDWAY = "sms.send.way";
	public final static String SENDURL = "sms.send.url";
	
	public final static String SENDWAY_HTTPS = "https";
	public final static String SENDWAY_WEBSERVICE = "webservice";
	/**
	 * 发送短信方式
	 * https，webservice
	 */
	@Value("${sms.send.way}")
	private String sendWay;
	/**
	 * 发送短信地址
	 */
	@Value("${sms.send.url}")
	private String msgSendUrl;
	/**
	 * 企业编号
	 */
	@Value("${sms.base.spcode}")
	private String SpCode;
	/**
	 * 用户名称
	 */
	@Value("${sms.base.loginname}")
	private String LoginName;
	/**
	 * 用户密码
	 */
	@Value("${sms.base.password}")
	private String Password;

	public String getSendWay() {
		return sendWay;
	}

	public void setSendWay(String sendWay) {
		this.sendWay = sendWay;
	}

	public String getMsgSendUrl() {
		return msgSendUrl;
	}

	public void setMsgSendUrl(String msgSendUrl) {
		this.msgSendUrl = msgSendUrl;
	}

	public String getSpCode() {
		return SpCode;
	}

	public void setSpCode(String spCode) {
		SpCode = spCode;
	}

	public String getLoginName() {
		return LoginName;
	}

	public void setLoginName(String loginName) {
		LoginName = loginName;
	}

	public String getPassword() {
		return Password;
	}

	public void setPassword(String password) {
		Password = password;
	}
}
