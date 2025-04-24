package com.workplat.imall.service;

import com.workplat.common.Page;
import com.workplat.imall.entity.ImallNotice;

import java.util.List;
import java.util.Map;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/2/20 16:11
 * Description:
 */
public interface ImallNoticeService {
    List<ImallNotice> listNotice(Page page, Map<String, Object> params);

    int countNotice(Map<String, Object> params);

    void save(ImallNotice imallNotice);

    ImallNotice loadNoticeById(String noticeId);

    void update(ImallNotice notice);

    List<ImallNotice> queryForPage(Page page, Map<String, Object> params);

    int queryForCount(Map<String, Object> params);
}
