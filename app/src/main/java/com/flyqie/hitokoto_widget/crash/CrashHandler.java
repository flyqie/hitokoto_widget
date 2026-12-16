package com.flyqie.hitokoto_widget.crash;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Looper;
import android.os.Process;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.util.Logx;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Properties;

public class CrashHandler implements Thread.UncaughtExceptionHandler {

    @SuppressLint("StaticFieldLeak")
    private static CrashHandler instance;
    private static final Object LOCK = new Object();

    private Thread.UncaughtExceptionHandler defaultHandler;
    private Context context;
    private Properties crashInfo = new Properties();

    private CrashHandler() {
    }

    public static CrashHandler getInstance() {
        if (instance == null) {
            synchronized (LOCK) {
                if (instance == null) {
                    instance = new CrashHandler();
                }
            }
        }
        return instance;
    }

    public void init(Context context) {
        this.context = context;
        this.defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(this);
        deleteExpiredCrashFiles(5);
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        if (!handleException(throwable) && this.defaultHandler != null) {
            this.defaultHandler.uncaughtException(thread, throwable);
            return;
        }
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException e) {
            Log.e("CrashHandler", "Error : ", e);
        }
        Process.killProcess(Process.myPid());
        System.exit(10);
    }

    private boolean handleException(Throwable throwable) {
        if (throwable == null) {
            Log.w("CrashHandler", "handleException --- ex==null");
            return true;
        }
        if (throwable.getLocalizedMessage() == null) {
            return false;
        }
        collectDeviceInfo(this.context);
        final File crashFile = saveCrashReport(throwable);
        new Thread() {
            @Override
            public void run() {
                Looper.prepare();
                String message = CrashHandler.this.context.getString(R.string.crash_app_stopped);
                if (crashFile != null && crashFile.exists()) {
                    message = CrashHandler.this.context.getString(R.string.crash_app_stopped_with_log, crashFile.getName());
                }
                Toast.makeText(CrashHandler.this.context, message, Toast.LENGTH_LONG).show();
                Looper.loop();
            }
        }.start();
        return true;
    }

    private String getStackTraceString(Throwable throwable) {
        StringWriter stringWriter = new StringWriter();
        throwable.printStackTrace(new PrintWriter(stringWriter));
        return stringWriter.toString() + "\n";
    }

    private File saveCrashReport(Throwable throwable) {
        String crashDir = getCrashDirPath(this.context);
        if (TextUtils.isEmpty(crashDir)) {
            return null;
        }
        keepLatestCrashFiles(9);
        String stackTrace = getStackTraceString(throwable);
        this.crashInfo.put("EXCEPTION", throwable.getLocalizedMessage());
        this.crashInfo.put("STACK_TRACE", stackTrace);
        try {
            File file = new File(crashDir, "crash-" + System.currentTimeMillis() + ".txt");
            File parentFile = file.getParentFile();
            if (!parentFile.exists() && !parentFile.mkdirs()) {
                return null;
            }
            String stackTraceProperty = this.crashInfo.getProperty("STACK_TRACE");
            this.crashInfo.remove("STACK_TRACE");
            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                this.crashInfo.store(outputStream, "");
                outputStream.write(("STACK_TRACE=" + stackTraceProperty).getBytes(StandardCharsets.UTF_8));
                outputStream.flush();
            }
            return file;
        } catch (Exception e) {
            Log.e("CrashHandler", "an error occurred while writing report file...", e);
            return null;
        }
    }

    public void collectDeviceInfo(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 1);
            if (packageInfo != null) {
                this.crashInfo.put("versionName", packageInfo.versionName == null ? "not set" : packageInfo.versionName);
                this.crashInfo.put("versionCode", "" + packageInfo.versionCode);
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("CrashHandler", "Error while collect package info", e);
        }
        for (Field field : Build.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);
                this.crashInfo.put(field.getName(), "" + field.get(null));
                Log.d("CrashHandler", field.getName() + " : " + field.get(null));
            } catch (Exception e) {
                Log.e("CrashHandler", "Error while collect crash info", e);
            }
        }
    }

    public static String getCrashDirPath(Context context) {
        File externalFilesDir = context.getExternalFilesDir(null);
        if (externalFilesDir == null) {
            return null;
        }
        File crashDir = new File(externalFilesDir, "crash");
        if (crashDir.exists() || crashDir.mkdirs()) {
            return crashDir.getAbsolutePath();
        }
        return null;
    }

    public void deleteExpiredCrashFiles(final int days) {
        String crashDir = getCrashDirPath(this.context);
        if (TextUtils.isEmpty(crashDir)) {
            return;
        }
        for (File file : new File(crashDir).listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                try {
                    long timestamp = Long.parseLong(name.substring(name.indexOf("-") + 1, name.indexOf(".")));
                    long elapsed = System.currentTimeMillis() - timestamp;
                    Log.d("CrashHandler", "fileTimestamps:" + timestamp + ",diff:" + elapsed);
                    return elapsed > ((long) ((((days * 24) * 60) * 60) * 1000));
                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        })) {
            file.delete();
        }
        keepLatestCrashFiles(10);
    }

    public void keepLatestCrashFiles(int maxCount) {
        String crashDir = getCrashDirPath(this.context);
        if (TextUtils.isEmpty(crashDir)) {
            return;
        }
        File[] files = new File(crashDir).listFiles();
        Arrays.sort(files, new Comparator<File>() {
            @Override
            public int compare(File first, File second) {
                return first.lastModified() < second.lastModified() ? 1 : -1;
            }
        });
        for (int i = 0; i < files.length; i++) {
            Logx.debug(files[i].getName());
            if (i > maxCount - 1) {
                files[i].delete();
            }
        }
    }

    public static File getLatestCrashFile(Context context) {
        String crashDir = getCrashDirPath(context);
        if (TextUtils.isEmpty(crashDir)) {
            return null;
        }
        File[] files = new File(crashDir).listFiles();
        Arrays.sort(files, new Comparator<File>() {
            @Override
            public int compare(File first, File second) {
                return first.lastModified() < second.lastModified() ? 1 : -1;
            }
        });
        if (files.length > 0) {
            return files[0];
        }
        return null;
    }
}
