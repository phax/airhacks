package airhacks.qmp.speakers.control;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import airhacks.qmp.speakers.entity.Speaker;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SpeakerStore {

    List<Speaker> speakers = new CopyOnWriteArrayList<>();

    public Speaker create(String name, String email) {
        var speaker = new Speaker(name, email);
        this.speakers.add(speaker);
        return speaker;
    }

    public List<Speaker> all() {
        return this.speakers;
    }

    public Optional<Speaker> findById(String id) {
        return this.speakers.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();
    }

    public boolean emailExists(String email) {
        return this.speakers.stream()
                .anyMatch(s -> s.getEmail().equals(email));
    }

    public boolean emailExistsForOther(String email, String excludeId) {
        return this.speakers.stream()
                .filter(s -> !s.getId().equals(excludeId))
                .anyMatch(s -> s.getEmail().equals(email));
    }

    public boolean remove(String id) {
        return this.speakers.removeIf(s -> s.getId().equals(id));
    }
}
