package com.workplat.imall.vo;

import lombok.Data;

import javax.validation.Valid;
import java.util.List;

/**
 * 保存资质集合
 */
@Data
public class AgencyQualificationVOS {

    /**
     * 机构id
     */
    private String agencyId;

    @Valid
    private List<AgencyQualificationVO> agencyQualificationVOS;

}
