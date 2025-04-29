package com.workplat.imall.api;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.utils.RedisUtil;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author jeffry
 * @since 2022/10/27 14:38
 */
@RestController
@RequestMapping(value = "/api/itemControl")
public class ItemControlApi extends BaseWebController {

    private static final String CACHE_NAME = "YSLocalServiceKey";
    private static final String CACHE_RATE_NAME = "YSStarRatingKey";
    @Resource
    RedisUtil redisUtil;

    /**
     * 获取本地化开关
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/local/service",produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult getLocalService() {
        Map<String,String> resMap = new HashMap<>(2);
        Object localService = redisUtil.get(CACHE_NAME + "button");
        if (localService != null) {
            logger.info("本地化开关："+ localService);
            resMap.put("localService", localService.toString());
        }
        Object startRating = redisUtil.get(CACHE_RATE_NAME + "button");
        if (startRating != null) {
            logger.info("机构评级开关："+ startRating);
            resMap.put("startRating", startRating.toString());
        }
        return SuccessResult.create().setData(resMap);
    }

}
