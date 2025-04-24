package com.workplat.imall.service.loginfo;

public interface LogInfoService {

    /**
     * 记录日志
     * @param inviteId
     * @param agencyId
     * @param type
     * @throws Exception
     */
    void recordLog(String inviteId,String agencyId,String type) throws Exception ;

}
