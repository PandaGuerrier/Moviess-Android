package fr.juleslofficial.project_app.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fr.juleslofficial.project_app.R;
import fr.juleslofficial.project_app.data.auth.model.User;
import fr.juleslofficial.project_app.databinding.ActivityHomeBinding;
import fr.juleslofficial.project_app.ui.auth.LoginActivity;
import fr.juleslofficial.project_app.ui.base.BaseActivity;
import fr.juleslofficial.project_app.ui.swipe.SwipeActivity;

public class HomeActivity extends BaseActivity<ActivityHomeBinding> {


    @Override
    protected ActivityHomeBinding inflateBinding(LayoutInflater inflater) {
        return ActivityHomeBinding.inflate(inflater);
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        User user = services().session().getUser();

        binding.userWelcome.setText("Hi " + user.getUsername());

        binding.swipeButton.setOnClickListener(v -> navigate(SwipeActivity.class));

        binding.logoutButton.setOnClickListener(v -> {
            services().auth().logout();
            navigateAndClear(LoginActivity.class);
        });


    }
}