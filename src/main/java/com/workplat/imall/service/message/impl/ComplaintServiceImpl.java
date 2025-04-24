package com.workplat.imall.service.message.impl;

import com.workplat.common.Page;
import com.workplat.imall.dao.message.ComplaintDao;
import com.workplat.imall.entity.message.Complaint;
import com.workplat.imall.service.message.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class ComplaintServiceImpl implements ComplaintService {

    @Autowired
    private ComplaintDao complaintDao;


    @Override
    public void saveComplaint(Complaint complaint) {
        complaintDao.save(complaint);
    }

    @Override
    public Complaint queryComplaint(Complaint complaint) {
        Map<String,Object> params = new HashMap<>();
        params.put("projectId",complaint.getProjectId());
        params.put("deleted",false);
        List<Complaint> complaints = complaintDao.queryForList(params);
        return complaints.size()==0?null:complaints.get(0);
    }

    @Override
    public Page<Complaint> complaintPage(Page page, Map<String, Object> params) {
        params.put("deleted",false);
        params.put("sort(createDate)", "desc");
        List<Complaint> complaints = complaintDao.queryForPage(page,params);
        Integer pageNum = complaintDao.queryForCount(params);
        page.setResultList(complaints);
        page.page(pageNum);
        return page;
    }

    @Override
    public void deleteComplaint(String complaintID) {
        Complaint complaint=complaintDao.findLoad(complaintID);
        complaint.setDeleted(true);
        complaintDao.update(complaint);
    }
}
