package com.workplat.web.service;

import com.workplat.web.entity.ProjectTempSel;

import java.util.List;

/**
 * ProjectTempSelService Description
 *
 * @author Alec
 * @date 2023-03-20 14:39
 */
public interface ProjectTempSelService {

    void delete(String id);

    void save(ProjectTempSel entity);

    void update(ProjectTempSel entity);

    ProjectTempSel getById(String id);

    List<ProjectTempSel> list();
}
