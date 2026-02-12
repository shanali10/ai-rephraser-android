package com.unionsai.airephraser.ui.home;

import static android.app.Activity.RESULT_OK;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.unionsai.airephraser.Activities.PremiumActivity;
import com.unionsai.airephraser.Adapters.ChattingAdapter;
import com.unionsai.airephraser.ChatClient.OpenAiApi;
import com.unionsai.airephraser.ChatClient.OpenAiResponse;
import com.unionsai.airephraser.ChatClient.RequestBody;
import com.unionsai.airephraser.Databases.DBHelper;
import com.unionsai.airephraser.Models.ChattingModel;
import com.unionsai.airephraser.R;
import com.unionsai.airephraser.databinding.FragmentHomeBinding;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    ArrayList<ChattingModel> arrayList;
    ArrayList<ChattingModel> arrayList2;
    ChattingAdapter adapter;
    DBHelper dbHelper;
    LinearLayoutManager layoutManager;
    MediaPlayer sendAudio;
    MediaPlayer receiveAudio;

    private InterstitialAd mInterstitialAd;
    private RewardedAd mRewardedAd;

    private String admobInterstitialTestID = "ca-app-pub-3940256099942544/1033173712";
    private String admobInterstitialRealID = "ca-app-pub-9081718318041663/6152711314";
    private String admobRewardedID = "ca-app-pub-9081718318041663/3323916738";

    // Unity ads
    private String unityGameID = "5224215";
    private Boolean testMode = false;
    private String unityRewardedAdUnityId = "Rewarded_Android";
    private String unityInterstitialAdId = "Interstitial_Android";

    private static final int RequestPermissionCode = 1;


    private static final String baseUrl = "https://api.openai.com";
    private static String API_KEY = "";
    private static final String MODEL_ENGINE = "gpt-3.5-turbo";
    public int tokens = 0;

    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    FirebaseDatabase firebaseDatabase;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        firebaseDatabase = FirebaseDatabase.getInstance();
//        firebaseDatabase.getReference().child("api_key").setValue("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").addOnSuccessListener(new OnSuccessListener<Void>() {
//            @Override
//            public void onSuccess(Void unused) {
//                Toast.makeText(getContext(), "api key saved on db", Toast.LENGTH_SHORT).show();
//            }
//        });
//        firebaseDatabase.getReference().child("version_code")
//                .setValue("1")
//                .addOnSuccessListener(new OnSuccessListener<Void>() {
//                    @Override
//                    public void onSuccess(Void unused) {
//                                Toast.makeText(getContext(), "version saved on db", Toast.LENGTH_SHORT).show();
//                    }
//                });
        // initializing admob ads
        MobileAds.initialize(getContext());
        UnityAds.initialize(getContext(), unityGameID, testMode);

        preferences = getContext().getSharedPreferences("ChatGPT Preferences", Context.MODE_PRIVATE);
        editor = preferences.edit();

        firebaseDatabase = FirebaseDatabase.getInstance();
        firebaseDatabase.getReference().child("api_key")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String key = snapshot.getValue() + "";
                            API_KEY = key;
//                            Toast.makeText(ChattingActivity.this, key, Toast.LENGTH_SHORT).show();
                        }
                    }


                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

        SharedPreferences subsPreference = getContext().getSharedPreferences("subs", Context.MODE_PRIVATE);
        String value = subsPreference.getString("subscribed", "");
        if (!value.equals("1")) {
            binding.maxWords.setText("Maximum 100 words/rephrase in free mode");
            tokens = 100;
        } else {
            binding.maxWords.setText("Maximum 2000 words/rephrase | You are Premium \u2764");
            tokens = 2000;
        }

        // calling admob ads
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
//                admobRewardedAd();

                SharedPreferences subsPreference = getContext().getSharedPreferences("subs", Context.MODE_PRIVATE);
                String value = subsPreference.getString("subscribed", "");
                if (!value.equals("1")) {
//                    admobInterstitialAd();
                    unityRewardedAd();
                    unityInterstitialAd();
                }
            }
        }, 1000);

        // media player
        sendAudio = MediaPlayer.create(getContext(), R.raw.send_sound);
        receiveAudio = MediaPlayer.create(getContext(), R.raw.receive_sound);

        // initialization
//        String chatName = getIntent().getStringExtra("value");
//        binding.chatNameTitle.setText(chatName);
//        String title = binding.chatNameTitle.getText().toString();
//        DBHelper.dbName = title + ".db";

        dbHelper = new DBHelper(getContext());
//        dbHelper.tableName = title+"ChatGpt";
        arrayList = dbHelper.getList();


        // main code

        if (arrayList.size() < 1) {
            binding.startChatting.setVisibility(View.VISIBLE);
        } else {
            binding.startChatting.setVisibility(View.INVISIBLE);
        }

