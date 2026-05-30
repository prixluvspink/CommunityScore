package com.example.taskperf1;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class ScoresActivity extends AppCompatActivity {

    private LinearLayout containerServices;
    private LinearLayout containerOthers;

    private Button btnScoresMenu;
    private Button btnCloseAdminSidebar;
    private Button btnAdminDashboard;
    private Button btnAdminMonthlySummary;
    private Button btnAdminProfile;
    private Button btnAdminLanguage;
    private Button btnAdminDarkMode;
    private Button btnAdminLogout;

    private TextView tvScoresTitle;
    private TextView tvScoresSubtitle;
    private TextView tvAdminSidebarName;
    private TextView tvAdminSidebarUsername;

    private LinearLayout adminSidebar;

    private String username = "User";
    private boolean isAdmin = false;

    private EditText etAdminSearch;
    private Spinner spAdminStatusFilter;
    private Spinner spAdminPriorityFilter;

    private String searchKeyword = "";
    private String selectedStatus = "All Status";
    private String selectedPriority = "All Priority";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

        username = getIntent().getStringExtra(MainActivity.EXTRA_MESSAGE);

        if (username == null || username.trim().isEmpty()) {
            username = AuthStore.getCurrentUser(this);
        }

        if (username == null || username.trim().isEmpty()) {
            username = "User";
        }

        AuthStore.setCurrentUser(this, username);

        isAdmin = AuthStore.isAdmin(this, username);

        containerServices = findViewById(R.id.containerServices);
        containerOthers = findViewById(R.id.containerOthers);

        btnScoresMenu = findViewById(R.id.btnScoresMenu);
        btnCloseAdminSidebar = findViewById(R.id.btnCloseAdminSidebar);
        btnAdminDashboard = findViewById(R.id.btnAdminDashboard);
        btnAdminProfile = findViewById(R.id.btnAdminProfile);
        btnAdminLanguage = findViewById(R.id.btnAdminLanguage);
        btnAdminDarkMode = findViewById(R.id.btnAdminDarkMode);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);

        tvScoresTitle = findViewById(R.id.tvScoresTitle);
        tvScoresSubtitle = findViewById(R.id.tvScoresSubtitle);
        tvAdminSidebarName = findViewById(R.id.tvAdminSidebarName);
        tvAdminSidebarUsername = findViewById(R.id.tvAdminSidebarUsername);

        adminSidebar = findViewById(R.id.adminSidebar);

        addMonthlySummaryButtonToSidebar();

        setupHeaderAndSidebar();
        setupSidebarButtons();
        styleSidebarButtons();
        loadStats();

        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
        setupHeaderAndSidebar();
        styleSidebarButtons();
    }

    private void addMonthlySummaryButtonToSidebar() {
        if (!isAdmin || adminSidebar == null || btnAdminDashboard == null) {
            return;
        }

        btnAdminMonthlySummary = new Button(this);
        btnAdminMonthlySummary.setText("📅 Monthly Summary");

        styleSidebarButton(btnAdminMonthlySummary);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(48)
        );
        lp.setMargins(0, dpToPx(10), 0, 0);
        btnAdminMonthlySummary.setLayoutParams(lp);

        int insertIndex = adminSidebar.indexOfChild(btnAdminDashboard) + 1;
        adminSidebar.addView(btnAdminMonthlySummary, insertIndex);
    }

    private void setupHeaderAndSidebar() {
        if (isAdmin) {
            tvScoresTitle.setText("Admin Dashboard");
            tvScoresSubtitle.setText("Manage reports and service ratings");

            btnScoresMenu.setVisibility(View.VISIBLE);

            String fullName = AuthStore.getFullName(this, username);

            if (fullName.trim().isEmpty()) {
                fullName = "System Administrator";
            }

            tvAdminSidebarName.setText(fullName);
            tvAdminSidebarUsername.setText("@" + username);

            if (AccessibilityHelper.isDarkModeEnabled(this)) {
                btnAdminDarkMode.setText("☀ Light Mode");
            } else {
                btnAdminDarkMode.setText("🌙 Dark Mode");
            }

        } else {
            tvScoresTitle.setText("Service Totals");
            tvScoresSubtitle.setText("Ratings • Reports • Feedback");

            btnScoresMenu.setVisibility(View.GONE);

            if (adminSidebar != null) {
                adminSidebar.setVisibility(View.GONE);
            }
        }
    }

    private void setupSidebarButtons() {
        btnScoresMenu.setOnClickListener(v -> {
            if (isAdmin) {
                adminSidebar.setVisibility(View.VISIBLE);
            }
        });

        btnCloseAdminSidebar.setOnClickListener(v -> adminSidebar.setVisibility(View.GONE));

        btnAdminDashboard.setOnClickListener(v -> {
            adminSidebar.setVisibility(View.GONE);
            loadStats();
            Toast.makeText(this, "Dashboard refreshed", Toast.LENGTH_SHORT).show();
        });

        if (btnAdminMonthlySummary != null) {
            btnAdminMonthlySummary.setOnClickListener(v -> {
                adminSidebar.setVisibility(View.GONE);

                Intent intent = new Intent(ScoresActivity.this, MonthlySummaryActivity.class);
                intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
                startActivity(intent);
            });
        }

        btnAdminProfile.setOnClickListener(v -> {
            adminSidebar.setVisibility(View.GONE);

            Intent intent = new Intent(ScoresActivity.this, ProfileActivity.class);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
        });

        btnAdminLanguage.setOnClickListener(v -> {
            adminSidebar.setVisibility(View.GONE);

            Intent intent = new Intent(ScoresActivity.this, LanguageActivity.class);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
        });

        btnAdminDarkMode.setOnClickListener(v -> {
            boolean now = !AccessibilityHelper.isDarkModeEnabled(this);
            AccessibilityHelper.setDarkModeEnabled(this, now);
            Toast.makeText(this, now ? "Dark mode enabled" : "Dark mode disabled", Toast.LENGTH_SHORT).show();
            recreate();
        });

        btnAdminLogout.setOnClickListener(v -> {
            AuthStore.clearCurrentUser(this);

            Intent intent = new Intent(ScoresActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void styleSidebarButtons() {
        styleSidebarButton(btnAdminDashboard);

        if (btnAdminMonthlySummary != null) {
            styleSidebarButton(btnAdminMonthlySummary);
        }

        styleSidebarButton(btnAdminProfile);
        styleSidebarButton(btnAdminLanguage);
        styleSidebarButton(btnAdminDarkMode);
        styleSidebarButton(btnAdminLogout);
    }

    private void styleSidebarButton(Button btn) {
        if (btn == null) {
            return;
        }

        btn.setAllCaps(false);
        btn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        btn.setPadding(dpToPx(18), 0, dpToPx(12), 0);
        btn.setTextColor(getResources().getColor(R.color.white));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackgroundResource(R.drawable.bg_button_sidebar);
    }

    private void stylePrimaryButton(Button btn) {
        if (btn == null) {
            return;
        }

        btn.setAllCaps(false);
        btn.setTextColor(getResources().getColor(R.color.white));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackgroundResource(R.drawable.bg_button_primary);
        btn.setPadding(dpToPx(14), 0, dpToPx(14), 0);
    }

    private void styleSecondaryButton(Button btn) {
        if (btn == null) {
            return;
        }

        btn.setAllCaps(false);
        btn.setTextColor(getResources().getColor(R.color.green_dark));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackgroundResource(R.drawable.bg_button_secondary);
        btn.setPadding(dpToPx(14), 0, dpToPx(14), 0);
    }

    private static class Entry {
        String feedback;
        String imageBase64;
        String status;
        String username;
        String submittedAt;
        String priority;
        String sentiment;
        String pollAnswer;

        Entry(String feedback,
              String imageBase64,
              String status,
              String username,
              String submittedAt,
              String priority,
              String sentiment,
              String pollAnswer) {

            this.feedback = feedback == null ? "" : feedback;
            this.imageBase64 = imageBase64 == null ? "" : imageBase64;
            this.status = status == null ? StatsStore.STATUS_SUBMITTED : status;
            this.username = username == null ? "Unknown User" : username;
            this.submittedAt = submittedAt == null ? "No date" : submittedAt;
            this.priority = priority == null ? StatsStore.PRIORITY_LOW : priority;
            this.sentiment = sentiment == null ? StatsStore.SENTIMENT_NEUTRAL : sentiment;
            this.pollAnswer = pollAnswer == null ? "N/A" : pollAnswer;
        }
    }

    private void loadStats() {
        containerServices.removeAllViews();
        containerOthers.removeAllViews();

        JSONObject root = StatsStore.readAll(this);

        JSONObject services = root.optJSONObject("services");
        JSONObject others = root.optJSONObject("others");

        if (isAdmin) {
            addAdminHeader();
            addAdminFilterPanel();
        }

        int serviceCardsAdded = 0;
        int otherCardsAdded = 0;

        if (services != null && services.length() > 0) {
            ArrayList<String> keys = new ArrayList<>();
            Iterator<String> it = services.keys();

            while (it.hasNext()) {
                keys.add(it.next());
            }

            Collections.sort(keys);

            for (String name : keys) {
                JSONObject item = services.optJSONObject(name);

                if (item == null) {
                    continue;
                }

                boolean added = addServiceCard(containerServices, "services", name, item);

                if (added) {
                    serviceCardsAdded++;
                }
            }
        }

        if (serviceCardsAdded == 0) {
            if (isAdmin && hasActiveFilter()) {
                addEmpty(containerServices, "No government service reports match your filter.");
            } else {
                addEmpty(containerServices, "No ratings yet for government services.");
            }
        }

        if (others != null && others.length() > 0) {
            ArrayList<String> keys = new ArrayList<>();
            Iterator<String> it2 = others.keys();

            while (it2.hasNext()) {
                keys.add(it2.next());
            }

            Collections.sort(keys);

            for (String typedServiceName : keys) {
                JSONObject item = others.optJSONObject(typedServiceName);

                if (item == null) {
                    continue;
                }

                boolean added = addServiceCard(containerOthers, "others", typedServiceName, item);

                if (added) {
                    otherCardsAdded++;
                }
            }
        }

        if (otherCardsAdded == 0) {
            if (isAdmin && hasActiveFilter()) {
                addEmpty(containerOthers, "No other service reports match your filter.");
            } else {
                addEmpty(containerOthers, "No 'Others' services submitted yet.");
            }
        }
    }

    private void addAdminHeader() {
        LinearLayout headerBox = new LinearLayout(this);
        headerBox.setOrientation(LinearLayout.VERTICAL);
        headerBox.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        headerBox.setBackgroundResource(R.drawable.filter_panel_bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 0, dpToPx(14));
        headerBox.setLayoutParams(lp);

        TextView title = new TextView(this);
        title.setText("Admin Overview");
        title.setTextSize(16);
        title.setTextColor(getResources().getColor(R.color.green_dark));
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView subtitle = new TextView(this);
        subtitle.setText("Viewing all submitted community reports");
        subtitle.setTextSize(13);
        subtitle.setTextColor(getResources().getColor(R.color.text_muted));
        subtitle.setPadding(0, dpToPx(4), 0, 0);

        headerBox.addView(title);
        headerBox.addView(subtitle);

        containerServices.addView(headerBox);
    }

    private void addAdminFilterPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        panel.setBackgroundResource(R.drawable.filter_panel_bg);

        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        panelLp.setMargins(0, 0, 0, dpToPx(16));
        panel.setLayoutParams(panelLp);

        TextView title = new TextView(this);
        title.setText("Search and Filter Reports");
        title.setTextSize(16);
        title.setTextColor(getResources().getColor(R.color.green_dark));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, 0, 0, dpToPx(10));

        etAdminSearch = new EditText(this);
        etAdminSearch.setHint("Search feedback, user, service, poll answer...");
        etAdminSearch.setSingleLine(false);
        etAdminSearch.setMinLines(1);
        etAdminSearch.setText(searchKeyword);
        etAdminSearch.setBackgroundResource(R.drawable.edittext_bg);
        etAdminSearch.setTextColor(getResources().getColor(R.color.text_dark));
        etAdminSearch.setHintTextColor(getResources().getColor(R.color.text_muted));
        etAdminSearch.setPadding(dpToPx(14), dpToPx(10), dpToPx(14), dpToPx(10));

        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        inputLp.setMargins(0, 0, 0, dpToPx(10));
        etAdminSearch.setLayoutParams(inputLp);

        spAdminStatusFilter = new Spinner(this);
        String[] statuses = {
                "All Status",
                StatsStore.STATUS_SUBMITTED,
                StatsStore.STATUS_UNDER_REVIEW,
                StatsStore.STATUS_IN_PROGRESS,
                StatsStore.STATUS_RESOLVED,
                StatsStore.STATUS_REJECTED
        };

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                statuses
        );

        spAdminStatusFilter.setAdapter(statusAdapter);
        spAdminStatusFilter.setSelection(getIndex(statuses, selectedStatus));
        spAdminStatusFilter.setBackgroundResource(R.drawable.edittext_bg);

        LinearLayout.LayoutParams spinnerLp1 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(48)
        );
        spinnerLp1.setMargins(0, 0, 0, dpToPx(10));
        spAdminStatusFilter.setLayoutParams(spinnerLp1);

        spAdminPriorityFilter = new Spinner(this);
        String[] priorities = {
                "All Priority",
                StatsStore.PRIORITY_LOW,
                StatsStore.PRIORITY_MEDIUM,
                StatsStore.PRIORITY_HIGH
        };

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                priorities
        );

        spAdminPriorityFilter.setAdapter(priorityAdapter);
        spAdminPriorityFilter.setSelection(getIndex(priorities, selectedPriority));
        spAdminPriorityFilter.setBackgroundResource(R.drawable.edittext_bg);

        LinearLayout.LayoutParams spinnerLp2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(48)
        );
        spinnerLp2.setMargins(0, 0, 0, dpToPx(10));
        spAdminPriorityFilter.setLayoutParams(spinnerLp2);

        LinearLayout rowButtons = new LinearLayout(this);
        rowButtons.setOrientation(LinearLayout.HORIZONTAL);

        Button btnApply = new Button(this);
        btnApply.setText("Apply Filter");
        stylePrimaryButton(btnApply);

        Button btnClear = new Button(this);
        btnClear.setText("Clear");
        styleSecondaryButton(btnClear);

        LinearLayout.LayoutParams btnLp1 = new LinearLayout.LayoutParams(
                0,
                dpToPx(48),
                1
        );
        btnLp1.setMargins(0, dpToPx(4), dpToPx(6), 0);
        btnApply.setLayoutParams(btnLp1);

        LinearLayout.LayoutParams btnLp2 = new LinearLayout.LayoutParams(
                0,
                dpToPx(48),
                1
        );
        btnLp2.setMargins(dpToPx(6), dpToPx(4), 0, 0);
        btnClear.setLayoutParams(btnLp2);

        btnApply.setOnClickListener(v -> {
            searchKeyword = etAdminSearch.getText().toString().trim();
            selectedStatus = spAdminStatusFilter.getSelectedItem().toString();
            selectedPriority = spAdminPriorityFilter.getSelectedItem().toString();

            Toast.makeText(this, "Filter applied", Toast.LENGTH_SHORT).show();
            loadStats();
        });

        btnClear.setOnClickListener(v -> {
            searchKeyword = "";
            selectedStatus = "All Status";
            selectedPriority = "All Priority";

            Toast.makeText(this, "Filter cleared", Toast.LENGTH_SHORT).show();
            loadStats();
        });

        rowButtons.addView(btnApply);
        rowButtons.addView(btnClear);

        panel.addView(title);
        panel.addView(etAdminSearch);
        panel.addView(spAdminStatusFilter);
        panel.addView(spAdminPriorityFilter);
        panel.addView(rowButtons);

        containerServices.addView(panel);
    }

    private int getIndex(String[] arr, String value) {
        if (value == null) {
            return 0;
        }

        for (int i = 0; i < arr.length; i++) {
            if (value.equals(arr[i])) {
                return i;
            }
        }

        return 0;
    }

    private boolean hasActiveFilter() {
        return !searchKeyword.trim().isEmpty()
                || !"All Status".equals(selectedStatus)
                || !"All Priority".equals(selectedPriority);
    }

    private void addEmpty(LinearLayout parent, String msg) {
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextSize(14);
        tv.setTextColor(getResources().getColor(R.color.text_muted));
        tv.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        parent.addView(tv);
    }

    private boolean addServiceCard(LinearLayout parent, String bucketType, String serviceName, JSONObject item) {

        int count = item.optInt("count", 0);
        int sum = item.optInt("sum", 0);
        double avg = count == 0 ? 0 : sum * 1.0 / count;

        List<Entry> allEntries = collectAllEntries(item);
        List<Entry> displayEntries = new ArrayList<>();

        for (Entry e : allEntries) {
            if (matchesFilter(serviceName, e)) {
                displayEntries.add(e);
            }
        }

        if (isAdmin && displayEntries.size() == 0) {
            return false;
        }

        if (!isAdmin) {
            displayEntries = allEntries;
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dpToPx(18), dpToPx(18), dpToPx(18), dpToPx(18));
        card.setBackgroundResource(R.drawable.card_bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 0, dpToPx(16));
        card.setLayoutParams(lp);

        TextView title = new TextView(this);
        title.setText(serviceName);
        title.setTextSize(17);
        title.setTextColor(getResources().getColor(R.color.green_dark));
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView meta = new TextView(this);

        if (isAdmin && hasActiveFilter()) {
            meta.setText(
                    "Total ratings: " + count +
                            "   |   Average: " + String.format("%.2f", avg) +
                            "   |   Matching reports: " + displayEntries.size()
            );
        } else {
            meta.setText("Total ratings: " + count + "   |   Average: " + String.format("%.2f", avg));
        }

        meta.setTextSize(13);
        meta.setTextColor(getResources().getColor(R.color.text_muted));
        meta.setPadding(0, dpToPx(4), 0, 0);

        TextView label = new TextView(this);
        label.setText(isAdmin ? "Recent Reports" : "Suggestions / Feedback");
        label.setTextSize(14);
        label.setTextColor(getResources().getColor(R.color.green_dark));
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        label.setPadding(0, dpToPx(14), 0, dpToPx(8));

        card.addView(title);
        card.addView(meta);
        card.addView(label);

        if (displayEntries.size() == 0) {
            TextView none = new TextView(this);
            none.setText("• (no feedback yet)");
            none.setTextSize(13);
            none.setTextColor(getResources().getColor(R.color.text_muted));
            card.addView(none);

        } else {
            int start = Math.max(0, displayEntries.size() - 3);

            for (int i = start; i < displayEntries.size(); i++) {
                Entry e = displayEntries.get(i);

                if (!e.feedback.trim().isEmpty()) {
                    TextView fb = new TextView(this);

                    if (isAdmin) {
                        fb.setText(
                                "• @" + e.username +
                                        " | " + e.status +
                                        " | " + e.priority +
                                        " | " + e.sentiment +
                                        " | " + e.feedback.trim()
                        );
                    } else {
                        fb.setText("• " + e.feedback.trim());
                    }

                    fb.setTextSize(13);
                    fb.setTextColor(getResources().getColor(R.color.text_dark));
                    fb.setPadding(0, dpToPx(4), 0, dpToPx(4));
                    card.addView(fb);
                }

                if (!e.imageBase64.trim().isEmpty()) {
                    ImageView thumb = createThumbFromBase64(e.imageBase64);

                    if (thumb != null) {
                        card.addView(thumb);
                    }
                }
            }
        }

        if (displayEntries.size() > 0) {
            Button btn = new Button(this);
            btn.setText(isAdmin ? "Manage Reports" : "View More");
            styleSecondaryButton(btn);

            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dpToPx(46)
            );
            blp.gravity = Gravity.END;
            blp.topMargin = dpToPx(12);
            btn.setLayoutParams(blp);

            btn.setOnClickListener(v -> {
                Intent i = new Intent(ScoresActivity.this, ServiceDetailsActivity.class);
                i.putExtra("bucketType", bucketType);
                i.putExtra("serviceName", serviceName);
                i.putExtra(MainActivity.EXTRA_MESSAGE, username);
                startActivity(i);
            });

            card.addView(btn);
        }

        parent.addView(card);
        return true;
    }

    private boolean matchesFilter(String serviceName, Entry e) {
        if (!isAdmin) {
            return true;
        }

        if (!"All Status".equals(selectedStatus) && !e.status.equals(selectedStatus)) {
            return false;
        }

        if (!"All Priority".equals(selectedPriority) && !e.priority.equals(selectedPriority)) {
            return false;
        }

        if (!searchKeyword.trim().isEmpty()) {
            String keyword = searchKeyword.toLowerCase();

            String searchableText =
                    serviceName + " " +
                            e.feedback + " " +
                            e.username + " " +
                            e.status + " " +
                            e.priority + " " +
                            e.sentiment + " " +
                            e.pollAnswer + " " +
                            e.submittedAt;

            searchableText = searchableText.toLowerCase();

            return searchableText.contains(keyword);
        }

        return true;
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

                String fb = e.optString("feedback", "");
                String img = e.optString("image", "");
                String status = e.optString("status", StatsStore.STATUS_SUBMITTED);
                String user = e.optString("username", "Unknown User");
                String submittedAt = e.optString("submittedAt", "No date");
                String priority = StatsStore.getPriorityLevel(e);
                String sentiment = StatsStore.getSentimentLabel(fb);
                String pollAnswer = e.optString("pollAnswer", "N/A");

                list.add(new Entry(fb, img, status, user, submittedAt, priority, sentiment, pollAnswer));
            }
        }

        JSONArray oldFb = item.optJSONArray("feedback");

        if (oldFb != null && oldFb.length() > 0) {
            for (int i = 0; i < oldFb.length(); i++) {
                String fb = oldFb.optString(i, "");

                if (fb == null) {
                    fb = "";
                }

                if (!fb.trim().isEmpty()) {
                    list.add(new Entry(
                            fb,
                            "",
                            StatsStore.STATUS_SUBMITTED,
                            "Unknown User",
                            "No date",
                            StatsStore.PRIORITY_LOW,
                            StatsStore.getSentimentLabel(fb),
                            "N/A"
                    ));
                }
            }
        }

        return list;
    }

    private ImageView createThumbFromBase64(String imageBase64) {
        try {
            byte[] bytes = Base64.decode(imageBase64, Base64.DEFAULT);
            Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);

            if (bmp == null) {
                return null;
            }

            ImageView img = new ImageView(this);
            img.setImageBitmap(bmp);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(120)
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