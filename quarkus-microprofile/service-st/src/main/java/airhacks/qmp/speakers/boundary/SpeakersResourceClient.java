package airhacks.qmp.speakers.boundary;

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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("speakers")
@RegisterRestClient(configKey = "base_uri")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface SpeakersResourceClient {

    @POST
    Response createSpeaker(JsonObject json);

    @GET
    JsonArray listSpeakers();

    @GET
    @Path("{id}")
    Response getSpeaker(@PathParam("id") String id);

    @PUT
    @Path("{id}")
    Response updateSpeaker(@PathParam("id") String id, JsonObject json);

    @DELETE
    @Path("{id}")
    Response deleteSpeaker(@PathParam("id") String id);

    @POST
    @Path("{id}/sessions")
    Response addSession(@PathParam("id") String id, JsonObject json);

    @GET
    @Path("{id}/sessions")
    JsonArray listSessions(@PathParam("id") String id);

    @DELETE
    @Path("{id}/sessions/{sessionId}")
    Response removeSession(@PathParam("id") String id, @PathParam("sessionId") String sessionId);
}
