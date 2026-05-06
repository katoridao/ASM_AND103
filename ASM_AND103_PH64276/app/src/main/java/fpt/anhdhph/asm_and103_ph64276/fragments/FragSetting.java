package fpt.anhdhph.asm_and103_ph64276.fragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.screens.ScreenLogin;
import fpt.anhdhph.asm_and103_ph64276.screens.ScreenManageCli;
import fpt.anhdhph.asm_and103_ph64276.screens.ScreenManageOrder;
import fpt.anhdhph.asm_and103_ph64276.screens.ScreenManagePro;
import fpt.anhdhph.asm_and103_ph64276.screens.ScreenProfile;

public class FragSetting extends Fragment {

    LinearLayout btnProfile, btnManageCli, btnManagePro, btnManageOrder, btnLogOut;
    SharedPreferences prefs;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_setting, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        btnProfile = view.findViewById(R.id.btnProfile);
        btnManageCli = view.findViewById(R.id.btnManageCli);
        btnManagePro = view.findViewById(R.id.btnManagePro);
        btnManageOrder = view.findViewById(R.id.btnManageOrder);
        btnLogOut = view.findViewById(R.id.btnLogOut);

        btnProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs = getActivity().getSharedPreferences("user_prefs", MODE_PRIVATE);
                String phone = prefs.getString("phone", null);

                Intent intent = new Intent(getActivity(), ScreenProfile.class);
                intent.putExtra("phone", phone);

                startActivity(intent);
            }
        });

        btnManageCli.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ScreenManageCli.class);
                startActivity(intent);
            }
        });

        btnManagePro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ScreenManagePro.class);
                startActivity(intent);
            }
        });

        btnManageOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ScreenManageOrder.class);
                startActivity(intent);
            }
        });

        btnLogOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), ScreenLogin.class);
                startActivity(intent);
                getActivity().finish();
            }
        });

    }
}
