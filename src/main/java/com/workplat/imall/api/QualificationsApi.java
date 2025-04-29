package com.workplat.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.service.AgencyQualificationService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.utils.JsonUtil;
import com.workplat.imall.vo.AgencyQualificationVO;
import com.workplat.imall.vo.QualificationVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.alibaba.fastjson2.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/qualifications")
public class QualificationsApi  extends BaseWebController {

    @Autowired
    private AgencyQualificationService agencyQualificationService;

    @Autowired
    private QualificationCategoryService qualificationCategoryService;

    /**
     * 中介资质
     * 机构注册(窗口)
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/register/info",produces = "application/json; charset=utf-8")
    public GenericResult qualificationRegisterWin(){
        Map<String,Object> result = agencyQualificationService.showInitData();
        return SuccessResult.create().setData(result);
    }

    /**
     * 更具输入的关键字查询资质名称
     * @param map
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/queryName",produces = "application/json; charset=utf-8")
    public GenericResult queryQualification(@RequestBody Map<String,String> map){
        String keyWord = map.get("keyWord");
        List<Qualification> result = qualificationCategoryService.findAllRootQualifications(keyWord);
        List<QualificationVO> qualificationVOs = new ArrayList<>();
        result.forEach(e->{
            qualificationVOs.add(Convert.convertQualificationVO(e));
        });
        return SuccessResult.create().setData(qualificationVOs);
    }

    /**
     * 资质树
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/tree/data",produces = "application/json; charset=utf-8")
    public GenericResult qualificationTree(@RequestBody AgencyQualificationVO agencyQualificationVO, HttpServletRequest request){
        List<Qualification> qualificationList = qualificationCategoryService.findListByLevelCode(agencyQualificationVO.getLevelCode());
        JSONArray array = JsonUtil.qualificationToJson(qualificationList,request);
        return SuccessResult.create().setData(array);
    }

    /**
     * 资质信息录入
     * @param agencyQualificationVOs
     * @param bindingResult
     * @return
     */
//    @CrossOrigin
//    @PostMapping(value = "/register/json",produces = "application/json; charset=utf-8")
//    public GenericResult qualificationTree(@RequestBody List<AgencyQualificationVO> agencyQualificationVOs,BindingResult bindingResult){
//        if(bindingResult.hasErrors()){
//            return FailureResult.create(bindingResult.getFieldError().getDefaultMessage());
//        }
//        agencyQualificationVOs.forEach(e->{
//            agencyQualificationService.save(e);
//        });
//        return SuccessResult.create();
//    }

    /**
     * 上一步回到填写资质页面
     * @param agencyQualificationVO
     * @return
     */
//    @CrossOrigin
//    @PostMapping(value = "/previous/step",produces = "application/json; charset=utf-8")
//    public GenericResult previousStep(@RequestBody AgencyQualificationVO agencyQualificationVO){
//        List<AgencyQualificationVO> result = agencyQualificationService.findByAgencyId(agencyQualificationVO);
//        return SuccessResult.create().setData(result);
//    }

    /**
     * 查询资质详情
     * @param agencyQualificationVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/detail/info",produces = "application/json; charset=utf-8")
    public GenericResult detailInfo(@RequestBody AgencyQualificationVO agencyQualificationVO ){
        agencyQualificationVO = agencyQualificationService.findById(agencyQualificationVO);
        return SuccessResult.create().setData(agencyQualificationVO);
    }


    /**
     * 机构详情页面中的tab页显示的接口
     * @param agencyQualificationVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/tab",produces = "application/json; charset=utf-8")
    public GenericResult findInfoByAgencyId(@RequestBody AgencyQualificationVO agencyQualificationVO ){
        List<AgencyQualificationVO> result = agencyQualificationService.findByAgencyId(agencyQualificationVO);
        return SuccessResult.create().setData(result);
    }

}
