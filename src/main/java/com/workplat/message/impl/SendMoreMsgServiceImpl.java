package com.workplat.message.impl;

import com.workplat.common.Page;
import com.workplat.message.SendMoreMsg;
import com.workplat.message.SendMoreMsgDao;
import com.workplat.message.SendMoreMsgService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author zhangjiafeng
 * @date 2020/9/11 16:42
 */
@Service
@Transactional
public class SendMoreMsgServiceImpl implements SendMoreMsgService {

    @Resource
    private SendMoreMsgDao sendMoreMsgDao;


    @Override
    public List<SendMoreMsg> pageByItem(Page page, Map<String, Object> params) {
        List<SendMoreMsg> sendMessageConfs = sendMoreMsgDao.queryForPage(page,params);
        return sendMessageConfs;
    }

    @Override
    public int countByItem(Map<String, Object> params) {
        return sendMoreMsgDao.queryForCount(params);
    }

    @Override
    public void save(SendMoreMsg sendMessageConf) {

        sendMoreMsgDao.save(sendMessageConf);
    }

    @Override
    public SendMoreMsg findById(String itemId) {

        return sendMoreMsgDao.findLoad(itemId);
    }

    @Override
    public void update(SendMoreMsg sendMsg) {
        sendMoreMsgDao.update(sendMsg);
    }

    @Override
    public void remove(String itemId) {

        SendMoreMsg sendMessageConf = sendMoreMsgDao.findLoad(itemId);
        sendMessageConf.setRemove(true);
        sendMoreMsgDao.update(sendMessageConf);
    }

    @Override
    public SendMoreMsg findByItemName(String s) {

        return sendMoreMsgDao.findByItemName(s);
    }

    @Override
    public List<SendMoreMsg> findByBusinessName(String s) {

        return sendMoreMsgDao.findByBusinessName(s);
    }

    @Override
    public List<SendMoreMsg> findBylicenseName(String licenseName) {

        return sendMoreMsgDao.findBylicenseName(licenseName);
    }
}
