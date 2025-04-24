package com.workplat.config;

import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.workplat.nosql.entity.FileEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * MongoDB 配置类
 */
@Configuration
@EnableMongoRepositories(basePackages = "com.workplat.nosql")
public class MongoConfig {

    @Value("${spring.data.mongodb.host}")
    private String host;

    @Value("${spring.data.mongodb.port}")
    private int port;

    @Value("${spring.data.mongodb.database}")
    private String database;

    @Value("${spring.data.mongodb.username}")
    private String username;

    @Value("${spring.data.mongodb.password}")
    private String password;

    @Value("${spring.data.mongodb.connectionsPerHost:100}")
    private int connectionsPerHost;

    @Value("${spring.data.mongodb.threadsAllowedToBlockForConnectionMultiplier:5}")
    private int threadsAllowedToBlockForConnectionMultiplier;

    @Value("${spring.data.mongodb.connectTimeout:10000}")
    private int connectTimeout;

    @Value("${spring.data.mongodb.maxWaitTime:120000}")
    private int maxWaitTime;

    @Value("${spring.data.mongodb.socketTimeout:0}")
    private int socketTimeout;

    @Value("${spring.data.mongodb.socketKeepAlive:true}")
    private boolean socketKeepAlive;

    @Bean
    public MongoClient mongoClient() {
        MongoCredential credential = MongoCredential.createCredential(
                username, database, password.toCharArray());

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyToClusterSettings(builder ->
                    builder.hosts(Collections.singletonList(new ServerAddress(host, port))))
                .credential(credential)
                .applyToConnectionPoolSettings(builder ->
                    builder.maxSize(connectionsPerHost)
                           .maxWaitTime(maxWaitTime, TimeUnit.MILLISECONDS))
                .applyToSocketSettings(builder ->
                    builder.connectTimeout(connectTimeout, TimeUnit.MILLISECONDS)
                           .readTimeout(socketTimeout, TimeUnit.MILLISECONDS)
                            // 方案1: 如果是较新版本，可能需要移除keepAlive设置
                            // 方案2: 如果支持，使用正确的方法名
//                .socketKeepAlive(socketKeepAlive)
                ).build();

        return MongoClients.create(settings);
    }

    @Bean
    public MongoDatabaseFactory mongoDatabaseFactory(MongoClient mongoClient) {
        return new SimpleMongoClientDatabaseFactory(mongoClient, database);
    }

    @Bean
    public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDatabaseFactory,
                                      MappingMongoConverter converter) {
        return new MongoTemplate(mongoDatabaseFactory, converter);
    }

    @Bean
    public GridFsTemplate gridFsTemplate(MongoDatabaseFactory mongoDatabaseFactory,
                                        MappingMongoConverter converter) {
        return new GridFsTemplate(mongoDatabaseFactory, converter);
    }

    @Bean
    public MappingMongoConverter mappingMongoConverter(MongoDatabaseFactory factory) {
        MongoMappingContext context = new MongoMappingContext();
        context.setInitialEntitySet(Collections.singleton(FileEntity.class));
        context.setAutoIndexCreation(true);

        MappingMongoConverter converter = new MappingMongoConverter(
                new DefaultDbRefResolver(factory), context);
        converter.setTypeMapper(new DefaultMongoTypeMapper(null));
        return converter;
    }
}
