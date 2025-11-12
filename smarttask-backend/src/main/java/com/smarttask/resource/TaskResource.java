package com.smarttask.resource;

import com.smarttask.entity.Task;
import com.smarttask.service.TaskService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.Optional;

@Path("/api/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TaskResource {

    private static final Logger LOG = Logger.getLogger(TaskResource.class);

    @Inject
    TaskService taskService;

    @Inject
    JsonWebToken jwt;

    @GET
    @RolesAllowed("user")
    public Response getAllTasks(@QueryParam("completed") Boolean completed, 
                                @QueryParam("category") String category,
                                @QueryParam("search") String search) {
        try {
            String userId = jwt.getSubject();
            List<Task> tasks = taskService.getTasksWithFilters(userId, completed, category, search);
            return Response.ok(tasks).build();
        } catch (Exception e) {
            LOG.error("Error retrieving tasks", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to retrieve tasks\"}").build();
        }
    }

    @GET
    @Path("/{id}")
    @RolesAllowed("user")
    public Response getTaskById(@PathParam("id") String id) {
        try {
            LOG.info("GET /api/tasks/" + id + " - Request received");
            String userId = jwt.getSubject();
            LOG.info("User ID from JWT: " + userId);
            
            if (userId == null) {
                LOG.warn("User ID is null from JWT token");
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"Invalid authentication\"}").build();
            }
            
            Optional<Task> task = taskService.getTaskById(id, userId);

            if (task.isPresent()) {
                LOG.info("Task found: " + id);
                return Response.ok(task.get()).build();
            } else {
                LOG.warn("Task not found: " + id + " for user: " + userId);
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Task not found\"}").build();
            }
        } catch (Exception e) {
            LOG.error("Error retrieving task with id: " + id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to retrieve task\"}").build();
        }
    }

    @POST
    @RolesAllowed("user")
    public Response createTask(Task task) {
        try {
            if (task.title == null || task.title.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Task title is required\"}").build();
            }

            String userId = jwt.getSubject();
            Task createdTask = taskService.createTask(task, userId);
            return Response.status(Response.Status.CREATED).entity(createdTask).build();
        } catch (Exception e) {
            LOG.error("Error creating task", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to create task\"}").build();
        }
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("user")
    public Response updateTask(@PathParam("id") String id, Task task) {
        try {
            String userId = jwt.getSubject();
            Optional<Task> updatedTask = taskService.updateTask(id, task, userId);

            if (updatedTask.isPresent()) {
                return Response.ok(updatedTask.get()).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Task not found\"}").build();
            }
        } catch (Exception e) {
            LOG.error("Error updating task", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to update task\"}").build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("user")
    public Response deleteTask(@PathParam("id") String id) {
        try {
            String userId = jwt.getSubject();
            boolean deleted = taskService.deleteTask(id, userId);

            if (deleted) {
                return Response.noContent().build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Task not found\"}").build();
            }
        } catch (Exception e) {
            LOG.error("Error deleting task", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to delete task\"}").build();
        }
    }
}

