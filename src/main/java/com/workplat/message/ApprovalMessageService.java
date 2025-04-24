package com.workplat.message;

import com.workplat.common.Page;
import com.workplat.message.vo.ApprovalMessageVO;

import java.util.List;
import java.util.Map;

/**
 * @Descrption: 消息中心
 * @Author: zhanghui
 * @Data: 2019/3/6  19:12
 */
public interface ApprovalMessageService {

    /* ---------------- 模板管理 ---------------- */

    /**
     * 添加模板
     * @param templete
     */
    void addTemplete(ApprovalMessageTemplete templete);

    /**
     *
     * @param templete
     */
    void updateTemplete(ApprovalMessageTemplete templete);

    /**
     * 获取模板
     * @param id
     * @return
     */
    ApprovalMessageTemplete findApprovalMessageTemplete(String id);

    /**
     * 根据code获取模板
     * @param code
     * @return
     */
    ApprovalMessageTemplete findApprovalMessageTempleteByCode(String code);

    /**
     * 模板集合
     * @param page
     * @param params
     * @return
     */
    List<ApprovalMessageTemplete> listTempletes(Page page,Map<String,Object> params);

    /**
     * 模板集合
     * @param params
     * @return
     */
    List<ApprovalMessageTemplete> listTempletes(Map<String,Object> params);

    /**
     * 模板数量
     * @param params
     * @return
     */
    int countTempletes(Map<String,Object> params);


    /* ---------------- 消息管理 ---------------- */

    /**
     * 创建消息
     * @param message
     */
    void addMessage(ApprovalMessage message);

    /**
     * 修改消息
     * @param message
     */
    void updateApprvalMessage(ApprovalMessage message);

    /**
     * 查看消息
     * @param id
     * @return
     */
    ApprovalMessage findApprovalMessage(String id);

    /**
     * 消息列表（含分页）
     * @param page
     * @param params
     * @return
     */
    Page<ApprovalMessage> listMessageByPage(Page page, Map<String, Object> params);

    /**
     * 消息列表
     * @param params
     * @return
     */
    List<ApprovalMessage> listMessage(Map<String, Object> params);


    /* ---------------- 发送消息管理 ---------------- */

    /**
     * 发送消息
     * @param inbox
     */
    void addApprovalMessageInbox(ApprovalMessageInbox inbox);

    /**
     * 删除消息
     * @param id
     */
    void deleteApprovalMessageInbox(String id);

    /**
     * 更新消息表
     * @param inbox
     */
    void updateApprovalMessageInfo(ApprovalMessageInbox inbox);

    /**
     * 设置消息已读
     * @param id
     */
    void setReadMessage(String id);

    /**
     * 设置有所站内消息已读
     * @param userId
     */
    void setReadAllSiteMessage(String userId);

    /**
     * 更新消息提醒状态
     * @param id
     */
    void updateRemindSign(String id);

    /**
     * 获取收件消息
     * @param id
     * @return
     */
    ApprovalMessageInbox findApprovalMessageInbox(String id);

    /**
     * 获取消息列表（分页）
     * @param page
     * @param params
     * @return
     */
    List<ApprovalMessageInbox> listMessageBox(Page page,Map<String,Object> params);

    /**
     * 获取消息列表
     * @param params
     * @return
     */
    List<ApprovalMessageInbox> listMessageBox(Map<String,Object> params);

    /**
     * 消息数量
     * @param params
     * @return
     */
    int countMessageBox(Map<String,Object> params);

    /* ---------------- 个人消息配置管理 ---------------- */

    /**
     * 添加个人消息设置
     * @param setting
     */
    void addPersonalSetting(ApprovalMessageSetting setting);

    /**
     * 删除设置信息
     * @param id
     */
    void deleteSetting(String id);

    /**
     * 获取个人消息设置
     * @param userId
     * @param templeteId
     */
    ApprovalMessageSetting findPersonalSetting(String userId,String templeteId,String requiredType);

    /**
     * 加载个人配置信息
     * @param params
     * @return
     */
    List<ApprovalMessageSetting> listSettings(Map<String,Object> params);


    /**
     * 判断是否需要发送消息-根据个人设置决定
     * @param userId
     * @param templeteId
     * @param msgType
     * @return
     */
    boolean isSendMsg(String userId,String templeteId,String msgType);

    /**
     * 消息发送审计查询
     */
    List<ApprovalMessageVO> getMobilePage(Page page, String mobile, String code, String startTime, String endTime,String status);

    Integer getMobileList(String mobile, String code, String startTime, String endTime,String status);
}
