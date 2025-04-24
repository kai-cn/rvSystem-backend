package com.workplat.imall.vo.projectmanage;

import lombok.Data;

@Data
public class FileVO {

    private String id;

    /**
     * 文件内容
     */
    private byte[] content;

    /**
     * 转换后的文件内容
     */
    private String base64Content;

    /**
     * 文件类型
     */
    private String fileType;

}
