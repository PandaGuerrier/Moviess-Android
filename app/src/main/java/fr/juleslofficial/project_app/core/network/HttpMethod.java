package fr.juleslofficial.project_app.core.network;

public enum HttpMethod {
    GET, POST, PUT, PATCH, DELETE;

    /** OkHttp exige un corps pour ces méthodes (on envoie "{}" si aucun). */
    boolean requiresBody() {
        return this == POST || this == PUT || this == PATCH;
    }
}
