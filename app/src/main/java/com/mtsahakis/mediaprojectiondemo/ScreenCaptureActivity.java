package com.mtsahakis.mediaprojectiondemo;

import android.Manifest;
import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

import androidx.core.app.ActivityCompat;

import java.io.File;


public class ScreenCaptureActivity extends Activity {

    private static final int REQUEST_CODE = 100;

    /****************************************** Activity Lifecycle methods ************************/
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

//        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 300);
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 400);
        // start projection
        Button startButton = findViewById(R.id.startButton);
        startButton.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                startProjection();
            }
        });

        // stop projection
        Button stopButton = findViewById(R.id.stopButton);
        stopButton.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
//                Intent intent = new Intent();
//                intent.setType("image/*");
//                intent.setAction(Intent.ACTION_GET_CONTENT);
//
//                startActivityForResult(intent,200);
                stopProjection();
            }
        });
          ScreenCaptureService.context=this;
          ScreenCaptureService.activity=this;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if(requestCode==300){
            Log.d("NICK","status: "+resultCode);
        }
        if(requestCode==200){
            if(resultCode==Activity.RESULT_OK){
                String fullFilePath = UriUtils.getPathFromUri(this,data.getData());

                File file=new File(fullFilePath);
                Log.d("NICK","path: "+file.getAbsolutePath());

//                Log.d("NICK","path: "+file.getAbsolutePath());
//                Intent sharingIntent = new Intent(Intent.ACTION_VIEW);
//                sharingIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
////                sharingIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                sharingIntent.setData(Uri.fromFile(file));
//                sharingIntent.setType("image/*");
//                Intent chooserIntent = Intent.createChooser(sharingIntent, "Open With");
////                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//
//                startActivity(chooserIntent);
            }
        }
        if (requestCode == REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                startService(com.mtsahakis.mediaprojectiondemo.ScreenCaptureService.getStartIntent(this, resultCode, data));
            }
        }
    }

    /****************************************** UI Widget Callbacks *******************************/
    private void startProjection() {
        MediaProjectionManager mProjectionManager =
                (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        startActivityForResult(mProjectionManager.createScreenCaptureIntent(), REQUEST_CODE);
    }

    private void stopProjection() {
        startService(ScreenCaptureService.getStopIntent(this));
    }

}