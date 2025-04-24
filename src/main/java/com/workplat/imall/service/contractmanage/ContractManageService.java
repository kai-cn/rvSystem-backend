package com.workplat.imall.service.contractmanage;

import com.workplat.imall.vo.agencymanage.ContractMaterialsVO;

public interface ContractManageService {

    /**
     * 保存合同信息
     * @param contractMaterialsVO
     * @throws Exception
     */
    void saveContractInfo(ContractMaterialsVO contractMaterialsVO) throws Exception;

}
