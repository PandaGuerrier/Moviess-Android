package fr.juleslofficial.project_app.core.network;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import fr.juleslofficial.project_app.core.json.JsonSerializable;

/**
 * Une requête vers l'API, décrite sans rien exécuter :
 * <pre>
 *     HttpRequest.get("/search").query("q", "dune").query("page", 2)
 *     HttpRequest.post("/auth/magic-link").body(Json.object().put("email", email).build()).anonymous()
 * </pre>
 * Le chemin est relatif à /api/v1. Par défaut le token de session est envoyé ; anonymous() l'évite.
 */
public final class HttpRequest {

    private final HttpMethod method;
    private final String path;
    private final Map<String, String> query = new LinkedHashMap<>();
    private final Map<String, String> headers = new LinkedHashMap<>();
    @Nullable private JSONObject body;
    private boolean authenticated = true;

    private HttpRequest(HttpMethod method, String path) {
        this.method = method;
        this.path = path.startsWith("/") ? path.substring(1) : path;
    }

    public static HttpRequest get(String path) { return new HttpRequest(HttpMethod.GET, path); }
    public static HttpRequest post(String path) { return new HttpRequest(HttpMethod.POST, path); }
    public static HttpRequest put(String path) { return new HttpRequest(HttpMethod.PUT, path); }
    public static HttpRequest patch(String path) { return new HttpRequest(HttpMethod.PATCH, path); }
    public static HttpRequest delete(String path) { return new HttpRequest(HttpMethod.DELETE, path); }

    /** Ignoré si value est null : pratique pour les filtres optionnels. */
    public HttpRequest query(String key, @Nullable Object value) {
        if (value != null) query.put(key, String.valueOf(value));
        return this;
    }

    public HttpRequest header(String name, String value) {
        headers.put(name, value);
        return this;
    }

    public HttpRequest body(@Nullable JSONObject body) {
        this.body = body;
        return this;
    }

    public HttpRequest body(@Nullable JsonSerializable body) {
        this.body = body == null ? null : body.toJson();
        return this;
    }

    /** N'envoie pas le token (routes publiques : login, showcase...). */
    public HttpRequest anonymous() {
        this.authenticated = false;
        return this;
    }

    public HttpMethod getMethod() { return method; }
    public String getPath() { return path; }
    public Map<String, String> getQuery() { return Collections.unmodifiableMap(query); }
    public Map<String, String> getHeaders() { return Collections.unmodifiableMap(headers); }
    @Nullable public JSONObject getBody() { return body; }
    public boolean isAuthenticated() { return authenticated; }

    @Override
    public String toString() {
        return method + " /" + path;
    }
}
