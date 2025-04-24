package com.workplat.approval.file.service;


import com.workplat.nosql.entity.FileEntity;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-27 13:32
 */
public interface FileEntityService {


    /**
     * 保存文件到mongodb
     * @param fileEntity
     * @return
     */
    public FileEntity create(FileEntity fileEntity);

    /**
     * 根据ID获取文件
     * @param id
     * @return
     */
    public FileEntity findById(String id);

    /**
     * 删除文件
     * @param id
     */
    public void delete(String id);

    /**
     * 修改文件
     * @param fileEntity
     */
    void update(FileEntity fileEntity);


    /**
     *  根据md5获取文件
     * @param md5
     */
    public FileEntity findByMd5(String md5);
}
