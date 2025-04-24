package com.workplat.approval.entity;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-20 9:36
 **/
@Entity
@Table(name = "conf_dictionary")
public class GlobalDictionary extends BaseEntity{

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
     * 字典类型
     */
    private String dictType;

    /**
     * 排序标识
     */
    private Integer sort;

    /**
     * 字典子项集合
     */
    private List<GlobalDictionarySub> subDicts;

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
    @Column(name = "createTime")
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @OneToMany(cascade = CascadeType.ALL,mappedBy = "dict",fetch = FetchType.EAGER)
    @OrderBy("sortid asc")
    public List<GlobalDictionarySub> getSubDicts() {
        return subDicts;
    }

    public void setSubDicts(List<GlobalDictionarySub> subDicts) {
        this.subDicts = subDicts;
    }

    @Column(name = "dict_type")
    public String getDictType() {
        return dictType;
    }

    public void setDictType(String dictType) {
        this.dictType = dictType;
    }

    @Column(name = "sort")
	public Integer getSort() {
		return sort;
	}

	public void setSort(Integer sort) {
		this.sort = sort;
	}
}
