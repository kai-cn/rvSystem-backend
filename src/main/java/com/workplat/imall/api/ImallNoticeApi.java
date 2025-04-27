package com.workplat.imall.api;

import com.google.common.collect.Maps;
import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.entity.Bureau;
import com.workplat.approval.manage.system.BureauService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.entity.ImallNotice;
import com.workplat.imall.entity.ImallNoticeFile;
import com.workplat.imall.service.ImallNoticeService;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.DateTimeUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/2/21 16:01
 * Description:
 */
@Api(tags = "中介超市通知公告API")
@RestController
@CrossOrigin(allowCredentials = "true", methods = {RequestMethod.POST, RequestMethod.GET}, originPatterns = "*")
@RequestMapping("/api/imall/notice")
@Slf4j
public class ImallNoticeApi {

    @Resource
    BureauService bureauService;

    @Resource
    ImallNoticeService imallNoticeService;

    @Anonymous
    @ApiOperation(value = "通知公告类型")
    @GetMapping(value = "/type/map", produces = "application/json; charset=utf-8")
    public GenericResult getNoticeMap() {
        // 通知类型
        Map<String, String> noticeTypeMap = CacheDict.dictMap.get(DictionaryConstants.IMALL_NOTICE_TYPE);
        if (noticeTypeMap == null) {
            return FailureResult.create("获取通知公告类型错误。");
        } else {
            return SuccessResult.create().setData(noticeTypeMap);
        }
    }

    @ApiOperation(value = "获取行政区域")
    @GetMapping(value = "/bureauMap", produces = "application/json; charset=utf-8")
    public GenericResult getBureau() {
        JSONArray array = new JSONArray();
        Map<String, Object> params = Maps.newHashMap();
        params.put("disabled", false);
        params.put("<>(updateSign)", "3");
        params.put("notnull(parentId)", null);
        params.put("sort(sortId)", "asc");
        params.put("sort(enterCenter)", "desc");
        List<Bureau> bureaus = bureauService.listBureau(params);
        bureaus.forEach(b -> {
            JSONObject json = new JSONObject();
            json.put("name", b.getBureauName());
            json.put("id", b.getId());
            json.put("pId", b.getParentId());
            if (b.getId().equals(b.getParentId())) {
                json.put("isParent", true);
                json.put("open", true);
                json.put("orgType", "organzation");
            } else {
                json.put("isParent", false);
                json.put("orgType", "dept");
            }
            array.add(json);
        });
        return SuccessResult.create().setData(array);
    }

