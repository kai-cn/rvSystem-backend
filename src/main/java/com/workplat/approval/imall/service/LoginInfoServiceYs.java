package com.workplat.approval.imall.service;

import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.vo.AgencyBaseVO;

public interface LoginInfoServiceYs {

    /**
     * 校验机构名称和社会统一信用代码
     */
    void checkBaseInfo(AgencyBaseVO agencyBaseVO) throws Exception;

    void save(LoginInfo loginInfo);

    void update(LoginInfo loginInfo);

    LoginInfo findByRelationId(String id);
}
