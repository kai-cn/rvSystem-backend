package com.workplat.message.vo;

/**
 * @ClassName:ApprovalMessageInboxVO
 * @Author: Lujq
 * @Date: 2020/6/6 16:37
 */
public class ApprovalMessageInboxVO {

	/**
	 * 主键
	 */
	private String smiid;

	/**
	 * 接收内容
	 */
	private String smimc;

	/**
	 * 接收人
	 */
	private String smirn;

	/**
	 * 手机号
	 */
	private String smict;

	/**
	 * 发送状态
	 */
	private String smist;

	/**
	 * 消息类型
	 */
	private String smity;

	/**
	 * 失败原因
	 */
	private String smifm;

	public String getSmiid() {
		return smiid;
	}

	public void setSmiid(String smiid) {
		this.smiid = smiid;
	}

	public String getSmimc() {
		return smimc;
	}

	public void setSmimc(String smimc) {
		this.smimc = smimc;
	}

	public String getSmirn() {
		return smirn;
	}

	public void setSmirn(String smirn) {
		this.smirn = smirn;
	}

	public String getSmict() {
		return smict;
	}

	public void setSmict(String smict) {
		this.smict = smict;
	}

	public String getSmist() {
		return smist;
	}

	public void setSmist(String smist) {
		this.smist = smist;
	}

	public String getSmity() {
		return smity;
	}

	public void setSmity(String smity) {
		this.smity = smity;
	}

	public String getSmifm() {
		return smifm;
	}

	public void setSmifm(String smifm) {
		this.smifm = smifm;
	}
}
