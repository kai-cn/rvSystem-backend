package com.workplat.message;

import com.workplat.common.Page;

import java.util.List;
import java.util.Map;

/**
 * @Descrption: 短信接口日志
 * @Author: zhanghui
 * @Data: 2019/3/25  14:02
 */
public interface SMSRecordLogService {
    /**
     * 添加日志
     * @param log
     */
    void saveLog(SmsRecordLog log);

    /**
     * 日志记录
     * @param page
     * @param params
     * @return
     */
    List<SmsRecordLog> listRecord(Page page, Map<String, Object> params);

    /**
     * 日志记录
     * @param params
     * @return
     */
    List<SmsRecordLog> listRecordByParams(Map<String, Object> params);

    /**
     * 日志数量
     * @param params
     * @return
     */
    int countRecord(Map<String,Object> params);

    /**
     * 返回给查询的号码发送的最近一次的毫秒值
     * @param params
     * @return
     */
    long getNewestSendTime(Map<String, Object> params);

    /**
     * 返回的是当前查询的号码显示在今天发送了多少次
     * @param params
     * @return
     */
    long getSendTimesInday(Map<String, Object> params);

}
