package com.workplat.sms.service;

import com.workplat.common.SendRequestUtil;
import net.sf.json.JSONObject;

/**
 * @author NIDAYANG
 * @ClassName 政务服务api工具类 ps:调用政务服务接口的工具类
 * @Description
 * @Date 2021/6/23 11:20
 * @Version 1.0.0
 **/
public class ZWFWUtils {
    //政务服务api系统地址
    private static final String ZWFW_API_URL = "https://zwfw.taicang.gov.cn/zwfw-api";

    /**
     * 基层互联网+政务服务消息中心  消息发送接口
     * /zwfw-api/api/message/send
     *
     * @param senderType     发送者类型(user, app, system)
     * @param receiverType   接收者类型(user, group, label, all)
     * @param receiverMobile 接受者的手机号码
     * @param messageType    消息类型，文本类型：text, 图片类型: image
     * @param pushType       推送类型(wechat,inside,sms)
     * @param payload        消息内容，字符串格式的json，文本类型包含(title,content,link)，图片类型包含（mediaId, link）
     * @return
     */
    public static String sendMessage(String senderType,
                                     String receiverType,
                                     String receiverMobile,
                                     String messageType,
                                     String pushType,
                                     JSONObject payload) {
        StringBuffer requestAddr = new StringBuffer(ZWFW_API_URL + "/api/message/send");
        StringBuffer sb = new StringBuffer();
        sb.append("senderType=" + senderType);
        sb.append("&receiverType=" + receiverType);
        sb.append("&receiverId=" + receiverMobile);
        sb.append("&messageType=" + messageType);
        sb.append("&pushType=" + pushType);
        sb.append("&payload=" + payload.toString());
        return SendRequestUtil.sendPost(requestAddr.toString(), sb.toString());
    }
}
