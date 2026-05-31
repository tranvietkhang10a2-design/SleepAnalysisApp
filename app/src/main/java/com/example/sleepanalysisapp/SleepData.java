package com.example.sleepanalysisapp;

public class SleepData {

    public String date;

    public int deepSleep;

    public int lightSleep;

    public int snore;

    public int talking;

    public int score;
    public long timestamp;
    public SleepData() {

    }

    public SleepData(

            String date,

            int deepSleep,

            int lightSleep,

            int snore,

            int talking,

            int score
    ) {

        this.date = date;

        this.deepSleep = deepSleep;

        this.lightSleep = lightSleep;

        this.snore = snore;

        this.talking = talking;

        this.score = score;
    }
}