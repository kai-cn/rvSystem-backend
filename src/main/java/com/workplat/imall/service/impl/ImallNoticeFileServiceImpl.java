package com.workplat.imall.service.impl;

import com.workplat.imall.dao.ImallNoticeFileDao;
import com.workplat.imall.entity.ImallNoticeFile;
import com.workplat.imall.service.ImallNoticeFileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/2/21 14:00
 * Description:
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class ImallNoticeFileServiceImpl implements ImallNoticeFileService {

    @Resource
    ImallNoticeFileDao noticeFileDao;

    @Override
    public void save(ImallNoticeFile noticeFile) {
        noticeFileDao.save(noticeFile);
    }

    @Override
    public ImallNoticeFile loadFileById(String id) {
        return noticeFileDao.findLoad(id);
    }

    @Override
    public void delete(ImallNoticeFile file) {
        noticeFileDao.remove(file);
    }
}
