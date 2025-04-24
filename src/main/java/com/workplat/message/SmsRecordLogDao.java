package com.workplat.message;

import com.workplat.approval.dao.BaseDao;
import com.workplat.utils.DateUtil;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2019/3/25  13:44
 */
@Repository
public class SmsRecordLogDao extends BaseDao<SmsRecordLog> {

    /**
     * 返回给查询的号码发送的最近一次的毫秒值
     *
     * @param params
     * @return
     */
    public long getNewestSendTime(Map<String, Object> params) {

        StringBuffer nativeSql = new StringBuffer();
        nativeSql.append("select SENDTIME from (select * from sys_sms_log where sendTime is not null and 1=1 ");
        if (params.containsKey("mobileNumber")) {
            nativeSql.append("and MOBILE_NUMBER = '" + params.get("mobileNumber"));
        }
        nativeSql.append("' order by SENDTIME desc) where ROWNUM <= 1 ");

        List resultList = em.createNativeQuery(nativeSql.toString()).getResultList();
        if (!CollectionUtils.isEmpty(resultList)) {
            return DateUtil.str2Date(resultList.get(0).toString(), "yyyy-MM-dd HH:mm:ss.SSS").getTime();
        }
        return 0;
    }

    /**
     * 判断当前号码在一天中已经发送的次数
     *
     * @param params
     * @return
     */
    public long getSendTimesInday(Map<String, Object> params) {
        StringBuffer nativeSql = new StringBuffer();
        nativeSql.append("select count(*) from sys_sms_log where 1=1 and to_char(SENDTIME,'yyyy-MM-dd') = to_char(sysdate,'yyyy-MM-dd')");
        if (params.containsKey("mobileNumber")) {
            nativeSql.append("and MOBILE_NUMBER='" + params.get("mobileNumber") + "' ");
        }
        List resultList = em.createNativeQuery(nativeSql.toString()).getResultList();
        if(!CollectionUtils.isEmpty(resultList)){
            return Long.valueOf(resultList.get(0).toString());
        }
        return 0;
    }

}
