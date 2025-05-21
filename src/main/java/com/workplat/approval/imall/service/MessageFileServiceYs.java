package com.workplat.approval.imall.service;

import com.workplat.approval.imall.entity.ImallMessageFile;
import com.workplat.approval.imall.vo.ImallMessageFileVO;

import java.util.List;

public interface MessageFileServiceYs {

    /**
     * 保存消息文件
     * @param messageFile
     */
    void save(ImallMessageFile messageFile);

    /**
     * 根据id查找
     * @param id
     * @return
     */
    ImallMessageFile findById(String id);

    /**
     * 删除消息文件
     * @param file
     */
    void delete(ImallMessageFile file);

    List<ImallMessageFileVO> findByMessageId(List<String> messageIds);
}
