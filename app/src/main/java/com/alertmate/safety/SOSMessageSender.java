package com.alertmate.safety;

import android.content.Context;
import android.telephony.SmsManager;
import android.util.Log;

public class SOSMessageSender {

    public static void sendLocationSMS(Context context, String mapLink) {

        try {
            SmsManager sms = SmsManager.getDefault();

            String phoneNumber = "9876543210"; // ✅ Replace with guardian

            String message =
                    "🚨 ALERTMATE SOS!\n\n📍 Live Location:\n" + mapLink;

            sms.sendTextMessage(
                    phoneNumber,
                    null,
                    message,
                    null,
                    null
            );

            Log.d("SMS_SENT", "✅ Location SMS Sent");

        } catch (Exception e) {
            Log.e("SMS_ERROR", "❌ Failed: " + e.getMessage());
        }
    }
}
