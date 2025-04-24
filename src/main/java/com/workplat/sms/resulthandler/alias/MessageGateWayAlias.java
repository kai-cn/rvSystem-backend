package com.workplat.sms.resulthandler.alias;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author NIDAYANG
 * @ClassName MessageGeteWayAlias
 * @Description 网关组件的别名初始化类
 * @Date 2021/7/26 13:53
 * @Version 1.0.0
 **/
public class MessageGateWayAlias {

    private static Map<String, String> aliasMap;

    private static final String YIDONG_GATEWAY_NAME = "ydResultConvert";
    private static final String LIANTONG_GATEWAY_NAME = "ltResultConvert";
    private static final String RONGHEYUNXING_GATEWAY_NAME = "rhyxResultConvert";

    static {
        aliasMap = new LinkedHashMap<>();
        aliasMap.put("yd", YIDONG_GATEWAY_NAME);
        aliasMap.put("lt", LIANTONG_GATEWAY_NAME);
        aliasMap.put("rhyx", RONGHEYUNXING_GATEWAY_NAME);
    }

    public static String getAlias(String gateWay) {
        return aliasMap.get(gateWay);
    }
}
