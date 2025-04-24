package com.workplat.message.impl;

import com.workplat.common.Page;
import com.workplat.message.SendMessageFilter;
import com.workplat.message.SendMessageFilterDao;
import com.workplat.message.SendMessageFilterService;
import com.workplat.message.vo.SendMessageFilterVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author NIDAYANG
 * @ClassName SendMessageFilterServiceImpl
 * @Description
 * @Date 2022/1/4 13:10
 * @Version 1.0.0
 **/
@Service
@Transactional
public class SendMessageFilterServiceImpl implements SendMessageFilterService {

    @Autowired
    private SendMessageFilterDao sendMessageFilterDao;


    @Override
    public List<SendMessageFilterVO> queryForListByBureau(String bureauId, String businessName) {
        return sendMessageFilterDao.queryForListByBureau(bureauId, businessName);
    }

    @Override
    public List<SendMessageFilter> queryForList(Map<String, Object> params) {
        return sendMessageFilterDao.queryForList(params);
    }

    @Override
    public List<SendMessageFilter> queryForPage(Page page, Map<String, Object> params) {
        return sendMessageFilterDao.queryForPage(page, params);
    }

    @Override
    public int queryForCount(Map<String, Object> params) {
        return sendMessageFilterDao.queryForCount(params);
    }

    @Override
    public SendMessageFilter findByBusinessId(String businessId) {
        Map<String, Object> params = new HashMap<>();
        params.put("ywId", businessId);
        List<SendMessageFilter> sendMessageFilters = sendMessageFilterDao.queryForList(params);
        if (!CollectionUtils.isEmpty(sendMessageFilters)) {
            return sendMessageFilters.get(0);
        }
        return null;
    }

    @Override
    public SendMessageFilter findById(String id) {
        return sendMessageFilterDao.findLoad(id);
    }

    @Override
    public void save(SendMessageFilter sendMessageFilter) {
        sendMessageFilterDao.save(sendMessageFilter);
    }

    @Override
    public void delete(SendMessageFilter sendMessageFilter) {
        sendMessageFilterDao.remove(sendMessageFilter);
    }

    @Override
    public void bindAll(String bureauId, String businessName) {
        List<SendMessageFilterVO> sendMessageFilterVOS = sendMessageFilterDao.queryForListByBureau(bureauId, businessName);
        //未拦截的数据集合
        List<SendMessageFilterVO> unBindCollection = sendMessageFilterVOS.stream().filter(s -> s.getIsBind() == false).collect(Collectors.toList());
        for (SendMessageFilterVO sendMessageFilterVO : unBindCollection) {
            SendMessageFilter sendMessageFilter = new SendMessageFilter();
            sendMessageFilter.setYwId(sendMessageFilterVO.getYwId());
            sendMessageFilterDao.save(sendMessageFilter);
        }
    }

    @Override
    public void unBindAll(String bureauId, String businessName) {
        List<SendMessageFilterVO> sendMessageFilterVOS = sendMessageFilterDao.queryForListByBureau(bureauId, businessName);
        //查询已拦截的数据集合
        List<SendMessageFilterVO> bindCollection = sendMessageFilterVOS.stream().filter(s -> s.getIsBind() == true).collect(Collectors.toList());
        for (SendMessageFilterVO sendMessageFilterVO : bindCollection) {
            SendMessageFilter sendMessageFilter = sendMessageFilterDao.findLoad(sendMessageFilterVO.getFilterId());
            sendMessageFilterDao.remove(sendMessageFilter);
        }
    }

}

