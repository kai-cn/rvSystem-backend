package com.workplat.imall.vo.manage;

import com.workplat.imall.entity.AgencyAnnex;
import com.workplat.imall.entity.AgencyMaterialDirectory;
import com.workplat.imall.vo.AgencyAnnexVO;
import lombok.Data;

import java.util.List;

@Data
public class BaseInfoVO {

    private String id;
    //对应事项id
    private String baseInfoId;
    //对应目录
    private AgencyMaterialDirectory agencyMaterialDirectory;
    //目录所包含文件
    private List<AgencyAnnexVO> agencyAnnexes;
    //对应文件数量
    private Integer agencyAnnexeNum;
}
