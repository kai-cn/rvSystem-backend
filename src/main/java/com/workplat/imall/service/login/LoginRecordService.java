package com.workplat.imall.service.login;

import com.workplat.common.Page;
import com.workplat.imall.entity.login.LoginRecord;
import com.workplat.imall.vo.login.LoginRecordVo;

import java.util.List;
import java.util.Map;

public interface LoginRecordService {

    /**
     * 分页查询
     * @param page
     * @param params
     * @return
     */
    List<LoginRecordVo> search(Page page, Map<String, Object> params);

    /**
     * 总记录数
     * @param map
     * @return
     */
    int countSearch(Map<String, Object> map);

    /**
     * 保存记录
     * @param loginRecord
     */
    void save(LoginRecord loginRecord);
}
