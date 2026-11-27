/*
 * Created by Android Team MIS-SEG Year 2021
 * Copyright (c) 2021. Guanzon Central Office
 * Guanzon Bldg., Perez Blvd., Dagupan City, Pangasinan 2400
 * Project name : GhostRider_Android
 * Module : GhostRider_Android.app
 * Electronic Personnel Access Control Security System
 * project file created : 4/24/21 3:19 PM
 * project file last modified : 4/24/21 3:17 PM
 */

package org.rmj.guanzongroup.ghostrider.epacss.Activity;

import static org.rmj.g3appdriver.utils.ServiceScheduler.FIFTEEN_MINUTE_PERIODIC;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;

import com.google.android.material.textview.MaterialTextView;
import com.google.firebase.installations.FirebaseInstallations;
import com.google.firebase.messaging.FirebaseMessaging;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import org.rmj.g3appdriver.GCircle.room.Repositories.AppTokenManager;
import org.rmj.g3appdriver.etc.AppConfigPreference;
import org.rmj.g3appdriver.etc.AppConstants;
import org.rmj.g3appdriver.etc.MessageBox;
import org.rmj.g3appdriver.etc.TransparentToolbar;
import org.rmj.g3appdriver.utils.AppDirectoryCreator;
import org.rmj.g3appdriver.utils.ServiceScheduler;
import org.rmj.guanzongroup.authlibrary.Activity.Activity_Login;
import org.rmj.guanzongroup.ghostrider.epacss.BuildConfig;
import org.rmj.guanzongroup.ghostrider.epacss.R;
import org.rmj.guanzongroup.ghostrider.epacss.Service.DataDownloadService;
import org.rmj.guanzongroup.ghostrider.epacss.Service.GMessagingService;
import org.rmj.guanzongroup.ghostrider.epacss.ViewModel.VMSplashScreen;
import org.rmj.g3appdriver.etc.DialogDisclosure;

import java.util.ArrayList;
import java.util.List;

@SuppressLint("CustomSplashScreen")
public class Activity_SplashScreen extends AppCompatActivity{
    public static final String TAG = Activity_SplashScreen.class.getSimpleName();

    private VMSplashScreen mViewModel;

    private ProgressBar prgrssBar;
    private MaterialTextView lblVrsion;

    private MessageBox poMessage;

