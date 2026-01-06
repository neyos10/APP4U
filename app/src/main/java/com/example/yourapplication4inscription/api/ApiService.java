package com.example.yourapplication4inscription.api;

import com.example.yourapplication4inscription.models.ApiResponse;
import com.example.yourapplication4inscription.models.ApplicationStatus;
import com.example.yourapplication4inscription.models.User;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

/**
 * Retrofit API Service Interface
 */
public interface ApiService {
    
    @FormUrlEncoded
    @POST("register")
    Call<ApiResponse<User>> register(
        @Field("name") String name,
        @Field("email") String email,
        @Field("password") String password
    );

    @FormUrlEncoded
    @POST("login")
    Call<ApiResponse<User>> login(
        @Field("email") String email,
        @Field("password") String password
    );

    @Multipart
    @POST("upload-bac")
    Call<ApiResponse<String>> uploadBac(
        @Header("Authorization") String token,
        @Part MultipartBody.Part file
    );

    @Multipart
    @POST("upload-cin")
    Call<ApiResponse<String>> uploadCin(
        @Header("Authorization") String token,
        @Part MultipartBody.Part file
    );

    @GET("application-status")
    Call<ApiResponse<ApplicationStatus>> getStatus(
        @Header("Authorization") String token
    );
}
