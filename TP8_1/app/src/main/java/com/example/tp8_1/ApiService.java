package com.example.tp8_1;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("register.php")
    Call<ServerResponse> registerUser(@Body User user);

    @POST("login.php")
    Call<ServerResponse> getUser(@Body LoginRequest loginRequest);
}