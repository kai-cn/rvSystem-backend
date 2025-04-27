package com.workplat.approval.imall.controller;

import com.workplat.approval.utils.RedisUtil;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @author jeffry
 * @since 2022/10/19 15:39
 */
@Controller
@RequestMapping(value = "/local/service/choose")
public class LocalServiceChoose {
    protected Logger logger = LoggerFactory.getLogger(LocalServiceChoose.class);
    private static final String CACHE_NAME = "YSLocalServiceKey";
    private static final String CACHE_RATE_NAME = "YSStarRatingKey";

    @Resource
    RedisUtil redisUtil;
    @RequestMapping(value = "/index")
    public String indexys( HttpServletRequest request, Model model){
        Map<String,Object> params = new HashMap<>(2);
        Object localService = redisUtil.get(CACHE_NAME + "button");
        Object startRating = redisUtil.get(CACHE_RATE_NAME + "button");
        model.addAttribute("localService",localService);
        model.addAttribute("startRating",startRating);
        return "imall/localservice/local_service_choose";
    }

    @RequestMapping(value = "/change")
    @ResponseBody
    public GenericResult changeService(boolean localService) {
        boolean res = redisUtil.set(CACHE_NAME+"button",localService,-1);
        logger.info("本地化服务开关操作："+res);
        return SuccessResult.create().setAttr("message", "操作成功。");
    }

    @RequestMapping(value = "/changeRate")
    @ResponseBody
    public GenericResult changeRate(boolean localService) {
        boolean res = redisUtil.set(CACHE_RATE_NAME+"button",localService,-1);
        logger.info("机构评级开关操作："+res);
        return SuccessResult.create().setAttr("message", "操作成功。");
    }
    @RequestMapping(value = "/getLocalService")
    @ResponseBody
    public GenericResult getLocalService() {
        Object localService = redisUtil.get(CACHE_NAME + "button");
        Object startRating = redisUtil.get(CACHE_RATE_NAME + "button");
        logger.info("本地化开关："+localService.toString());
        logger.info("机构评级开关："+startRating.toString());
        Map<String,String> resMap = new HashMap<>();
        resMap.put("localService", localService.toString());
        resMap.put("startRating", startRating.toString());
        return SuccessResult.create().setData(resMap);
    }

}
