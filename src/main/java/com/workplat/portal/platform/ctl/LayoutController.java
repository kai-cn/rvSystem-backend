package com.workplat.portal.platform.ctl;

import com.alibaba.fastjson.JSON;
import com.workplat.approval.base.PropertiesLoader;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.plugins.UserLoginRecordService;
import com.workplat.approval.utils.RedisUtil;
import com.workplat.common.Constants;
import com.workplat.security.IPlatAuthorizeService;
import com.workplat.security.PlatResourcePermission;
import com.workplat.utils.RMCUtils;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 平台首页设置
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-09 10:17
 **/
@Controller
@RequestMapping(value = "/platform/layout")
public class LayoutController extends BaseWebController {

    private static final String propertiesName = "web-conf.properties";

    protected static PropertiesLoader propertiesLoader = new PropertiesLoader(propertiesName);

    private static SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    private static SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM");

    private static SimpleDateFormat dayFormat = new SimpleDateFormat("MM-dd");

    @Resource
    private UserLoginRecordService userLoginRecordService;
    @Autowired
    IPlatAuthorizeService authorizeService;
    @Autowired
    RedisUtil redisUtil;

    @Value("${window_plat_id}")
    private String window_plat_id;
    @Value("${bdc_plat_id}")
    private String bdc_plat_id;

    //redis存储名字
    private static final String RESOURCE_CLICK_STORE_NAME = "resourceClick";
    //本地地址 用于替换rmc返回的_siteurl
    @Value("${site.url}")
    private String SITE_URL;

    /**
     * 首页信息
     * @param model
     * @return
     */
    @RequestMapping(value = "/index")
    public String portalIndex(Model model,HttpServletRequest request) throws Exception {
        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        // 查询人姓名
        String searchName = sessionModel.getName();
        // 查询人工号
        String attendanceId = sessionModel.getAttendanceId();
        model.addAttribute("userName",searchName);

        JSONArray resultArray = new JSONArray();
        //经常使用的资源
        if (redisUtil.hasKey(RESOURCE_CLICK_STORE_NAME + sessionModel.getId())){
            JSONObject resourceClickJson = JSONObject.fromObject(redisUtil.get(RESOURCE_CLICK_STORE_NAME + sessionModel.getId()));
            List<Map.Entry<String,Integer>> list = new ArrayList<Map.Entry<String,Integer>>(((Map<String, Integer>) JSONObject.toBean(resourceClickJson, Map.class)).entrySet());
            Collections.sort(list,new Comparator<Map.Entry<String,Integer>>() {
                //降序排序
                @Override
                public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {
                    return o2.getValue().compareTo(o1.getValue());
                }
            });
            String resourcePermitJson = RMCUtils.getResourcePermit(sessionModel.getId(), window_plat_id);
            for (Map.Entry<String,Integer> clickMap : list){
                if (resourcePermitJson.contains(clickMap.getKey())){
                    String resourceDetail = RMCUtils.getResourceDetail(clickMap.getKey());
                    if (StringUtils.isNotEmpty(resourceDetail)){
                        JSONObject resourceJson = JSONObject.fromObject(resourceDetail);
                        String hierarchy = resourceJson.getString("hierarchy");
                        if (hierarchy.contains(window_plat_id)){
                            resourceJson.put("href", resourceJson.get("href").toString().replace("_siteurl", SITE_URL));
                            resultArray.add(resourceJson);
                        }
                    }
                }
                if (resultArray.size() >= 8){
                    break;
                }
            }
        }
        model.addAttribute("resourceArray", resultArray);
        return "/layout/portal_index";
    }


    @RequestMapping(value = "/menu/click/statistics/{id}")
    @ResponseBody
    public void menuClickStatistics(@PathVariable String id){
        SessionModel sessionModel = getSessionModel();
        if (redisUtil.hasKey(RESOURCE_CLICK_STORE_NAME + sessionModel.getId())){
            JSONObject resourceClickJson = JSONObject.fromObject(redisUtil.get(RESOURCE_CLICK_STORE_NAME + sessionModel.getId()));
            if (resourceClickJson.containsKey(id)){
                resourceClickJson.put(id, Integer.parseInt(resourceClickJson.get(id).toString()) + 1);
            }else{
                resourceClickJson.put(id, 1);
            }
            redisUtil.set(RESOURCE_CLICK_STORE_NAME + sessionModel.getId(), JSON.toJSONString(resourceClickJson));

        }else{
            JSONObject obj = new JSONObject();
            obj.put(id, 1);
            redisUtil.set(RESOURCE_CLICK_STORE_NAME + sessionModel.getId(), JSON.toJSONString(obj));
        }
        if (redisUtil.hasKey(RESOURCE_CLICK_STORE_NAME)){
            JSONObject resourceClickJson = JSONObject.fromObject(redisUtil.get(RESOURCE_CLICK_STORE_NAME));
            if (resourceClickJson.containsKey(id)){
                resourceClickJson.put(id, Integer.parseInt(resourceClickJson.get(id).toString()) + 1);
            }else{
                resourceClickJson.put(id, 1);
            }
            redisUtil.set(RESOURCE_CLICK_STORE_NAME, JSON.toJSONString(resourceClickJson));
        }else{
            JSONObject obj = new JSONObject();
            obj.put(id, 1);
            redisUtil.set(RESOURCE_CLICK_STORE_NAME, JSON.toJSONString(obj));
        }
    }

