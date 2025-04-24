package com.workplat.message;

import com.workplat.approval.dao.BaseDao;
import com.workplat.common.Page;
import com.workplat.message.vo.ApprovalMessageInboxVO;
import com.workplat.message.vo.ApprovalMessageVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author chenk
 * @Discription:
 * @date 2019/2/19.
 */
@Repository
public class ApprovalMessageDao extends BaseDao<ApprovalMessage> {

	public List<ApprovalMessageVO> getMobilePage(Page page, String mobile, String code, String startTime, String endTime, String status) {
		String sql = "SELECT x.*,smi.* \n" +
				"FROM (\n" +
				"         SELECT *\n" +
				"         FROM (\n" +
				"                  SELECT ROWNUM AS\n" +
				"                             rn,\n" +
				"                         t.*\n" +
				"                  FROM (\n" +
				"                           SELECT a.*\n" +
				"                           FROM (\n" +
				"                                    SELECT sm.id as smid,sm.code as smcode,sm.createtime as smct\n" +
				"                                    FROM sys_message sm\n" +
				"                                ) a\n" +
				"                      where smid in(select SYS_MSG_ID from SYS_MESSAGE_INBOX where 1=1\n";
		if (StringUtils.isNotBlank(mobile)) {
			sql += " and contact = '" + mobile + "'\n ";
		}
		if (StringUtils.isNotBlank(code)) {
			sql += " and smcode = '" + code + "'\n ";
		}
		if (StringUtils.isNotBlank(startTime)) {
			sql += "and smct >= to_date('" + startTime + " 00:00:00','yyyy-mm-dd hh24:mi:ss')\n ";
		}
		if (StringUtils.isNotBlank(endTime)) {
			sql += "and smct <= to_date('" + endTime + " 23:59:59','yyyy-mm-dd hh24:mi:ss')\n ";
		}
		if (StringUtils.isNotBlank(status)) {
			sql += " and status = '" + status + "'\n ";
		}
		sql += " )order by smct desc\n" +
				"                       ) t\n" +
				"              ) q\n" +
				"         WHERE\n" +
				"\trn <= " + (page.getCurPage() * page.getPer()) + "  \n" +
				"\tAND rn > " + (page.getCurPage() - 1) * page.getPer() + "\n" +
				"     ) x , sys_message_inbox smi\n" +
				"where smi.SYS_MSG_ID = x.smid \n";
		if (StringUtils.isNotBlank(mobile)) {
			sql += " and contact = '" + mobile + "'\n ";
		}
		if (StringUtils.isNotBlank(code)) {
			sql += " and smcode = '" + code + "'\n ";
		}
		if (StringUtils.isNotBlank(startTime)) {
			sql += "and smct >= to_date('" + startTime + " 00:00:00','yyyy-mm-dd hh24:mi:ss')\n ";
		}
		if (StringUtils.isNotBlank(endTime)) {
			sql += "and smct <= to_date('" + endTime + " 23:59:59','yyyy-mm-dd hh24:mi:ss')\n ";
		}
		if (StringUtils.isNotBlank(status)) {
			sql += " and status = '" + status + "'\n ";
		}
		sql += "order by rn asc";


		List<ApprovalMessageVO> result = new ArrayList<>();
		Query query = em.createNativeQuery(sql);
		List ApprovalMessageVOS = query.getResultList();
		String messageId = "";
		for (Object o : ApprovalMessageVOS) {
			Object[] objs = (Object[]) o;
			ApprovalMessageVO amVO = new ApprovalMessageVO();
			List<ApprovalMessageInboxVO> approvalMessageInboxVOS = new ArrayList<>();
			ApprovalMessageInboxVO messageInboxVO = new ApprovalMessageInboxVO();
			if (!messageId.equals(objs[1])) {
				messageId = objs[1] + "";
				amVO.setSmcode(objs[2] == null ? "" : (String) objs[2]);
				amVO.setSmct(objs[3] == null ? new Date() : new Date(((java.sql.Timestamp) objs[3]).getTime()));
				messageInboxVO.setSmimc(objs[9] == null ? "" : objs[9].toString());
				messageInboxVO.setSmirn(objs[14] == null ? "" : objs[14].toString());
				messageInboxVO.setSmict(objs[5] == null ? "" : objs[5].toString());
				messageInboxVO.setSmist(objs[15] == null ? "" : objs[15].toString());
				messageInboxVO.setSmity(objs[16] == null ? "" : objs[16].toString());
				messageInboxVO.setSmifm(objs[8] == null ? "" : objs[8].toString());
				approvalMessageInboxVOS.add(messageInboxVO);
				amVO.setInbox(approvalMessageInboxVOS);
			} else {
				amVO.setSmcode(objs[2] == null ? "" : (String) objs[2]);
				amVO.setSmct(objs[3] == null ? new Date() : new Date(((java.sql.Timestamp) objs[3]).getTime()));
				messageInboxVO.setSmimc(objs[9] == null ? "" : objs[9].toString());
				messageInboxVO.setSmirn(objs[14] == null ? "" : objs[14].toString());
				messageInboxVO.setSmict(objs[5] == null ? "" : objs[5].toString());
				messageInboxVO.setSmist(objs[15] == null ? "" : objs[15].toString());
				messageInboxVO.setSmity(objs[16] == null ? "" : objs[16].toString());
				messageInboxVO.setSmifm(objs[8] == null ? "" : objs[8].toString());
				approvalMessageInboxVOS.add(messageInboxVO);
				amVO.setInbox(approvalMessageInboxVOS);
			}
			result.add(amVO);
		}
		return result;
	}


	public Integer getMobileList(String mobile, String code, String startTime, String endTime, String status) {
		String sql = "SELECT\n" +
				"\tcount( * ) \n" +
				"FROM (SELECT a.*\n" +
				"                           FROM (\n" +
				"                                    SELECT sm.id as smid,sm.code as smcode,sm.createtime as smct\n" +
				"                                    FROM sys_message sm where 1=1\n";
		if (StringUtils.isNotBlank(code)) {
			sql += " and sm.code = '" + code + "'\n ";
		}
		if (StringUtils.isNotBlank(startTime)) {
			sql += "and sm.createtime >= to_date('" + startTime + " 00:00:00','yyyy-mm-dd hh24:mi:ss')\n ";
		}
		if (StringUtils.isNotBlank(endTime)) {
			sql += "and sm.createtime <= to_date('" + endTime + " 23:59:59','yyyy-mm-dd hh24:mi:ss')\n ";
		}
		sql += ") a\n" +
				"  where smid in(select SYS_MSG_ID from SYS_MESSAGE_INBOX smi where 1=1\n";
		if (StringUtils.isNotBlank(mobile)) {
			sql += " and smi.contact = '" + mobile + "'\n ";
		}

		if (StringUtils.isNotBlank(status)) {
			sql += " and smi.status = '" + status + "'\n ";
		}
		sql += " ))\n" +
				"WHERE\n" +
				"\t1 = 1";
		Object count = em.createNativeQuery(sql).getSingleResult();
		return Integer.valueOf(count.toString());
	}
}


