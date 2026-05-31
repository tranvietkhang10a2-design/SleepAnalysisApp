package com.example.sleepanalysisapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class SleepStartReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        Intent i = new Intent(context, MainActivity.class);

        i.putExtra("autoStart", true);

        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        context.startActivity(i);
    }
}