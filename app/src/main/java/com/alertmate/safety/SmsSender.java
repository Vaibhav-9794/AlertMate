package com.alertmate.safety;

import android.content.Context;
import android.content.SharedPreferences;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;

public class SmsSender {

    public static void sendSOSLocation(Context context, String locationLink) {

        // ✅ Load Saved Contacts from SharedPreferences
        SharedPreferences prefs =
                context.getSharedPreferences("AlertMatePrefs", Context.MODE_PRIVATE);

        String primary = prefs.getString("primary_contact", "");
        String secondary = prefs.getString("secondary_contact", "");

        if (primary.isEmpty()) {
            Toast.makeText(context,
                    "❌ No Emergency Contact Saved!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // ✅ SOS Message
        String message =
                "🚨 ALERTMATE SOS 🚨\n" +
                        "User is in danger!\n" +
                        "Live Location:\n" +
                        locationLink;

        try {

            SmsManager smsManager = SmsManager.getDefault();

            // ✅ Send SMS to Primary Contact
            smsManager.sendTextMessage(primary, null, message, null, null);
            Log.d("SOS_SMS", "✅ SMS Sent to Primary: " + primary);

            // ✅ Send SMS to Secondary Contact if exists
            if (!secondary.isEmpty()) {
                smsManager.sendTextMessage(secondary, null, message, null, null);
                Log.d("SOS_SMS", "✅ SMS Sent to Secondary: " + secondary);
            }

            Toast.makeText(context,
                    "✅ SOS SMS Sent Successfully!",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {

            Log.e("SOS_SMS", "❌ SMS Failed: " + e.getMessage());

            Toast.makeText(context,
                    "❌ SMS Failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }
}
