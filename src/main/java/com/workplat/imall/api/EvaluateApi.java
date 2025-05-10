package com.workplat.imall.api;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.entity.GlobalDictionary;
import com.workplat.approval.manage.system.DictionaryService;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.evaluate.CommonEvaluate;
import com.workplat.imall.entity.evaluate.EvaluateConf;
import com.workplat.imall.entity.evaluate.EvaluateMetaData;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.ThemeCatalogItemService;
import com.workplat.imall.service.evaluate.CommonEvaluateService;
import com.workplat.imall.service.evaluate.EvaluateConfService;
import com.workplat.imall.service.evaluate.EvaluateMetaDataService;
import com.workplat.imall.utils.ListPageUtil;
import com.workplat.imall.vo.evalaute.*;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.DateTimeUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName: EvaluateApi
 * @Description:中介超市评价接口
 * @Author: Yang Fan
 * @Date: 2021-07-19 16:32
 * @Version v1.0.0
 **/
@Api(tags = "中介超市评价接口")
@RestController
@RequestMapping(value = "/api/evaluate")
@CrossOrigin
public class EvaluateApi extends BaseWebController {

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
    private DictionaryService dictionaryService;

    @ApiOperation(value = "1.获取评价机构信息及评分内容")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "agencyId", value = "中介机构id", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "evaluateType", value = "评价类型(业主评价,行业主管,工改办)", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "account", value = "评价账号", required = false, dataType = "String", paramType = "query")

    })
    @GetMapping(value = "/getEvaluationInfo", produces = "application/json; charset=utf-8")
    public JSONObject getEvaluationInfo(@RequestParam String evaluateType, String agencyId,String account) {
        if (StringUtils.isEmpty(evaluateType)) {
            return JSONObject.parseObject(JSONObject.toJSONString(FailureResult.create("evaluateType不能为空！")));
        }



        JSONObject result = new JSONObject();

        //账号
        if (StringUtils.isNotBlank(account)) {
            Map<String, Object> maps = new HashMap<>(16);
            maps.put("account",account);
            final EvaluateConf evaluateConf = evaluateConfService.queryForList(maps).get(0);
            result.put("projectName",evaluateConf.getProjectName());
        }


        List<EvaluateMetaDataListVo> evaluateMetaDataListVos = new ArrayList<>();
        Map<String, Object> map = new HashMap<>(16);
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
            evaluateMetaDataListVos.add(evaluateMetaDataListVo);
        });
        //评论次数
        Map<String, Object> scoreMap = new HashMap<>(16);
        scoreMap.put("agency_id", agencyId);
        scoreMap.put("evaluate_type", evaluateType);
        int count = commonEvaluateService.countByAgencyAllScore(scoreMap);
        //分页
        Page page = new Page();
        page.setPer(10);
        page.setCurPage(1);
        List<CommonEvaluateDataVo> agencyAllScore = commonEvaluateService.findByAgencyAllScore(page, scoreMap);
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
        agencyBaseEvaluateVo.setCurrency(getCurrencyType(agencyBase.getCurrency()));
        //封装返回
        Map<String, Object> data = Maps.newHashMap();
        result.put("agencyBase", agencyBaseEvaluateVo);
        result.put("evaluate", evaluateMetaDataListVos);
        result.put("comment", agencyAllScore);
        result.put("commentCount", count);
        return result;
    }

    @ApiOperation(value = "2.保存评价信息")
    @PostMapping(value = "/EvaluationInfoSave", produces = "application/json; charset=utf-8")
    public GenericResult EvaluationInfoSave(@RequestBody CommonEvaluateVo commonEvaluateVo) {
        try {
            commonEvaluateService.save(commonEvaluateVo);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    @ApiOperation(value = "3.获取未评价机构列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "catalogId", value = "主题目录id", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "name", value = "机构名称", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "account", value = "评论账号", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "evaluatorMobile", value = "评论人手机号", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "curPage", value = "页码", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "per", value = "每页展示多少条", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping(value = "/agency/notEvaluated")
    public ResponseEntity<Page> notEvaluated(String catalogId, String name, String evaluatorMobile, String account, String curPage, String per) {
        Page page = new Page();
        page.setPer(Integer.parseInt(per));
        Map<String, Object> params = Maps.newHashMap();
        // 主题必填
        params.put("catalog_id", catalogId);
        if (StringUtils.isNotEmpty(curPage)) {
            page.setCurPage(Integer.parseInt(curPage));
        }

        if (StringUtils.isNotEmpty(evaluatorMobile)) {
            params.put("evaluator_mobile", evaluatorMobile);
        }
        //评论账号
        if (StringUtils.isNotEmpty(account)) {
            params.put("account", account);
        }
        //已评价机构
        Map<String, Object> map = Maps.newHashMap();
        map.put("account",account);
        List<CommonEvaluate> commonEvaluates = commonEvaluateService.queryForList(map);
        List<String> AgencyBaseIds = new ArrayList<>();
        commonEvaluates.forEach(o -> AgencyBaseIds.add(o.getAgencyBase().getId()));
        //评论人机构
        params.remove("catalog_id");
        List<AgencyBase> agencyBaseList = evaluateConfService.agencyBaseList(params);

        //模糊搜索
        if (StringUtils.isNotEmpty(name)) {
            agencyBaseList = agencyBaseList.stream()
                    .filter(obj-> obj.getName().contains(name)).collect(Collectors.toList());
        }

        List<AgencyBaseDataVO> agencyBaseDataVOS = new ArrayList<>();
        if (agencyBaseList != null && agencyBaseList.size() > 0) {
            agencyBaseList = agencyBaseList.stream().filter(obj -> !AgencyBaseIds.contains(obj.getId())).collect(Collectors.toList());
            agencyBaseList.forEach(obj -> {
                AgencyBaseDataVO vo = new AgencyBaseDataVO();
                vo.setId(obj.getId());
                vo.setName(obj.getName());
                vo.setFaren(obj.getFaren());
                vo.setRegCapital(obj.getRegCapital());
                vo.setOwnerRating(0.0);
                vo.setCurrency(getCurrencyType(obj.getCurrency()));
                agencyBaseDataVOS.add(vo);
            });

            List pageLimit = ListPageUtil.getPageLimit(agencyBaseDataVOS, page.getCurPage(), page.getPer());

            page.page(agencyBaseDataVOS.size());
            page.setResultList(pageLimit);
            return ResponseEntity.ok(page);
        } else {
            page.page(0);
            page.setResultList(Collections.emptyList());
            return ResponseEntity.ok(page);
        }
    }

    @ApiOperation(value = "4.获取已评价机构列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "catalogId", value = "主题目录id", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "name", value = "机构名称", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "account", value = "评论账号", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "evaluatorMobile", value = "评论人手机号", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "curPage", value = "页码", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "per", value = "每页展示多少条", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping(value = "/agency/Evaluated")
    public ResponseEntity<Page> Evaluated(String catalogId, String name, String evaluatorMobile, String account, String curPage, String per) {
        Page page = new Page();
        page.setPer(Integer.parseInt(per));
        Map<String, Object> params = Maps.newHashMap();
        // 主题必填
        params.put("catalog_id", catalogId);
        if (StringUtils.isNotEmpty(curPage)) {
            page.setCurPage(Integer.parseInt(curPage));
        }
        if (StringUtils.isNotEmpty(name)) {
           params.put("name", name);
        }
        if (StringUtils.isNotEmpty(evaluatorMobile)) {
            params.put("evaluator_mobile", evaluatorMobile);
        }
        //评论账号
        if (StringUtils.isNotEmpty(account)) {
            params.put("account", account);
        }
        final List<CommonEvaluate> commonEvaluates = commonEvaluateService.pageByCommonEvaluateItem(page, params);
        // 总数
        page.page(commonEvaluateService.countByCommonEvaluate(params));

        List<AgencyBaseDataVO> agencyBaseDataVOS = new ArrayList<>();
        commonEvaluates.forEach(obj -> {
            AgencyBaseDataVO vo = new AgencyBaseDataVO();
            vo.setId(obj.getAgencyBase().getId());
            vo.setName(obj.getAgencyBase().getName());
            vo.setFaren(obj.getAgencyBase().getFaren());
            vo.setRegCapital(obj.getAgencyBase().getRegCapital());
            int byEvaluateScore = commonEvaluateService.findByEvaluateScore(obj.getId());
            vo.setOwnerRating(Double.valueOf(byEvaluateScore));
            vo.setCurrency(getCurrencyType(obj.getAgencyBase().getCurrency()));
            agencyBaseDataVOS.add(vo);
        });
        agencyBaseDataVOS.sort(Comparator.comparing(AgencyBaseDataVO::getOwnerRating).reversed());
        page.setResultList(agencyBaseDataVOS.size() > 0 ? agencyBaseDataVOS : Collections.emptyList());
        return ResponseEntity.ok(page);
    }

    @ApiOperation(value = "5.获取我的评价")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "agencyId", value = "中介机构id", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "evaluatorMobile", value = "评论人手机号", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "account", value = "评论账号", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping(value = "/getCommonEvaluationInfo", produces = "application/json; charset=utf-8")
    public JSONObject getCommonEvaluationInfo(String evaluatorMobile, String agencyId, String account) {
        if (StringUtils.isEmpty(agencyId)) {
            return JSONObject.parseObject(JSONObject.toJSONString(FailureResult.create("agencyId不能为空！")));
        }
        if (StringUtils.isEmpty(account)) {
            return JSONObject.parseObject(JSONObject.toJSONString(FailureResult.create("account不能为空！")));
        }

        JSONObject result = new JSONObject();
        List<EvaluateMetaDataListVo> evaluateMetaDataListVos = new ArrayList<>();
        //获取评论表记录
        Map<String, Object> map = new HashMap<>(16);
        map.put("is_deleted", false);
        if (StringUtils.isNotBlank(agencyId)) {
            map.put("agency_id", agencyId);
        }
        if (StringUtils.isNotBlank(evaluatorMobile)) {
            map.put("evaluator_mobile", evaluatorMobile);
        }
        //评论账号
        if (StringUtils.isNotEmpty(account)) {
            map.put("account", account);
        }
        List<CommonEvaluate> commonEvaluates = commonEvaluateService.queryForList(map);
        AgencyBaseEvaluateVo agencyBaseEvaluateVo = new AgencyBaseEvaluateVo();
        commonEvaluates.forEach(obj -> {
            agencyBaseEvaluateVo.setId(obj.getAgencyBase().getId());
            agencyBaseEvaluateVo.setName(obj.getAgencyBase().getName());
            agencyBaseEvaluateVo.setAgencyType(obj.getAgencyBase().getAgencyType());
            agencyBaseEvaluateVo.setShxydm(obj.getAgencyBase().getShxydm());
            agencyBaseEvaluateVo.setUnitType("企业");
            agencyBaseEvaluateVo.setFaren(obj.getAgencyBase().getFaren());
            agencyBaseEvaluateVo.setRegCapital(obj.getAgencyBase().getRegCapital());
            agencyBaseEvaluateVo.setBusinessScope(obj.getAgencyBase().getBusinessScope());
            agencyBaseEvaluateVo.setEvaluator(obj.getEvaluator());
            agencyBaseEvaluateVo.setValidityDate(obj.getAgencyBase().getValidityDate());
            agencyBaseEvaluateVo.setValidityEndDate(obj.getAgencyBase().getValidityEndDate());
            agencyBaseEvaluateVo.setEvaluatorMobile(obj.getEvaluatorMobile());
            agencyBaseEvaluateVo.setEvaluatorTime(DateTimeUtils.format(obj.getCreateTime(), DateTimeUtils.YYYYMMDDHHMM_EN));
            agencyBaseEvaluateVo.setCurrency(getCurrencyType(obj.getAgencyBase().getCurrency()));

        });
        //得分明细
        List<EvaluateMetaDataListVo> byAgencyScore = commonEvaluateService.findByAgencyScore(map);
        double sumScore = byAgencyScore.stream().map(EvaluateMetaDataListVo::getActualScore).mapToDouble(actualScore -> actualScore).sum();

        //账号
        if (StringUtils.isNotBlank(account)) {
            Map<String, Object> maps = new HashMap<>(16);
            maps.put("account",account);
            final EvaluateConf evaluateConf = evaluateConfService.queryForList(maps).get(0);
            result.put("projectName",evaluateConf.getProjectName());
            result.put("unit",evaluateConf.getUnit());
        }

        //封装返回
        result.put("agencyBase", agencyBaseEvaluateVo);
        result.put("evaluate", byAgencyScore);
        result.put("sumScore", sumScore);
        return result;
    }

    @ApiOperation(value = "6.Pc信用评价公示列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "catalogId", value = "主题目录id", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "name", value = "机构名称", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "信用等级（1.红榜，2.失信，3.黑榜）", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "curPage", value = "页码", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "per", value = "每页展示多少条", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping(value = "/getCreditEvaluateList", produces = "application/json; charset=utf-8")
    public ResponseEntity<Page> getCreditEvaluateList(String catalogId, String name, String type, String curPage, String per) {
        //绑定机构信息
        Map<String, Object> params = new HashMap<>(16);
        params.put("IS_deleted", false);
        params.put("catalog_id", catalogId);
        //如果有筛选
        if (StringUtils.isNotBlank(name)) {
           params.put("name", name );
        }
        //定义返回信息
        int count = 0;
        List<CommonEvaluateDetailVo> voList = new ArrayList<>();
        //分页设置
        Page page = new Page();
        page.setPer(Integer.parseInt(per));
        page.setCurPage(Integer.parseInt(curPage));
        //红榜与失信数据（关联评价记录得分判断）
        if ("1".equals(type) || "2".equals(type)) {
            if ("1".equals(type)) {
                params.put("score", " and sumscore >= 60");
            }
            if ("2".equals(type)) {
                params.put("score", " and sumscore < 60");
            }
            count = themeCatalogItemService.countByThemeEvaluateDetaillist(params);
            voList = themeCatalogItemService.pageByThemeEvaluateDetaillist(params, page);
            voList.forEach(obj -> {
                if (obj.getSumScore() >= 85 && obj.getSumScore() <= 100) {
                    obj.setGrade("A");
                }
                if (obj.getSumScore() >= 70 && obj.getSumScore() < 85) {
                    obj.setGrade("B");
                }
                if (obj.getSumScore() >= 60 && obj.getSumScore() < 70) {
                    obj.setGrade("C");
                }
                if (obj.getSumScore() < 60) {
                    obj.setGrade("D");
                }
            });
        }
        //黑榜数据（客户提供暂无）
        // 结果返回
        page.page(count);
        page.setResultList(voList);
        return ResponseEntity.ok(page);
    }

    @ApiOperation(value = "7.Pc信用评价公示详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "agencyId", value = "中介机构id", required = true, dataType = "String", paramType = "query"),
    })
    @GetMapping(value = "/getCreditEvaluateInfo", produces = "application/json; charset=utf-8")
    public JSONObject getCreditEvaluateInfo(@RequestParam String agencyId) {
        JSONObject result = new JSONObject();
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
        agencyBaseEvaluateVo.setValidityDate(agencyBase.getValidityDate());
        agencyBaseEvaluateVo.setValidityEndDate(agencyBase.getValidityEndDate());
        agencyBaseEvaluateVo.setCurrency(getCurrencyType(agencyBase.getCurrency()));

        //评分信息
        Map<String, Object> map = new HashMap<>(16);
        map.put("agency_id", agencyId);
        List<CommonEvaluateScoreVo> AgencyAllScoreDetail = commonEvaluateService.findByAgencyAllScoreDetail(map);
        if (AgencyAllScoreDetail.size() > 0) {
            //业主分数
            List<EvaluateMetaDataListVo> ownerList = new ArrayList<>();
            Map<String, Object> ownerData = Maps.newHashMap();
            AgencyAllScoreDetail.stream().filter(obj -> "业主评价".equals(obj.getEvaluateType())).forEach(obj -> {
                EvaluateMetaDataListVo vo = new EvaluateMetaDataListVo();
                vo.setId(obj.getQuotaId());
                vo.setQuotaName(obj.getQuotaName());
                vo.setActualScore(obj.getAvgScore());
                ownerList.add(vo);
                ownerData.put("sumScore", obj.getTypeSumScore());
            });
            ownerData.put("ownerList", ownerList);
            //行业主管分数
            List<EvaluateMetaDataListVo> IndustryList = new ArrayList<>();
            Map<String, Object> IndustryData = Maps.newHashMap();
            AgencyAllScoreDetail.stream().filter(obj -> "行业主管".equals(obj.getEvaluateType())).forEach(obj -> {
                EvaluateMetaDataListVo vo = new EvaluateMetaDataListVo();
                vo.setId(obj.getQuotaId());
                vo.setQuotaName(obj.getQuotaName());
                vo.setActualScore(obj.getAvgScore());
                IndustryList.add(vo);
                IndustryData.put("sumScore", obj.getTypeSumScore());
            });
            IndustryData.put("IndustryList", IndustryList);
            //工改办分数
            List<EvaluateMetaDataListVo> workReformList = new ArrayList<>();
            Map<String, Object> workReformData = Maps.newHashMap();
            AgencyAllScoreDetail.stream().filter(obj -> "工改办".equals(obj.getEvaluateType())).forEach(obj -> {
                EvaluateMetaDataListVo vo = new EvaluateMetaDataListVo();
                vo.setId(obj.getQuotaId());
                vo.setQuotaName(obj.getQuotaName());
                vo.setActualScore(obj.getAvgScore());
                workReformList.add(vo);
                workReformData.put("sumScore", obj.getTypeSumScore());
            });
            workReformData.put("workReformList", workReformList);
            //封装返回
            result.put("agencyBase", agencyBaseEvaluateVo);
            result.put("ownerData", ownerData);
            result.put("IndustryData", IndustryData);
            result.put("CompositeScore", AgencyAllScoreDetail.get(0).getCompositeScore());
            result.put("workReformData", workReformData);
        }
        return result;
    }

    @ApiOperation(value = "8.Pc业主满意度详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "agencyId", value = "中介机构id", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "unit", value = "评论人机构", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "curPage", value = "页码", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "per", value = "每页展示多少条", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping(value = "/getOwnerEvaluateList", produces = "application/json; charset=utf-8")
    public ResponseEntity<Page> getOwnerEvaluateList(@RequestParam String agencyId, String unit, String curPage, String per) {
        JSONObject result = new JSONObject();
        //分页
        Page page = new Page();
        page.setPer(Integer.parseInt(per));
        page.setCurPage(Integer.parseInt(curPage));
        //查询条件
        Map<String, Object> scoreMap = new HashMap<>(16);
        scoreMap.put("agency_id", agencyId);
        scoreMap.put("evaluate_type", "业主评价");

        if (StringUtils.isNotBlank(unit)) {
            scoreMap.put("unit", unit);
        }
        int count = commonEvaluateService.countByAgencyAllScore(scoreMap);
        List<CommonEvaluateDataVo> agencyAllScore = commonEvaluateService.findByAgencyAllScore(page, scoreMap);
        // 总数
        page.page(count);
        page.setResultList(agencyAllScore);
        return ResponseEntity.ok(page);
    }

    /**
     * 货币
     *
     * @param curreny
     * @return
     */
    public String getCurrencyType(String curreny) {
        if (StringUtils.isNotEmpty(curreny)) {
            GlobalDictionary establishCurrency = dictionaryService.findDict("bfa800670000000018611c440000004c");
            Map<String, Object> currencyMap = new HashMap<>();
            establishCurrency.getSubDicts().forEach(obj -> currencyMap.put(obj.getDictCode(), obj.getDictName()));
            return currencyMap.get(curreny).toString();
        }
        return "人民币";
    }


    @ApiOperation(value = "评论账号登录验证")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "account", value = "评论账号", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "password", value = "评论密码", required = true, dataType = "String", paramType = "query")

    })
    @PostMapping(value = "/evaluationLogin", produces = "application/json; charset=utf-8")
    public JSONObject evaluationLogin(@RequestBody EvaluateLoginVo loginVo) {

        String flag = "error";
        Map<String, Object> map = new HashMap<>(16);
        map.put("account", loginVo.getAccount());
        map.put("password", loginVo.getPassword());
        List<EvaluateConf> conf = evaluateConfService.queryForList(map);

        Map<String, Object> res = new HashMap<>();

        EvaluateConfVo vo = new EvaluateConfVo();
        if (conf.size() > 0) {
            vo.setAccount(conf.get(0).getAccount());
            vo.setEvaluator(conf.get(0).getEvaluator());
            vo.setUnit(Optional.ofNullable(conf.get(0).getUnit()).orElse(""));
            vo.setProjectName(Optional.ofNullable(conf.get(0).getProjectName()).orElse(""));
            vo.setEvaluatorMobile(conf.get(0).getEvaluatorMobile());
            flag = "success";
        }
        res.put("user",vo);
        res.put("flag", flag);

        String json = JSONObject.toJSONString(res);//map转String
        JSONObject jsonObject = JSONObject.parseObject(json);//String转json
        return jsonObject;
    }
}
