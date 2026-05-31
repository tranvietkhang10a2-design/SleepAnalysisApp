package com.example.sleepanalysisapp;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.RadarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.RadarData;
import com.github.mikephil.charting.data.RadarDataSet;
import com.github.mikephil.charting.data.RadarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity
        implements SensorEventListener {

    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private MediaPlayer mediaPlayer;
    private MediaRecorder recorder;
    private AudioManager audioManager;

    private final Handler handler = new Handler();
    private Runnable runnable;

    private boolean isTracking = false;
    private boolean isRecording = false;

    private long sleepStartTime = 0;
    private long sleepEndTime = 0;

    private int time = 0;

    private int deepSleepCount = 0;
    private int lightSleepCount = 0;
    private int snoreCount = 0;
    private int talkingCount = 0;

    private SharedPreferences sharedPreferences;

    private TextView txtStatus;
    private TextView txtMovement;
    private TextView txtSnore;
    private TextView txtSleepResult;
    private TextView txtSnoreReport;
    private TextView txtAdvice;
    private TextView txtMusicStatus;
    private TextView txtSleepScore;
    private TextView txtSleepDuration;
    private TextView txtSchedule;

    private Button btnStartSleep;
    private Button btnStopSleep;
    private Button btnPlayMusic;
    private Button btnStopMusic;
    private Button btnSetSchedule;

    private Button btn1Day;
    private Button btn7Day;
    private Button btn14Day;
    private Button btn1Month;
    private Button btn6Month;
    private Button btn12Month;

    private Spinner spinnerMusic;
    private SeekBar seekVolume;
    private ProgressBar progressSleep;

    private ScrollView layoutHome;
    private ScrollView layoutTracking;
    private ScrollView layoutReport;
    private ScrollView layoutStatistics;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    private LineChart chart;
    private LineChart reportChart;
    private RadarChart radarChart;
    private BarChart barChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        databaseReference =
                FirebaseDatabase
                        .getInstance()
                        .getReference("SleepData");

        sharedPreferences =
                getSharedPreferences(
                        "SleepApp",
                        MODE_PRIVATE
                );

        txtStatus = findViewById(R.id.txtStatus);
        txtMovement = findViewById(R.id.txtMovement);
        txtSnore = findViewById(R.id.txtSnore);
        txtSleepResult = findViewById(R.id.txtSleepResult);
        txtSnoreReport = findViewById(R.id.txtSnoreReport);
        txtAdvice = findViewById(R.id.txtAdvice);
        txtMusicStatus = findViewById(R.id.txtMusicStatus);
        txtSleepScore = findViewById(R.id.txtSleepScore);
        txtSleepDuration = findViewById(R.id.txtSleepDuration);
        txtSchedule = findViewById(R.id.txtSchedule);

        btnStartSleep = findViewById(R.id.btnStartSleep);
        btnStopSleep = findViewById(R.id.btnStopSleep);
        btnPlayMusic = findViewById(R.id.btnPlayMusic);
        btnStopMusic = findViewById(R.id.btnStopMusic);
        btnSetSchedule = findViewById(R.id.btnSetSchedule);

        btn1Day = findViewById(R.id.btn1Day);
        btn7Day = findViewById(R.id.btn7Day);
        btn14Day = findViewById(R.id.btn14Day);
        btn1Month = findViewById(R.id.btn1Month);
        btn6Month = findViewById(R.id.btn6Month);
        btn12Month = findViewById(R.id.btn12Month);

        spinnerMusic = findViewById(R.id.spinnerMusic);
        seekVolume = findViewById(R.id.seekVolume);
        progressSleep = findViewById(R.id.progressSleep);

        layoutHome = findViewById(R.id.layoutHome);
        layoutTracking = findViewById(R.id.layoutTracking);
        layoutReport = findViewById(R.id.layoutReport);
        layoutStatistics = findViewById(R.id.layoutStatistics);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);

        chart = findViewById(R.id.chart);
        reportChart = findViewById(R.id.reportChart);
        radarChart = findViewById(R.id.radarChart);
        barChart = findViewById(R.id.barChart);

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle =
                new ActionBarDrawerToggle(
                        this,
                        drawerLayout,
                        toolbar,
                        0,
                        0
                );

        drawerLayout.addDrawerListener(toggle);

        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {

                showLayout(layoutHome);
            }

            else if (id == R.id.nav_tracking) {

                showLayout(layoutTracking);
            }

            else if (id == R.id.nav_report) {

                showLayout(layoutReport);

                showReport();
            }

            else if (id == R.id.nav_statistics) {

                showLayout(layoutStatistics);

                setupBarChart(1);
            }

            else if (id == R.id.nav_logout) {

                FirebaseAuth.getInstance().signOut();

                finish();

                Toast.makeText(
                        this,
                        "Đăng xuất thành công",
                        Toast.LENGTH_SHORT
                ).show();
            }

            drawerLayout.closeDrawers();

            return true;
        });

        sensorManager =
                (SensorManager)
                        getSystemService(SENSOR_SERVICE);

        if (sensorManager != null) {

            accelerometer =
                    sensorManager.getDefaultSensor(
                            Sensor.TYPE_ACCELEROMETER
                    );
        }

        setupChart(chart);
        setupChart(reportChart);

        String[] musicList = {
                "Rain",
                "Ocean",
                "Lullaby"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        musicList
                );

        spinnerMusic.setAdapter(adapter);

        spinnerMusic.setPopupBackgroundResource(
                android.R.color.white
        );

        audioManager =
                (AudioManager)
                        getSystemService(AUDIO_SERVICE);

        seekVolume.setMax(
                audioManager.getStreamMaxVolume(
                        AudioManager.STREAM_MUSIC
                )
        );

        seekVolume.setProgress(
                audioManager.getStreamVolume(
                        AudioManager.STREAM_MUSIC
                )
        );

        seekVolume.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser
                    ) {

                        audioManager.setStreamVolume(
                                AudioManager.STREAM_MUSIC,
                                progress,
                                0
                        );
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar
                    ) {

                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar
                    ) {

                    }
                }
        );

        btnStartSleep.setOnClickListener(v -> {

            sleepStartTime =
                    System.currentTimeMillis();

            startSleepTracking();
        });

        btnStopSleep.setOnClickListener(v -> {

            sleepEndTime =
                    System.currentTimeMillis();

            stopSleepTracking();
        });

        btnPlayMusic.setOnClickListener(v -> {

            playSelectedMusic();
        });

        btnStopMusic.setOnClickListener(v -> {

            stopMusic();
        });

        btnSetSchedule.setOnClickListener(v -> {

            openSleepSchedule();
        });

        btn1Day.setOnClickListener(v -> setupBarChart(1));
        btn7Day.setOnClickListener(v -> setupBarChart(7));
        btn14Day.setOnClickListener(v -> setupBarChart(14));
        btn1Month.setOnClickListener(v -> setupBarChart(30));
        btn6Month.setOnClickListener(v -> setupBarChart(180));
        btn12Month.setOnClickListener(v -> setupBarChart(365));

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
        ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.RECORD_AUDIO
                    },
                    1
            );
        }
    }

    private void startSleepTracking() {

        isTracking = true;

        deepSleepCount = 0;
        lightSleepCount = 0;
        snoreCount = 0;
        talkingCount = 0;

        txtStatus.setText(
                "😴 Đang theo dõi giấc ngủ"
        );

        startRecording();
    }

    private void stopSleepTracking() {

        isTracking = false;

        stopRecording();

        txtStatus.setText(
                "⏹ Đã dừng theo dõi"
        );

        showReport();

        saveSleepSessionToFirebase();
    }

    private void playSelectedMusic() {

        stopMusic();

        String selected =
                spinnerMusic.getSelectedItem()
                        .toString();

        int song = R.raw.rain;

        if (selected.equals("Ocean")) {

            song = R.raw.ocean;
        }

        else if (selected.equals("Lullaby")) {

            song = R.raw.lullaby;
        }

        mediaPlayer =
                MediaPlayer.create(this, song);

        mediaPlayer.setLooping(true);

        mediaPlayer.start();

        txtMusicStatus.setText(
                "🎵 Đang phát: " + selected
        );
    }

    private void stopMusic() {

        if (mediaPlayer != null) {

            mediaPlayer.stop();

            mediaPlayer.release();

            mediaPlayer = null;

            txtMusicStatus.setText(
                    "⏹ Đã dừng nhạc"
            );
        }
    }

    private void openSleepSchedule() {

        Calendar calendar = Calendar.getInstance();

        TimePickerDialog dialog =
                new TimePickerDialog(
                        this,
                        (view, hour, minute) -> {

                            String time =
                                    String.format(
                                            Locale.getDefault(),
                                            "%02d:%02d",
                                            hour,
                                            minute
                                    );

                            txtSchedule.setText(
                                    "🛌 Lịch ngủ: " + time
                            );

                            Toast.makeText(
                                    this,
                                    "Đã lưu lịch ngủ",
                                    Toast.LENGTH_SHORT
                            ).show();

                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        true
                );

        dialog.show();
    }

    private void showLayout(View view) {

        layoutHome.setVisibility(View.GONE);
        layoutTracking.setVisibility(View.GONE);
        layoutReport.setVisibility(View.GONE);
        layoutStatistics.setVisibility(View.GONE);

        view.setVisibility(View.VISIBLE);
    }

    private void setupChart(LineChart chartView) {

        ArrayList<Entry> entries =
                new ArrayList<>();

        LineDataSet dataSet =
                new LineDataSet(
                        entries,
                        "Sleep Movement"
                );

        dataSet.setColor(Color.CYAN);

        dataSet.setDrawCircles(false);

        LineData lineData =
                new LineData(dataSet);

        chartView.setData(lineData);

        chartView.getXAxis().setTextColor(Color.WHITE);
        chartView.getAxisLeft().setTextColor(Color.WHITE);
        chartView.getAxisRight().setTextColor(Color.WHITE);
        chartView.getLegend().setTextColor(Color.WHITE);

        Description description =
                new Description();

        description.setText("Biểu đồ giấc ngủ");

        description.setTextColor(Color.WHITE);

        chartView.setDescription(description);

        chartView.invalidate();
    }

    private void setupBarChart(int days) {

        ArrayList<BarEntry> entries =
                new ArrayList<>();

        entries.add(new BarEntry(0, deepSleepCount));
        entries.add(new BarEntry(1, lightSleepCount));
        entries.add(new BarEntry(2, snoreCount));
        entries.add(new BarEntry(3, talkingCount));

        BarDataSet set =
                new BarDataSet(
                        entries,
                        "Thống kê " + days + " ngày"
                );

        set.setColor(Color.CYAN);

        BarData data =
                new BarData(set);

        barChart.setData(data);

        String[] labels = {
                "Ngủ sâu",
                "Ngủ nhẹ",
                "Ngáy",
                "Nói mớ"
        };

        XAxis xAxis =
                barChart.getXAxis();

        xAxis.setValueFormatter(
                new IndexAxisValueFormatter(labels)
        );

        xAxis.setTextColor(Color.WHITE);

        barChart.getAxisLeft().setTextColor(Color.WHITE);
        barChart.getAxisRight().setTextColor(Color.WHITE);
        barChart.getLegend().setTextColor(Color.WHITE);

        barChart.invalidate();
    }

    private void setupRadarChart() {

        ArrayList<RadarEntry> entries =
                new ArrayList<>();

        entries.add(new RadarEntry(deepSleepCount));
        entries.add(new RadarEntry(lightSleepCount));
        entries.add(new RadarEntry(100 - snoreCount));
        entries.add(new RadarEntry(100 - talkingCount));

        RadarDataSet set =
                new RadarDataSet(
                        entries,
                        "Sleep Quality"
                );

        set.setColor(Color.CYAN);

        set.setDrawFilled(true);

        RadarData data =
                new RadarData(set);

        radarChart.setData(data);

        radarChart.getXAxis().setTextColor(Color.WHITE);
        radarChart.getYAxis().setTextColor(Color.WHITE);
        radarChart.getLegend().setTextColor(Color.WHITE);

        radarChart.invalidate();
    }

    private void showReport() {

        int score =
                100 - snoreCount - talkingCount;

        if (score < 0) {

            score = 0;
        }

        txtSleepScore.setText(
                score + " / 100"
        );

        progressSleep.setProgress(score);

        txtSnoreReport.setText(
                "😴 Ngủ sâu: " + deepSleepCount
                        + "\n🙂 Ngủ nhẹ: " + lightSleepCount
                        + "\n😪 Ngáy: " + snoreCount
                        + "\n🗣 Nói mớ: " + talkingCount
        );

        txtSleepDuration.setText(
                "🕒 Đã phân tích xong"
        );

        if (deepSleepCount > lightSleepCount) {

            txtSleepResult.setText(
                    "😴 Giấc ngủ tốt"
            );

            txtAdvice.setText(
                    "✅ Bạn ngủ khá sâu"
            );
        }

        else {

            txtSleepResult.setText(
                    "🙂 Giấc ngủ trung bình"
            );

            txtAdvice.setText(
                    "⚠ Hãy ngủ sớm hơn"
            );
        }

        reportChart.setData(chart.getData());

        reportChart.invalidate();

        setupRadarChart();
    }

    private void startRecording() {

        try {

            stopRecording();

            recorder = new MediaRecorder();

            recorder.setAudioSource(
                    MediaRecorder.AudioSource.MIC
            );

            recorder.setOutputFormat(
                    MediaRecorder.OutputFormat.THREE_GPP
            );

            recorder.setAudioEncoder(
                    MediaRecorder.AudioEncoder.AMR_NB
            );

            recorder.setOutputFile(
                    getCacheDir()
                            .getAbsolutePath()
                            + "/sleep.3gp"
            );

            recorder.prepare();

            recorder.start();

            isRecording = true;

            detectSnore();
        }

        catch (Exception e) {

            txtSnore.setText(
                    "❌ Mic Error"
            );
        }
    }

    private void detectSnore() {

        runnable = new Runnable() {

            @Override
            public void run() {

                if (recorder != null
                        && isRecording) {

                    int amplitude =
                            recorder.getMaxAmplitude();

                    if (amplitude > 12000
                            && amplitude < 20000) {

                        snoreCount++;

                        txtSnore.setText(
                                "😴 Có tiếng ngáy"
                        );
                    }

                    else if (amplitude >= 20000) {

                        talkingCount++;

                        txtSnore.setText(
                                "🗣 Có tiếng nói mớ"
                        );
                    }

                    else {

                        txtSnore.setText(
                                "😴 Ngủ yên tĩnh"
                        );
                    }

                    handler.postDelayed(
                            this,
                            1000
                    );
                }
            }
        };

        handler.post(runnable);
    }

    private void stopRecording() {

        try {

            if (recorder != null) {

                recorder.stop();

                recorder.release();

                recorder = null;
            }

            isRecording = false;
        }

        catch (Exception e) {

            e.printStackTrace();
        }
    }

    private void saveSleepSessionToFirebase() {

        int score =
                100 - snoreCount - talkingCount;

        if (score < 0) {

            score = 0;
        }

        String date =
                new SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                ).format(new Date());

        SleepData sleepData =
                new SleepData(
                        date,
                        deepSleepCount,
                        lightSleepCount,
                        snoreCount,
                        talkingCount,
                        score
                );

        String id =
                databaseReference.push().getKey();

        if (id != null) {

            databaseReference
                    .child(id)
                    .setValue(sleepData);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (!isTracking) {

            return;
        }

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        double movement =
                Math.sqrt(
                        x * x +
                                y * y +
                                z * z
                );

        txtMovement.setText(
                "📈 Chuyển động: "
                        + String.format(
                        "%.2f",
                        movement
                )
        );

        if (movement < 10.5) {

            txtStatus.setText(
                    "😴 Ngủ sâu"
            );

            deepSleepCount++;
        }

        else if (movement < 13) {

            txtStatus.setText(
                    "🙂 Ngủ nhẹ"
            );

            lightSleepCount++;
        }

        else {

            txtStatus.setText(
                    "⚠ Đang cử động"
            );
        }

        LineData data = chart.getData();

        if (data != null) {

            data.addEntry(
                    new Entry(
                            time,
                            (float) movement
                    ),
                    0
            );

            time++;

            data.notifyDataChanged();

            chart.notifyDataSetChanged();

            chart.invalidate();
        }
    }

    @Override
    public void onAccuracyChanged(
            Sensor sensor,
            int accuracy
    ) {

    }

    @Override
    protected void onResume() {

        super.onResume();

        if (accelerometer != null) {

            sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_NORMAL
            );
        }
    }

    @Override
    protected void onPause() {

        super.onPause();

        sensorManager.unregisterListener(this);

        stopRecording();

        stopMusic();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == 1) {

            if (grantResults.length > 0
                    && grantResults[0]
                    == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(
                        this,
                        "Đã cấp quyền micro",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
}