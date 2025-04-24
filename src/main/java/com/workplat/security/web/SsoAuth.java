package com.workplat.security.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SsoAuth {

	@Value("${sso.auth.ip}")
	private String ssoIp;
	@Value("${sso.auth.appmark}")
	private String ssoAppMark;
	@Value("${sso.auth.appword}")
	private String ssoAppWord;
	@Value("${sso.auth.login.url}")
	private String ssoLoginUrl;
	public String getSsoIp() {
		return ssoIp;
	}
	public void setSsoIp(String ssoIp) {
		this.ssoIp = ssoIp;
	}
	public String getSsoAppMark() {
		return ssoAppMark;
	}
	public void setSsoAppMark(String ssoAppMark) {
		this.ssoAppMark = ssoAppMark;
	}
	public String getSsoAppWord() {
		return ssoAppWord;
	}
	public void setSsoAppWord(String ssoAppWord) {
		this.ssoAppWord = ssoAppWord;
	}
	public String getSsoLoginUrl() {
		return ssoLoginUrl;
	}
	public void setSsoLoginUrl(String ssoLoginUrl) {
		this.ssoLoginUrl = ssoLoginUrl;
	}

}
