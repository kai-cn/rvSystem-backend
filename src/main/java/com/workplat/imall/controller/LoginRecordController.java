package com.workplat.imall.controller;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.common.Page;
import com.workplat.imall.service.login.LoginRecordService;
import com.workplat.imall.vo.login.LoginRecordVo;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/imall/login/record")
public class LoginRecordController extends BaseWebController {

    @Autowired
    private LoginRecordService loginRecordService;

    @RequestMapping("/index")
    public String index(Page page, HttpServletRequest request, Model model){

        try {
            request.setCharacterEncoding("UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }

        page.setPer(10);

        Map<String,Object> map = new HashMap<>();
        String accountNo = request.getParameter("accountNo");
        String unitName = request.getParameter("unitName");
        String ipAddress = request.getParameter("ipAddress");
        if(StringUtils.isNotBlank(accountNo)){
            map.put("like(loginInfo.username)","%" + accountNo + "%");
        }
        if(StringUtils.isNotBlank(unitName)){
            map.put("like(unitName)","%" + unitName + "%");
        }
        if(StringUtils.isNotBlank(ipAddress)){
            map.put("like(ipAddr)","%" + ipAddress + "%");
        }
        List<LoginRecordVo> list = loginRecordService.search(page,map);
        int count = loginRecordService.countSearch(map);


        page.setResultList(list);
        page.page(count);
        model.addAttribute("page",page);
        return "imall/login/login_record_index";
    }
}
