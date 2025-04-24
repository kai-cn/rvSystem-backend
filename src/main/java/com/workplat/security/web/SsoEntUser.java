package com.workplat.security.web;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.HashSet;
import java.util.Set;
/**
 *	江苏政务服务网统一身份法人用户
 */
@Entity
@Table(name="sso_ent_user")
public class SsoEntUser extends BaseEntity implements WebUser{
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * 法人类型：1-企业法人,2-非企业法人
	 */
	private String type;
	/**
	 * 法人名称（企业名称、机构名称）
	 */
	private String name;
	/**
	 * 企业工商注册号码
	 */
	private String regNumber;
	/**
	 * 组织机构代码号
	 */
	private String orgNumber;
	/**
	 * 经营范围
	 */
	private String scope;
	/**
	 * 登记机构
	 */
	private String regOrgName;
	/**
	 * 登录名
	 */
	private String loginName;
	/**
	 * 负责人姓名
	 */
	private String realName;
	/**
	 * 移动电话
	 */
	private String mobile;
	/**
	 * 固定电话
	 */
	private String phone;
	/**
	 * 性别1：男0：女
	 */
	private String sex;
	/**
	 * 联系地址
	 */
	private String address;
	/**
	 * 身份证号码
	 */
	private String cardId;
	/**
	 * 实名认证标志0-否，1-是
	 */
	private String auth;
	/**
	 * 用户类型1-个人，2-法人
	 */
	private String userType;
	@Column(name="type",length=1)
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	@Column(name="name")
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name="reg_number")
	public String getRegNumber() {
		return regNumber;
	}
	public void setRegNumber(String regNumber) {
		this.regNumber = regNumber;
	}
	@Column(name="org_number")
	public String getOrgNumber() {
		return orgNumber;
	}
	public void setOrgNumber(String orgNumber) {
		this.orgNumber = orgNumber;
	}
	@Column(name="scope")
	public String getScope() {
		return scope;
	}
	public void setScope(String scope) {
		this.scope = scope;
	}
	@Column(name="reg_orgname")
	public String getRegOrgName() {
		return regOrgName;
	}
	public void setRegOrgName(String regOrgName) {
		this.regOrgName = regOrgName;
	}
	@Column(name="login_name")
	public String getLoginName() {
		return loginName;
	}
	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}
	@Column(name="real_name")
	public String getRealName() {
		return realName;
	}
	public void setRealName(String realName) {
		this.realName = realName;
	}
	@Column(name="mobile")
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	@Column(name="phone")
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	@Column(name="sex",length=1)
	public String getSex() {
		return sex;
	}
	public void setSex(String sex) {
		this.sex = sex;
	}
	@Column(name="address")
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	@Column(name="card_id")
	public String getCardId() {
		return cardId;
	}
	public void setCardId(String cardId) {
		this.cardId = cardId;
	}
	@Column(name="is_auth",length=1)
	public String getAuth() {
		return auth;
	}
	public void setAuth(String auth) {
		this.auth = auth;
	}
	@Column(name="user_type",length=1)
	public String getUserType() {
		return userType;
	}
	public void setUserType(String userType) {
		this.userType = userType;
	}
	@Override
	@Transient
	public Set<String> getRoles() {
		Set<String> roles = new HashSet<String>();
		roles.add("user");
		roles.add("ent");
		return roles;
	}
}
