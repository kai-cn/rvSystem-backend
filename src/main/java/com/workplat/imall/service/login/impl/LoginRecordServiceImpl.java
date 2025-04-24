package com.workplat.imall.service.login.impl;

import com.workplat.common.Page;
import com.workplat.imall.dao.login.LoginRecordDao;
import com.workplat.imall.entity.login.LoginRecord;
import com.workplat.imall.service.login.LoginRecordService;
import com.workplat.imall.vo.login.LoginRecordVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class LoginRecordServiceImpl implements LoginRecordService {

    @Autowired
    private LoginRecordDao loginRecordDao;

    @Override
    public List<LoginRecordVo> search(Page page, Map<String, Object> params) {
        /* List<LoginRecord> list = loginRecordDao.list(page, params);
        List<LoginRecordVo> listVo = new ArrayList<>();
        for (LoginRecord loginRecord : list) {
            LoginRecordVo loginRecordVo = new LoginRecordVo();
            BeanUtils.copyProperties(loginRecord,loginRecordVo);
            if(loginRecord.getLoginInfo()!=null){
                loginRecordVo.setAccount(loginRecord.getLoginInfo().getUsername());
            }
            listVo.add(loginRecordVo);
        } */
        List<LoginRecordVo> listVo = loginRecordDao.list(page, params);
        return listVo;
    }

    @Override
    public int countSearch(Map<String, Object> map) {
        return loginRecordDao.queryCount(map);
    }

    @Override
    public void save(LoginRecord loginRecord) {
        loginRecordDao.save(loginRecord);
    }
}
