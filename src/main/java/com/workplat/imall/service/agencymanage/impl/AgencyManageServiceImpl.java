package com.workplat.imall.service.agencymanage.impl;

import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyReviewInfo;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.service.AgencyQualificationService;
import com.workplat.imall.service.AgencyReviewInfoService;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.AuthPersonnelService;
import com.workplat.imall.service.agencymanage.AgencyManageService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.utils.convert.login.LoginConvert;
import com.workplat.imall.vo.*;
import com.workplat.imall.vo.login.LoginInfoVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyManageServiceImpl implements AgencyManageService {

    @Autowired
    private AgencyService agencyService;
    @Autowired
    private AgencyQualificationService agencyQualificationService;
    @Autowired
    private AuthPersonnelService authPersonnelService;
    @Autowired
    private LoginInfoService loginInfoService;
    @Autowired
    private AgencyReviewInfoService agencyReviewInfoService;

    @Override
    public void supplyAgencyInfo(RegisterVO registerVO) throws Exception {
        try{
            //更新机构的基础信息
            AgencyBaseVO agencyBaseVO = registerVO.getAgencyBaseVO();
            agencyService.update(agencyBaseVO);
            //更新资质的基础信息
            List<AgencyQualificationVO> agencyQualificationVOS = registerVO.getAgencyQualificationVOS();
            for(AgencyQualificationVO agencyQualificationVO: agencyQualificationVOS){
                //先判断是否有删除操作的
                if(agencyQualificationVO.getDeleted()&&StringUtils.isNotBlank(agencyQualificationVO.getId())){
                    agencyQualificationService.delete(agencyQualificationVO);
                }
                //判断是否是新增的资质(添加了在删除的记录不保存)
                if(!StringUtils.isNotBlank(agencyQualificationVO.getId())&&!agencyQualificationVO.getDeleted()){
                    agencyQualificationVO.setAgencyId(agencyBaseVO.getId());
                    agencyQualificationService.save(agencyQualificationVO);
                }
                //判断是否是更新
                if(StringUtils.isNotBlank(agencyQualificationVO.getId())){
                    agencyQualificationService.update(agencyQualificationVO);
                }
            }
            //更新授权人的基础信息
            List<AuthPersonnelVO> authPersonnelVOS = registerVO.getAuthPersonnelVOS();
            for(AuthPersonnelVO authPersonnelVO:authPersonnelVOS){
                //先判断是否有删除操作的
                if(authPersonnelVO.getDeleted()&&StringUtils.isNotBlank(authPersonnelVO.getId())){
                    authPersonnelService.delete(authPersonnelVO);
                }
                //判断是否是新增的授权人信息(新增了在删除的记录不保存)
                if(!StringUtils.isNotBlank(authPersonnelVO.getId())&&!authPersonnelVO.getDeleted()){
                    authPersonnelVO.setAgencyId(agencyBaseVO.getId());
                    authPersonnelService.save(authPersonnelVO);
                }
                //判断是否是更新
                if(StringUtils.isNotBlank(authPersonnelVO.getId())){
                    authPersonnelService.update(authPersonnelVO);
                }
            }
            //更新账号信息
            LoginInfo loginInfo = LoginConvert.convertLoginInfoDao(registerVO.getLoginInfoVO());
            loginInfoService.update(loginInfo);
        }catch (Exception e){
            throw new Exception(e.getMessage());
        }
    }

    /**
     * 更新机构信息
     *
     * @param agencyBaseVO
     * @throws Exception
     */
    @Override
    public void updateAgencyInfo(AgencyBaseVO agencyBaseVO) throws Exception {
        try{
            agencyService.update(agencyBaseVO);
        } catch (Exception e){
            throw new Exception("更新机构信息失败！");
        }

    }

    /**
     * 更新资质信息
     *
     * @param agencyQualificationVOS
     * @throws Exception
     */
    @Override
    public void updateAgencyQualification(AgencyQualificationVOS agencyQualificationVOS) throws Exception {
        try{
            List<AgencyQualificationVO> qualificationVOS = agencyQualificationVOS.getAgencyQualificationVOS();
            for(AgencyQualificationVO agencyQualificationVO: qualificationVOS){
                //先判断是否有删除操作的
                if(agencyQualificationVO.getDeleted()&&StringUtils.isNotBlank(agencyQualificationVO.getId())){
                    agencyQualificationService.delete(agencyQualificationVO);
                }
                //判断是否是新增的资质(添加了在删除的记录不保存)
                if(!StringUtils.isNotBlank(agencyQualificationVO.getId())&&!agencyQualificationVO.getDeleted()){
                    agencyQualificationVO.setAgencyId(agencyQualificationVOS.getAgencyId());
                    agencyQualificationService.save(agencyQualificationVO);
                }
                //判断是否是更新
                if(StringUtils.isNotBlank(agencyQualificationVO.getId())){
                    agencyQualificationService.update(agencyQualificationVO);
                }
            }
            //更新后需将机构的审核信息变更
            AgencyBase agencyBase = agencyService.findById(agencyQualificationVOS.getAgencyId());
            AgencyReviewInfo agencyReviewInfo = new AgencyReviewInfo();
            agencyReviewInfo.setId(agencyBase.getAgencyReviewInfo().getId());
            agencyReviewInfoService.update(agencyReviewInfo);
        } catch (Exception e){
            throw new Exception("更新资质信息失败！");
        }
    }

    /**
     * 更新资质信息
     * @param agencyQualificationVO
     * @throws Exception
     */
    @Override
    public void updateAgencyQualification(AgencyQualificationVO agencyQualificationVO) throws Exception {
        try{
            //1.更新修改的资质信息
            agencyQualificationService.update(agencyQualificationVO);
            //2.重置机构审核状态
//            resetAgencyAudit(agencyQualificationVO.getAgencyId());
        }catch (Exception e){
            throw new Exception("更新资质失败！");
        }
    }

    /**
     * 保存资质信息
     *
     * @param agencyQualificationVO
     * @throws Exception
     */
    @Override
    public void saveAgencyQualification(AgencyQualificationVO agencyQualificationVO) throws Exception {
        try{
            //1.保存资质信息
            agencyQualificationService.save(agencyQualificationVO);
            //2.重置机构审核状态
//            resetAgencyAudit(agencyQualificationVO.getAgencyId());
        }catch (Exception e){
            throw new Exception("保存资质失败！");
        }
    }

    /**
     * 删除资质信息
     *
     * @param agencyQualificationVO
     * @throws Exception
     */
    @Override
    public void deleteAgencyQualification(AgencyQualificationVO agencyQualificationVO) throws Exception {
        try{
            //1.删除资质信息
            agencyQualificationService.delete(agencyQualificationVO);
            //2.重置机构审核状态
            resetAgencyAudit(agencyQualificationVO.getAgencyId());
        }catch (Exception e){
            throw new Exception("删除资质失败！");
        }
    }



    /**
     * 重置机构审核
     * @param agencyId
     */
    public void resetAgencyAudit(String agencyId){
        AgencyBase agencyBase = agencyService.findById(agencyId);
        AgencyReviewInfo agencyReviewInfo = new AgencyReviewInfo();
        agencyReviewInfo.setId(agencyBase.getAgencyReviewInfo().getId());
        agencyReviewInfoService.update(agencyReviewInfo);
        agencyBase.setUpdateDate(new Date());
        agencyService.updateAgencyInfo(agencyBase);
    }

    /**
     * 更新授权人信息
     * @param authPersonnelVO
     * @throws Exception
     */
    @Override
    public void updateAuthPersonnel(AuthPersonnelVO authPersonnelVO) throws Exception {
        try {
            authPersonnelService.update(authPersonnelVO);
        }catch (Exception e){
            throw new Exception("更新授权人信息失败！");
        }
    }

    /**
     * 保存授权人信息
     *
     * @param authPersonnelVO
     * @throws Exception
     */
    @Override
    public void saveAuthPersonnel(AuthPersonnelVO authPersonnelVO) throws Exception {
        try{
            authPersonnelService.save(authPersonnelVO);
        }catch (Exception e){
            throw new Exception("保存授权人信息失败！");
        }
    }

    /**
     * 删除授权人信息
     *
     * @param authPersonnelVO
     * @throws Exception
     */
    @Override
    public void deleteAuthPersonnel(AuthPersonnelVO authPersonnelVO) throws Exception {
        try{
            authPersonnelService.delete(authPersonnelVO);
        }catch (Exception e){
            throw new Exception("删除授权人信息失败！");
        }
    }


    @Override
    public void updateLoginInfo(LoginInfoVO loginInfoVO) throws Exception {
        try{
            LoginInfo loginInfo = LoginConvert.convertLoginInfoDao(loginInfoVO);
            loginInfoService.update(loginInfo);
        }catch (Exception e){
            throw new Exception("更新登录信息失败！");
        }

    }


}
