package com.workplat.imall.controller;

import com.workplat.approval.base.SessionModel;
import com.workplat.common.Constants;
import com.workplat.imall.entity.evaluate.EvaluateDeductionMetadata;
import com.workplat.imall.entity.evaluate.EvaluateMetaData;
import com.workplat.imall.service.evaluate.EvaluateDeductionMetadataService;
import com.workplat.imall.service.evaluate.EvaluateMetaDataService;
import com.workplat.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: EvaluateDeductionMetadataController
 * @Description:扣分项
 * @Author: Yang Fan
 * @Date: 2021-09-18 17:09
 * @Version
 **/
@Controller
@RequestMapping(value = "/evaluate/deduction")
public class EvaluateDeductionMetadataController {

    @Autowired
    EvaluateDeductionMetadataService evaluateDeductionMetadataService;
    @Autowired
    EvaluateMetaDataService evaluateMetaDataService;
    /**
     * 添加窗口打开
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/addpage")
    public String deductionAddPage(HttpServletRequest request, Model model) {
        String metadata_id = request.getParameter("metadata_id");
        String deductionid = request.getParameter("deductionid");
        if (StringUtils.isNotEmpty(deductionid)){
            EvaluateDeductionMetadata metadata = evaluateDeductionMetadataService.queryById(deductionid);
            model.addAttribute("metadata",metadata);
        }
        model.addAttribute("metadata_id",metadata_id);
        return "evalaute/deduction_add";
    }


    /**
     * 保存扣分元数据
     * @param metadata
     * @param request
     * @return
     */
    @RequestMapping(value = "/add/deduction")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addQuota(EvaluateDeductionMetadata metadata, HttpServletRequest request) {

        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        metadata.setCreateBy(sessionModel.getName());
        String metadata_id = request.getParameter("metadata_id");
        String deductionid = request.getParameter("deductionid");

        EvaluateMetaData evaluateMetaData = evaluateMetaDataService.queryById(metadata_id);
        metadata.setMetaData(evaluateMetaData);
        if (StringUtils.isNotEmpty(deductionid)){
            metadata.setId(deductionid);
            evaluateDeductionMetadataService.update(metadata);
        }else {
            evaluateDeductionMetadataService.save(metadata);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

}
