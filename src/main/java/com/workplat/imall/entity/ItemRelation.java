package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 中介服务与事项的关系表
 */
@Entity
@Table(name = "imall_item_relation")
public class ItemRelation extends BaseEntity {

    /**
     * 中介事项
     */
    private String agencyItemId;

    /**
     * 行政事项
     */
    private String powerBusinessId;

    @Column(name = "agency_item_id")
    public String getAgencyItemId() {
        return agencyItemId;
    }

    public void setAgencyItemId(String agencyItemId) {
        this.agencyItemId = agencyItemId;
    }

    @Column(name = "power_business_id")
    public String getPowerBusinessId() {
        return powerBusinessId;
    }

    public void setPowerBusinessId(String powerBusinessId) {
        this.powerBusinessId = powerBusinessId;
    }
}
