package com.smarttask.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
public class TaskResourceTest {

    private String authToken;
    private String testUsername;
    private String testPassword = "testpass123";

    @BeforeEach
    public void setUp() {
        long timestamp = System.currentTimeMillis();
        testUsername = "tasktestuser" + timestamp;
        authToken = AuthResourceTest.getAuthToken(testUsername, testPassword);
    }

    @Test
    public void testGetAllTasksWithoutAuth() {
        given()
                .when().get("/api/tasks")
                .then()
                .statusCode(401);
    }

    @Test
    public void testCreateTaskWithoutAuth() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Test Task\",\"description\":\"Test Description\"}")
                .when().post("/api/tasks")
                .then()
                .statusCode(401);
    }

    @Test
    public void testGetAllTasksWithAuth() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when().get("/api/tasks")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }

    @Test
    public void testCreateTask() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Test Task\",\"description\":\"Test Description\",\"completed\":false}")
                .when().post("/api/tasks")
                .then()
                .statusCode(201)
                .body("title", equalTo("Test Task"))
                .body("description", equalTo("Test Description"))
                .body("completed", equalTo(false))
                .body("id", notNullValue());
    }

    @Test
    public void testCreateTaskWithAllFields() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Complete Task\",\"description\":\"Full description\",\"dueDate\":\"2024-12-31\",\"category\":\"Work\",\"completed\":false}")
                .when().post("/api/tasks")
                .then()
                .statusCode(201)
                .body("title", equalTo("Complete Task"))
                .body("description", equalTo("Full description"))
                .body("category", equalTo("Work"))
                .body("completed", equalTo(false))
                .body("id", notNullValue());
    }

    @Test
    public void testCreateTaskWithoutTitle() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"description\":\"Test Description\"}")
                .when().post("/api/tasks")
                .then()
                .statusCode(400)
                .body("error", containsString("Task title is required"));
    }

    @Test
    public void testCreateTaskWithEmptyTitle() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"\",\"description\":\"Test Description\"}")
                .when().post("/api/tasks")
                .then()
                .statusCode(400)
                .body("error", containsString("Task title is required"));
    }

    @Test
    public void testGetTaskById() {
        // First create a task
        Response createResponse = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Get Task Test\",\"description\":\"Test Description\"}")
                .when().post("/api/tasks");

        String taskId = createResponse.jsonPath().getString("id");

        // Then get it by ID
        given()
                .header("Authorization", "Bearer " + authToken)
                .when().get("/api/tasks/" + taskId)
                .then()
                .statusCode(200)
                .body("id", equalTo(taskId))
                .body("title", equalTo("Get Task Test"));
    }

    @Test
    public void testGetTaskByIdNotFound() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when().get("/api/tasks/507f1f77bcf86cd799439011")
                .then()
                .statusCode(404)
                .body("error", containsString("Task not found"));
    }

    @Test
    public void testGetTaskByIdWithoutAuth() {
        given()
                .when().get("/api/tasks/507f1f77bcf86cd799439011")
                .then()
                .statusCode(401);
    }

    @Test
    public void testUpdateTask() {
        // First create a task
        Response createResponse = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Original Title\",\"description\":\"Original Description\",\"completed\":false}")
                .when().post("/api/tasks");

        String taskId = createResponse.jsonPath().getString("id");

        // Then update it
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Updated Title\",\"description\":\"Updated Description\",\"completed\":true,\"category\":\"Personal\"}")
                .when().put("/api/tasks/" + taskId)
                .then()
                .statusCode(200)
                .body("id", equalTo(taskId))
                .body("title", equalTo("Updated Title"))
                .body("description", equalTo("Updated Description"))
                .body("completed", equalTo(true))
                .body("category", equalTo("Personal"));
    }

    @Test
    public void testUpdateTaskNotFound() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Updated Title\"}")
                .when().put("/api/tasks/507f1f77bcf86cd799439011")
                .then()
                .statusCode(404)
                .body("error", containsString("Task not found"));
    }

    @Test
    public void testUpdateTaskWithoutAuth() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Updated Title\"}")
                .when().put("/api/tasks/507f1f77bcf86cd799439011")
                .then()
                .statusCode(401);
    }

    @Test
    public void testDeleteTask() {
        // First create a task
        Response createResponse = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Task to Delete\",\"description\":\"Will be deleted\"}")
                .when().post("/api/tasks");

        String taskId = createResponse.jsonPath().getString("id");

        // Then delete it
        given()
                .header("Authorization", "Bearer " + authToken)
                .when().delete("/api/tasks/" + taskId)
                .then()
                .statusCode(204);

        // Verify it's deleted
        given()
                .header("Authorization", "Bearer " + authToken)
                .when().get("/api/tasks/" + taskId)
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteTaskNotFound() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when().delete("/api/tasks/507f1f77bcf86cd799439011")
                .then()
                .statusCode(404)
                .body("error", containsString("Task not found"));
    }

    @Test
    public void testDeleteTaskWithoutAuth() {
        given()
                .when().delete("/api/tasks/507f1f77bcf86cd799439011")
                .then()
                .statusCode(401);
    }

    @Test
    public void testFilterTasksByCompletedStatus() {
        // Create completed task
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Completed Task\",\"completed\":true}")
                .when().post("/api/tasks");

        // Create pending task
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Pending Task\",\"completed\":false}")
                .when().post("/api/tasks");

        // Filter by completed
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("completed", "true")
                .when().get("/api/tasks")
                .then()
                .statusCode(200)
                .body("$", notNullValue())
                .body("completed", everyItem(equalTo(true)));

        // Filter by pending
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("completed", "false")
                .when().get("/api/tasks")
                .then()
                .statusCode(200)
                .body("$", notNullValue())
                .body("completed", everyItem(equalTo(false)));
    }

    @Test
    public void testFilterTasksByCategory() {
        // Create tasks with different categories
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Work Task\",\"category\":\"Work\"}")
                .when().post("/api/tasks");

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Personal Task\",\"category\":\"Personal\"}")
                .when().post("/api/tasks");

        // Filter by category
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("category", "Work")
                .when().get("/api/tasks")
                .then()
                .statusCode(200)
                .body("$", notNullValue())
                .body("category", everyItem(equalTo("Work")));
    }

    @Test
    public void testSearchTasksByTitle() {
        // Create tasks with different titles
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Meeting with client\",\"category\":\"Work\"}")
                .when().post("/api/tasks");

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Buy groceries\",\"category\":\"Personal\"}")
                .when().post("/api/tasks");

        // Search by title
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("search", "Meeting")
                .when().get("/api/tasks")
                .then()
                .statusCode(200)
                .body("$", notNullValue())
                .body("title", everyItem(containsStringIgnoringCase("Meeting")));
    }

    @Test
    public void testSearchTasksByCategory() {
        // Create tasks with different categories
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Work Task\",\"category\":\"Work\"}")
                .when().post("/api/tasks");

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Personal Task\",\"category\":\"Personal\"}")
                .when().post("/api/tasks");

        // Search by category
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("search", "Work")
                .when().get("/api/tasks")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }

    @Test
    public void testSearchAndFilterCombined() {
        // Create tasks
        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Complete Work Task\",\"category\":\"Work\",\"completed\":false}")
                .when().post("/api/tasks");

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Complete Personal Task\",\"category\":\"Personal\",\"completed\":true}")
                .when().post("/api/tasks");

        // Search and filter by status
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("search", "Complete")
                .queryParam("completed", "false")
                .when().get("/api/tasks")
                .then()
                .statusCode(200)
                .body("$", notNullValue())
                .body("completed", everyItem(equalTo(false)));
    }

    @Test
    public void testUserCanOnlyAccessOwnTasks() {
        // Create a task with first user
        Response createResponse = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"User1 Task\",\"description\":\"Private task\"}")
                .when().post("/api/tasks");

        String taskId = createResponse.jsonPath().getString("id");

        // Create second user
        long timestamp = System.currentTimeMillis();
        String secondUsername = "tasktestuser2" + timestamp;
        String secondToken = AuthResourceTest.getAuthToken(secondUsername, testPassword);

        // Second user should not be able to access first user's task
        given()
                .header("Authorization", "Bearer " + secondToken)
                .when().get("/api/tasks/" + taskId)
                .then()
                .statusCode(404);

        // Second user should not be able to update first user's task
        given()
                .header("Authorization", "Bearer " + secondToken)
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Hacked Task\"}")
                .when().put("/api/tasks/" + taskId)
                .then()
                .statusCode(404);

        // Second user should not be able to delete first user's task
        given()
                .header("Authorization", "Bearer " + secondToken)
                .when().delete("/api/tasks/" + taskId)
                .then()
                .statusCode(404);
    }
}

