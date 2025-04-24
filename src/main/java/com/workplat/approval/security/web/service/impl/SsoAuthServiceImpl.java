package com.workplat.approval.security.web.service.impl;

import com.hanweb.sso.ldap.util.MD5;
import com.workplat.approval.security.web.service.SsoAuthService;
import com.workplat.approval.security.web.service.SsoEntUserService;
import com.workplat.approval.security.web.service.SsoUserService;
import com.workplat.common.MD5Util;
import com.workplat.common.SendRequestUtil;
import com.workplat.common.exception.WorkplatException;
import com.workplat.security.web.SsoAuth;
import com.workplat.security.web.SsoEntUser;
import com.workplat.security.web.SsoUser;
import com.workplat.security.web.WebUser;
import net.sf.json.JSONObject;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.jaxws.endpoint.dynamic.JaxWsDynamicClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
@Transactional
public class SsoAuthServiceImpl implements SsoAuthService {

	protected static final Logger log = LoggerFactory.getLogger(SsoAuthServiceImpl.class);

	@Resource
	private SsoAuth ssoAuth;
	@Resource
	private SsoUserService ssoUserService;
	@Resource
	private SsoEntUserService ssoEntUserService;

	@Override
	public String getTokenByTicket(String ticket) {
		return getToken(ticket);
	}

	@Override
	public WebUser getUserByToken(String token) {
		WebUser user = null;
		if(StringUtils.hasText(token)){
			JSONObject userJson = JSONObject.fromObject(getUserInfo(token));
			String cardid = userJson.getString("cardid");
			if(userJson.containsKey("usertype")){
				if("1".equals(userJson.getString("usertype"))){//个人
					SsoUser ssoUser = ssoUserService.loadByCardId(cardid);
					SsoUser tmpSsoUser = sfromJson(userJson);
					if(ssoUser==null){
						ssoUserService.save(tmpSsoUser);
					}else{
						tmpSsoUser.setId(ssoUser.getId());
						tmpSsoUser.setUuid(ssoUser.getUuid());
						ssoUserService.update(tmpSsoUser);
					}
					if(tmpSsoUser!=null){
						user = tmpSsoUser;
					}

				}else if("2".equals(userJson.getString("usertype"))){//人
					String loginName = userJson.getString("loginname");
					SsoEntUser ssoEntUser = ssoEntUserService.loadByLoginName(loginName);
					SsoEntUser tmpSsoEntUser = efromJson(userJson);
					if(ssoEntUser==null){
						ssoEntUserService.save(tmpSsoEntUser);
					}else{
						tmpSsoEntUser.setId(ssoEntUser.getId());
						ssoEntUserService.update(tmpSsoEntUser);
					}
					if(tmpSsoEntUser!=null){
						user = tmpSsoEntUser;
					}
				}
			}
		}
		return user;
	}

