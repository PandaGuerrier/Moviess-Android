package fr.juleslofficial.project_app.core.di;

import android.content.Context;

import java.util.Locale;

import fr.juleslofficial.project_app.BuildConfig;
import fr.juleslofficial.project_app.core.network.HttpService;
import fr.juleslofficial.project_app.core.storage.SecureStorage;
import fr.juleslofficial.project_app.core.storage.SessionManager;
import fr.juleslofficial.project_app.data.auth.AuthRepository;
import fr.juleslofficial.project_app.data.auth.MoviesRepository;

/**
 * Les singletons de l'app, créés une fois dans App.onCreate().
 * Ajoute ici tes repositories : new XxxRepository(http).
 */
public final class ServiceLocator {

    private static ServiceLocator instance;

    private final SessionManager session;
    private final HttpService http;
    private final AuthRepository authRepository;
    private final MoviesRepository moviesRepository;

    private ServiceLocator(Context context) {
        session = new SessionManager(new SecureStorage(context));
        http = new HttpService.Builder(BuildConfig.API_BASE_URL)
                .header("Accept-Language", Locale.getDefault().getLanguage())
                .header("X-App-Version", BuildConfig.VERSION_NAME)
                .tokenProvider(session)
                .logging(BuildConfig.DEBUG)
                .build();
        // Token refusé par l'API -> on ferme la session (BaseActivity renvoie alors au login).
        http.setListener(new HttpService.Listener() {
            @Override public void onUnauthorized() { session.close(); }
        });

        authRepository = new AuthRepository(http, session);
        moviesRepository = new MoviesRepository(http, session);
    }

    public static void init(Context context) {
        if (instance == null) instance = new ServiceLocator(context.getApplicationContext());
    }

    public static ServiceLocator get() {
        if (instance == null) throw new IllegalStateException("ServiceLocator.init() pas appelé (App)");
        return instance;
    }

    public SessionManager session() { return session; }
    public HttpService http() { return http; }
    public AuthRepository auth() { return authRepository; }
    public MoviesRepository movies() { return moviesRepository; }
}
