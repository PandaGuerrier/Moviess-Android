package fr.juleslofficial.project_app.data.auth.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import fr.juleslofficial.project_app.core.json.Json;
import fr.juleslofficial.project_app.core.json.JsonParser;
import fr.juleslofficial.project_app.core.json.JsonReader;
import fr.juleslofficial.project_app.core.json.JsonSerializable;


public final class User implements JsonSerializable {

    public static final JsonParser<User> PARSER = User::new;

    private final String id;
    private final String email;
    @Nullable private final String username;
    @Nullable private final String fullName;
    @Nullable private final String firstName;
    @Nullable private final String lastName;
    @Nullable private final String avatarUrl;
    private final boolean profileCompleted;
    private final boolean tasteCompleted;

    private User(JSONObject json) throws JSONException {
        id = JsonReader.requireString(json, "id");
        email = JsonReader.requireString(json, "email");
        username = JsonReader.string(json, "username");
        fullName = JsonReader.string(json, "fullName");
        firstName = JsonReader.string(json, "firstName");
        lastName = JsonReader.string(json, "lastName");
        avatarUrl = JsonReader.string(json, "avatarUrl");
        profileCompleted = JsonReader.bool(json, "profileCompleted", false);
        tasteCompleted = JsonReader.bool(json, "tasteCompleted", false);
    }

    @Override
    public JSONObject toJson() {
        return Json.object()
                .put("id", id)
                .put("email", email)
                .put("username", username)
                .put("fullName", fullName)
                .put("firstName", firstName)
                .put("lastName", lastName)
                .put("avatarUrl", avatarUrl)
                .put("profileCompleted", profileCompleted)
                .put("tasteCompleted", tasteCompleted)
                .build();
    }

    @NonNull public String getId() { return id; }
    @NonNull public String getEmail() { return email; }
    @Nullable public String getUsername() { return username; }
    @Nullable public String getFullName() { return fullName; }
    @Nullable public String getFirstName() { return firstName; }
    @Nullable public String getLastName() { return lastName; }
    @Nullable public String getAvatarUrl() { return avatarUrl; }
    public boolean isProfileCompleted() { return profileCompleted; }
    public boolean isTasteCompleted() { return tasteCompleted; }
}
