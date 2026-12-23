package com.shopsphere.utils;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoDBConnection {

    private static MongoClient mongoClient;

    private static final String CONNECTION_STRING =
            System.getenv().getOrDefault(
                    "MONGO_URI",
                    "mongodb://127.0.0.1:27017"
            );

    private static final String DATABASE_NAME = "shopsphere";

    private MongoDBConnection() {
    }

    public static MongoDatabase getDatabase() {

        if (mongoClient == null) {
            mongoClient = MongoClients.create(CONNECTION_STRING);
        }

        return mongoClient.getDatabase(DATABASE_NAME);
    }

    public static void closeConnection() {

        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
        }
    }
}