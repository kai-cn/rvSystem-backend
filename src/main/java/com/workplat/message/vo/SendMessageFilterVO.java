package com.workplat.message.vo;

import lombok.Data;

/**
 * @author NIDAYANG
 * @ClassName SendMessageFilterVO
 * @Description 发送短信拦截vo对象
 * @Date 2022/1/5 15:58
 * @Version 1.0.0
 **/
@Data
public class SendMessageFilterVO {

    /**
     * 业务项id
     */
    private String ywId;

    /**
     * 业务项名称
     */
    private String ywName;

    /**
     * 业务项类型
     */
    private String qlKind;
    /**
     * 过滤的id
     */
    private String filterId;
    /**
     * 是否绑定
     */
    private Boolean isBind;
}
