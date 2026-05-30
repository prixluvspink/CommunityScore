package com.example.taskperf1;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;

public class AccessibilityHelper {

    private static final String PREFS = "accessibility_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_LANGUAGE = "language";

    private static final int DARK_BG = Color.rgb(8, 20, 13);
    private static final int DARK_CARD = Color.rgb(18, 55, 32);
    private static final int DARK_PANEL = Color.rgb(23, 72, 42);
    private static final int DARK_INPUT = Color.rgb(240, 250, 244);

    private static final int TEXT_WHITE = Color.rgb(255, 255, 255);
    private static final int TEXT_SOFT = Color.rgb(220, 238, 225);
    private static final int TEXT_DARK = Color.rgb(28, 43, 34);
    private static final int GREEN_DARK = Color.rgb(23, 78, 43);

    public static void setDarkModeEnabled(Context context, boolean enabled) {
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public static boolean isDarkModeEnabled(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_DARK_MODE, false);
    }

    public static void setLanguage(Context context, String language) {
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_LANGUAGE, language).apply();
    }

    public static String getLanguage(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_LANGUAGE, "English");
    }

    public static boolean isFilipino(Context context) {
        return "Filipino".equalsIgnoreCase(getLanguage(context));
    }

    public static void applyTheme(Context context, View root) {
        if (root == null) {
            return;
        }

        if (isDarkModeEnabled(context)) {
            applyDarkTheme(root);
        } else {
            applyLightTheme(root);
        }
    }

    private static void applyDarkTheme(View view) {
        if (view == null) {
            return;
        }

        if (view instanceof NestedScrollView) {
            view.setBackgroundColor(DARK_BG);
        }

        if (view instanceof ScrollView) {
            view.setBackgroundColor(DARK_BG);
        }

        if (view instanceof CardView) {
            CardView card = (CardView) view;
            card.setCardBackgroundColor(DARK_CARD);
        }

        if (view instanceof EditText) {
            EditText editText = (EditText) view;
            editText.setTextColor(TEXT_DARK);
            editText.setHintTextColor(Color.rgb(95, 112, 101));
            return;
        }

        if (view instanceof Spinner) {
            return;
        }

        if (view instanceof RadioButton) {
            RadioButton radioButton = (RadioButton) view;
            radioButton.setTextColor(TEXT_WHITE);
            return;
        }

        if (view instanceof Button) {
            Button button = (Button) view;

            String text = button.getText() == null
                    ? ""
                    : button.getText().toString().toLowerCase();

            if (text.contains("upload")
                    || text.contains("view")
                    || text.contains("back")
                    || text.contains("clear")
                    || text.contains("not yet")
                    || text.contains("under review")
                    || text.contains("in progress")
                    || text.contains("rejected")
                    || text.contains("open service")) {

                button.setTextColor(GREEN_DARK);

            } else {
                button.setTextColor(TEXT_WHITE);
            }

            return;
        }

        if (view instanceof TextView) {
            TextView textView = (TextView) view;

            String text = textView.getText() == null
                    ? ""
                    : textView.getText().toString().toLowerCase();

            if (text.contains("@")
                    || text.contains("help improve")
                    || text.contains("1 =")
                    || text.contains("report")
                    || text.contains("date")
                    || text.contains("rating")
                    || text.contains("poll answer")
                    || text.contains("status")
                    || text.contains("priority")
                    || text.contains("sentiment")
                    || text.contains("language:")
                    || text.contains("dark mode:")
                    || text.contains("account type:")
                    || text.contains("total")) {

                textView.setTextColor(TEXT_SOFT);

            } else {
                textView.setTextColor(TEXT_WHITE);
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                applyDarkTheme(group.getChildAt(i));
            }
        }
    }

    private static void applyLightTheme(View view) {
        /*
         * Light mode is already handled by your XML design.
         * We do not force colors here so the green-white layout stays clean.
         */
    }
}