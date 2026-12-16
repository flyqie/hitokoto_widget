package com.flyqie.hitokoto_widget.view.slideview;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.bean.HitokotoBean;
import com.flyqie.hitokoto_widget.manager.APIConfig;
import com.flyqie.hitokoto_widget.manager.CustomHitokotoManager;
import com.flyqie.hitokoto_widget.manager.RefreshTool;
import com.flyqie.hitokoto_widget.ui.EditHitokotoActivity;
import com.flyqie.hitokoto_widget.util.CommonUtils;
import com.flyqie.hitokoto_widget.util.Logx;
import java.io.IOException;
import java.util.List;
import org.json.JSONException;

public class HorizontalSlideAdapter extends ArrayAdapter<HitokotoBean> {

    HorizontalScrollView openedScrollView;
    boolean interceptingTouch;
    private OnDataChangedListener dataChangedListener;
    private int itemMarginPx;
    private DeleteOnClickListener deleteClickListener;
    private EditOnClickListener editClickListener;
    private UseOnClickListener useClickListener;
    private TouchListener touchListener;
    private LinearLayout.LayoutParams contentLayoutParams;
    private LinearLayout.LayoutParams sourceLayoutParams;
    private Context context;

    public interface OnDataChangedListener {
        void onDataChanged();
    }

