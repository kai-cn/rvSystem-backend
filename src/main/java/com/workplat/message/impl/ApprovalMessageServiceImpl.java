package com.workplat.message.impl;

import com.workplat.common.Page;
import com.workplat.message.*;
import com.workplat.message.ApprovalMessageService;
import com.workplat.message.vo.ApprovalMessageVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2019/3/6  19:13
 */
@Service
@Transactional
public class ApprovalMessageServiceImpl implements ApprovalMessageService {

    @Resource
    private ApprovalMessageDao approvalMessageDao;
    @Resource
    private ApprovalMessageTempleteDao approvalMessageTempleteDao;
    @Resource
    private ApprovalMessageInboxDao approvalMessageInboxDao;
    @Resource
    private ApprovalMessageSettingDao approvalMessageSettingDao;

    @Override
    public void addTemplete(ApprovalMessageTemplete templete) {
        approvalMessageTempleteDao.save(templete);
    }

    @Override
    public void updateTemplete(ApprovalMessageTemplete templete) {
        approvalMessageTempleteDao.update(templete);
    }

    @Override
    public ApprovalMessageTemplete findApprovalMessageTemplete(String id) {
        return approvalMessageTempleteDao.findLoad(id);
    }

    @Override
    public ApprovalMessageTemplete findApprovalMessageTempleteByCode(String code) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("code",code);
        List<ApprovalMessageTemplete> results = approvalMessageTempleteDao.queryForList(params);

        if(results.size() > 0){
            return results.get(0);
        }else{
            return null;
        }
    }

    @Override
    public List<ApprovalMessageTemplete> listTempletes(Page page, Map<String, Object> params) {
        return approvalMessageTempleteDao.queryForPage(page,params);
    }

    @Override
    public List<ApprovalMessageTemplete> listTempletes(Map<String, Object> params) {
        return approvalMessageTempleteDao.queryForList(params);
    }

    @Override
    public int countTempletes(Map<String, Object> params) {
        return approvalMessageTempleteDao.queryForCount(params);
    }

    @Override
    public void addMessage(ApprovalMessage message) {
        approvalMessageDao.save(message);
    }

    @Override
    public void updateApprvalMessage(ApprovalMessage message) {
        approvalMessageDao.update(message);
    }

    @Override
    public ApprovalMessage findApprovalMessage(String id) {
        return approvalMessageDao.findLoad(id);
    }

    @Override
    public Page<ApprovalMessage> listMessageByPage(Page page, Map<String, Object> params) {
        List<ApprovalMessage> list = approvalMessageDao.queryForPage(page,params);
        int count = approvalMessageDao.queryForCount(params);
        return new Page(page.getCurPage(),page.getPer(),count,list);
    }

    @Override
    public List<ApprovalMessage> listMessage(Map<String, Object> params) {
        return approvalMessageDao.queryForList(params);
    }


    @Override
    public void addApprovalMessageInbox(ApprovalMessageInbox inbox) {
        approvalMessageInboxDao.save(inbox);
    }

    @Override
    public void deleteApprovalMessageInbox(String id) {
        ApprovalMessageInbox approvalMessageInbox = approvalMessageInboxDao.findLoad(id);
        approvalMessageInbox.setDelete(true);
        approvalMessageInboxDao.update(approvalMessageInbox);
    }

    @Override
    public void updateApprovalMessageInfo(ApprovalMessageInbox inbox) {
        approvalMessageInboxDao.update(inbox);
    }

    @Override
    public void setReadMessage(String id) {
        ApprovalMessageInbox approvalMessageInbox = approvalMessageInboxDao.findLoad(id);
        approvalMessageInbox.setRead(true);
        approvalMessageInboxDao.update(approvalMessageInbox);
    }

    @Override
    public void setReadAllSiteMessage(String userId) {
        approvalMessageInboxDao.setReadAllSiteMessage(userId);
    }

    @Override
    public void updateRemindSign(String id) {
        approvalMessageInboxDao.updateRemindSign(id);
    }

    @Override
    public ApprovalMessageInbox findApprovalMessageInbox(String id) {
        return approvalMessageInboxDao.findLoad(id);
    }

    @Override
    public List<ApprovalMessageInbox> listMessageBox(Page page, Map<String, Object> params) {
        return approvalMessageInboxDao.queryForPage(page,params);
    }

    @Override
    public List<ApprovalMessageInbox> listMessageBox(Map<String, Object> params) {
        return approvalMessageInboxDao.queryForList(params);
    }

    @Override
    public int countMessageBox(Map<String, Object> params) {
        return approvalMessageInboxDao.queryForCount(params);
    }

    @Override
    public void addPersonalSetting(ApprovalMessageSetting setting) {
        approvalMessageSettingDao.merge(setting);
    }

    @Override
    public void deleteSetting(String id) {
        ApprovalMessageSetting setting = approvalMessageSettingDao.findLoad(id);
        approvalMessageSettingDao.remove(setting);
    }

    @Override
    public ApprovalMessageSetting findPersonalSetting(String userId, String templeteId,String requiredType) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("userId",userId);
        params.put("templete.id",templeteId);
        params.put("requiredType",requiredType);
        List<ApprovalMessageSetting> result = approvalMessageSettingDao.queryForList(params);

        if(result.size() > 0){
            return result.get(0);
        }else{
            return null;
        }
    }

    @Override
    public List<ApprovalMessageSetting> listSettings(Map<String, Object> params) {
        return approvalMessageSettingDao.queryForList(params);
    }

    @Override
    public boolean isSendMsg(String userId, String templeteId, String msgType) {
        ApprovalMessageSetting setting = findPersonalSetting(userId, templeteId, msgType);

        if(setting != null){
            return true;
        }

        return false;
    }

    @Override
    public List<ApprovalMessageVO> getMobilePage(Page page, String mobile, String code, String startTime, String endTime,String status) {
        return approvalMessageDao.getMobilePage(page, mobile, code, startTime, endTime,status);
    }

    @Override
    public Integer getMobileList(String mobile, String code, String startTime, String endTime,String status) {
        return approvalMessageDao.getMobileList(mobile, code, startTime, endTime,status);
    }

}
