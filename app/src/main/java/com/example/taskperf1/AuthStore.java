package com.example.taskperf1;

import android.content.Context;
import android.content.SharedPreferences;

public class AuthStore {

    private static final String PREFS_NAME = "auth_prefs";

    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "admin123";

    private static final String KEY_CURRENT_USER = "current_logged_in_user";

    private static String keyPass(String username) {
        return "pass_" + username;
    }

    private static String keyFname(String username) {
        return "fname_" + username;
    }

    private static String keyLname(String username) {
        return "lname_" + username;
    }

    private static String keyRole(String username) {
        return "role_" + username;
    }

    public static void setCurrentUser(Context context, String username) {
        if (username == null) {
            username = "";
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_CURRENT_USER, username.trim()).apply();
    }

    public static String getCurrentUser(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_CURRENT_USER, "User");
    }

    public static void clearCurrentUser(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().remove(KEY_CURRENT_USER).apply();
    }

    public static boolean isAdminUsername(String username) {
        return username != null && username.trim().equalsIgnoreCase(ADMIN_USERNAME);
    }

    public static boolean isAdmin(Context context, String username) {
        if (isAdminUsername(username)) {
            return true;
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String role = sp.getString(keyRole(username), "Citizen");

        return "Admin".equalsIgnoreCase(role);
    }

    public static boolean register(Context context,
                                   String firstName,
                                   String lastName,
                                   String username,
                                   String password) {

        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        username = username.trim();

        if (isAdminUsername(username)) {
            return false;
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        if (sp.contains(keyPass(username))) {
            return false;
        }

        sp.edit()
                .putString(keyFname(username), firstName)
                .putString(keyLname(username), lastName)
                .putString(keyPass(username), password)
                .putString(keyRole(username), "Citizen")
                .apply();

        return true;
    }

    public static boolean isValidLogin(Context context, String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        username = username.trim();

        if (isAdminUsername(username)) {
            return ADMIN_PASSWORD.equals(password);
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        if (!sp.contains(keyPass(username))) {
            return false;
        }

        String savedPass = sp.getString(keyPass(username), "");
        return savedPass.equals(password);
    }

    public static boolean usernameExists(Context context, String username) {
        if (username == null) {
            return false;
        }

        username = username.trim();

        if (isAdminUsername(username)) {
            return true;
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.contains(keyPass(username));
    }

    public static String getPassword(Context context, String username) {
        if (isAdminUsername(username)) {
            return ADMIN_PASSWORD;
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(keyPass(username), "");
    }

    public static String getFullName(Context context, String username) {
        if (isAdminUsername(username)) {
            return "System Administrator";
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String f = sp.getString(keyFname(username), "");
        String l = sp.getString(keyLname(username), "");
        return (f + " " + l).trim();
    }

    public static String getFirstName(Context context, String username) {
        if (isAdminUsername(username)) {
            return "System";
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(keyFname(username), "");
    }

    public static String getLastName(Context context, String username) {
        if (isAdminUsername(username)) {
            return "Administrator";
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(keyLname(username), "");
    }

    public static String getAccountType(Context context, String username) {
        if (isAdmin(context, username)) {
            return "Admin";
        }

        return "Citizen";
    }

    public static boolean updateProfile(Context context,
                                        String username,
                                        String firstName,
                                        String lastName,
                                        String newPasswordOrEmpty) {

        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        username = username.trim();

        if (isAdminUsername(username)) {
            return false;
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        if (!sp.contains(keyPass(username))) {
            return false;
        }

        SharedPreferences.Editor editor = sp.edit()
                .putString(keyFname(username), firstName)
                .putString(keyLname(username), lastName);

        if (newPasswordOrEmpty != null && !newPasswordOrEmpty.trim().isEmpty()) {
            editor.putString(keyPass(username), newPasswordOrEmpty);
        }

        editor.apply();
        return true;
    }

    public static boolean updateAccount(Context context,
                                        String oldUsername,
                                        String newUsername,
                                        String firstName,
                                        String lastName,
                                        String newPasswordOrEmpty) {

        if (oldUsername == null || oldUsername.trim().isEmpty()) {
            return false;
        }

        if (newUsername == null || newUsername.trim().isEmpty()) {
            return false;
        }

        oldUsername = oldUsername.trim();
        newUsername = newUsername.trim();

        if (isAdminUsername(oldUsername)) {
            return false;
        }

        if (isAdminUsername(newUsername)) {
            return false;
        }

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        if (!sp.contains(keyPass(oldUsername))) {
            return false;
        }

        if (!oldUsername.equals(newUsername) && sp.contains(keyPass(newUsername))) {
            return false;
        }

        String passwordToSave = newPasswordOrEmpty;
        if (passwordToSave == null || passwordToSave.trim().isEmpty()) {
            passwordToSave = sp.getString(keyPass(oldUsername), "");
        }

        String roleToSave = sp.getString(keyRole(oldUsername), "Citizen");

        SharedPreferences.Editor editor = sp.edit();

        editor.remove(keyFname(oldUsername));
        editor.remove(keyLname(oldUsername));
        editor.remove(keyPass(oldUsername));
        editor.remove(keyRole(oldUsername));

        editor.putString(keyFname(newUsername), firstName);
        editor.putString(keyLname(newUsername), lastName);
        editor.putString(keyPass(newUsername), passwordToSave);
        editor.putString(keyRole(newUsername), roleToSave);

        editor.apply();
        return true;
    }
}