package com.workplat.approval.manage.system.impl;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-20 19:42
 **/
public class DictModel {

    /**
     * 主键
     */
    private String id;

    /**
     * 存储的键
     */
    private String key;

    /**
     * 存储的值
     */
    private String value;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
