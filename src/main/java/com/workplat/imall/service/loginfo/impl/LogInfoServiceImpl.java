package com.workplat.imall.service.loginfo.impl;

import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.dao.loginfo.LogInfoDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.loginfo.LogInfo;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.imallenum.SelectEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.loginfo.LogInfoService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class LogInfoServiceImpl implements LogInfoService {

    @Autowired
    private LogInfoDao logInfoDao;
    @Autowired
    private ProjectInviteService projectInviteService;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private AgencyRegisterService  agencyRegisterService;

    /**
     * 记录日志
     * @param inviteId
     * @param agencyId
     * @param type
     * @throws Exception
     */
    @Override
    public void recordLog(String inviteId,String agencyId,String type) throws Exception {
        try{
            LogInfo logInfo = new LogInfo();
            //根据type判断哪个模式
            if((SelectEnum.RANDOM_SELECTION.getCode()).equals(type)){
                //随机的话，查询操作的委托机构进行记录
                AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(agencyId);
                logInfo.setOperationUserName(agencyRegisterBase.getUnitName());
                logInfo.setOperationUserId(agencyRegisterBase.getId());
            }else if ((SelectEnum.DIRECT_SELECTION.getCode()).equals(type)){
                //直接选取是由机构方确认的话，查询操作的机构方进行记录
                AgencyBase agencyBase = agencyService.findById(agencyId);
                logInfo.setOperationUserName(agencyBase.getName());
                logInfo.setOperationUserId(agencyBase.getId());
            }else{
                //竞价由后台选取故无操作人员
                logInfo.setOperationUserName("");
                logInfo.setOperationUserId("");
            }
            ProjectInvite projectInvite = projectInviteService.findById(inviteId);
            ProjectPublic projectPublic = projectPublicService.findById(projectInvite.getProjectPublicId());
            //查询中选的机构
            AgencyBase agencyBase = agencyService.findById(projectInvite.getAgencyId());
            //中选机构
            logInfo.setAgencyId(agencyBase.getId());
            logInfo.setAgencyName(agencyBase.getName());
            //选取模式
            String selectMode = projectPublic.getSelectionMode();
            logInfo.setSelectionMode(selectMode);
            logInfo.setSelectionModeName(CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(selectMode));
            //项目
            logInfo.setProjectId(projectPublic.getId());
            logInfo.setProjectName(projectPublic.getProjectName());
            logInfoDao.save(logInfo);
        }catch (Exception e){
            throw new Exception("记录日志发生错误");
        }
    }
}
