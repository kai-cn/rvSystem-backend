package com.workplat.imall.service;

import com.workplat.approval.entity.PowerBusiness;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.vo.AgencyItemPageVO;
import com.workplat.imall.vo.AgencyItemVO;

import java.util.List;
import java.util.Map;

public interface IntermediaryService {

    List<AgencyItem> pagByAgencyItem(Page page, Map<String, Object> params);

    List<AgencyItem> queryAgencyItems(Map<String, Object> params);

    int countByAgencyItem(Map<String, Object> params);

    void save(AgencyItem agencyItem,String serviceTypeId);

    AgencyItem queryById(String id);

    AgencyItem findById(String id);

    PowerBusiness queryPowerBusinessByAgencyId(String agencyItemId);

    void bindingItem(String intermediaryId,String itemId) throws Exception;

    void unbindingItem(String intermediaryId,String itemId) throws Exception;

    void update(AgencyItem agencyItem,String serviceTypeId);

    void delete(String intermediaryId);

    void bindingPolicy(String itemId,String policyBasisId);

    /**
     * api使用列表页的展示
     * @param agencyItemPageVO
     * @return
     */
    AgencyItemPageVO findPageInfo(AgencyItemPageVO agencyItemPageVO);


    AgencyItemVO findDetailById(AgencyItemVO agencyItemVO);

    AgencyItemPageVO findPageByLevelCode(AgencyItemPageVO agencyItemPageVO);


}
