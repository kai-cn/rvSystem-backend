package com.workplat.imall.service.contractmanage.Impl;

import com.workplat.imall.service.contractmanage.ContractManageService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.vo.agencymanage.ContractMaterialsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class ContractManageServiceImpl implements ContractManageService {

    @Autowired
    private ProjectAnnexService projectAnnexService;

    /**
     * 保存合同信息
     *
     * @param contractMaterialsVO
     */
    @Override
    public void saveContractInfo(ContractMaterialsVO contractMaterialsVO) throws Exception {
        try{
            projectAnnexService.uploadContract(contractMaterialsVO);
        }catch (Exception e){
            throw new Exception(e.getMessage());
        }
    }
}
