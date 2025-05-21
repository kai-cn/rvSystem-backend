package com.workplat.imall.vo;

import com.workplat.imall.vo.login.LoginInfoVO;
import lombok.Data;

import javax.validation.Valid;
import java.util.List;

@Data
public class RegisterVO {

    @Valid
    private AgencyBaseVO agencyBaseVO;
    @Valid
    private List<AgencyQualificationVO> agencyQualificationVOS;
    @Valid
    private List<AuthPersonnelVO> authPersonnelVOS;
    @Valid
    private LoginInfoVO loginInfoVO;
    @Valid
    private List<TechnicianPersonnelVO> techPersonnelVOS;

}
