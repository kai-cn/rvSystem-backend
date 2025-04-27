package com.workplat.approval.register.api;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.workplat.approval.register.vo.VeteransVO;
import com.workplat.form.service.EformService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * @ClassName RegisterCustomApi
 * @Description 定制化登记接口
 * @Author 朱孝
 * @Date 2021/8/5 13:06
 * @Version 1.0
 */
@Api(tags = "定制化登记接口")
@Validated
@Controller
@CrossOrigin
@RequestMapping("/api/register/custom")
public class RegisterCustomApi {

    @Resource
    private EformService eformService;

    @ApiOperation("退役军人业务表单保存")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "veteransArray", value = "退役军人申请表", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "declareId", value = "办件ID", required = true, dataType = "String", paramType = "query")
    })
    @PostMapping("/veterans/save")
    public ResponseEntity<Boolean> saveVeterans(@RequestBody VeteransVO veteransVO, @RequestParam(name="declareId") String declareId) throws Exception{
        JSONArray veteransArray = new JSONArray();
        Class cls = veteransVO.getClass();
        Field[] fields = cls.getDeclaredFields();
        for(int i=0; i<fields.length; i++){
            Field f = fields[i];
            f.setAccessible(true);
            JSONObject row = new JSONObject();
            row.put("name",f.getName());
            if(f.get(veteransVO) != null){
                row.put("value",f.get(veteransVO));
                veteransArray.add(row);
            }
        }
        // 如果没有数据则新增一条空数据
        if(!eformService.hasFormDataByTable("office_yjs_tydj",declareId)){
            eformService.insertNullValue("office_yjs_tydj",declareId);
        }
        eformService.updateRow("office_yjs_tydj",declareId,veteransArray);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("获取退役军人业务表单信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "declareId", value = "办件ID", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping("/veterans/get")
    public ResponseEntity<VeteransVO> getVeterans(@RequestParam(name="declareId") String declareId) throws Exception{
        Map<String,Object> veteransMap = eformService.getFormDataByTableName("office_yjs_tydj ",declareId);
        ObjectMapper objectMapper = new ObjectMapper();
        VeteransVO veteransVO = objectMapper.convertValue(veteransMap,VeteransVO.class);
        return ResponseEntity.ok(veteransVO);
    }
}
