package com.example.taskperf1;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class HomeActivity extends AppCompatActivity {

    Spinner spService;

    TextView tvTitle, tvSubtitle, tvServiceLabel, tvOtherLabel, tvRateLabel, tvRateHelp;
    TextView tvPollLabel, tvFeedbackLabel, tvSidebarName, tvSidebarUsername;

    EditText etOtherService, etFeedback;

    RadioGroup rgRate, rgPoll;
    RadioButton rbPoll1, rbPoll2, rbPoll3, rbPoll4, rbPoll5;

    Button btnMenu, btnCloseSidebar, btnProfile, btnLanguage, btnPersonalInfo, btnDarkMode, btnLogout;
    Button btnUploadImage, btnSubmit, btnViewTotals;
    Button btnMyReports;

    LinearLayout sidebar;

    ImageView imgPreview;

    Uri selectedImageUri = null;
    String username = "User";

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imgPreview.setImageURI(uri);
                    imgPreview.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        username = getIntent().getStringExtra(MainActivity.EXTRA_MESSAGE);

        if (username == null || username.trim().isEmpty()) {
            username = AuthStore.getCurrentUser(this);
        }

        if (username == null || username.trim().isEmpty()) {
            username = "User";
        }

        AuthStore.setCurrentUser(this, username);

        tvTitle = findViewById(R.id.tvTitle);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        tvServiceLabel = findViewById(R.id.tvServiceLabel);
        tvOtherLabel = findViewById(R.id.tvOtherLabel);
        tvRateLabel = findViewById(R.id.tvRateLabel);
        tvRateHelp = findViewById(R.id.tvRateHelp);
        tvPollLabel = findViewById(R.id.tvPollLabel);
        tvFeedbackLabel = findViewById(R.id.tvFeedbackLabel);
        tvSidebarName = findViewById(R.id.tvSidebarName);
        tvSidebarUsername = findViewById(R.id.tvSidebarUsername);

        spService = findViewById(R.id.spService);
        etOtherService = findViewById(R.id.etOtherService);
        etFeedback = findViewById(R.id.etFeedback);

        rgRate = findViewById(R.id.rgRate);
        rgPoll = findViewById(R.id.rgPoll);

        rbPoll1 = findViewById(R.id.rbPoll1);
        rbPoll2 = findViewById(R.id.rbPoll2);
        rbPoll3 = findViewById(R.id.rbPoll3);
        rbPoll4 = findViewById(R.id.rbPoll4);
        rbPoll5 = findViewById(R.id.rbPoll5);

        btnMenu = findViewById(R.id.btnMenu);
        btnCloseSidebar = findViewById(R.id.btnCloseSidebar);
        btnProfile = findViewById(R.id.btnProfile);
        btnLanguage = findViewById(R.id.btnLanguage);
        btnPersonalInfo = findViewById(R.id.btnPersonalInfo);
        btnDarkMode = findViewById(R.id.btnDarkMode);
        btnLogout = findViewById(R.id.btnLogout);

        btnUploadImage = findViewById(R.id.btnUploadImage);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnViewTotals = findViewById(R.id.btnViewTotals);

        sidebar = findViewById(R.id.sidebar);
        imgPreview = findViewById(R.id.imgPreview);

        addMyReportsButton();

        setupTexts();
        setupSidebarInfo();
        setupSpinner();
        styleButtons();

        btnMenu.setOnClickListener(v -> sidebar.setVisibility(View.VISIBLE));
        btnCloseSidebar.setOnClickListener(v -> sidebar.setVisibility(View.GONE));

        btnProfile.setOnClickListener(v -> {
            sidebar.setVisibility(View.GONE);
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
        });

        btnLanguage.setOnClickListener(v -> {
            sidebar.setVisibility(View.GONE);
            Intent intent = new Intent(HomeActivity.this, LanguageActivity.class);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
        });

        btnPersonalInfo.setOnClickListener(v -> {
            sidebar.setVisibility(View.GONE);
            Intent intent = new Intent(HomeActivity.this, PersonalInfoActivity.class);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
        });

        btnMyReports.setOnClickListener(v -> {
            sidebar.setVisibility(View.GONE);
            Intent intent = new Intent(HomeActivity.this, MyReportsActivity.class);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
        });

        btnDarkMode.setOnClickListener(v -> {
            boolean now = !AccessibilityHelper.isDarkModeEnabled(this);
            AccessibilityHelper.setDarkModeEnabled(this, now);
            Toast.makeText(this, now ? "Dark mode enabled" : "Dark mode disabled", Toast.LENGTH_SHORT).show();
            recreate();
        });

        btnLogout.setOnClickListener(v -> {
            AuthStore.clearCurrentUser(this);

            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnUploadImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btnViewTotals.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ScoresActivity.class);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
        });

        btnSubmit.setOnClickListener(v -> submitFeedback());

        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }

    private void addMyReportsButton() {
        btnMyReports = new Button(this);
        btnMyReports.setText("📋 My Reports");

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(48)
        );

        lp.setMargins(0, dpToPx(10), 0, 0);
        btnMyReports.setLayoutParams(lp);

        styleSidebarButton(btnMyReports);

        int insertIndex = sidebar.indexOfChild(btnProfile) + 1;
        sidebar.addView(btnMyReports, insertIndex);
    }

    private void styleButtons() {
        styleSidebarButton(btnProfile);
        styleSidebarButton(btnLanguage);
        styleSidebarButton(btnPersonalInfo);
        styleSidebarButton(btnDarkMode);
        styleSidebarButton(btnLogout);

        if (btnMyReports != null) {
            styleSidebarButton(btnMyReports);
        }

        stylePrimaryButton(btnSubmit);
        styleSecondaryButton(btnUploadImage);
        styleSecondaryButton(btnViewTotals);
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

    @Override
    protected void onResume() {
        super.onResume();
        setupTexts();
        setupSidebarInfo();
        styleButtons();

        if (spService != null && spService.getSelectedItem() != null) {
            updatePollTexts(spService.getSelectedItem().toString());
        }
    }

    private void setupSidebarInfo() {
        String fullName = AuthStore.getFullName(this, username);

        if (fullName.trim().isEmpty()) {
            fullName = "Community User";
        }

        tvSidebarName.setText(fullName);
        tvSidebarUsername.setText("@" + username);

        if (AccessibilityHelper.isDarkModeEnabled(this)) {
            btnDarkMode.setText(AppText.lightMode(this));
        } else {
            btnDarkMode.setText(AppText.darkMode(this));
        }
    }

    private void setupTexts() {
        tvTitle.setText("Community Score");
        tvSubtitle.setText("Rate • Poll • Feedback");

        tvServiceLabel.setText(AppText.chooseService(this));
        tvOtherLabel.setText(AppText.otherService(this));
        etOtherService.setHint(AppText.otherHint(this));

        tvRateLabel.setText(AppText.rateService(this));
        tvRateHelp.setText(AppText.rateHelp(this));

        tvFeedbackLabel.setText(AppText.feedbackLabel(this));
        etFeedback.setHint(AppText.feedbackHint(this));

        btnUploadImage.setText(AppText.uploadImage(this));
        btnSubmit.setText(AppText.submit(this));
        btnViewTotals.setText(AppText.viewTotals(this));

        btnProfile.setText(AppText.profile(this));
        btnLanguage.setText(AppText.language(this));
        btnPersonalInfo.setText(AppText.personalInfo(this));
        btnLogout.setText(AppText.logout(this));

        if (btnMyReports != null) {
            btnMyReports.setText("📋 My Reports");
        }
    }

    private void setupSpinner() {
        String[] services = {
                "Garbage Collection",
                "Street Lighting",
                "Health Center",
                "Barangay Clearance",
                "Others"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                services
        );

        spService.setAdapter(adapter);

        spService.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String service = parent.getItemAtPosition(position).toString();

                rgPoll.clearCheck();

                if (service.equals("Others")) {
                    tvOtherLabel.setVisibility(View.VISIBLE);
                    etOtherService.setVisibility(View.VISIBLE);
                    tvPollLabel.setVisibility(View.GONE);
                    rgPoll.setVisibility(View.GONE);
                    return;
                }

                tvOtherLabel.setVisibility(View.GONE);
                etOtherService.setVisibility(View.GONE);
                tvPollLabel.setVisibility(View.VISIBLE);
                rgPoll.setVisibility(View.VISIBLE);

                updatePollTexts(service);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void updatePollTexts(String service) {
        boolean fil = AccessibilityHelper.isFilipino(this);

        if (service.equals("Street Lighting")) {
            if (fil) {
                tvPollLabel.setText("Poll: Kumusta ang liwanag ng streetlight?");
                rbPoll1.setText("Masyadong madilim");
                rbPoll2.setText("Medyo madilim");
                rbPoll3.setText("Sakto lang");
                rbPoll4.setText("Maliwanag");
                rbPoll5.setText("Masyadong maliwanag");
            } else {
                tvPollLabel.setText("Poll: How is the streetlight brightness?");
                rbPoll1.setText("Too dim");
                rbPoll2.setText("Slightly dim");
                rbPoll3.setText("Neutral");
                rbPoll4.setText("Bright");
                rbPoll5.setText("Too bright");
            }

        } else if (service.equals("Garbage Collection")) {
            if (fil) {
                tvPollLabel.setText("Poll: Kumusta ang schedule ng garbage collection?");
                rbPoll1.setText("Laging nasa oras");
                rbPoll2.setText("Kadalasang nasa oras");
                rbPoll3.setText("Minsan nahuhuli");
                rbPoll4.setText("Madalas nahuhuli");
                rbPoll5.setText("Laging nahuhuli");
            } else {
                tvPollLabel.setText("Poll: How was the garbage collection schedule?");
                rbPoll1.setText("Always on time");
                rbPoll2.setText("Mostly on time");
                rbPoll3.setText("Sometimes late");
                rbPoll4.setText("Often late");
                rbPoll5.setText("Always late");
            }

        } else if (service.equals("Health Center")) {
            if (fil) {
                tvPollLabel.setText("Poll: Kumusta ang waiting time sa health center?");
                rbPoll1.setText("Mabilis na mabilis");
                rbPoll2.setText("Mabilis");
                rbPoll3.setText("Sakto lang");
                rbPoll4.setText("Mabagal");
                rbPoll5.setText("Napakabagal");
            } else {
                tvPollLabel.setText("Poll: How was your waiting time at the health center?");
                rbPoll1.setText("Very fast");
                rbPoll2.setText("Fast");
                rbPoll3.setText("Average");
                rbPoll4.setText("Slow");
                rbPoll5.setText("Very slow");
            }

        } else if (service.equals("Barangay Clearance")) {
            if (fil) {
                tvPollLabel.setText("Poll: Kumusta ang processing time ng barangay clearance?");
                rbPoll1.setText("Napakabilis");
                rbPoll2.setText("Mabilis");
                rbPoll3.setText("Sakto lang");
                rbPoll4.setText("Mabagal");
                rbPoll5.setText("Napakabagal");
            } else {
                tvPollLabel.setText("Poll: How was the processing time for barangay clearance?");
                rbPoll1.setText("Very quick");
                rbPoll2.setText("Quick");
                rbPoll3.setText("Average");
                rbPoll4.setText("Slow");
                rbPoll5.setText("Very slow");
            }

        } else {
            if (fil) {
                tvPollLabel.setText("Poll: Gaano ka kasatisfied sa serbisyo?");
                rbPoll1.setText("Lubos na nasiyahan");
                rbPoll2.setText("Nasiyahan");
                rbPoll3.setText("Sakto lang");
                rbPoll4.setText("Hindi nasiyahan");
                rbPoll5.setText("Lubos na hindi nasiyahan");
            } else {
                tvPollLabel.setText("Poll: How satisfied are you with this service?");
                rbPoll1.setText("Very satisfied");
                rbPoll2.setText("Satisfied");
                rbPoll3.setText("Neutral");
                rbPoll4.setText("Dissatisfied");
                rbPoll5.setText("Very dissatisfied");
            }
        }
    }

    private void submitFeedback() {
        String service = spService.getSelectedItem().toString();

        int selectedRateId = rgRate.getCheckedRadioButtonId();

        if (selectedRateId == -1) {
            Toast.makeText(this, AppText.selectRating(this), Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton chosenRatingBtn = findViewById(selectedRateId);
        String ratingStr = chosenRatingBtn.getText().toString();

        String feedback = etFeedback.getText().toString().trim();

        if (feedback.isEmpty()) {
            etFeedback.setError(AppText.typeFeedback(this));
            etFeedback.requestFocus();
            return;
        }

        String otherServiceName = "";

        if (service.equals("Others")) {
            otherServiceName = etOtherService.getText().toString().trim();

            if (otherServiceName.isEmpty()) {
                etOtherService.setError(AppText.typeServiceName(this));
                etOtherService.requestFocus();
                return;
            }
        }

        String pollAnswer = "N/A";

        if (!service.equals("Others")) {
            int selectedPollId = rgPoll.getCheckedRadioButtonId();

            if (selectedPollId == -1) {
                Toast.makeText(this, AppText.answerPoll(this), Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton chosenPollBtn = findViewById(selectedPollId);
            pollAnswer = chosenPollBtn.getText().toString();
        }

        String imageBase64 = "";

        if (selectedImageUri != null) {
            try {
                InputStream inputStream = getContentResolver().openInputStream(selectedImageUri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);

                byte[] imageBytes = baos.toByteArray();
                imageBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        String imageStatus = selectedImageUri != null
                ? AppText.imageAttached(this)
                : AppText.noImage(this);

        String summary =
                AppText.submitted(this) + "\n" +
                        AppText.service(this) + ": " + service + "\n" +
                        (service.equals("Others") ? ("Other Service: " + otherServiceName + "\n") : "") +
                        AppText.rating(this) + ": " + ratingStr + "\n" +
                        AppText.poll(this) + ": " + pollAnswer + "\n" +
                        AppText.feedback(this) + ": " + feedback + "\n" +
                        "Status: " + StatsStore.STATUS_SUBMITTED + "\n" +
                        imageStatus;

        Toast.makeText(this, summary, Toast.LENGTH_LONG).show();

        StatsStore.addSubmission(
                HomeActivity.this,
                username,
                service,
                Integer.parseInt(ratingStr),
                pollAnswer,
                feedback,
                otherServiceName,
                imageBase64
        );

        resetForm();
    }

    private void resetForm() {
        spService.setSelection(0);
        rgRate.clearCheck();
        rgPoll.clearCheck();

        etFeedback.setText("");
        etOtherService.setText("");

        tvOtherLabel.setVisibility(View.GONE);
        etOtherService.setVisibility(View.GONE);

        tvPollLabel.setVisibility(View.VISIBLE);
        rgPoll.setVisibility(View.VISIBLE);

        selectedImageUri = null;
        imgPreview.setImageDrawable(null);
        imgPreview.setVisibility(View.GONE);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}