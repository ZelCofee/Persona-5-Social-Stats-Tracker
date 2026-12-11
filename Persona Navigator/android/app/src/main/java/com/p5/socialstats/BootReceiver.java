package com.p5.socialstats;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Reagenda os lembretes depois de reiniciar o aparelho (alarmes são apagados no reboot). */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        ReminderScheduler.reschedule(ctx);
    }
}
