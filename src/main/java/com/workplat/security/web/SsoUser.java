package com.workplat.security.web;

import com.workplat.approval.entity.BaseEntity;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 *	江苏政务服务网统一身份个人用户
 */
@Entity
@Table(name="sso_user")
public class SsoUser extends BaseEntity implements WebUser{
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * 用户唯一ID
	 */
	private String uuid;
	/**
	 * 登录名（唯一）
	 */
	private String loginName;
	/**
	 * 用户编码
	 */
	private String code;
	/**
	 * 手机号码
	 */
	private String mobile;
	/**
	 * 电子邮箱
	 */
	private String email;
	/**
	 * 姓名
	 */
	private String name;
	/**
	 * 证件号码
	 */
	private String cardId;
	/**
	 * 办公电话
	 */
	private String phone;
	/**
	 * 邮政编码
	 */
	private String post;
	/**
	 * qq
	 */
	private String qq;
	/**
	 * 职称
	 */
	private String headShip;
	/**
	 * 用户类型， 1-个人，2-法人
	 */
	private String userType;
	/**
	 * 实名认证标志0-否，1-是
	 */
	private String auth;

	private String hideCardId;

	private Date createDateTime;

	@Column(name="create_datetime")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getCreateDateTime() {
		return createDateTime;
	}

	public void setCreateDateTime(Date createDateTime) {
		this.createDateTime = createDateTime;
	}

	@Column(name="uuid")
	public String getUuid() {
		return uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

	@Column(name="login_name")
	public String getLoginName() {
		return loginName;
	}

	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}
	@Column(name="code")
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}
	@Column(name="mobile")
	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	@Column(name="email")
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	@Column(name="name")
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	@Column(name="card_id")
	public String getCardId() {
		return cardId;
	}

	public void setCardId(String cardId) {
		this.cardId = cardId;
	}
	@Column(name="phone")
	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}
	@Column(name="post")
	public String getPost() {
		return post;
	}

	public void setPost(String post) {
		this.post = post;
	}
	@Column(name="qq")
	public String getQq() {
		return qq;
	}

	public void setQq(String qq) {
		this.qq = qq;
	}
	@Column(name="head_ship")
	public String getHeadShip() {
		return headShip;
	}

	public void setHeadShip(String headShip) {
		this.headShip = headShip;
	}
	@Column(name="user_type",length=1)
	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}
	@Column(name="is_auth",length=1)
	public String getAuth() {
		return auth;
	}

	public void setAuth(String auth) {
		this.auth = auth;
	}

	@Override
	@Transient
	public Set<String> getRoles() {
		Set<String> roles = new HashSet<String>();
		roles.add("user");
		return roles;
	}

	@Transient
	public String getHideCardId() {
		if(StringUtils.isNotBlank(cardId)){
			this.hideCardId = cardId.replaceAll("(\\d{4})\\d{10}(\\d{4})","$1**********$2");
		}
		return hideCardId;
	}

	public void setHideCardId(String hideCardId) {
		this.hideCardId = hideCardId;
	}
}
