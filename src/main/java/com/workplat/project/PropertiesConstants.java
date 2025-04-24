package com.workplat.project;

import com.google.common.collect.Maps;

import java.util.Map;

/**
 * @Desc 系统属性常量
 * @ClassName PropertiesConstants
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/10/24 9:45
 * @Version 1.0
 */
public interface PropertiesConstants {

    /**
     * 获取项目基础信息（单条）接口
     */
    String PROJECT_SYNC_QUERYINFO_URL = "PROJECT.SYNC.QUERYINFO.URL";
    /**
     * 获取项目基础信息接口方法名（单条）
     */
    String PROJECT_SYNC_METHOD_CODE = "PROJECT.SYNC.METHOD.CODE";
    /**
     * 获取项目基础信息（批量）接口
     */
    String PROJECT_SYNC_PROJECTBASEINFO_URL = "PROJECT.SYNC.PROJECTBASEINFO.URL";
    /**
     * 获取项目基础信息接口方法名
     */
    String PROJECT_SYNC_METHOD_QUERYINFO = "PROJECT.SYNC.METHOD.QUERYINFO";
    /**
     * 省投资监管平台项目批复信息（批量）接口
     */
    String PROJECT_SYNC_LICENSE_URL = "PROJECT.SYNC.LICENSE.URL";
    /**
     * 省投资
     */
    String PROJECT_SYNC_METHOD_LICENSE = "PROJECT.SYNC.METHOD.LICENSE";
    /**
     * 省投资建设平台内资备案证二维码地址
     */
    String PROJECT_SYNC_TZXMSPWEB = "PROJECT.SYNC.TZXMSPWEB";
    /**
     * 项目类型
     */
    String CACHE_PROJECT_TYPE = "PROJECT_TYPE";
    /**
     * 项目建设性质
     */
    String CACHE_PROJECT_PROPERTY = "PROJECT_PROPERTY";
    /**
     * 重点项目等级
     */
    String CACHE_PROJECT_MAJOR_LEVEL = "PROJECT_MAJOR_LEVEL";
    /**
     * 土地现状
     */
    String CACHE_PROJECT_LAND_STATE = "PROJECT_LAND_STATE";
    /**
     * 存量用地
     */
    String CACHE_PROJECT_STOCK_LAND = "PROJECT_STOCK_LAND";
    /**
     * 投资项目省平台项目类型
     */
    String PROJECT_AUDIT_TYPE = "PROJECT_AUDIT_TYPE";
    /**
     * 投资项目_省平台_国标行业
     */
    String PROJECT_GBHY = "PROJECT_GBHY";
    /**
     * 投资项目_省平台_建设性质
     */
    String PROJECT_PROJECT_TYPE = "PROJECT_PROJECT_TYPE";
    /**
     * 投资项目_省平台_项目法人证照类型
     */
    String PROJECT_PERSON_CERTTYPE = "PROJECT_PERSON_CERTTYPE";
    /**
     * 投资项目_省平台_项目法人经济类型
     */
    String PROJECT_JJLX = "PROJECT_JJLX";
    /**
     * 投资项目-资金类型 （人民币、美元）
     */
    String PROJECT_CURRENCY = "PROJECT_CURRENCY";
    /**
     * 投资项目_省平台_法人类型
     */
    String PROJECT_FRXZ = "PROJECT_FRXZ";
    /**
     * 投资项目_省平台_资金来源
     */
    String PROJECT_ZJLY = "PROJECT_ZJLY";
    /**
     * 投资项目_省平台_财政资金来源
     */
    String PROJECT_CZZJLY = "PROJECT_CZZJLY";
    /**
     * 投资项目_项目所在区域
     */
    String PROJECT_AREA = "PROJECT_AREA";
    /**
     * 投资项目_重点项目等级
     */
    String PROJECT_MAJOR_LEVEL = "PROJECT_MAJOR_LEVEL";

