package com.unionsai.airephraser.Activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;
import com.unionsai.airephraser.R;
import com.unionsai.airephraser.databinding.ActivityPremiumBinding;

public class PremiumActivity extends AppCompatActivity implements BillingProcessor.IBillingHandler {

    ActivityPremiumBinding binding;

    BillingProcessor bp;
    PurchaseInfo purchaseInfo;
    PurchaseInfo purchaseInfo2;
    PurchaseInfo purchaseInfo3;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPremiumBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // sharepreferences initialization
        preferences = getApplicationContext().getSharedPreferences("subs", Context.MODE_PRIVATE);
        editor = preferences.edit();

        String licenseKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAq6+BpUdXwPzDzb921NJK1JNnIiBRXM++7YUKa6AJ0DcYJ+zHGoODxYT3at0u4o1Lfsns2Fo5HyOncgabn8e9+5AO9PtGlfJL0DiHLmhWRYBvm4fjtcNlAocHBzkSjxBL/b1u5rExCRJtNcHzVYQEDC75Db4X24zhmUEtQfA/FI5AuhFpiKavMpcpXqHaMB8+jp+ErKq58wMhjDnKdEKE2plVFz+2HsIC+0wC41lqzWND2EKib32c+XE8y6qbEffiO8MNSOJz3IWMyZ7/cTx9Q9+0jKr1vNgc+eV3eQPrGzul0/fYI+JluWR5mVjqEpAxgYOKw/qxQ9CLfjhzqOAT6wIDAQAB";
                // initializing bp
        bp = new BillingProcessor(PremiumActivity.this,
                licenseKey,
                this);
        bp.initialize();

        boolean monthlyTesting = bp.isSubscribed("rephrase_monthly");
        boolean yearlyTesting = bp.isSubscribed("rephrase_yearly");
        boolean weeklyTesting = bp.isSubscribed("rephrase_weekly");

        if (monthlyTesting || yearlyTesting || weeklyTesting) {
            editor.putString("subscribed", "1");
            editor.apply();
            Toast.makeText(this, "You are already a premium user \u2764", Toast.LENGTH_LONG).show();
        } else {
            editor.putString("subscribed", "0");
            editor.apply();
        }

        getSupportActionBar().hide();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        binding.cancelImg.setOnClickListener(v -> {
            Intent intent = new Intent(PremiumActivity.this, LanguageMain.class);
            startActivity(intent);
            finish();
        });

            binding.subscribeButton.setOnClickListener(v -> {
                bp.subscribe(PremiumActivity.this, "rephrase_weekly");

            });
        binding.featureText.setText("Features:\n1. No Ads\n2. Rephrase Unlimited Text\n3. UpTo 2000 words/rephrase\n4. New Rephrase AI Model\n5. Fast and Secure AI Model\n6. Explore Many Examples");

        RadioGroup radioGroup2 = findViewById(R.id.radioGroup2);


