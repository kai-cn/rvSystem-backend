package com.workplat.approval.imall.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.workplat.approval.file.service.FileEntityService;
import com.workplat.approval.imall.constant.ImallConstant;
import com.workplat.approval.imall.entity.ImallMessageFile;
import com.workplat.approval.imall.entity.ImallMessageInfo;
import com.workplat.approval.imall.service.MessageInfoServiceYs;
import com.workplat.approval.imall.vo.ImallMessageInfoVo;
import com.workplat.approval.imall.vo.ImallMessagePageVO;
import com.workplat.approval.plat.api.YsFileApi;
import com.workplat.cache.CacheProperties;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.EmptyUtil;
import com.workplat.utils.RMCUtils;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import net.sf.json.JSONArray;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * 中介超市消息中心接口
 */
@RestController
@RequestMapping(value = "/api/imall/message")
public class MessageInfoYsApi {
    //RMC RSA公钥
    private static final String RMC_RSA_PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCCR108s3KIaaArf6fB+Fy4jNvQg5diM03mBgbTlH/Q5iYiy/cyNOb69COCzn58XT5DcTEpsoibisfMGq8znEjHpgShPd6iZvPB8hDkIll8/XPH6yvia66boNM6aWy2H5P9+Q9ZKQ1C9nN+PzrQbIdhr7H+XcuWo+PkvlhYUKEDhwIDAQAB";

    @Autowired
    private MessageInfoServiceYs messageInfoServiceYs;
    @Autowired
    private FileEntityService fileEntityService;
    @Autowired
    private YsFileApi ysFileApi;

    private String ysrmzfbgs = "7f0000010000000072c7c80f000001d6";
    private static List<String> receiverIdAdmin = new ArrayList<>(Arrays.asList("7f0000010000000072c7c80f000001d6","7f000001000000004d548874000002c8","7f00000100000000464a90c2ffffff85"));

    /**
     * 获取当前用户收到的消息
     *
     * @param imallMessagePageVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/list", produces = "application/json; charset=utf-8")
    public GenericResult listByUserId(@RequestBody ImallMessagePageVO imallMessagePageVO) {
        String receiverId = imallMessagePageVO.getReceiverId();
        if (receiverId == null) {
            return FailureResult.create("当前用户信息错误，请重新登录后重试");
        }
        imallMessagePageVO.setPer(imallMessagePageVO.getPerPage());
        ImallMessagePageVO page = messageInfoServiceYs.listByReceiverId(receiverId, imallMessagePageVO);
        return SuccessResult.create().setData(page);
    }

    /**
     * 发送消息
     *
     * @param imallMessageInfoVo
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/sendmail", produces = "application/json; charset=utf-8")
    public GenericResult sendmail(@RequestBody ImallMessageInfoVo imallMessageInfoVo) {
        if (EmptyUtil.isNotNull(imallMessageInfoVo)) {
            return FailureResult.create("数据异常，保存失败。");
        }
        if (EmptyUtil.isNotEmpty(imallMessageInfoVo.getReceiverId())) {
            return FailureResult.create("接受用户信息错误，请重新登录后重试");
        }
        if (EmptyUtil.isNotEmpty(imallMessageInfoVo.getSenderId())) {
            return FailureResult.create("当前发送用户信息错误，请重新登录后重试");
        }
        if (EmptyUtil.isNotEmpty(imallMessageInfoVo.getContent())) {
            return FailureResult.create("消息内容错误");
        }
        messageInfoServiceYs.save(imallMessageInfoVo);
        return SuccessResult.create().setAttr("message", "保存成功。");
    }

    /**
     * 发送消息给管理员
     *
     * @param imallMessageInfoVo
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/sendmailAdmin", produces = "application/json; charset=utf-8")
    public GenericResult sendmailAdmin(@RequestBody ImallMessageInfoVo imallMessageInfoVo) {
        if (EmptyUtil.isNull(imallMessageInfoVo)) {
            return FailureResult.create("数据异常，保存失败。");
        }
        //消息内容
        if (EmptyUtil.isEmpty(imallMessageInfoVo.getContent())) {
            return FailureResult.create("消息内容错误");
        }
        //发送用户id
        String senderId = imallMessageInfoVo.getSenderId();
        if (EmptyUtil.isEmpty(senderId)) {
            return FailureResult.create("用户信息错误，请重新登录后重试");
        }
        //发送用户名称
        if (EmptyUtil.isEmpty(imallMessageInfoVo.getSender())) {
            return FailureResult.create("用户信息错误，请重新登录后重试");
        }
        //xxxxxxxxxxxx获取发送者用户名称xxxxxxxxxxxx暂没解决
//        //获取当前用户id
//        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
//        try {
//            String encode = URLEncoder.encode(SsoRSAUtil.encrypt(URLEncoder.encode(sessionModel.getId(), "UTF-8"), RMC_RSA_PUBLIC_KEY));
//        } catch (Exception e) {
//            return FailureResult.create("e");
//        }
        /*String userInfo = RMCUtils.userInfo(senderId);
        JSONObject json = JSON.parseObject(userInfo);
        if (json.containsKey("data")) {
            JSONObject data = json.getJSONObject("data");
            if (data.containsKey("name")) {
                imallMessageInfoVo.setSender(data.getString("name"));
            }
        }*/
        imallMessageInfoVo.setSender(SecurityUtils.getLoginUser().getUser().getNickName());
        //接受用户id,是zhongjie管理员
        /*String adminId = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        if (EmptyUtil.isEmpty(adminId)) {
            return FailureResult.create("接受用户信息错误，请重新登录后重试");
        }*/
        ImallMessageInfo imallMessageInfo = new ImallMessageInfo();
        imallMessageInfo.setReceiverId(ysrmzfbgs);//管理员设为玉山县人民政府办公室 3个玉山的账号

