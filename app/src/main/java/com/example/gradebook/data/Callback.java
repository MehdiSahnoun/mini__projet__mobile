package com.example.gradebook.data;

/**
 * Listener appelé quand Firebase a répondu.
 * Les réponses arrivent plus tard : on ne peut donc pas les retourner directement.
 */
public interface Callback<T> {

    void onSuccess(T resultat);

    /** @param message texte de l'erreur, éventuellement null */
    void onError(String message);
}
