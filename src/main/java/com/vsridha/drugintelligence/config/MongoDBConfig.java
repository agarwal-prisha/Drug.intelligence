package com.vsridha.drugintelligence.config;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

@Configuration
@EnableMongoRepositories(basePackages = "com.vsridha.drugintelligence.repository")
public class MongoDBConfig {
	
	    @Value("${spring.data.mongodb.uri}")
	    private String mongoUri;
	    
	    
	    @Bean
	    public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDbFactory) {
	        return new MongoTemplate(mongoDbFactory);
	    }
	    

	    @Bean
	    public MongoClient mongoClient() {
	        MongoClientSettings settings = MongoClientSettings.builder()
	                .applyConnectionString(new ConnectionString(mongoUri))
	                .applyToSslSettings(builder -> 
	                    builder.enabled(true)
	                           .invalidHostNameAllowed(true))
	                .applyToSocketSettings(builder ->
	                    builder.connectTimeout(10, TimeUnit.SECONDS)
	                           .readTimeout(10, TimeUnit.SECONDS))
	                .build();

	        return MongoClients.create(settings);
	    }
}
