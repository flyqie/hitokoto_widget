package com.flyqie.hitokoto_widget.base;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.util.Logx;

public abstract class BaseActivity extends AppCompatActivity {
    public Activity currentActivity;
    protected Toolbar toolbar;
    protected int layoutResId = R.layout.activity_main;

    protected abstract void initLayoutResource();

    protected abstract void initData();

    protected abstract void initEvents();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        initLayoutResource();
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        super.onCreate(savedInstanceState);
        setCurrentActivity(this);
        initContentView();
        initData();
        initEvents();
    }

    protected void initContentView() {
        setContentView(this.layoutResId);
        initToolbar();
        applySystemBarInsets();
    }

    private void applySystemBarInsets() {
        getWindow().setNavigationBarContrastEnforced(false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(true);
        View contentView = findViewById(android.R.id.content);
        if (!(contentView instanceof ViewGroup) || ((ViewGroup) contentView).getChildCount() == 0) {
            return;
        }
        final View rootView = ((ViewGroup) contentView).getChildAt(0);
        final int rootLeft = rootView.getPaddingLeft();
        final int rootTop = rootView.getPaddingTop();
        final int rootRight = rootView.getPaddingRight();
        final int rootBottom = rootView.getPaddingBottom();
        final Toolbar bar = this.toolbar;
        final int toolbarBasePaddingTop = bar != null ? bar.getPaddingTop() : 0;
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(rootLeft + insets.left, rootTop, rootRight + insets.right, rootBottom + insets.bottom);
            if (bar != null) {
                bar.setPadding(bar.getPaddingLeft(), toolbarBasePaddingTop + insets.top, bar.getPaddingRight(), bar.getPaddingBottom());
            }
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(rootView);
    }

    public void initToolbar() {
        this.toolbar = (Toolbar) findViewById(R.id.toolbar);
        if (this.toolbar != null) {
            this.toolbar.setTitleTextColor(Color.parseColor("#ffffff"));
            setSupportActionBar(this.toolbar);
        }
        setHomeAsUpEnabled(false);
    }

    public void setHomeAsUpEnabled(boolean enabled) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(enabled);
            getSupportActionBar().setHomeButtonEnabled(enabled);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void setCurrentActivity(Activity activity) {
        this.currentActivity = activity;
    }

    public Activity getCurrentActivity() {
        return this.currentActivity;
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        Logx.debug("onPostCreate");
        getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimaryDark));
        getWindow().setNavigationBarColor(Color.parseColor("#00000000"));
    }
}
