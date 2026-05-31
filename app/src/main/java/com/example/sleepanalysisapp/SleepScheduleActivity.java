package com.example.sleepanalysisapp;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class SleepScheduleActivity
        extends AppCompatActivity {

    private TextView txtTime;

    private Button btnPick;
    private Button btnSave;

    private int hour;
    private int minute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_sleep_schedule);

        txtTime =
                findViewById(R.id.txtTime);

        btnPick =
                findViewById(R.id.btnPick);

        btnSave =
                findViewById(R.id.btnSave);

        btnPick.setOnClickListener(v -> {

            Calendar calendar =
                    Calendar.getInstance();

            hour =
                    calendar.get(Calendar.HOUR_OF_DAY);

            minute =
                    calendar.get(Calendar.MINUTE);

            TimePickerDialog dialog =
                    new TimePickerDialog(
                            this,
                            (view, hourOfDay, minute1) -> {

                                hour = hourOfDay;

                                minute = minute1;

                                String time =
                                        String.format(
                                                "%02d:%02d",
                                                hour,
                                                minute
                                        );

                                txtTime.setText(time);

                            },
                            hour,
                            minute,
                            true
                    );

            dialog.show();
        });

        btnSave.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "Đã lưu lịch ngủ: "
                            + txtTime.getText(),
                    Toast.LENGTH_LONG
            ).show();
        });
    }
}