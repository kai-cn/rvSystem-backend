package com.workplat.approval.imall.scheduledtasks;

import com.workplat.cache.CacheProperties;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
//@EnableScheduling
public class SelectScheduleYs {
    //是否统一调度任务
    @Value("${task.scheduling.enabled}")
    private Boolean scheduling;

    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private ProjectInviteService projectInviteService;


    /**
     * 定时选取竞价最低的机构
     * (每1小时选取最低竞价的公司)
     *
     * @return
     */
//    @Scheduled(cron = "0 0 0/1 * * ?")
    public void selectProjectSchedule() {
        if (!scheduling) {
            //每小时筛选下竞价的项目
//            this.selectBidProject();
            //每小时筛选下已经过期的随机选取的项目
//            this.expireRandomProject();
        }
    }

    public void selectBidProject(){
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
                    } catch (Exception ex) {
                        log.info("错误日志:{}", ex.getMessage());
                    }
                }
            }else{
                //如果没有报名的移到过期项目
                projectPublicService.expireProject(e);
            }
        });
    }

    public void expireRandomProject(){
        List<ProjectPublic> randomProjectPublics = projectPublicService.getRandomProjects();
        randomProjectPublics.forEach(e->{
            String num = CacheProperties.propertiesMap.get("IMALL.RANDOM.SELECT.AGENCYS.NUM");
            List<ProjectInvite> invites = projectInviteService.findSignUpByProjectPublicId(e.getId());
            if(invites.size()<Integer.parseInt(num)){
                projectPublicService.expireProject(e);
            }
        });
    }
}