	/**
	 * 根据票据信息获取token
	 * @param ticket
	 * @return
	 */
	private String getToken(String ticket){
		String token = "";
		StringBuffer serviceUrl = new StringBuffer("http://" + ssoAuth.getSsoIp() + "/jsjis/auth/ticketValidate.do");
		try {
			String timestamp = System.currentTimeMillis() + "";
			String signString = ssoAuth.getSsoAppMark() + ssoAuth.getSsoAppWord() + timestamp;
			String sign = MD5Util.string2MD5(signString);
			JSONObject post = new JSONObject();
			serviceUrl.append("?appMark=" + ssoAuth.getSsoAppMark());
			serviceUrl.append("&time=" + timestamp);
			serviceUrl.append("&sign=" + sign);
			serviceUrl.append("&ticket=" + ticket);
			String result = SendRequestUtil.sendPostRequest(serviceUrl.toString(),null);
			JSONObject tokenObject = JSONObject.fromObject(result);
			if (tokenObject.containsKey("token")) {
				token = tokenObject.getString("token");
			}
			log.info("{}",tokenObject);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return token;
	}

	private String getUserInfo(String token) {
		JSONObject jsonObject = new JSONObject();
		StringBuffer serviceUrl = new StringBuffer("http://" + ssoAuth.getSsoIp() + "/jsjis/auth/findUserByToken.do");
		try {
			String timestamp = System.currentTimeMillis() + "";
			String signString = ssoAuth.getSsoAppMark() + ssoAuth.getSsoAppWord() + timestamp;
			String sign = MD5Util.string2MD5(signString);
			JSONObject post = new JSONObject();
			serviceUrl.append("?appMark=" + ssoAuth.getSsoAppMark());
			serviceUrl.append("&time=" + timestamp);
			serviceUrl.append("&sign=" + sign);
			serviceUrl.append("&token=" + token);
			String result = SendRequestUtil.sendPostRequest(serviceUrl.toString(),null);
			jsonObject = JSONObject.fromObject(result);
		} catch (Exception e) {
			e.printStackTrace();
		}
		log.info("{}",jsonObject);
		return jsonObject.toString();
	}

	private SsoUser sfromJson(JSONObject userJson){
		log.info("解析省网认证信息JSON：" + userJson.toString());
		SsoUser ssoUser = null;
		if(userJson.containsKey("usertype")){
			if("1".equals(userJson.getString("usertype"))){//个人
				ssoUser = new SsoUser();
				ssoUser.setAuth(userJson.getString("isauth"));
				ssoUser.setCardId(userJson.getString("cardid"));
				ssoUser.setCode(userJson.getString("code"));
				ssoUser.setEmail(userJson.getString("email"));
				ssoUser.setUuid(userJson.getString("uuid"));
				ssoUser.setHeadShip(userJson.getString("headship"));
				ssoUser.setLoginName(userJson.getString("loginname"));
				ssoUser.setMobile(userJson.getString("mobile"));
				ssoUser.setName(userJson.getString("name"));
				ssoUser.setPhone(userJson.getString("phone"));
				ssoUser.setPost(userJson.getString("post"));
				ssoUser.setQq(userJson.getString("qq"));
				ssoUser.setUserType(userJson.getString("usertype"));
			}
		}
		return ssoUser;
	}

	private SsoEntUser efromJson(JSONObject userJson){
		SsoEntUser ssoEntUser = null;
		if(userJson.containsKey("usertype")){
			if("2".equals(userJson.getString("usertype"))){//个人
				ssoEntUser = new SsoEntUser();
				ssoEntUser.setAddress(userJson.getString("address"));
				ssoEntUser.setAuth(userJson.getString("iaauth"));
				ssoEntUser.setCardId(userJson.getString("cardid"));
				ssoEntUser.setLoginName(userJson.getString("loginname"));
				ssoEntUser.setMobile(userJson.getString("mobile"));
				ssoEntUser.setName(userJson.getString("name"));
				ssoEntUser.setOrgNumber(userJson.getString("orgnumber"));
				ssoEntUser.setPhone(userJson.getString("phone"));
				ssoEntUser.setRealName(userJson.getString("realname"));
				ssoEntUser.setRegNumber(userJson.getString("regnumber"));
				ssoEntUser.setRegOrgName(userJson.getString("regorgname"));
				ssoEntUser.setScope(userJson.getString("scope"));
				ssoEntUser.setSex(userJson.getString("sex"));
				ssoEntUser.setType(userJson.getString("type"));
				ssoEntUser.setUserType(userJson.getString("usertype"));
			}
		}
		return ssoEntUser;
	}

	@Override
	public String getTicket() {
		JSONObject jsonObject = new JSONObject();
		String serviceUrl = "http://" + ssoAuth.getSsoIp() + "/jsjis/services/WSAuth?wsdl";
		try {
			String timestamp = System.currentTimeMillis() + "";
			String signString = ssoAuth.getSsoAppMark() + ssoAuth.getSsoAppWord() + timestamp;
			String sign = MD5Util.string2MD5(signString);
			Object[] parameters = new Object[] { ssoAuth.getSsoAppMark(), timestamp, sign,
					"P201704200929518575162617" };
			JaxWsDynamicClientFactory clientFactory = JaxWsDynamicClientFactory.newInstance();
			Client client = clientFactory.createClient(serviceUrl);
			Object[] result = client.invoke("generateTicketByUuid", parameters);
			jsonObject = JSONObject.fromObject(result[0].toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
		log.info("{}",jsonObject);
		return jsonObject.toString();
	}

	@Override
	public String getTokenByUserNameAndPassword(String username, String password,String usertype) {
		String serviceUrl = "http://" + ssoAuth.getSsoIp() + "/jsjis/services/WSAuth?wsdl";
		try {
			String timestamp = System.currentTimeMillis() + "";
			String signString = ssoAuth.getSsoAppMark() + ssoAuth.getSsoAppWord() + timestamp;
			String sign = MD5Util.string2MD5(signString);
			password = new MD5().encrypt(password, timestamp);
			Object[] parameters = new Object[] { ssoAuth.getSsoAppMark(), timestamp, sign,
					username,password,usertype };
			JaxWsDynamicClientFactory clientFactory = JaxWsDynamicClientFactory.newInstance();
			Client client = clientFactory.createClient(serviceUrl);
			Object[] result = client.invoke("userValidate", parameters);
			JSONObject tokenObject = JSONObject
					.fromObject(result[0].toString());
			if (tokenObject.containsKey("token")) {
				return tokenObject.getString("token");
			}else {
				throw new WorkplatException(tokenObject.getString("errormsg"));
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new WorkplatException(e.getMessage());
		}
	}

	@Override
	public WebUser getUserByYwtb(com.alibaba.fastjson.JSONObject obj, com.alibaba.fastjson.JSONObject auth) {
		WebUser user = null;
		String cardId = auth != null ? auth.getString("idCardNo") : obj.getString("certificateNumber");
		SsoUser ssoUser = ssoUserService.loadByCardId(cardId);
		SsoUser tmpSsoUser = sfromJson(obj, auth);
		if(ssoUser == null){
			ssoUserService.save(tmpSsoUser);
		}else{
			tmpSsoUser.setId(ssoUser.getId());
			ssoUserService.update(tmpSsoUser);
		}
		if(tmpSsoUser!=null){
			user = tmpSsoUser;
		}
		return user;
	}

	@Override
	public SsoUser querySystemAccount(String loginName, String cardId) {
		Map<String,Object> params = new HashMap<>();
		params.put("loginName",loginName);
		params.put("cardId",cardId);
		List<SsoUser> ssoUsers = ssoUserService.loadByParams(params);
		if(!CollectionUtils.isEmpty(ssoUsers)){
			return ssoUsers.get(0);
		}
		return null;
	}

	@Override
	public SsoUser queryById(String id) {
		SsoUser ssoUser = ssoUserService.loadById(id);
		return ssoUser;
	}

	private SsoUser sfromJson(com.alibaba.fastjson.JSONObject obj, com.alibaba.fastjson.JSONObject auth){
		log.info("解析太仓一网通办认证信息JSON：" + obj.toString());
		SsoUser ssoUser = new SsoUser();
		ssoUser.setAuth(auth != null ? "1" : "0");
		ssoUser.setCardId(auth != null ? auth.getString("idCardNo") : obj.getString("certificateNumber"));
		ssoUser.setCode(obj.getString("id"));
		ssoUser.setEmail(obj.getString("email"));
		ssoUser.setUuid(obj.getString("id"));
//        ssoUser.setHeadShip(userJson.getString("headship"));
		ssoUser.setLoginName(obj.getString("mobile"));
		ssoUser.setMobile(obj.getString("mobile"));
		ssoUser.setName(auth != null ? auth.getString("realName") : obj.getString("realName"));
//        ssoUser.setPhone(userJson.getString("phone"));
//        ssoUser.setPost(userJson.getString("post"));
//        ssoUser.setQq(userJson.getString("qq"));
		ssoUser.setUserType("1");
		return ssoUser;
	}

}
