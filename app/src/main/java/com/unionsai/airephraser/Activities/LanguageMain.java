package com.unionsai.airephraser.Activities;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;
import com.unionsai.airephraser.R;
import com.unionsai.airephraser.databinding.ActivityLanguageMainBinding;

public class LanguageMain extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityLanguageMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLanguageMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarLanguageMain.toolbar);

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_privacy)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_language_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        navigationView.setNavigationItemSelectedListener(
                menuItem -> {
                    int id = menuItem.getItemId();
                    if (id == R.id.nav_rate) {

                        String link = "http://play.google.com/store/apps/details?id=" + getPackageName();

                        Uri uri = Uri.parse(link);
                        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                        startActivity(intent);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                                Intent.FLAG_ACTIVITY_NEW_DOCUMENT |
                                Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                        try {
                            startActivity(intent);
                        } catch (ActivityNotFoundException e) {
                            startActivity(new Intent(Intent.ACTION_VIEW,
                                    Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName())));
                        }
                    } else if (id == R.id.nav_home) {
                        // Navigate to the home fragment
                        NavController navController1 = Navigation.findNavController(LanguageMain.this, R.id.nav_host_fragment_content_language_main);
                        navController1.navigate(R.id.nav_home);
                    } else if (id == R.id.nav_privacy) {
                        // Navigate to the privacy policy fragment
                        String privacyPolicy = "https://unionsaishan.blogspot.com/2023/05/ai-rephrase-privacy-policy.html";
                        Uri uri1 = Uri.parse(privacyPolicy);
                        Intent intent1 = new Intent(Intent.ACTION_VIEW, uri1);
                        startActivity(intent1);

                    } else if (id == R.id.nav_share) {
                        // Handle the share action
                        String appName = "AI Rephrase - Rephrase English Text";

                        String data = "Download \n\n" + appName + "\n" +
                                "http://play.google.com/store/apps/details?id=" + getPackageName();
                        Intent intent1 = new Intent();
                        intent1.setAction(Intent.ACTION_SEND);
                        intent1.setType("text/plain");
                        intent1.putExtra(Intent.EXTRA_TEXT, data);
                        startActivity(intent1);
                    } else if (id == R.id.nav_premium) {
                        // Handling the premium action
                        Intent intent = new Intent(LanguageMain.this, PremiumActivity.class);
                        startActivity(intent);
                    } else if (id == R.id.nav_contact){
                        String[] emailAddresses = {"contactunions@gmail.com"};
                        String subject = "AI Rephrase - Contact";
                        
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setType("message/rfc822");
                        intent.putExtra(Intent.EXTRA_EMAIL, emailAddresses);
                        intent.putExtra(Intent.EXTRA_SUBJECT, subject);

// Set the package name of the Gmail app
                        intent.setPackage("com.google.android.gm");
                        startActivity(intent);

                    }
                    // Close the navigation drawer
                    DrawerLayout drawer1 = binding.drawerLayout;
                    drawer1.closeDrawer(GravityCompat.START);
                    return true;
                });


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.language_main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_language_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}