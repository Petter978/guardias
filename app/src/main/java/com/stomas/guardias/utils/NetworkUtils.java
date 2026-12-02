package com.stomas.guardias.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

public class NetworkUtils {

    public static boolean hayConexion(Context context) {
        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) return false;

        Network redActiva = cm.getActiveNetwork();
        if (redActiva == null) return false;

        NetworkCapabilities capacidades = cm.getNetworkCapabilities(redActiva);
        if (capacidades == null) return false;

        return capacidades.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || capacidades.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || capacidades.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
    }
}