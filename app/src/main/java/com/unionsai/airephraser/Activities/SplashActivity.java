package com.unionsai.airephraser.Activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;
import com.unionsai.airephraser.R;

public class SplashActivity extends AppCompatActivity implements BillingProcessor.IBillingHandler  {

    BillingProcessor bp;
    PurchaseInfo purchaseInfo;
    PurchaseInfo purchaseInfo2;
    PurchaseInfo purchaseInfo3;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;
    private BroadcastReceiver mNetworkReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        getSupportActionBar().hide();

        preferences = getApplicationContext().getSharedPreferences("subs", Context.MODE_PRIVATE);
        editor = preferences.edit();

        String licenseKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAq6+BpUdXwPzDzb921NJK1JNnIiBRXM++7YUKa6AJ0DcYJ+zHGoODxYT3at0u4o1Lfsns2Fo5HyOncgabn8e9+5AO9PtGlfJL0DiHLmhWRYBvm4fjtcNlAocHBzkSjxBL/b1u5rExCRJtNcHzVYQEDC75Db4X24zhmUEtQfA/FI5AuhFpiKavMpcpXqHaMB8+jp+ErKq58wMhjDnKdEKE2plVFz+2HsIC+0wC41lqzWND2EKib32c+XE8y6qbEffiO8MNSOJz3IWMyZ7/cTx9Q9+0jKr1vNgc+eV3eQPrGzul0/fYI+JluWR5mVjqEpAxgYOKw/qxQ9CLfjhzqOAT6wIDAQAB";
        // initializing bp

        bp = new BillingProcessor(SplashActivity.this,
                licenseKey,
                (BillingProcessor.IBillingHandler) this);
        bp.initialize();


        boolean monthlyTesting = bp.isSubscribed("rephrase_monthly");
        boolean yearlyTesting = bp.isSubscribed("rephrase_yearly");
        boolean weeklyTesting = bp.isSubscribed("rephrase_weekly");

        if (monthlyTesting || yearlyTesting || weeklyTesting){
            editor.putString("subscribed", "1");
            editor.apply();
        }
        else {
            editor.putString("subscribed", "0");
            editor.apply();
        }


        Thread thread = new Thread(){

            @Override
            public void run() {
                super.run();
                try {
                    sleep(2000);
                }
                catch (Exception e){
                    e.getStackTrace();
                }
                finally {
                    mNetworkReceiver = new BroadcastReceiver() {
                        @Override
                        public void onReceive(Context context, Intent intent) {
                            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
                            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
                            boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();
                            if (isConnected) {
                                Intent intent1 = new Intent(SplashActivity.this, LanguageMain.class);
                                startActivity(intent1);
                                finish();

                            } else {
                                // stay at splash activity and check for internet
                                // you can show a toast message or a dialog box to inform the user
                                Toast.makeText(context, "No internet connection", Toast.LENGTH_LONG).show();
                            }
                        }
                    };
                    registerReceiver(mNetworkReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
                }
            }

        }; thread.start();
    }

    @Override
    public void onProductPurchased(@NonNull String productId, @Nullable PurchaseInfo details) {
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

            }

            @Override
            public void onPurchasesError() {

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
                        editor.putString("subscribed", "1");
                        editor.apply();
                    }
                    else{
                        editor.putString("subscribed", "0");
                        editor.apply();
                    }
                }
                else {
                    editor.putString("subscribed", "0");
                    editor.apply();

                }
            }
        }
        catch (Exception e){
            e.getStackTrace();
        }

    }

    @Override
    protected void onDestroy() {
        if (bp != null) {
            bp.release();
        }
        unregisterReceiver(mNetworkReceiver);
        super.onDestroy();
    }
}
