package fr.juleslofficial.project_app.core.network;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import fr.juleslofficial.project_app.core.json.Json;
import fr.juleslofficial.project_app.core.json.JsonParseException;
import fr.juleslofficial.project_app.core.json.JsonParser;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;

/**
 * Le client HTTP de l'app. Une seule instance (voir ServiceLocator).
 *
 * - préfixe /api/v1, headers communs, token Bearer (sauf requêtes anonymous())
 * - parse la réponse via un {@link JsonParser} (le contrat JSON -> objet)
 * - transforme toute erreur en {@link ApiException} avec le message de l'API
 * - prévient le {@link Listener} sur 401 (session expirée) et 426 (app trop ancienne)
 *
 * Les repositories l'utilisent ; les écrans ne l'appellent pas directement.
 */
public final class HttpService {

    /** Fournit le token courant (SessionManager). */
    public interface TokenProvider {
        @Nullable String getToken();
    }

    /** Événements globaux, appelés sur le thread UI. */
    public interface Listener {
        /** Le token envoyé a été refusé : il faut se reconnecter. */
        default void onUnauthorized() {}

        /** L'API refuse cette version de l'app (HTTP 426). */
        default void onOutdated(String message) {}
    }

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final HttpUrl apiUrl;
    private final Map<String, String> defaultHeaders;
    @Nullable private final TokenProvider tokenProvider;
    private final Handler mainThread = new Handler(Looper.getMainLooper());
    @Nullable private volatile Listener listener;

    private HttpService(Builder builder) {
        HttpUrl base = HttpUrl.get(builder.baseUrl);
        this.apiUrl = base.newBuilder().addPathSegments("api/v1").build();
        this.defaultHeaders = new LinkedHashMap<>(builder.headers);
        this.tokenProvider = builder.tokenProvider;

        OkHttpClient.Builder http = new OkHttpClient.Builder()
                .connectTimeout(builder.timeoutSeconds, TimeUnit.SECONDS)
                .readTimeout(builder.timeoutSeconds, TimeUnit.SECONDS)
                .writeTimeout(builder.timeoutSeconds, TimeUnit.SECONDS);
        if (builder.logging) {
            HttpLoggingInterceptor logs = new HttpLoggingInterceptor();
            logs.setLevel(HttpLoggingInterceptor.Level.BASIC);
            logs.redactHeader("Authorization");
            http.addInterceptor(logs);
        }
        this.client = http.build();
    }

    public void setListener(@Nullable Listener listener) {
        this.listener = listener;
    }

    /**
     * Exécute en arrière-plan ; le callback arrive sur le thread UI.
     * parser peut être null quand la réponse n'a pas d'intérêt (204, DELETE...).
     */
    @NonNull
    public <T> ApiCall enqueue(HttpRequest request, @Nullable JsonParser<T> parser, ApiCallback<T> callback) {
        final boolean[] sentToken = new boolean[1];
        Call call = client.newCall(toOkHttp(request, sentToken));
        ApiCall apiCall = new ApiCall(call);

        call.enqueue(new Callback() {
            @Override
            public void onResponse(@NonNull Call c, @NonNull Response response) {
                try {
                    T result = handle(response, parser, sentToken[0]);
                    deliver(apiCall, () -> callback.onSuccess(result), callback);
                } catch (ApiException error) {
                    deliver(apiCall, () -> callback.onError(error), callback);
                }
            }

            @Override
            public void onFailure(@NonNull Call c, @NonNull IOException e) {
                deliver(apiCall, () -> callback.onError(ApiException.network(e)), callback);
            }
        });
        return apiCall;
    }

    /** Version bloquante, à n'appeler que hors du thread UI. */
    @WorkerThread
    @Nullable
    public <T> T execute(HttpRequest request, @Nullable JsonParser<T> parser) throws ApiException {
        final boolean[] sentToken = new boolean[1];
        Call call = client.newCall(toOkHttp(request, sentToken));
        try {
            return handle(call.execute(), parser, sentToken[0]);
        } catch (IOException e) {
            throw ApiException.network(e);
        }
    }

