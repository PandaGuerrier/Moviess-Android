package fr.juleslofficial.project_app.core.json;

import org.json.JSONObject;

/**
 * Le contrat inverse « objet -> JSON » : pour les corps de requête et le stockage local
 * (ex. l'utilisateur connecté gardé dans SessionManager).
 */
public interface JsonSerializable {

    JSONObject toJson();
}
