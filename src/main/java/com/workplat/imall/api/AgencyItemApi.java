package com.workplat.imall.api;


import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.entity.Bureau;
import com.workplat.approval.manage.system.BureauService;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.service.IntermediaryService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.vo.AgencyItemPageVO;
import com.workplat.imall.vo.AgencyItemVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/agencyItem")
public class AgencyItemApi extends BaseWebController {


    @Autowired
    private IntermediaryService intermediaryService;
    @Autowired
    private BureauService bureauService;

    @CrossOrigin
    @PostMapping(value = "/show/info",produces = "application/json; charset=utf-8")
    public GenericResult showAgencyItem(@RequestBody AgencyItemPageVO agencyItemPageVO){
        agencyItemPageVO.setPer(10);
        agencyItemPageVO = intermediaryService.findPageInfo(agencyItemPageVO);
        return SuccessResult.create().setData(agencyItemPageVO);
    }

    @CrossOrigin
    @PostMapping(value = "/detail/info",produces = "application/json; charset=utf-8")
    public GenericResult showDetailInfo(@RequestBody AgencyItemVO agencyItemVO){
        AgencyItemVO result = intermediaryService.findDetailById(agencyItemVO);
        return SuccessResult.create().setData(result);
    }

    /**
     * 资质对应的服务项
     * @param agencyItemPageVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/list",produces = "application/json; charset=utf-8")
    public GenericResult agencyItemPage(@RequestBody AgencyItemPageVO agencyItemPageVO){
        agencyItemPageVO = intermediaryService.findPageByLevelCode(agencyItemPageVO);
        return SuccessResult.create().setData(agencyItemPageVO);
    }

    /**
     * 所有的中介服务项
     * @param agencyItemVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/all/agencyItems",produces = "application/json; charset=utf-8")
    public GenericResult allAgencyItems(@RequestBody AgencyItemVO agencyItemVO){
        Map<String,Object> params = new HashMap<>(16);
        String searchName = agencyItemVO.getServiceName();
        if(StringUtils.isNotBlank(searchName)){
            params.put("like(serviceName)","%"+searchName+"%");
        }
        params.put("deleted", false);
        List<AgencyItem> resultList = intermediaryService.queryAgencyItems(params);
        List<AgencyItemVO> agencyItemVOS = new ArrayList<>();
        resultList.forEach(e->{
            agencyItemVOS.add(Convert.convertAgencyItemVO(e));
        });
        return SuccessResult.create().setData(agencyItemVOS);
    }

    /**
     * 部门ztree目录树
     * @return
     */
    @CrossOrigin
    @GetMapping(value = "/bureau/tree/json",produces = "application/json;charset=utf-8")
    @ResponseBody
    public String bureauTreeJson(HttpServletRequest request){
        JSONArray array = new JSONArray();
        Map<String,Object> params = new HashMap<>();
        params.put("deleted",false);
        List<AgencyItem> agencyItems = intermediaryService.queryAgencyItems(params);
        List<AgencyItem> distinctAgency = agencyItems.stream().filter(distinctByKey(AgencyItem::getDeptId)).collect(Collectors.toList());
        for (AgencyItem agencyItem : distinctAgency){
            Bureau b = bureauService.loadById(agencyItem.getDeptId());
            JSONObject json = new JSONObject();
            json.put("name",b.getBureauName());
            json.put("id",b.getId());
            json.put("pId",b.getParentId());
            if(b.getId().equals(b.getParentId())){
                json.put("icon", request.getContextPath() + "/resources/global/images/dept.png");
                json.put("isParent",true);
                json.put("open",true);
                json.put("orgType","organzation");
            }else{
                json.put("icon", request.getContextPath() + "/resources/global/images/catalog.png");
                json.put("isParent",false);
                json.put("orgType","dept");
            }
            array.add(json);
        }
        return array.toString();
    }

    /**
     * 中介服务事项列表
     * @param request
     * @return
     */
    @RequestMapping(value = "/intermediary/list")
    @ResponseBody
    public JSONObject intermediaryItemList(HttpServletRequest request){
        Map<String,Object> params = new HashMap<>(16);
        String serviceName = request.getParameter("serviceName");
        String deptId = request.getParameter("bureauId");
        if(StringUtils.isNotBlank(serviceName)){
            params.put("like(serviceName)", "%" + serviceName + "%");

        }
        if(StringUtils.isNotBlank(deptId)){
            params.put("deptId",deptId);
        }
        params.put("deleted", false);
        List<AgencyItem> agencyItems = intermediaryService.queryAgencyItems(params);
        JSONObject obj = new JSONObject();
        obj.put("data", com.alibaba.fastjson.JSONObject.toJSONString(agencyItems));
        return obj;
    }
}
