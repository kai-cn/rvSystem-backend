package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.dao.MessageFileDao;
import com.workplat.approval.imall.entity.ImallMessageFile;
import com.workplat.approval.imall.service.MessageFileServiceYs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
public class MessageFileServiceYsImpl implements MessageFileServiceYs {

    @Autowired
    private MessageFileDao messageFileDao;

    @Override
    public void save(ImallMessageFile messageFile) {
        messageFileDao.save(messageFile);
    }

    @Override
    public ImallMessageFile findById(String id) {
        return messageFileDao.findLoad(id);
    }

    @Override
    public void delete(ImallMessageFile file) {
        messageFileDao.remove(file);
    }
}
