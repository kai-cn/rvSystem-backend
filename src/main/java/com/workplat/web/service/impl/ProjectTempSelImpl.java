package com.workplat.web.service.impl;

import com.workplat.web.dao.ProjectTempSelDao;
import com.workplat.web.entity.ProjectTempSel;
import com.workplat.web.service.ProjectTempSelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ProjectTempSelImpl Description
 *
 * @author Alec
 * @date 2023-03-20 14:41
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class ProjectTempSelImpl implements ProjectTempSelService {

    @Autowired
    private ProjectTempSelDao projectTempSelDao;

    @Override
    public void delete(String id) {
        ProjectTempSel temp = getById(id);
        if(null != id)
        {
            projectTempSelDao.remove(temp);
        }
    }

    @Override
    public void save(ProjectTempSel entity) {
        projectTempSelDao.save(entity);
    }

    @Override
    public void update(ProjectTempSel entity) {
        projectTempSelDao.update(entity);
    }

    @Override
    public ProjectTempSel getById(String id) {
        return projectTempSelDao.findLoad(id);
    }

    @Override
    public List<ProjectTempSel> list() {
        Map<String,Object> params = new HashMap<>(1);
        params.put("sqlstring", "invitedid is not null");
        return projectTempSelDao.queryForList(params);
    }
}
