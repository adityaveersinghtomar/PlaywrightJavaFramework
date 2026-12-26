package tests;

import java.util.HashMap;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;

public class APITest {

    @Test
    public void e2eAPITest() {

        // Login:
        HashMap<Object, Object> loginPayload = new HashMap<>(); // Hashmap collection to store payload values
        loginPayload.put("email", "aditya123@gmail.com");
        loginPayload.put("password", "Aditya@123");

        try (Playwright playwright = Playwright.create()) {
            APIRequestContext apiRequest = playwright.request().newContext();
        APIResponse loginResponse = apiRequest.post("https://api.eventhub.rahulshettyacademy.com/api/auth/login",
                RequestOptions.create().setData(loginPayload));

        Assert.assertTrue(loginResponse.ok());
        System.out.println(loginResponse.text());

        // Read json and fetch Auth Token from response:
        String token = JsonPath.read(loginResponse.text(), "$.token");
        System.out.println("Login Success, Token: " + token);

        // Create Event:
        HashMap<Object, Object> createEventPayload = new HashMap<>();
        createEventPayload.put("title", "API Testing Script");
        createEventPayload.put("description", "API description");
        createEventPayload.put("category", "Sports");
        createEventPayload.put("venue", "XYZ Street");
        createEventPayload.put("city", "Bareilly");
        createEventPayload.put("eventDate", "2026-12-12T15:18:00.000Z");
        createEventPayload.put("price", 100);
        createEventPayload.put("totalSeats", 200);

        APIResponse createEventApiResponse = apiRequest.post("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setHeader("Authorization", "Bearer " + token).setData(createEventPayload));
        Assert.assertTrue(createEventApiResponse.ok(), "Create Event API succeed");
        int eventID = JsonPath.read(createEventApiResponse.text(), "$.data.id"); // Parent to child
                                                                                 // traversing
        System.out.println("Event Created and its ID is " + eventID);

        // Get Events:
        APIResponse retrieveEvent = apiRequest.get("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setQueryParam("page", "1").setQueryParam("limit", "12")
                        .setHeader("Authorization", "Bearer " + token));

        Assert.assertTrue(retrieveEvent.ok(), "Event Retreival API succeed");
        System.out.println(retrieveEvent.text());
        List<Integer> allEventIDs = JsonPath.read(retrieveEvent.text(), "$.data[*].id");
        Assert.assertTrue(allEventIDs.contains(eventID), "Created event ID is present");

        // Delete Event:
        APIResponse deleteResponse = apiRequest.delete(
                "https://api.eventhub.rahulshettyacademy.com/api/events/" + eventID,
                RequestOptions.create().setHeader("Authorization", "Bearer " + token));
        Assert.assertTrue(deleteResponse.ok(), "Event deleted successfully");
        int deletedeventID = JsonPath.read(createEventApiResponse.text(), "$.data.id");
        System.out.println("Event Created and its ID is " + deletedeventID);

        // Recheck if the deleted event ID should not be present: APIResponse
        // recheckEvent =
        APIResponse updatedReterievedEvents = apiRequest.get("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setQueryParam("page", "1").setQueryParam("limit", "12")
                        .setHeader("Authorization", "Bearer " + token));
        Assert.assertTrue(updatedReterievedEvents.ok(), "Updated Event Retreival API succeed");
        System.out.println(updatedReterievedEvents.text());
        List<Integer> allupdatedEventIDs = JsonPath.read(updatedReterievedEvents.text(), "$.data[*].id");
        Assert.assertFalse(allupdatedEventIDs.contains(deletedeventID), "Deleted event ID is not present now..!");
        }

    }

}
