package com.workplat.approval.controller;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.workplat.approval.base.PropertiesLoader;
import com.workplat.approval.base.SessionModel;
import com.workplat.common.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * controller基类
 *
 * @author Mr.Zhanghui
 * @createTime 2017年2月27日 下午7:34:22
 */
public class BaseWebController extends BaseCtl{

	protected static final String PROPERTIES_NAME = "web-conf.properties";

	protected static PropertiesLoader propertiesLoader = new PropertiesLoader(PROPERTIES_NAME);

	protected JSONObject resultJSON = new JSONObject();

	protected Logger logger = LoggerFactory.getLogger(getClass());
	/**
	 *  sessionModel 信息，注入用
	 */
	private static final ThreadLocal<SessionModel> sessionModelHolder = new ThreadLocal<>();

	private static final String DATE_TIME_STRING = "yyyy-MM-dd HH:mm:ss";

	private static final String DATE_STRING = "yyyy-MM-dd";

	private static final String MONTH_STRING = "yyyy-MM";

	private static final String DAY_STRING = "MM-dd";

	private static final String TIME_STRING = "yyyy-MM-dd HH:mm";

	protected SimpleDateFormat dateTimeFormat = new SimpleDateFormat(DATE_TIME_STRING);

	protected SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_STRING);

	protected SimpleDateFormat monthFormat = new SimpleDateFormat(MONTH_STRING);

	protected SimpleDateFormat timeFormat = new SimpleDateFormat(TIME_STRING);

	protected SimpleDateFormat dayFormat = new SimpleDateFormat(DAY_STRING);


	public SessionModel getSessionModel() {
		return sessionModelHolder.get();
	}

	public void setSessionModel(SessionModel sessionModel) {
		sessionModelHolder.set(sessionModel);
	}
	public void unload() {
		sessionModelHolder.remove();
	}

	public static HttpServletRequest getHttpServletRequest() {
		return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
	}


	/**
	 * 根据当前操作人员获取TenantId信息
	 * @param bureauCode
	 * @return
	 */
	protected String getTenantId(String bureauCode){
		String tenantId = Constants.TENANT_TC;
		//判断所需使用的短信网关
		if (Constants.TC_CENTER_CODE.equals(bureauCode)) {
			tenantId = Constants.TENANT_TC;
		} else if (Constants.SX_CENTER_CODE.equals(bureauCode)) {
			tenantId = Constants.TENANT_SX;
		} else if(Constants.GQ_CENTER_CODE.equals(bureauCode)){
			tenantId = Constants.TENANT_GQ;
		} else if(Constants.LH_CENTER_CODE.equals(bureauCode)){
			tenantId = Constants.TENANT_LH;
		}else if(Constants.HJ_CENTER_CODE.equals(bureauCode)){
			tenantId = Constants.TENANT_HJ;
		}else if(Constants.LD_CENTER_CODE.equals(bureauCode)){
			tenantId = Constants.TENANT_LD;
		}else if(Constants.CXZ_CENTER_CODE.equals(bureauCode)){
			tenantId = Constants.TENANT_CXZ;
		}
		return tenantId;
	}

	/**
	 * list去重
	 * @param keyExtractor
	 * @param <T>
	 * @return
	 */
	protected <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
		Set<Object> seen = ConcurrentHashMap.newKeySet();
		return t -> seen.add(keyExtractor.apply(t));
	}

	/**
	 * 处理json序列化异常
	 * @param e
	 * @return
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	@ResponseBody
	public ResponseEntity jsonConvertException(Exception e) {
		return ResponseEntity.ok(ImmutableMap.of("code", 500, "msg", "json序列化异常！", "success", false));
	}
}
