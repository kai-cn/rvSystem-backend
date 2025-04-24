package com.workplat.imall.controller;

import com.google.common.collect.Maps;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.entity.Bureau;
import com.workplat.approval.entity.PowerBusiness;
import com.workplat.approval.manage.power.service.PowerBusinessService;
import com.workplat.approval.manage.system.BureauService;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.ItemRelation;
import com.workplat.imall.service.IntermediaryService;
import com.workplat.imall.service.ItemRelationService;
import com.workplat.imall.service.LawRelationService;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 中介服务事项管理的controller
 */
@Controller
@RequestMapping(value = "/intermediary/manage")
public class IntermediaryManageController extends BaseWebController {

    @Autowired
    private BureauService bureauService;
    @Autowired
    private IntermediaryService intermediaryService;
    @Autowired
    private PowerBusinessService powerBusinessService;
    @Autowired
    private ItemRelationService itemRelationService;
    @Autowired
    private LawRelationService lawRelationService;

    /**
     * 主页
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/index")
    public String manage(Page page, HttpServletRequest request, Model model){
        return "/imall/itemmanagement/intermediary_item_manage";
    }

    /**
     * 中介服务事项展示页
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/intermediary/list")
    public String intermediaryItemList(Page page, HttpServletRequest request, Model model){
        page.setPer(15);
        Map<String,Object> params = new HashMap<>(16);
        String serviceName = request.getParameter("serviceName");
        String deptId = request.getParameter("bureauId");
        if(StringUtils.isNotBlank(serviceName)){
            params.put("serviceName",serviceName);
        }
        if(StringUtils.isNotBlank(deptId)){
            params.put("deptId",deptId);
        }
        params.put("deleted", false);
        page.page(intermediaryService.countByAgencyItem(params));
        List<AgencyItem> agencyItems = intermediaryService.pagByAgencyItem(page,params);
        page.setResultList(agencyItems);
        model.addAttribute("page",page);
        model.addAttribute("bureauId",deptId);

        return "imall/itemmanagement/intermediary_item_list";
    }

    /**
     * 选择事项窗口
     */
    @RequestMapping(value = "/select/win")
    public String selectWin(HttpServletRequest request,Model model){
        String agencyId = request.getParameter("agencyId");
        model.addAttribute("agencyId",agencyId);
        return "imall/itemmanagement/select_item_list";
    }

    @RequestMapping(value = "/all/list")
    public String allIntermediaryItemList(String searchName, Model model){
        Map<String,Object> params = new HashMap<>(16);
        if(StringUtils.isNotBlank(searchName)){
            params.put("serviceName",searchName);
        }
        params.put("deleted", false);
        List<AgencyItem> resultList = intermediaryService.queryAgencyItems(params);
        model.addAttribute("resultList",resultList);
        return "imall/itemmanagement/agency_item_list";
    }

    /**
     * 部门ztree目录树
     * @return
     */
    @RequestMapping(value = "/bureau/tree/json",produces = "application/json;charset=utf-8")
    @ResponseBody
    public JSONArray bureauTreeJson(HttpServletRequest request){
        JSONArray array = new JSONArray();
        Map<String,Object> params = Maps.newHashMap();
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
        return array;
    }

    /**
     * 全部部门ztree目录树
     * @return
     */
    @RequestMapping(value = "/all/bureau/tree/json",produces = "application/json;charset=utf-8")
    @ResponseBody
    public JSONArray allBureauTreeJson(HttpServletRequest request){
        JSONArray array = new JSONArray();
        Map<String,Object> params = Maps.newHashMap();
        params.put("disabled",false);
        params.put("<>(updateSign)","3");
        params.put("notnull(parentId)",null);
        params.put("sort(sortId)","asc");
        params.put("sort(enterCenter)","desc");
        List<Bureau> bureaus = bureauService.listBureau(params);
        bureaus.forEach(b ->{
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
        });
        return array;
    }