    public HorizontalSlideAdapter(Context context, List<HitokotoBean> hitokotoList, OnDataChangedListener dataChangedListener) {
        super(context, 0, hitokotoList);
        this.dataChangedListener = null;
        this.itemMarginPx = 0;
        this.interceptingTouch = false;
        this.context = context;
        this.dataChangedListener = dataChangedListener;
        Display display = ((Activity) context).getWindowManager().getDefaultDisplay();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        display.getMetrics(displayMetrics);
        int widthPixels = displayMetrics.widthPixels;
        int contentWidth = (int) (0.8d * ((double) (widthPixels - CommonUtils.dpToPx(context, (float) this.itemMarginPx))));
        this.contentLayoutParams = new LinearLayout.LayoutParams(contentWidth, -1);
        this.sourceLayoutParams = new LinearLayout.LayoutParams(widthPixels - contentWidth, -1);
        this.deleteClickListener = new DeleteOnClickListener();
        this.editClickListener = new EditOnClickListener();
        this.useClickListener = new UseOnClickListener();
        this.touchListener = new TouchListener();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View itemView;
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            itemView = View.inflate(getContext(), R.layout.item_slide_listview, null);
            holder.scrollView = (HorizontalScrollView) itemView;
            holder.scrollView.setOnTouchListener(this.touchListener);
            holder.textView = (TextView) itemView.findViewById(R.id.item_text);
            holder.sourceTextView = (TextView) itemView.findViewById(R.id.item_source);
            holder.textView.setLayoutParams(this.contentLayoutParams);
            holder.sourceTextView.setLayoutParams(this.sourceLayoutParams);
            holder.deleteButton = (Button) itemView.findViewById(R.id.item_delete);
            holder.deleteButton.setOnClickListener(this.deleteClickListener);
            holder.editButton = (Button) itemView.findViewById(R.id.item_edit);
            holder.editButton.setOnClickListener(this.editClickListener);
            holder.useButton = (Button) itemView.findViewById(R.id.item_use);
            holder.useButton.setOnClickListener(this.useClickListener);
            itemView.setTag(holder);
        } else {
            itemView = convertView;
            holder = (ViewHolder) convertView.getTag();
        }
        holder.position = position;
        holder.textView.setText(getItem(position).getHitokoto());
        holder.sourceTextView.setText(getItem(position).getSource());
        holder.deleteButton.setTag(holder);
        holder.editButton.setTag(holder);
        holder.useButton.setTag(holder);
        holder.scrollView.scrollTo(0, 0);
        return itemView;
    }

    private static class ViewHolder {
        private HorizontalScrollView scrollView;
        private TextView textView;
        private TextView sourceTextView;
        private Button deleteButton;
        private Button editButton;
        private Button useButton;
        private int position;

        private ViewHolder() {
        }
    }

    private class TouchListener implements View.OnTouchListener {
        private float downX;

        private TouchListener() {
            this.downX = 0.0f;
        }

        @Override
        @SuppressLint({"ClickableViewAccessibility"})
        public boolean onTouch(View view, MotionEvent motionEvent) {
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (HorizontalSlideAdapter.this.openedScrollView != null) {
                        HorizontalSlideAdapter.this.scrollToPage(HorizontalSlideAdapter.this.openedScrollView, View.FOCUS_LEFT);
                        HorizontalSlideAdapter.this.openedScrollView = null;
                        HorizontalSlideAdapter.this.interceptingTouch = true;
                        return true;
                    }
                    this.downX = motionEvent.getX();
                    return false;
                case MotionEvent.ACTION_UP:
                    HorizontalScrollView scrollView = (HorizontalScrollView) view;
                    Logx.debug("开始与结束时的绝对距离：" + Math.abs(motionEvent.getX() - this.downX));
                    if (this.downX - motionEvent.getX() > 50.0f || Math.abs(motionEvent.getX() - this.downX) < 5.0f) {
                        this.downX = 0.0f;
                        HorizontalSlideAdapter.this.scrollToPage(scrollView, View.FOCUS_RIGHT);
                        HorizontalSlideAdapter.this.openedScrollView = scrollView;
                        return false;
                    }
                    HorizontalSlideAdapter.this.scrollToPage(scrollView, View.FOCUS_LEFT);
                    return false;
                default:
                    return false;
            }
        }
    }

    void scrollToPage(final HorizontalScrollView scrollView, final int direction) {
        scrollView.post(new Runnable() {
            @Override
            public void run() {
                scrollView.pageScroll(direction);
            }
        });
    }

    private class DeleteOnClickListener implements View.OnClickListener {
        private DeleteOnClickListener() {
        }

        @Override
        public void onClick(View view) {
            ViewHolder holder = (ViewHolder) view.getTag();
            HorizontalSlideAdapter.this.remove(HorizontalSlideAdapter.this.getItem(holder.position));
            try {
                CustomHitokotoManager.deleteHitokoto(HorizontalSlideAdapter.this.context, holder.textView.getText().toString());
            } catch (IOException e) {
                Toast.makeText(HorizontalSlideAdapter.this.context, HorizontalSlideAdapter.this.context.getString(R.string.msg_delete_io_failed), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            } catch (JSONException e2) {
                Toast.makeText(HorizontalSlideAdapter.this.context, HorizontalSlideAdapter.this.context.getString(R.string.msg_delete_json_failed), Toast.LENGTH_SHORT).show();
                e2.printStackTrace();
            }
            if (HorizontalSlideAdapter.this.dataChangedListener != null) {
                HorizontalSlideAdapter.this.dataChangedListener.onDataChanged();
            }
        }
    }

    private class EditOnClickListener implements View.OnClickListener {
        private EditOnClickListener() {
        }

        @Override
        public void onClick(View view) {
            ViewHolder holder = (ViewHolder) view.getTag();
            String hitokoto = HorizontalSlideAdapter.this.getItem(holder.position).getHitokoto();
            String source = HorizontalSlideAdapter.this.getItem(holder.position).getSource();
            Intent intent = new Intent(HorizontalSlideAdapter.this.context, (Class<?>) EditHitokotoActivity.class);
            intent.putExtra("hitokoto", hitokoto);
            intent.putExtra("source", source);
            HorizontalSlideAdapter.this.context.startActivity(intent);
        }
    }

    private class UseOnClickListener implements View.OnClickListener {
        private UseOnClickListener() {
        }

        @Override
        public void onClick(View view) {
            ViewHolder holder = (ViewHolder) view.getTag();
            HitokotoBean item = HorizontalSlideAdapter.this.getItem(holder.position);
            if (item == null) {
                return;
            }
            RefreshTool.updateAllWidgets(HorizontalSlideAdapter.this.getContext(), item.toString(), APIConfig.getLocalApi(HorizontalSlideAdapter.this.context).getApiName(), HorizontalSlideAdapter.this.context.getString(R.string.use_success_msg));
            HorizontalSlideAdapter.this.scrollToPage(holder.scrollView, View.FOCUS_LEFT);
        }
    }
}
