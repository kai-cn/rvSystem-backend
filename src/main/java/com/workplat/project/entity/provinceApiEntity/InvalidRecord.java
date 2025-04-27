package com.workplat.project.entity.provinceApiEntity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvalidRecord {

    //项目编码
    private String projectCode;

    //提交时间
    private String submitTime;

    //原因
    private String reason;

}
