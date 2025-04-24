package com.workplat.imall.vo.evalaute;

import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.ThemeCatalog;
import lombok.Data;

/**
 * @ClassName: ThemeCatalogItemVo
 * @Description:主题目录展示
 * @Author: Yang Fan
 * @Date: 2021-07-28 13:26
 * @Version
 **/
@Data
public class ThemeCatalogItemVo {

    private String id;
    /**
     * 主题目录
     */
    private ThemeCatalog catalog;

    /**
     * 中介机构信息
     */
    private AgencyBase agency;


}
