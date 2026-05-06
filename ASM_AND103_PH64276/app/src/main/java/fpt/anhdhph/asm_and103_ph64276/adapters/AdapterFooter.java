package fpt.anhdhph.asm_and103_ph64276.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import fpt.anhdhph.asm_and103_ph64276.fragments.FragCart;
import fpt.anhdhph.asm_and103_ph64276.fragments.FragHome;
import fpt.anhdhph.asm_and103_ph64276.fragments.FragSetting;

public class AdapterFooter extends FragmentStateAdapter {

    FragHome fragHome;
    FragCart fragCart;
    FragSetting fragSetting;
    int pageNumber = 3;
    public AdapterFooter (Fragment fragment){
        super(fragment);
        fragHome = new FragHome();
        fragCart = new FragCart();
        fragSetting = new FragSetting();
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position){
            case 1: return  fragCart;
            case 2: return fragSetting;
            default: return  fragHome;
        }
    }

    @Override
    public int getItemCount() {
        return pageNumber;
    }
}
