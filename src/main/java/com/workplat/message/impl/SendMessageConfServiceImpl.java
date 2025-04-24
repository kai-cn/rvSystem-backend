package com.workplat.message.impl;

import com.workplat.common.Page;
import com.workplat.message.SendMessageConf;
import com.workplat.message.SendMessageConfDao;
import com.workplat.message.SendMessageConfService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author zjf
 * @date 2020/7/24 11:37
 */
@Service
@Transactional
public class SendMessageConfServiceImpl implements SendMessageConfService {

    @Resource
    private SendMessageConfDao sendMessageConfDao;



    @Override
    public List<SendMessageConf> pageByItem(Page page, Map<String, Object> params) {
        List<SendMessageConf> sendMessageConfs = sendMessageConfDao.queryForPage(page,params);
        return sendMessageConfs;
    }

    @Override
    public int countByItem(Map<String, Object> params) {
        return sendMessageConfDao.queryForCount(params);
    }

    @Override
    public void save(SendMessageConf sendMessageConf) {

        sendMessageConfDao.save(sendMessageConf);
    }

    @Override
    public SendMessageConf findById(String itemId) {

        return sendMessageConfDao.findLoad(itemId);
    }

    @Override
    public void update(SendMessageConf sendMsg) {
        sendMessageConfDao.update(sendMsg);
    }

    @Override
    public void remove(String itemId) {

        SendMessageConf sendMessageConf = sendMessageConfDao.findLoad(itemId);
        sendMessageConf.setRemove(true);
        sendMessageConfDao.update(sendMessageConf);
    }

    @Override
    public SendMessageConf findByItemName(String s) {

        return sendMessageConfDao.findByItemName(s);
    }
}