    // --- Interne ---

    private Request toOkHttp(HttpRequest request, boolean[] sentToken) {
        HttpUrl.Builder url = apiUrl.newBuilder().addPathSegments(request.getPath());
        for (Map.Entry<String, String> q : request.getQuery().entrySet()) {
            url.addQueryParameter(q.getKey(), q.getValue());
        }

        Request.Builder builder = new Request.Builder().url(url.build());
        for (Map.Entry<String, String> h : defaultHeaders.entrySet()) builder.header(h.getKey(), h.getValue());
        for (Map.Entry<String, String> h : request.getHeaders().entrySet()) builder.header(h.getKey(), h.getValue());

        String token = request.isAuthenticated() && tokenProvider != null ? tokenProvider.getToken() : null;
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
            sentToken[0] = true;
        }

        JSONObject body = request.getBody();
        RequestBody requestBody = body != null
                ? RequestBody.create(body.toString(), JSON)
                : request.getMethod().requiresBody() ? RequestBody.create("{}", JSON) : null;
        builder.method(request.getMethod().name(), requestBody);
        return builder.build();
    }

    @Nullable
    private <T> T handle(Response response, @Nullable JsonParser<T> parser, boolean sentToken) throws ApiException {
        try (Response r = response; ResponseBody responseBody = r.body()) {
            String body = responseBody == null ? "" : responseBody.string();

            if (!r.isSuccessful()) {
                String message = errorMessage(body);
                if (r.code() == 401 && sentToken) notify(l -> l.onUnauthorized());
                if (r.code() == 426) notify(l -> l.onOutdated(message));
                throw ApiException.http(r.code(), message);
            }

            if (parser == null || body.trim().isEmpty()) return null;
            return Json.parse(body, parser);
        } catch (IOException e) {
            throw ApiException.network(e);
        } catch (JsonParseException e) {
            throw ApiException.parse(e);
        }
    }

    /** Erreurs VineJS : { errors: [{ message }] } ; le reste : { message }. */
    static String errorMessage(String body) {
        try {
            JSONObject json = new JSONObject(body);
            JSONArray errors = json.optJSONArray("errors");
            if (errors != null && errors.length() > 0) {
                JSONObject first = errors.optJSONObject(0);
                if (first != null && !first.optString("message").isEmpty()) return first.optString("message");
            }
            String message = json.optString("message");
            if (!message.isEmpty()) return message;
        } catch (Exception ignored) {
            // Corps vide ou non JSON (ex. page d'erreur du proxy).
        }
        return ApiException.DEFAULT_MESSAGE;
    }

    private <T> void deliver(ApiCall call, Runnable result, ApiCallback<T> callback) {
        mainThread.post(() -> {
            if (call.isCanceled()) return;
            result.run();
            callback.onComplete();
        });
    }

    private interface ListenerEvent {
        void dispatch(Listener listener);
    }

    private void notify(ListenerEvent event) {
        mainThread.post(() -> {
            Listener l = listener;
            if (l != null) event.dispatch(l);
        });
    }

    // --- Builder ---

    public static final class Builder {
        private final String baseUrl;
        private final Map<String, String> headers = new LinkedHashMap<>();
        @Nullable private TokenProvider tokenProvider;
        private boolean logging;
        private long timeoutSeconds = 20;

        /** baseUrl sans /api/v1, ex. "https://moviess.juleslofficial.fr". */
        public Builder(String baseUrl) {
            this.baseUrl = baseUrl;
            headers.put("Accept", "application/json");
        }

        public Builder header(String name, String value) {
            headers.put(name, value);
            return this;
        }

        public Builder tokenProvider(TokenProvider tokenProvider) {
            this.tokenProvider = tokenProvider;
            return this;
        }

        public Builder logging(boolean enabled) {
            this.logging = enabled;
            return this;
        }

        public Builder timeoutSeconds(long seconds) {
            this.timeoutSeconds = seconds;
            return this;
        }

        public HttpService build() {
            return new HttpService(this);
        }
    }
}
