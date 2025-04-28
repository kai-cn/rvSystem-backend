package com.workplat.portal.interceptor;

import com.workplat.approval.base.PropertiesLoader;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.business.register.utils.OperatorCacheUtil;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.cache.CacheOrg;
import com.workplat.common.Constants;
import com.workplat.components.activiti.base.BaseEngineController;
import com.workplat.listener.SessionListener;
import com.workplat.portal.context.RequestContext;
import com.workplat.portal.context.RequestContextHolder;
import com.workplat.utils.RMCUtils;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 应用拦截器
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-22 17:39
 **/
@Slf4j
public class ApplicationWebInterceptor implements HandlerInterceptor {

    private static final String propertiesName = "web-conf.properties";

    protected static PropertiesLoader propertiesLoader = new PropertiesLoader(propertiesName);

    private WebRequestAppender webRequestAppender = new WebRequestAppender();

    public boolean isIP(String addr) {
        if (addr.length() < 7 || addr.length() > 15 || "".equals(addr)) {
            return false;
        }
        /**
         * 判断IP格式和范围
         */
        String rexp = "([1-9]|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])(\\.(\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])){3}";
        Pattern pat = Pattern.compile(rexp);
        Matcher mat = pat.matcher(addr);
        boolean ipAddress = mat.find();
        return ipAddress;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Cookie[] cookies = request.getCookies();
        if (cookies != null && cookies.length > 0) {
            //根据配置文件中的cookie.expiry.time设置cookie的过期时间(default 3600秒)
            String cookieExpiryTime = propertiesLoader.getProperty("cookie.expiry.time");
            int cookieTime = Integer.parseInt(StringUtils.isEmpty(cookieExpiryTime) ? "3600" : cookieExpiryTime);
            for (Cookie cookie : cookies) {
                if ("JSESSIONID".equals(cookie.getName())) {
                    cookie.setMaxAge(cookieTime);
                    cookie.setPath("/");
                    response.addCookie(cookie);
                }
            }
        }

        String referer = request.getHeader("referer");
        //csrf攻击
        if (StringUtils.isNotEmpty(referer) && !(referer.contains(propertiesLoader.getProperty("site.url")) || referer.contains("localhost"))) {
            if (!isIP(request.getServerName())) {
                response.setStatus(404);
                return false;
            }
        }

        RequestContext requestContext = new RequestContext(request, response);
        RequestContextHolder.setRequestContext(requestContext);
        /**
         * 拦截session中是否有用户信息，若不存在跳出系统，提示重新登录
         */
        HttpSession session = request.getSession();

        SessionModel sessionModel = (SessionModel) session.getAttribute(Constants.RISEUSER);


        if (sessionModel == null) {

            /**
             * 判断是否单点过来的
             * 如果是单点过来的，request head信息里存在token
             * 再根据toklen信息解析用户信息，保存到session中
             */
            String token = request.getParameter("ssoToken");

            /**
             * ssoid 后门程序，用于可信系统直接单点至本平台
             */
            String ssoid = request.getParameter("ssoid");

            if (StringUtils.isBlank(token) && StringUtils.isBlank(ssoid)) {
                request.setAttribute("noLogged", "用户登录信息已失效");
                request.getRequestDispatcher("/login/index").forward(request, response);
            }
            //判断是否通过ssoid进入系统
            else if (StringUtils.isNotBlank(ssoid)) {
                SessionModel model = OperatorCacheUtil.loadSessionModel(ssoid);
                if (model == null) {
                    request.setAttribute("noLogged", "用户登录信息已失效");
                    log.error(request.getRemoteAddr() + "客户端登录信息过期。");
                    request.getRequestDispatcher("/login/index").forward(request, response);
                }

                if (handler instanceof HandlerMethod) {
                    HandlerMethod handlerMethod = (HandlerMethod) handler;
                    Object handlerBean = handlerMethod.getBean();
                    if (handlerBean instanceof BaseWebController) {
                        ((BaseWebController) handlerBean).setSessionModel(model);
                    }
                    if (handlerBean instanceof BaseEngineController) {
                        ((BaseEngineController) handlerBean).setSessionModel(model);
                    }
                }

                request.getSession().setAttribute(Constants.RISEUSER, model);
                request.getSession().setAttribute("token", token);
                return true;
            }
            //正常拦截
            else {
                String result = RMCUtils.ssoInfo(token);
                JSONObject json = JSONObject.fromObject(result);
                if (json.getBoolean("success") == true) {
                    SessionModel model = new SessionModel();
                    JSONObject ssoInfo = json.getJSONObject("ssoInfo");
                    model.setId(ssoInfo.getString("id"));
                    model.setName(ssoInfo.getString("name"));
                    model.setName(ssoInfo.getString("name") == null ? "" : ssoInfo.getString("name"));
                    model.setLoginname(ssoInfo.getString("loginname") == null ? "" : ssoInfo.getString("loginname"));
                    model.setCreateTime(System.currentTimeMillis());
                    model.setId(ssoInfo.getString("id") == null ? "" : ssoInfo.getString("id"));
                    model.setBureauCode(ssoInfo.getString("bureauCode"));
                    model.setBureauName(ssoInfo.getString("bureauName") == null ? "" : ssoInfo.getString("bureauName"));
                    model.setDeptName(ssoInfo.getString("deptName") == null ? "" : ssoInfo.getString("deptName"));
                    model.setDeptId(ssoInfo.getString("deptId") == null ? "" : ssoInfo.getString("deptId"));
                    if (ssoInfo.has("bureauCode")) {
                        model.setBureauCode(ssoInfo.getString("bureauCode") == null ? "" : ssoInfo.getString("bureauCode"));
                        if (StringUtils.isNotBlank(ssoInfo.getString("bureauCode"))) {
                            model.setBureauArea(CacheOrg.bureauArea.get(ssoInfo.getString("bureauCode")));
                        }
                    }
                    model.setMobile(ssoInfo.getString("telphone") == null ? "" : ssoInfo.getString("telphone"));
                    model.setTitle(ssoInfo.getString("duty") == null ? "" : ssoInfo.getString("duty"));
                    //add by zhanghui - 2018 07-20 添加人员考勤设备ID
                    model.setAttendanceId(ssoInfo.get("attendanceId") == null ? "" : ssoInfo.getString("attendanceId"));
                    //添加人员头像
                    log.debug("{}", ssoInfo.get("icon"));
                    model.setLogo(ssoInfo.get("icon").equals("null") ? request.getContextPath() + "/resources/global/images/icon-portal-user.png" : ssoInfo.getString("icon"));
                    request.getSession().setAttribute(Constants.RISEUSER, model);
                    request.getSession().setAttribute("token", token);
                    return true;
                } else {
                    request.setAttribute("noLogged", "单点登录token失效");
                    log.error(request.getRemoteAddr() + "单点登录token失效。");
                    request.getRequestDispatcher("/login/index").forward(request, response);
                }
            }

        } else {
            //单用户登录控制
            String sessionId = session.getId();
            if (SessionListener.LOGOUT_USER_MAP.containsValue(sessionId)) {
                request.setAttribute("noLogged", "该账号已在其他地方登录，请重新登入");
                request.getRequestDispatcher("/login/index").forward(request, response);
                return false;
            }

            //给所有继承BaseWebController注入sessionModel信息
            if (handler instanceof HandlerMethod) {
                HandlerMethod handlerMethod = (HandlerMethod) handler;
                requestContext.setHandlerMethod(handlerMethod);
                Object handlerBean = handlerMethod.getBean();
                sessionModel = (SessionModel) session.getAttribute(Constants.RISEUSER);
                if (handlerBean instanceof BaseWebController) {
                    ((BaseWebController) handlerBean).setSessionModel(sessionModel);
                }
                if (handlerBean instanceof BaseEngineController) {
                    ((BaseEngineController) handlerBean).setSessionModel(sessionModel);
                }
            }
            return true;
        }

        return false;
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object handler, Exception e) throws Exception {
        //请求开销记录
        webRequestAppender.printRequestExpenses();
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Object handlerBean = handlerMethod.getBean();
            if (handlerBean instanceof BaseWebController) {
                ((BaseWebController) handlerBean).setSessionModel(null);
            }
            if (handlerBean instanceof BaseEngineController) {
                ((BaseEngineController) handlerBean).setSessionModel(null);
            }
        }
        //RequestContextHolder.remove();
    }
}