        BeanUtils.copyProperties(imallMessageInfoVo, imallMessageInfo);
        imallMessageInfo.setSenderName(imallMessageInfoVo.getSender());
        imallMessageInfo.setCreateDate(new Date());
        imallMessageInfo.setStatus(ImallConstant.MESSAGE_STATE_0);
        imallMessageInfo.setState(ImallConstant.MESSAGE_STATE_0);
        String messageId = messageInfoServiceYs.saveInfo(imallMessageInfo);
        return SuccessResult.create().setData(messageId).setAttr("message", "保存成功。").setAttr("messageId", messageId);
    }

    /**
     * 发送消息且附带文件给管理员
     *
     * @param imallMessageInfoVo
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/sendmailAdminFile")
    public GenericResult sendmailAdminFile(ImallMessageInfoVo imallMessageInfoVo, MultipartFile file) {
        if (EmptyUtil.isNull(imallMessageInfoVo)) {
            return FailureResult.create("数据异常，保存失败。");
        }
        //消息内容
        if (EmptyUtil.isEmpty(imallMessageInfoVo.getContent())) {
            return FailureResult.create("消息内容错误");
        }
        //发送用户id
        String senderId = imallMessageInfoVo.getSenderId();
        if (EmptyUtil.isEmpty(senderId)) {
            return FailureResult.create("接受用户信息错误，请重新登录后重试");
        }
        //发送用户名称
        if (EmptyUtil.isEmpty(imallMessageInfoVo.getSender())) {
            return FailureResult.create("接受用户信息错误，请重新登录后重试");
        }
        imallMessageInfoVo.setSender(SecurityUtils.getLoginUser().getUser().getNickName());
        /*String userInfo = RMCUtils.userInfo(senderId);
        JSONObject json = JSON.parseObject(userInfo);
        if (json.containsKey("data")) {
            JSONObject data = json.getJSONObject("data");
            if (data.containsKey("name")) {
                imallMessageInfoVo.setSender(data.getString("name"));
//                imallMessageInfo.setSenderName(data.getString("name"));
            }
        }*/
        //接受用户id,是zhongjie管理员
        /*String adminId = CacheProperties.propertiesMap.get("IMALL.ADMINS");
        if (EmptyUtil.isEmpty(adminId)) {
            return FailureResult.create("接受用户信息错误，请重新登录后重试");
        }*/

        for (String receiverId : receiverIdAdmin) {
            ImallMessageInfo imallMessageInfo = new ImallMessageInfo();
            imallMessageInfo.setReceiverId(receiverId);//管理员设为玉山县人民政府办公室 3个玉山的账号

            BeanUtils.copyProperties(imallMessageInfoVo, imallMessageInfo);
            imallMessageInfo.setSenderName(imallMessageInfoVo.getSender());
            imallMessageInfo.setCreateDate(new Date());
            imallMessageInfo.setStatus(ImallConstant.MESSAGE_STATE_0);
            imallMessageInfo.setState(ImallConstant.MESSAGE_STATE_0);
            String messageId = messageInfoServiceYs.saveInfo(imallMessageInfo);
            saveUploadFile(messageId, file);
        }
        return SuccessResult.create().setAttr("message", "保存成功。");
    }

    /**
     * 保存消息文件关系
     *
     * @param messageId
     * @param fileId
     * @return
     */
    @CrossOrigin
    @ResponseBody
    @ApiOperation(value = "1、保存消息与附件关系")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "messageId", value = "消息id", defaultValue = "", dataType = "String", required = true, paramType = "query"),
            @ApiImplicitParam(name = "fileId", value = "文件id", defaultValue = "", dataType = "String", required = true, paramType = "query")
    })
    @GetMapping(value = "/save/upload")
    public GenericResult saveUpload(@RequestParam(defaultValue = "") String messageId, @RequestParam(defaultValue = "") String fileId) {
        ImallMessageInfo imallMessageInfo = messageInfoServiceYs.loadMessageInfoById(messageId);
        if (EmptyUtil.isNull(imallMessageInfo)) {
            return FailureResult.create("消息id错误，请联系管理员");
        }
        ArrayList<String> failIds = new ArrayList<>();
        if (EmptyUtil.isNotEmpty(fileId)) {
            String[] split = fileId.split(",");
            for (String file : split) {
                if (EmptyUtil.isEmpty(file)) {
                    continue;
                }
                FileEntity fileEntityOne = fileEntityService.findById(file);
                if (EmptyUtil.isNull(fileEntityOne)) {
//                    return FailureResult.create("附件id错误，请联系管理员");
                    failIds.add(file);
                }
                messageInfoServiceYs.saveUpload(messageId, file);
            }
        }
        //不管文件是否绑定成功，都返回SuccessResult
        //data返回失败的文件id
        return SuccessResult.create().setData(failIds);
    }

    /**
     * 保存文件，并保存消息与附件关系(暂不使用)
     *
     * @param messageId
     * @param file
     * @return
     */
    @CrossOrigin
    @ResponseBody
    @ApiOperation(value = "1、保存文件，并保存消息与附件关系")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "messageId", value = "消息id", defaultValue = "", dataType = "String", required = true, paramType = "query"),
            @ApiImplicitParam(name = "file", value = "文件", dataType = "MultipartFile", required = true, paramType = "query")
    })
    @GetMapping(value = "/save/upload/file")
    public GenericResult saveUploadFile(@RequestParam(defaultValue = "") String messageId, @RequestParam MultipartFile file) {
        String fileId;
        try {
            GenericResult upload = ysFileApi.upload(file);
            FileEntity data = (FileEntity) upload.get("data");
            fileId = data.getId();
        } catch (Exception e) {
            return FailureResult.create("文件保存错误，请联系管理员");
        }
        FileEntity fileEntityOne = fileEntityService.findById(fileId);
        if (EmptyUtil.isNull(fileEntityOne)) {
            return FailureResult.create("消息id错误，请联系管理员");
        }
        ImallMessageInfo imallMessageInfo = messageInfoServiceYs.loadMessageInfoById(messageId);
        if (EmptyUtil.isNull(imallMessageInfo)) {
            return FailureResult.create("附件id错误，请联系管理员");
        }
        FileEntity fileEntity = messageInfoServiceYs.saveUpload(messageId, fileId);
        return SuccessResult.create().setData(fileEntity).setAttr("fileId", fileEntity.getId());
    }

    //如果创建一个直接保存邮件和附件的接口，需要创建一个vo对象

    /**
     * 发送消息
     *
     * @param imallMessageInfoVo
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/sendmail/file", produces = "application/json; charset=utf-8")
    public GenericResult sendmailFile(@RequestBody ImallMessageInfoVo imallMessageInfoVo) {
        if (EmptyUtil.isNotNull(imallMessageInfoVo)) {
            return FailureResult.create("数据异常，保存失败。");
        }
        if (EmptyUtil.isNotEmpty(imallMessageInfoVo.getReceiverId())) {
            return FailureResult.create("接受用户信息错误，请重新登录后重试");
        }
        if (EmptyUtil.isNotEmpty(imallMessageInfoVo.getSenderId())) {
            return FailureResult.create("当前发送用户信息错误，请重新登录后重试");
        }
        if (EmptyUtil.isNotEmpty(imallMessageInfoVo.getContent())) {
            return FailureResult.create("消息内容错误");
        }
        messageInfoServiceYs.save(imallMessageInfoVo);
        return SuccessResult.create().setAttr("message", "保存成功。");
    }

    /**
     * 通过邮件_获取文件id
     *
     * @param messageId
     * @return
     */
    @CrossOrigin
    @RequestMapping("/files")
    @ResponseBody
    @ApiOperation(value = "1、通过邮件_获取文件id")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "messageId", value = "消息id", defaultValue = "", dataType = "String", required = true, paramType = "query"),
    })
    @GetMapping(value = "/files")
    public GenericResult getFileId(@RequestParam(defaultValue = "") String messageId) {
//        Map<String, Object> result = Maps.newLinkedHashMap();
        ImallMessageInfo messageInfo = messageInfoServiceYs.loadMessageInfoById(messageId);
        if (EmptyUtil.isNull(messageInfo)) {
            return FailureResult.create("消息id错误，请联系管理员");
        }
        List<ImallMessageFile> messageFiles = messageInfo.getMessageFiles();
        if (EmptyUtil.isNull(messageFiles)) {
            return FailureResult.create("消息id错误，请联系管理员");
        }
        JSONArray fileArray = new JSONArray();
        for (ImallMessageFile messageFile : messageFiles) {
            net.sf.json.JSONObject meterialJson = new net.sf.json.JSONObject();
            meterialJson.put("fileId", messageFile.getFileId());
            fileArray.add(meterialJson);
        }
//        result.put("fileArray", fileArray);
        return SuccessResult.create().setData(fileArray);
    }

    /**
     * 标记已读
     *
     * @param param
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "update/status", produces = "application/json; charset=utf-8")
    public GenericResult updateTagByUserId(@RequestBody Map<String, String> param) {
        String id = param.get("id");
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
     * @param param
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "update/status/all", produces = "application/json; charset=utf-8")
    public GenericResult updateTagByReceiverId(@RequestBody Map<String, String> param) {
        String receiverId = param.get("receiverId");
        if (receiverId == null) {
            return FailureResult.create("当前用户信息错误，请重新登录后重试");
        }
        if (!messageInfoServiceYs.updateStatusByReceiverId(receiverId)) {
            return FailureResult.create("系统错误，请联系管理员");
        }
        return SuccessResult.create();
    }

    /**
     * 获取未读数量
     *
     * @param param
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "unread/count")
    public GenericResult getUnreadCount(@RequestBody Map<String, String> param) {
        String receiverId = param.get("receiverId");
        if (receiverId == null) {
            return FailureResult.create("请至少选择一条消息进行操作");
        }
        Map<String, Object> unreadCount = messageInfoServiceYs.getUnreadCount(receiverId);
        return SuccessResult.create().setData(unreadCount);
    }

}
