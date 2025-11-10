package com.example.lab6_20210779.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirestoreRefs {
    public static String uid() { return FirebaseAuth.getInstance().getCurrentUser().getUid(); }
    public static CollectionReference vehicles() {
        return FirebaseFirestore.getInstance().collection("users").document(uid()).collection("vehicles");
    }
    public static CollectionReference records() {
        return FirebaseFirestore.getInstance().collection("users").document(uid()).collection("fuelRecords");
    }
}
