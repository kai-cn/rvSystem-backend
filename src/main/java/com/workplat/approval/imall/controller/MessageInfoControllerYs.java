package com.workplat.approval.imall.controller;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.system.domain.SysRole;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.imall.entity.ImallMessageInfo;
import com.workplat.approval.imall.service.MessageInfoServiceYs;
import com.workplat.approval.imall.vo.ImallMessageInfoVo;
import com.workplat.common.Page;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.StringUtils;
import net.sf.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/imall/message")
public class MessageInfoControllerYs extends BaseWebController {

    @Autowired
    MessageInfoServiceYs messageInfoServiceYs;

    /**
     * 首页
     *
     * @return
     */
    @RequestMapping("/index")
    @ResponseBody
    public GenericResult index(HttpServletRequest request, Page page, String receiverName, String content, String sender) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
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
        Page<ImallMessageInfoVo> list = messageInfoServiceYs.list(page, receiverName, content, sender);
        resultMap.put("resultLists", list);
        return SuccessResult.create().setData(resultMap);
//        return "/imall/message/message_index";
    }

    /**
     * 收件箱
     *
     * @return
     */
    @RequestMapping("/inbox")
    public String inbox(Model model, Page page, String senderName, String content) {
        page.setPer(10);
        Page<ImallMessageInfoVo> list = messageInfoServiceYs.listInbox(page, senderName, content, SecurityUtils.getUserId().toString());
        String id = SecurityUtils.getUserId().toString();
        model.addAttribute("userId", id);
        model.addAttribute("resultLists", list);
        return "/imall/message/message_inbox";
    }

    /**
     * 发送消息页面
     *
     * @return
     */
    @RequestMapping("/add")
    public String add(Model model) {
        //查找所有用户名称
//        Map<String,String> userMap = messageInfoServiceYs.queryUserMap("0");
//        model.addAttribute("userMap",userMap);
        return "/imall/message/message_add";
    }

    /**
     * 保存消息
     *
     * @param userType
     * @return
     */
    @RequestMapping("/getUserInfo")
    @ResponseBody
    public GenericResult getUserInfo(@RequestBody(required = false) String userType) {
        List<SysRole> roles = SecurityUtils.getLoginUser().getUser().getRoles();
        boolean adminByRole = SecurityUtils.isAdminByRole(roles);
        if (!adminByRole) {
            userType = "2";//非管理员，只查询业主
        }
        JSONArray result = messageInfoServiceYs.queryUserMap(userType);
        if(!result.isEmpty()) {
            return SuccessResult.create().setData(result);
        }
        return SuccessResult.create();
    }

    @Anonymous
    @RequestMapping("/getPrincipalInfo")
    @ResponseBody
    public GenericResult getPrincipalInfo(@RequestBody(required = false) String userType) {
        userType = "2";//非管理员，只查询业主
        JSONArray result = messageInfoServiceYs.queryUserMap(userType);
        if(!result.isEmpty()) {
            return SuccessResult.create().setData(result);
        }
        return SuccessResult.create();
    }

    /**
     * 保存消息
     *
     * @param imallMessageInfoVo
     * @return
     */
    @Log(title = "消息", businessType = BusinessType.INSERT)
    @RequestMapping("/save")
    @ResponseBody
    public GenericResult save(@RequestBody ImallMessageInfoVo imallMessageInfoVo) {
        if (imallMessageInfoVo == null) {
            return FailureResult.create("数据异常，保存失败。");
        } else {
            if(CollectionUtils.isEmpty(imallMessageInfoVo.getReceiverId())) {
                return FailureResult.create("请先选择消息的接收人！");
            }
            messageInfoServiceYs.save(imallMessageInfoVo);
            return SuccessResult.create().setAttr("message", "保存成功。");
        }
    }

    /**
     * 删除消息
     *
     * @param id
     * @return
     */
    @RequestMapping("/delete")
    @ResponseBody
    public GenericResult delete(String id) {
        return null;
    }

    /**
     * 跳转到上传附件页面
     *
     * @param messageId
     * @param model
     * @return
     */
    @RequestMapping("/to/upload/{messageId}")
    public String toUploadSupplyFile(@PathVariable String messageId, Model model) {
        ImallMessageInfo messageInfo = messageInfoServiceYs.loadMessageInfoById(messageId);
        model.addAttribute("messageInfo", messageInfo);
        return "/imall/message/message_upload_file";
    }

    /**
     * 跳转到下载附件页面
     *
     * @param messageId
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping("/to/download/{messageId}")
    public GenericResult toDownloadSupplyFile(@PathVariable String messageId, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        ImallMessageInfo messageInfo = messageInfoServiceYs.loadMessageInfoById(messageId);
        resultMap.put("messageInfo", messageInfo);
        return SuccessResult.create().setData(resultMap);
//        return "/imall/message/message_download_file";
    }

    /**
     * 保存消息文件关系
     *
     * @return
     */
    @RequestMapping("/save/upload")
    @ResponseBody
    public GenericResult saveUpload( @RequestBody ImallMessageInfoVo vo) {
        FileEntity fileEntity = messageInfoServiceYs.saveUpload(vo.getMessageId(), vo.getFileId());
        return SuccessResult.create().setData(fileEntity).setAttr("file_id", fileEntity.getId());
    }

    /**
     * 删除材料
     *
     * @param fileIds
     * @return
     */
    @RequestMapping(value = "/delete/upload")
    @ResponseBody
    public GenericResult deleteUpload(String fileIds) {
        JSONArray array;
        try {
            array = messageInfoServiceYs.deleteUpload(fileIds);
        } catch (Exception e) {
            e.printStackTrace();
            return FailureResult.create("删除失败", null);
        }

        return SuccessResult.create().setAttr("successIds", array);
    }


    /**
     * 标记已读
     *
     * @param id 消息id
     * @return
     */
    @RequestMapping(value = "update/status")
    @ResponseBody
    public GenericResult updateTagByUserId(String id) {
        if (id == null) {
            return FailureResult.create("请至少选择一条消息进行操作");
        }
        if (!messageInfoServiceYs.updateStatusById(id)) {
            return FailureResult.create("系统错误，请联系管理员");
        }
        return SuccessResult.create();
    }

    /**
     * 全部已读
     *
     * @param receiverId 本机登录用户id
     * @return
     */
    @RequestMapping(value = "update/status/all")
    @ResponseBody
    public GenericResult updateTagByReceiverId(String receiverId) {
        if (receiverId == null) {
            return FailureResult.create("当前用户信息错误，请重新登录后重试");
        }
        if (!messageInfoServiceYs.updateStatusByReceiverId(receiverId)) {
            return FailureResult.create("系统错误，请联系管理员");
        }
        return SuccessResult.create();
    }

}
