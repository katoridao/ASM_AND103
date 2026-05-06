package fpt.anhdhph.asm_and103_ph64276.services;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class GHNRequest {
    public final static String SHOPID = "2510048";

    public final static String TokenGHN = "e43da677-4739-11f0-9b81-222185cb68c8";
    private GHNService ghnService;

    public GHNRequest() {
        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();
        httpClient.addInterceptor(new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request request = chain.request().newBuilder()
                        .addHeader("ShopId", SHOPID)
                        .addHeader("Token", TokenGHN)
                        .build();

                return chain.proceed(request);
            }
        });

        ghnService = new Retrofit.Builder()
                .baseUrl(GHNService.GHN_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient.build())
                .build().create(GHNService.class);
    }

    public GHNService callAPI() {
        return ghnService;
    }
}
