package com.example.taskperf1;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

public class MyReportsActivity extends AppCompatActivity {

    private LinearLayout container;
    private String username = "User";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        username = getIntent().getStringExtra(MainActivity.EXTRA_MESSAGE);

        if (username == null || username.trim().isEmpty()) {
            username = AuthStore.getCurrentUser(this);
        }

        if (username == null || username.trim().isEmpty()) {
            username = "User";
        }

        AuthStore.setCurrentUser(this, username);

        buildLayout();
        loadMyReports();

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
        title.setText("My Reports");
        title.setTextColor(getResources().getColor(R.color.white));
        title.setTextSize(24);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView subtitle = new TextView(this);
        subtitle.setText("Reports submitted by @" + username);
        subtitle.setTextColor(0xFFEAF6EE);
        subtitle.setTextSize(13);
        subtitle.setPadding(0, dpToPx(5), 0, 0);

        header.addView(title);
        header.addView(subtitle);

        Button btnBack = new Button(this);
        btnBack.setText("Back");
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

    private void loadMyReports() {
        container.removeAllViews();

        JSONObject root = StatsStore.readAll(this);

        int total = 0;

        total += loadBucket("services", root.optJSONObject("services"));
        total += loadBucket("others", root.optJSONObject("others"));

        if (total == 0) {
            addEmptyCard();
        }
    }

    private int loadBucket(String bucketType, JSONObject bucket) {
        if (bucket == null || bucket.length() == 0) {
            return 0;
        }

        int total = 0;

        ArrayList<String> serviceNames = new ArrayList<>();
        Iterator<String> keys = bucket.keys();

        while (keys.hasNext()) {
            serviceNames.add(keys.next());
        }

        Collections.sort(serviceNames);

        for (String serviceName : serviceNames) {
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

                String reportUser = entry.optString("username", "");

                if (reportUser.equalsIgnoreCase(username)) {
                    addReportCard(bucketType, serviceName, entry, i);
                    total++;
                }
            }
        }

        return total;
    }

    private void addEmptyCard() {
        LinearLayout card = makeCard();

        TextView title = new TextView(this);
        title.setText("No Reports Yet");
        title.setTextSize(18);
        title.setTextColor(getResources().getColor(R.color.green_dark));
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView body = new TextView(this);
        body.setText("You have not submitted any community reports yet.");
        body.setTextSize(14);
        body.setTextColor(getResources().getColor(R.color.text_muted));
        body.setPadding(0, dpToPx(8), 0, 0);

        card.addView(title);
        card.addView(body);

        container.addView(card);
    }

    private void addReportCard(String bucketType, String serviceName, JSONObject entry, int entryIndex) {
        LinearLayout card = makeCard();

        String feedback = entry.optString("feedback", "");
        String status = entry.optString("status", StatsStore.STATUS_SUBMITTED);
        String submittedAt = entry.optString("submittedAt", "No date");
        String pollAnswer = entry.optString("pollAnswer", "N/A");
        String priority = StatsStore.getPriorityLevel(entry);
        String sentiment = StatsStore.getSentimentLabel(feedback);
        int rating = entry.optInt("rating", 0);
        int experiencedCount = entry.optInt("experiencedCount", 0);
        int fixedCount = entry.optInt("fixedCount", 0);
        int notFixedCount = entry.optInt("notFixedCount", 0);
        String imageBase64 = entry.optString("image", "");

        TextView tvService = new TextView(this);
        tvService.setText(serviceName);
        tvService.setTextSize(18);
        tvService.setTextColor(getResources().getColor(R.color.green_dark));
        tvService.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(status + " • " + priority + " • " + sentiment);
        tvStatus.setTextSize(13);
        tvStatus.setTextColor(getResources().getColor(R.color.text_muted));
        tvStatus.setPadding(0, dpToPx(4), 0, dpToPx(10));

        TextView tvInfo = new TextView(this);
        tvInfo.setText(
                "Date Submitted: " + submittedAt + "\n" +
                        "Rating: " + rating + "\n" +
                        "Poll Answer: " + pollAnswer + "\n" +
                        "Experienced Count: " + experiencedCount + "\n" +
                        "Resolution Votes: " + fixedCount + " Fixed | " + notFixedCount + " Not yet fixed"
        );
        tvInfo.setTextSize(13);
        tvInfo.setTextColor(getResources().getColor(R.color.text_dark));
        tvInfo.setBackgroundResource(R.drawable.filter_panel_bg);
        tvInfo.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

        TextView tvFeedbackLabel = new TextView(this);
        tvFeedbackLabel.setText("Feedback");
        tvFeedbackLabel.setTextSize(14);
        tvFeedbackLabel.setTextColor(getResources().getColor(R.color.green_dark));
        tvFeedbackLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        tvFeedbackLabel.setPadding(0, dpToPx(14), 0, dpToPx(4));

        TextView tvFeedback = new TextView(this);
        tvFeedback.setText("• " + feedback);
        tvFeedback.setTextSize(14);
        tvFeedback.setTextColor(getResources().getColor(R.color.text_dark));
        tvFeedback.setPadding(0, 0, 0, dpToPx(8));

        Button btnOpen = new Button(this);
        btnOpen.setText("Open Service Details");
        styleSecondaryButton(btnOpen);

        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(50)
        );
        btnLp.setMargins(0, dpToPx(12), 0, 0);
        btnOpen.setLayoutParams(btnLp);

        btnOpen.setOnClickListener(v -> {
            Intent intent = new Intent(MyReportsActivity.this, ServiceDetailsActivity.class);
            intent.putExtra("bucketType", bucketType);
            intent.putExtra("serviceName", serviceName);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
        });

        card.addView(tvService);
        card.addView(tvStatus);
        card.addView(tvInfo);
        card.addView(tvFeedbackLabel);
        card.addView(tvFeedback);

        if (!imageBase64.trim().isEmpty()) {
            ImageView imageView = createImageFromBase64(imageBase64);

            if (imageView != null) {
                card.addView(imageView);
            }
        }

        card.addView(btnOpen);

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

    private ImageView createImageFromBase64(String imageBase64) {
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
                    dpToPx(180)
            );
            lp.setMargins(0, dpToPx(8), 0, dpToPx(8));
            img.setLayoutParams(lp);

            return img;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void styleSecondaryButton(Button btn) {
        btn.setAllCaps(false);
        btn.setTextColor(getResources().getColor(R.color.green_dark));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackgroundResource(R.drawable.bg_button_secondary);
        btn.setGravity(Gravity.CENTER);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}