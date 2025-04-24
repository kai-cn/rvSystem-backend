package com.workplat.imall.controller;

import com.google.common.collect.Maps;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.common.Constants;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.ThemeCatalogItem;
import com.workplat.imall.entity.evaluate.CommonEvaluate;
import com.workplat.imall.entity.evaluate.CommonEvaluateDeduction;
import com.workplat.imall.entity.evaluate.EvaluateDeductionMetadata;
import com.workplat.imall.entity.evaluate.EvaluateMetaData;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.ThemeCatalogItemService;
import com.workplat.imall.service.evaluate.*;
import com.workplat.imall.utils.ListPageUtil;
import com.workplat.imall.vo.evalaute.AgencyBaseDataVO;
import com.workplat.imall.vo.evalaute.AgencyBaseEvaluateVo;
import com.workplat.imall.vo.evalaute.CommonEvaluateVo;
import com.workplat.imall.vo.evalaute.EvaluateMetaDataListVo;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName: IndustryEvaluateController
 * @Description:行业主管评价
 * @Author: Yang Fan
 * @Date: 2021-09-16 17:52
 * @Version
 **/
@Controller
@RequestMapping(value = "/evaluate/industry")
public class IndustryEvaluateController extends BaseWebController {
    @Autowired
    private EvaluateMetaDataService evaluateMetaDataService;
    @Autowired
    private CommonEvaluateService commonEvaluateService;
    @Autowired
    private ThemeCatalogItemService themeCatalogItemService;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    EvaluateConfService evaluateConfService;
    @Autowired
    EvaluateDeductionMetadataService evaluateDeductionMetadataService;
    @Autowired
    CommonEvaluateDeductionService commonEvaluateDeductionService;

    @RequestMapping(value = "/list")
    public String onlineDeclareIndex(Model model, HttpServletRequest request) {

        String evaluateType = request.getParameter("evaluateType");
        model.addAttribute("evaluateType", evaluateType);
        return "/evalaute/Industry_upervisor_list";
    }

    /**
     * 等待评价
     *
     * @param page
     * @param model
     * @param request
     * @return
     */
    @RequestMapping(value = "/await/list")
    public String awaitEvaluateList(Page page, Model model, HttpServletRequest request) {
        page.setPer(15);

        String name = request.getParameter("name");
        String evaluateType = request.getParameter("evaluateType");
        String agencyType = request.getParameter("agencyType");


        Map<String, Object> params = Maps.newHashMap();
        // 主题必填
        params.put("catalog_id", "bfa81c06ffffffff9e54dee400000003");


        if (StringUtils.isNotEmpty(evaluateType)) {
            params.put("evaluateType", evaluateType);
        }

        List type = new ArrayList();



        //所有机构
        Map<String, Object> param = Maps.newHashMap();
        param.put("catalog_id", "bfa81c06ffffffff9e54dee400000003");

        if (StringUtils.isNotEmpty(agencyType)) {
            param.put("agency.agencyType", agencyType);
        }else {
            type.add("建设单位");
            type.add("null");
            param.put("notin(agency.agencyType)", type);
        }

        if (StringUtils.isNotEmpty(name)) {
            param.put("like(agency.name)", "%" + name + "%");
        }
        //所有机构
        List<ThemeCatalogItem> themeCatalogItems = themeCatalogItemService.queryForList(param);
        //已评价机构
        Map<String, Object> map = Maps.newHashMap();
        map.put("evaluateType",evaluateType);
        List<CommonEvaluate> commonEvaluates = commonEvaluateService.queryForList(map);
        //已评价机构id
        List<String> AgencyBaseIds = new ArrayList<>();
        commonEvaluates.forEach(o -> AgencyBaseIds.add(o.getAgencyBase().getId()));
        //待评价=所有机构-已评价机构
        themeCatalogItems = themeCatalogItems.stream()
                .filter(obj -> !AgencyBaseIds.contains(obj.getAgency().getId())).collect(Collectors.toList());
        //分页
        List<ThemeCatalogItem> pageLimit = ListPageUtil.getPageLimit(themeCatalogItems, page.getCurPage(), page.getPer());
        //封装数据
        List<AgencyBaseDataVO> agencyBaseDataVOS = new ArrayList<>();
        pageLimit.forEach(obj -> {
            AgencyBaseDataVO vo = new AgencyBaseDataVO();
            vo.setId(obj.getAgency().getId());
            vo.setName(obj.getAgency().getName());
            vo.setFaren(obj.getAgency().getFaren());
            vo.setRegCapital(obj.getAgency().getRegCapital());
            vo.setOwnerRating(0.0);
            agencyBaseDataVOS.add(vo);
        });
        page.page(themeCatalogItems.size());
        page.setResultList(agencyBaseDataVOS);
        model.addAttribute("page", page);
        model.addAttribute("evaluateType", evaluateType);

        return "/evalaute/await_list";
    }


