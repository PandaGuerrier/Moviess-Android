package fr.juleslofficial.project_app.data.auth.model;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import fr.juleslofficial.project_app.core.json.JsonParser;
import fr.juleslofficial.project_app.core.json.JsonReader;

/** Réponse de GET /deck : { "aiRanked": true, "cards": [...] }. */
public class Deck {
    public static final JsonParser<Deck> PARSER = Deck::new;

    private final boolean aiRanked;
    private final List<Discovery> cards;

    private Deck(JSONObject json) throws JSONException {
        aiRanked = JsonReader.bool(json, "aiRanked", false);
        cards = JsonReader.list(json, "cards", Discovery.PARSER);
    }

    public boolean isAiRanked() { return aiRanked; }
    public List<Discovery> getCards() { return cards; }
}
