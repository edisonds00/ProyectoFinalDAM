package com.practicas.proyectofinal.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // -- IMPORTANT --
    // The IP address must be the one of your local network, NOT localhost or 127.0.0.1
    // because the Android emulator runs in its own virtual network.
    private static final String BASE_URL = "http://localhost/";

    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
