package com.workplat.sms.vo;

/**
 *	发送短信http方式参数实体
 */
public class MsgSendHttpModel {
	/**
	 * 企业编号
	 */
	private String SpCode;
	/**
	 * 用户名称
	 */
	private String LoginName;
	/**
	 * 用户密码
	 */
	private String Password;
	/**
	 * 短信内容
	 * 最大402个字或字符（短信内容要求的编码为gb2312或gbk），短信发送必须按照短信模板，否则就会报模板不符
	 */
	private String MessageContent;
	/**
	 * 手机号码
	 * 多个号码用”,”分隔，最多1000个号码
	 */
	private String UserNumber;
	/**
	 * 流水号
	 * 20位数字，唯一 （规则自定义,建议时间格式精确到毫秒）必填参数，与回执接口中的流水号一一对应，不传后面回执接口无法查询数据。
	 */
	private String SerialNumber;
	/**
	 * 预约发送时间
	 * 格式:yyyyMMddHHmmss,如‘20090901010101’，立即发送请填空（预约时间要写当前时间5分钟之后的时间，若预约时间少于5分钟，则为立即发送。）
	 */
	private String ScheduleTime;
	/**
	 * 提交时检测方式
	 * 1 --- 提交号码中有效的号码仍正常发出短信，无效的号码在返回参数faillist中列出
	 * 不为1 或该参数不存在 --- 提交号码中只要有无效的号码，那么所有的号码都不发出短信，所有的号码在返回参数faillist中列出
	 */
	private String f;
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
	public String getMessageContent() {
		return MessageContent;
	}
	public void setMessageContent(String messageContent) {
		MessageContent = messageContent;
	}
	public String getUserNumber() {
		return UserNumber;
	}
	public void setUserNumber(String userNumber) {
		UserNumber = userNumber;
	}
	public String getSerialNumber() {
		return SerialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		SerialNumber = serialNumber;
	}
	public String getScheduleTime() {
		return ScheduleTime;
	}
	public void setScheduleTime(String scheduleTime) {
		ScheduleTime = scheduleTime;
	}
	public String getF() {
		return f;
	}
	public void setF(String f) {
		this.f = f;
	}

	public String getTelecomIp() {
		return telecomIp;
	}

	public void setTelecomIp(String telecomIp) {
		this.telecomIp = telecomIp;
	}

	public String getRegionId() {
		return RegionId;
	}

	public void setRegionId(String regionId) {
		RegionId = regionId;
	}

	public String getSignName() {
		return SignName;
	}

	public void setSignName(String signName) {
		SignName = signName;
	}

	public String getAccept() {
		return accept;
	}

	public void setAccept(String accept) {
		this.accept = accept;
	}

	public String getHandle() {
		return handle;
	}

	public void setHandle(String handle) {
		this.handle = handle;
	}

	public String getRatify() {
		return ratify;
	}

	public void setRatify(String ratify) {
		this.ratify = ratify;
	}

	public String getNoRatify() {
		return noRatify;
	}

	public void setNoRatify(String noRatify) {
		this.noRatify = noRatify;
	}
}
