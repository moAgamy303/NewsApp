package com.agamy.newsapp

import okhttp3.Dns
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.Inet4Address
import java.net.InetAddress

object RetrofitClient {

    private val ipv4Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            return Dns.SYSTEM.lookup(hostname)
                .filterIsInstance<Inet4Address>()
        }
    }
    private val client = OkHttpClient.Builder()
        .dns(ipv4Dns)
        .build()

    val newsApi: NewsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.spaceflightnewsapi.net/v4/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NewsApi::class.java)
    }

}