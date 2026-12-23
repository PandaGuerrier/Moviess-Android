package fr.juleslofficial.project_app.data.auth;

import android.text.TextUtils;

import java.util.Collection;
import java.util.List;

import fr.juleslofficial.project_app.core.json.Envelope;
import fr.juleslofficial.project_app.core.json.Json;
import fr.juleslofficial.project_app.core.network.ApiCall;
import fr.juleslofficial.project_app.core.network.ApiCallback;
import fr.juleslofficial.project_app.core.network.HttpRequest;
import fr.juleslofficial.project_app.core.network.HttpService;
import fr.juleslofficial.project_app.core.storage.SessionManager;
import fr.juleslofficial.project_app.data.auth.enums.MediaType;
import fr.juleslofficial.project_app.data.auth.model.Deck;
import fr.juleslofficial.project_app.data.auth.model.Discovery;

/** Routes du swipe de Moviess : GET /deck et POST /swipes. */
public final class MoviesRepository {

    /** Valeurs de direction attendues par POST /swipes. */
    public static final String RIGHT = "right"; // tenté -> watchlist
    public static final String LEFT = "left";   // pas pour moi
    public static final String UP = "up";       // déjà vu

    private final HttpService http;

    public MoviesRepository(HttpService http, SessionManager session) {
        this.http = http;
    }

    /**
     * Les prochaines cartes.
     * @param moods 1 à 3 clés d'humeur (feel_good, niche...)
     * @param skip  cartes déjà montrées, au format "movie:123" (voir Discovery.key())
     */
    public ApiCall getDeck(List<String> moods, MediaType mediaType, Collection<String> skip,
                           ApiCallback<Deck> callback) {
        HttpRequest request = HttpRequest.get("/deck")
                .query("moods", TextUtils.join(",", moods))
                .query("mediaType", mediaType.key())
                .query("skip", skip.isEmpty() ? null : TextUtils.join(",", skip));

        return http.enqueue(request, Envelope.data(Deck.PARSER), callback);
    }

    /** Enregistre un swipe. direction : RIGHT, LEFT ou UP. */
    public ApiCall swipe(Discovery card, String direction, ApiCallback<Void> callback) {
        HttpRequest request = HttpRequest.post("/swipes").body(Json.object()
                .put("tmdbId", card.getTmdbId())
                .put("mediaType", card.getMediaType().key())
                .put("direction", direction)
                .build());

        return http.enqueue(request, null, callback);
    }
}
