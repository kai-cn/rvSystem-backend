package com.workplat.approval.file.service;


import com.workplat.nosql.entity.SystemLogEntity;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-27 13:32
 */
public interface SystemLogEntityService {


    /**
     * 保存日志到mongodb
     * @param systemLogEntity
     * @return
     */
    public SystemLogEntity create(SystemLogEntity systemLogEntity);

    /**
     * 根据ID获取文件
     * @param id
     * @return
     */
    public SystemLogEntity findById(String id);

    /**
     * 删除文件
     * @param id
     */
    public void delete(String id);

    /**
     * 修改文件
     * @param SystemLogEntity
     */
    void update(SystemLogEntity SystemLogEntity);


    /**
     *  根据md5获取文件
     * @param md5
     */
    public SystemLogEntity findByMd5(String md5);
}
