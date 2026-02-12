package com.unionsai.airephraser.ui.shareApp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.unionsai.airephraser.R;

public class ShareAppFragment extends Fragment {

    String appName;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_share_app, container, false);
        appName = "GlobalTalk - AI Language Converter";

        String data = "Download \n\n" + appName + "\n" +
                "https://play.google.com/store/apps/details?id=com.unionsai.newchatgpt";

        Intent intent1 = new Intent();
        intent1.setAction(Intent.ACTION_SEND);
        intent1.setType("text/plain");
        intent1.putExtra(Intent.EXTRA_TEXT, data);
        startActivity(intent1);

        return view;
    }
}