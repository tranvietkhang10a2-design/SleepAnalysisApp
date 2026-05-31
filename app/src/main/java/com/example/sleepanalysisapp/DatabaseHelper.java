package com.example.sleepanalysisapp;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DatabaseHelper {

    private DatabaseReference databaseReference;

    public DatabaseHelper() {

        databaseReference =
                FirebaseDatabase
                        .getInstance()
                        .getReference("SleepData");
    }

    public void saveSleepData(

            String date,

            int deepSleep,

            int lightSleep,

            int snore,

            int talking,

            int score
    ) {

        SleepData sleepData =
                new SleepData(date, deepSleep, lightSleep, snore, talking, score);

        databaseReference
                .push()
                .setValue(sleepData);
    }
}