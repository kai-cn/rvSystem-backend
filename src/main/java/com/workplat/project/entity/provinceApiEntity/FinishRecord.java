package com.workplat.project.entity.provinceApiEntity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinishRecord {
    //项目编码
    private String projectCode;
    //提交时间
    private String submitTime;
    //处理意见
    private String status;
    //服务结束时间
    private String endTime;
    //合同总金额
    private Integer price;
}
