package com.example.ruangku.network

import com.example.ruangku.data.model.BookingDetailResponse
import com.example.ruangku.data.model.BookingListResponse
import com.example.ruangku.data.model.BookingRequest
import com.example.ruangku.data.model.ReviewBookingRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface BookingApi {

    @GET("api/bookings/my-bookings")
    suspend fun getMyBookings(
        @Header("Authorization") token: String
    ): Response<BookingListResponse>

    @GET("api/bookings")
    suspend fun getAllBookings(
        @Header("Authorization") token: String
    ): Response<BookingListResponse>

    @GET("api/bookings/{id}")
    suspend fun getBookingById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<BookingDetailResponse>

    @POST("api/bookings")
    suspend fun createBooking(
        @Header("Authorization") token: String,
        @Body request: BookingRequest
    ): Response<BookingDetailResponse>

    @PUT("api/bookings/{id}")
    suspend fun updateBooking(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: BookingRequest
    ): Response<BookingDetailResponse>

    @PUT("api/bookings/{id}/cancel")
    suspend fun cancelBooking(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<BookingDetailResponse>

    @PUT("api/bookings/{id}/review")
    suspend fun reviewBooking(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: ReviewBookingRequest
    ): Response<BookingDetailResponse>
}
