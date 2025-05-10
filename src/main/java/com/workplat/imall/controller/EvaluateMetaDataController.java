package com.workplat.imall.controller;

import com.google.common.collect.Maps;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.common.Constants;
import com.workplat.common.Page;
import com.workplat.imall.entity.evaluate.EvaluateDeductionMetadata;
import com.workplat.imall.entity.evaluate.EvaluateMetaData;
import com.workplat.imall.service.evaluate.EvaluateDeductionMetadataService;
import com.workplat.imall.service.evaluate.EvaluateMetaDataService;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName: EvaluateMetaDataController
 * @Description:
 * @Author: Yang Fan
 * @Date: 2021-07-15 10:58
 * @Version
 **/
@Controller
@RequestMapping(value = "/evaluate/metadata")
public class EvaluateMetaDataController extends BaseWebController {

    @Autowired
    private EvaluateMetaDataService evaluatemetadataservice;
    @Autowired
    EvaluateDeductionMetadataService deductionMetadataService;
    /**
     * 主页
     *
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/index")
    public String manage(Page page, HttpServletRequest request, Model model) {

        page.setPer(10);

        Map<String, Object> params = new HashMap<>(16);
        params.put("IS_deleted", false);
        String quotaName = request.getParameter("quotaName");
        if (StringUtils.isNotBlank(quotaName)) {
            params.put("like(quotaName)", "%" + quotaName + "%");
        }
        String evaluateType = request.getParameter("evaluateType");
        if (StringUtils.isNotBlank(evaluateType)) {
            params.put("evaluateType", evaluateType);
        }
        page.page(evaluatemetadataservice.countByEvaluateMetaData(params));
        List<EvaluateMetaData> evaluateMetaData = evaluatemetadataservice.pageByEvaluateMetaData(page, params);
        final List<EvaluateMetaData> collect = evaluateMetaData.stream().sorted(Comparator.comparing(EvaluateMetaData::getEvaluateType)).collect(Collectors.toList());


        //扣分事项
        Map<String, List<EvaluateDeductionMetadata>> deductionMetadataMap = Maps.newHashMap();

        collect.forEach(obj->{
            Map<String, Object> param = new HashMap<>(16);
            param.put("is_deleted", false);
            param.put("metaData.id",obj.getId());
            List<EvaluateDeductionMetadata> deductionMetadata = deductionMetadataService.queryForList(param);
            deductionMetadataMap.put(obj.getId(),deductionMetadata);
        });
        page.setResultList(collect);
        model.addAttribute("page", page);
        model.addAttribute("deductionMetadataMap",deductionMetadataMap);
        return "evalaute/evalaute_metadata_list";
    }

    /**
     * 添加窗口打开
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/addpage")
    public String itemToAdd(HttpServletRequest request, Model model) {
        return "evalaute/evalute_metadata_add";
    }

    /**
     * 保存评估元数据
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/add/json")
    @ResponseBody
    public GenericResult itemAdd(EvaluateMetaData evaluateMetaData, HttpServletRequest request, Model model) {
        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
//        String name = SecurityUtils.getLoginUser().getUser().getNickName();
        evaluateMetaData.setCreateBy(sessionModel.getName());
        evaluatemetadataservice.save(evaluateMetaData);
        return SuccessResult.create();
    }

    /**
     * 编辑评估元数据页面打开数据回填
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/editpage")
    public String itemToEdit(HttpServletRequest request, Model model) {
        String Id = request.getParameter("Id");
        EvaluateMetaData evaluateMetaData = evaluatemetadataservice.queryById(Id);
        model.addAttribute("evaluateMetaData", evaluateMetaData);
        return "evalaute/evalaute_metadata_edit";
    }

    /**
     * 更新评估元数据
     *
     * @param evaluateMetaData
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/edit/json")
    @ResponseBody
    public GenericResult itemEdit(EvaluateMetaData evaluateMetaData, HttpServletRequest request, Model model) {
        evaluatemetadataservice.update(evaluateMetaData);
        return SuccessResult.create();
    }

    /**
     * 删除评估元数据
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/delete")
    @ResponseBody
    public GenericResult itemDelete(HttpServletRequest request, Model model) {
        String Id = request.getParameter("delId");
        evaluatemetadataservice.delete(Id);
        return SuccessResult.create();
    }


}
