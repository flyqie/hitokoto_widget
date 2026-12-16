package com.flyqie.hitokoto_widget.ui;

import android.widget.TextView;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.util.Constants;
import com.flyqie.hitokoto_widget.util.SPUtils;

public class StatisticsActivity extends BaseActivity {
    private TextView statisticsTextView;

    @Override
    protected void initData() {
    }

    @Override
    protected void initEvents() {
    }

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_statistics;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_statistics));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
        this.statisticsTextView = (TextView) findViewById(R.id.tv_statistics);
    }

    @Override
    protected void onResume() {
        super.onResume();
        int singleClickCount = SPUtils.getInt(getApplication(), Constants.PREFS_STATISTICS, Constants.KEY_SINGLE_CLICK_COUNT, 0);
        int doubleClickCount = SPUtils.getInt(getApplication(), Constants.PREFS_STATISTICS, Constants.KEY_DOUBLE_CLICK_COUNT, 0);
        int doubleClickInterval = SPUtils.getInt(getApplication(), Constants.PREFS_STATISTICS, Constants.KEY_DOUBLE_CLICK_INTERVAL, 300);
        this.statisticsTextView.setText(getString(R.string.statistics_content, SPUtils.getInt(getApplication(), Constants.PREFS_STATISTICS, Constants.KEY_REFRESH_COUNT, 0), singleClickCount, doubleClickCount, doubleClickInterval));
    }
}