    private ActivityResultLauncher<String[]> poRequest;
    private ActivityResultLauncher<Intent> poLogin;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_splash_screen);

        mViewModel = new ViewModelProvider(this).get(VMSplashScreen.class);
        poMessage = new MessageBox(Activity_SplashScreen.this);

        prgrssBar = findViewById(R.id.progress_splashscreen);
        lblVrsion = findViewById(R.id.lbl_versionInfo);
        lblVrsion.setText(BuildConfig.VERSION_NAME);

        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> {
                    Log.e("FCM_DEBUG", "TOKEN = " + token);

                    AppTokenManager poToken = new AppTokenManager(getApplication());
                    poToken.SaveFirebaseToken(token);
                    AppConfigPreference.getInstance(this).setAppToken(token);
                })
                .addOnFailureListener(e -> {
                    Log.e("FCM_DEBUG", "ERROR", e);
                });

        new TransparentToolbar(Activity_SplashScreen.this).SetupActionbar();
        startService(new Intent(Activity_SplashScreen.this, GMessagingService.class));

        InitActivityResultLaunchers();
        InitializeAppContentDisclosure();

        AppDirectoryCreator loCreator = new AppDirectoryCreator();
        if(loCreator.createAppDirectory(Activity_SplashScreen.this)){
            Log.e(TAG, loCreator.getMessage());
        } else {
            Log.e(TAG, loCreator.getMessage());
        }
    }

    private void OpenPlayStoreAndExit() {
        String packageName = getPackageName();

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + packageName)
        );
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)
            ));
        }

        finishAffinity();
    }

    private void InitializeAppContentDisclosure(){

        boolean isFirstLaunch = AppConfigPreference.getInstance(Activity_SplashScreen.this).isAppFirstLaunch();
        if(isFirstLaunch) {

            DialogDisclosure dialogDisclosure = new DialogDisclosure(this);
            dialogDisclosure.initDialog(new DialogDisclosure.onDisclosure() {
                @Override
                public void onAccept() {
                    dialogDisclosure.dismiss();
                    CheckPermissions();
                }

                @Override
                public void onDecline() {
                    dialogDisclosure.dismiss();
                    finish();
                }
            });

            dialogDisclosure.setMessage("Guanzon Circle collects location data for Selfie Log, DCP and other major features of the app" +
                    " even when the app is closed or not in use.");

            dialogDisclosure.show();

            findViewById(R.id.lblFirstLaunchNotice).setVisibility(View.VISIBLE);

        } else {
            CheckPermissions();
        }
    }

    private void CheckPermissions(){
        List<String> lsPermissions = new ArrayList<>();
        if(ActivityCompat.checkSelfPermission(Activity_SplashScreen.this, Manifest.permission.INTERNET) != PackageManager.PERMISSION_GRANTED){
            lsPermissions.add(Manifest.permission.INTERNET);
        }
        if(ActivityCompat.checkSelfPermission(Activity_SplashScreen.this, Manifest.permission.ACCESS_NETWORK_STATE) != PackageManager.PERMISSION_GRANTED){
            lsPermissions.add(Manifest.permission.ACCESS_NETWORK_STATE);
        }
        if(ActivityCompat.checkSelfPermission(Activity_SplashScreen.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED){
            lsPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if(ActivityCompat.checkSelfPermission(Activity_SplashScreen.this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED){
            lsPermissions.add(Manifest.permission.READ_PHONE_STATE);
        }
        if(ActivityCompat.checkSelfPermission(Activity_SplashScreen.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED){
            lsPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        if(ActivityCompat.checkSelfPermission(Activity_SplashScreen.this, Manifest.permission.GET_ACCOUNTS) != PackageManager.PERMISSION_GRANTED){
            lsPermissions.add(Manifest.permission.GET_ACCOUNTS);
        }
        if(ActivityCompat.checkSelfPermission(Activity_SplashScreen.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED){
            lsPermissions.add(Manifest.permission.CAMERA);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if(ActivityCompat.checkSelfPermission(Activity_SplashScreen.this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED){
                lsPermissions.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
        poRequest.launch(lsPermissions.toArray(new String[0]));
    }

    private void InitializeAppData(){

        mViewModel.CheckVersion(new VMSplashScreen.OnCheckVersion() {
            @Override
            public void OnUpdated() {

                mViewModel.InitializeData(new VMSplashScreen.OnInitializeCallback() {
                    @Override
                    public void OnProgress(String args, int progress) {
                        prgrssBar.setProgress(progress);
                    }

                    @Override
                    public void OnSuccess() {
                        startActivity(new Intent(Activity_SplashScreen.this, Activity_Main.class));
                        finish();
                    }

                    @Override
                    public void OnNoSession() {
                        poLogin.launch(new Intent(Activity_SplashScreen.this, Activity_Login.class));
                    }

                    @Override
                    public void OnFailed(String message) {
                        poMessage.initDialog();
                        poMessage.setIcon(R.drawable.baseline_error_24);
                        poMessage.setTitle("Guanzon Circle");
                        poMessage.setMessage(message);
                        poMessage.setPositiveButton("Okay", (view, dialog) -> {
                            dialog.dismiss();
                            finish();
                        });
                        poMessage.show();
                    }
                });

            }

            @Override
            public void OnOutdated(String message) {
                poMessage.initDialog();
                poMessage.setIcon(R.drawable.baseline_error_24);
                poMessage.setTitle("Time for Update");
                poMessage.setMessage(message);
                poMessage.setPositiveButton("Okay", new MessageBox.DialogButton() {
                    @Override
                    public void OnButtonClick(View view, AlertDialog dialog) {
                        dialog.dismiss();
                        OpenPlayStoreAndExit();
                    }
                });
                poMessage.show();
            }

            @Override
            public void OnError(String message) {
                poMessage.initDialog();
                poMessage.setIcon(R.drawable.baseline_error_24);
                poMessage.setTitle("Application Error");
                poMessage.setMessage(message);
                poMessage.setPositiveButton("Okay", new MessageBox.DialogButton() {
                    @Override
                    public void OnButtonClick(View view, AlertDialog dialog) {
                        dialog.dismiss();
                        finishAffinity();
                    }
                });
                poMessage.show();
            }
        });
    }

    private void InitActivityResultLaunchers(){
        poRequest = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            InitializeAppData();
        });

        poLogin = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            Log.d(TAG, String.valueOf(result.getResultCode()));
            if (result.getResultCode() == RESULT_OK) {
                startActivity(new Intent(Activity_SplashScreen.this, Activity_Main.class));

                ServiceScheduler.scheduleJob(Activity_SplashScreen.this, DataDownloadService.class, FIFTEEN_MINUTE_PERIODIC, AppConstants.DataServiceID);
                finish();
            } else if (result.getResultCode() == RESULT_CANCELED) {
                finish();
            }
        });
    }
}