package fr.juleslofficial.project_app.ui.auth;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import fr.juleslofficial.project_app.R;
import fr.juleslofficial.project_app.core.network.ApiCallback;
import fr.juleslofficial.project_app.core.network.ApiException;
import fr.juleslofficial.project_app.data.auth.AuthRepository;
import fr.juleslofficial.project_app.data.auth.model.User;
import fr.juleslofficial.project_app.databinding.ActivityLoginBinding;
import fr.juleslofficial.project_app.ui.base.BaseActivity;
import fr.juleslofficial.project_app.ui.home.HomeActivity;

public class LoginActivity extends BaseActivity<ActivityLoginBinding> {

    private enum State { FORM, SENT, LOGGED_IN }

    private static final String KEY_EMAIL = "email";
    private static final String KEY_STATE = "state";

    private AuthRepository auth;
    private State state = State.FORM;
    @Nullable private String email;

    @Override
    protected ActivityLoginBinding inflateBinding(LayoutInflater inflater) {
        return ActivityLoginBinding.inflate(inflater);
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        auth = services().auth();

        binding.sendButton.setOnClickListener(v -> sendLink());
        binding.emailInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEND) return false;
            sendLink();
            return true;
        });

        binding.changeEmailButton.setOnClickListener(v -> render(State.FORM));
        binding.logoutButton.setOnClickListener(v -> {
            auth.logout();
            render(State.FORM);
        });

        // Après une rotation : on retrouve l'état d'avant.
        if (savedInstanceState != null) {
            email = savedInstanceState.getString(KEY_EMAIL);
            state = State.valueOf(savedInstanceState.getString(KEY_STATE, State.FORM.name()));
        }

        if (session().isLoggedIn()) {
            navigateAndClear(HomeActivity.class);
        } else {
            render(state);
        }

        // Écran ouvert directement depuis le lien du mail.
        if (savedInstanceState == null) handleCallback(getIntent());
    }

    /** Écran déjà ouvert (launchMode singleTask) et l'utilisateur clique le lien du mail. */
    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        handleCallback(intent);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_EMAIL, email);
        outState.putString(KEY_STATE, state.name());
    }

    // --- Actions ---

    private void sendLink() {
        String input = String.valueOf(binding.emailInput.getText()).trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(input).matches()) {
            binding.emailLayout.setError(getString(R.string.login_email_invalid));
            return;
        }
        binding.emailLayout.setError(null);
        email = input;

        setLoading(true);
        track(auth.sendMagicLink(input, new ApiCallback<Void>() {
            @Override public void onSuccess(Void result) { render(State.SENT); }
            @Override public void onError(ApiException error) { showError(error); }
            @Override public void onComplete() { setLoading(false); }
        }));
    }

    private void handleCallback(@Nullable Intent intent) {
        Uri uri = intent == null ? null : intent.getData();
        if (uri == null || !"moviess".equals(uri.getScheme())) return;

        String token = uri.getQueryParameter("token");
        if (token == null) {
            // ?error=invalid_link : lien expiré ou déjà utilisé.
            toast(getString(R.string.login_link_invalid));
            render(State.FORM);
            return;
        }

        setLoading(true);
        track(auth.verifyMagicLink(token, new ApiCallback<User>() {
            @Override public void onSuccess(User user) { render(State.LOGGED_IN); }
            @Override public void onError(ApiException error) {
                showError(error);
                render(State.FORM);
            }
            @Override public void onComplete() { setLoading(false); }
        }));
    }

    // --- Affichage ---

    private void render(State newState) {
        state = newState;
        binding.form.setVisibility(newState == State.FORM ? View.VISIBLE : View.GONE);
        binding.sent.setVisibility(newState == State.SENT ? View.VISIBLE : View.GONE);
        binding.loggedIn.setVisibility(newState == State.LOGGED_IN ? View.VISIBLE : View.GONE);

        if (newState == State.SENT) {
            binding.sentMessage.setText(getString(R.string.login_check_email, email));
        }
        if (newState == State.LOGGED_IN) {
            navigateAndClear(HomeActivity.class);
        }
    }

    private void setLoading(boolean loading) {
        binding.loader.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.sendButton.setEnabled(!loading);
        binding.emailInput.setEnabled(!loading);
    }
}
