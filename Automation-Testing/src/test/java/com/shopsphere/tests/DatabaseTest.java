package com.shopsphere.tests;

import com.shopsphere.base.BaseTest;
import com.shopsphere.utils.MongoDBConnection;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;

import org.bson.Document;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static com.mongodb.client.model.Filters.eq;

public class DatabaseTest extends BaseTest {

    private MongoDatabase database;

    @BeforeClass
    public void connectToDatabase() {

        database = MongoDBConnection.getDatabase();

        Assert.assertNotNull(
                database,
                "MongoDB connection failed"
        );

        System.out.println("MongoDB Connected Successfully!");
    }

    // 1. Verify Database Connection
    @Test(priority = 1)
    public void verifyDatabaseConnection() {

        Assert.assertNotNull(database);

        System.out.println("Database Connection Test Passed!");
    }

    // 2. Verify Products Collection
    @Test(priority = 2)
    public void verifyProductsCollection() {

        boolean collectionExists = false;

        for (String collectionName : database.listCollectionNames()) {

            if (collectionName.equals("products")) {
                collectionExists = true;
                break;
            }
        }

        Assert.assertTrue(
                collectionExists,
                "Products collection does not exist"
        );

        System.out.println("Products Collection Test Passed!");
    }

    // 3. Verify Users Collection
    @Test(priority = 3)
    public void verifyUsersCollection() {

        boolean collectionExists = false;

        for (String collectionName : database.listCollectionNames()) {

            if (collectionName.equals("users")) {
                collectionExists = true;
                break;
            }
        }

        Assert.assertTrue(
                collectionExists,
                "Users collection does not exist"
        );

        System.out.println("Users Collection Test Passed!");
    }

    // 4. Verify Cart Collection
    @Test(priority = 4)
    public void verifyCartCollection() {

        boolean collectionExists = false;

        for (String collectionName : database.listCollectionNames()) {

            if (collectionName.equals("carts")) {
                collectionExists = true;
                break;
            }
        }

        Assert.assertTrue(
                collectionExists,
                "Carts collection does not exist"
        );

        System.out.println("Cart Collection Test Passed!");
    }

    // 5. Verify Product Records
    @Test(priority = 5)
    public void verifyProductRecordsExist() {

        MongoCollection<Document> products =
                database.getCollection("products");

        long productCount = products.countDocuments();

        Assert.assertTrue(
                productCount > 0,
                "No products found in MongoDB"
        );

        System.out.println(
                "Product Records Found: " + productCount
        );
    }

    // 6. Verify User Password Is Hashed
    @Test(priority = 6)
    public void verifyUserPasswordsAreHashed() {

        MongoCollection<Document> users =
                database.getCollection("users");

        Document user = users.find(
                eq("email", "customer1@shopsphere.com")
        ).first();

        Assert.assertNotNull(
                user,
                "Test customer not found"
        );

        String password = user.getString("password");

        Assert.assertNotNull(password);

        Assert.assertTrue(
                password.startsWith("$2"),
                "Password does not appear to be BCrypt hashed"
        );

        System.out.println("Password Hash Validation Passed!");
    }

    @AfterClass(alwaysRun = true)
    public void closeDatabaseConnection() {

        MongoDBConnection.closeConnection();

        System.out.println("MongoDB Connection Closed!");
    }
}