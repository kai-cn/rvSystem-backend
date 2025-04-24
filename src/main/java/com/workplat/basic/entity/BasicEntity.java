package com.workplat.basic.entity;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang.builder.ToStringStyle;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;


@MappedSuperclass
public class BasicEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(generator = "system-uuid")
    @GenericGenerator(name = "system-uuid", strategy = "com.workplat.approval.commons.GUIDStringGenerator")
    @Column(length = 32)
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Transient
    public boolean isTransient() {
        return StringUtils.isEmpty(id);
    }

    @Override
    public String toString() {
        ToStringBuilder sb = new ToStringBuilder(this,
                ToStringStyle.MULTI_LINE_STYLE).append("id", this.id);
        return sb.toString();
    }

    ;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BasicEntity)) {
            return false;
        }
        final BasicEntity object = (BasicEntity) o;
        if (id != null && object.getId() != null
                && id.equals(object.getId())) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return (id != null ? id.hashCode() : 0);
    }

    ;
}