    /**
     * 投资项目_标准审批事项编码
     */
    String PROJECT_STANDARD_CODE = "PROJECT_STANDARD_CODE";

    /**
     * 区域编码
     */
    String AREA_CODE = "AREA.CODE";

    /**
     * 投资项目_重点项目建设性质
     */
    String PROJECT_MAJOR_PROPERTY = "PROJECT_MAJOR_PROPERTY";

    /**
     * 投资项目_审批流程类型
     */
    String PROJECT_DECLARE_TYPE = "PROJECT_DECLARE_TYPE";

    /**
     * 申报类型
     */
    String DECLARE_TYPE = "DECLARE_TYPE";

    /**
     * 投资项目_与项目绑定来源 systemHandle
     */
    String PROJECT_INSTANCE_SYSTEM = "systemHandle";

    /**
     * 投资项目_与项目绑定来源 outsideHandle
     */
    String PROJECT_INSTANCE_OUTSIDE = "outsideHandle";

    /**
     * 新点直接发包项目获取接口
     */
    String PROJECT_SYNC_ZJFABAO_URL = "PROJECT.SYNC.ZJFABAO.URL";

    /**
     * 新点直接发包项目获取接口md5
     */
    String PROJECT_SYNC_ZJFABAO_MD5 = "PROJECT.SYNC.ZJFABAO.MD5";

    /**
     * 新点直接发包项目获取接口 2
     */
    String PROJECT_DIRECT_FABAO_URL = "PROJECT.DIRECT.ZJFABAO.URL";

    /**
     * 新点直接发包项目获取接口md5 2
     */
    String PROJECT_DIRECT_FABAO_MD5 = "PROJECT.DIRECT.ZJFABAO.MD5";

    /**
     * 新点获取单位资质信息和项目经理信息接口
     */
    String PROJECT_SYNC_DANWEIINFO_URL = "PROJECT.SYNC.DANWEIINFO.URL";

    /**
     * 调用接口推送直接发包结果信息
     */
    String PROJECT_SYNC_ZJ_SEND_URL = "PROJECT.SYNC.ZJ.SEND.URL";

    /**
     * 获取政府投资项目基础信息（发改委）
     */
    String PROJECT_SYNC_GOV_DEVELOPMENT_URL = "PROJECT.SYNC.GOV.DEVELOPMENT.URL";

    /*********************************************** 扬州市江都区用 ***************************************************/
    /**
     * 项目审批类型
     */
    String PROJECT_APPROVAL_TYPE = "PROJECT_APPROVAL_TYPE";

    /**
     * 土地审批事项
     */
    String PROJECT_LAND_APPROVAL = "PROJECT_LAND_APPROVAL";

    /**
     * 模拟审查事项
     */
    String PROJECT_SIMULATE_REVIEW = "PROJECT_SIMULATE_REVIEW";

    /**
     * 项目阶段业务状态
     */
    enum ProjectStageBusinessStateEnum {
        PREPARE("prepare", "准备中"),
        HANDLE("handle", "办理中"),
        COMPLETE("complete", "已完成");

        private String value;
        private String text;

        ProjectStageBusinessStateEnum(String value, String text) {
            this.value = value;
            this.text = text;
        }

        public String getValue() {
            return value;
        }

        public String getText() {
            return text;
        }

        public static ProjectStageBusinessStateEnum get(String value) {
            ProjectStageBusinessStateEnum r = null;
            ProjectStageBusinessStateEnum[] enums = ProjectStageBusinessStateEnum.values();
            for (ProjectStageBusinessStateEnum e : enums) {
                if (e.getValue().equals(value)) {
                    r = e;
                    break;
                }
            }
            return r;
        }

        public static Map<String, String> progressMap() {
            ProjectStageBusinessStateEnum[] enums = ProjectStageBusinessStateEnum.values();
            Map<String, String> map = Maps.newHashMap();
            for (ProjectStageBusinessStateEnum e : enums) {
                map.put(e.getValue(), e.getText());
            }
            return map;
        }
    }
}
