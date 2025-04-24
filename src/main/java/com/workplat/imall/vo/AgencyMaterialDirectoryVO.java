package com.workplat.imall.vo;

import lombok.Data;

import java.util.List;

@Data
public class AgencyMaterialDirectoryVO {

    /**
     * 目录id（不是关系表的id！）
     */
    private String id;

    /**
     * 材料集合
     */
    List<AgencyAnnexVO> agencyAnnexVOS;

    /**
     * 关系表的id
     */
    private String baseInfoDirectoryId;

    @Override
    public String toString() {
        return "{" +
                "id='" + id + '\'' +
                ", agencyAnnexVOS=" + agencyAnnexVOS +
                '}';
    }
}
