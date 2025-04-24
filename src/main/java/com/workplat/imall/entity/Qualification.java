package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.List;

/**
 * @Descrption:资质类别
 * @Author: zhuxiao
 * @Data: 2020/1/9 10:45
 */
@Entity
@Table(name = "imall_qualification_info")
public class Qualification extends BaseEntity {

    /**
     * 资质名称
     */
    private String qualityName;

    /**
     * 资质图标（fileId）
     */
    private String catalogImage;

    /**
     * 选中的资质图标（fileId）
     */
    private String selectImage;

    /**
     * 资质关联部门
     */
    private String deptId;

    /**
     * 资质部门名称
     */
    private String deptName;

    /**
     * 排序
     */
    private String sort;

    /**
     * 资质层级代码（0001 0001 0001）
     */
    private String levelCode;

    /**
     * 资质编码（省系统）
     */
    private String qualityCode;

    /**
     * 层级
     */
    private Integer level = 0;

    /**
     * 是否为第一级
     */
    private Boolean levelOne = false;

    /**
     * 是否删除（1|是，0|否）
     */
    private Boolean deleted = false;


    /**
     * 资质说明
     */
    private String requireExplain;



    /**
     * 事项
     */
    List<AgencyItem> agencyItems;

    @Column(name = "quality_name")
    public String getQualityName() {
        return qualityName;
    }

    public void setQualityName(String qualityName) {
        this.qualityName = qualityName;
    }

    @Column(name = "catalog_image")
    public String getCatalogImage() {
        return catalogImage;
    }

    public void setCatalogImage(String catalogImage) {
        this.catalogImage = catalogImage;
    }

    @Column(name = "dept_id")
    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    @Column(name = "dept_name")
    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    @Column(name = "sort")
    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    @Column(name = "level_code")
    public String getLevelCode() {
        return levelCode;
    }

    public void setLevelCode(String levelCode) {
        this.levelCode = levelCode;
    }

    @Column(name = "q_level")
    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    @Column(name = "is_level_one")
    public Boolean getLevelOne() {
        return levelOne;
    }

    public void setLevelOne(Boolean levelOne) {
        this.levelOne = levelOne;
    }

    @Column(name = "is_delete")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Column(name = "select_image")
    public String getSelectImage() {
        return selectImage;
    }

    public void setSelectImage(String selectImage) {
        this.selectImage = selectImage;
    }

    @Column(name = "require_explain")
    public String getRequireExplain() {
        return requireExplain;
    }

    public void setRequireExplain(String requireExplain) {
        this.requireExplain = requireExplain;
    }


    @OneToMany(mappedBy = "qualification",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    public List<AgencyItem> getAgencyItems() {
        return agencyItems;
    }

    public void setAgencyItems(List<AgencyItem> agencyItems) {
        this.agencyItems = agencyItems;
    }

    @Column(name = "quality_code")
    public String getQualityCode() {
        return qualityCode;
    }

    public void setQualityCode(String qualityCode) {
        this.qualityCode = qualityCode;
    }
}
