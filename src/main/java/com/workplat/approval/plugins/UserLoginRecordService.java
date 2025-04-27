package com.workplat.approval.plugins;

import com.workplat.approval.entity.UserLoginRecord;
import com.workplat.common.Page;

import java.util.List;
import java.util.Map;

/**
 * @author chenk
 * @Discription:
 * @date 2018/11/29.
 */
public interface UserLoginRecordService {

    void addUserLoginRecord(UserLoginRecord record);

    /**
     * 查询错误次数
     * @param userName
     * @return
     */
    int loadErrorTimes(String userName);

    List<UserLoginRecord> listUserLoginRecord(Page page,Map params);
    int countUserLoginRecord(Map params);

}
