package com.flyqie.hitokoto_widget.ui;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import android.text.Editable;
import android.text.Selection;
import android.text.TextUtils;
import android.view.View;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.bean.HitokotoBean;
import com.flyqie.hitokoto_widget.manager.RefreshTool;
import com.flyqie.hitokoto_widget.util.CommonUtils;

public class ShareActivity extends BaseActivity {
    private FloatingActionButton shareFab;
    private TextInputLayout contentInputLayout;
    private HitokotoBean currentHitokoto;

    @Override
    protected void onResume() {
        String suffix;
        super.onResume();
        String hitokoto = this.currentHitokoto.getHitokoto();
        String source = this.currentHitokoto.getSource();
        if (TextUtils.isEmpty(source)) {
            suffix = "";
        } else {
            suffix = "——" + source;
        }
        this.contentInputLayout.getEditText().setText(hitokoto + suffix);
        Editable text = this.contentInputLayout.getEditText().getText();
        Selection.setSelection(text, text.length());
    }

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_share;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        this.shareFab = (FloatingActionButton) findViewById(R.id.act_share_share_fab);
        this.contentInputLayout = (TextInputLayout) findViewById(R.id.act_share_content);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_share_content));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
    }

    @Override
    protected void initData() {
        this.currentHitokoto = RefreshTool.getCurrentHitokoto(this);
    }

    @Override
    protected void initEvents() {
        this.shareFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String content = ShareActivity.this.contentInputLayout.getEditText().getText().toString().trim();
                if (TextUtils.isEmpty(content)) {
                    ShareActivity.this.contentInputLayout.setErrorEnabled(true);
                    ShareActivity.this.contentInputLayout.setError(ShareActivity.this.getString(R.string.msg_share_empty));
                } else {
                    ShareActivity.this.contentInputLayout.setErrorEnabled(false);
                    CommonUtils.share(ShareActivity.this.getCurrentActivity(), "", content, null);
                }
            }
        });
    }
}
