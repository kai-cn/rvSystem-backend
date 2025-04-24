package com.workplat.imall.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 生成令牌
 */
public class JwtToken {

    //根据这个key来指定token的生成规则
    private static String jwtKey = "LcxBsSiuCUq36oYWuwQvSPwtzouvobgm";
    //过期时间
    public static Integer expiredTimeIn = 86400000;

    /**
     * 生成token
     * @return
     */
    public static String makeToken(String uid,String type){
        return JwtToken.getToken(uid,type);
    }

    /**
     * 获取token
     * @param uid
     * @return
     */
    public static String getToken(String uid,String type){
        //令牌生成算法
        Algorithm algorithm = Algorithm.HMAC256(JwtToken.jwtKey);

        Map<String,Date> map = JwtToken.calculateExpiredIssue();

        //创建令牌1.声明规则,2.过期时间,3.签发时间,4.创建令牌
        return  JWT.create()
                .withClaim("uid",uid)
                .withClaim("type",type)
                .withExpiresAt(map.get("expiredTime"))
                .withIssuedAt(map.get("now"))
                .sign(algorithm);
    }



    /**
     * 计算过期时间的方法
     * @return
     */
    private static Map<String,Date> calculateExpiredIssue(){
        Map<String,Date> map = new HashMap<>();
        Calendar calendar = Calendar.getInstance();
        Date now = calendar.getTime();
        calendar.add(Calendar.SECOND,expiredTimeIn);
        //签发时间
        map.put("now",now);
        //过期时间
        map.put("expiredTime",calendar.getTime());
        return map;
    }

    /**
     * 校验令牌
     */
    public static Map<String,Claim> verify(String token){
        DecodedJWT decodedJWT;
        Algorithm algorithm = Algorithm.HMAC256(JwtToken.jwtKey);
        //校验token
        JWTVerifier jwtVerifier = JWT.require(algorithm).build();
        //如果是无效的token返回false
        try {
            decodedJWT = jwtVerifier.verify(token);
        } catch (JWTVerificationException e){
            return null;
        }
        return decodedJWT.getClaims();
    }



}
