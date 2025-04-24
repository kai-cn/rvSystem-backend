package com.workplat.message.vo;


import java.util.Date;
import java.util.List;

/**
 * @ClassName:ApprovalMessageVO
 * @Author: Lujq
 * @Date: 2020/6/6 16:33
 */
public class ApprovalMessageVO {

	/**
	 * 主键
	 */
	private String smid;

	/**
	 *消息模板
	 */
	private String smcode;

	/**
	 *生成时间
	 */
	private Date smct;

	/**
	 * 消息接收
	 */
	private List<ApprovalMessageInboxVO> inbox;

	public String getSmid() {
		return smid;
	}

	public void setSmid(String smid) {
		this.smid = smid;
	}

	public String getSmcode() {
		return smcode;
	}

	public void setSmcode(String smcode) {
		this.smcode = smcode;
	}

	public Date getSmct() {
		return smct;
	}

	public void setSmct(Date smct) {
		this.smct = smct;
	}

	public List<ApprovalMessageInboxVO> getInbox() {
		return inbox;
	}

	public void setInbox(List<ApprovalMessageInboxVO> inbox) {
		this.inbox = inbox;
	}


}
