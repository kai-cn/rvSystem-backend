package com.workplat.imall.service.message;

import com.workplat.common.Page;
import com.workplat.imall.entity.message.Complaint;

import java.util.Map;

public interface ComplaintService {

    void saveComplaint(Complaint complaint);

    Complaint queryComplaint(Complaint complaint);

    Page<Complaint> complaintPage(Page page, Map<String,Object> params);

    void deleteComplaint(String complaintID);

}
