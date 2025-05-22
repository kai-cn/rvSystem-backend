package com.workplat.approval.imall.service;

import com.workplat.approval.imall.entity.ImallMessageInfo;
import com.workplat.approval.imall.vo.ImallMessageInfoVo;
import com.workplat.approval.imall.vo.ImallMessagePageVO;
import com.workplat.common.Page;
import com.workplat.nosql.entity.FileEntity;
import net.sf.json.JSONArray;

import java.util.Map;

public interface MessageInfoServiceYs {
    /**
     * 消息记录首页
     *
     * @param page
     * @param receiverName
     * @param content
     * @return
     */
    Page<ImallMessageInfoVo> list(Page page, String receiverName, String content, String sender);

    /**
     * 收件箱首页
     *
     * @param page
     * @param senderName 发送者姓名
     * @param content    消息内容
     * @return
     */
    Page<ImallMessageInfoVo> listInbox(Page page, String senderName, String content, String receiverId);

    /**
     * 查找中介超市所有用户 用于下拉框
     *
     * @return
     */
    JSONArray queryUserMap(String userType);

    /**
     * 消息记录保存
     *
     * @param imallMessageInfoVo
     */
    void save(ImallMessageInfoVo imallMessageInfoVo);

    /**
     * 通过id查找消息记录
     *
     * @param messageInfoId
     * @return
     */
    ImallMessageInfo loadMessageInfoById(String messageInfoId);

    /**
     * 上传附件
     *
     * @param messageId
     * @param fileId
     * @return
     */
    FileEntity saveUpload(String messageId, String fileId);

    /**
     * 删除附件
     *
     * @param fileIds
     * @return
     */
    JSONArray deleteUpload(String fileIds);

    /**
     * 通过接收者id获取消息列表
     *
     * @param receiverId
     * @return
     */
    ImallMessagePageVO listByReceiverId(String receiverId, ImallMessagePageVO imallMessagePageVO);

    Boolean updateStatusById(String id);

    Map<String, Object> getUnreadCount(String receiverId);

    boolean updateStatusByReceiverId(String receiverId);

    /**
     * 保存消息，返回id
     * @param imallMessageInfo
     * @return
     */
    String saveInfo(ImallMessageInfo imallMessageInfo);
}
