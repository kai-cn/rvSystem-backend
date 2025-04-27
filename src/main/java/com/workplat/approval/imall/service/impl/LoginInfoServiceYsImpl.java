package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.dao.LoginInfoYsDao;
import com.workplat.approval.imall.service.LoginInfoServiceYs;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.vo.AgencyBaseVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Transactional
@Service
public class LoginInfoServiceYsImpl implements LoginInfoServiceYs {

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private LoginInfoYsDao loginInfoYsDao;

    /**
     * 校验机构名称和社会统一信用代码
     * @param agencyBaseVO
     * @throws Exception
     */
    @Override
    public void checkBaseInfo(AgencyBaseVO agencyBaseVO) throws Exception {
        if(!checkAgencyName(agencyBaseVO)){
            throw new Exception("机构名称已存在");
        }
        if(!checkLinkManPhone(agencyBaseVO)){
            throw new Exception("统一社会信用代码已注册");
        }
    }

    @Override
    public void save(LoginInfo loginInfo){
        loginInfoYsDao.save(loginInfo);
    }

    @Override
    public void update(LoginInfo loginInfo){
        loginInfoYsDao.update(loginInfo);
    }

    @Override
    public LoginInfo findByRelationId(String id){
        Map<String,Object> map = new HashMap<>();
        map.put("relation_id",id);
        map.put("is_deleted",false);
        List<LoginInfo> loginInfos = loginInfoYsDao.queryForList(map);
        if(loginInfos != null && loginInfos.size() > 0){
            return loginInfos.get(0);
        }else{
            return null;
        }
    }

    /**
     * 检查机构名称是否存在
     * @param agencyBaseVO
     * @return
     */
    public Boolean checkAgencyName(AgencyBaseVO agencyBaseVO){
        Map<String,Object> params = new HashMap<>(16);
        String name = agencyBaseVO.getName();
        params.put("deleted",false);

        params.put("name",name);
        List<AgencyBase> agencyBaseList = agencyService.queryForList(params);
        if(agencyBaseList.size()>0){
            return false;
        }
        return true;
    }

    /**
     * 检查社会信用代码是否存在
     * @param agencyBaseVO
     * @return
     */
    public Boolean checkLinkManPhone(AgencyBaseVO agencyBaseVO){
        Map<String,Object> params = new HashMap<>(16);
        String shxydm = agencyBaseVO.getShxydm();
        params.put("deleted",false);
        params.put("shxydm",shxydm);
        List<AgencyBase> agencyBaseList = agencyService.queryForList(params);
        if(agencyBaseList.size()>0){
            return false;
        }
        return true;
    }
}
