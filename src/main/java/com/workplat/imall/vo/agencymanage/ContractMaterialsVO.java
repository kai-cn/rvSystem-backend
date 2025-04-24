package com.workplat.imall.vo.agencymanage;

import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import lombok.Data;

import java.util.List;

/**
 * 上传合同材料附件
 */
@Data
public class ContractMaterialsVO {

    /**
     * 报名表的id
     */
     private String projectInviteId;

    /**
     * 项目id
     */
    private String projectId;

    /**
     * 生效时间
     */
    private String  effectTime;

    /**
     * 材料类型
     */
    private String materialType;

    /**
     * 具体的合同材料
     */
    List<ProjectAnnexVO>  projectAnnexVOS;

}