    @RequestMapping(value = "/header")
    public String portalHeader() {
        return "/layout/portal_header";
    }


    @RequestMapping(value = "/menu")
    public String windowMenu(Model model, String modular, HttpServletRequest request) {


        HttpSession session = request.getSession();
        List<PlatResourcePermission> sessionMenu = new ArrayList<>();
        List<PlatResourcePermission> firstMenu = new ArrayList<>();
        List<PlatResourcePermission> lastMenu = new ArrayList<>();
        sessionMenu = session.getAttribute("MENU_JSON_JSON") == null ? null : (List<PlatResourcePermission>) session.getAttribute("MENU_JSON_JSON");

        if(sessionMenu == null) {
            SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
            List<PlatResourcePermission> permissions = authorizeService.getAuthorizedPermission(sessionModel.getId(), window_plat_id);
            permissions.sort((a,b) -> Integer.valueOf(a.getSort()).compareTo(Integer.valueOf(b.getSort())));
            //循环出根节点
            for (int i = 0; i < permissions.size(); i++) {
                PlatResourcePermission menu = permissions.get(i);
                if (menu.getLevel() == 2) {
                    firstMenu.add(menu);
                }else if (menu.getLevel().equals(4)){
                    //取出所有子菜单
                    lastMenu.add(menu);
                }
            }

            for (int i = 0; i < firstMenu.size(); i++) {
                PlatResourcePermission menu = firstMenu.get(i);
                List<PlatResourcePermission> menu2List = new ArrayList<>();
                for (int j = 0; j < permissions.size(); j++) {
                    PlatResourcePermission childMenu = permissions.get(j);
                    if (childMenu.getPId().equals(menu.getId())) {
                        menu2List.add(childMenu);
                    }
                }

                //循环配置第三级菜单
                for (int k = 0; k < menu2List.size(); k++) {
                    PlatResourcePermission menuBean = menu2List.get(k);
                    List<PlatResourcePermission> menu3List = new ArrayList<>();
                    for (int l = 0; l < lastMenu.size(); l++) {
                        PlatResourcePermission menuBean1ast = lastMenu.get(l);
                        if(menuBean1ast.getPId().equals(menuBean.getId())){
                            menu3List.add(menuBean1ast);
                        }
                    }
                    menuBean.setChildMenus(menu3List);
                }
                menu.setChildMenus(menu2List);
            }
            session.setAttribute("MENU_JSON_JSON",firstMenu);
        }else{
            firstMenu = sessionMenu;
        }
        model.addAttribute("modular", modular);
        model.addAttribute("firstMenu", firstMenu);
        return "/layout/window_portal_menu";
    }

    @RequestMapping(value = "/index/bdc")
    public String estateIndex() {
        return "/layout/estate_portal_index";
    }

    @RequestMapping(value = "/menu/bdc")
    public String estatePlatForm(Model model, String modular, HttpServletRequest request) {
        model.addAttribute("modular", modular);

        HttpSession session = request.getSession();

        String result = session.getAttribute("MENU_JSON")==null?null:session.getAttribute("MENU_JSON").toString();

        if(result == null){
            List<PlatResourcePermission> secondMenu = new ArrayList<>();
            //获取不动产平台的栏目权限
            SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
            List<PlatResourcePermission> permissions = authorizeService.getAuthorizedPermission(sessionModel.getId(), bdc_plat_id);
            permissions.sort((a,b) -> Integer.valueOf(a.getSort()).compareTo(Integer.valueOf(b.getSort())));
            //循环出根节点
            for (int i = 0; i < permissions.size(); i++) {
                PlatResourcePermission menu = permissions.get(i);
                if (menu.getLevel() == 2) {
                    secondMenu.add(menu);
                }
            }
            for (int i = 0; i < secondMenu.size(); i++) {
                PlatResourcePermission menu = secondMenu.get(i);
                List<PlatResourcePermission> childMenus = new ArrayList<>();
                for (int j = 0; j < permissions.size(); j++) {
                    PlatResourcePermission childMenu = permissions.get(j);
                    if (childMenu.getPId().equals(menu.getId())) {
                        childMenus.add(childMenu);
                    }
                }
                menu.setChildMenus(childMenus);
            }
            model.addAttribute("secondMenu", secondMenu);
        }

        return "/layout/estate_portal_menu";
    }

    @RequestMapping(value = "/footer")
    public String portalFooter() {
        return "/layout/portal_footer";
    }

    /**
     * 应用中心
     *
     * @return
     */
    @RequestMapping(value = "/appcenter")
    public String appCenter(Model model,HttpServletRequest request) {

        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        //获取用户在rmc资源管理平台上授权应用清单

        List<PlatResourcePermission> permissions = authorizeService.getApplicationPermission(sessionModel.getId());

        model.addAttribute("apps", permissions);

        return "/app_center";
    }

}