    /**
     * 已评价
     *
     * @param page
     * @param model
     * @param request
     * @return
     */
    @RequestMapping(value = "/already/list")
    public String lastEvaluteList(Page page, Model model, HttpServletRequest request) {
        page.setPer(15);

        String name = request.getParameter("name");
        String evaluateType = request.getParameter("evaluateType");
        Map<String, Object> params = Maps.newHashMap();
        String agencyType = request.getParameter("agencyType");
        if (StringUtils.isNotEmpty(name)) {
            params.put("name",name);
        }
        // 主题必填
        params.put("catalog_id", "bfa81c06ffffffff9e54dee400000003");

        if (StringUtils.isNotEmpty(evaluateType)) {
            params.put("evaluateType", evaluateType);
        }

        if (StringUtils.isNotEmpty(agencyType)) {
            params.put("agencyType", agencyType);
        }
        List<CommonEvaluate> commonEvaluates = commonEvaluateService.pageByCommonEvaluateItem(page, params);
        // 总数
        int count = commonEvaluateService.countByCommonEvaluate(params);
        page.page(count);

        List<AgencyBaseDataVO> agencyBaseDataVOS = new ArrayList<>();
        commonEvaluates.forEach(obj -> {
            AgencyBaseDataVO vo = new AgencyBaseDataVO();
            vo.setId(obj.getAgencyBase().getId());
            vo.setName(obj.getAgencyBase().getName());
            vo.setFaren(obj.getAgencyBase().getFaren());
            vo.setRegCapital(obj.getAgencyBase().getRegCapital());
            int byEvaluateScore = commonEvaluateService.findByEvaluateScore(obj.getId());
            vo.setOwnerRating((double) byEvaluateScore);
            agencyBaseDataVOS.add(vo);
        });
        agencyBaseDataVOS.sort(Comparator.comparing(AgencyBaseDataVO::getOwnerRating).reversed());
        page.setResultList(agencyBaseDataVOS);
        model.addAttribute("evaluateType", evaluateType);

        model.addAttribute("page", page);
        return "/evalaute/already_list";
    }

