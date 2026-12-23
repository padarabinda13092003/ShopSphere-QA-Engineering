package com.shopsphere.tests;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.CountOptions;
import com.shopsphere.base.BaseTest;
import com.shopsphere.utils.MongoDBConnection;
import io.restassured.response.Response;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;

public class DatabasePersistenceTest extends BaseTest {

    @Test
    public void verifyProductIsSavedInDatabase() {

        MongoDatabase database =
                MongoDBConnection.getDatabase();

        MongoCollection<Document> products =
                database.getCollection("products");

        String uniqueName =
                "Persistence Test " + UUID.randomUUID();

        String requestBody = """
                {
                    "name": "%s",
                    "description": "Product created for database persistence testing",
                    "price": 2999,
                    "originalPrice": 3999,
                    "category": "Electronics",
                    "brand": "ShopSphere",
                    "image": "https://example.com/test-product.jpg",
                    "stock": 10,
                    "rating": 4.5
                }
                """.formatted(uniqueName);

        // Step 1: Create product through API
        Response response =
                given()
                        .header("Content-Type", "application/json")
                        .body(requestBody)
                .when()
                        .post("/api/products");

        Assert.assertEquals(
                response.statusCode(),
                201,
                "Product creation API should return 201"
        );

        // Step 2: Extract product ID from API response
        String productId =
                response.jsonPath().getString("data._id");

        Assert.assertNotNull(
                productId,
                "API response should contain the product ID"
        );

        // Step 3: Search for product directly in MongoDB
        Document savedProduct = products.find(
                Filters.eq("_id", new ObjectId(productId))
        ).first();

        Assert.assertNotNull(
                savedProduct,
                "Product should exist in MongoDB"
        );

        Assert.assertEquals(
                savedProduct.getString("name"),
                uniqueName,
                "Saved product name should match API request"
        );

        // Step 4: Delete test product through API
        Response deleteResponse =
                given()
                .when()
                        .delete("/api/products/" + productId);

        Assert.assertEquals(
                deleteResponse.statusCode(),
                200,
                "Test product cleanup should succeed"
        );

        // Step 5: Verify product was removed from MongoDB
        long remainingProducts = products.countDocuments(
                Filters.eq("_id", new ObjectId(productId))
        );

        Assert.assertEquals(
                remainingProducts,
                0,
                "Deleted product should no longer exist in MongoDB"
        );
    }
}