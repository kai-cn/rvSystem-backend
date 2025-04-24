package com.workplat.restapi.model;

/**
 * 
 * 项目名称：Imall   
 * 类名称：FailureResult   
 * 类描述：   restapi 调用失败工具类
 * 创建人：Mr.Zhanghui Email:zhanghui@workplat.com
 * 创建时间：2017年2月22日 上午11:11:28   
 * @version    
 *
 */
public class FailureResult extends GenericResult {
	private static final long serialVersionUID = 1L;

	public static FailureResult create(String message, String internalMessage,
			int code) {
		return (FailureResult) new FailureResult().setMessage(message)
				.setInternalMessage(internalMessage).setRetcode(code)
				.setAttr("success", false);
	}
	public static FailureResult create(String message, String internalMessage) {
		return (FailureResult) new FailureResult().setMessage(message)
				.setInternalMessage(internalMessage).setRetcode(GenericResult.RETCODE_FAILURE)
				.setAttr("success", false);
	}
	public static FailureResult create(String message) {
		return (FailureResult) new FailureResult().setMessage(message)
				.setRetcode(GenericResult.RETCODE_FAILURE)
				.setAttr("success", false);
	}
	public String getInternalMessage() {
		return (String) this.get("internalMessage");
	}

	public FailureResult setInternalMessage(String internalMessage) {
		this.put("internalMessage", internalMessage);
		return this;
	}

	public String getMessage() {
		return (String) this.get("message");
	}

	public FailureResult setMessage(String message) {
		this.put("message", message);
		return this;
	}
}