//        if (binding.userQuestionEditText.getText().toString().equals("")) {
//            binding.micInput.setVisibility(View.VISIBLE);
//        } else {
//            binding.micInput.setVisibility(View.INVISIBLE);
//            binding.sendImgBtn.setVisibility(View.VISIBLE);
//        }


        rateAnim();
        videoAds();

        adapter = new ChattingAdapter(arrayList, getContext());
        layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true);
        binding.chattingRecyclerView.setAdapter(adapter);
        binding.chattingRecyclerView.setLayoutManager(layoutManager);

        // onClicks
        binding.sendImgBtn.setOnClickListener(v -> {

            if (binding.userQuestionEditText.getText().toString().equals("")) {
                binding.userQuestionEditText.setError("please write something");


            } else {
                sendAudio.start();
                shanAiClient();
                adapter.notifyDataSetChanged();
                if (arrayList.size() < 1) {
                    binding.startChatting.setVisibility(View.VISIBLE);
                } else {
                    binding.startChatting.setVisibility(View.INVISIBLE);
                }
            }


        });

//        binding.backArrow.setOnClickListener(v -> {
//            if (unityRewardedAdUnityId != null) {
//                showUnityInterstitial();
//            } else {
//                Intent intent = new Intent(ChattingActivity.this, HomeActivity.class);
//                startActivity(intent);
//            }
//
//        });


        binding.watchAd.setOnClickListener(v -> {
            showUnityRewarded();
        });

        binding.removeAd.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), PremiumActivity.class);
            startActivity(intent);
        });

        binding.userQuestionEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if (s.toString().trim().length() > 0) {
                    binding.micInput.setVisibility(View.INVISIBLE);
                    binding.sendImgBtn.setVisibility(View.VISIBLE);
                } else {
                    binding.micInput.setVisibility(View.VISIBLE);
                    binding.sendImgBtn.setVisibility(View.INVISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }

        });

        binding.micInput.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ENGLISH);
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "speak here");

            try {
                startActivityForResult(intent, RequestPermissionCode);
            } catch (Exception e) {
                Log.e("exp", e.getLocalizedMessage());
                Toast.makeText(getContext(), e.getMessage() + "", Toast.LENGTH_SHORT).show();
            }

        });

        binding.rateUsBtn.setOnClickListener(v -> {

            String link = "https://play.google.com/store/apps/details?id=com.unionsai.airephraser";
            Uri uri = Uri.parse(link);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);

            binding.rateAnimation.setVisibility(View.INVISIBLE);
            binding.rateUsBtn.setVisibility(View.INVISIBLE);

            binding.chattingRecyclerView.setVisibility(View.VISIBLE);
            binding.userQuestionEditText.setEnabled(true);
//            binding.micInput.setVisibility(View.VISIBLE);
            binding.sendImgBtn.setVisibility(View.VISIBLE);

            editor.putString("isRated", "1");
            editor.apply();

        });

        return root;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RequestPermissionCode) {

            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                binding.userQuestionEditText.setText(result.get(0));

                if (binding.userQuestionEditText.getText().toString().equals("")) {
                    binding.micInput.setVisibility(View.VISIBLE);
                } else {
                    binding.micInput.setVisibility(View.INVISIBLE);
                    binding.sendImgBtn.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void shanAiClient() {

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(
                        new Interceptor() {
                            @Override
                            public okhttp3.Response intercept(Chain chain) throws IOException {
                                Request newRequest = chain.request().newBuilder()
                                        .addHeader("Authorization", "Bearer " + API_KEY)
                                        .build();
                                return chain.proceed(newRequest);
                            }
                        })
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        String prompt = binding.userQuestionEditText.getText().toString()+"\n Rephrase it in amazing english";
        List<RequestBody.Message> messages = new ArrayList<>();
        messages.add(new RequestBody.Message("user", prompt));
        RequestBody requestBody = new RequestBody(MODEL_ENGINE, 0.7f, tokens, messages);

        arrayList.add(new ChattingModel(binding.userQuestionEditText.getText().toString() + "  ✅", "typing..."));
        adapter.notifyDataSetChanged();
        binding.chattingRecyclerView.scrollToPosition(arrayList.size() - 1);


        OpenAiApi openAiApi = retrofit.create(OpenAiApi.class);
        Call<OpenAiResponse> call = openAiApi.completeText(requestBody);
        call.enqueue(new Callback<OpenAiResponse>() {
            @Override
            public void onResponse(Call<OpenAiResponse> call, Response<OpenAiResponse> response) {
                if (response.isSuccessful()) {
                    //get the response and set it to the textview
                    arrayList.remove(arrayList.size() - 1);

                    OpenAiResponse openAiResponse = response.body();

                    // setting data into database
                    Boolean isInserted = dbHelper.inserValues(
                            binding.userQuestionEditText.getText().toString(),
                            openAiResponse.choices.get(0).getMessage().getContent().replaceFirst("\n\n", "")
                    );
                    if (isInserted) {
                        receiveAudio.start();
                    } else {
                        Toast.makeText(getContext(), "Some Error Occurred", Toast.LENGTH_SHORT).show();
                    }

                    arrayList.add(new ChattingModel(binding.userQuestionEditText.getText().toString(), openAiResponse.choices.get(0).getMessage().getContent().replaceFirst("\n\n", "")
                    ));
                    adapter.notifyDataSetChanged();
                    binding.chattingRecyclerView.scrollToPosition(arrayList.size() - 1);

                    if (arrayList.size() < 1) {
                        binding.startChatting.setVisibility(View.VISIBLE);
                    } else {
                        binding.startChatting.setVisibility(View.INVISIBLE);
                    }
                    binding.userQuestionEditText.setText("");

//                    if (binding.userQuestionEditText.getText().toString().equals("")) {
//                        binding.micInput.setVisibility(View.VISIBLE);
//                        binding.sendImgBtn.setVisibility(View.INVISIBLE);
//
//                    } else {
//                        binding.micInput.setVisibility(View.INVISIBLE);
//                        binding.sendImgBtn.setVisibility(View.VISIBLE);
//                    }

                    rateAnim();
                    videoAds();


                }
            }

            @Override
            public void onFailure(Call<OpenAiResponse> call, Throwable t) {
                // Show the error message in the TextView
//                respnseText.setText(t.getMessage());
            }
        });


    }

    private void videoAds() {

        SharedPreferences subsPreference = getContext().getSharedPreferences("subs", Context.MODE_PRIVATE);
        String value = subsPreference.getString("subscribed", "");
        if (!value.equals("1")) {
            if (arrayList.size() == 7 || arrayList.size() == 11 || arrayList.size() == 15 || arrayList.size() == 20 || arrayList.size() == 25 || arrayList.size() == 30 ||
                    arrayList.size() == 35 ||
                    arrayList.size() == 40 || arrayList.size() == 45 || arrayList.size() == 50 || arrayList.size() == 55 || arrayList.size() == 60 ||
                    arrayList.size() == 65 ||
                    arrayList.size() == 70 || arrayList.size() == 75 || arrayList.size() == 80 || arrayList.size() == 85 || arrayList.size() == 90 ||
                    arrayList.size() == 95 ||
                    arrayList.size() == 100 || arrayList.size() == 105 || arrayList.size() == 110 || arrayList.size() == 115 || arrayList.size() == 120 ||
                    arrayList.size() == 125 ||
                    arrayList.size() == 130 || arrayList.size() == 135 || arrayList.size() == 140 || arrayList.size() == 145 || arrayList.size() == 150 ||
                    arrayList.size() == 155 ||
                    arrayList.size() == 160 || arrayList.size() == 165 || arrayList.size() == 170 || arrayList.size() == 175 || arrayList.size() == 180 ||
                    arrayList.size() == 185 ||
                    arrayList.size() == 190 || arrayList.size() == 195 || arrayList.size() == 200 || arrayList.size() == 205 || arrayList.size() == 210 ||
                    arrayList.size() == 215 ||
                    arrayList.size() == 220 || arrayList.size() == 225 || arrayList.size() == 230 || arrayList.size() == 235 || arrayList.size() == 240 ||
                    arrayList.size() == 245 ||
                    arrayList.size() == 250 || arrayList.size() == 255 || arrayList.size() == 260 || arrayList.size() == 265 || arrayList.size() == 270 ||
                    arrayList.size() == 275 ||
                    arrayList.size() == 280 || arrayList.size() == 285 || arrayList.size() == 290 || arrayList.size() == 295 || arrayList.size() == 300 ||
                    arrayList.size() == 305 ||
                    arrayList.size() == 310 || arrayList.size() == 315 || arrayList.size() == 320 || arrayList.size() == 325 || arrayList.size() == 330 ||
                    arrayList.size() == 335 ||
                    arrayList.size() == 340 || arrayList.size() == 345 || arrayList.size() == 350 || arrayList.size() == 355 || arrayList.size() == 360 ||
                    arrayList.size() == 365 ||
                    arrayList.size() == 370 || arrayList.size() == 375 || arrayList.size() == 380 || arrayList.size() == 385 || arrayList.size() == 390 ||
                    arrayList.size() == 395 ||
                    arrayList.size() == 400 || arrayList.size() == 405 || arrayList.size() == 410 || arrayList.size() == 415 || arrayList.size() == 420 ||
                    arrayList.size() == 425 ||
                    arrayList.size() == 430 || arrayList.size() == 435 || arrayList.size() == 440 || arrayList.size() == 445 || arrayList.size() == 450 ||
                    arrayList.size() == 455 ||
                    arrayList.size() == 460 || arrayList.size() == 465 || arrayList.size() == 470 || arrayList.size() == 475 || arrayList.size() == 480 ||
                    arrayList.size() == 485 ||
                    arrayList.size() == 490 || arrayList.size() == 495 || arrayList.size() == 500 || arrayList.size() == 505 || arrayList.size() == 510 ||
                    arrayList.size() == 515 ||
                    arrayList.size() == 520 || arrayList.size() == 525 || arrayList.size() == 530 || arrayList.size() == 535 || arrayList.size() == 540 ||
                    arrayList.size() == 545 ||
                    arrayList.size() == 550 || arrayList.size() == 555 || arrayList.size() == 560 || arrayList.size() == 565 || arrayList.size() == 570 ||
                    arrayList.size() == 575 ||
                    arrayList.size() == 580 || arrayList.size() == 585 || arrayList.size() == 590 || arrayList.size() == 595 || arrayList.size() == 600 ||
                    arrayList.size() == 605 ||
                    arrayList.size() == 610 || arrayList.size() == 615 || arrayList.size() == 620 || arrayList.size() == 625 || arrayList.size() == 630 ||
                    arrayList.size() == 635 ||
                    arrayList.size() == 640 || arrayList.size() == 645 || arrayList.size() == 650 || arrayList.size() == 655 || arrayList.size() == 660 ||
                    arrayList.size() == 665 ||
                    arrayList.size() == 670 || arrayList.size() == 675 || arrayList.size() == 680 || arrayList.size() == 685 || arrayList.size() == 690 ||
                    arrayList.size() == 695 ||
                    arrayList.size() == 700 || arrayList.size() == 705 || arrayList.size() == 710 || arrayList.size() == 715 || arrayList.size() == 720 ||
                    arrayList.size() == 725 || arrayList.size() == 730 || arrayList.size() == 735 || arrayList.size() == 740 || arrayList.size() == 750 ||
                    arrayList.size() == 755 ||
                    arrayList.size() == 760 || arrayList.size() == 765 || arrayList.size() == 770 || arrayList.size() == 775 || arrayList.size() == 780 ||
                    arrayList.size() == 785 ||
                    arrayList.size() == 790 || arrayList.size() == 795 || arrayList.size() == 800 || arrayList.size() == 805 || arrayList.size() == 810 ||
                    arrayList.size() == 815 ||
                    arrayList.size() == 820 || arrayList.size() == 825 || arrayList.size() == 830 || arrayList.size() == 835 || arrayList.size() == 840 ||
                    arrayList.size() == 845 ||
                    arrayList.size() == 850 || arrayList.size() == 855 || arrayList.size() == 860 || arrayList.size() == 865 || arrayList.size() == 870 ||
                    arrayList.size() == 875 ||
                    arrayList.size() == 880 || arrayList.size() == 885 || arrayList.size() == 890 || arrayList.size() == 895 || arrayList.size() == 900 ||
                    arrayList.size() == 905 ||
                    arrayList.size() == 910 || arrayList.size() == 915 || arrayList.size() == 920 || arrayList.size() == 925 || arrayList.size() == 930 ||
                    arrayList.size() == 935 ||
                    arrayList.size() == 940 || arrayList.size() == 945 || arrayList.size() == 950 || arrayList.size() == 955 || arrayList.size() == 960 ||
                    arrayList.size() == 965 ||
                    arrayList.size() == 970 || arrayList.size() == 975 || arrayList.size() == 980 || arrayList.size() == 985 || arrayList.size() == 990 ||
                    arrayList.size() == 995 ||
                    arrayList.size() == 1000 || arrayList.size() == 1005 || arrayList.size() == 1010 || arrayList.size() == 1015 || arrayList.size() == 1020 ||
                    arrayList.size() == 1025 ||
                    arrayList.size() == 1030 || arrayList.size() == 1035 || arrayList.size() == 1040 || arrayList.size() == 1045 || arrayList.size() == 1050 ||
                    arrayList.size() == 1055 ||
                    arrayList.size() == 1060 || arrayList.size() == 1065 || arrayList.size() == 1070 || arrayList.size() == 1075 || arrayList.size() == 1080 ||
                    arrayList.size() == 1085 ||
                    arrayList.size() == 1090 || arrayList.size() == 1095 || arrayList.size() == 1100 || arrayList.size() == 1105 || arrayList.size() == 1110 ||
                    arrayList.size() == 1115 ||
                    arrayList.size() == 1120 || arrayList.size() == 1125 || arrayList.size() == 1130 || arrayList.size() == 1135 || arrayList.size() == 1140 ||
                    arrayList.size() == 1145 ||
                    arrayList.size() == 1150 || arrayList.size() == 2330 || arrayList.size() == 2340 || arrayList.size() == 2350 || arrayList.size() == 2360 ||
                    arrayList.size() == 1155 ||
                    arrayList.size() == 1160 || arrayList.size() == 1165 || arrayList.size() == 1170 || arrayList.size() == 1175 || arrayList.size() == 1180 ||
                    arrayList.size() == 1185 ||
                    arrayList.size() == 1190 || arrayList.size() == 1195 || arrayList.size() == 1200 || arrayList.size() == 1205 || arrayList.size() == 1210 ||
                    arrayList.size() == 1215 ||
                    arrayList.size() == 1220 || arrayList.size() == 1225 || arrayList.size() == 1230 || arrayList.size() == 1235 || arrayList.size() == 1240 ||
                    arrayList.size() == 1250 ||
                    arrayList.size() == 1255 || arrayList.size() == 1260 || arrayList.size() == 1265 || arrayList.size() == 1270 || arrayList.size() == 1275 ||
                    arrayList.size() == 1280 ||
                    arrayList.size() == 1285 || arrayList.size() == 1290 || arrayList.size() == 1295 || arrayList.size() == 1300 || arrayList.size() == 1305 ||
                    arrayList.size() == 1310 ||
                    arrayList.size() == 1315 || arrayList.size() == 1320 || arrayList.size() == 1325 || arrayList.size() == 1330 || arrayList.size() == 1335 ||
                    arrayList.size() == 1340 ||
                    arrayList.size() == 1345 || arrayList.size() == 1350 || arrayList.size() == 1355 || arrayList.size() == 1360 || arrayList.size() == 1365 ||
                    arrayList.size() == 1370 ||
                    arrayList.size() == 1375 || arrayList.size() == 1380 || arrayList.size() == 1385 || arrayList.size() == 1390 || arrayList.size() == 1395 ||
                    arrayList.size() == 1400 ||
                    arrayList.size() == 1405 || arrayList.size() == 1410 || arrayList.size() == 1415 || arrayList.size() == 1420 || arrayList.size() == 1425 ||
                    arrayList.size() == 1430 ||
                    arrayList.size() == 1435 || arrayList.size() == 1440 || arrayList.size() == 1445 || arrayList.size() == 1450 || arrayList.size() == 1455 ||
                    arrayList.size() == 1460 ||
                    arrayList.size() == 1465 || arrayList.size() == 1470 || arrayList.size() == 1475 || arrayList.size() == 1480 || arrayList.size() == 1485 ||
                    arrayList.size() == 1490 ||
                    arrayList.size() == 1495 || arrayList.size() == 1500 || arrayList.size() == 1505 || arrayList.size() == 1510 || arrayList.size() == 1515 ||
                    arrayList.size() == 1520 ||
                    arrayList.size() == 1525 || arrayList.size() == 1530 || arrayList.size() == 1535 || arrayList.size() == 1540 || arrayList.size() == 1545 ||
                    arrayList.size() == 1550 ||
                    arrayList.size() == 1555 || arrayList.size() == 1560 || arrayList.size() == 1565 || arrayList.size() == 1570 || arrayList.size() == 1575 ||
                    arrayList.size() == 1580 ||
                    arrayList.size() == 1595 || arrayList.size() == 1600 || arrayList.size() == 1605 || arrayList.size() == 1610 || arrayList.size() == 1615 ||
                    arrayList.size() == 1620 ||
                    arrayList.size() == 1625 || arrayList.size() == 1630 || arrayList.size() == 1635 || arrayList.size() == 1640 || arrayList.size() == 1645 ||
                    arrayList.size() == 1650 ||
                    arrayList.size() == 1655 || arrayList.size() == 1660 || arrayList.size() == 1665 || arrayList.size() == 1670 || arrayList.size() == 1675 ||
                    arrayList.size() == 1680 ||
                    arrayList.size() == 1685 || arrayList.size() == 1690 || arrayList.size() == 1695 || arrayList.size() == 1700 || arrayList.size() == 1705 ||
                    arrayList.size() == 1710 ||
                    arrayList.size() == 1715 || arrayList.size() == 1720 || arrayList.size() == 1725 || arrayList.size() == 1730 || arrayList.size() == 1735 ||
                    arrayList.size() == 1740 ||
                    arrayList.size() == 1745 || arrayList.size() == 1750 || arrayList.size() == 1755 || arrayList.size() == 1760 || arrayList.size() == 1765 ||
                    arrayList.size() == 1770 ||
                    arrayList.size() == 1775 || arrayList.size() == 1780 || arrayList.size() == 1785 || arrayList.size() == 1790 || arrayList.size() == 1795 ||
                    arrayList.size() == 1800 ||
                    arrayList.size() == 1805 || arrayList.size() == 1810 || arrayList.size() == 1815 || arrayList.size() == 1820 || arrayList.size() == 1825 ||
                    arrayList.size() == 1830 ||
                    arrayList.size() == 1835 || arrayList.size() == 1840 || arrayList.size() == 1845 || arrayList.size() == 1850 || arrayList.size() == 1855 ||
                    arrayList.size() == 1860 ||
                    arrayList.size() == 1865 || arrayList.size() == 1870 || arrayList.size() == 1875 || arrayList.size() == 1880 || arrayList.size() == 1885 ||
                    arrayList.size() == 1890 ||
                    arrayList.size() == 1895 || arrayList.size() == 1900 || arrayList.size() == 1905 || arrayList.size() == 1910 || arrayList.size() == 1915 ||
                    arrayList.size() == 1920 ||
                    arrayList.size() == 1925 || arrayList.size() == 1930 || arrayList.size() == 1935 || arrayList.size() == 1940 || arrayList.size() == 1945 ||
                    arrayList.size() == 1950 ||
                    arrayList.size() == 1955 || arrayList.size() == 1960 || arrayList.size() == 1965 || arrayList.size() == 1970 || arrayList.size() == 1975 ||
                    arrayList.size() == 1980 ||
                    arrayList.size() == 1985 || arrayList.size() == 1990 || arrayList.size() == 1995 || arrayList.size() == 2000 || arrayList.size() == 2005 ||
                    arrayList.size() == 2010 ||
                    arrayList.size() == 2015 || arrayList.size() == 2020 || arrayList.size() == 2025 || arrayList.size() == 2030 || arrayList.size() == 2035 ||
                    arrayList.size() == 2040 ||
                    arrayList.size() == 2045 || arrayList.size() == 2050 || arrayList.size() == 2055 || arrayList.size() == 2060 || arrayList.size() == 2065 ||
                    arrayList.size() == 2070 ||
                    arrayList.size() == 2075 || arrayList.size() == 2080 || arrayList.size() == 2090 || arrayList.size() == 2095 || arrayList.size() == 2100 ||
                    arrayList.size() == 2105 ||
                    arrayList.size() == 2110 || arrayList.size() == 2115 || arrayList.size() == 2120 || arrayList.size() == 2125 || arrayList.size() == 2130 ||
                    arrayList.size() == 2135 ||
                    arrayList.size() == 2140 || arrayList.size() == 2145 || arrayList.size() == 2150 || arrayList.size() == 2155 || arrayList.size() == 2160 ||
                    arrayList.size() == 2165 ||
                    arrayList.size() == 2170 || arrayList.size() == 2175 || arrayList.size() == 2180 || arrayList.size() == 2185 || arrayList.size() == 2190 ||
                    arrayList.size() == 2195 ||
                    arrayList.size() == 2200 || arrayList.size() == 2205 || arrayList.size() == 2210 || arrayList.size() == 2215 || arrayList.size() == 2220 ||
                    arrayList.size() == 2225 ||
                    arrayList.size() == 2230 || arrayList.size() == 2235 || arrayList.size() == 2240 || arrayList.size() == 2245 || arrayList.size() == 2250 ||
                    arrayList.size() == 2255 ||
                    arrayList.size() == 2260 || arrayList.size() == 2265 || arrayList.size() == 2270 || arrayList.size() == 2275 || arrayList.size() == 2280 ||
                    arrayList.size() == 2285 ||
                    arrayList.size() == 2290 || arrayList.size() == 2295 || arrayList.size() == 2300 || arrayList.size() == 2305 || arrayList.size() == 2310 ||
                    arrayList.size() == 2315 ||
                    arrayList.size() == 2320 || arrayList.size() == 2325 || arrayList.size() == 2330 || arrayList.size() == 2335 || arrayList.size() == 2340 ||
                    arrayList.size() == 2345 ||
                    arrayList.size() == 2350 || arrayList.size() == 2355 || arrayList.size() == 2360 || arrayList.size() == 2365 || arrayList.size() == 2370 ||
                    arrayList.size() == 2375 ||
                    arrayList.size() == 2380 || arrayList.size() == 2385 || arrayList.size() == 2390 || arrayList.size() == 2395 || arrayList.size() == 2400 ||
                    arrayList.size() == 2405 ||
                    arrayList.size() == 2410 || arrayList.size() == 2415 || arrayList.size() == 2420 || arrayList.size() == 2425 || arrayList.size() == 2430 ||
                    arrayList.size() == 2435 ||
                    arrayList.size() == 2440 || arrayList.size() == 2445 || arrayList.size() == 2450 || arrayList.size() == 2455 || arrayList.size() == 2460 ||
                    arrayList.size() == 2465 ||
                    arrayList.size() == 2470 || arrayList.size() == 2475 || arrayList.size() == 2480 || arrayList.size() == 2485 || arrayList.size() == 2490 ||
                    arrayList.size() == 2495 ||
                    arrayList.size() == 2500 || arrayList.size() == 2505 || arrayList.size() == 2510 || arrayList.size() == 2515 || arrayList.size() == 2520 ||
                    arrayList.size() == 2525 ||
                    arrayList.size() == 2530 || arrayList.size() == 2535 || arrayList.size() == 2540 || arrayList.size() == 2545 || arrayList.size() == 2550 ||
                    arrayList.size() == 2555 ||
                    arrayList.size() == 2560 || arrayList.size() == 2565 || arrayList.size() == 2570 || arrayList.size() == 2575 || arrayList.size() == 2580 ||
                    arrayList.size() == 2585 ||
                    arrayList.size() == 2590 || arrayList.size() == 2595 || arrayList.size() == 2600 || arrayList.size() == 2605 || arrayList.size() == 2610 ||
                    arrayList.size() == 2615 ||
                    arrayList.size() == 2620 || arrayList.size() == 2625 || arrayList.size() == 2630 || arrayList.size() == 2635 || arrayList.size() == 2640 ||
                    arrayList.size() == 2645 ||
                    arrayList.size() == 2650 || arrayList.size() == 2655 || arrayList.size() == 2660 || arrayList.size() == 2665 || arrayList.size() == 2670 ||
                    arrayList.size() == 2675 ||
                    arrayList.size() == 2680 || arrayList.size() == 2685 || arrayList.size() == 2690 || arrayList.size() == 2695 || arrayList.size() == 2700 ||
                    arrayList.size() == 2705 ||
                    arrayList.size() == 2710 || arrayList.size() == 2715 || arrayList.size() == 2720 || arrayList.size() == 2725 || arrayList.size() == 2730 ||
                    arrayList.size() == 2735 ||
                    arrayList.size() == 2740 || arrayList.size() == 2745 || arrayList.size() == 2750 || arrayList.size() == 2755 || arrayList.size() == 2760 ||
                    arrayList.size() == 2765 ||
                    arrayList.size() == 2770 || arrayList.size() == 2775 || arrayList.size() == 2780 || arrayList.size() == 2785 || arrayList.size() == 2790 ||
                    arrayList.size() == 2795 ||
                    arrayList.size() == 2800 || arrayList.size() == 2805 || arrayList.size() == 2810 || arrayList.size() == 2815 || arrayList.size() == 2820 ||
                    arrayList.size() == 2825 ||
                    arrayList.size() == 2830 || arrayList.size() == 2835 || arrayList.size() == 2840 || arrayList.size() == 2845 || arrayList.size() == 2850 ||
                    arrayList.size() == 2855 ||
                    arrayList.size() == 2860 || arrayList.size() == 2865 || arrayList.size() == 2870 || arrayList.size() == 2875 || arrayList.size() == 2880 ||
                    arrayList.size() == 2885 ||
                    arrayList.size() == 2890 || arrayList.size() == 2895 || arrayList.size() == 2900 || arrayList.size() == 2905 || arrayList.size() == 2910 ||
                    arrayList.size() == 2915 ||
                    arrayList.size() == 2920 || arrayList.size() == 2925 || arrayList.size() == 2930 || arrayList.size() == 2935 || arrayList.size() == 2940 ||
                    arrayList.size() == 2945 ||
                    arrayList.size() == 2950 || arrayList.size() == 2955 || arrayList.size() == 2960 || arrayList.size() == 2965 || arrayList.size() == 2970 ||
                    arrayList.size() == 2975 ||
                    arrayList.size() == 2980 || arrayList.size() == 2985 || arrayList.size() == 2990 || arrayList.size() == 2995 || arrayList.size() == 3000 ||
                    arrayList.size() == 3005 ||
                    arrayList.size() == 3010 || arrayList.size() == 3015 || arrayList.size() == 3020 || arrayList.size() == 3025 || arrayList.size() == 3030 ||
                    arrayList.size() == 3035 ||
                    arrayList.size() == 3040 || arrayList.size() == 3045 || arrayList.size() == 3050 || arrayList.size() == 3055 || arrayList.size() == 3060 ||
                    arrayList.size() == 3065 ||
                    arrayList.size() == 3070 || arrayList.size() == 3075 || arrayList.size() == 3080 || arrayList.size() == 3085 || arrayList.size() == 3090 ||
                    arrayList.size() == 3100 ||
                    arrayList.size() == 3105 || arrayList.size() == 3110 || arrayList.size() == 3115 || arrayList.size() == 3120 || arrayList.size() == 3125 ||
                    arrayList.size() == 3130 ||
                    arrayList.size() == 3135 || arrayList.size() == 3140 || arrayList.size() == 3145 || arrayList.size() == 3150 || arrayList.size() == 3155 ||
                    arrayList.size() == 3160 ||
                    arrayList.size() == 3165 || arrayList.size() == 3170 || arrayList.size() == 3175 || arrayList.size() == 3180 || arrayList.size() == 3185 ||
                    arrayList.size() == 3190 ||
                    arrayList.size() == 3195 || arrayList.size() == 3200 || arrayList.size() == 3205 || arrayList.size() == 3210 || arrayList.size() == 3215 ||
                    arrayList.size() == 3220 ||
                    arrayList.size() == 3225 || arrayList.size() == 3230 || arrayList.size() == 3235 || arrayList.size() == 3240 || arrayList.size() == 3245 ||
                    arrayList.size() == 3250 ||
                    arrayList.size() == 3255 || arrayList.size() == 3260 || arrayList.size() == 3265 || arrayList.size() == 3270 || arrayList.size() == 3275 ||
                    arrayList.size() == 3280 ||
                    arrayList.size() == 3285 || arrayList.size() == 3290 || arrayList.size() == 3295 || arrayList.size() == 3300 || arrayList.size() == 3305 ||
                    arrayList.size() == 3310 ||
                    arrayList.size() == 3315 || arrayList.size() == 3320 || arrayList.size() == 3325 || arrayList.size() == 3330 || arrayList.size() == 3335 ||
                    arrayList.size() == 3340 ||
                    arrayList.size() == 3345 || arrayList.size() == 3350 || arrayList.size() == 3355 || arrayList.size() == 3360 || arrayList.size() == 3365 ||
                    arrayList.size() == 3370 ||
                    arrayList.size() == 3375 || arrayList.size() == 3380 || arrayList.size() == 3385 || arrayList.size() == 3390 || arrayList.size() == 3395 ||
                    arrayList.size() == 3400 ||
                    arrayList.size() == 3405 || arrayList.size() == 3410 || arrayList.size() == 3415 || arrayList.size() == 3420 || arrayList.size() == 3425 ||
                    arrayList.size() == 3430 ||
                    arrayList.size() == 3435 || arrayList.size() == 3440 || arrayList.size() == 3445 || arrayList.size() == 3450 || arrayList.size() == 3455 ||
                    arrayList.size() == 3460 ||
                    arrayList.size() == 3465 || arrayList.size() == 3470 || arrayList.size() == 3475 || arrayList.size() == 3480 || arrayList.size() == 3485 ||
                    arrayList.size() == 3490 ||
                    arrayList.size() == 3495 || arrayList.size() == 3500 || arrayList.size() == 3505 || arrayList.size() == 3510 || arrayList.size() == 3515 ||
                    arrayList.size() == 3520 ||
                    arrayList.size() == 3525 || arrayList.size() == 3530 || arrayList.size() == 3535 || arrayList.size() == 3540 || arrayList.size() == 3545 ||
                    arrayList.size() == 3550 ||
                    arrayList.size() == 3555 || arrayList.size() == 3560 || arrayList.size() == 3565 || arrayList.size() == 3570 || arrayList.size() == 3575 ||
                    arrayList.size() == 3580 ||
                    arrayList.size() == 3885 || arrayList.size() == 3590 || arrayList.size() == 3595 || arrayList.size() == 3600 || arrayList.size() == 3605 ||
                    arrayList.size() == 3610 ||
                    arrayList.size() == 3615 || arrayList.size() == 3620 || arrayList.size() == 3625 || arrayList.size() == 3630 || arrayList.size() == 3635 ||
                    arrayList.size() == 3640 ||
                    arrayList.size() == 3645 || arrayList.size() == 3650 || arrayList.size() == 3655 || arrayList.size() == 3660 || arrayList.size() == 3665 ||
                    arrayList.size() == 3670 ||
                    arrayList.size() == 3675 || arrayList.size() == 3680 || arrayList.size() == 3685 || arrayList.size() == 3690 || arrayList.size() == 3695 ||
                    arrayList.size() == 3700 ||
                    arrayList.size() == 3705 || arrayList.size() == 3710 || arrayList.size() == 3715 || arrayList.size() == 3720) {

                binding.chattingRecyclerView.setVisibility(View.INVISIBLE);
                binding.watchAd.setVisibility(View.VISIBLE);
                binding.orText.setVisibility(View.VISIBLE);
                binding.removeAd.setVisibility(View.VISIBLE);
                binding.userQuestionEditText.setEnabled(false);
                binding.micInput.setVisibility(View.INVISIBLE);
                binding.sendImgBtn.setVisibility(View.VISIBLE);
                binding.adAnimation.setVisibility(View.VISIBLE);

            }
        }

    }

    private void unityRewardedAd() {
        UnityAds.load(unityRewardedAdUnityId, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String s) {
            }

            @Override
            public void onUnityAdsFailedToLoad(String s, UnityAds.UnityAdsLoadError unityAdsLoadError, String s1) {

                UnityAds.load(unityRewardedAdUnityId);
                unityRewardedAd();
            }
        });
    }

    private void unityInterstitialAd() {
        UnityAds.load(unityInterstitialAdId, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String s) {
//                Toast.makeText(ChattingActivity.this, "Unity Interstitial Loaded", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onUnityAdsFailedToLoad(String s, UnityAds.UnityAdsLoadError unityAdsLoadError, String s1) {

                UnityAds.load(unityInterstitialAdId);
                unityInterstitialAd();
//                Toast.makeText(ChattingActivity.this, "Unity Interstitial Loading Failed...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showUnityRewarded() {
        UnityAds.show((Activity) getContext(), unityRewardedAdUnityId, new IUnityAdsShowListener() {
            @Override
            public void onUnityAdsShowFailure(String s, UnityAds.UnityAdsShowError unityAdsShowError, String s1) {
                Toast.makeText(getContext(), "Ad is not Loaded Yet : Try Again", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onUnityAdsShowStart(String s) {
                unityRewardedAd();
            }

            @Override
            public void onUnityAdsShowClick(String s) {

            }

            @Override
            public void onUnityAdsShowComplete(String s, UnityAds.UnityAdsShowCompletionState unityAdsShowCompletionState) {

                binding.chattingRecyclerView.setVisibility(View.VISIBLE);
                binding.watchAd.setVisibility(View.INVISIBLE);
                binding.orText.setVisibility(View.INVISIBLE);
                binding.removeAd.setVisibility(View.INVISIBLE);
                binding.userQuestionEditText.setEnabled(true);
//                binding.micInput.setVisibility(View.VISIBLE);
                binding.sendImgBtn.setVisibility(View.VISIBLE);
                binding.adAnimation.setVisibility(View.INVISIBLE);
            }
        });
    }

    private void showUnityInterstitial() {
        UnityAds.show((Activity) getContext(), unityInterstitialAdId, new IUnityAdsShowListener() {
            @Override
            public void onUnityAdsShowFailure(String s, UnityAds.UnityAdsShowError unityAdsShowError, String s1) {
            }

            @Override
            public void onUnityAdsShowStart(String s) {
                unityRewardedAd();
            }

            @Override
            public void onUnityAdsShowClick(String s) {

            }

            @Override
            public void onUnityAdsShowComplete(String s, UnityAds.UnityAdsShowCompletionState unityAdsShowCompletionState) {

//                Intent intent = new Intent(getContext(), HomeActivity.class);
//                startActivity(intent);
            }
        });
    }

    private void rateAnim() {
        String value = preferences.getString("isRated", "");
        if (arrayList.size() == 6) {
            if (!value.equals("1")) {
                binding.rateAnimation.setVisibility(View.VISIBLE);
                binding.rateUsBtn.setVisibility(View.VISIBLE);

                binding.chattingRecyclerView.setVisibility(View.INVISIBLE);
                binding.userQuestionEditText.setEnabled(false);
                binding.micInput.setVisibility(View.INVISIBLE);
                binding.sendImgBtn.setVisibility(View.VISIBLE);
            }
        }


    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}