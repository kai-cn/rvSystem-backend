package com.workplat.imall.interceptors;

import com.auth0.jwt.interfaces.Claim;
import com.workplat.imall.api.ImallLoginApi;
import com.workplat.imall.exception.UnAuthenticated;
import com.workplat.imall.utils.CookieUtils;
import com.workplat.imall.utils.JwtToken;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

public class PermissionInterceptor implements HandlerInterceptor {




    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Boolean isAssignableFromHandlerMethod = handler.getClass().isAssignableFrom(HandlerMethod.class);

        if(isAssignableFromHandlerMethod){
            //获取token
            String bearerToken = request.getHeader("Authorization");
            if(StringUtils.isEmpty(bearerToken)){
                throw new UnAuthenticated(10004);
            }
            if(!bearerToken.startsWith("Bearer")){
                throw new UnAuthenticated(10004);
            }
            String token = bearerToken.split(" ")[1];

            Map<String,Claim> map = JwtToken.verify(token);
            if(map==null){
                throw new UnAuthenticated(10004);
            }
            // 判断操作人与登录人是否同一用户
            String agencyId =  CookieUtils.getCookieValue(request, ImallLoginApi.IMALL_AGENCYID_KEY);
            if(org.apache.commons.lang3.StringUtils.isBlank(agencyId)){
                throw new UnAuthenticated(10005);
            }else{
                String uid = map.get("uid").asString();
                if(!uid.equals(agencyId)){
                    throw new UnAuthenticated(10006);
                }
            }

        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, Exception e) throws Exception {

    }






}
