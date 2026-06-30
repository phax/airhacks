package airhacks.qmp.speakers.entity;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import jakarta.json.Json;
import jakarta.json.JsonObject;

public class Speaker {

    private final String id;
    private String name;
    private String email;
    private final List<Session> sessions;

    public Speaker(String name, String email) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.sessions = new CopyOnWriteArrayList<>();
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getEmail() {
        return this.email;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Session> getSessions() {
        return this.sessions;
    }

    public Session addSession(String title) {
        var session = new Session(title);
        this.sessions.add(session);
        return session;
    }

    public boolean removeSession(String sessionId) {
        return this.sessions.removeIf(s -> s.getId().equals(sessionId));
    }

    public static Speaker fromJSON(JsonObject json) {
        return new Speaker(
                json.getString("name"),
                json.getString("email"));
    }

    public JsonObject toJSON() {
        return Json.createObjectBuilder()
                .add("id", this.id)
                .add("name", this.name)
                .add("email", this.email)
                .build();
    }
}
