package com.flyqie.hitokoto_widget.base;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public abstract class BaseFragment extends Fragment {
    protected boolean isFragmentVisible;
    private View rootView;

    protected abstract void onFragmentBecameVisible();

    protected void onFragmentBecameInvisible() {
    }

    protected abstract View createFragmentView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState);


    @Override
    public void onResume() {
        super.onResume();
        this.isFragmentVisible = true;
        notifyFragmentVisible();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (this.isFragmentVisible) {
            this.isFragmentVisible = false;
            onFragmentBecameInvisible();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        this.rootView = null;
    }

    protected void notifyFragmentVisible() {
        onFragmentBecameVisible();
    }

    public View findView(int id) {
        return getView().findViewById(id);
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (this.rootView == null) {
            this.rootView = createFragmentView(inflater, container, savedInstanceState);
        }
        return this.rootView;
    }
}
