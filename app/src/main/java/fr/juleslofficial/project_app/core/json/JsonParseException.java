package fr.juleslofficial.project_app.core.json;

/** Le JSON reçu ne correspond pas au modèle attendu. */
public class JsonParseException extends Exception {

    public JsonParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
