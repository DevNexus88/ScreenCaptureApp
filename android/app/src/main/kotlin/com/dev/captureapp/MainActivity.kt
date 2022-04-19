package com.dev.captureapp

import android.Manifest
import android.content.Intent
import android.hardware.*
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.os.Environment
import android.os.PersistableBundle
import android.util.Log
import androidx.annotation.NonNull
import androidx.core.app.ActivityCompat
import com.squareup.seismic.ShakeDetector
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import java.io.File


class MainActivity: FlutterActivity(), ShakeDetector.Listener{
    private val CHANNEL = "auto_capture"
    private val REQUEST_CODE = 100
    override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
        super.onCreate(savedInstanceState, persistentState)
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            400
        )
        //init shake
        val sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        val sd = ShakeDetector(this)

        // A non-zero delay is required for Android 12 and up (https://github.com/square/seismic/issues/24)
        val sensorDelay = SensorManager.SENSOR_DELAY_GAME

        sd.start(sensorManager, sensorDelay)
//        sd.setSensitivity()
        ScreenCaptureService.context = this
        ScreenCaptureService.activity = this
    }
    override fun configureFlutterEngine(@NonNull flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler {
                call, result ->
                if(call.method=="turn_on"){
                    turnOn()
                    result.success(true)
                }else if(call.method=="turn_off"){
                    turnOff()
                    result.success(true)
                }else if(call.method=="get_image_path"){
                    result.success(getImagePath())
                }else if (call.method=="check_service_running"){
                    var isRunning=  isMyServiceRunning()
                    result.success(isRunning)
                }else if (call.method=="set_image_scale"){
                    Log.d("NICK","scale "+call.arguments())
                    ScreenCaptureService.imageScale=call.arguments()
                }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(requestCode==REQUEST_CODE){
            if (resultCode == RESULT_OK) {
                startService(ScreenCaptureService.getStartIntent(applicationContext, resultCode, data))
                isMyServiceRunning()
            }
        }
    }
   private fun turnOn(){

//        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 300);

       val mProjectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
       startActivityForResult(
           mProjectionManager.createScreenCaptureIntent(),
           REQUEST_CODE
       )
    }
    private fun turnOff(){
        startService(ScreenCaptureService.getStopIntent(this))
    }
    private fun getImagePath():String{
        var dcimDir= Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM)
        var directory:File=  File(dcimDir.absolutePath+"/Screenshots")
        var files=directory.listFiles()

        return files.last().absolutePath

    }
    private fun isMyServiceRunning(): Boolean {
        var  isRunning= ScreenCaptureService.isRunning()
        Log.d("NICK","isRunning: "+isRunning)
        return isRunning
    //
//        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
//        Log.d("NICK","serviceclass: "+serviceClass.simpleName)
//        manager.getSer
//        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
//            Log.d("NICK","service: "+service.service.className)
//
//            if (serviceClass.simpleName == service.service.className) {
//                return true
//            }
//        }
//        return false
    }

    override fun hearShake() {

    }



}
