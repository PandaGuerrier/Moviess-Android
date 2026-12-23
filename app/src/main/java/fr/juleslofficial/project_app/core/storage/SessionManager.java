package fr.juleslofficial.project_app.core.storage;

import androidx.annotation.Nullable;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import fr.juleslofficial.project_app.core.json.Json;
import fr.juleslofficial.project_app.core.network.HttpService;
import fr.juleslofficial.project_app.data.auth.model.User;

public final class SessionManager implements HttpService.TokenProvider {

    public interface Listener {
        void onSessionEnded();
    }

    private static final String KEY_TOKEN = "session.token";
    private static final String KEY_USER = "session.user";

    private final SecureStorage storage;
    private final Set<Listener> listeners = new CopyOnWriteArraySet<>();
    @Nullable private volatile String token;
    @Nullable private volatile User user;

    public SessionManager(SecureStorage storage) {
        this.storage = storage;
        this.token = storage.get(KEY_TOKEN);
        this.user = readUser();
    }

    public boolean isLoggedIn() {
        return token != null;
    }

    @Nullable
    @Override
    public String getToken() {
        return token;
    }

    @Nullable
    public User getUser() {
        return user;
    }

    public void open(String token, User user) {
        this.token = token;
        this.user = user;
        storage.put(KEY_TOKEN, token);
        storage.put(KEY_USER, user.toJson().toString());
    }

    /** Après GET /auth/me ou PUT /auth/me. */
    public void updateUser(User user) {
        this.user = user;
        storage.put(KEY_USER, user.toJson().toString());
    }

    public void close() {
        boolean wasLoggedIn = token != null;
        token = null;
        user = null;
        storage.remove(KEY_TOKEN);
        storage.remove(KEY_USER);
        if (wasLoggedIn) {
            for (Listener listener : listeners) listener.onSessionEnded();
        }
    }

    public void addListener(Listener listener) { listeners.add(listener); }
    public void removeListener(Listener listener) { listeners.remove(listener); }

    @Nullable
    private User readUser() {
        String json = storage.get(KEY_USER);
        if (json == null) return null;
        try {
            return Json.parse(json, User.PARSER);
        } catch (Exception e) {
            storage.remove(KEY_USER);
            return null;
        }
    }
}
