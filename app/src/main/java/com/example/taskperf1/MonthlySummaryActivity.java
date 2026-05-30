package com.example.taskperf1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

public class MonthlySummaryActivity extends AppCompatActivity {

    private LinearLayout container;
    private String username = "admin";

    private int totalReports = 0;
    private int submittedCount = 0;
    private int underReviewCount = 0;
    private int inProgressCount = 0;
    private int resolvedCount = 0;
    private int rejectedCount = 0;

    private int lowPriorityCount = 0;
    private int mediumPriorityCount = 0;
    private int highPriorityCount = 0;

    private int positiveCount = 0;
    private int neutralCount = 0;
    private int negativeCount = 0;
    private int urgentCount = 0;

    private final Map<String, Integer> serviceReportCounts = new HashMap<>();
    private final Map<String, Integer> serviceRatingSums = new HashMap<>();
    private final Map<String, Integer> serviceRatingCounts = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        username = getIntent().getStringExtra(MainActivity.EXTRA_MESSAGE);

        if (username == null || username.trim().isEmpty()) {
            username = AuthStore.getCurrentUser(this);
        }

        if (username == null || username.trim().isEmpty()) {
            username = "admin";
        }

        AuthStore.setCurrentUser(this, username);

        buildLayout();
        loadMonthlySummary();

        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }

    private void buildLayout() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundResource(R.drawable.bg_app_gradient);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dpToPx(18), dpToPx(18), dpToPx(18), dpToPx(18));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dpToPx(22), dpToPx(22), dpToPx(22), dpToPx(22));
        header.setBackgroundResource(R.drawable.bg_header_gradient);

        TextView title = new TextView(this);
        title.setText("Monthly Summary Report");
        title.setTextColor(getResources().getColor(R.color.white));
        title.setTextSize(23);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView subtitle = new TextView(this);
        subtitle.setText(getCurrentMonthTitle());
        subtitle.setTextColor(0xFFEAF6EE);
        subtitle.setTextSize(13);
        subtitle.setPadding(0, dpToPx(5), 0, 0);

        header.addView(title);
        header.addView(subtitle);

        Button btnBack = new Button(this);
        btnBack.setText("Back to Dashboard");
        styleSecondaryButton(btnBack);
        btnBack.setOnClickListener(v -> finish());

        LinearLayout.LayoutParams btnBackLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(50)
        );
        btnBackLp.setMargins(0, dpToPx(14), 0, dpToPx(14));
        btnBack.setLayoutParams(btnBackLp);

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);

        root.addView(header);
        root.addView(btnBack);
        root.addView(container);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private String getCurrentMonthTitle() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        return "Summary for " + sdf.format(Calendar.getInstance().getTime());
    }

    private void loadMonthlySummary() {
        resetCounters();

        JSONObject root = StatsStore.readAll(this);

        processBucket(root.optJSONObject("services"));
        processBucket(root.optJSONObject("others"));

        addSummaryCards();
    }

    private void resetCounters() {
        totalReports = 0;

        submittedCount = 0;
        underReviewCount = 0;
        inProgressCount = 0;
        resolvedCount = 0;
        rejectedCount = 0;

        lowPriorityCount = 0;
        mediumPriorityCount = 0;
        highPriorityCount = 0;

        positiveCount = 0;
        neutralCount = 0;
        negativeCount = 0;
        urgentCount = 0;

        serviceReportCounts.clear();
        serviceRatingSums.clear();
        serviceRatingCounts.clear();
    }

    private void processBucket(JSONObject bucket) {
        if (bucket == null || bucket.length() == 0) {
            return;
        }

        Iterator<String> serviceNames = bucket.keys();

        while (serviceNames.hasNext()) {
            String serviceName = serviceNames.next();
            JSONObject item = bucket.optJSONObject(serviceName);

            if (item == null) {
                continue;
            }

            JSONArray entries = item.optJSONArray("entries");

            if (entries == null) {
                continue;
            }

            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.optJSONObject(i);

                if (entry == null) {
                    continue;
                }

                String submittedAt = entry.optString("submittedAt", "");

                if (!isCurrentMonth(submittedAt)) {
                    continue;
                }

                countEntry(serviceName, entry);
            }
        }
    }

    private boolean isCurrentMonth(String submittedAt) {
        if (submittedAt == null || submittedAt.trim().isEmpty() || submittedAt.equals("No date")) {
            return false;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy h:mm a", Locale.getDefault());
            Calendar reportCal = Calendar.getInstance();
            reportCal.setTime(sdf.parse(submittedAt));

            Calendar now = Calendar.getInstance();

            return reportCal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                    && reportCal.get(Calendar.MONTH) == now.get(Calendar.MONTH);

        } catch (Exception e) {
            return false;
        }
    }

    private void countEntry(String serviceName, JSONObject entry) {
        totalReports++;

        String status = entry.optString("status", StatsStore.STATUS_SUBMITTED);

        if (StatsStore.STATUS_SUBMITTED.equals(status)) {
            submittedCount++;
        } else if (StatsStore.STATUS_UNDER_REVIEW.equals(status)) {
            underReviewCount++;
        } else if (StatsStore.STATUS_IN_PROGRESS.equals(status)) {
            inProgressCount++;
        } else if (StatsStore.STATUS_RESOLVED.equals(status)) {
            resolvedCount++;
        } else if (StatsStore.STATUS_REJECTED.equals(status)) {
            rejectedCount++;
        }

        String priority = StatsStore.getPriorityLevel(entry);

        if (StatsStore.PRIORITY_HIGH.equals(priority)) {
            highPriorityCount++;
        } else if (StatsStore.PRIORITY_MEDIUM.equals(priority)) {
            mediumPriorityCount++;
        } else {
            lowPriorityCount++;
        }

        String feedback = entry.optString("feedback", "");
        String sentiment = StatsStore.getSentimentLabel(feedback);

        if (StatsStore.SENTIMENT_URGENT.equals(sentiment)) {
            urgentCount++;
        } else if (StatsStore.SENTIMENT_NEGATIVE.equals(sentiment)) {
            negativeCount++;
        } else if (StatsStore.SENTIMENT_POSITIVE.equals(sentiment)) {
            positiveCount++;
        } else {
            neutralCount++;
        }

        int rating = entry.optInt("rating", 0);

        serviceReportCounts.put(serviceName, serviceReportCounts.getOrDefault(serviceName, 0) + 1);

        if (rating > 0) {
            serviceRatingSums.put(serviceName, serviceRatingSums.getOrDefault(serviceName, 0) + rating);
            serviceRatingCounts.put(serviceName, serviceRatingCounts.getOrDefault(serviceName, 0) + 1);
        }
    }

    private void addSummaryCards() {
        container.removeAllViews();

        if (totalReports == 0) {
            addCard(
                    "No Monthly Data Yet",
                    "No reports were submitted for the current month."
            );
            return;
        }

        addMainCountCard();

        addCard(
                "Status Summary",
                "Submitted: " + submittedCount + "\n" +
                        "Under Review: " + underReviewCount + "\n" +
                        "In Progress: " + inProgressCount + "\n" +
                        "Resolved: " + resolvedCount + "\n" +
                        "Rejected: " + rejectedCount
        );

        addCard(
                "Priority Summary",
                "High Priority: " + highPriorityCount + "\n" +
                        "Medium Priority: " + mediumPriorityCount + "\n" +
                        "Low Priority: " + lowPriorityCount
        );

        addCard(
                "Sentiment Summary",
                "Urgent: " + urgentCount + "\n" +
                        "Negative: " + negativeCount + "\n" +
                        "Neutral: " + neutralCount + "\n" +
                        "Positive: " + positiveCount
        );

        addCard(
                "Most Reported Service",
                getMostReportedServiceText()
        );

        addCard(
                "Lowest Rated Service",
                getLowestRatedServiceText()
        );

        addCard(
                "Admin Insight",
                makeAdminInsight()
        );
    }

    private void addMainCountCard() {
        LinearLayout card = makeCard();

        TextView title = new TextView(this);
        title.setText("Overall Report Count");
        title.setTextSize(18);
        title.setTextColor(getResources().getColor(R.color.green_dark));
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView number = new TextView(this);
        number.setText(String.valueOf(totalReports));
        number.setTextSize(36);
        number.setTextColor(getResources().getColor(R.color.green_primary));
        number.setTypeface(null, android.graphics.Typeface.BOLD);
        number.setPadding(0, dpToPx(8), 0, 0);

        TextView body = new TextView(this);
        body.setText("Total reports submitted this month");
        body.setTextSize(14);
        body.setTextColor(getResources().getColor(R.color.text_muted));

        card.addView(title);
        card.addView(number);
        card.addView(body);

        container.addView(card);
    }

    private String getMostReportedServiceText() {
        if (serviceReportCounts.isEmpty()) {
            return "No service reports available.";
        }

        String topService = "";
        int topCount = 0;

        for (Map.Entry<String, Integer> item : serviceReportCounts.entrySet()) {
            if (item.getValue() > topCount) {
                topService = item.getKey();
                topCount = item.getValue();
            }
        }

        return topService + " has the highest number of reports this month.\nReports: " + topCount;
    }

    private String getLowestRatedServiceText() {
        if (serviceRatingCounts.isEmpty()) {
            return "No ratings available.";
        }

        String lowestService = "";
        double lowestAverage = 999;

        for (String serviceName : serviceRatingCounts.keySet()) {
            int sum = serviceRatingSums.getOrDefault(serviceName, 0);
            int count = serviceRatingCounts.getOrDefault(serviceName, 0);

            if (count == 0) {
                continue;
            }

            double avg = sum * 1.0 / count;

            if (avg < lowestAverage) {
                lowestAverage = avg;
                lowestService = serviceName;
            }
        }

        if (lowestService.trim().isEmpty()) {
            return "No ratings available.";
        }

        return lowestService + " has the lowest average rating this month.\nAverage Rating: " + String.format("%.2f", lowestAverage);
    }

    private String makeAdminInsight() {
        if (highPriorityCount > 0 || urgentCount > 0) {
            return "There are reports that may need immediate attention because they are marked as high priority or urgent.";
        }

        if (inProgressCount > resolvedCount) {
            return "There are more in-progress reports than resolved reports. Follow-up actions may be needed.";
        }

        if (resolvedCount >= totalReports && totalReports > 0) {
            return "All monthly reports appear to be resolved.";
        }

        return "Continue monitoring submitted reports and updating their status regularly.";
    }

    private void addCard(String title, String body) {
        LinearLayout card = makeCard();

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(18);
        tvTitle.setTextColor(getResources().getColor(R.color.green_dark));
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvBody = new TextView(this);
        tvBody.setText(body);
        tvBody.setTextSize(14);
        tvBody.setTextColor(getResources().getColor(R.color.text_dark));
        tvBody.setPadding(0, dpToPx(10), 0, 0);

        card.addView(tvTitle);
        card.addView(tvBody);

        container.addView(card);
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dpToPx(18), dpToPx(18), dpToPx(18), dpToPx(18));
        card.setBackgroundResource(R.drawable.card_bg);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardLp.setMargins(0, 0, 0, dpToPx(16));
        card.setLayoutParams(cardLp);

        return card;
    }

    private void styleSecondaryButton(Button btn) {
        btn.setAllCaps(false);
        btn.setTextColor(getResources().getColor(R.color.green_dark));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackgroundResource(R.drawable.bg_button_secondary);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}