package com.workplat.approval.commons;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SessionImplementor;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

import java.io.Serializable;

@Slf4j
public class GUIDStringGenerator implements IdentifierGenerator {

    @Override
    public Serializable generate(SharedSessionContractImplementor sharedSessionContractImplementor, Object arg1) throws HibernateException {
        try {
            Object id = FieldUtils.readField(arg1, "id", true);
            //支持id不为空的插入（解决：当想插入一个已有id的数据， 用的缺失uuid的问题）
            if (id != null && id.toString().length() > 0) {
                return (Serializable) id;
            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
        return new GUID().toStringBuffer().toString();
    }
}
