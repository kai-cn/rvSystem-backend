package com.workplat.imall.controller;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.framework.security.LoginUser;
import com.ruoyi.project.system.domain.SysUser;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Constants;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyQualification;
import com.workplat.imall.service.AgencyQualificationService;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.vo.AgencyQualificationVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.EmptyUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.utils.SecurityUtils.isAdminByRole;

/**
 * 中介机构评级
 *
 * @author RuwenZhang
 * @version 1.0.0
 * @description AgencyStarRatingController
 * @email 1442625707@qq.com
 * @since 2022/4/13 14:37
 */
@Controller
@RequestMapping(value = "/agency/star")
public class AgencyStarRatingController extends BaseWebController {


    @Autowired
    private AgencyService agencyService;
    @Autowired
    private AgencyQualificationService agencyQualificationService;


    @ResponseBody
    @RequestMapping(value = "/index")
    public GenericResult index(Page page, HttpServletRequest request, Model model) throws ParseException {
        /*SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        String adminsStr = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        if (StringUtils.isNotBlank(adminsStr) && adminsStr.contains(sessionModel.getId())) {
            model.addAttribute("isAdmin", true);
        } else {
            model.addAttribute("isAdmin", false);
        }*/
        Map<String, Object> resultMap = new LinkedHashMap<>();
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        resultMap.put("isAdmin", isAdminByRole(user.getRoles()));

        String curPage = request.getParameter("curPage");
        if (StringUtils.isNotBlank(curPage)) {
            page.setCurPage(Integer.valueOf(curPage));
        }
        String perPage = request.getParameter("perPage");
        if (StringUtils.isNotBlank(perPage)) {
            page.setPer(Integer.valueOf(perPage));
        } else {
            page.setPer(10);
        }

        Map<String, Object> params = new HashMap<>(16);
        params.put("deleted",false);
        params.put("agencyReviewInfo.adopt", "1");
        params.put("sort(createDate)", "desc");
        String socialCreditCode = request.getParameter("socialCreditCode");
        if (EmptyUtil.isNotEmpty(socialCreditCode)) {
            params.put("shxydm",socialCreditCode);
        }
        String agencyName = request.getParameter("agencyName");
        if (EmptyUtil.isNotEmpty(agencyName)) {
            params.put("name", agencyName);
        }
        String starRating = request.getParameter("starRating");
        if (EmptyUtil.isNotEmpty(starRating)) {
            params.put("starRating", starRating);
        }
        List<AgencyQualificationVO> qualificationVOS = agencyQualificationService.queryForStarRating(page, params);
        int size = agencyQualificationService.queryForStarRatingCount(params);
        page.setResultList(qualificationVOS);
        page.page(size);
        resultMap.put("page", page);
        return SuccessResult.create().setData(resultMap);
        /*model.addAttribute("page", page);
        return "imall/audit/agency_star";*/

    }


    /**
     * 跳转变更中介星级页面
     *
     * @return
     */
    @ResponseBody
    @RequestMapping("/update/{agencyId}")
    public GenericResult updateStar(@PathVariable String agencyId, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        AgencyQualificationVO vo = new AgencyQualificationVO();
        vo.setId(agencyId);
        AgencyQualificationVO qualificationVO = agencyQualificationService.findById(vo);
        resultMap.put("agencyInfo", qualificationVO);
        return SuccessResult.create().setData(resultMap);

//        return "imall/audit/agency_star_update";
    }


    /**
     * 更新中介星级评价
     *
     * @param
     * @return
     */
    @CrossOrigin
    @ResponseBody
    @PostMapping(value = "/update/star"/*, produces = "application/json; charset=utf-8"*/)
    public GenericResult updateStar(@RequestBody AgencyQualificationVO agencyQualificationVO) {
        try {
            if (EmptyUtil.isNull(agencyQualificationVO) || EmptyUtil.isEmpty(agencyQualificationVO.getId())) {
                return FailureResult.create("更新失败");
            }
            AgencyQualification agencyQualification = agencyQualificationService.findById(agencyQualificationVO.getId());
            if (EmptyUtil.isNull(agencyQualification)) {
                return FailureResult.create("未找到该条记录。");
            }
            String starRating = agencyQualificationVO.getStarRating();
            if (EmptyUtil.isEmpty(starRating)) {
                return FailureResult.create("星级评价为空");
            }
            try {
                Double starRatingDouble = Double.valueOf(starRating);
                if (starRatingDouble > 5 || starRatingDouble < 0) {
                    return FailureResult.create("星级评价格式错误");
                }
            } catch (Exception e) {
                return FailureResult.create("星级评价格式错误");
            }
            agencyQualification.setStarRating(starRating);
            agencyQualificationService.update(agencyQualification);
        } catch (Exception e) {
            e.printStackTrace();
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create().setAttr("message", "更新成功。");
    }

}
