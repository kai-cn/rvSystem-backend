package com.workplat.imall.service.trustregister;

import com.workplat.common.Page;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.vo.register.PushRegisterVO;
import com.workplat.imall.vo.register.UnitBaseInfoVO;

import java.util.List;
import java.util.Map;

public interface AgencyRegisterService {

    /**
     * 委托方注册页面字典查询 -----第一页
     * @return
     */
    Map<String,Object> registerDictFirst();


    /**
     * 保存AgencyRegisterBase实体，成功后返回实体
     * @param agencyRegisterBase
     * @return
     */
    AgencyRegisterBase saveAgencyRegisterBase(AgencyRegisterBase agencyRegisterBase);

    /**
     * 保存委托方注册信息
     * @param unitBaseInfoVO
     * @return
     */
    Map<String,Object> saveUnitBaseInfoVO(UnitBaseInfoVO unitBaseInfoVO);

    /**
     * 验证手机号码唯一
     * @param mobilePhone
     * @return
     */
    AgencyRegisterBase findByMobilePhone(String mobilePhone);

    /**
     * 推送委托方注册保存接口
     * @param pushRegisterVO
     * @return
     */
    Map<String,Object> pushRegisterSave(PushRegisterVO pushRegisterVO) throws Exception;

    /**
     * 根据id查询实体
     * @param id
     * @return
     */
    AgencyRegisterBase findById(String id);

    void update(AgencyRegisterBase agencyRegisterBase);

    /**
     * 查询委托方注册信息
     * @param page
     * @param params
     * @return
     */
    List<AgencyRegisterBase> findPageInfo(Page page, Map<String,Object> params);

    Integer countNum (Map<String,Object> params);

    /**
     * 根据社会信用代码查询业主信息
     * @param socialCreditCode
     * @return
     */
    AgencyRegisterBase findBySocialCreditCode(String socialCreditCode);

    List<AgencyRegisterBase> queryAgencyRegisterBaseList(Map<String,Object> params);

    /**
     * 生成完账号直接登录方法
     * @param map
     * @return
     * @throws Exception
     */
    Map<String,Object> singleSignOn(Map<String,Object> map) throws Exception;

    /**
     * 已有账号跳过注册直接登录方法
     * @param pushRegisterVO
     * @return
     * @throws Exception
     */
    Map<String,Object> singleSignWithAccount(PushRegisterVO pushRegisterVO) throws Exception;

    /**
     * 删除
     * @param agencyRegisterBase
     */
    void delete(AgencyRegisterBase agencyRegisterBase);

    /**
     * 已注册且审核通过的机构信息
     * @return
     */
    List<AgencyRegisterBase> registers();
}
