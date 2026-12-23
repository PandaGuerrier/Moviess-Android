package fr.juleslofficial.project_app.core.json;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Le contrat « JSON -> objet ».
 *
 * Chaque modèle expose son implémentation, en général une constante :
 * <pre>
 *     public static final JsonParser&lt;User&gt; PARSER = User::new;   // constructeur User(JSONObject)
 * </pre>
 * HttpService et les helpers ({@link JsonReader}, {@link Envelope}) ne connaissent que ce contrat :
 * ils ne savent rien des modèles.
 */
@FunctionalInterface
public interface JsonParser<T> {

    T parse(JSONObject json) throws JSONException;
}
