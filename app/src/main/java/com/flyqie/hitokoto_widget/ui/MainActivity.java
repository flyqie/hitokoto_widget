package com.flyqie.hitokoto_widget.ui;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.manager.APIConfig;
import com.flyqie.hitokoto_widget.manager.HitokotoRefreshScheduler;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.util.SPUtils;

public class MainActivity extends BaseActivity {
    private PrefsFragment prefsFragment;

    @Override
    public void initData() {
    }

    @Override
    public void initEvents() {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isAutoRefreshEnabled((Context) this)) {
            HitokotoRefreshScheduler.start(this, false);
        }
        checkFirstRunAndVersion();
    }

    public void checkFirstRunAndVersion() {
        if (SPUtils.isFirstRun(this)) {
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getCurrentActivity());
            builder.setTitle(R.string.title_first_run);
            builder.setMessage(R.string.msg_first_run);
            builder.setCancelable(false);
            builder.setPositiveButton(R.string.action_ok, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int which) {
                }
            });
            builder.create().show();
        }
        if (SPUtils.isFirstRunInNewVersion(this)) {
            initDefaultApiConfig();
        }
    }

    private void initDefaultApiConfig() {
        APIConfig.initDefaultConfig(getCurrentActivity());
    }

    @Override
    protected void onPause() {
        super.onPause();
        Logx.debug("MainActivity onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_main;
    }

    @Override
    public void initContentView() {
        super.initContentView();
        this.prefsFragment = new PrefsFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.content, this.prefsFragment).commit();
    }

    private boolean isAutoRefreshEnabled(Context context) {
        return SPUtils.getBoolean(context.getApplicationContext(), "com.flyqie.hitokoto_widget_preferences", "checkbox_auto_refresh", true);
    }
}
