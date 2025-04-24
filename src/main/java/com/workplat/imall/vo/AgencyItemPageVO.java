package com.workplat.imall.vo;

import com.workplat.common.Page;
import lombok.Data;

@Data
public class AgencyItemPageVO extends Page {

    /**
     * 中介服务事项名称
     */
    private String serviceName;

    /**
     * 资质层级代码
     */
    private String levelCode;

}
