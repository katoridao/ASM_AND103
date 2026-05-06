package fpt.anhdhph.asm_and103_ph64276.services;

import java.util.ArrayList;

import fpt.anhdhph.asm_and103_ph64276.models.District;
import fpt.anhdhph.asm_and103_ph64276.models.DistrictRequest;
import fpt.anhdhph.asm_and103_ph64276.models.Province;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.models.Ward;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface GHNService {
    public static String GHN_URL = "https://dev-online-gateway.ghn.vn/";

    // Get province
    @GET("shiip/public-api/master-data/province")
    Call<ResponseData<ArrayList<Province>>> getProvince();

    // Get district
    @GET("shiip/public-api/master-data/district")
    Call<ResponseData<ArrayList<District>>> getDistrict(@Body DistrictRequest districtRequest);

    // Get ward
    @GET("shiip/public-api/master-data/ward?district_id")
    Call<ResponseData<ArrayList<Ward>>> getWard(@Query("district_id") int districtID);
}
