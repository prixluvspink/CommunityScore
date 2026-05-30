package com.example.taskperf1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ServiceDetailsActivity extends AppCompatActivity {

    private TextView tvHeaderTitle;
    private TextView tvHeaderMeta;
    private LinearLayout containerAll;

    private static final String EXPERIENCE_PREFS = "experience_clicks";
    private static final String RESOLUTION_PREFS = "resolution_clicks";

    private String currentUsername = "User";
    private boolean isAdmin = false;

    private String currentBucketType = "services";
    private String currentServiceName = "";

    private static class Entry {
        String feedback;
        String imageBase64;
        String username;
        String pollAnswer;
        String submittedAt;
        String status;
        String priority;
        String sentiment;

        int entryIndex;
        int experiencedCount;
        int fixedCount;
        int notFixedCount;

        boolean fromOldFormat;

        Entry(String feedback,
              String imageBase64,
              String username,
              String pollAnswer,
              String submittedAt,
              String status,
              String priority,
              String sentiment,
              int entryIndex,
              int experiencedCount,
              int fixedCount,
              int notFixedCount,
              boolean fromOldFormat) {

            this.feedback = feedback == null ? "" : feedback;
            this.imageBase64 = imageBase64 == null ? "" : imageBase64;
            this.username = username == null ? "Unknown User" : username;
            this.pollAnswer = pollAnswer == null ? "N/A" : pollAnswer;
            this.submittedAt = submittedAt == null ? "No date" : submittedAt;
            this.status = status == null ? StatsStore.STATUS_SUBMITTED : status;
            this.priority = priority == null ? StatsStore.PRIORITY_LOW : priority;
            this.sentiment = sentiment == null ? StatsStore.SENTIMENT_NEUTRAL : sentiment;

            this.entryIndex = entryIndex;
            this.experiencedCount = experiencedCount;
            this.fixedCount = fixedCount;
            this.notFixedCount = notFixedCount;
            this.fromOldFormat = fromOldFormat;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_details);

        currentUsername = getIntent().getStringExtra(MainActivity.EXTRA_MESSAGE);

        if (currentUsername == null || currentUsername.trim().isEmpty()) {
            currentUsername = AuthStore.getCurrentUser(this);
        }

        if (currentUsername == null || currentUsername.trim().isEmpty()) {
            currentUsername = "User";
        }

        isAdmin = AuthStore.isAdmin(this, currentUsername);

        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvHeaderMeta = findViewById(R.id.tvHeaderMeta);
        containerAll = findViewById(R.id.containerAll);

        currentBucketType = getIntent().getStringExtra("bucketType");
        currentServiceName = getIntent().getStringExtra("serviceName");

        if (currentBucketType == null) {
            currentBucketType = "services";
        }

        if (currentServiceName == null) {
            currentServiceName = "";
        }

        loadDetails(currentBucketType, currentServiceName);

        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }

    private void loadDetails(String bucketType, String serviceName) {
        containerAll.removeAllViews();

        JSONObject root = StatsStore.readAll(this);
        JSONObject bucket = root.optJSONObject(bucketType);
        JSONObject item = bucket == null ? null : bucket.optJSONObject(serviceName);

        tvHeaderTitle.setText(isAdmin ? "Manage: " + serviceName : serviceName);

        if (item == null) {
            tvHeaderMeta.setText("No data yet");
            addEmpty("No feedback yet.");
            return;
        }

        int count = item.optInt("count", 0);
        int sum = item.optInt("sum", 0);
        double avg = count == 0 ? 0 : sum * 1.0 / count;

        tvHeaderMeta.setText("Total ratings: " + count + "   |   Average: " + String.format("%.2f", avg));

        List<Entry> all = collectAllEntries(item);

        if (all.size() == 0) {
            addEmpty("No feedback yet.");
            return;
        }

        for (Entry e : all) {
            LinearLayout feedbackBox = new LinearLayout(this);
            feedbackBox.setOrientation(LinearLayout.VERTICAL);
            feedbackBox.setPadding(dpToPx(4), dpToPx(10), dpToPx(4), dpToPx(14));

            TextView reportInfo = new TextView(this);
            setReportInfoText(reportInfo, e);
            reportInfo.setTextSize(13);
            reportInfo.setTextColor(getResources().getColor(R.color.text_dark));
            reportInfo.setBackgroundResource(R.drawable.filter_panel_bg);
            reportInfo.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            feedbackBox.addView(reportInfo);

            if (!e.feedback.trim().isEmpty()) {
                TextView fbLabel = new TextView(this);
                fbLabel.setText("Feedback");
                fbLabel.setTextSize(14);
                fbLabel.setTextColor(getResources().getColor(R.color.green_dark));
                fbLabel.setTypeface(null, android.graphics.Typeface.BOLD);
                fbLabel.setPadding(0, dpToPx(14), 0, dpToPx(4));
                feedbackBox.addView(fbLabel);

                TextView fb = new TextView(this);
                fb.setText("• " + e.feedback.trim());
                fb.setTextSize(14);
                fb.setTextColor(getResources().getColor(R.color.text_dark));
                fb.setPadding(0, dpToPx(4), 0, dpToPx(8));
                feedbackBox.addView(fb);
            }

            if (!e.imageBase64.trim().isEmpty()) {
                ImageView img = createMediumImageFromBase64(e.imageBase64);

                if (img != null) {
                    feedbackBox.addView(img);
                }
            }

            if (isAdmin) {
                addAdminControls(feedbackBox, bucketType, serviceName, e, reportInfo);
            } else {
                addCitizenControls(feedbackBox, bucketType, serviceName, e, reportInfo);
            }

            View line = new View(this);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(1)
            );
            lineLp.setMargins(0, dpToPx(16), 0, dpToPx(10));
            line.setLayoutParams(lineLp);
            line.setBackgroundColor(0xFFD8EBDD);

            feedbackBox.addView(line);
            containerAll.addView(feedbackBox);
        }
    }

    private void setReportInfoText(TextView reportInfo, Entry e) {
        reportInfo.setText(
                "Submitted by: @" + e.username + "\n" +
                        "Date Submitted: " + e.submittedAt + "\n" +
                        "Poll Answer: " + e.pollAnswer + "\n" +
                        "Status: " + e.status + "\n" +
                        "Priority: " + e.priority + "\n" +
                        "Sentiment: " + e.sentiment
        );
    }

    private void refreshPriorityAndSentiment(Entry e) {
        JSONObject temp = new JSONObject();

        try {
            temp.put("rating", 3);
            temp.put("feedback", e.feedback);
            temp.put("image", e.imageBase64);
            temp.put("experiencedCount", e.experiencedCount);
            temp.put("fixedCount", e.fixedCount);
            temp.put("notFixedCount", e.notFixedCount);

            e.priority = StatsStore.getPriorityLevel(temp);
            e.sentiment = StatsStore.getSentimentLabel(e.feedback);

        } catch (Exception ex) {
            e.priority = StatsStore.PRIORITY_LOW;
            e.sentiment = StatsStore.SENTIMENT_NEUTRAL;
        }
    }

    private void addAdminControls(LinearLayout feedbackBox,
                                  String bucketType,
                                  String serviceName,
                                  Entry e,
                                  TextView reportInfo) {

        TextView adminLabel = new TextView(this);
        adminLabel.setText("Admin Status Update");
        adminLabel.setTextSize(14);
        adminLabel.setTextColor(getResources().getColor(R.color.green_dark));
        adminLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        adminLabel.setPadding(0, dpToPx(16), 0, dpToPx(6));
        feedbackBox.addView(adminLabel);

        TextView communityCounts = new TextView(this);
        communityCounts.setText(
                "Community confirmations: " + e.experiencedCount + " experienced this too\n" +
                        "Resolution votes: " + e.fixedCount + " Fixed | " + e.notFixedCount + " Not yet fixed"
        );
        communityCounts.setTextSize(13);
        communityCounts.setTextColor(getResources().getColor(R.color.text_muted));
        communityCounts.setPadding(0, 0, 0, dpToPx(8));
        feedbackBox.addView(communityCounts);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);

        Button btnReview = makeSmallSecondaryButton("Under Review");
        Button btnProgress = makeSmallSecondaryButton("In Progress");

        row1.addView(btnReview);
        row1.addView(btnProgress);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);

        Button btnResolved = makeSmallPrimaryButton("Resolved");
        Button btnRejected = makeSmallSecondaryButton("Rejected");

        row2.addView(btnResolved);
        row2.addView(btnRejected);

        Button btnDelete = new Button(this);
        btnDelete.setText("Delete Report");
        styleDangerButton(btnDelete);

        LinearLayout.LayoutParams deleteLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(48)
        );
        deleteLp.setMargins(dpToPx(4), dpToPx(10), dpToPx(4), dpToPx(4));
        btnDelete.setLayoutParams(deleteLp);

        feedbackBox.addView(row1);
        feedbackBox.addView(row2);
        feedbackBox.addView(btnDelete);

        btnReview.setOnClickListener(v -> updateStatus(
                bucketType,
                serviceName,
                e,
                StatsStore.STATUS_UNDER_REVIEW,
                reportInfo
        ));

        btnProgress.setOnClickListener(v -> updateStatus(
                bucketType,
                serviceName,
                e,
                StatsStore.STATUS_IN_PROGRESS,
                reportInfo
        ));

        btnResolved.setOnClickListener(v -> updateStatus(
                bucketType,
                serviceName,
                e,
                StatsStore.STATUS_RESOLVED,
                reportInfo
        ));

        btnRejected.setOnClickListener(v -> updateStatus(
                bucketType,
                serviceName,
                e,
                StatsStore.STATUS_REJECTED,
                reportInfo
        ));

        btnDelete.setOnClickListener(v -> confirmDeleteReport(bucketType, serviceName, e));
    }

    private Button makeSmallPrimaryButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        stylePrimaryButton(btn);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0,
                dpToPx(48),
                1
        );
        lp.setMargins(dpToPx(4), dpToPx(4), dpToPx(4), dpToPx(4));
        btn.setLayoutParams(lp);

        return btn;
    }

    private Button makeSmallSecondaryButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        styleSecondaryButton(btn);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0,
                dpToPx(48),
                1
        );
        lp.setMargins(dpToPx(4), dpToPx(4), dpToPx(4), dpToPx(4));
        btn.setLayoutParams(lp);

        return btn;
    }

    private void stylePrimaryButton(Button btn) {
        btn.setAllCaps(false);
        btn.setTextColor(getResources().getColor(R.color.white));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackgroundResource(R.drawable.bg_button_primary);
        btn.setPadding(dpToPx(10), 0, dpToPx(10), 0);
    }

    private void styleSecondaryButton(Button btn) {
        btn.setAllCaps(false);
        btn.setTextColor(getResources().getColor(R.color.green_dark));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackgroundResource(R.drawable.bg_button_secondary);
        btn.setPadding(dpToPx(10), 0, dpToPx(10), 0);
    }

    private void styleDangerButton(Button btn) {
        btn.setAllCaps(false);
        btn.setTextColor(getResources().getColor(R.color.white));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackgroundResource(R.drawable.bg_button_danger);
        btn.setPadding(dpToPx(10), 0, dpToPx(10), 0);
    }

    private void updateStatus(String bucketType,
                              String serviceName,
                              Entry e,
                              String newStatus,
                              TextView reportInfo) {

        boolean success = StatsStore.updateReportStatus(
                ServiceDetailsActivity.this,
                bucketType,
                serviceName,
                e.entryIndex,
                newStatus
        );

        if (!success) {
            Toast.makeText(this, "Failed to update status.", Toast.LENGTH_SHORT).show();
            return;
        }

        e.status = newStatus;
        setReportInfoText(reportInfo, e);

        Toast.makeText(this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteReport(String bucketType, String serviceName, Entry e) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Report")
                .setMessage("Are you sure you want to permanently delete this report?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = StatsStore.deleteReport(
                            ServiceDetailsActivity.this,
                            bucketType,
                            serviceName,
                            e.entryIndex
                    );

                    if (deleted) {
                        Toast.makeText(this, "Report deleted.", Toast.LENGTH_SHORT).show();
                        loadDetails(bucketType, serviceName);
                    } else {
                        Toast.makeText(this, "Failed to delete report.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addCitizenControls(LinearLayout feedbackBox,
                                    String bucketType,
                                    String serviceName,
                                    Entry e,
                                    TextView reportInfo) {

        TextView tvExperienceCount = new TextView(this);
        tvExperienceCount.setText(makeExperienceText(e.experiencedCount));
        tvExperienceCount.setTextSize(13);
        tvExperienceCount.setTextColor(getResources().getColor(R.color.text_muted));
        tvExperienceCount.setPadding(0, dpToPx(10), 0, dpToPx(6));
        feedbackBox.addView(tvExperienceCount);

        if (!e.fromOldFormat) {
            Button btnExperience = new Button(this);
            btnExperience.setText("I experienced this too");
            stylePrimaryButton(btnExperience);

            LinearLayout.LayoutParams expLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(48)
            );
            expLp.setMargins(0, dpToPx(4), 0, dpToPx(8));
            btnExperience.setLayoutParams(expLp);

            String clickKey = makeClickKeyForCurrentUser(bucketType, serviceName, e.entryIndex);

            if (hasUserClicked(EXPERIENCE_PREFS, clickKey)) {
                btnExperience.setText("Already counted");
                btnExperience.setEnabled(false);
            }

            btnExperience.setOnClickListener(v -> {
                if (hasUserClicked(EXPERIENCE_PREFS, clickKey)) {
                    Toast.makeText(this, "You already selected this feedback.", Toast.LENGTH_SHORT).show();
                    btnExperience.setText("Already counted");
                    btnExperience.setEnabled(false);
                    return;
                }

                int updatedCount = StatsStore.addExperiencedCount(
                        ServiceDetailsActivity.this,
                        bucketType,
                        serviceName,
                        e.entryIndex
                );

                e.experiencedCount = updatedCount;
                refreshPriorityAndSentiment(e);
                setReportInfoText(reportInfo, e);

                saveUserClicked(EXPERIENCE_PREFS, clickKey);

                tvExperienceCount.setText(makeExperienceText(updatedCount));
                btnExperience.setText("Already counted");
                btnExperience.setEnabled(false);

                Toast.makeText(this, "Your experience was counted.", Toast.LENGTH_SHORT).show();
            });

            feedbackBox.addView(btnExperience);

            TextView resolutionLabel = new TextView(this);
            resolutionLabel.setText("Resolution Confirmation");
            resolutionLabel.setTextSize(14);
            resolutionLabel.setTextColor(getResources().getColor(R.color.green_dark));
            resolutionLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            resolutionLabel.setPadding(0, dpToPx(14), 0, dpToPx(4));
            feedbackBox.addView(resolutionLabel);

            TextView tvResolutionCount = new TextView(this);
            tvResolutionCount.setText(makeResolutionText(e.fixedCount, e.notFixedCount));
            tvResolutionCount.setTextSize(13);
            tvResolutionCount.setTextColor(getResources().getColor(R.color.text_muted));
            tvResolutionCount.setPadding(0, 0, 0, dpToPx(8));
            feedbackBox.addView(tvResolutionCount);

            LinearLayout resolutionButtons = new LinearLayout(this);
            resolutionButtons.setOrientation(LinearLayout.HORIZONTAL);

            Button btnFixed = makeSmallPrimaryButton("Fixed");
            Button btnNotFixed = makeSmallSecondaryButton("Not yet fixed");

            String resolutionKey = makeResolutionKeyForCurrentUser(bucketType, serviceName, e.entryIndex);

            if (hasUserClicked(RESOLUTION_PREFS, resolutionKey)) {
                btnFixed.setEnabled(false);
                btnNotFixed.setEnabled(false);
            }

            btnFixed.setOnClickListener(v -> {
                if (hasUserClicked(RESOLUTION_PREFS, resolutionKey)) {
                    Toast.makeText(this, "You already confirmed this feedback.", Toast.LENGTH_SHORT).show();
                    return;
                }

                int[] counts = StatsStore.addResolutionVote(
                        ServiceDetailsActivity.this,
                        bucketType,
                        serviceName,
                        e.entryIndex,
                        true
                );

                e.fixedCount = counts[0];
                e.notFixedCount = counts[1];
                refreshPriorityAndSentiment(e);
                setReportInfoText(reportInfo, e);

                saveUserClicked(RESOLUTION_PREFS, resolutionKey);

                tvResolutionCount.setText(makeResolutionText(counts[0], counts[1]));
                btnFixed.setEnabled(false);
                btnNotFixed.setEnabled(false);

                Toast.makeText(this, "Marked as fixed.", Toast.LENGTH_SHORT).show();
            });

            btnNotFixed.setOnClickListener(v -> {
                if (hasUserClicked(RESOLUTION_PREFS, resolutionKey)) {
                    Toast.makeText(this, "You already confirmed this feedback.", Toast.LENGTH_SHORT).show();
                    return;
                }

                int[] counts = StatsStore.addResolutionVote(
                        ServiceDetailsActivity.this,
                        bucketType,
                        serviceName,
                        e.entryIndex,
                        false
                );

                e.fixedCount = counts[0];
                e.notFixedCount = counts[1];
                refreshPriorityAndSentiment(e);
                setReportInfoText(reportInfo, e);

                saveUserClicked(RESOLUTION_PREFS, resolutionKey);

                tvResolutionCount.setText(makeResolutionText(counts[0], counts[1]));
                btnFixed.setEnabled(false);
                btnNotFixed.setEnabled(false);

                Toast.makeText(this, "Marked as not yet fixed.", Toast.LENGTH_SHORT).show();
            });

            resolutionButtons.addView(btnFixed);
            resolutionButtons.addView(btnNotFixed);
            feedbackBox.addView(resolutionButtons);
        }
    }

    private String makeExperienceText(int count) {
        if (count == 1) {
            return "1 user experienced this too";
        }

        return count + " users experienced this too";
    }

    private String makeResolutionText(int fixed, int notFixed) {
        return fixed + " marked Fixed | " + notFixed + " marked Not yet fixed";
    }

    private String makeClickKeyForCurrentUser(String bucketType, String serviceName, int entryIndex) {
        return currentUsername.trim().toLowerCase() + "_" + bucketType + "_" + serviceName + "_" + entryIndex + "_experience";
    }

    private String makeResolutionKeyForCurrentUser(String bucketType, String serviceName, int entryIndex) {
        return currentUsername.trim().toLowerCase() + "_" + bucketType + "_" + serviceName + "_" + entryIndex + "_resolution";
    }

    private boolean hasUserClicked(String prefsName, String key) {
        SharedPreferences sp = getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        return sp.getBoolean(key, false);
    }

    private void saveUserClicked(String prefsName, String key) {
        SharedPreferences sp = getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        sp.edit().putBoolean(key, true).apply();
    }

    private void addEmpty(String msg) {
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextSize(14);
        tv.setTextColor(getResources().getColor(R.color.text_muted));
        tv.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        containerAll.addView(tv);
    }

    private List<Entry> collectAllEntries(JSONObject item) {
        ArrayList<Entry> list = new ArrayList<>();

        JSONArray entries = item.optJSONArray("entries");

        if (entries != null && entries.length() > 0) {
            for (int i = 0; i < entries.length(); i++) {
                JSONObject e = entries.optJSONObject(i);

                if (e == null) {
                    continue;
                }

                String feedback = e.optString("feedback", "");
                String priority = StatsStore.getPriorityLevel(e);
                String sentiment = StatsStore.getSentimentLabel(feedback);

                list.add(new Entry(
                        feedback,
                        e.optString("image", ""),
                        e.optString("username", "Unknown User"),
                        e.optString("pollAnswer", "N/A"),
                        e.optString("submittedAt", "No date"),
                        e.optString("status", StatsStore.STATUS_SUBMITTED),
                        priority,
                        sentiment,
                        i,
                        e.optInt("experiencedCount", 0),
                        e.optInt("fixedCount", 0),
                        e.optInt("notFixedCount", 0),
                        false
                ));
            }
        }

        JSONArray oldFb = item.optJSONArray("feedback");

        if (oldFb != null && oldFb.length() > 0) {
            for (int i = 0; i < oldFb.length(); i++) {
                String fb = oldFb.optString(i, "");

                if (fb != null && !fb.trim().isEmpty()) {
                    list.add(new Entry(
                            fb,
                            "",
                            "Unknown User",
                            "N/A",
                            "No date",
                            StatsStore.STATUS_SUBMITTED,
                            StatsStore.PRIORITY_LOW,
                            StatsStore.getSentimentLabel(fb),
                            i,
                            0,
                            0,
                            0,
                            true
                    ));
                }
            }
        }

        return list;
    }

    private ImageView createMediumImageFromBase64(String imageBase64) {
        try {
            byte[] bytes = Base64.decode(imageBase64, Base64.DEFAULT);
            Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);

            if (bmp == null) {
                return null;
            }

            ImageView img = new ImageView(this);
            img.setImageBitmap(bmp);
            img.setAdjustViewBounds(true);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            img.setBackgroundResource(R.drawable.filter_panel_bg);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(200)
            );
            lp.topMargin = dpToPx(8);
            lp.bottomMargin = dpToPx(10);
            img.setLayoutParams(lp);

            return img;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}