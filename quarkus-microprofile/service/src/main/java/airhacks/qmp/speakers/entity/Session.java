package airhacks.qmp.speakers.entity;

import java.util.UUID;

import jakarta.json.Json;
import jakarta.json.JsonObject;

public class Session {

    private final String id;
    private final String title;

    public Session(String title) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
    }

    public String getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public static Session fromJSON(JsonObject json) {
        return new Session(json.getString("title"));
    }

    public JsonObject toJSON() {
        return Json.createObjectBuilder()
                .add("id", this.id)
                .add("title", this.title)
                .build();
    }
}
