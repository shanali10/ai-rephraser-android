package com.unionsai.airephraser.ui.premium;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;
import com.unionsai.airephraser.databinding.FragmentPremiumBinding;

public class PremiumFragment extends Fragment{

    FragmentPremiumBinding binding;

    BillingProcessor bp;
    PurchaseInfo purchaseInfo;
    PurchaseInfo purchaseInfo2;
    PurchaseInfo purchaseInfo3;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentPremiumBinding.inflate(inflater, container, false);
        // sharepreferences initialization
        preferences = getContext().getSharedPreferences("subs", Context.MODE_PRIVATE);
        editor = preferences.edit();

        return binding.getRoot();
    }

}