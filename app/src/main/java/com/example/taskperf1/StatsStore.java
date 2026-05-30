package com.example.taskperf1;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StatsStore {

    private static final String PREFS = "cs_stats";
    private static final String KEY_JSON = "stats_json";

    public static final String STATUS_SUBMITTED = "Submitted";
    public static final String STATUS_UNDER_REVIEW = "Under Review";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_RESOLVED = "Resolved";
    public static final String STATUS_REJECTED = "Rejected";

    public static final String PRIORITY_LOW = "Low Priority";
    public static final String PRIORITY_MEDIUM = "Medium Priority";
    public static final String PRIORITY_HIGH = "High Priority";

    public static final String SENTIMENT_POSITIVE = "Positive";
    public static final String SENTIMENT_NEUTRAL = "Neutral";
    public static final String SENTIMENT_NEGATIVE = "Negative";
    public static final String SENTIMENT_URGENT = "Urgent";

    private static JSONObject getRoot(Context ctx) throws JSONException {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_JSON, "");

        if (raw == null || raw.trim().isEmpty()) {
            JSONObject root = new JSONObject();
            root.put("services", new JSONObject());
            root.put("others", new JSONObject());
            return root;
        }

        JSONObject root = new JSONObject(raw);

        if (!root.has("services")) {
            root.put("services", new JSONObject());
        }

        if (!root.has("others")) {
            root.put("others", new JSONObject());
        }

        return root;
    }

    private static void saveRoot(Context ctx, JSONObject root) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_JSON, root.toString()).apply();
    }

    private static String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy h:mm a", Locale.getDefault());
        return sdf.format(new Date());
    }

    private static void addToBucket(JSONObject bucket,
                                    String name,
                                    String username,
                                    int rating,
                                    String pollAnswer,
                                    String feedback,
                                    String imageBase64) throws JSONException {

        JSONObject item;

        if (bucket.has(name)) {
            item = bucket.getJSONObject(name);
        } else {
            item = new JSONObject();
            item.put("count", 0);
            item.put("sum", 0);
            item.put("entries", new JSONArray());
            bucket.put(name, item);
        }

        if (!item.has("entries")) {
            item.put("entries", new JSONArray());
        }

        int count = item.optInt("count", 0);
        int sum = item.optInt("sum", 0);

        item.put("count", count + 1);
        item.put("sum", sum + rating);

        JSONArray entries = item.getJSONArray("entries");

        JSONObject entry = new JSONObject();

        entry.put("feedback", feedback == null ? "" : feedback);
        entry.put("image", imageBase64 == null ? "" : imageBase64);
        entry.put("experiencedCount", 0);
        entry.put("fixedCount", 0);
        entry.put("notFixedCount", 0);

        entry.put("username", username == null ? "Unknown User" : username);
        entry.put("rating", rating);
        entry.put("pollAnswer", pollAnswer == null ? "N/A" : pollAnswer);
        entry.put("submittedAt", getCurrentDateTime());
        entry.put("status", STATUS_SUBMITTED);

        entry.put("sentiment", getSentimentLabel(feedback));
        entry.put("priority", getPriorityLevel(entry));

        entries.put(entry);
    }

    public static void addSubmission(Context ctx,
                                     String username,
                                     String service,
                                     int rating,
                                     String pollAnswer,
                                     String feedback,
                                     String otherServiceNameOrEmpty,
                                     String imageBase64) {

        try {
            JSONObject root = getRoot(ctx);

            JSONObject services = root.getJSONObject("services");
            JSONObject others = root.getJSONObject("others");

            if ("Others".equals(service)) {
                String typed = otherServiceNameOrEmpty == null ? "" : otherServiceNameOrEmpty.trim();

                if (typed.isEmpty()) {
                    typed = "Unknown Service";
                }

                addToBucket(others, typed, username, rating, pollAnswer, feedback, imageBase64);

            } else {
                addToBucket(services, service, username, rating, pollAnswer, feedback, imageBase64);
            }

            saveRoot(ctx, root);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addSubmission(Context ctx,
                                     String service,
                                     int rating,
                                     String feedback,
                                     String otherServiceNameOrEmpty,
                                     String imageBase64) {

        addSubmission(
                ctx,
                "Unknown User",
                service,
                rating,
                "N/A",
                feedback,
                otherServiceNameOrEmpty,
                imageBase64
        );
    }

    public static JSONObject readAll(Context ctx) {
        try {
            return getRoot(ctx);
        } catch (Exception e) {
            try {
                JSONObject root = new JSONObject();
                root.put("services", new JSONObject());
                root.put("others", new JSONObject());
                return root;
            } catch (JSONException ex) {
                return new JSONObject();
            }
        }
    }

    public static boolean updateReportStatus(Context ctx,
                                             String bucketType,
                                             String serviceName,
                                             int entryIndex,
                                             String newStatus) {
        try {
            JSONObject root = getRoot(ctx);
            JSONObject entry = getEntryFromRoot(root, bucketType, serviceName, entryIndex);

            if (entry == null) {
                return false;
            }

            if (!isValidStatus(newStatus)) {
                return false;
            }

            entry.put("status", newStatus);
            entry.put("statusUpdatedAt", getCurrentDateTime());

            saveRoot(ctx, root);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteReport(Context ctx,
                                       String bucketType,
                                       String serviceName,
                                       int entryIndex) {
        try {
            JSONObject root = getRoot(ctx);
            JSONObject bucket = root.optJSONObject(bucketType);

            if (bucket == null) {
                return false;
            }

            JSONObject item = bucket.optJSONObject(serviceName);

            if (item == null) {
                return false;
            }

            JSONArray entries = item.optJSONArray("entries");

            if (entries == null || entryIndex < 0 || entryIndex >= entries.length()) {
                return false;
            }

            JSONObject entryToDelete = entries.optJSONObject(entryIndex);
            int ratingToRemove = 0;

            if (entryToDelete != null) {
                ratingToRemove = entryToDelete.optInt("rating", 0);
            }

            JSONArray newEntries = new JSONArray();

            for (int i = 0; i < entries.length(); i++) {
                if (i != entryIndex) {
                    newEntries.put(entries.get(i));
                }
            }

            item.put("entries", newEntries);

            int oldCount = item.optInt("count", entries.length());
            int oldSum = item.optInt("sum", 0);

            int newCount = Math.max(0, oldCount - 1);
            int newSum = Math.max(0, oldSum - ratingToRemove);

            item.put("count", newCount);
            item.put("sum", newSum);

            if (newCount == 0 && newEntries.length() == 0) {
                bucket.remove(serviceName);
            }

            saveRoot(ctx, root);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static boolean isValidStatus(String status) {
        return STATUS_SUBMITTED.equals(status)
                || STATUS_UNDER_REVIEW.equals(status)
                || STATUS_IN_PROGRESS.equals(status)
                || STATUS_RESOLVED.equals(status)
                || STATUS_REJECTED.equals(status);
    }

    public static String getSentimentLabel(String feedback) {
        if (feedback == null) {
            return SENTIMENT_NEUTRAL;
        }

        String text = feedback.toLowerCase(Locale.ROOT);

        if (containsAny(text,
                "urgent", "emergency", "danger", "dangerous", "unsafe",
                "accident", "fire", "flood", "crime", "threat", "injured",
                "injury", "hazard", "hazardous")) {
            return SENTIMENT_URGENT;
        }

        if (containsAny(text,
                "broken", "late", "dirty", "slow", "bad", "poor",
                "delay", "delayed", "problem", "issue", "complaint",
                "not working", "unavailable", "smelly", "trash", "garbage",
                "madilim", "mabagal", "marumi", "sira", "hindi", "reklamo")) {
            return SENTIMENT_NEGATIVE;
        }

        if (containsAny(text,
                "good", "great", "excellent", "fast", "clean", "helpful",
                "satisfied", "thank", "thanks", "okay", "maayos",
                "mabilis", "malinis", "maganda", "salamat", "nasiyahan")) {
            return SENTIMENT_POSITIVE;
        }

        return SENTIMENT_NEUTRAL;
    }

    private static boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    public static String getPriorityLevel(JSONObject entry) {
        if (entry == null) {
            return PRIORITY_LOW;
        }

        int rating = entry.optInt("rating", 3);
        int experiencedCount = entry.optInt("experiencedCount", 0);
        int notFixedCount = entry.optInt("notFixedCount", 0);
        String image = entry.optString("image", "");
        String feedback = entry.optString("feedback", "");
        String sentiment = getSentimentLabel(feedback);

        int score = 0;

        if (rating <= 2) {
            score += 3;
        } else if (rating == 3) {
            score += 1;
        }

        if (experiencedCount >= 5) {
            score += 3;
        } else if (experiencedCount >= 2) {
            score += 2;
        } else if (experiencedCount == 1) {
            score += 1;
        }

        if (notFixedCount >= 3) {
            score += 3;
        } else if (notFixedCount >= 1) {
            score += 2;
        }

        if (image != null && !image.trim().isEmpty()) {
            score += 1;
        }

        if (SENTIMENT_URGENT.equals(sentiment)) {
            score += 4;
        } else if (SENTIMENT_NEGATIVE.equals(sentiment)) {
            score += 2;
        }

        if (score >= 6) {
            return PRIORITY_HIGH;
        } else if (score >= 3) {
            return PRIORITY_MEDIUM;
        } else {
            return PRIORITY_LOW;
        }
    }

    public static int getExperiencedCount(Context ctx,
                                          String bucketType,
                                          String serviceName,
                                          int entryIndex) {
        try {
            JSONObject entry = getEntry(ctx, bucketType, serviceName, entryIndex);

            if (entry == null) {
                return 0;
            }

            return entry.optInt("experiencedCount", 0);

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static int addExperiencedCount(Context ctx,
                                          String bucketType,
                                          String serviceName,
                                          int entryIndex) {
        try {
            JSONObject root = getRoot(ctx);
            JSONObject entry = getEntryFromRoot(root, bucketType, serviceName, entryIndex);

            if (entry == null) {
                return 0;
            }

            int current = entry.optInt("experiencedCount", 0);
            int updated = current + 1;

            entry.put("experiencedCount", updated);
            entry.put("priority", getPriorityLevel(entry));

            saveRoot(ctx, root);

            return updated;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static int[] getResolutionCounts(Context ctx,
                                            String bucketType,
                                            String serviceName,
                                            int entryIndex) {
        try {
            JSONObject entry = getEntry(ctx, bucketType, serviceName, entryIndex);

            if (entry == null) {
                return new int[]{0, 0};
            }

            int fixed = entry.optInt("fixedCount", 0);
            int notFixed = entry.optInt("notFixedCount", 0);

            return new int[]{fixed, notFixed};

        } catch (Exception e) {
            e.printStackTrace();
            return new int[]{0, 0};
        }
    }

    public static int[] addResolutionVote(Context ctx,
                                          String bucketType,
                                          String serviceName,
                                          int entryIndex,
                                          boolean isFixedVote) {
        try {
            JSONObject root = getRoot(ctx);
            JSONObject entry = getEntryFromRoot(root, bucketType, serviceName, entryIndex);

            if (entry == null) {
                return new int[]{0, 0};
            }

            int fixed = entry.optInt("fixedCount", 0);
            int notFixed = entry.optInt("notFixedCount", 0);

            if (isFixedVote) {
                fixed++;
                entry.put("fixedCount", fixed);
            } else {
                notFixed++;
                entry.put("notFixedCount", notFixed);
            }

            entry.put("priority", getPriorityLevel(entry));

            saveRoot(ctx, root);

            return new int[]{fixed, notFixed};

        } catch (Exception e) {
            e.printStackTrace();
            return new int[]{0, 0};
        }
    }

    public static String getReportUsername(Context ctx,
                                           String bucketType,
                                           String serviceName,
                                           int entryIndex) {
        JSONObject entry = getEntry(ctx, bucketType, serviceName, entryIndex);

        if (entry == null) {
            return "Unknown User";
        }

        return entry.optString("username", "Unknown User");
    }

    public static String getReportSubmittedAt(Context ctx,
                                              String bucketType,
                                              String serviceName,
                                              int entryIndex) {
        JSONObject entry = getEntry(ctx, bucketType, serviceName, entryIndex);

        if (entry == null) {
            return "No date";
        }

        return entry.optString("submittedAt", "No date");
    }

    public static String getReportPollAnswer(Context ctx,
                                             String bucketType,
                                             String serviceName,
                                             int entryIndex) {
        JSONObject entry = getEntry(ctx, bucketType, serviceName, entryIndex);

        if (entry == null) {
            return "N/A";
        }

        return entry.optString("pollAnswer", "N/A");
    }

    public static String getReportStatus(Context ctx,
                                         String bucketType,
                                         String serviceName,
                                         int entryIndex) {
        JSONObject entry = getEntry(ctx, bucketType, serviceName, entryIndex);

        if (entry == null) {
            return STATUS_SUBMITTED;
        }

        return entry.optString("status", STATUS_SUBMITTED);
    }

    public static String getReportPriority(Context ctx,
                                           String bucketType,
                                           String serviceName,
                                           int entryIndex) {
        JSONObject entry = getEntry(ctx, bucketType, serviceName, entryIndex);

        if (entry == null) {
            return PRIORITY_LOW;
        }

        return getPriorityLevel(entry);
    }

    public static String getReportSentiment(Context ctx,
                                            String bucketType,
                                            String serviceName,
                                            int entryIndex) {
        JSONObject entry = getEntry(ctx, bucketType, serviceName, entryIndex);

        if (entry == null) {
            return SENTIMENT_NEUTRAL;
        }

        return getSentimentLabel(entry.optString("feedback", ""));
    }

    private static JSONObject getEntry(Context ctx,
                                       String bucketType,
                                       String serviceName,
                                       int entryIndex) {
        try {
            JSONObject root = getRoot(ctx);
            return getEntryFromRoot(root, bucketType, serviceName, entryIndex);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static JSONObject getEntryFromRoot(JSONObject root,
                                               String bucketType,
                                               String serviceName,
                                               int entryIndex) {
        try {
            JSONObject bucket = root.optJSONObject(bucketType);

            if (bucket == null) {
                return null;
            }

            JSONObject item = bucket.optJSONObject(serviceName);

            if (item == null) {
                return null;
            }

            JSONArray entries = item.optJSONArray("entries");

            if (entries == null) {
                return null;
            }

            return entries.optJSONObject(entryIndex);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}