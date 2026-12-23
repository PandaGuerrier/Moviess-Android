package fr.juleslofficial.project_app.core.json;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Point d'entrée : texte JSON -> objet, via un {@link JsonParser}. */
public final class Json {

    private Json() {}

    public static <T> T parse(String body, JsonParser<T> parser) throws JsonParseException {
        try {
            return parser.parse(new JSONObject(body));
        } catch (JSONException | RuntimeException e) {
            throw new JsonParseException("JSON invalide : " + e.getMessage(), e);
        }
    }

    /**
     * Construit un JSONObject sans try/catch :
     * <pre>Json.object().put("email", email).build()</pre>
     */
    public static Builder object() {
        return new Builder();
    }

    public static final class Builder {
        private final JSONObject json = new JSONObject();

        private Builder() {}

        /** null est écrit comme JSON null (utile pour vider un champ côté API). */
        public Builder put(String key, Object value) {
            try {
                json.put(key, value == null ? JSONObject.NULL : value);
            } catch (JSONException e) {
                throw new IllegalArgumentException("Valeur JSON invalide pour " + key, e);
            }
            return this;
        }

        public Builder put(String key, JsonSerializable value) {
            return put(key, value == null ? null : (Object) value.toJson());
        }

        public Builder put(String key, Iterable<?> values) {
            JSONArray array = new JSONArray();
            for (Object value : values) array.put(value);
            return put(key, (Object) array);
        }

        public JSONObject build() {
            return json;
        }
    }
}
