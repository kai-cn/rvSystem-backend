package com.workplat.approval.file.service.impl;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.workplat.approval.file.service.FileEntityService;
import com.workplat.common.DateUtils;
import com.workplat.nosql.entity.FileEntity;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-27 14:02
 **/
@Service
public class FileEntityServiceImpl implements FileEntityService {

    private static Logger logger = LoggerFactory.getLogger(DateUtils.class);
    @Autowired
    private MongoTemplate mongoTemplate;
    @Autowired
    GridFsTemplate gridFsTemplate;

    @Override
    public FileEntity create(FileEntity fileEntity) {
        if(fileEntity == null){
            return null;
        }
        /*FileEntity temp = findByMd5(fileEntity.getMd5());
        if(temp !=null){
            return temp;
        }else{*/
            mongoTemplate.save(fileEntity);
        /*}*/
        return fileEntity;
    }

    @Override
    public FileEntity findById(String id) {
        FileEntity fileEntity = mongoTemplate.findById(id, FileEntity.class);
        if(fileEntity == null){
            return null;
        }
        if(null == fileEntity.getContent()){
            try {
                // 修改这部分代码，使用新版本的GridFS API
                GridFSFile fsFile = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(id)));
                /*if (fsFile != null) {
                    GridFsResource resource = gridFsTemplate.getResource(fsFile);
                    InputStream inputStream = resource.getInputStream();
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int n = 0;
                    while (-1 != (n = inputStream.read(buffer))) {
                        output.write(buffer, 0, n);
                    }
                    fileEntity.setContent(output.toByteArray());
                    inputStream.close();
                    output.close();
                }*/
                if (fsFile != null) {
                    GridFsResource resource = gridFsTemplate.getResource(fsFile);
                    fileEntity.setContent(IOUtils.toByteArray(resource.getInputStream()));
                }
            } catch (IOException e) {
                logger.error("获取文件内容失败: {}", e.getMessage());
            }
        }
        return fileEntity;
    }

    @Override
    public void delete(String id) {
        FileEntity fileEntity = mongoTemplate.findById(id,FileEntity.class);
        mongoTemplate.remove(fileEntity);
    }

    @Override
    public void update(FileEntity fileEntity) {
        Query query = new Query();
        query.addCriteria(Criteria.where("id").is(fileEntity.getId()));
        Update update = new Update().set("content",fileEntity.getContent()).set("fileName",fileEntity.getFileName()).set("fileSize",fileEntity.getFileSize());
        mongoTemplate.upsert(query, update, FileEntity.class);

    }

    @Override
    public FileEntity findByMd5(String md5) {
        Query query = new Query();
        query.addCriteria(Criteria.where("md5").is(md5));
        return mongoTemplate.findOne(query,FileEntity.class);
    }

}
