package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.List;

/**
 * @Descrption:中介机构上传附件材料目录
 * @Author: zhuxiao
 * @Data: 2020/1/9 15:36
 */
@Entity
@Table(name = "baseInfo_directory")
public class BaseInfoDirectory extends BaseEntity {
    //对应事项id
    private String baseInfoId;
    //对应目录
    private AgencyMaterialDirectory agencyMaterialDirectory;
    //目录所包含文件
    private List<AgencyAnnex> agencyAnnexes;

    @Column(name = "baseInfo_Id")
    public String getBaseInfoId() {
        return baseInfoId;
    }

    public void setBaseInfoId(String baseInfoId) {
        this.baseInfoId = baseInfoId;
    }

    @OneToMany(mappedBy = "baseInfoDirectory", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    public List<AgencyAnnex> getAgencyAnnexes() {
        return agencyAnnexes;
    }

    public void setAgencyAnnexes(List<AgencyAnnex> agencyAnnexes) {
        this.agencyAnnexes = agencyAnnexes;
    }

    @OneToOne
    @JoinColumn(name = "material_id")
    public AgencyMaterialDirectory getAgencyMaterialDirectory() {
        return agencyMaterialDirectory;
    }

    public void setAgencyMaterialDirectory(AgencyMaterialDirectory agencyMaterialDirectory) {
        this.agencyMaterialDirectory = agencyMaterialDirectory;
    }
}
