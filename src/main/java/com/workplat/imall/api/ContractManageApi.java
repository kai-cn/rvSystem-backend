package com.workplat.imall.api;


import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.service.contractmanage.ContractManageService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.utils.FileUtil;
import com.workplat.imall.utils.convert.projectmanage.FileConvert;
import com.workplat.imall.utils.convert.projectmanage.ProjectConvert;
import com.workplat.imall.vo.agencymanage.ContractMaterialsVO;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * (两端公用)合同管理接口
 */
@RestController
@RequestMapping(value = "/api/contract/manage")
public class ContractManageApi {

    @Autowired
    private ProjectAnnexService projectAnnexService;

    @Autowired
    private FileUtil fileUtil;

    @Autowired
    private ContractManageService contractManageService;

    /**
     * 查询合同信息
     * @param params
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/query",produces = "application/json; charset=utf-8")
    public GenericResult query(@RequestBody Map<String,String> params){
        List<ProjectAnnexVO> projectAnnexVOS = new ArrayList<>();
        try{
            //报名表id
            String projectInviteId = params.get("projectInviteId");
            List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(projectInviteId);
            if(!CollectionUtils.isEmpty(projectAnnexes)){
                projectAnnexes.forEach(e->{
                    //文件服务器上获取文件信息，并转换成base64
                    ProjectAnnexVO projectAnnexVO = ProjectConvert.convertProjectAnnexVO(e);
                    FileEntity fileEntity = fileUtil.findFileById(e.getFileId());
                    if(!StringUtils.isEmpty(fileEntity)){
                        String base64str = FileConvert.convertBase64Str(fileEntity);
                        //回显base64的文件信息
                        projectAnnexVO.setFileBase64(base64str);
                    }
                    projectAnnexVOS.add(projectAnnexVO);
                });
            }
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create().setData(projectAnnexVOS);
    }


    /**
     * 上传合同附件
     * @param
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/upload",produces = "application/json; charset=utf-8")
    public GenericResult uploadContract(@RequestBody ContractMaterialsVO contractMaterialsVO){
        try{
            contractManageService.saveContractInfo(contractMaterialsVO);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }




}
