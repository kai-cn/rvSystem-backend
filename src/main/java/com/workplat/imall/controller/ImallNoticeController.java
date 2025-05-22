package com.workplat.imall.controller;

import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.entity.Bureau;
import com.workplat.approval.file.service.FileEntityService;
import com.workplat.approval.manage.system.BureauService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.entity.ImallNotice;
import com.workplat.imall.entity.ImallNoticeFile;
import com.workplat.imall.service.ImallNoticeFileService;
import com.workplat.imall.service.ImallNoticeService;
import com.workplat.imall.vo.notice.ImallNoticeVo;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/2/20 15:48
 * Description:
 */
@Controller
@RequestMapping("/imall/notice")
public class ImallNoticeController extends BaseWebController {

    @Resource
    ImallNoticeService noticeService;

    @Resource
    BureauService bureauService;

    @Resource
    FileEntityService fileEntityService;

    @Resource
    ImallNoticeFileService noticeFileService;


    @RequestMapping("/index")
    public String index() {
        return "/imall/notice/notice_index";
    }

    /**
     * 通知类型
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/notice/type/json", produces = "application/json;charset=utf-8")
    @ResponseBody
    public JSONArray noticeTypeJson(HttpServletRequest request) {
        // 通知类型
        Map<String, String> noticeType = CacheDict.dictMap.get(DictionaryConstants.IMALL_NOTICE_TYPE);

        JSONArray array = new JSONArray();
        JSONObject json = new JSONObject();
        for (String key : noticeType.keySet()) {
            json.put("id", key);
            json.put("pid", "");
            json.put("name", noticeType.get(key));
            array.add(json);
        }
        return array;
    }

    /**
     * 通知内容列表
     *
     * @param request
     * @param page
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping("/list")
    public GenericResult list(HttpServletRequest request, Page page, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        // 通知类型
        Map<String, String> noticeTypeMap = CacheDict.dictMap.get(DictionaryConstants.IMALL_NOTICE_TYPE);

        String noticeType = request.getParameter("noticeType");
        if(StringUtils.isBlank(noticeType)){
           return FailureResult.create("通知类型参数不能为空！");
        }
        String title = request.getParameter("title");

        page.setPer(10);

        Map<String, Object> params = new HashMap<>(16);

        if (StringUtils.isNotBlank(title)) {
            params.put("like(title)", "%" + title + "%");
        }

        //必要参数
        params.put("type", noticeType);
        params.put("sort(createDate)", "desc");

        List<ImallNotice> notices = noticeService.listNotice(page, params);

        page.setResultList(notices);
        page.page(noticeService.countNotice(params));

        resultMap.put("noticeTypeName", noticeTypeMap.get(noticeType));
        resultMap.put("noticeType", noticeType);
        resultMap.put("page", page);
        return SuccessResult.create().setData(resultMap);

        /*model.addAttribute("noticeTypeName", noticeTypeMap.get(noticeType));
        model.addAttribute("noticeType", noticeType);
        model.addAttribute("page", page);

        return "/imall/notice/notice_list";*/
    }

    /**
     * 内容添加
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping("/add")
    @ResponseBody
    public GenericResult addNotice(HttpServletRequest request, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String noticeType = request.getParameter("noticeType");
        resultMap.put("noticeType", noticeType);
//        model.addAttribute("noticeType", noticeType);
        // 通知类型
        Map<String, String> noticeTypeMap = CacheDict.dictMap.get(DictionaryConstants.IMALL_NOTICE_TYPE);
        resultMap.put("noticeTypeMap", noticeTypeMap);
        return SuccessResult.create().setData(resultMap);
//        model.addAttribute("noticeTypeMap", noticeTypeMap);
//        return "/imall/notice/notice_add";
    }

    /**
     * 保存通知
     */
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @RequestMapping("/save")
    @ResponseBody
    public GenericResult saveNotice(@RequestBody ImallNoticeVo vo) {
        Bureau publisher = bureauService.findByBureauCode(vo.getBureauId());
        ImallNotice imallNotice = new ImallNotice();
        imallNotice.setPublisher(publisher);
        imallNotice.setTitle(vo.getTitle());
        imallNotice.setContent(vo.getContent());
        imallNotice.setType(vo.getNoticeType());
        imallNotice.setCreateDate(new Date());
        noticeService.save(imallNotice);
        return SuccessResult.create().setData(imallNotice.getId());
    }


    /**
     * 删除通知
     * @return
     */
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @RequestMapping("/delete")
    @ResponseBody
    public GenericResult deleteNotice(@RequestBody ImallNoticeVo vo) {
        ImallNotice notice = noticeService.loadNoticeById(vo.getNoticeId());
        notice.setDeleted(true);
        noticeService.update(notice);
        return SuccessResult.create();
    }

    /**
     * 恢复通知
     * @return
     */
    @RequestMapping("/recover")
    @ResponseBody
    public GenericResult recoverNotice(@RequestBody ImallNoticeVo vo) {
        ImallNotice notice = noticeService.loadNoticeById(vo.getNoticeId());
        notice.setDeleted(false);
        noticeService.update(notice);
        return SuccessResult.create();
    }

    /**
     * 选择机构
     *
     * @return
     */
    @RequestMapping("/choose/jg")
    public String chooseJG() {
        return "/imall/notice/notice_choose_jg";
    }


    /**
     * 跳转到上传附件页面
     *
     * @param noticeId
     * @param model
     * @return
     */
    @RequestMapping("/to/upload/{noticeId}")
    public String toUploadSupplyFile(@PathVariable String noticeId, Model model) {
        ImallNotice notice = noticeService.loadNoticeById(noticeId);
        model.addAttribute("notice", notice);
        return "/imall/notice/notice_upload_file";
    }


    @RequestMapping(value = "/annex/bind")
    @ResponseBody
    public GenericResult annexBind(@RequestBody ImallNoticeVo vo) {


        ImallNotice notice = noticeService.loadNoticeById(vo.getNoticeId());
        FileEntity fileEntity = fileEntityService.findById(vo.getFileId());
        ImallNoticeFile noticeFile = new ImallNoticeFile();
        noticeFile.setNotice(notice);
        noticeFile.setFileName(fileEntity.getFileName());
        noticeFile.setFileId(fileEntity.getId());
        noticeFileService.save(noticeFile);

        return SuccessResult.create().setData(fileEntity).setAttr("file_id", fileEntity.getId());
    }

    /**
     * 删除材料
     *
     * @return
     */
    @RequestMapping(value = "/annex/delete")
    @ResponseBody
    public GenericResult annexFileDelete(@RequestBody ImallNoticeVo vo) {

        JSONArray array = new JSONArray();
        String[] fileId = vo.getFileIds().split(",");

        for (String id : fileId) {
            try {
                ImallNoticeFile file = noticeFileService.loadFileById(id);
                fileEntityService.delete(file.getFileId());
                noticeFileService.delete(file);
                array.add(id);
            } catch (Exception e) {
                e.printStackTrace();
                return FailureResult.create("删除失败", null);
            }
        }

        return SuccessResult.create().setAttr("successIds", array);
    }

}
