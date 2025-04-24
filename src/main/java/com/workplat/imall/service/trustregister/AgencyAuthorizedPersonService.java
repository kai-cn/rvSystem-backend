package com.workplat.imall.service.trustregister;

import com.workplat.imall.entity.trustregister.AgencyAuthorizedPerson;

import java.util.List;
import java.util.Map;

public interface AgencyAuthorizedPersonService {


    void save(AgencyAuthorizedPerson agencyAuthorizedPerson);

    List<AgencyAuthorizedPerson> queryForList(Map<String,Object> param);

    List<AgencyAuthorizedPerson> queryByAgencyId(String AgencyId);

    void delete(AgencyAuthorizedPerson agencyAuthorizedPerson);


}
