package airhacks.qmp.speakers.boundary;

import airhacks.qmp.speakers.control.SpeakerStore;
import airhacks.qmp.speakers.entity.Session;
import airhacks.qmp.speakers.entity.Speaker;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("speakers")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SpeakersResource {

    @Inject
    SpeakerStore store;

    @POST
    public Response createSpeaker(JsonObject json) {
        if (!json.containsKey("name") || !json.containsKey("email")) {
            throw new BadRequestException("name and email are required");
        }
        var name = json.getString("name");
        var email = json.getString("email");
        if (this.store.emailExists(email)) {
            throw new BadRequestException("email already registered");
        }
        var speaker = this.store.create(name, email);
        return Response.status(Response.Status.CREATED)
                .entity(speaker.toJSON())
                .build();
    }

    @GET
    public JsonArray listSpeakers() {
        var builder = Json.createArrayBuilder();
        this.store.all().stream()
                .map(Speaker::toJSON)
                .forEach(builder::add);
        return builder.build();
    }

    @GET
    @Path("{id}")
    public JsonObject getSpeaker(@PathParam("id") String id) {
        return findSpeaker(id).toJSON();
    }

    @PUT
    @Path("{id}")
    public JsonObject updateSpeaker(@PathParam("id") String id, JsonObject json) {
        var speaker = findSpeaker(id);
        if (json.containsKey("name")) {
            speaker.setName(json.getString("name"));
        }
        if (json.containsKey("email")) {
            var newEmail = json.getString("email");
            if (this.store.emailExistsForOther(newEmail, id)) {
                throw new BadRequestException("email already registered");
            }
            speaker.setEmail(newEmail);
        }
        return speaker.toJSON();
    }

    @DELETE
    @Path("{id}")
    public Response deleteSpeaker(@PathParam("id") String id) {
        findSpeaker(id);
        this.store.remove(id);
        return Response.noContent().build();
    }

    @POST
    @Path("{id}/sessions")
    public Response addSession(@PathParam("id") String id, JsonObject json) {
        var speaker = findSpeaker(id);
        var session = speaker.addSession(json.getString("title"));
        return Response.status(Response.Status.CREATED)
                .entity(session.toJSON())
                .build();
    }

    @GET
    @Path("{id}/sessions")
    public JsonArray listSessions(@PathParam("id") String id) {
        var speaker = findSpeaker(id);
        var builder = Json.createArrayBuilder();
        speaker.getSessions().stream()
                .map(Session::toJSON)
                .forEach(builder::add);
        return builder.build();
    }

    @DELETE
    @Path("{id}/sessions/{sessionId}")
    public Response removeSession(@PathParam("id") String id, @PathParam("sessionId") String sessionId) {
        var speaker = findSpeaker(id);
        if (!speaker.removeSession(sessionId)) {
            throw new NotFoundException("session not found");
        }
        return Response.noContent().build();
    }

    private Speaker findSpeaker(String id) {
        return this.store.findById(id)
                .orElseThrow(() -> new NotFoundException("speaker not found"));
    }
}