    @Anonymous
    @ApiOperation(value = "查询中介超市通知公告（列表）")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "title", value = "通知公告名称", required = false, dataType = "String"),
            @ApiImplicitParam(name = "beginDate", value = "开始日期(年-月-日)", required = false, dataType = "Date"),
            @ApiImplicitParam(name = "endDate", value = "结束日期(年-月-日)", required = false, dataType = "Date"),
            @ApiImplicitParam(name = "noticeType", value = "公告类型Id", required = false, dataType = "String"),
            @ApiImplicitParam(name = "bureauCode", value = "区域编号", required = false, dataType = "String"),

            @ApiImplicitParam(name = "curPage", value = "当前页数", required = false, dataType = "int"),
            @ApiImplicitParam(name = "perPage", value = "每页数量", required = false, dataType = "int"),


    })
    @PostMapping(value = "/search", produces = "application/json; charset=utf-8")
    public GenericResult getNotices(@RequestBody JSONObject jsonParam) {
        Map<String, Object> params = Maps.newHashMap();
        String title = "";
        if (jsonParam.has("title") && StringUtils.isNotBlank(title = jsonParam.getString("title"))) {
            params.put("like(title)", "%" + title + "%");
        }
        String noticeType = "";
        if (jsonParam.has("noticeType") && StringUtils.isNotBlank(noticeType = jsonParam.getString("noticeType"))) {
            params.put("type", noticeType);
        }
        String bureauCode = "";
        if (jsonParam.has("bureauCode") && StringUtils.isNotBlank(bureauCode = jsonParam.getString("bureauCode"))) {
            params.put("publisher.id", bureauCode);
        }
        params.put("deleted", false);

        params.put("sort(createDate)","desc");

        Page page = new Page();
        int perPage = 10;
        try {
            if (jsonParam.has("perPage")) {
                perPage = jsonParam.getInt("perPage");
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        page.setPer(perPage);

        int curPage = 1;
        try {
            if (jsonParam.has("curPage")) {
                curPage = jsonParam.getInt("curPage");
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        page.setCurPage(curPage);

        Date beginDate = null;
        try {
            if (jsonParam.has("beginDate")) {
                beginDate = DateTimeUtils.parse(jsonParam.getString("beginDate"),DateTimeUtils.YYYYMMDD_EN);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        Date endDate = null;
        try {
            if (jsonParam.has("endDate")) {
                endDate = DateTimeUtils.parse(jsonParam.getString("endDate"),DateTimeUtils.YYYYMMDD_EN);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        String dateStr = "";
        if (beginDate != null) {
            String beginDateStr = DateTimeUtils.format(beginDate,DateTimeUtils.YYYYMMDD_EN);
            dateStr += " createDate >= to_date('" + beginDateStr + "', 'yyyy-MM-dd') ";
        }
        if (endDate != null) {
            String endDateStr = DateTimeUtils.format(endDate,DateTimeUtils.YYYYMMDD_EN);
            if (StringUtils.isEmpty(dateStr)) {
                dateStr = " createDate <= to_date('" + endDateStr + "', 'yyyy-MM-dd') ";
            } else {
                dateStr += " AND createDate <= to_date('" + endDateStr + "', 'yyyy-MM-dd') ";
            }
        }
        if (StringUtils.isNotBlank(dateStr)) {
            params.put("sqlstring", dateStr);
        }

        page.page(imallNoticeService.queryForCount(params));
        List<ImallNotice> notices = imallNoticeService.queryForPage(page, params);
        List<Map<String, String>> maps = convertNoticeList(notices);
        page.setResultList(maps);

        return SuccessResult.create().setData(page);
    }


    @Anonymous
    @ApiOperation(value = "获取通知公告")
    @ApiImplicitParam(name = "id", value = "通知公告id", required = true, dataType = "String")
    @PostMapping(value = "/get/notice", produces = "application/json; charset=utf-8")
    public GenericResult getNotice(@RequestBody JSONObject jsonParam) {
        SuccessResult successResult = SuccessResult.create();
        if (jsonParam.has("id")) {
            String id = jsonParam.getString("id");
            ImallNotice notice = imallNoticeService.loadNoticeById(id);
            Map<String, Object> map = convertNotice(notice);
            successResult.setData(map);
        }
        return successResult;
    }

    /**
     * 简化 Notice
     * @param notice
     * @return
     */
    private Map<String, Object> convertNotice(ImallNotice notice) {
        Map<String, Object> noticeMap = new HashMap<>();
        if (notice != null) {
            noticeMap.put("id", notice.getId());
            noticeMap.put("title", notice.getTitle());
            noticeMap.put("content", notice.getContent());
            noticeMap.put("createDate", DateTimeUtils.format(notice.getCreateDate(),DateTimeUtils.YYYYMMDD_EN));
            noticeMap.put("type", "");
            Bureau npb = notice.getPublisher() == null ? new Bureau() : notice.getPublisher();
            Map<String, String> publisher = new HashMap<>();
            publisher.put("id", npb.getId());
            publisher.put("name", npb.getBureauName());
            publisher.put("shortName", npb.getBureauShortName());
            noticeMap.put("publisher", publisher);

            List<Map<String, String>> noticeFiles = new ArrayList<>();
            List<ImallNoticeFile> files = notice.getNoticeFiles();
            for (ImallNoticeFile f: files) {
                Map<String, String> fMap = new HashMap<>();
                fMap.put("fileId", f.getFileId());
                fMap.put("fileName", f.getFileName());
                noticeFiles.add(fMap);
            }
            noticeMap.put("noticeFiles", noticeFiles);
        }
        return noticeMap;
    }


    /**
     * 转 NoticeList
     *
     * @return
     */
    private List<Map<String, String>> convertNoticeList(List<ImallNotice> notices) {
        if (notices == null) {
            return new ArrayList<>();
        }

        // 获取类型
        Map<String, String> noticeTypeMap = CacheDict.dictMap.get(DictionaryConstants.IMALL_NOTICE_TYPE);

        List<Map<String, String>> resultList = new ArrayList<>();
        for (ImallNotice notice : notices) {
            Map<String, String> n = new HashMap<>();
            n.put("id", notice.getId());
            n.put("title", notice.getTitle());
            Bureau npb = notice.getPublisher() == null ? new Bureau() : notice.getPublisher();
            n.put("areaName", npb.getBureauName());
            n.put("areaShortName", npb.getBureauShortName());
            n.put("noticeType", getNoticeTypeByCode(noticeTypeMap, notice.getType()));
            n.put("createDate", DateTimeUtils.format(notice.getCreateDate(),DateTimeUtils.YYYYMMDD_EN));
            resultList.add(n);
        }
        return resultList;
    }


    /**
     * 根据类型获取类型名
     *
     * @param noticeTypeMap
     * @param typeCode
     * @return
     */
    private String getNoticeTypeByCode(Map<String, String> noticeTypeMap, String typeCode) {
        if (noticeTypeMap != null && noticeTypeMap.get(typeCode) != null) {
            return noticeTypeMap.get(typeCode);
        }
        return "未知类型";
    }
}
