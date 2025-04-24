package com.workplat.approval.file.service.impl;

import com.workplat.approval.file.service.SystemLogEntityService;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.nosql.entity.SystemLogEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-27 14:02
 **/
@Service
public class SystemLogEntityServiceImpl implements SystemLogEntityService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public SystemLogEntity create(SystemLogEntity systemLogEntity) {
        if(systemLogEntity == null){
            return null;
        }
        /*FileEntity temp = findByMd5(fileEntity.getMd5());
        if(temp !=null){
            return temp;
        }else{*/
            mongoTemplate.save(systemLogEntity);
        /*}*/
        return systemLogEntity;
    }

    @Override
    public SystemLogEntity findById(String id) {
        return mongoTemplate.findById(id,SystemLogEntity.class);
    }

    @Override
    public void delete(String id) {
        SystemLogEntity systemLogEntity = mongoTemplate.findById(id,SystemLogEntity.class);
        mongoTemplate.remove(systemLogEntity);
    }

    @Override
    public void update(SystemLogEntity systemLogEntity) {
        Query query = new Query();
        query.addCriteria(Criteria.where("id").is(systemLogEntity.getId()));
        Update update = new Update().set("requestData",systemLogEntity.getRequestData()).set("responseData",systemLogEntity.getResponseData());
        mongoTemplate.upsert(query, update, FileEntity.class);

    }

    @Override
    public SystemLogEntity findByMd5(String md5) {
        Query query = new Query();
        query.addCriteria(Criteria.where("md5").is(md5));
        return mongoTemplate.findOne(query,SystemLogEntity.class);
    }

}
