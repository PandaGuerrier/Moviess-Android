package fr.juleslofficial.project_app.data.auth.model;

import org.json.JSONException;
import org.json.JSONObject;

import fr.juleslofficial.project_app.core.json.JsonParser;
import fr.juleslofficial.project_app.core.json.JsonReader;

/** Réponse de login : { token, user }. */
public final class AuthSession {

    public static final JsonParser<AuthSession> PARSER = AuthSession::new;

    private final String token;
    private final User user;

    private AuthSession(JSONObject json) throws JSONException {
        token = JsonReader.requireString(json, "token");
        User parsed = JsonReader.object(json, "user", User.PARSER);
        if (parsed == null) throw new JSONException("Champ obligatoire manquant : user");
        user = parsed;
    }

    public String getToken() { return token; }
    public User getUser() { return user; }
}
