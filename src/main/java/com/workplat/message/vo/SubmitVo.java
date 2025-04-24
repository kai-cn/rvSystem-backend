package com.workplat.message.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author zjf
 * @date 2020/9/8 13:35
 */
@Getter
@Setter
public class SubmitVo {

    String ecName;
    String apId;
    String secretKey;
    String mobiles;
    String content;
    String sign;
    String addSerial;
    String mac;


}
