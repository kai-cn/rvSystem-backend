package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.constant.ImallConstant;
import com.workplat.approval.imall.dao.ForbiddenRecordDao;
import com.workplat.approval.imall.entity.ImallForbiddenRecord;
import com.workplat.approval.imall.service.AgencyBaseYsService;
import com.workplat.approval.imall.service.ForbiddenRecordService;
import com.workplat.approval.imall.service.ProjectInviteServiceYs;
import com.workplat.approval.imall.vo.ImallForbiddenRecordVO;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.imallenum.AccountStateEnum;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Transactional
public class ForbiddenRecordServiceImpl implements ForbiddenRecordService {

    @Autowired
    private ForbiddenRecordDao forbiddenRecordDao;
    @Autowired
    private LoginInfoService loginInfoService;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private ProjectInviteService projectInviteService;
    @Autowired
    private AgencyBaseYsService agencyBaseYsService;
    @Autowired
    private ProjectInviteServiceYs projectInviteServiceYs;

    @Override
    public void save(String accountId, String forbiddenDuration, String forbiddenReason, String userName) {
        ImallForbiddenRecord imallForbiddenRecord = new ImallForbiddenRecord();
        LoginInfo loginInfo = loginInfoService.findById(accountId);
        imallForbiddenRecord.setLoginInfo(loginInfo);
        imallForbiddenRecord.setForbiddenDuration(forbiddenDuration);
        imallForbiddenRecord.setReleaseDate(calculateReleaseDate(forbiddenDuration));
        imallForbiddenRecord.setForbiddenReason(forbiddenReason);
        imallForbiddenRecord.setCreateDate(new Date());
        imallForbiddenRecord.setDeleted(false);
        imallForbiddenRecord.setForbiddenPerson(userName);
        forbiddenRecordDao.save(imallForbiddenRecord);
    }

    @Override
    public void validateForbiddenRecordByUserName(String username) throws Exception {
        LoginInfo loginInfo = loginInfoService.findNotDeletedByUsername(username);
        if(loginInfo==null){
            throw new Exception("未找到该账号，请确认后重试");
        }
        ImallForbiddenRecord imallForbiddenRecord = findByAccountId(loginInfo.getId());
        if(imallForbiddenRecord!=null){
            //拿到解封时间跟现在的时间对比,如果现在时间大于解封时间,允许登录
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date releaseDate = imallForbiddenRecord.getReleaseDate();
            int i = releaseDate.compareTo(new Date());
            if(i>0){
                throw new Exception("当前账号已被封禁,解封时间："+format.format(releaseDate));
            }else {
                AgencyBase agencyBase = agencyService.findById(loginInfo.getRelationId());
                agencyBase.setState(AgencyEnum.ENABLE.getState());
                agencyBaseYsService.update(agencyBase);
                projectInviteServiceYs.updateStatusByAgencyId(agencyBase.getId(),0);
                //解封时间到了,修改账号状态
                loginInfo.setDeleted(false);
                loginInfo.setState(AccountStateEnum.ENABLE.getState());
                imallForbiddenRecord.setDeleted(true);
                forbiddenRecordDao.update(imallForbiddenRecord);
                loginInfoService.update(loginInfo);
            }
        }
    }

    @Override
    public ImallForbiddenRecord findByAccountId(String accountId) {
        return forbiddenRecordDao.findByAccountId(accountId);
    }

    @Override
    public void deleteByAccountId(String accountId) {
        forbiddenRecordDao.deleteByAccountId(accountId);
    }

    @Override
    public Page findAccountsByDishonestyLevel(Page page, String dishonestyLevel) {
        List<ImallForbiddenRecordVO> list = forbiddenRecordDao.findAccountsByDishonestyLevel(page,dishonestyLevel);
        int count = forbiddenRecordDao.countAccountsByDishonestyLevel(dishonestyLevel);
        page.setResultList(list);
        page.page(count);
        return page;
    }

    @Override
    public Page<ImallForbiddenRecordVO> search(Page page, Map<String, Object> params) {
        List<ImallForbiddenRecord> imallForbiddenRecords = forbiddenRecordDao.queryForPage(page,params);
        List<ImallForbiddenRecordVO> imallForbiddenRecordVOs = new ArrayList<>();
        for (ImallForbiddenRecord imallForbiddenRecord : imallForbiddenRecords) {
            ImallForbiddenRecordVO imallForbiddenRecordVO = new ImallForbiddenRecordVO();
            BeanUtils.copyProperties(imallForbiddenRecord,imallForbiddenRecordVO);
            String relationId = imallForbiddenRecord.getLoginInfo().getRelationId();
            AgencyBase agencyBase = agencyService.findById(relationId);
            if(agencyBase != null) {
                imallForbiddenRecordVO.setName(agencyBase.getName());
            }
            imallForbiddenRecordVOs.add(imallForbiddenRecordVO);
        }
        int count = forbiddenRecordDao.queryForCount(params);
        page.page(count);
        page.setResultList(imallForbiddenRecordVOs);
        return page;
    }

    /**
     * 计算解封时间
     * @param forbiddenDuration
     * @return
     */
    private Date calculateReleaseDate(String forbiddenDuration){
        Date releaseDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(releaseDate);
        //三个月
        if(ImallConstant.FORBIDDEN_DURATION_1.equals(forbiddenDuration)){
            calendar.add(Calendar.MONTH,3);
        }
        //六个月
        if(ImallConstant.FORBIDDEN_DURATION_2.equals(forbiddenDuration)){
            calendar.add(Calendar.MONTH,6);
        }
        //一年
        if(ImallConstant.FORBIDDEN_DURATION_3.equals(forbiddenDuration)){
            calendar.add(Calendar.MONTH,12);
        }
        return calendar.getTime();
    }
}
