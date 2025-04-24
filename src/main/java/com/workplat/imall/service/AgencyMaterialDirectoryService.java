package com.workplat.imall.service;

import com.workplat.imall.entity.AgencyMaterialDirectory;

import java.util.List;
import java.util.Map;

public interface AgencyMaterialDirectoryService {

    List<AgencyMaterialDirectory> findList(Map<String,Object> params);

    AgencyMaterialDirectory findById(String id);

}
