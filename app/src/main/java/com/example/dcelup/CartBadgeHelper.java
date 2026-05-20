package com.example.dcelup;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public final class CartBadgeHelper {
    private CartBadgeHelper() {
    }

    public static void bind(Activity activity, int badgeViewId) {
        if (activity == null) {
            return;
        }
        TextView badge = activity.findViewById(badgeViewId);
        if (badge == null) {
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            badge.setVisibility(View.GONE);
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("cart")
                .get()
                .addOnSuccessListener(snapshot -> {
                    int count = snapshot == null ? 0 : snapshot.size();
                    if (count <= 0) {
                        badge.setVisibility(View.GONE);
                        return;
                    }
                    badge.setVisibility(View.VISIBLE);
                    badge.setText(String.valueOf(count));
                })
                .addOnFailureListener(e -> badge.setVisibility(View.GONE));
    }
}
