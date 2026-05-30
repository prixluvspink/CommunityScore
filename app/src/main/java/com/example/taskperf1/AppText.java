package com.example.taskperf1;

import android.content.Context;

public class AppText {

    public static boolean fil(Context context) {
        return AccessibilityHelper.isFilipino(context);
    }

    public static String chooseService(Context c) {
        return fil(c) ? "Pumili ng Local Government Service" : "Choose a Local Government Service";
    }

    public static String otherService(Context c) {
        return fil(c) ? "Kung Others, anong serbisyo ito?" : "If Others, what kind of local government service is it?";
    }

    public static String otherHint(Context c) {
        return fil(c) ? "I-type ang pangalan ng serbisyo..." : "Type the service name here...";
    }

    public static String rateService(Context c) {
        return fil(c) ? "I-rate ang serbisyo (1–5)" : "Rate the service (1–5)";
    }

    public static String rateHelp(Context c) {
        return fil(c) ? "1 = mahina, 5 = mahusay" : "1 = poor, 5 = excellent";
    }

    public static String feedbackLabel(Context c) {
        return fil(c) ? "Feedback / Suhestiyon" : "Feedback / Suggestions";
    }

    public static String feedbackHint(Context c) {
        return fil(c) ? "I-type ang iyong feedback dito..." : "Type your feedback here...";
    }

    public static String uploadImage(Context c) {
        return fil(c) ? "Mag-upload ng Larawan" : "Upload Image";
    }

    public static String submit(Context c) {
        return fil(c) ? "Ipasa" : "Submit";
    }

    public static String viewTotals(Context c) {
        return fil(c) ? "Tingnan ang Service Totals" : "View Service Totals";
    }

    public static String profile(Context c) {
        return fil(c) ? "👤 Profile" : "👤 Profile";
    }

    public static String language(Context c) {
        return fil(c) ? "🌐 Wika" : "🌐 Language";
    }

    public static String personalInfo(Context c) {
        return fil(c) ? "🔐 Personal Info" : "🔐 Personal Info";
    }

    public static String logout(Context c) {
        return fil(c) ? "🚪 Logout" : "🚪 Logout";
    }

    public static String darkMode(Context c) {
        return fil(c) ? "🌙 Dark Mode" : "🌙 Dark Mode";
    }

    public static String lightMode(Context c) {
        return fil(c) ? "☀ Light Mode" : "☀ Light Mode";
    }

    public static String selectRating(Context c) {
        return fil(c) ? "Pumili muna ng rating (1–5)." : "Please select a rating (1–5).";
    }

    public static String typeFeedback(Context c) {
        return fil(c) ? "Mag-type muna ng feedback." : "Please type your feedback";
    }

    public static String typeServiceName(Context c) {
        return fil(c) ? "I-type ang pangalan ng serbisyo." : "Please type the service name";
    }

    public static String answerPoll(Context c) {
        return fil(c) ? "Sagutin muna ang poll." : "Please answer the poll.";
    }

    public static String submitted(Context c) {
        return fil(c) ? "Na-submit!" : "Submitted!";
    }

    public static String noImage(Context c) {
        return fil(c) ? "Walang larawan na naka-attach" : "No image attached";
    }

    public static String imageAttached(Context c) {
        return fil(c) ? "May larawan na naka-attach ✅" : "Image attached ✅";
    }

    public static String service(Context c) {
        return fil(c) ? "Serbisyo" : "Service";
    }

    public static String rating(Context c) {
        return fil(c) ? "Rating" : "Rating";
    }

    public static String poll(Context c) {
        return fil(c) ? "Poll" : "Poll";
    }

    public static String feedback(Context c) {
        return fil(c) ? "Feedback" : "Feedback";
    }
}