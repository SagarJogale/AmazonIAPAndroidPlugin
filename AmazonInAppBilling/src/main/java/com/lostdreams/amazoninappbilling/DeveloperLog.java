package com.lostdreams.amazoninappbilling;

import android.util.Log;

public class DeveloperLog {
    private static String TAG = "AMAZON_IAP";

    private static boolean m_LogsEnabled = false;

    public static void EnableLogs(){
        m_LogsEnabled = true;
    }

    public static void Log(String log) {
        if (m_LogsEnabled) {
            Log.d(TAG, log);
        }
    }

}