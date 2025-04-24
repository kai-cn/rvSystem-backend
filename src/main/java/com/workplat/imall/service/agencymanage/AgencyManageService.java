package com.workplat.imall.service.agencymanage;

import com.workplat.imall.vo.*;
import com.workplat.imall.vo.login.LoginInfoVO;

public interface AgencyManageService {

    /**
     * 内置机构（运维添加的机构）补充信息
     * @param registerVO
     * @throws Exception
     */
    void supplyAgencyInfo(RegisterVO registerVO) throws Exception;

    /**
     * 更新机构信息
     * @param agencyBaseVO
     * @throws Exception
     */
    void updateAgencyInfo(AgencyBaseVO agencyBaseVO) throws Exception;


    /**
     * 更新资质信息(第一版（已停用）)
     * @param agencyQualificationVOS
     * @throws Exception
     */
    void updateAgencyQualification(AgencyQualificationVOS agencyQualificationVOS)throws Exception;


    /**
     * 更新资质信息
     * @param agencyQualificationVO
     * @throws Exception
     */
    void updateAgencyQualification(AgencyQualificationVO agencyQualificationVO)throws Exception;

    /**
     * 保存资质信息
     * @param agencyQualificationVO
     * @throws Exception
     */
    void saveAgencyQualification(AgencyQualificationVO agencyQualificationVO)throws Exception;


    /**
     * 删除资质信息
     * @param agencyQualificationVO
     * @throws Exception
     */
    void deleteAgencyQualification(AgencyQualificationVO agencyQualificationVO)throws Exception;

    /**
     * 更新授权人信息
     * @param authPersonnelVO
     * @throws Exception
     */
    void updateAuthPersonnel(AuthPersonnelVO authPersonnelVO) throws Exception;

    /**
     * 保存授权人信息
     * @param authPersonnelVO
     * @throws Exception
     */
    void saveAuthPersonnel(AuthPersonnelVO authPersonnelVO)throws Exception;

    /**
     * 删除授权人信息
     * @param authPersonnelVO
     * @throws Exception
     */
    void deleteAuthPersonnel(AuthPersonnelVO authPersonnelVO)throws Exception;

    void updateLoginInfo(LoginInfoVO loginInfoVO)throws Exception;

}
