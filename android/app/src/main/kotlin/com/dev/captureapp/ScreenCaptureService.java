package com.dev.captureapp;

import static com.squareup.seismic.ShakeDetector.SENSITIVITY_LIGHT;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.view.Display;
import android.view.OrientationEventListener;
import android.view.WindowManager;

import androidx.annotation.RequiresApi;
import androidx.core.util.Pair;

import com.squareup.seismic.ShakeDetector;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Date;
import java.util.Objects;

import io.flutter.embedding.android.FlutterActivity;

public class ScreenCaptureService extends Service implements ShakeDetector.Listener,ImageReader.OnImageAvailableListener ,  SensorEventListener{

    private static final String TAG = "ScreenCaptureService";
    private static final String RESULT_CODE = "RESULT_CODE";
    private static final String DATA = "DATA";
    private static final String ACTION = "ACTION";
    private static final String START = "START";
    private static final String STOP = "STOP";
    private static final String SCREENCAP_NAME = "screencap";

    private static int IMAGES_PRODUCED;

    private MediaProjection mMediaProjection;
    private String mStoreDir;
    private ImageReader mImageReader;
    private Handler mHandler;
    private Display mDisplay;
    private VirtualDisplay mVirtualDisplay;
    private int mDensity;
    private int mWidth;
    private int mHeight;
    private int mRotation;

    private OrientationChangeCallback mOrientationChangeCallback;
    public static  Context context;
    public static Activity activity;
    public static int imageScale=1;
    private OpenFilePlugin openFilePlugin;
    private static boolean isRunning;
//    public boolean isMyServiceRunning() {
//        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
//        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
//            if (this.getClass().getName().equals(service.service.getClassName())) {
//                return true;
//            }
//        }
//        return false;
//    }
    public static Intent getStartIntent(Context context, int resultCode, Intent data) {
        Intent intent = new Intent(context, ScreenCaptureService.class);
        intent.putExtra(ACTION, START);
        intent.putExtra(RESULT_CODE, resultCode);
        intent.putExtra(DATA, data);
        return intent;
    }

