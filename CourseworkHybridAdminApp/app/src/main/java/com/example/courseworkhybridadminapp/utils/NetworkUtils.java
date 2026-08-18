package com.example.courseworkhybridadminapp.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

/**
 * Utility class for checking network connectivity status.
 * Uses NetworkCapabilities (API 23+) instead of the deprecated NetworkInfo class.
 */
public class NetworkUtils {

    /**
     * Checks if the device is currently connected to the Internet.
     * Supports WiFi, Cellular Data (Mobile Data), and Ethernet.
     *
     * @param context The Context of the Activity or Service calling this method
     * @return true if an Internet connection is available, false if offline
     */
    public static boolean isConnected(Context context) {
        // ConnectivityManager: System service that manages network connections
        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) return false;

        // Retrieve the currently active network
        Network activeNetwork = cm.getActiveNetwork();
        if (activeNetwork == null) return false;

        // NetworkCapabilities: Used to check the specific capabilities of the active network
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(activeNetwork);
        if (capabilities == null) return false;

        // Check for specific transport types to confirm Internet access
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
    }
}