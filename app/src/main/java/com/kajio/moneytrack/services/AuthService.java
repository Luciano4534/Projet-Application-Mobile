package com.kajio.moneytrack.services;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.kajio.moneytrack.models.UserProfile;
import com.kajio.moneytrack.utils.Constants;

public class AuthService {
    public interface AuthCallback {
        void onSuccess(FirebaseUser user);

        void onError(String message);
    }

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public void register(String nom, String email, String password, AuthCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        callback.onError("Impossible de créer le compte.");
                        return;
                    }
                    saveProfile(user, nom, email, callback);
                })
                .addOnFailureListener(e -> callback.onError(mapError(e)));
    }

    public void login(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(e -> callback.onError(mapError(e)));
    }

    public void logout() {
        auth.signOut();
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    private void saveProfile(FirebaseUser user, String nom, String email, AuthCallback callback) {
        UserProfile profile = new UserProfile();
        profile.setNom(nom);
        profile.setEmail(email);
        profile.setDateCreation(System.currentTimeMillis());
        profile.setBudgetMensuel(0);

        firestore.collection(Constants.COLLECTION_USERS)
                .document(user.getUid())
                .set(profile)
                .addOnSuccessListener(ignored -> {
                    UserProfileChangeRequest request =
                            new UserProfileChangeRequest.Builder().setDisplayName(nom).build();
                    user.updateProfile(request).addOnCompleteListener(task -> callback.onSuccess(user));
                })
                .addOnFailureListener(e -> callback.onError(mapError(e)));
    }

    private String mapError(Exception error) {
        if (error instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) error).getErrorCode();
            switch (code) {
                case "ERROR_INVALID_EMAIL":
                    return "Adresse e-mail invalide.";
                case "ERROR_WEAK_PASSWORD":
                    return "Mot de passe trop faible (6 caractères minimum).";
                case "ERROR_EMAIL_ALREADY_IN_USE":
                    return "Cette adresse e-mail est déjà utilisée.";
                case "ERROR_WRONG_PASSWORD":
                    return "Mot de passe incorrect.";
                case "ERROR_USER_NOT_FOUND":
                    return "Aucun compte trouvé pour cette adresse e-mail.";
                case "ERROR_USER_DISABLED":
                    return "Ce compte est désactivé.";
                case "ERROR_TOO_MANY_REQUESTS":
                    return "Trop de tentatives. Réessayez plus tard.";
                case "ERROR_NETWORK_REQUEST_FAILED":
                    return "Pas de connexion réseau. Vérifiez votre connexion.";
                default:
                    return "Erreur de connexion. Réessayez.";
            }
        }
        return "Impossible d'enregistrer les données. Réessayez.";
    }
}
