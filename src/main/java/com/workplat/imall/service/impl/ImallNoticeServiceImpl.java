package com.workplat.imall.service.impl;

import com.workplat.common.Page;
import com.workplat.imall.dao.ImallNoticeDao;
import com.workplat.imall.entity.ImallNotice;
import com.workplat.imall.service.ImallNoticeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/2/20 16:11
 * Description:
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class ImallNoticeServiceImpl implements ImallNoticeService {

    @Resource
    ImallNoticeDao noticeDao;

    @Override
    public List<ImallNotice> listNotice(Page page, Map<String, Object> params) {
        return noticeDao.queryForPage(page, params);
    }

    @Override
    public int countNotice(Map<String, Object> params) {
        return noticeDao.queryForCount(params);
    }

    @Override
    public void save(ImallNotice imallNotice) {
        noticeDao.save(imallNotice);
    }

    @Override
    public ImallNotice loadNoticeById(String noticeId) {
        return noticeDao.findLoad(noticeId);
    }

    @Override
    public void update(ImallNotice notice) {
        noticeDao.update(notice);
    }

    @Override
    public List<ImallNotice> queryForPage(Page page, Map<String, Object> params) {
        return noticeDao.queryForPage(page, params);
    }

    @Override
    public int queryForCount(Map<String, Object> params) {
        return noticeDao.queryForCount(params);
    }
}