    public static Intent getStopIntent(Context context) {
        Intent intent = new Intent(context, ScreenCaptureService.class);
        intent.putExtra(ACTION, STOP);
        return intent;
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private static boolean isStartCommand(Intent intent) {
        return intent.hasExtra(RESULT_CODE) && intent.hasExtra(DATA)
                && intent.hasExtra(ACTION) && Objects.equals(intent.getStringExtra(ACTION), START);
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private static boolean isStopCommand(Intent intent) {
        return intent.hasExtra(ACTION) && Objects.equals(intent.getStringExtra(ACTION), STOP);
    }

    private static int getVirtualDisplayFlags() {
        return DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY | DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC;
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    @Override
    public void hearShake() {
        if(reader!=null){
            FileOutputStream fos = null;
            Bitmap bitmap = null;
            final String path=mStoreDir +"/Screenshots" +"/myscreen_" + new Date().getTime() + ".jpeg";
            File file=new File(path);
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            try (Image image = mImageReader.acquireLatestImage()) {
                if (image != null) {

                    Image.Plane[] planes = image.getPlanes();
                    ByteBuffer buffer = planes[0].getBuffer();
                    int pixelStride = planes[0].getPixelStride();
                    int rowStride = planes[0].getRowStride();
                    int rowPadding = rowStride - pixelStride * mWidth;

                    // create bitmap
                    int width=mWidth*imageScale;
                    int height=mHeight*imageScale;
                    bitmap = Bitmap.createBitmap(mWidth + rowPadding / pixelStride, mHeight, Bitmap.Config.ARGB_8888);
                    bitmap.copyPixelsFromBuffer(buffer);
                    Bitmap resizedBitmap = Bitmap.createScaledBitmap(
                            bitmap, width, height, false);

                    // write bitmap to a file
                    Log.d("NICK",path);
                    fos = new FileOutputStream(path);

                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                    IMAGES_PRODUCED++;


                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {

                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException ioe) {
                        ioe.printStackTrace();
                    }
                }

                if (bitmap != null) {
                    bitmap.recycle();
                }
                startActivity(
                        FlutterActivity
                                .withNewEngine()
                                .initialRoute("/image_view")
                                .build(this).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

                );
//                openFilePlugin.openFile(path);
//                Intent sharingIntent = new Intent(Intent.ACTION_VIEW);
//                sharingIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                sharingIntent.setData(Uri.parse(path));
//                sharingIntent.setType("image/*");
//
//                Intent chooserIntent = Intent.createChooser(sharingIntent, "Open With");
//                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//
//                startActivity(chooserIntent);
//                Intent intent2 = new Intent();
//                intent2.setType("image/*");
//                intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                intent2.setAction(Intent.ACTION_GET_CONTENT);
//                startActivity(Intent.createChooser(intent2, "Select Picture"));
//                Log.e(TAG, "captured image: " + IMAGES_PRODUCED);
//                Intent intent= new Intent(Intent.ACTION_VIEW);
//                Uri uri=Uri.parse(path);
//                intent.setDataAndType(uri,"image/*");
////                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                intent.putExtra(Intent.EXTRA_STREAM,uri);
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                startActivity(intent);

            }
        }

    }
    ImageReader reader;
    @Override
    public void onImageAvailable(ImageReader reader) {
        this.reader=reader;
    }
    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
//        Sensor mySensor = sensorEvent.sensor;
//
    //        if (mySensor.getType() == Sensor.TYPE_ACCELEROMETER) {
//            float x = sensorEvent.values[0];
//            float y = sensorEvent.values[1];
//            float z = sensorEvent.values[2];
//
//            long curTime = System.currentTimeMillis();
//            if ((curTime - lastUpdate) > 10) {
//                long diffTime = (curTime - lastUpdate);
//                lastUpdate = curTime;
//
//                speed = Math.abs(x + y + z - last_x - last_y - last_z) / diffTime * 10000;
//                distance = Math.abs(x + y + z - last_x - last_y - last_z);
//                if (speed > SHAKE_THRESHOLD) {
//                    //Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
//                    //Intent intent1 = getPackageManager().getLaunchIntentForPackage("com.android.chrome");
//                    //startActivity(intent);
//                    for(long i = 0; i < 20; i++){
//                        try {
//                            Thread.sleep(50);
//                        } catch (InterruptedException e) {
//                            e.printStackTrace();
//                        }
//                        if(speed > SHAKE_THRESHOLD) {
//                            shakeCount++;
//                        }
//                    }
//                }
//
//                last_x = x;
//                last_y = y;
//                last_z = z;
//            }
//        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }

    private class ImageAvailableListener implements ImageReader.OnImageAvailableListener {
        int count=0;
        @Override
        public void onImageAvailable(ImageReader reader) {

            FileOutputStream fos = null;
            Bitmap bitmap = null;
            try (Image image = mImageReader.acquireLatestImage()) {
                if (image != null&&count<5) {
                    count++;
                    Image.Plane[] planes = image.getPlanes();
                    ByteBuffer buffer = planes[0].getBuffer();
                    int pixelStride = planes[0].getPixelStride();
                    int rowStride = planes[0].getRowStride();
                    int rowPadding = rowStride - pixelStride * mWidth;

                    // create bitmap
                    bitmap = Bitmap.createBitmap(mWidth + rowPadding / pixelStride, mHeight, Bitmap.Config.ARGB_8888);
                    bitmap.copyPixelsFromBuffer(buffer);

                    // write bitmap to a file
                    fos = new FileOutputStream(mStoreDir + "/myscreen_" + IMAGES_PRODUCED + ".png");
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);

                    IMAGES_PRODUCED++;
                    Log.e(TAG, "captured image: " + IMAGES_PRODUCED);
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException ioe) {
                        ioe.printStackTrace();
                    }
                }

                if (bitmap != null) {
                    bitmap.recycle();
                }

            }
        }


    }

    private class OrientationChangeCallback extends OrientationEventListener {

        OrientationChangeCallback(Context context) {
            super(context);
        }

        @Override
        public void onOrientationChanged(int orientation) {
            final int rotation = mDisplay.getRotation();
            if (rotation != mRotation) {
                mRotation = rotation;
                try {
                    // clean up
                    if (mVirtualDisplay != null) mVirtualDisplay.release();
                    if (mImageReader != null) mImageReader.setOnImageAvailableListener(null, null);

                    // re-create virtual display depending on device width / height
                    createVirtualDisplay();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private class MediaProjectionStopCallback extends MediaProjection.Callback {
        @Override
        public void onStop() {
            Log.e(TAG, "stopping projection.");
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (mVirtualDisplay != null) mVirtualDisplay.release();
                    if (mImageReader != null) mImageReader.setOnImageAvailableListener(null, null);
                    if (mOrientationChangeCallback != null) mOrientationChangeCallback.disable();
                    mMediaProjection.unregisterCallback(MediaProjectionStopCallback.this);
                }
            });
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    @Override
    public void onCreate() {
        super.onCreate();

        this.openFilePlugin=new OpenFilePlugin(context,activity);

        Log.e("NICK","init custructor");
        //init shake
        SensorManager sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        ShakeDetector sd = new ShakeDetector(this);

        // A non-zero delay is required for Android 12 and up (https://github.com/square/seismic/issues/24)
        int sensorDelay = SensorManager.SENSOR_DELAY_GAME;

        sd.start(sensorManager, sensorDelay);
        sd.setSensitivity(SENSITIVITY_LIGHT);


        // create store dir
        File externalFilesDir=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
//        File externalFilesDir =Environment.getExternalStorageDirectory()+"/"+Environment.DIRECTORY_DCIM;
//        String dirPath=Environment.getExternalStorageDirectory()+"/"+Environment.DIRECTORY_DCIM+"/";
        if (externalFilesDir!=null) {
//            mStoreDir = dirPath + "/screenshots/";
//            mStoreDir= new File(dirPath).getAbsolutePath();
            mStoreDir=externalFilesDir.getAbsolutePath();
            File storeDirectory = new File(mStoreDir);
            if (!storeDirectory.exists()) {
                boolean success = storeDirectory.mkdirs();
                if (!success) {
                    Log.e(TAG, "failed to create file storage directory.");
                    stopSelf();
                }
            }
        } else {
            Log.e(TAG, "failed to create file storage directory, getExternalFilesDir is null.");
            stopSelf();
        }

//        // start capture handling thread
//        new Thread() {
//            @Override
//            public void run() {
//                Looper.prepare();
//                mHandler = new Handler();
//                Looper.loop();
//            }
//        }.start();
        mHandler = new Handler();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        isRunning=true;
        Log.d("NICK","onStartCommand");
        if (isStartCommand(intent)) {
            // create notification
            Pair<Integer, Notification> notification =NotificationUtils.getNotification(this);
            startForeground(notification.first, notification.second);
            // start projection
            int resultCode = intent.getIntExtra(RESULT_CODE, Activity.RESULT_CANCELED);
            Intent data = intent.getParcelableExtra(DATA);
            startProjection(resultCode, data);
        } else if (isStopCommand(intent)) {
            stopProjection();
            stopSelf();
        } else {
            stopSelf();
        }

        return START_STICKY;
    }

    private void startProjection(int resultCode, Intent data) {
        Log.d("NICK","startProjection");
        MediaProjectionManager mpManager =
                (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        if (mMediaProjection == null) {
            mMediaProjection = mpManager.getMediaProjection(resultCode, data);
            if (mMediaProjection != null) {
                // display metrics
                mDensity = Resources.getSystem().getDisplayMetrics().densityDpi;
                WindowManager windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
                mDisplay = windowManager.getDefaultDisplay();

                // create virtual display depending on device width / height
                createVirtualDisplay();

                // register orientation change callback
                mOrientationChangeCallback = new OrientationChangeCallback(this);
                if (mOrientationChangeCallback.canDetectOrientation()) {
                    mOrientationChangeCallback.enable();
                }

                // register media projection stop callback
                mMediaProjection.registerCallback(new MediaProjectionStopCallback(), mHandler);
            }
        }
    }

    private void stopProjection() {
        if (mHandler != null) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (mMediaProjection != null) {
                        mMediaProjection.stop();
                        isRunning=false;
                    }
                }
            });
        }
    }

    @SuppressLint("WrongConstant")
    private void createVirtualDisplay() {
        // get width and height
        mWidth = Resources.getSystem().getDisplayMetrics().widthPixels;
        mHeight = Resources.getSystem().getDisplayMetrics().heightPixels;

        // start capture reader
        mImageReader = ImageReader.newInstance(mWidth, mHeight, PixelFormat.RGBA_8888, 2);
        mVirtualDisplay = mMediaProjection.createVirtualDisplay(SCREENCAP_NAME, mWidth, mHeight,
                mDensity, getVirtualDisplayFlags(), mImageReader.getSurface(), null, mHandler);
        mImageReader.setOnImageAvailableListener(this, mHandler);
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        super.onDestroy();
    }
    public static boolean isRunning() {
        return isRunning;
    }
}