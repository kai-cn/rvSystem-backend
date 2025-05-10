package com.workplat.imall.service;

import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.vo.RegisterVO;

public interface RegisterService {

    void register(RegisterVO registerVO)throws Exception;

    AgencyBase registerRt(RegisterVO registerVO)throws Exception;


    /**
     * 判断社会信用代码是否已经存在
     * @param
     * @return
     */
    Boolean shxydmIsExist(String shxydm);

    boolean syncToRuoYi();

    boolean syncToRuoYi2();
}
