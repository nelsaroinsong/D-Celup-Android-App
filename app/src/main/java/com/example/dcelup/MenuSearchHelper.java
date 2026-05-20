package com.example.dcelup;

import android.app.Activity;
import android.content.Intent;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

public final class MenuSearchHelper {
    public static final String EXTRA_SEARCH_QUERY = "extra_search_query";

    private MenuSearchHelper() {
    }

    public static void bindSubmitToMenuSemua(Activity activity, int editTextId) {
        EditText searchField = activity.findViewById(editTextId);
        if (searchField == null) {
            return;
        }

        TextView.OnEditorActionListener listener = (v, actionId, event) -> {
            boolean isSearchAction = actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_DONE;
            boolean isEnterKey = event != null
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER;

            if (!isSearchAction && !isEnterKey) {
                return false;
            }

            String query = searchField.getText() == null
                    ? ""
                    : searchField.getText().toString().trim();

            Intent intent = new Intent(activity, MenuSemuaActivity.class);
            intent.putExtra(EXTRA_SEARCH_QUERY, query);
            activity.startActivity(intent);
            return true;
        };

        searchField.setOnEditorActionListener(listener);
    }
}
