package com.workplat.message;

import com.workplat.common.Page;
import com.workplat.message.SmsRecordLog;
import com.workplat.message.SmsRecordLogDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2019/3/25  14:02
 */
@Service
@Transactional
public class SMSRecordLogServiceImpl implements SMSRecordLogService {

    @Resource
    private SmsRecordLogDao smsRecordLogDao;

    @Override
    public void saveLog(SmsRecordLog log) {
        smsRecordLogDao.save(log);
    }

    @Override
    public List<SmsRecordLog> listRecord(Page page, Map<String, Object> params) {
        return smsRecordLogDao.queryForPage(page, params);
    }

    @Override
    public List<SmsRecordLog> listRecordByParams(Map<String, Object> params) {
        return smsRecordLogDao.queryForList(params);
    }

    @Override
    public int countRecord(Map<String, Object> params) {
        return smsRecordLogDao.queryForCount(params);
    }

    @Override
    public long getNewestSendTime(Map<String, Object> params) {
        return smsRecordLogDao.getNewestSendTime(params);
    }

    @Override
    public long getSendTimesInday(Map<String, Object> params) {
        return smsRecordLogDao.getSendTimesInday(params);
    }
}
