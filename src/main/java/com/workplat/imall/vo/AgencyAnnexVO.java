package com.workplat.imall.vo;

import lombok.Data;

@Data
public class AgencyAnnexVO {

    private String id;

    /**
     * 文件ID
     */

    private String fileId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件大小
     */
    private String fileBase64;

    /**
     * 文件大小
     */
    private long fileSize;

    /**
     * 附件排序
     */

    private String sort;

    /**
     * 是否有效
     */

    private boolean deleted = false;


    /**
     * 关联目录id
     */

    private String directId;

    @Override
    public String toString() {
        return "{" +
                "id='" + id + '\'' +
                ", fileId='" + fileId + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileType='" + fileType + '\'' +
                ", fileBase64='" + fileBase64 + '\'' +
                ", fileSize=" + fileSize +
                ", sort='" + sort + '\'' +
                ", deleted=" + deleted +
                ", directId='" + directId + '\'' +
                '}';
    }
}
