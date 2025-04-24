package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * 评价信息表
 */
@Entity
@Table(name = "imall_evalute_info")
public class EvaluateInfo extends BaseEntity {


    /**
     * 报名表
     */
    private String projectInviteId;

    /**
     * 综合评价
     */
    private String comprehensiveEvaluation;

    /**
     * 质量评价
     */
    private String qualityEvaluation;

    /**
     * 时限评价
     */
    private String timeLimitEvaluation;

    /**
     * 态度评价
     */
    private String attitudeEvaluation;

    /**
     * 收费评价
     */
    private String tollEvaluation;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 资质id
     */
    private AgencyQualification agencyQualification;

    @ManyToOne
    @JoinColumn(name = "agency_qualification_id")
    public AgencyQualification getAgencyQualification() {
        return agencyQualification;
    }

    public void setAgencyQualification(AgencyQualification agencyQualification) {
        this.agencyQualification = agencyQualification;
    }

    /**
     * 是否删除（1|是，0|否）
     */
    private Boolean deleted = false;

    @Column(name = "project_invite_id")
    public String getProjectInviteId() {
        return projectInviteId;
    }

    public void setProjectInviteId(String projectInviteId) {
        this.projectInviteId = projectInviteId;
    }

    @Column(name = "comprehensive_evaluation")
    public String getComprehensiveEvaluation() {
        return comprehensiveEvaluation;
    }

    public void setComprehensiveEvaluation(String comprehensiveEvaluation) {
        this.comprehensiveEvaluation = comprehensiveEvaluation;
    }

    @Column(name = "quality_evaluation")
    public String getQualityEvaluation() {
        return qualityEvaluation;
    }

    public void setQualityEvaluation(String qualityEvaluation) {
        this.qualityEvaluation = qualityEvaluation;
    }

    @Column(name = "time_limit_evaluation")
    public String getTimeLimitEvaluation() {
        return timeLimitEvaluation;
    }

    public void setTimeLimitEvaluation(String timeLimitEvaluation) {
        this.timeLimitEvaluation = timeLimitEvaluation;
    }

    @Column(name = "attitude_evaluation")
    public String getAttitudeEvaluation() {
        return attitudeEvaluation;
    }

    public void setAttitudeEvaluation(String attitudeEvaluation) {
        this.attitudeEvaluation = attitudeEvaluation;
    }

    @Column(name = "toll_evaluation")
    public String getTollEvaluation() {
        return tollEvaluation;
    }

    public void setTollEvaluation(String tollEvaluation) {
        this.tollEvaluation = tollEvaluation;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
