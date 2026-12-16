package com.um.earthguardianum.core.services;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseService {

    private static FirebaseService instance;
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public interface OnCompleteCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    private FirebaseService() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseService getInstance() {
        if (instance == null) {
            instance = new FirebaseService();
        }
        return instance;
    }

    public FirebaseAuth getAuth() {
        return auth;
    }

    public FirebaseFirestore getDb() {
        return db;
    }

    public String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public CollectionReference getUsersCollection() {
        return db.collection("users");
    }

    public DocumentReference getUserRef(String uid) {
        return db.collection("users").document(uid);
    }

    public CollectionReference getActivityLogsCollection() {
        return db.collection("activity_logs");
    }
}