        radioGroup2.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i) {

                    case R.id.weeklyButton:
                        binding.priceConstraint.setVisibility(View.VISIBLE);
                        binding.paymentDescription.setVisibility(View.VISIBLE);
                        binding.cutPriceText.setVisibility(View.GONE);
                        binding.horizontalView.setVisibility(View.GONE);
                        binding.priceText.setText("$3.99/week");
                        binding.featureText.setText("Features:\n1. No Ads\n2. Rephrase Unlimited Text\n3. UpTo 2000 words/rephrase\n4. New Rephrase AI Model\n5. Fast and Secure AI Model\n6. Explore Many Examples");
                        binding.paymentDescription.setText("You will be charged $3.99/week | cancel anytime");
                        binding.subscribeButton.setEnabled(true);
                        binding.saleImg.setVisibility(View.INVISIBLE);

                        binding.subscribeButton.setOnClickListener(v -> {
                            bp.subscribe(PremiumActivity.this, "rephrase_weekly");

                        });
                        break;
                    case R.id.monthlyButton:
                        binding.priceConstraint.setVisibility(View.VISIBLE);
                        binding.paymentDescription.setVisibility(View.VISIBLE);
                        binding.cutPriceText.setVisibility(View.GONE);
                        binding.horizontalView.setVisibility(View.GONE);
                        binding.priceText.setText("$5.99/month");
                        binding.featureText.setText("Features:\n1. No Ads\n2. Rephrase Unlimited Text\n3. UpTo 2000 words/rephrase\n4. New Rephrase AI Model\n5. Fast and Secure AI Model\n6. Explore Many Examples");
                        binding.paymentDescription.setText("You will be charged $5.99/month | cancel anytime");
                        binding.subscribeButton.setEnabled(true);
                        binding.saleImg.setVisibility(View.INVISIBLE);

                        binding.subscribeButton.setOnClickListener(v -> {
                            bp.subscribe(PremiumActivity.this, "rephrase_monthly");

                        });

                        break;
                    case R.id.yearlyButton:
                        binding.priceConstraint.setVisibility(View.VISIBLE);
                        binding.paymentDescription.setVisibility(View.VISIBLE);
                        binding.cutPriceText.setVisibility(View.VISIBLE);
                        binding.horizontalView.setVisibility(View.VISIBLE);
                        binding.priceText.setText("$53.99/year");
                        binding.featureText.setText("Features:\n1. No Ads\n2. Rephrase Unlimited Text\n3. UpTo 2000 words/rephrase\n4. New Rephrase AI Model\n5. Fast and Secure AI Model\n6. Explore Many Examples");
                        binding.paymentDescription.setText("You will be charged $53.99/year | cancel anytime");
                        binding.subscribeButton.setEnabled(true);
                        binding.saleImg.setVisibility(View.VISIBLE);

                        binding.cutPriceText.setText("71.99/year");

                        binding.subscribeButton.setOnClickListener(v -> {
                            bp.subscribe(PremiumActivity.this, "rephrase_yearly");
                        });
                        break;


                }
            }
        });

    }

    @Override
    public void onProductPurchased(@NonNull String productId, @Nullable PurchaseInfo details) {
        Toast.makeText(PremiumActivity.this, "Successfully Subscribed, Enjoy", Toast.LENGTH_LONG).show();
        editor.putString("subscribed", "1");
        editor.apply();
    }

    @Override
    public void onPurchaseHistoryRestored() {

    }

    @Override
    public void onBillingError(int errorCode, @Nullable Throwable error) {
    }

    @Override
    public void onBillingInitialized() {

        bp.loadOwnedPurchasesFromGoogleAsync(new BillingProcessor.IPurchasesResponseListener() {
            @Override
            public void onPurchasesSuccess() {
                Log.d("Purchased successful" , "Item successfully purchased");
            }

            @Override
            public void onPurchasesError() {
                Log.d("Purchased unsuccessful", "Item purchased error");
            }
        });


        try {
            if (bp.getSubscriptionPurchaseInfo("rephrase_monthly") != null || bp.getSubscriptionPurchaseInfo("rephrase_yearly") != null
                    || bp.getSubscriptionPurchaseInfo("rephrase_weekly") != null){

                purchaseInfo = bp.getSubscriptionPurchaseInfo("rephrase_monthly");
                purchaseInfo2 = bp.getSubscriptionPurchaseInfo("rephrase_yearly");
                purchaseInfo3 = bp.getSubscriptionPurchaseInfo("rephrase_weekly");

                if (purchaseInfo != null || purchaseInfo2 != null || purchaseInfo3 != null) {
                    if (purchaseInfo.purchaseData.autoRenewing || purchaseInfo2.purchaseData.autoRenewing || purchaseInfo3.purchaseData.autoRenewing) {
                        Toast.makeText(PremiumActivity.this, "Already Subscribed", Toast.LENGTH_SHORT).show();
                        editor.putString("subscribed", "1");
                        editor.apply();
                    } else {
                        Toast.makeText(PremiumActivity.this, "Not Subscribed", Toast.LENGTH_SHORT).show();
                        editor.putString("subscribed", "0");
                        editor.apply();
                    }
                } else {
                    editor.putString("subscribed", "0");
                    editor.apply();

                }
            }
        } catch (Exception e) {
            e.getStackTrace();
        }

    }

    @Override
    protected void onDestroy() {
        if (bp != null) {
            bp.release();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}

