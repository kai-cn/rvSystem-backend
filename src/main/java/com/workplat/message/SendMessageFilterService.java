package com.workplat.message;

import com.workplat.common.Page;
import com.workplat.message.vo.SendMessageFilterVO;

import java.util.List;
import java.util.Map;

/**
 * @author NIDAYANG
 * @ClassName SendMessageFilterService
 * @Description 发送短信过滤service层
 * @Date 2022/1/4 13:07
 * @Version 1.0.0
 **/
public interface SendMessageFilterService {

    /**
     * 根据部门id查询短信拦截的列表
     *
     * @param bureauId
     * @return
     */
    List<SendMessageFilterVO> queryForListByBureau(String bureauId, String businessName);

    /**
     * 查询列表
     *
     * @param params
     * @return
     */
    List<SendMessageFilter> queryForList(Map<String, Object> params);

    /**
     * 分页查询列表
     *
     * @param page
     * @param params
     * @return
     */
    List<SendMessageFilter> queryForPage(Page page, Map<String, Object> params);

    /**
     * 查询数量
     *
     * @param params
     * @return
     */
    int queryForCount(Map<String, Object> params);

    /**
     * 根据业务id查询SendMessageFilter
     *
     * @param businessId
     * @return
     */
    SendMessageFilter findByBusinessId(String businessId);

    /**
     * 查询单个数据
     *
     * @param id
     * @return
     */
    SendMessageFilter findById(String id);

    /**
     * 保存数据
     *
     * @param sendMessageFilter
     */
    void save(SendMessageFilter sendMessageFilter);

    /**
     * 删除记录
     *
     * @param sendMessageFilter
     */
    void delete(SendMessageFilter sendMessageFilter);

    /**
     * 绑定该部门下面所有的事项
     *
     * @param bureauId
     */
    void bindAll(String bureauId, String businessName);

    /**
     * 根据部门id取消拦截改部门下所有的事项
     *
     * @param bureauId
     */
    void unBindAll(String bureauId, String businessName);

}
