package com.workplat.approval.plat.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.workplat.cache.CacheProperties;
import com.workplat.utils.HttpUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import java.util.*;
import java.util.concurrent.*;

@Component
public class YsSmsTool {

    private static final Logger logger = LoggerFactory.getLogger(YsSmsTool.class);

    /**
     * 短信相关
     */
    private static final String APPID = "app1875554447788";
    private static final String APPKEY = "KLFDJKA98Z78711199DJ";
    private static final String SMS_URL = "http://121.196.13.166/send";
    private static final String PROXY_SMS_URL = "http://10.176.106.13:9080/ys_sms/send";




    /**
     * 发送信息
     * @param message
     * @param phoneNums
     */
    public void sendSms(String message, String[] phoneNums,String appId,String appKey) {
        ThreadFactory smsThreadFactory = new ThreadFactoryBuilder().setNameFormat("SENDSMS").build();
        ExecutorService singleThreadPool = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(1024), smsThreadFactory, new ThreadPoolExecutor.AbortPolicy());
        singleThreadPool.execute(() -> {
            logger.info("短信服务", message);
            Long time = new Date().getTime() / 1000;

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("appid", appId);
            map.put("time", time);
            map.put("tel", phoneNums);
            map.put("content", message);
            String sign = getSign(time, phoneNums, message,appId,appKey);
            map.put("sign", sign);

            String param = JSON.toJSONString(map, SerializerFeature.BrowserCompatible);
            // todo message存在英文字母大写时，会被转成小写
            param = param.toLowerCase();

            try {
                String post = HttpUtil.postGeneralUrl("http://121.196.13.166/send", "text/plain", param, "UTF-8");
                JSONObject resultJson = JSONObject.parseObject(post);
                // 如果发送成功
                if ("200".equals(resultJson.getString("state"))) {
                    logger.info("短信发送成功：" + Arrays.toString(phoneNums) + " 短信内容：" + message);
                } else {
                    logger.error("短信发送失败：" + Arrays.toString(phoneNums) + " 短信内容：" + message + " 错误内容：" + resultJson.getString("msg"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
        });
        singleThreadPool.shutdown();
    }

    /**
     * 发送信息到单个号码
     * @param message
     * @param phoneNum
     */
    public void sendSingleSms(String message, String phoneNum,String appId,String appKey) {
        String[] phoneNums = new String[1];
        phoneNums[0] = phoneNum;
        sendSms(message, phoneNums,appId,appKey);
    }

    /**
     * 发送取号信息
     * @param itemName
     * @param windowCode
     * @param phoneNum
     */
    public void sendQueuingSms(String itemName, String windowCode, String phoneNum) {
        String message = "您好，您取的" + itemName + "将在" + windowCode + "窗口办理，请及时到窗口办理，过号作废。";
        sendSingleSms(message, phoneNum,CacheProperties.propertiesMap.get("YS.ZX.APPID"),CacheProperties.propertiesMap.get("YS.ZX.APPKEY"));
    }

    /**
     * 获取短信签名
     * @param time 时间戳（“秒”为单位）
     * @param phoneNums 电话数组
     * @param message 信息
     * @return
     */
    private String getSign(long time, String[] phoneNums, String message,String appId,String appKey) {
        Map<String, Object> map = new TreeMap<>(Comparator.naturalOrder());
        map.put("appid", appId);
        map.put("time", time);
        map.put("tel", phoneNums);
        map.put("content", message);

        String jsonStr = JSON.toJSONString(map, SerializerFeature.BrowserCompatible);
        // todo message存在英文字母大写时，会被转成小写
        jsonStr = jsonStr.toLowerCase();
        String unMd5Str = jsonStr + "&appkey=" + appKey;
        String sign = DigestUtils.md5DigestAsHex(unMd5Str.getBytes());
        return sign;
    }



}
