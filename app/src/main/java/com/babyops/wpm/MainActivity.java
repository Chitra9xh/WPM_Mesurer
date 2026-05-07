package com.babyops.wpm;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvWpm, tvAccuracy, tvPrompt, tvHistory, tvTopScores;
    private EditText etInput;
    private Button btnReset, btnSwitch, btnToggleLong;
    private GraphView graphView;

    private String[] shortPrompts = {
            "the quick brown fox jumps over the lazy dog",
            "programming is the art of telling another human what one wants",
            "simplicity is the ultimate sophistication",
            "stay hungry stay foolish",
            "code is like humor when you have to explain it it is bad",
            "clean code always looks like it was written by someone who cares",
            "it is not a bug it is an undocumented feature",
            "first solve the problem then write the code",
            "talk is cheap show me the code",
            "hello world is the first step of a long journey"
    };

    private String[] longPrompts = {
            "most good programmers do programming not because they expect to get paid or adulation by the public but because it is fun to program",
            "the best way to predict the future is to invent it and the best way to invent it is to start coding today and never look back at your failures",
            "software is a great combination between artistry and engineering and when you see a piece of code that is truly elegant it is like a work of art",
            "walking on water and developing software from a specification are easy if both are frozen so we must embrace change and iterate fast",
            "measuring programming progress by lines of code is like measuring aircraft building progress by weight it does not tell you the true story of quality"
    };

    private long startTime = 0;
    private boolean isTestRunning = false;
    private String currentPrompt;
    private boolean useLongPrompts = false;
    private List<Integer> wpmDataPoints = new ArrayList<>();
    private long lastDataPointTime = 0;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    scheduleReminder(this);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvWpm = findViewById(R.id.tvWpm);
        tvAccuracy = findViewById(R.id.tvAccuracy);
        tvPrompt = findViewById(R.id.tvPrompt);
        tvHistory = findViewById(R.id.tvHistory);
        tvTopScores = findViewById(R.id.tvTopScores);
        etInput = findViewById(R.id.etInput);
        btnReset = findViewById(R.id.btnReset);
        btnSwitch = findViewById(R.id.btnSwitch);
        btnToggleLong = findViewById(R.id.btnToggleLong);
        graphView = findViewById(R.id.graphView);

        resetTest();
        loadScores();
        checkNotificationPermission();

        etInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isTestRunning && s.length() > 0) {
                    startTime = System.currentTimeMillis();
                    lastDataPointTime = startTime;
                    isTestRunning = true;
                    wpmDataPoints.clear();
                    wpmDataPoints.add(0);
                }

                if (isTestRunning) {
                    updateStats(s.toString());
                    
                    long now = System.currentTimeMillis();
                    if (now - lastDataPointTime >= 1000) {
                        recordDataPoint(s.toString());
                        lastDataPointTime = now;
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.toString().equals(currentPrompt)) {
                    isTestRunning = false;
                    etInput.setEnabled(false);
                    saveScore(calculateWpm(s.toString()));
                }
            }
        });

        btnReset.setOnClickListener(v -> resetTest());
        btnSwitch.setOnClickListener(v -> resetTest());
        btnToggleLong.setOnClickListener(v -> {
            useLongPrompts = !useLongPrompts;
            btnToggleLong.setText(useLongPrompts ? "Long" : "Short");
            resetTest();
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED) {
                scheduleReminder(this);
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            scheduleReminder(this);
        }
    }

    public static void scheduleReminder(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Set to 10:00 AM
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(Calendar.HOUR_OF_DAY, 10);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        // If time has already passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        if (alarmManager != null) {
            alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, 
                    calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pendingIntent);
        }
    }

    private void resetTest() {
        String[] pool = useLongPrompts ? longPrompts : shortPrompts;
        currentPrompt = pool[new Random().nextInt(pool.length)];
        updatePromptDisplay("");
        etInput.setText("");
        etInput.setEnabled(true);
        etInput.requestFocus();
        tvWpm.setText("WPM: 0");
        tvAccuracy.setText("ACC: 100%");
        isTestRunning = false;
        startTime = 0;
        wpmDataPoints.clear();
        graphView.setData(wpmDataPoints);
    }

    private int calculateWpm(String input) {
        if (startTime == 0) return 0;
        long currentTime = System.currentTimeMillis();
        double timeElapsedMinutes = (currentTime - startTime) / 60000.0;
        if (timeElapsedMinutes <= 0.001) return 0;

        int correctChars = 0;
        for (int i = 0; i < Math.min(input.length(), currentPrompt.length()); i++) {
            if (input.charAt(i) == currentPrompt.charAt(i)) {
                correctChars++;
            }
        }
        return (int) ((correctChars / 5.0) / timeElapsedMinutes);
    }

    private void updateStats(String input) {
        int wpm = calculateWpm(input);
        tvWpm.setText("WPM: " + wpm);

        if (input.length() > 0) {
            int correctChars = 0;
            for (int i = 0; i < Math.min(input.length(), currentPrompt.length()); i++) {
                if (input.charAt(i) == currentPrompt.charAt(i)) {
                    correctChars++;
                }
            }
            int accuracy = (int) ((correctChars / (double) input.length()) * 100);
            tvAccuracy.setText("ACC: " + accuracy + "%");
        }
        
        updatePromptDisplay(input);
    }

    private void recordDataPoint(String input) {
        int wpm = calculateWpm(input);
        wpmDataPoints.add(wpm);
        graphView.setData(wpmDataPoints);
    }

    private void updatePromptDisplay(String input) {
        SpannableString spannable = new SpannableString(currentPrompt);
        for (int i = 0; i < currentPrompt.length(); i++) {
            int color;
            if (i < input.length()) {
                color = (input.charAt(i) == currentPrompt.charAt(i)) ? Color.parseColor("#c9d1d9") : Color.parseColor("#f85149");
            } else {
                color = Color.parseColor("#484f58");
            }
            spannable.setSpan(new ForegroundColorSpan(color), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvPrompt.setText(spannable);
    }

    private void saveScore(int wpm) {
        SharedPreferences prefs = getSharedPreferences("WPM_SCORES", MODE_PRIVATE);
        
        // History
        String historyStr = prefs.getString("history", "");
        List<String> history = new ArrayList<>();
        if (!historyStr.isEmpty()) Collections.addAll(history, historyStr.split(","));
        history.add(0, String.valueOf(wpm));
        if (history.size() > 3) history = history.subList(0, 3);
        prefs.edit().putString("history", TextUtils.join(",", history)).apply();

        // Top Scores
        String topStr = prefs.getString("top", "");
        List<Integer> tops = new ArrayList<>();
        if (!topStr.isEmpty()) {
            for (String s : topStr.split(",")) tops.add(Integer.parseInt(s));
        }
        tops.add(wpm);
        Collections.sort(tops, Collections.reverseOrder());
        if (tops.size() > 5) tops = tops.subList(0, 5);
        List<String> topsStrList = new ArrayList<>();
        for (Integer i : tops) topsStrList.add(String.valueOf(i));
        prefs.edit().putString("top", TextUtils.join(",", topsStrList)).apply();

        loadScores();
    }

    private void loadScores() {
        SharedPreferences prefs = getSharedPreferences("WPM_SCORES", MODE_PRIVATE);
        String history = prefs.getString("history", "-").replace(",", "\n");
        String top = prefs.getString("top", "-").replace(",", "\n");
        tvHistory.setText(history.equals("-") ? "-" : history);
        tvTopScores.setText(top.equals("-") ? "-" : top);
    }
}
