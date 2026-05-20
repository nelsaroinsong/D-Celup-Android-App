package com.example.dcelup;

import android.graphics.Color;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

public final class TitleStyleHelper {
    private TitleStyleHelper() {
    }

    public static void setTitleWithRedWord(TextView textView, String fullText, String redWord) {
        if (textView == null || fullText == null || redWord == null) {
            return;
        }

        SpannableString styled = new SpannableString(fullText);
        int start = fullText.indexOf(redWord);
        if (start >= 0) {
            styled.setSpan(
                new ForegroundColorSpan(Color.parseColor("#D9102A")),
                start,
                start + redWord.length(),
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }
        textView.setText(styled);
    }
}
