package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 法律事项关系表
 */
@Entity
@Table(name = "imall_law_relation")
public class LawRelation extends BaseEntity {

    /**
     * 中介事项
     */
    private String agencyItemId;


    /**
     * 法律依据
     */
    private String policyBasisId;

    @Column(name = "agency_item_id")
    public String getAgencyItemId() {
        return agencyItemId;
    }

    public void setAgencyItemId(String agencyItemId) {
        this.agencyItemId = agencyItemId;
    }

    @Column(name = "policy_basis_id")
    public String getPolicyBasisId() {
        return policyBasisId;
    }

    public void setPolicyBasisId(String policyBasisId) {
        this.policyBasisId = policyBasisId;
    }
}
