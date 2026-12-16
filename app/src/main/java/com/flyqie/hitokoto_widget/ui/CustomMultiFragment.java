package com.flyqie.hitokoto_widget.ui;

import android.graphics.Paint;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseFragment;
import com.flyqie.hitokoto_widget.manager.CustomHitokotoManager;
import java.io.IOException;
import org.json.JSONException;

public class CustomMultiFragment extends BaseFragment {
    private boolean viewsInitialized;
    private TextInputLayout contentInputLayout;
    private TextView countTextView;
    private TextView openFileTextView;
    private FloatingActionButton addFab;

    @Override
    protected void onFragmentBecameVisible() {
        if (this.viewsInitialized && this.isFragmentVisible) {
            refreshCount();
        }
    }

    @Override
    protected View createFragmentView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_custom_multi_hitokoto, (ViewGroup) null);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews();
        initListeners();
    }

    private void refreshCount() {
        this.countTextView.setText(getString(R.string.custom_hitokoto_count, CustomHitokotoManager.loadHitokotos(getActivity()).length()));
    }

    private void initViews() {
        this.contentInputLayout = (TextInputLayout) findView(R.id.act_custom_edt_hitokoto);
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
                    String content = CustomMultiFragment.this.contentInputLayout.getEditText().getText().toString();
                    if (TextUtils.isEmpty(content)) {
                        CustomMultiFragment.this.contentInputLayout.setErrorEnabled(true);
                        CustomMultiFragment.this.contentInputLayout.setError(CustomMultiFragment.this.getString(R.string.msg_custom_content_empty));
                    } else if (CustomHitokotoManager.importHitokotos(CustomMultiFragment.this.getActivity(), content, true)) {
                        CustomMultiFragment.this.contentInputLayout.setErrorEnabled(false);
                        CustomMultiFragment.this.contentInputLayout.getEditText().setText("");
                        CustomMultiFragment.this.refreshCount();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(CustomMultiFragment.this.getActivity(), CustomMultiFragment.this.getString(R.string.msg_custom_write_failed), Toast.LENGTH_SHORT).show();
                    CustomMultiFragment.this.contentInputLayout.setErrorEnabled(true);
                    CustomMultiFragment.this.contentInputLayout.setError(CustomMultiFragment.this.getString(R.string.msg_custom_write_failed));
                } catch (JSONException e2) {
                    Toast.makeText(CustomMultiFragment.this.getActivity(), CustomMultiFragment.this.getString(R.string.msg_custom_format_invalid), Toast.LENGTH_SHORT).show();
                    CustomMultiFragment.this.contentInputLayout.setErrorEnabled(true);
                    CustomMultiFragment.this.contentInputLayout.setError(CustomMultiFragment.this.getString(R.string.msg_custom_format_invalid));
                    e2.printStackTrace();
                }
            }
        });
        this.openFileTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomHitokotoManager.openCustomDataFile(CustomMultiFragment.this.getActivity());
            }
        });
    }
}
