package com.alertmate.safety;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class SOSCaller {

    static String emergencyNumber = "91XXXXXXXXXX"; // Replace

    public static void startAutoCall(Context context) {

        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + emergencyNumber));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        context.startActivity(intent);
    }
}
