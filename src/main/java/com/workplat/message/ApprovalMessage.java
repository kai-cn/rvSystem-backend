package com.workplat.message;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * 消息中心
 * @author chenk
 * @Discription:
 * @date 2019/2/18.
 */
@Entity
@Table(name = "sys_message")
public class ApprovalMessage extends BaseEntity {

	/**
	 * 消息模板编号
	 */
	private String code;


	/**
	 * 消息参数-JSON保存
	 */
	private String params;

	/**
	 * 消息状态
	 */
	private String status;

	/**
	 * 消息接收人
	 */
	private List<ApprovalMessageInbox> inboxes;

	/**
	 * 发送消息总数量
	 */
	private long totalCount = 0;

	/**
	 * 发送消息成功数量
	 */
	private long successCount = 0;

	/**
	 * 消息创建时间
	 */
	private Date createTime = new Date();

	@Column(name = "code")
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@Column(name = "params")
	public String getParams() {
		return params;
	}

	public void setParams(String params) {
		this.params = params;
	}

	@Column(name = "status")
	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@OneToMany(mappedBy = "message")
	public List<ApprovalMessageInbox> getInboxes() {
		return inboxes;
	}

	public void setInboxes(List<ApprovalMessageInbox> inboxes) {
		this.inboxes = inboxes;
	}

	@Transient
	public long getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(long totalCount) {
		this.totalCount = totalCount;
	}

	@Transient
	public long getSuccessCount() {
		return successCount;
	}

	public void setSuccessCount(long successCount) {
		this.successCount = successCount;
	}

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "createTime")
	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

}
