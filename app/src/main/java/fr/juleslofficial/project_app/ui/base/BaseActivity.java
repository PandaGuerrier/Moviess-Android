package fr.juleslofficial.project_app.ui.base;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewbinding.ViewBinding;

import java.util.ArrayList;
import java.util.List;

import fr.juleslofficial.project_app.core.di.ServiceLocator;
import fr.juleslofficial.project_app.core.network.ApiCall;
import fr.juleslofficial.project_app.core.network.ApiException;
import fr.juleslofficial.project_app.core.storage.SessionManager;

/**
 * Base de tous les écrans :
 * <pre>
 * public class HomeActivity extends BaseActivity&lt;ActivityHomeBinding&gt; {
 *     protected ActivityHomeBinding inflateBinding(LayoutInflater inflater) {
 *         return ActivityHomeBinding.inflate(inflater);
 *     }
 *     protected void onReady(Bundle savedInstanceState) { ... }
 * }
 * </pre>
 * - binding prêt, edge-to-edge + padding des barres système
 * - track(call) : les appels API sont annulés à la fermeture de l'écran
 * - requiresAuth() : renvoie vers loginActivity() si la session se termine
 */
public abstract class BaseActivity<VB extends ViewBinding> extends AppCompatActivity
        implements SessionManager.Listener {

    protected VB binding;
    private final List<ApiCall> calls = new ArrayList<>();

    protected abstract VB inflateBinding(LayoutInflater inflater);

    /** Ton code d'écran (équivalent de onCreate, binding déjà prêt). */
    protected abstract void onReady(@Nullable Bundle savedInstanceState);

    /** true pour un écran réservé aux utilisateurs connectés. */
    protected boolean requiresAuth() {
        return false;
    }

    /** L'écran de login vers lequel renvoyer quand la session se termine. */
    @Nullable
    protected Class<?> loginActivity() {
        return null;
    }

    @Override
    protected final void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = inflateBinding(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemBarsPadding();

        if (requiresAuth() && !session().isLoggedIn()) {
            onSessionEnded();
            return;
        }
        onReady(savedInstanceState);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (requiresAuth()) session().addListener(this);
    }

    @Override
    protected void onStop() {
        session().removeListener(this);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        for (ApiCall call : calls) call.cancel();
        calls.clear();
        super.onDestroy();
    }

    @Override
    public void onSessionEnded() {
        Class<?> login = loginActivity();
        if (login != null) {
            startActivity(new Intent(this, login).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        }
        finish();
    }

    // --- Helpers ---

    protected ApiCall track(ApiCall call) {
        calls.add(call);
        return call;
    }

    protected ServiceLocator services() {
        return ServiceLocator.get();
    }

    protected SessionManager session() {
        return ServiceLocator.get().session();
    }

    protected void toast(CharSequence message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    protected void showError(ApiException error) {
        toast(error.getMessage());
    }

    protected void navigate(Class<?> activity) {
        startActivity(new Intent(this, activity));
    }

    /** Ouvre un écran en vidant la pile (ex. après login / logout). */
    protected void navigateAndClear(Class<?> activity) {
        startActivity(new Intent(this, activity).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }

    /** Padding sur la racine pour ne pas passer sous les barres. Surcharge pour gérer autrement. */
    protected void applySystemBarsPadding() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }
}
