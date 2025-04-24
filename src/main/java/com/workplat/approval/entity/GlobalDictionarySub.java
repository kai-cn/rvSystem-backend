package com.workplat.approval.entity;

import javax.persistence.*;
import java.util.Date;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-20 9:45
 **/
@Entity
@Table(name = "conf_dictionary_sub")
public class GlobalDictionarySub extends BaseEntity {

    /**
     * 字典
     */
    private GlobalDictionary dict;

    /**
     * 字典名称
     */
    private String dictName;

    /**
     * 字典代码
     */
    private String dictCode;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 排序标识
     */
    private Integer sortid;

    /**
     * 是否启用
     */
    private boolean isabled = true;


    @ManyToOne
    @JoinColumn(name = "dict_id")
    public GlobalDictionary getDict() {
        return dict;
    }

    public void setDict(GlobalDictionary dict) {
        this.dict = dict;
    }

    @Column(name = "dictName")
    public String getDictName() {
        return dictName;
    }

    public void setDictName(String dictName) {
        this.dictName = dictName;
    }

    @Column(name = "dictCode")
    public String getDictCode() {
        return dictCode;
    }

    public void setDictCode(String dictCode) {
        this.dictCode = dictCode;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "createtime")
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Column(name = "sortid")
    public Integer getSortid() {
        return sortid;
    }

    public void setSortid(Integer sortid) {
        this.sortid = sortid;
    }

    @Column(name = "isabled")
    public boolean isIsabled() {
        return isabled;
    }

    public void setIsabled(boolean isabled) {
        this.isabled = isabled;
    }
}
