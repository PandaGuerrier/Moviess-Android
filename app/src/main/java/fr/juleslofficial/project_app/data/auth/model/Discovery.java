package fr.juleslofficial.project_app.data.auth.model;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import fr.juleslofficial.project_app.core.json.JsonParser;
import fr.juleslofficial.project_app.core.json.JsonReader;
import fr.juleslofficial.project_app.data.auth.enums.MediaType;

/** Une carte du deck (un élément de data.cards de GET /deck). */
public class Discovery {
    public static final JsonParser<Discovery> PARSER = Discovery::new;

    private final int tmdbId;
    private final MediaType mediaType;
    private final String title;
    private final String overview;
    @Nullable private final String posterPath;
    @Nullable private final String pitch;

    private Discovery(JSONObject json) throws JSONException {
        tmdbId = JsonReader.requireInt(json, "tmdbId");
        mediaType = MediaType.get(JsonReader.requireString(json, "mediaType"));
        title = JsonReader.requireString(json, "title");
        overview = JsonReader.string(json, "overview", "");
        posterPath = JsonReader.string(json, "posterPath");
        pitch = JsonReader.string(json, "pitch");
    }

    public int getTmdbId() { return tmdbId; }
    public MediaType getMediaType() { return mediaType; }
    public String getTitle() { return title; }
    public String getOverview() { return overview; }
    @Nullable public String getPosterPath() { return posterPath; }
    @Nullable public String getPitch() { return pitch; }

    /** URL complète de l'affiche sur le CDN de TMDB (w500 : assez net pour une carte plein écran). */
    @Nullable
    public String getPosterUrl() {
        return posterPath == null ? null : "https://image.tmdb.org/t/p/w500" + posterPath;
    }

    /** Format attendu par le paramètre skip de /deck : "movie:693134". */
    public String key() {
        return mediaType.key() + ":" + tmdbId;
    }
}

/*
 * Exemple de carte :
 * {
 *   "tmdbId": 693134,
 *   "mediaType": "movie",
 *   "title": "Dune : Deuxième partie",
 *   "originalTitle": "Dune: Part Two",
 *   "overview": "Paul Atréides s'unit à Chani et aux Fremen…",
 *   "posterPath": "/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg",
 *   "backdropPath": "/xOMo8BRK7PfcJv9JCnx7s5hj0PX.jpg",
 *   "releaseYear": 2024,
 *   "genreIds": [878, 12],
 *   "voteAverage": 8.2,
 *   "pitch": "Une fresque épique pour en prendre plein les yeux.",
 *   "match": 87,
 *   "providers": [{ "key": "netflix", "name": "Netflix", "logoPath": "/pbpM….jpg" }],
 *   "friends": [{ "id": "7c9d…", "name": "Hugo", "avatarUrl": null }]
 * }
 */
