package com.workplat.web.api;

import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.web.entity.ProjectTempSel;
import com.workplat.web.service.ProjectTempSelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SpecialProjectApi Description
 *
 * @author Alec
 * @date 2023-03-20 9:41
 */
@RestController
@RequestMapping(value = "/api/imall/projectYs/select")
public class SpecialProjectApi {

    @Autowired
    private ProjectTempSelService projectTempSelService;

    @CrossOrigin
    @GetMapping(value = "/project")
    public GenericResult projectSelect(@RequestParam String projectId, @RequestParam String agencyId)
    {

        List<ProjectTempSel> list = projectTempSelService.list();
        SuccessResult successResult = SuccessResult.create();
        successResult.setData(list);
        successResult.put("message", "设置成功!");
        return successResult;
    }

    @CrossOrigin
    @GetMapping(value = "/reProject")
    public GenericResult projectSelect(@RequestParam String projectId)
    {
        SuccessResult successResult = SuccessResult.create();
        if(null != projectId && !"".equals(projectId))
        {
            projectTempSelService.delete(projectId);
        }
        successResult.put("message", "移除成功!");
        return successResult;
    }

}
