package fr.juleslofficial.project_app.data.auth;

import fr.juleslofficial.project_app.core.json.Envelope;
import fr.juleslofficial.project_app.core.json.Json;
import fr.juleslofficial.project_app.core.network.ApiCall;
import fr.juleslofficial.project_app.core.network.ApiCallback;
import fr.juleslofficial.project_app.core.network.ApiException;
import fr.juleslofficial.project_app.core.network.HttpRequest;
import fr.juleslofficial.project_app.core.network.HttpService;
import fr.juleslofficial.project_app.core.storage.SessionManager;
import fr.juleslofficial.project_app.data.auth.model.AuthSession;
import fr.juleslofficial.project_app.data.auth.model.User;

/**
 * Routes /api/v1/auth de Moviess. Login par magic link :
 * 1. sendMagicLink(email) : l'API envoie un mail
 * 2. le lien redirige vers moviess://auth/callback?token=...
 * 3. verifyMagicLink(token) : ouvre la session (token API + user stockés de façon chiffrée)
 */
public final class AuthRepository {

    private final HttpService http;
    private final SessionManager session;

    public AuthRepository(HttpService http, SessionManager session) {
        this.http = http;
        this.session = session;
    }

    public ApiCall sendMagicLink(String email, ApiCallback<Void> callback) {
        HttpRequest request = HttpRequest.post("/auth/magic-link")
                .body(Json.object().put("email", email).build())
                .anonymous();
        return http.enqueue(request, null, callback);
    }

    public ApiCall verifyMagicLink(String token, ApiCallback<User> callback) {
        HttpRequest request = HttpRequest.post("/auth/magic-link/verify")
                .body(Json.object().put("token", token).build())
                .anonymous();
        return http.enqueue(request, Envelope.data(AuthSession.PARSER), openSession(callback));
    }

    /** Uniquement contre une API lancée en développement (route absente en prod). */
    public ApiCall devLogin(String email, ApiCallback<User> callback) {
        HttpRequest request = HttpRequest.post("/auth/dev-login")
                .body(Json.object().put("email", email).build())
                .anonymous();
        return http.enqueue(request, Envelope.data(AuthSession.PARSER), openSession(callback));
    }

    /** Rafraîchit l'utilisateur connecté. */
    public ApiCall me(ApiCallback<User> callback) {
        return http.enqueue(HttpRequest.get("/auth/me"), Envelope.data(User.PARSER), new ApiCallback<User>() {
            @Override public void onSuccess(User user) {
                session.updateUser(user);
                callback.onSuccess(user);
            }
            @Override public void onError(ApiException error) { callback.onError(error); }
            @Override public void onComplete() { callback.onComplete(); }
        });
    }

    /** Révoque le token côté API puis ferme la session locale, même si l'API échoue. */
    public void logout() {
        http.enqueue(HttpRequest.delete("/auth/session"), null, new ApiCallback<Void>() {
            @Override public void onSuccess(Void result) {}
            @Override public void onError(ApiException error) {}
        });
        session.close();
    }

    private ApiCallback<AuthSession> openSession(ApiCallback<User> callback) {
        return new ApiCallback<AuthSession>() {
            @Override public void onSuccess(AuthSession result) {
                session.open(result.getToken(), result.getUser());
                callback.onSuccess(result.getUser());
            }
            @Override public void onError(ApiException error) { callback.onError(error); }
            @Override public void onComplete() { callback.onComplete(); }
        };
    }
}
