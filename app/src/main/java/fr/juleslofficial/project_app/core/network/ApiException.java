package fr.juleslofficial.project_app.core.network;

import androidx.annotation.NonNull;

/**
 * Toute erreur d'un appel API, avec un message affichable tel quel à l'utilisateur.
 */
public class ApiException extends Exception {

    public enum Kind {
        /** Pas de réseau, timeout, serveur injoignable. */
        NETWORK,
        /** L'API a répondu avec un statut d'erreur (4xx / 5xx). */
        HTTP,
        /** Réponse reçue mais JSON inattendu. */
        PARSE
    }

    public static final String DEFAULT_MESSAGE = "Une erreur est survenue.";
    public static final String NETWORK_MESSAGE = "Connexion impossible. Vérifie ton réseau.";

    private final Kind kind;
    private final int status;

    public ApiException(@NonNull Kind kind, int status, @NonNull String message, Throwable cause) {
        super(message, cause);
        this.kind = kind;
        this.status = status;
    }

    static ApiException network(Throwable cause) {
        return new ApiException(Kind.NETWORK, 0, NETWORK_MESSAGE, cause);
    }

    static ApiException http(int status, String message) {
        return new ApiException(Kind.HTTP, status, message, null);
    }

    static ApiException parse(Throwable cause) {
        return new ApiException(Kind.PARSE, 0, DEFAULT_MESSAGE, cause);
    }

    @NonNull public Kind getKind() { return kind; }

    /** Statut HTTP, 0 si l'API n'a pas répondu. */
    public int getStatus() { return status; }

    public boolean isNetwork() { return kind == Kind.NETWORK; }
    public boolean isUnauthorized() { return status == 401; }
    public boolean isNotFound() { return status == 404; }
    public boolean isValidation() { return status == 422; }
    public boolean isTooManyRequests() { return status == 429; }
}
