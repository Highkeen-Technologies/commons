package com.highkeen.commons.coreapi.util;

import java.util.UUID;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;

@Component
@ConditionalOnClass(MongoClient.class)
public class MongoCounterUtil {

	private static final String DB_NAME = "fettle";
	private static final String COUNTERS_COLLECTION_NAME = "counters";
	private static final String CONFIGURATION_COLLECTION_NAME = "configuration";
	private static final String SEQUENCE_PROPERTY_NAME = "seq";

	@Autowired
	private MongoClient mongoClient;

	public Integer getNextSequence(String name) {

		Bson condition = Filters.eq("name", name);
		Bson update = new Document("$inc", new Document(SEQUENCE_PROPERTY_NAME, 1));
		FindOneAndUpdateOptions option = new FindOneAndUpdateOptions().upsert(true)
				.returnDocument(ReturnDocument.AFTER);

		Document document = mongoClient.getDatabase(DB_NAME).getCollection(COUNTERS_COLLECTION_NAME)
				.findOneAndUpdate(condition, update, option);
		

		return ((Number)document.get(SEQUENCE_PROPERTY_NAME)).intValue();
		//return document.getInteger(SEQUENCE_PROPERTY_NAME);
	}

	public void createSequence(String name,int length) {
		MongoDatabase mongoDatabase = mongoClient.getDatabase(DB_NAME);
		MongoCollection<Document> mongoCollection = mongoDatabase.getCollection(CONFIGURATION_COLLECTION_NAME);
		Document document = new Document();
		document.append("_id", UUID.randomUUID());
		document.append("name", name);
		document.append("seq", digitsGenerated(length)+1);
		mongoCollection.insertOne(document);
	}
	
	public Long nextSequence(String name) {

		Bson condition = Filters.eq("name", name);
		Bson update = new Document("$inc", new Document(SEQUENCE_PROPERTY_NAME, 1));
		FindOneAndUpdateOptions option = new FindOneAndUpdateOptions().upsert(true)
				.returnDocument(ReturnDocument.AFTER);

		Document document = mongoClient.getDatabase(DB_NAME).getCollection(CONFIGURATION_COLLECTION_NAME)
				.findOneAndUpdate(condition, update, option);
		
		Object res=document.get(SEQUENCE_PROPERTY_NAME);
		
		if(res instanceof Integer) {
			return ((Integer)res).longValue();
		}
		else {
			return ((Long)res);
		}
		
		
	}
	
	
	private long digitsGenerated(int length) {
		long number=1;
		for(int i=1; i<length;i++) {
			number*=10;
		}

		return number;
	}
}
