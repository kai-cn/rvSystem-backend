package com.workplat.imall.service;

import com.workplat.imall.entity.AgencyQualityAudit;

public interface AgencyQualityAuditService {

    /**
     * 审核通过
     * @param agencyQualityAudit entity
     */
    void approval(AgencyQualityAudit agencyQualityAudit);

    /**
     * 驳回申请
     * @param agencyQualityAudit entity
     */
    void failed(AgencyQualityAudit agencyQualityAudit);

    /**
     * 资质过期
     * @param agencyQualityAudit entity
     */
    void expired(AgencyQualityAudit agencyQualityAudit);

    /**
     * 资质停用
     * @param agencyQualityAudit entity
     */
    void deactivated(AgencyQualityAudit agencyQualityAudit);

    AgencyQualityAudit findById(String id);

    void review(AgencyQualityAudit agencyQualityAudit, int flag);

}
