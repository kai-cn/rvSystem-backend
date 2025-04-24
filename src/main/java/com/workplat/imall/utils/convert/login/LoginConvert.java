package com.workplat.imall.utils.convert.login;

import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyReviewInfo;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.utils.MD5Util;
import com.workplat.imall.vo.login.EntrustUserInfoVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;

public class LoginConvert {

    public static LoginInfo convertLoginInfoDao(LoginInfoVO loginInfoVO){
        LoginInfo loginInfo = new LoginInfo();
        BeanUtils.copyProperties(loginInfoVO,loginInfo);
        //md5转换
        String password = MD5Util.MD5Encode(loginInfo.getPassword());
        loginInfo.setPassword(password);
        return loginInfo;
    }

    public static LoginInfoVO convertLoginInfoVO(LoginInfo loginInfo){
        LoginInfoVO loginInfoVO = new LoginInfoVO();
        BeanUtils.copyProperties(loginInfo,loginInfoVO);
        loginInfoVO.setPassword("");
        return loginInfoVO;
    }


    public static EntrustUserInfoVO convertEntrustUserInfoVO(AgencyRegisterBase agencyRegisterBase){
        EntrustUserInfoVO entrustUserInfoVO = new EntrustUserInfoVO();
        BeanUtils.copyProperties(agencyRegisterBase,entrustUserInfoVO);
        if(StringUtils.isNotBlank(agencyRegisterBase.getOrganizationType())){
            entrustUserInfoVO.setOrganizationName(CacheDict.dictMap.get(DictionaryConstants.ZJCS_ORGAN_TYPE).get(agencyRegisterBase.getOrganizationType()));

        }
        entrustUserInfoVO.setAuditStatus(agencyRegisterBase.getProjectAudit().getAdopt());
        return entrustUserInfoVO;
    }

    public static EntrustUserInfoVO convertAgencyUserInfoVO(AgencyBase agencyBase){
        EntrustUserInfoVO entrustUserInfoVO = new EntrustUserInfoVO();
        BeanUtils.copyProperties(agencyBase,entrustUserInfoVO);
        AgencyReviewInfo agencyReviewInfo = agencyBase.getAgencyReviewInfo();
        if(agencyReviewInfo != null){
            entrustUserInfoVO.setAuditStatus(agencyBase.getAgencyReviewInfo().getAdopt());
        }
        return entrustUserInfoVO;
    }

}
