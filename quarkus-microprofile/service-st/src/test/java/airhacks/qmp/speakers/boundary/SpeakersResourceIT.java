package airhacks.qmp.speakers.boundary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;

@QuarkusTest
public class SpeakersResourceIT {

    @Inject
    @RestClient
    SpeakersResourceClient rut;

    JsonObject speakerJson(String name, String email) {
        return Json.createObjectBuilder()
                .add("name", name)
                .add("email", email)
                .build();
    }

    JsonObject sessionJson(String title) {
        return Json.createObjectBuilder()
                .add("title", title)
                .build();
    }

    String createAndGetId(String name, String email) {
        var response = this.rut.createSpeaker(speakerJson(name, email));
        assertEquals(201, response.getStatus());
        var body = response.readEntity(JsonObject.class);
        return body.getString("id");
    }

    /** R1.1 */
    @Test
    public void r1_1_createSpeaker() {
        var response = this.rut.createSpeaker(speakerJson("Duke", "duke@java.net"));
        assertEquals(201, response.getStatus());
        var body = response.readEntity(JsonObject.class);
        assertNotNull(body.getString("id"));
        assertEquals("Duke", body.getString("name"));
        assertEquals("duke@java.net", body.getString("email"));
    }

    /** R1.2 */
    @Test
    public void r1_2_duplicateEmailRejected() {
        this.rut.createSpeaker(speakerJson("James", "james@gosling.io"));
        var response = this.rut.createSpeaker(speakerJson("Other James", "james@gosling.io"));
        assertEquals(400, response.getStatus());
    }

    /** R1.3 */
    @Test
    public void r1_3_missingFieldsRejected() {
        var noEmail = Json.createObjectBuilder().add("name", "Orphan").build();
        var response = this.rut.createSpeaker(noEmail);
        assertEquals(400, response.getStatus());
    }

    /** R2.1 */
    @Test
    public void r2_1_listSpeakers() {
        this.rut.createSpeaker(speakerJson("Venkat", "venkat@agiledeveloper.com"));
        var speakers = this.rut.listSpeakers();
        assertFalse(speakers.isEmpty());
    }

    /** R3.1 */
    @Test
    public void r3_1_getSpeaker() {
        var id = createAndGetId("Brian", "brian@goetz.io");
        var response = this.rut.getSpeaker(id);
        assertEquals(200, response.getStatus());
        var body = response.readEntity(JsonObject.class);
        assertEquals("Brian", body.getString("name"));
    }

    /** R3.2 */
    @Test
    public void r3_2_getSpeakerNotFound() {
        var response = this.rut.getSpeaker("nonexistent");
        assertEquals(404, response.getStatus());
    }

    /** R4.1 */
    @Test
    public void r4_1_updateSpeaker() {
        var id = createAndGetId("Josh", "josh@bloch.dev");
        var update = Json.createObjectBuilder().add("name", "Joshua").build();
        var response = this.rut.updateSpeaker(id, update);
        assertEquals(200, response.getStatus());
        var body = response.readEntity(JsonObject.class);
        assertEquals("Joshua", body.getString("name"));
    }

    /** R4.2 */
    @Test
    public void r4_2_updateSpeakerNotFound() {
        var update = Json.createObjectBuilder().add("name", "Ghost").build();
        var response = this.rut.updateSpeaker("nonexistent", update);
        assertEquals(404, response.getStatus());
    }

    /** R4.3 */
    @Test
    public void r4_3_updateEmailConflict() {
        this.rut.createSpeaker(speakerJson("Adam", "adam@bien.com"));
        var id = createAndGetId("Eve", "eve@paradise.org");
        var update = Json.createObjectBuilder().add("email", "adam@bien.com").build();
        var response = this.rut.updateSpeaker(id, update);
        assertEquals(400, response.getStatus());
    }

    /** R5.1 */
    @Test
    public void r5_1_deleteSpeakerCascadesSessions() {
        var id = createAndGetId("Deletable", "deletable@void.io");
        this.rut.addSession(id, sessionJson("Doomed Session"));
        var response = this.rut.deleteSpeaker(id);
        assertEquals(204, response.getStatus());
        var getResponse = this.rut.getSpeaker(id);
        assertEquals(404, getResponse.getStatus());
    }

    /** R5.2 */
    @Test
    public void r5_2_deleteSpeakerNotFound() {
        var response = this.rut.deleteSpeaker("nonexistent");
        assertEquals(404, response.getStatus());
    }

    /** R6.1 */
    @Test
    public void r6_1_addSession() {
        var id = createAndGetId("Kirk", "kirk@enterprise.io");
        var response = this.rut.addSession(id, sessionJson("Warp Drive Internals"));
        assertEquals(201, response.getStatus());
        var body = response.readEntity(JsonObject.class);
        assertNotNull(body.getString("id"));
        assertEquals("Warp Drive Internals", body.getString("title"));
    }

    /** R6.2 */
    @Test
    public void r6_2_addSessionSpeakerNotFound() {
        var response = this.rut.addSession("nonexistent", sessionJson("Orphan Talk"));
        assertEquals(404, response.getStatus());
    }

    /** R7.1 */
    @Test
    public void r7_1_listSessions() {
        var id = createAndGetId("Spock", "spock@vulcan.net");
        this.rut.addSession(id, sessionJson("Logic Programming"));
        var sessions = this.rut.listSessions(id);
        assertFalse(sessions.isEmpty());
    }

    /** R7.2 */
    @Test
    public void r7_2_listSessionsSpeakerNotFound() {
        var response = this.rut.getSpeaker("nonexistent");
        assertEquals(404, response.getStatus());
    }

    /** R8.1 */
    @Test
    public void r8_1_removeSession() {
        var id = createAndGetId("Scotty", "scotty@engineering.io");
        var sessionResponse = this.rut.addSession(id, sessionJson("Transporter Maintenance"));
        var sessionId = sessionResponse.readEntity(JsonObject.class).getString("id");
        var response = this.rut.removeSession(id, sessionId);
        assertEquals(204, response.getStatus());
        var sessions = this.rut.listSessions(id);
        assertTrue(sessions.isEmpty());
    }

    /** R8.2 */
    @Test
    public void r8_2_removeSessionNotFound() {
        var id = createAndGetId("Uhura", "uhura@comms.io");
        var response = this.rut.removeSession(id, "nonexistent");
        assertEquals(404, response.getStatus());
    }
}
