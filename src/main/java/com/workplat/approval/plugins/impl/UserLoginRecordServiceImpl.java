package com.workplat.approval.plugins.impl;

import com.workplat.approval.entity.UserLoginRecord;
import com.workplat.approval.plugins.UserLoginRecordService;
import com.workplat.approval.register.UserLoginRecordDao;
import com.workplat.common.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author chenk
 * @Discription:
 * @date 2018/11/29.
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class UserLoginRecordServiceImpl implements UserLoginRecordService {
    @Resource
    private UserLoginRecordDao userLoginRecordDao;


    @Override
    public void addUserLoginRecord(UserLoginRecord record) {
        userLoginRecordDao.save(record);
    }

    @Override
    public int loadErrorTimes(String userName) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("userName",userName);
        params.put("sqlstring","createDate > (sysdate - to_dsinterval('0 1:00:00'))");
        params.put("behaviorLog","1");
        params.put("sort(createDate)","desc");
        Page page = new Page();
        page.setPer(10);
        List<UserLoginRecord> recordList = userLoginRecordDao.queryForPage(page,params);
        //如果有登录成功 不禁用
        int errorCount = 0,maxErrorTime = 5;
        if(recordList.size()<maxErrorTime){
            return recordList.size();
        }
        for (int i = 0; i < recordList.size(); i++) {
            //一天内连续5次错误，账号锁定
            if (i==maxErrorTime){
                break;
            }
            if(recordList.get(i).isLogSuc()){
                break;
            }else{
                errorCount++;
            }
        }

        //判断一小时
        if(errorCount == maxErrorTime){
            UserLoginRecord record = recordList.get(0);
            Date createDate = record.getCreateDate();
            Date nowDate = new Date();
            long differTime = (nowDate.getTime()-createDate.getTime())/1000/60/60;
            if(differTime>=1){
                errorCount = 0;
            }

        }
        return errorCount;
    }

    @Override
    public List<UserLoginRecord> listUserLoginRecord(Page page, Map params) {
        return userLoginRecordDao.queryForPage(page,params);
    }

    @Override
    public int countUserLoginRecord(Map params) {
        return userLoginRecordDao.queryForCount(params);
    }

}
