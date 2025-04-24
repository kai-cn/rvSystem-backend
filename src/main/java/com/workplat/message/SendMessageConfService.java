package com.workplat.message;

import com.workplat.common.Page;

import java.util.List;
import java.util.Map;

/**
 * @author zjf
 * @date 2020/7/24 11:36
 */
public interface SendMessageConfService {
    List<SendMessageConf> pageByItem(Page page, Map<String, Object> params);

    int countByItem(Map<String, Object> params);


    void save(SendMessageConf sendMessageConf);

    SendMessageConf findById(String itemId);

    void update(SendMessageConf sendMsg);

    void remove(String itemId);

    SendMessageConf findByItemName(String s);
}
