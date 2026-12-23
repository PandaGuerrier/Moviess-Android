package fr.juleslofficial.project_app.data.auth.enums;

/** Valeurs de l'API : "movie" ou "tv". */
public enum MediaType {
    MOVIE("movie"),
    TV("tv");

    private final String key;

    MediaType(String key) {
        this.key = key;
    }

    /** La valeur envoyée à l'API. */
    public String key() {
        return key;
    }

    public static MediaType get(String type) {
        for (MediaType value : values()) {
            if (value.key.equals(type)) return value;
        }
        throw new IllegalArgumentException("Unexpected media type: " + type);
    }
}
