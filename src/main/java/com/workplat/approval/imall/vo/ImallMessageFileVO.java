package com.workplat.approval.imall.vo;

import lombok.Data;

/**
 * 消息文件
 */
@Data
public class ImallMessageFileVO {

    private String id;
    /**
     * 附件名称
     */
    private String fileName;

    /**
     * 附件Id
     */
    private String fileId;

    /**
     *
     */
    private String messageId;

}
