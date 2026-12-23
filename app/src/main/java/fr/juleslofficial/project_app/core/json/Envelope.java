package fr.juleslofficial.project_app.core.json;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public final class Envelope {

    private static final String DATA = "data";

    private Envelope() {}

    public static <T> JsonParser<T> data(JsonParser<T> parser) {
        return json -> {
            JSONObject data = json.optJSONObject(DATA);
            if (data == null) throw new JSONException("Réponse sans objet \"data\"");
            return parser.parse(data);
        };
    }

    public static <T> JsonParser<List<T>> dataList(JsonParser<T> parser) {
        return json -> JsonReader.list(json.optJSONArray(DATA), parser);
    }
}
