package com.workplat.approval.imall.service.impl;

import com.ruoyi.common.utils.SecurityUtils;
import com.workplat.approval.file.service.FileEntityService;
import com.workplat.approval.imall.constant.ImallConstant;
import com.workplat.approval.imall.dao.MessageInfoDao;
import com.workplat.approval.imall.entity.ImallMessageFile;
import com.workplat.approval.imall.entity.ImallMessageInfo;
import com.workplat.approval.imall.service.MessageFileServiceYs;
import com.workplat.approval.imall.service.MessageInfoServiceYs;
import com.workplat.approval.imall.vo.ImallMessageFileVO;
import com.workplat.approval.imall.vo.ImallMessageInfoVo;
import com.workplat.approval.imall.vo.ImallMessagePageVO;
import com.workplat.approval.plat.utils.YsSmsTool;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.utils.constant.TimeConf;
import com.workplat.nosql.entity.FileEntity;
import net.sf.json.JSONArray;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Transactional
@Service
public class MessageInfoServiceYsImpl implements MessageInfoServiceYs {


    @Autowired
    private MessageInfoDao messageInfoDao;
    @Autowired
    FileEntityService fileEntityService;
    @Autowired
    MessageFileServiceYs messageFileServiceYs;
    @Autowired
    AgencyService agencyService;
    @Autowired
    private YsSmsTool ysSmsTool;

    @Override
    public Page<ImallMessageInfoVo> list(Page page, String receiverName, String content, String sender) {
        Map<String, Object> param = new HashMap<>();
        //查询条件
        if (StringUtils.isNotBlank(receiverName)) {
            param.put("receiverName", receiverName);
        }
        if (StringUtils.isNotBlank(sender)) {
            param.put("sender", sender);
        }
        if (StringUtils.isNotBlank(content)) {
            param.put("content", content);
        }
        String agencyId = SecurityUtils.getLoginUser().getUser().getAgencyId();
        param.put("senderId", agencyId);
        List<ImallMessageInfoVo> list = messageInfoDao.list(param, page);
        if (!list.isEmpty()) {
            List<String> messageIds = list.stream().map(ImallMessageInfoVo::getId).collect(Collectors.toList());
            List<ImallMessageFileVO> messageFilesVOidList = messageFileServiceYs.findByMessageId(messageIds);
            Map<String, List<ImallMessageFileVO>> map = messageFilesVOidList.stream().collect(Collectors.groupingBy(ImallMessageFileVO::getMessageId));
            list = list.stream().peek(item -> item.setMessageFiles(map.get(item.getId()))).collect(Collectors.toList());
        }
        int count = messageInfoDao.listCount(param);
        page.setResultList(list);
        page.page(count);
        return page;
    }

    @Override
    public Page<ImallMessageInfoVo> listInbox(Page page, String senderName, String content, String receiverId) {
        Map<String, Object> param = new HashMap<>();
        //查询条件
        if (StringUtils.isNotBlank(receiverId)) {
            param.put("receiverId", receiverId);
        }
        if (StringUtils.isNotBlank(senderName)) {
            param.put("like(senderName)", "%" + senderName + "%");
        }
        if (StringUtils.isNotBlank(content)) {
            param.put("like(content)", "%" + content + "%");
        }
        param.put("sort(status)", "asc");
        param.put("sort(createDate)", "desc");
        List<ImallMessageInfo> imallMessageInfos = messageInfoDao.queryForPage(page, param);
        List<ImallMessageInfoVo> list = new ArrayList<>();
        for (ImallMessageInfo imallMessageInfo : imallMessageInfos) {
            ImallMessageInfoVo imallMessageInfoVo = new ImallMessageInfoVo();
            BeanUtils.copyProperties(imallMessageInfo, imallMessageInfoVo);
            imallMessageInfoVo.setSender(imallMessageInfo.getSenderName());
            SimpleDateFormat ytsGeneralTwentyFourFormat = TimeConf.YTS_GENERAL_TWENTY_FOUR_FORMAT;
            imallMessageInfoVo.setCreateDate(ytsGeneralTwentyFourFormat.format(imallMessageInfo.getCreateDate()));
            list.add(imallMessageInfoVo);
        }
        int count = messageInfoDao.queryForCount(param);
        page.setResultList(list);
        page.page(count);
        return page;
    }

    @Override
    public JSONArray queryUserMap(String userType) {
        return messageInfoDao.queryUser(userType);
    }

