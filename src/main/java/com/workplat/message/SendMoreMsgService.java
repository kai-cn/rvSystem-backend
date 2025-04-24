package com.workplat.message;

import com.workplat.common.Page;

import java.util.List;
import java.util.Map;

/**
 * @author zhangjiafeng
 * @date 2020/9/11 16:36
 */
public interface SendMoreMsgService {
    List<SendMoreMsg> pageByItem(Page page, Map<String, Object> params);

    int countByItem(Map<String, Object> params);


    void save(SendMoreMsg sendMessageConf);

    SendMoreMsg findById(String itemId);

    void update(SendMoreMsg sendMsg);

    void remove(String itemId);

    SendMoreMsg findByItemName(String s);

    List<SendMoreMsg> findByBusinessName(String s);

    List<SendMoreMsg> findBylicenseName(String licenseName);
}
