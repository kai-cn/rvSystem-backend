package com.workplat.imall.utils;

import org.apache.commons.lang.StringUtils;

public class LevelCodeGenerate {

    public static String getConteactNo(String oldNum,String nowNum ) {

        StringBuilder builder = new StringBuilder();
        StringBuilder num = new StringBuilder();
        Integer newNum = Integer.parseInt(nowNum)+1;
        // 采用4位数的数字进行序号处理。
        if (newNum < 10) {
            num.append("000").append(String.valueOf(newNum));
        } else if (newNum < 100 && newNum >= 10) {
            num.append("00").append(String.valueOf(newNum));
        } else if (newNum < 1000 && newNum >= 100){
            num.append("0").append(String.valueOf(newNum));
        } else{
            num.append(String.valueOf(newNum));
        }

        // 组合。
        if(StringUtils.isNotBlank(oldNum)){
            builder.append(oldNum);
        }
        builder.append(num);

        return builder.toString();
    }


}
