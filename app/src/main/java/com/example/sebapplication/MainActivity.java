package com.example.sebapplication;

import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // Punteggi
    int scoreHome = 0;
    int scoreAway = 0;

    // Cronometro
    int seconds = 600;
    int quarter = 1;
    boolean isRunning = false;
    boolean isTimeout = false;

    // Falli
    int foulsHome = 0;
    int foulsAway = 0;

    // Timeout
    int timeoutHome = 3;
    int timeoutAway = 3;

    Handler handler = new Handler();

    ArrayList<String> events = new ArrayList<>();

    TextView txtHomeScore;
    TextView txtAwayScore;
    TextView txtTimer;
    TextView txtQuarter;
    TextView txtHomeFouls;
    TextView txtAwayFouls;
    TextView txtHomeTimeout;
    TextView txtAwayTimeout;
    TextView txtEvents;

    Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Collegamento componenti
        txtHomeScore = findViewById(R.id.txtHomeScore);
        txtAwayScore = findViewById(R.id.txtAwayScore);
        txtTimer = findViewById(R.id.txtTimer);
        txtQuarter = findViewById(R.id.txtQuarter);

        txtHomeFouls = findViewById(R.id.txtHomeFouls);
        txtAwayFouls = findViewById(R.id.txtAwayFouls);

        txtHomeTimeout = findViewById(R.id.txtHomeTimeout);
        txtAwayTimeout = findViewById(R.id.txtAwayTimeout);

        txtEvents = findViewById(R.id.txtEvents);

        // Pulsanti
        Button btnHome1 = findViewById(R.id.btnHome1);
        Button btnHome2 = findViewById(R.id.btnHome2);
        Button btnHome3 = findViewById(R.id.btnHome3);

        Button btnAway1 = findViewById(R.id.btnAway1);
        Button btnAway2 = findViewById(R.id.btnAway2);
        Button btnAway3 = findViewById(R.id.btnAway3);

        Button btnStart = findViewById(R.id.btnStart);
        Button btnPause = findViewById(R.id.btnPause);
        Button btnReset = findViewById(R.id.btnReset);

        Button btnHomeFoul = findViewById(R.id.btnHomeFoul);
        Button btnAwayFoul = findViewById(R.id.btnAwayFoul);

        Button btnHomeTimeout = findViewById(R.id.btnHomeTimeout);
        Button btnAwayTimeout = findViewById(R.id.btnAwayTimeout);

        Button btnNextQuarter = findViewById(R.id.btnNextQuarter);

        // Punti Rangers
        btnHome1.setOnClickListener(v -> addPoints(true, 1));
        btnHome2.setOnClickListener(v -> addPoints(true, 2));
        btnHome3.setOnClickListener(v -> addPoints(true, 3));

        // Punti Dragons
        btnAway1.setOnClickListener(v -> addPoints(false, 1));
        btnAway2.setOnClickListener(v -> addPoints(false, 2));
        btnAway3.setOnClickListener(v -> addPoints(false, 3));

        // Cronometro
        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnReset.setOnClickListener(v -> resetTimer());

        // Falli
        btnHomeFoul.setOnClickListener(v -> addFoul(true));
        btnAwayFoul.setOnClickListener(v -> addFoul(false));

        // Timeout
        btnHomeTimeout.setOnClickListener(v -> addTimeout(true));
        btnAwayTimeout.setOnClickListener(v -> addTimeout(false));

        // Quarto successivo
        btnNextQuarter.setOnClickListener(v -> nextQuarter());

        updateUI();
    }
    private void addPoints(boolean home, int points) {

        if (isTimeout) {
            addEvent("Impossibile assegnare punti durante il timeout");
            return;
        }

        if (!isRunning && (points == 2 || points == 3)) {
            addEvent("Timer fermo: impossibile assegnare 2 o 3 punti");
            return;
        }

        if (home) {
            scoreHome += points;
            addEvent("Knights +" + points + " punti");
        } else {
            scoreAway += points;
            addEvent("Sangio +" + points + " punti");
        }

        updateUI();
    }
    private void startTimer() {

        if (isRunning || seconds <= 0){
            return;
        }

        isRunning = true;
        isTimeout = false;

        timerRunnable = new Runnable() {
            @Override
            public void run() {

                if (isRunning && seconds > 0) {
                    seconds--;
                    updateTimer();

                    handler.postDelayed(this, 1000);

                } else {
                    isRunning = false;
                }
            }
        };

        handler.post(timerRunnable);
    }
    private void pauseTimer() {
        isRunning = false;
        handler.removeCallbacks(timerRunnable);
    }
    private void resetTimer() {
        pauseTimer();
        isTimeout = false;
        seconds = 600;
        updateTimer();
    }
    private void updateTimer() {

        int minutes = seconds / 60;
        int sec = seconds % 60;

        String time = String.format("%02d:%02d", minutes, sec);

        txtTimer.setText(time);
    }
    private void addFoul(boolean home) {

        if (home) {
            if (foulsHome < 5) {
                foulsHome++;
                addEvent("Fallo Knights");
            } else {
                addEvent("Knights: limite 5 falli raggiunto");
            }
        } else {
            if (foulsAway < 5) {
                foulsAway++;
                addEvent("Fallo Sangio");
            } else {
                addEvent("Sangio: limite 5 falli raggiunto");
            }
        }

        updateUI();
    }
    private void addTimeout(boolean home) {

        if (home) {
            if (timeoutHome > 0) {
                timeoutHome--;
                pauseTimer();
                isTimeout = true;
                addEvent("Timeout Knights");
            } else {
                addEvent("Timeout Knights esauriti");
            }
        } else {
            if (timeoutAway > 0) {
                timeoutAway--;
                pauseTimer();
                isTimeout = true;
                addEvent("Timeout Sangio");
            } else {
                addEvent("Timeout Sangio esauriti");
            }
        }

        updateUI();
    }
    private void nextQuarter() {

        if (quarter < 4) {

            pauseTimer();
            isTimeout = false;

            quarter++;
            seconds = 600;
            foulsHome = 0;
            foulsAway = 0;

            addEvent("Inizio " + quarter + "° quarto (Falli resettati)");

            updateUI();
        }
    }
    private void addEvent(String event) {
        events.add(0, event);

        updateEvents();
    }
    private void updateEvents() {

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < Math.min(events.size(), 10); i++) {
            builder.append("• ").append(events.get(i)).append("\n");
        }

        txtEvents.setText(builder.toString());
    }
    private void updateUI() {

        txtHomeScore.setText(String.valueOf(scoreHome));
        txtAwayScore.setText(String.valueOf(scoreAway));

        txtQuarter.setText(quarter + "° QUARTO");

        txtHomeFouls.setText("Falli: " + foulsHome);
        txtAwayFouls.setText("Falli: " + foulsAway);

        txtHomeTimeout.setText("Timeout: " + timeoutHome);
        txtAwayTimeout.setText("Timeout: " + timeoutAway);

        updateTimer();
        updateEvents();
    }

    @Override
    protected void onDestroy() {
        pauseTimer();
        super.onDestroy();
    }
}