    @Override
    public void save(ImallMessageInfoVo imallMessageInfoVo) {
        //多个接收者用","分隔开
        List<String> receiverIdArr = imallMessageInfoVo.getReceiverId();
        if (receiverIdArr != null && !receiverIdArr.isEmpty()) {
            /*String[] receiverIdArr;
            if(receiverIds.contains(",")) {
                receiverIdArr = receiverIds.split(",");
            } else {
                receiverIdArr = new String[]{receiverIds};
            }*/
            receiverIdArr = receiverIdArr.stream().distinct().collect(Collectors.toList());
            //发送者为当前登录人
            String agencyName = SecurityUtils.getLoginUser().getAgencyName();
            String agencyId = SecurityUtils.getLoginUser().getUser().getAgencyId();
            if(StringUtils.isBlank(agencyName)) {
                AgencyBase agencyBase = agencyService.findById(agencyId);
                agencyName = agencyBase.getName();
            }
            List<ImallMessageInfo> list = new ArrayList<>();
            //放到list中后批量保存
            for (String s : receiverIdArr) {
                ImallMessageInfo imallMessageInfo = new ImallMessageInfo();
                imallMessageInfo.setCreateDate(new Date());
                imallMessageInfo.setContent(imallMessageInfoVo.getContent());
                imallMessageInfo.setReceiverId(s);
                imallMessageInfo.setSenderName(agencyName);
                imallMessageInfo.setSenderId(agencyId);
                imallMessageInfo.setStatus(ImallConstant.MESSAGE_STATE_0);
                imallMessageInfo.setState(ImallConstant.MESSAGE_STATE_0);
                list.add(imallMessageInfo);
            }
            messageInfoDao.saveAll(list);
        }
    }

    @Override
    public ImallMessageInfo loadMessageInfoById(String messageInfoId) {
        return messageInfoDao.findLoad(messageInfoId);
    }

    @Override
    public FileEntity saveUpload(String messageId, String fileId) {
        FileEntity fileEntity = fileEntityService.findById(fileId);
        ImallMessageInfo messageInfo = messageInfoDao.findLoad(messageId);
        ImallMessageFile messageFile = new ImallMessageFile();
        messageFile.setFileId(fileEntity.getId());
        messageFile.setFileName(fileEntity.getFileName());
        messageFile.setMessageInfo(messageInfo);
        messageFileServiceYs.save(messageFile);

        return fileEntity;
    }

    @Override
    public JSONArray deleteUpload(String fileIds) {
        JSONArray array = new JSONArray();
        String[] fileId = fileIds.split(",");

        for (String id : fileId) {
            ImallMessageFile file = messageFileServiceYs.findById(id);
            fileEntityService.delete(file.getFileId());
            messageFileServiceYs.delete(file);
            array.add(id);
        }
        return array;
    }

    @Override
    public ImallMessagePageVO listByReceiverId(String receiverId, ImallMessagePageVO imallMessagePageVO) {
        Map<String, Object> param = new HashMap<>();
        param.put("receiverId", receiverId);
        param.put("sort(createDate)", "desc");
        if (imallMessagePageVO.getContent() != null) {
            param.put("like(content)", "%" + imallMessagePageVO.getContent() + "%");
        }
        param.put("state", "0");
        int count = messageInfoDao.queryForCount(param);
        List<ImallMessageInfo> imallMessageInfoList = messageInfoDao.queryForPage(imallMessagePageVO, param);
        imallMessagePageVO.setResultList(imallMessageInfoList);
        imallMessagePageVO.page(count);
        return imallMessagePageVO;
    }

    @Override
    public Boolean updateStatusById(String id) {
        int i = messageInfoDao.updateStatusById(id);
        if (i > 0) {
            return true;
        }
        return false;
    }

    @Override
    public Map<String, Object> getUnreadCount(String receiverId) {
        Map<String, Object> param = new HashMap<>();
        param.put("receiverId", receiverId);
        //状态为未读
        param.put("status", ImallConstant.MESSAGE_STATE_0);
        Map<String, Object> result = new HashMap<>();
        result.put("count", messageInfoDao.queryForCount(param));
        return result;
    }

    @Override
    public boolean updateStatusByReceiverId(String receiverId) {
        int i = messageInfoDao.updateStatusByReceiverId(receiverId);
        if (i > 0) {
            return true;
        }
        return false;
    }

    @Override
    public String saveInfo(ImallMessageInfo imallMessageInfo) {
        imallMessageInfo.setCreateDate(new Date());
        imallMessageInfo.setStatus(ImallConstant.MESSAGE_STATE_0);
        imallMessageInfo.setState(ImallConstant.MESSAGE_STATE_0);
        messageInfoDao.save(imallMessageInfo);
        return imallMessageInfo.getId();
    }
}
