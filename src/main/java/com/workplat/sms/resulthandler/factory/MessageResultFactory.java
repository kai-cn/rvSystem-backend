package com.workplat.sms.resulthandler.factory;

import com.workplat.sms.resulthandler.MessageResultConvert;
import com.workplat.sms.resulthandler.alias.MessageGateWayAlias;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author NIDAYANG
 * @ClassName MessageResultFactory
 * @Description
 * @Date 2021/7/26 13:45
 * @Version 1.0.0
 **/
@Component
public class MessageResultFactory {

//    @Autowired
//    private Map<String, MessageResultConvert> messageResultConvertMap;

    public MessageResultConvert getByGateWay(String gateWayAlias) {
        Map<String, MessageResultConvert> messageResultConvertMap = new HashMap<>();
        String alias = MessageGateWayAlias.getAlias(gateWayAlias);
        //这边不应该存在为null的情况 因为发送短信不应该存在默认网关的情况。给个默认值以防程序报错
        if (alias == null) {
            messageResultConvertMap.get("yd");
        }
        return messageResultConvertMap.get(alias);
    }
}
