package com.workplat.message;

import com.google.common.collect.Lists;
import com.workplat.approval.dao.BaseDao;
import com.workplat.message.vo.SendMessageFilterVO;
import com.workplat.utils.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author NIDAYANG
 * @ClassName SendMessageFilterDao
 * @Description
 * @Date 2022/1/4 13:06
 * @Version 1.0.0
 **/
@Repository
public class SendMessageFilterDao extends BaseDao<SendMessageFilter> {

    /**
     * 根据部门编号查询事项列表
     *
     * @param bureauId
     * @return
     */
    public List<SendMessageFilterVO> queryForListByBureau(String bureauId, String businessName) {
        String sql = "select yw.YW_NAME               as ywName,\n" +
                "       ql.QL_KIND               as qlKind,\n" +
                "       yw.IDDEPT_YW_INF         as ywId,\n" +
                "       msgFilter.id             as msgFilterId,\n" +
                "       NVL2(msgFilter.id, 1, 0) as isBind\n" +
                "from CONF_DEPT_YW_INF yw\n" +
                "         inner join CONF_DEPT_QL_INF ql on yw.DEPT_QL_ID = ql.IDDEPT_QL_INF\n" +
                "         left join SEND_MESSAGE_FILTER msgFilter on yw.IDDEPT_YW_INF = msgFilter.YW_ID\n" +
                "where yw.UPDATE_TYPE <> 3\n" +
                "  and ql.UPDATE_TYPE <> 3\n" +
                "  and ql.IS_SYS_HANDLE = 1\n" +
                "  and ql.DEPT_ID = ?";
        if (StringUtils.isNotEmpty(businessName)) {
            sql += (" and yw.YW_NAME like '%" + businessName + "%'");
        }
        List resultList = em.createNativeQuery(sql).setParameter(1, bureauId).getResultList();
        List<SendMessageFilterVO> sendMessageFilterVOS = Lists.newArrayList();
        for (Object o : resultList) {
            Object[] objs = (Object[]) o;
            SendMessageFilterVO sendMessageFilterVO = new SendMessageFilterVO();
            sendMessageFilterVO.setYwName(objs[0].toString());
            sendMessageFilterVO.setQlKind(objs[1].toString());
            sendMessageFilterVO.setYwId(objs[2].toString());
            sendMessageFilterVO.setFilterId(objs[3] == null ? "" : objs[3].toString());
            sendMessageFilterVO.setIsBind("1".equals(objs[4].toString()) ? true : false);
            sendMessageFilterVOS.add(sendMessageFilterVO);
        }
        return sendMessageFilterVOS;
    }
}