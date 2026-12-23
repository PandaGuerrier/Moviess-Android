package fr.juleslofficial.project_app.core.network;

/**
 * Résultat d'un appel asynchrone. Toujours appelé sur le thread UI,
 * et jamais si l'appel a été annulé (ex. écran fermé).
 */
public interface ApiCallback<T> {

    void onSuccess(T result);

    void onError(ApiException error);

    /** Après onSuccess ou onError : cacher un loader, réactiver un bouton... */
    default void onComplete() {}
}
