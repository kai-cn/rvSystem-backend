package com.workplat.approval.imall.entity;

import com.workplat.approval.entity.BaseEntity;
import com.workplat.imall.entity.Qualification;

import javax.persistence.*;

/**
 * 资质等级定义实体(对接省级中介超市)
 */
@Entity
@Table(name = "imall_quality_level_define")
public class ImallQualityLevel extends BaseEntity {
    /**
     * 资质等级名称
     */
    private String qualityLevelName;

    /**
     * 资质等级编码
     */
    private String qualityLevelCode;

    /**
     * 资质
     */
    private Qualification qualification;

    @Column(name = "quality_level_name")
    public String getQualityLevelName() {
        return qualityLevelName;
    }

    public void setQualityLevelName(String qualityLevelName) {
        this.qualityLevelName = qualityLevelName;
    }

    @Column(name = "quality_level_code")
    public String getQualityLevelCode() {
        return qualityLevelCode;
    }

    public void setQualityLevelCode(String qualityLevelCode) {
        this.qualityLevelCode = qualityLevelCode;
    }

    @ManyToOne
    @JoinColumn(name = "quality_id")
    public Qualification getQualification() {
        return qualification;
    }

    public void setQualification(Qualification qualification) {
        this.qualification = qualification;
    }
}
