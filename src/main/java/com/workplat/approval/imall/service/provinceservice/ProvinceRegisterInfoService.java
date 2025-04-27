package com.workplat.approval.imall.service.provinceservice;

import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.restapi.model.GenericResult;

public interface ProvinceRegisterInfoService {

    GenericResult createPurDeptArchives(AgencyRegisterBase agencyRegisterBase);
}
