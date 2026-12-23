package fr.juleslofficial.project_app;

import android.app.Application;

import fr.juleslofficial.project_app.core.di.ServiceLocator;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ServiceLocator.init(this);
    }
}
