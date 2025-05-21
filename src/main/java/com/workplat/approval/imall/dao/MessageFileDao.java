package com.workplat.approval.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.imall.entity.ImallMessageFile;
import com.workplat.approval.imall.vo.ImallMessageFileVO;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class MessageFileDao extends BaseDao<ImallMessageFile> {
    public List<ImallMessageFileVO> findByMessageId(List<String> messageIds) {
        StringBuilder sb = new StringBuilder();
        String sql = "select id, FILE_NAME, FILE_ID, MESSAGE_ID from IMALL_MESSAGE_FILE where MESSAGE_ID in ('" + String.join("','", messageIds) + "')";
        sb.append(sql);
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        List<ImallMessageFileVO> messageFileVOS = new ArrayList<>();
        for (Object result : resultList) {
            ImallMessageFileVO messageFileVO = new ImallMessageFileVO();
            Object[] objs = (Object[]) result;
            messageFileVO.setId(objs[0] == null ? "" : objs[0].toString());
            messageFileVO.setFileName(objs[1] == null ? "" : objs[1].toString());
            messageFileVO.setFileId(objs[2] == null ? "" : objs[2].toString());
            messageFileVO.setMessageId(objs[3] == null ? "" : objs[3].toString());
            messageFileVOS.add(messageFileVO);
        }
        return messageFileVOS;
    }
}
