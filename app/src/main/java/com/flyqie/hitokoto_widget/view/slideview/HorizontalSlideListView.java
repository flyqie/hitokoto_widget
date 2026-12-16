package com.flyqie.hitokoto_widget.view.slideview;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ListAdapter;
import android.widget.ListView;

public class HorizontalSlideListView extends ListView {

    private HorizontalSlideAdapter slideAdapter;

    public HorizontalSlideListView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (this.slideAdapter.interceptingTouch) {
            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN || motionEvent.getAction() == MotionEvent.ACTION_MOVE) {
                if (this.slideAdapter.openedScrollView != null) {
                    this.slideAdapter.scrollToPage(this.slideAdapter.openedScrollView, View.FOCUS_LEFT);
                    this.slideAdapter.openedScrollView = null;
                }
                return true;
            }
            if (motionEvent.getAction() == MotionEvent.ACTION_UP) {
                this.slideAdapter.interceptingTouch = false;
            }
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override
    public void setAdapter(ListAdapter adapter) {
        super.setAdapter(adapter);
        this.slideAdapter = (HorizontalSlideAdapter) adapter;
    }
}
