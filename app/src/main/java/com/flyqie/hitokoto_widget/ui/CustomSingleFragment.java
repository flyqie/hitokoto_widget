package com.flyqie.hitokoto_widget.ui;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseFragment;
import com.flyqie.hitokoto_widget.manager.CustomHitokotoManager;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.widget.HitokotoWidgetProvider;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class CustomSingleFragment extends BaseFragment {
    private boolean viewsInitialized;
    private TextInputLayout contentInputLayout;
    private TextInputLayout sourceInputLayout;
    private TextView countTextView;
    private TextView openFileTextView;
    private FloatingActionButton addFab;
    private JSONArray localHitokotos;

    @Override
    protected void onFragmentBecameVisible() {
        if (this.viewsInitialized && this.isFragmentVisible) {
            refreshCount();
        }
    }

    @Override
    protected View createFragmentView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_custom_hitokoto, (ViewGroup) null);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews();
        initListeners();
    }

    private void refreshCount() {
        this.localHitokotos = CustomHitokotoManager.loadHitokotos(getActivity());
        this.countTextView.setText(getString(R.string.custom_hitokoto_count, this.localHitokotos.length()));
        Logx.debug("自定义hitokoto的数量:" + this.localHitokotos.length());
    }

    private void initViews() {
        this.contentInputLayout = (TextInputLayout) findView(R.id.act_custom_edt_hitokoto);
        this.sourceInputLayout = (TextInputLayout) findView(R.id.act_custom_edt_source);
        this.addFab = (FloatingActionButton) findView(R.id.act_custom_fab);
        this.countTextView = (TextView) findView(R.id.act_custom_count);
        this.openFileTextView = (TextView) findView(R.id.act_custom_open);
        if (this.openFileTextView != null) {
            this.openFileTextView.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG);
        }
        this.viewsInitialized = true;
        onFragmentBecameVisible();
    }

    private void initListeners() {
        this.addFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    String content = CustomSingleFragment.this.contentInputLayout.getEditText().getText().toString();
                    String source = CustomSingleFragment.this.sourceInputLayout.getEditText().getText().toString();
                    if (TextUtils.isEmpty(content)) {
                        CustomSingleFragment.this.contentInputLayout.setErrorEnabled(true);
                        CustomSingleFragment.this.contentInputLayout.setError(CustomSingleFragment.this.getString(R.string.msg_custom_content_empty));
                        return;
                    }
                    if (CustomHitokotoManager.saveHitokoto(CustomSingleFragment.this.getActivity(), content, source)) {
                        CustomSingleFragment.this.contentInputLayout.setErrorEnabled(false);
                        CustomSingleFragment.this.contentInputLayout.getEditText().setText("");
                        CustomSingleFragment.this.sourceInputLayout.getEditText().setText("");
                        CustomSingleFragment.this.refreshCount();
                        Intent intent = new Intent(CustomSingleFragment.this.getActivity(), (Class<?>) HitokotoWidgetProvider.class);
                        intent.setAction("com.flyqie.hitokoto_widget.custom");
                        JSONObject json = new JSONObject();
                        json.put("hitokoto", content);
                        json.put("source", source);
                        intent.putExtra("hitokoto", json.toString());
                        CustomSingleFragment.this.getActivity().sendBroadcast(intent);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    CustomSingleFragment.this.contentInputLayout.setErrorEnabled(true);
                    CustomSingleFragment.this.contentInputLayout.setError(CustomSingleFragment.this.getString(R.string.msg_custom_write_failed));
                } catch (JSONException e2) {
                    CustomSingleFragment.this.contentInputLayout.setErrorEnabled(true);
                    CustomSingleFragment.this.contentInputLayout.setError(CustomSingleFragment.this.getString(R.string.msg_custom_format_invalid));
                    e2.printStackTrace();
                }
            }
        });
        this.openFileTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomHitokotoManager.openCustomDataFile(CustomSingleFragment.this.getActivity());
            }
        });
    }
}
