package fr.juleslofficial.project_app.core.json;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lectures null-safe pour écrire les parseurs des modèles.
 *
 * Pourquoi : org.json a des pièges (optString renvoie "null" pour un null JSON, optInt renvoie 0
 * pour un champ absent...). Ici : absent ou null -> null (ou la valeur par défaut donnée),
 * champ obligatoire absent -> JSONException.
 */
public final class JsonReader {

    private JsonReader() {}

    // --- Obligatoires (JSONException si absent ou null) ---

    @NonNull
    public static String requireString(JSONObject json, String key) throws JSONException {
        String value = string(json, key);
        if (value == null) throw new JSONException("Champ obligatoire manquant : " + key);
        return value;
    }

    public static int requireInt(JSONObject json, String key) throws JSONException {
        if (isMissing(json, key)) throw new JSONException("Champ obligatoire manquant : " + key);
        return json.getInt(key);
    }

    // --- Optionnels ---

    @Nullable
    public static String string(JSONObject json, String key) {
        return isMissing(json, key) ? null : json.optString(key);
    }

    @NonNull
    public static String string(JSONObject json, String key, @NonNull String fallback) {
        String value = string(json, key);
        return value == null ? fallback : value;
    }

    @Nullable
    public static Integer integer(JSONObject json, String key) {
        if (isMissing(json, key)) return null;
        Object value = json.opt(key);
        return value instanceof Number ? ((Number) value).intValue() : null;
    }

    public static int integer(JSONObject json, String key, int fallback) {
        Integer value = integer(json, key);
        return value == null ? fallback : value;
    }

    @Nullable
    public static Double decimal(JSONObject json, String key) {
        if (isMissing(json, key)) return null;
        Object value = json.opt(key);
        return value instanceof Number ? ((Number) value).doubleValue() : null;
    }

    public static double decimal(JSONObject json, String key, double fallback) {
        Double value = decimal(json, key);
        return value == null ? fallback : value;
    }

    public static boolean bool(JSONObject json, String key, boolean fallback) {
        if (isMissing(json, key)) return fallback;
        Object value = json.opt(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    /** Un sous-objet, parsé avec son propre contrat. null si absent. */
    @Nullable
    public static <T> T object(JSONObject json, String key, JsonParser<T> parser) throws JSONException {
        JSONObject child = isMissing(json, key) ? null : json.optJSONObject(key);
        return child == null ? null : parser.parse(child);
    }

    /** Un tableau d'objets. Liste vide (jamais null) si absent. */
    @NonNull
    public static <T> List<T> list(JSONObject json, String key, JsonParser<T> parser) throws JSONException {
        JSONArray array = isMissing(json, key) ? null : json.optJSONArray(key);
        return list(array, parser);
    }

    @NonNull
    public static <T> List<T> list(@Nullable JSONArray array, JsonParser<T> parser) throws JSONException {
        if (array == null) return Collections.emptyList();
        List<T> items = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item != null) items.add(parser.parse(item));
        }
        return Collections.unmodifiableList(items);
    }

    @NonNull
    public static List<String> stringList(JSONObject json, String key) {
        JSONArray array = isMissing(json, key) ? null : json.optJSONArray(key);
        if (array == null) return Collections.emptyList();
        List<String> items = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            if (!array.isNull(i)) items.add(array.optString(i));
        }
        return Collections.unmodifiableList(items);
    }

    @NonNull
    public static List<Integer> intList(JSONObject json, String key) {
        JSONArray array = isMissing(json, key) ? null : json.optJSONArray(key);
        if (array == null) return Collections.emptyList();
        List<Integer> items = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            Object value = array.opt(i);
            if (value instanceof Number) items.add(((Number) value).intValue());
        }
        return Collections.unmodifiableList(items);
    }

    private static boolean isMissing(JSONObject json, String key) {
        return !json.has(key) || json.isNull(key);
    }
}
