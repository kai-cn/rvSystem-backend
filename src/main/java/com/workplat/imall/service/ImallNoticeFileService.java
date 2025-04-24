package com.workplat.imall.service;

import com.workplat.imall.entity.ImallNoticeFile;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/2/21 14:00
 * Description:
 */
public interface ImallNoticeFileService {
    void save(ImallNoticeFile noticeFile);

    ImallNoticeFile loadFileById(String id);

    void delete(ImallNoticeFile file);
}
