package fpt.anhdhph.asm_and103_ph64276.screens;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.models.District;
import fpt.anhdhph.asm_and103_ph64276.models.DistrictRequest;
import fpt.anhdhph.asm_and103_ph64276.models.Province;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.models.Ward;
import fpt.anhdhph.asm_and103_ph64276.services.GHNRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocationActivity extends AppCompatActivity {

    private GHNRequest ghnRequest;
    private Spinner spProvince, spDistrict, spWard;
    private EditText edtAddress;
    private Button btnNext;

    private ArrayList<Province> provinceList = new ArrayList<>();
    private ArrayList<District> districtList = new ArrayList<>();
    private ArrayList<Ward> wardList = new ArrayList<>();

    private int selectedProvinceID = 0;
    private int selectedDistrictID = 0;
    private String selectedWardCode = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);

        spProvince = findViewById(R.id.spProvince);
        spDistrict = findViewById(R.id.spDistrict);
        spWard = findViewById(R.id.spWard);
        edtAddress = findViewById(R.id.edtAddress);
        btnNext = findViewById(R.id.btnNext);

        ghnRequest = new GHNRequest();

        loadProvinces();

        spProvince.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Province selectedProvince = provinceList.get(position);
                selectedProvinceID = selectedProvince.getProvinceID();
                loadDistricts(selectedProvinceID);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                District selectedDistrict = districtList.get(position);
                selectedDistrictID = selectedDistrict.getDistrictID();
                loadWards(selectedDistrictID);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spWard.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Ward selectedWard = wardList.get(position);
                selectedWardCode = selectedWard.getWardCode();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnNext.setOnClickListener(v -> {
            if (selectedProvinceID == 0 || selectedDistrictID == 0 || selectedWardCode == null) {
                Toast.makeText(LocationActivity.this, "Vui lòng chọn đầy đủ tỉnh, huyện, xã", Toast.LENGTH_SHORT).show();
                return;
            }
            String addressDetail = edtAddress.getText().toString().trim();
            if (addressDetail.isEmpty()) {
                Toast.makeText(LocationActivity.this, "Vui lòng nhập địa chỉ cụ thể", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(LocationActivity.this, "Bạn đã chọn:\n" +
                    "Tỉnh: " + getProvinceName(selectedProvinceID) + "\n" +
                    "Huyện: " + getDistrictName(selectedDistrictID) + "\n" +
                    "Xã: " + getWardName(selectedWardCode) + "\n" +
                    "Địa chỉ chi tiết: " + addressDetail, Toast.LENGTH_LONG).show();
        });
    }

    private void loadProvinces() {
        ghnRequest.callAPI().getProvince().enqueue(new Callback<ResponseData<ArrayList<Province>>>() {
            @Override
            public void onResponse(Call<ResponseData<ArrayList<Province>>> call, Response<ResponseData<ArrayList<Province>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getStatus() == 200) {
                    provinceList = response.body().getData();
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            LocationActivity.this,
                            android.R.layout.simple_spinner_item,
                            getProvinceNames(provinceList));
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spProvince.setAdapter(adapter);
                } else {
                    Toast.makeText(LocationActivity.this, "Lấy danh sách tỉnh thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseData<ArrayList<Province>>> call, Throwable t) {
                Toast.makeText(LocationActivity.this, "Lỗi kết nối khi lấy tỉnh", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadDistricts(int provinceID) {
        DistrictRequest districtRequest = new DistrictRequest(provinceID);
        ghnRequest.callAPI().getDistrict(districtRequest).enqueue(new Callback<ResponseData<ArrayList<District>>>() {
            @Override
            public void onResponse(Call<ResponseData<ArrayList<District>>> call, Response<ResponseData<ArrayList<District>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getStatus() == 200) {
                    districtList = response.body().getData();
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            LocationActivity.this,
                            android.R.layout.simple_spinner_item,
                            getDistrictNames(districtList));
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spDistrict.setAdapter(adapter);

                    wardList.clear();
                    spWard.setAdapter(null);
                } else {
                    Toast.makeText(LocationActivity.this, "Lấy danh sách huyện thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseData<ArrayList<District>>> call, Throwable t) {
                Toast.makeText(LocationActivity.this, "Lỗi kết nối khi lấy huyện", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadWards(int districtID) {
        ghnRequest.callAPI().getWard(districtID).enqueue(new Callback<ResponseData<ArrayList<Ward>>>() {
            @Override
            public void onResponse(Call<ResponseData<ArrayList<Ward>>> call, Response<ResponseData<ArrayList<Ward>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getStatus() == 200) {
                    wardList = response.body().getData();
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            LocationActivity.this,
                            android.R.layout.simple_spinner_item,
                            getWardNames(wardList));
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spWard.setAdapter(adapter);
                } else {
                    Toast.makeText(LocationActivity.this, "Lấy danh sách xã thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseData<ArrayList<Ward>>> call, Throwable t) {
                Toast.makeText(LocationActivity.this, "Lỗi kết nối khi lấy xã", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Helpers lấy tên để hiển thị spinner
    private ArrayList<String> getProvinceNames(ArrayList<Province> list) {
        ArrayList<String> names = new ArrayList<>();
        for (Province p : list) {
            names.add(p.getProvinceName());
        }
        return names;
    }

    private ArrayList<String> getDistrictNames(ArrayList<District> list) {
        ArrayList<String> names = new ArrayList<>();
        for (District d : list) {
            names.add(d.getDistrictName());
        }
        return names;
    }

    private ArrayList<String> getWardNames(ArrayList<Ward> list) {
        ArrayList<String> names = new ArrayList<>();
        for (Ward w : list) {
            names.add(w.getWardName());
        }
        return names;
    }

    // Helpers tìm tên theo id/code để show khi bấm nút Next
    private String getProvinceName(int id) {
        for (Province p : provinceList) {
            if (p.getProvinceID() == id) return p.getProvinceName();
        }
        return "";
    }

    private String getDistrictName(int id) {
        for (District d : districtList) {
            if (d.getDistrictID() == id) return d.getDistrictName();
        }
        return "";
    }

    private String getWardName(String code) {
        for (Ward w : wardList) {
            if (w.getWardCode().equals(code)) return w.getWardName();
        }
        return "";
    }
}
