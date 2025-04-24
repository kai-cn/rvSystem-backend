package com.workplat.imall.scheduledtasks;

import com.workplat.cache.CacheProperties;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.SelectEnum;
import com.workplat.imall.service.loginfo.LogInfoService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import org.apache.commons.lang.StringUtils;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author 陆燚恺
 * @ClassName com.workplat.imall.scheduledtasks
 * @Description
 * @Date 2020/7/17 11:50 上午
 * @Version 1.0.0
 **/
public class SelectBidAgency extends QuartzJobBean {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private ProjectInviteService projectInviteService;
    @Autowired
    private LogInfoService logInfoService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    protected void executeInternal(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        try{
            //每小时筛选下竞价的项目
            //1.显示所有发布的竞价项目且必须是审核通过的
            List<ProjectPublic> projectPublics = projectPublicService.findPriceCompeteProject();
            //2.选择竞价最低的机构
            projectPublics.forEach(e -> {
                //获取项目下的所有报名信息表
                String num = CacheProperties.propertiesMap.get("IMALL.RANDOM.SELECT.AGENCYS.NUM");
                List<ProjectInvite> invites = projectInviteService.findSignUpByProjectPublicId(e.getId());
                if(invites.size()>=Integer.parseInt(num)){
                    //获取竞价最少的报名信息
                    String inviteId = projectInviteService.minPriceInvite(e.getId());
                    if (StringUtils.isNotBlank(inviteId)) {
                        try {
                            //选取项目
                            projectPublicService.selectAgency(e,inviteId);
                            //记录日志
                            logInfoService.recordLog(inviteId,"", SelectEnum.BIDDING_SELECTION.getCode());
                        } catch (Exception ex) {
                            logger.info("错误日志:{}", ex.getMessage());
                        }
                    }
                }else{
                    //如果没有报名的移到过期项目
                    projectPublicService.expireProject(e);
                }
            });

            //每小时筛选下已经过期的随机选取的项目
            List<ProjectPublic> randomProjectPublics = projectPublicService.getRandomProjects();
            randomProjectPublics.forEach(e->{
                String num = CacheProperties.propertiesMap.get("IMALL.RANDOM.SELECT.AGENCYS.NUM");
                List<ProjectInvite> invites = projectInviteService.findSignUpByProjectPublicId(e.getId());
                if(invites.size()<Integer.parseInt(num)){
                    projectPublicService.expireProject(e);
                }
            });

        }catch (Exception e){
            jobExecutionContext.setResult(e.getMessage());
        }
    }
}
