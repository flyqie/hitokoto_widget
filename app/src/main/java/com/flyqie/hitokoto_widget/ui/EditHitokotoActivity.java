package com.flyqie.hitokoto_widget.ui;

import android.content.Intent;
import android.graphics.Paint;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.manager.CustomHitokotoManager;
import com.flyqie.hitokoto_widget.widget.HitokotoWidgetProvider;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class EditHitokotoActivity extends BaseActivity {
    private TextInputLayout contentInputLayout;
    private TextInputLayout sourceInputLayout;
    private TextView countTextView;
    private TextView openFileTextView;
    private FloatingActionButton saveFab;
    private String originalHitokoto;
    private String originalSource;

    @Override
    protected void onResume() {
        super.onResume();
        refreshCount();
    }

    private void refreshCount() {
        JSONArray hitokotos = CustomHitokotoManager.loadHitokotos(getCurrentActivity());
        this.countTextView.setText(getString(R.string.custom_hitokoto_count, hitokotos.length()));
    }

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_edit_hitokoto;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        this.contentInputLayout = (TextInputLayout) findViewById(R.id.act_custom_edt_hitokoto);
        this.sourceInputLayout = (TextInputLayout) findViewById(R.id.act_custom_edt_source);
        this.saveFab = (FloatingActionButton) findViewById(R.id.act_custom_fab);
        this.countTextView = (TextView) findViewById(R.id.act_custom_count);
        this.openFileTextView = (TextView) findViewById(R.id.act_custom_open);
        if (this.openFileTextView != null) {
            this.openFileTextView.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG);
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_edit_local_hitokoto));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
    }

    @Override
    protected void initData() {
        Intent intent = getIntent();
        if (intent != null) {
            this.originalHitokoto = intent.getStringExtra("hitokoto");
            this.originalSource = intent.getStringExtra("source");
            this.contentInputLayout.getEditText().setText(this.originalHitokoto);
            this.sourceInputLayout.getEditText().setText(this.originalSource);
        }
    }

    @Override
    protected void initEvents() {
        this.saveFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    String content = EditHitokotoActivity.this.contentInputLayout.getEditText().getText().toString();
                    String source = EditHitokotoActivity.this.sourceInputLayout.getEditText().getText().toString();
                    if (TextUtils.isEmpty(content)) {
                        EditHitokotoActivity.this.contentInputLayout.setErrorEnabled(true);
                        EditHitokotoActivity.this.contentInputLayout.setError(EditHitokotoActivity.this.getString(R.string.msg_custom_content_empty));
                        return;
                    }
                    if (CustomHitokotoManager.updateHitokoto(EditHitokotoActivity.this.getCurrentActivity(), EditHitokotoActivity.this.originalHitokoto, content, EditHitokotoActivity.this.originalSource, source)) {
                        EditHitokotoActivity.this.contentInputLayout.setErrorEnabled(false);
                        EditHitokotoActivity.this.refreshCount();
                        Intent intent = new Intent(EditHitokotoActivity.this.getCurrentActivity(), (Class<?>) HitokotoWidgetProvider.class);
                        intent.setAction("com.flyqie.hitokoto_widget.custom");
                        JSONObject json = new JSONObject();
                        json.put("hitokoto", content);
                        json.put("source", source);
                        intent.putExtra("hitokoto", json.toString());
                        EditHitokotoActivity.this.getCurrentActivity().sendBroadcast(intent);
                        EditHitokotoActivity.this.finish();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    EditHitokotoActivity.this.contentInputLayout.setErrorEnabled(true);
                    EditHitokotoActivity.this.contentInputLayout.setError(EditHitokotoActivity.this.getString(R.string.msg_custom_write_failed));
                } catch (JSONException e2) {
                    EditHitokotoActivity.this.contentInputLayout.setErrorEnabled(true);
                    EditHitokotoActivity.this.contentInputLayout.setError(EditHitokotoActivity.this.getString(R.string.msg_custom_format_invalid));
                    e2.printStackTrace();
                }
            }
        });
        this.openFileTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomHitokotoManager.openCustomDataFile(EditHitokotoActivity.this.getCurrentActivity());
            }
        });
    }
}
