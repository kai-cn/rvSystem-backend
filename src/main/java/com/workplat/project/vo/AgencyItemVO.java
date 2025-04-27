package com.workplat.project.vo;

import com.workplat.imall.entity.PolicyBasis;
import lombok.Data;

/**
 * @author 陆燚恺
 * @ClassName com.workplat.project.vo
 * @Description
 * @Date 2020/4/27 2:47 下午
 * @Version 1.0.0
 **/
@Data
public class AgencyItemVO {

    /**
     * 行政服务事项ID
     */
    private String itemId;

    /**
     * 行政服务事项名称
     */
    private String itemName;

    /**
     * 所属部门名称
     */
    private String deptName;

    /**
     * 资金来源
     */
    private String moneySource;

    /**
     * 设立依据
     */
    private PolicyBasis policyBasis;

    /**
     * 设立依据说明
     */
    private String policyBasisRemark;

    /**
     * 中介服务项目名称
     */
    private String serviceName;



    /**
     * 排序标识
     */
    private String sort;



    /**
     * 所属部门ID
     */
    private String deptId;

}