    /**
     * 添加窗口打开
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/save/page")
    public String itemToAdd(HttpServletRequest request, Model model) {
        String agencyId = request.getParameter("agencyId");
        String evaluateType = request.getParameter("evaluateType");
        //元指标信息
        List<EvaluateMetaDataListVo> evaluateMetaDataListVos = new ArrayList<>();
        Map<String, Object> map = new HashMap<>(16);
        model.addAttribute("evaluateType", evaluateType);
        map.put("is_deleted", false);
        if (StringUtils.isNotBlank(evaluateType)) {
            map.put("evaluateType", evaluateType);
        }
        List<EvaluateMetaData> evaluateMetaData = evaluateMetaDataService.queryForList(map);
        evaluateMetaData.forEach(e -> {
            EvaluateMetaDataListVo evaluateMetaDataListVo = new EvaluateMetaDataListVo();
            evaluateMetaDataListVo.setId(e.getId());
            evaluateMetaDataListVo.setQuotaName(e.getQuotaName());
            evaluateMetaDataListVo.setDescribe(e.getDescribe());
            evaluateMetaDataListVo.setScore(e.getScore());
            //扣分元数据
            Map<String, Object> prams = new HashMap<>(16);
            prams.put("metaData.id", e.getId());
            final List<EvaluateDeductionMetadata> deductionMetadata = evaluateDeductionMetadataService.queryForList(prams);
            evaluateMetaDataListVo.setDeductionMetadata(deductionMetadata);
            evaluateMetaDataListVos.add(evaluateMetaDataListVo);
        });
        //机构信息
        AgencyBase agencyBase = agencyService.findById(agencyId);
        AgencyBaseEvaluateVo agencyBaseEvaluateVo = new AgencyBaseEvaluateVo();
        agencyBaseEvaluateVo.setId(agencyId);
        agencyBaseEvaluateVo.setName(agencyBase.getName());
        agencyBaseEvaluateVo.setAgencyType(agencyBase.getAgencyType());
        agencyBaseEvaluateVo.setShxydm(agencyBase.getShxydm());
        agencyBaseEvaluateVo.setUnitType("企业");
        agencyBaseEvaluateVo.setFaren(agencyBase.getFaren());
        agencyBaseEvaluateVo.setRegCapital(agencyBase.getRegCapital());
        agencyBaseEvaluateVo.setBusinessScope(agencyBase.getBusinessScope());
        agencyBaseEvaluateVo.setEvaluator("");
        agencyBaseEvaluateVo.setValidityDate(agencyBase.getValidityDate());
        agencyBaseEvaluateVo.setValidityEndDate(agencyBase.getValidityEndDate());
        model.addAttribute("agencyBase", agencyBaseEvaluateVo);
        model.addAttribute("evaluate", evaluateMetaDataListVos);
        return "evalaute/evalaute_save";
    }

    /**
     * 保存评价信息
     *
     * @param
     * @param model
     * @param request
     * @return
     */
    @RequestMapping(value = "/save/evalute")
    @ResponseBody
    public GenericResult saveEvalute(Model model, HttpServletRequest request) {
        try {
            String evaluateType = request.getParameter("evaluateType");
            String[] deductions = request.getParameterValues("deduction");
            String agencyId = request.getParameter("agencyId");

            List<EvaluateDeductionMetadata> dedudatas = new ArrayList<>();
            if (deductions != null) {
                //机构
                AgencyBase agencyBase = agencyService.findById(agencyId);
                //获取到扣分的集合
                for (String deduction : deductions) {
                    EvaluateDeductionMetadata dedu = evaluateDeductionMetadataService.queryById(deduction);
                    dedudatas.add(dedu);
                    //保存
                    CommonEvaluateDeduction comm = new CommonEvaluateDeduction();
                    comm.setAgencyBase(agencyBase);
                    comm.setMetaData(dedu.getMetaData());
                    comm.setDeductionMetadata(dedu);
                    commonEvaluateDeductionService.save(comm);
                }
            }

            Map<String, Object> map = new HashMap<>(16);
            map.put("is_deleted", false);
            if (StringUtils.isNotBlank(evaluateType)) {
                map.put("evaluateType", evaluateType);
            }
            SessionModel sessionModel = (SessionModel) getHttpServletRequest().getSession().getAttribute(Constants.RISEUSER);
            CommonEvaluateVo vo = new CommonEvaluateVo();
            vo.setAgencyBaseId(agencyId);
            vo.setEvaluator(sessionModel.getName());
            vo.setEvaluatorMobile(sessionModel.getMobile());
            vo.setEvaluateType(evaluateType);
            //封装的评价
            List<EvaluateMetaDataListVo> data = new ArrayList<>(16);
            List<EvaluateMetaData> evaluateMetaData = evaluateMetaDataService.queryForList(map);
            evaluateMetaData.forEach(i -> {
                String score = request.getParameter(i.getId());
                EvaluateMetaDataListVo v = new EvaluateMetaDataListVo();
                v.setId(i.getId());
                if (!StringUtils.isEmpty(score)) {
                    if (Integer.parseInt(score)>i.getScore()){
                        v.setActualScore(Double.valueOf(i.getScore()));
                    }
                    if (Integer.parseInt(score)<0){
                        v.setActualScore(0.00);
                    }
                    v.setActualScore(Double.valueOf(score));
                } else {
                    //扣分计算
                    final int sum = dedudatas.stream().filter(o -> o.getMetaData().getId().equals(i.getId())).mapToInt(EvaluateDeductionMetadata::getScore).sum();
                    final int num = i.getScore() - sum;
                    v.setActualScore((double) num);
                }
                data.add(v);
            });
            vo.setEvaluateMetaDataListVoList(data);
            commonEvaluateService.save(vo);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 添加窗口打开
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/show/page")
    public String showpage(HttpServletRequest request, Model model) {
        String agencyId = request.getParameter("agencyId");
        String evaluateType = request.getParameter("evaluateType");
        //元指标信息
        List<EvaluateMetaDataListVo> evaluateMetaDataListVos = new ArrayList<>();
        Map<String, Object> map = new HashMap<>(16);
        model.addAttribute("evaluateType", evaluateType);
        map.put("is_deleted", false);
        if (StringUtils.isNotBlank(agencyId)) {
            map.put("agency_id", agencyId);
        }
        if (StringUtils.isNotBlank(evaluateType)) {
            map.put("evaluate_type", evaluateType);
        }
        List<EvaluateMetaDataListVo> byAgencyScore = commonEvaluateService.findByAgencyScore(map);
        //查询对应的扣分项
        Map<String, Object> params = new HashMap<>(16);
        params.put("agencyBase.id",agencyId);
        final List<CommonEvaluateDeduction> deductions = commonEvaluateDeductionService.queryForList(params);

        //扣分情况
        byAgencyScore.forEach(obj->{
            List<EvaluateDeductionMetadata> deductionMetadata = new ArrayList<>();
            deductions.stream().filter(o -> o.getMetaData().getId().equals(obj.getId())).forEach(o->{
                deductionMetadata.add(o.getDeductionMetadata());
            });
            obj.setDeductionMetadata(deductionMetadata);
        });
        //机构信息
        AgencyBase agencyBase = agencyService.findById(agencyId);
        model.addAttribute("agencyBase", agencyBase);
        model.addAttribute("evaluate", byAgencyScore);
        return "evalaute/evalaute_show";
    }

}
