package com.workplat.restapi.model;

/**
 * 
 * 项目名称：Imall   
 * 类名称：SuccessResult   
 * 类描述：   restapi  成功调用工具类
 * 创建人：Mr.Zhanghui Email:zhanghui@workplat.com
 * 创建时间：2017年2月22日 上午11:10:25   
 * @version    
 *
 */
public class SuccessResult extends GenericResult{
	
	private static final long serialVersionUID = 1L;
	
	public static <T> SuccessResult create(){
		SuccessResult result = new SuccessResult();
		result.setRetcode(GenericResult.RETCODE_SUCCESS);
		result.setAttr("success", true);
		return result;
	}

	public <T> T getData() {
		return (T)this.get("data");
	}

	public <T> SuccessResult setData(T data) {
		this.put("data", data);
		return this;
	}

}
