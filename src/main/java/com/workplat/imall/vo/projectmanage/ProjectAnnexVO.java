package com.workplat.imall.vo.projectmanage;

import lombok.Data;

@Data
public class ProjectAnnexVO {

    /**
     * id
     */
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
     * 文件大小
     */
    private String fileBase64;

    /**
     * 区别机构还是委托的标识(1：是业主， 0：是机构)
     */
    private String identification;

    /**
     * 项目ID
     */
    private String relationId;

    /**
     * 材料类型
     */
    private String materialType;

}
