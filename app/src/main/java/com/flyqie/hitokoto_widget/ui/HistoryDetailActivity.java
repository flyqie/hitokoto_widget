package com.flyqie.hitokoto_widget.ui;

import androidx.appcompat.widget.AppCompatButton;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.bean.HistoryBean;
import com.flyqie.hitokoto_widget.manager.CustomHitokotoManager;
import com.flyqie.hitokoto_widget.manager.RefreshTool;
import com.flyqie.hitokoto_widget.util.Logx;
import org.json.JSONException;
import org.json.JSONObject;

public class HistoryDetailActivity extends BaseActivity {
    private HistoryBean historyBean;
    private TextView hitokotoTextView;
    private TextView sourceTextView;
    private TextView fromTextView;
    private TextView timeTextView;
    private AppCompatButton saveButton;
    private boolean isSavedToLocal = false;

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_history_detail;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_history_detail));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
        this.hitokotoTextView = (TextView) findViewById(R.id.tv_hitokoto);
        this.sourceTextView = (TextView) findViewById(R.id.tv_source);
        this.fromTextView = (TextView) findViewById(R.id.tv_from);
        this.timeTextView = (TextView) findViewById(R.id.tv_time);
        this.saveButton = (AppCompatButton) findViewById(R.id.btn_save);
        findViewById(R.id.btn_use).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (HistoryDetailActivity.this.historyBean == null) {
                    return;
                }
                RefreshTool.updateAllWidgets(HistoryDetailActivity.this.getCurrentActivity(), HistoryDetailActivity.this.historyBean.toString(), HistoryDetailActivity.this.historyBean.getFrom(), HistoryDetailActivity.this.getString(R.string.use_success_msg));
            }
        });
    }

    @Override
    protected void initData() {
        if (getIntent() == null) {
            finish();
        }
        String beanJson = getIntent().getStringExtra("beanJsonStr");
        if (TextUtils.isEmpty(beanJson)) {
            finish();
        }
        try {
            JSONObject json = new JSONObject(beanJson);
            Logx.debug("detail:" + beanJson);
            this.historyBean = new HistoryBean(json);
            this.hitokotoTextView.setText(this.historyBean.getHitokoto());
            this.sourceTextView.setText(this.historyBean.getSource());
            this.fromTextView.setText(this.historyBean.getFrom());
            this.timeTextView.setText(this.historyBean.getFormattedTime(this, true));
            updateSaveButtonState();
        } catch (JSONException e) {
            e.printStackTrace();
            finish();
        }
    }

    private void updateSaveButtonState() {
        if (CustomHitokotoManager.findIndexByField(this.historyBean.getHitokoto(), "hitokoto", CustomHitokotoManager.loadHitokotos(getApplicationContext())) == -1) {
            this.isSavedToLocal = false;
            this.saveButton.setText(R.string.save_to_local_data);
        } else {
            this.isSavedToLocal = true;
            this.saveButton.setText(R.string.remove_from_local_data);
        }
    }

    @Override
    protected void initEvents() {
        this.saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                HistoryDetailActivity.this.toggleSaveToLocal();
            }
        });
    }

    private void toggleSaveToLocal() {
        try {
            if (this.isSavedToLocal) {
                CustomHitokotoManager.deleteHitokoto(getApplicationContext(), this.historyBean.getHitokoto(), true);
            } else {
                CustomHitokotoManager.saveHitokoto(getApplicationContext(), this.historyBean.getHitokoto(), this.historyBean.getSource(), true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this.currentActivity, getString(R.string.msg_operation_failed, e.getMessage()), Toast.LENGTH_SHORT).show();
        }
        updateSaveButtonState();
    }
}