    /**
     * 添加中介服务事项
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/to/add")
    public String itemToAdd(HttpServletRequest request,Model model){
//        String bureauId = request.getParameter("bureauId");
//        model.addAttribute("bureauId",bureauId);
        return "/imall/itemmanagement/intermediary_item_add";
    }

    /**
     * 保存中介服务事项
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/add/json")
    @ResponseBody
    public GenericResult itemAdd(AgencyItem agencyItem,@RequestParam(value="serviceTypeId") String serviceTypeId, HttpServletRequest request, Model model){
        intermediaryService.save(agencyItem,serviceTypeId);
        return SuccessResult.create();
    }


    /**
     * 编辑中介服务事项
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/to/edit")
    public String itemToEdit(HttpServletRequest request,Model model){
        String intermediaryId = request.getParameter("intermediaryId");
        AgencyItem agencyItem = intermediaryService.queryById(intermediaryId);
        model.addAttribute("agencyItem",agencyItem);
        return "/imall/itemmanagement/intermediary_item_edit";
    }

    /**
     * 更新中介服务事项
     * @param agencyItem
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/edit/json")
    @ResponseBody
    public GenericResult itemEdit(AgencyItem agencyItem,@RequestParam(value="serviceTypeId") String serviceTypeId, HttpServletRequest request, Model model){
        intermediaryService.update(agencyItem,serviceTypeId);
        return SuccessResult.create();
    }



    /**
     * 绑定行政事项
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/binding")
    public String bindingItem(HttpServletRequest request,Model model){
        String intermediaryId = request.getParameter("intermediaryId");
        String bureauId = request.getParameter("bureauId");
        List<ItemRelation> itemRelations = itemRelationService.findByAgencyItemId(intermediaryId);
        List<PowerBusiness> resultList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(itemRelations)){
            itemRelations.forEach(e->{
                PowerBusiness powerBusiness = powerBusinessService.loadById(e.getPowerBusinessId());
                resultList.add(powerBusiness);
            });
        }
        model.addAttribute("resultList",resultList);
        model.addAttribute("intermediaryId",intermediaryId);
        model.addAttribute("bureauId",bureauId);
        return "/imall/itemmanagement/intermediary_item_binding";
    }


    /**
     * 选择行政事项
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/rel/item")
    public String relItem(HttpServletRequest request,Model model){
        String intermediaryId = request.getParameter("intermediaryId");
        model.addAttribute("intermediaryId",intermediaryId);
        return "/imall/itemmanagement/intermediary_item_select";
    }

    /**
     * 获取权力列表
     * @param bureauId
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/list/{bureauId}")
    public String itemList(@PathVariable String bureauId, HttpServletRequest request, Model model){
        String searchTitle = request.getParameter("searchTitle");
        String intermediaryId = request.getParameter("intermediaryId");
        Map<String,Object> params = Maps.newHashMap();
        if(StringUtils.isNotBlank(searchTitle)){
            params.put("like(businessName)","%"+searchTitle+"%");
        }
        params.put("item.implementSubject",bureauId);
        params.put("<>(updateType)","3");
        params.put("sort(businessSerial)","asc");
        List<PowerBusiness> businessList = powerBusinessService.queryForList(params);
        List<Map<String,Object>> businesses = new ArrayList<>();
        List<ItemRelation>  itemRelations = itemRelationService.findByAgencyItemId(intermediaryId);
        for(PowerBusiness powerBusiness: businessList){
            Map<String,Object> map = new HashMap<>();
            map.put("PowerBusiness",powerBusiness);
            Boolean exist = false;
            for(ItemRelation itemRelation:itemRelations){
                if(itemRelation.getPowerBusinessId().equals(powerBusiness.getId())){
                    exist = true;
                }
            }
            if(exist){
                map.put("flag","checked");
            }else{
                map.put("flag","unchecked");
            }
            businesses.add(map);
        }
        model.addAttribute("businesses",businesses);
        model.addAttribute("bureauId",bureauId);
        model.addAttribute("intermediaryId",intermediaryId);
        return "/imall/itemmanagement/item_list";
    }

    /**
     * 事项添加绑定
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/bind")
    @ResponseBody
    public GenericResult itemBind(HttpServletRequest request,Model model){
        String intermediaryId = request.getParameter("intermediaryId");
        String itemId = request.getParameter("itemId");
        try{
            intermediaryService.bindingItem(intermediaryId,itemId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 事项解除绑定
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/unbind")
    @ResponseBody
    public GenericResult itemUnbind(HttpServletRequest request,Model model){
        String intermediaryId = request.getParameter("intermediaryId");
        String itemId = request.getParameter("itemId");
        try{
            intermediaryService.unbindingItem(intermediaryId,itemId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 删除中介服务事项
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/delete")
    @ResponseBody
    public GenericResult itemDelete(HttpServletRequest request,Model model){
        String intermediaryId = request.getParameter("intermediaryId");
        intermediaryService.delete(intermediaryId);
        return SuccessResult.create();
    }

    /**
     * 与法律依据绑定
     * @param policyBasisId
     * @return
     */
    @RequestMapping("/binding/policy")
    @ResponseBody
    public GenericResult bindPolicy(@RequestParam(value = "policyBasisId") String policyBasisId,
                                    @RequestParam(value = "itemId") String itemId){
        intermediaryService.bindingPolicy(itemId,policyBasisId);
        return SuccessResult.create();
    }


    /**
     * 服务类型选择窗口
     * @return
     */
    @RequestMapping(value = "/serviceType/tree")
    public String serviceTypeTree(){

        return "/imall/itemmanagement/service_type_ztree";
    }

    /**
     * 部门选择弹窗
     * @return
     */
    @RequestMapping(value = "/depart/tree")
    public String departTree(){

        return "/imall/itemmanagement/depart_ztree";
    }

    /**
     * 法律依据添加
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/law/bind")
    @ResponseBody
    public GenericResult lawBind(HttpServletRequest request,Model model){
        String intermediaryId = request.getParameter("intermediaryId");
        String policyBasisId = request.getParameter("policyBasisId");
        try{
            lawRelationService.save(policyBasisId,intermediaryId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 法律解除绑定
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/law/unbind")
    @ResponseBody
    public GenericResult lawUnbind(HttpServletRequest request,Model model){
        String intermediaryId = request.getParameter("intermediaryId");
        String policyBasisId = request.getParameter("policyBasisId");
        try{
            lawRelationService.remove(policyBasisId,intermediaryId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }


}
