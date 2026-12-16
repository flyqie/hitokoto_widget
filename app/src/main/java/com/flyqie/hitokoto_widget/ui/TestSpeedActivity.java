package com.flyqie.hitokoto_widget.ui;

import android.content.Context;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.bean.ApiBean;
import com.flyqie.hitokoto_widget.manager.APIConfig;
import com.flyqie.hitokoto_widget.net.VolleyRequest;
import com.flyqie.hitokoto_widget.util.Constants;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.util.SPUtils;
import java.util.ArrayList;
import java.util.List;

public class TestSpeedActivity extends BaseActivity {
    private ListView listView;
    private AppCompatButton testButton;
    private ApiSpeedAdapter adapter;
    private List<ApiBean> apiList = new ArrayList();
    private int testingCount = 0;

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_test_speed;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        this.listView = (ListView) findViewById(R.id.act_test_list);
        this.testButton = (AppCompatButton) findViewById(R.id.act_test_btn);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_test_speed));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
    }

    @Override
    protected void initData() {
        APIConfig.initDefaultConfig(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.apiList == null) {
            this.apiList = new ArrayList();
        }
        this.apiList.clear();
        this.apiList.addAll(APIConfig.parseApiBeans(APIConfig.loadApiConfigArray(this)));
    }

    @Override
    protected void initEvents() {
        this.adapter = new ApiSpeedAdapter();
        this.listView.setAdapter((ListAdapter) this.adapter);
        this.adapter.notifyDataSetChanged();
        this.testButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TestSpeedActivity.this.startSpeedTest();
            }
        });
    }

    private void startSpeedTest() {
        if (this.testingCount > 0) {
            Toast.makeText(this.currentActivity, getString(R.string.msg_test_running), Toast.LENGTH_SHORT).show();
            return;
        }
        this.testingCount = 0;
        long lastTestTimestamp = SPUtils.getLong((Context) getCurrentActivity(), "test_speed_timestamps", 0L);
        long now = System.currentTimeMillis();
        int testCount = SPUtils.getInt((Context) getCurrentActivity(), "test_speed_count", 0);
        long duration = now - lastTestTimestamp;
        if (duration > 300000) {
            SPUtils.putInt((Context) getCurrentActivity(), "test_speed_count", 0);
            SPUtils.putLong(getCurrentActivity(), "test_speed_timestamps", now);
        } else {
            if (testCount > 10) {
                Toast.makeText(this.currentActivity, getString(R.string.msg_test_cooldown, 600 - (duration / 1000)), Toast.LENGTH_SHORT).show();
                return;
            }
            SPUtils.putInt((Context) getCurrentActivity(), "test_speed_count", testCount + 1);
        }
        for (int i = 0; i < this.apiList.size(); i++) {
            final int index = i;
            this.apiList.get(i).setTesting(true);
            this.adapter.notifyDataSetChanged();
            final long requestStartTime = System.currentTimeMillis();
            this.testingCount++;
            new VolleyRequest(getCurrentActivity()).get(getCurrentActivity(), this.apiList.get(i).getApiAddress(), new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Logx.debug("onResponse");
                    ((ApiBean) TestSpeedActivity.this.apiList.get(index)).setTesting(false);
                    long endTime = System.currentTimeMillis();
                    ((ApiBean) TestSpeedActivity.this.apiList.get(index)).setSpeed((endTime - requestStartTime) + "");
                    TestSpeedActivity.this.adapter.notifyDataSetChanged();
                    TestSpeedActivity.this.testingCount--;
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Logx.debug("onErrorResponse");
                    ((ApiBean) TestSpeedActivity.this.apiList.get(index)).setTesting(false);
                    ((ApiBean) TestSpeedActivity.this.apiList.get(index)).setSpeed("error");
                    TestSpeedActivity.this.adapter.notifyDataSetChanged();
                    TestSpeedActivity.this.adapter.notifyDataSetChanged();
                    TestSpeedActivity.this.testingCount--;
                }
            });
        }
    }

    class ApiSpeedAdapter extends BaseAdapter {
        @Override
        public long getItemId(int position) {
            return 0L;
        }

        ApiSpeedAdapter() {
        }

        @Override
        public int getCount() {
            return TestSpeedActivity.this.apiList.size();
        }

        @Override
        public Object getItem(int position) {
            return TestSpeedActivity.this.apiList.get(position);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View itemView;
            ApiSpeedViewHolder holder;
            ApiBean api = (ApiBean) TestSpeedActivity.this.apiList.get(position);
            if (convertView == null) {
                holder = TestSpeedActivity.this.new ApiSpeedViewHolder();
                itemView = TestSpeedActivity.this.getLayoutInflater().inflate(R.layout.item_test_list, (ViewGroup) new LinearLayout(TestSpeedActivity.this.getCurrentActivity()), false);
                holder.nameTextView = (TextView) itemView.findViewById(R.id.tv_api_name);
                holder.addressTextView = (TextView) itemView.findViewById(R.id.tv_api_address);
                holder.speedTextView = (TextView) itemView.findViewById(R.id.tv_api_speed);
                holder.progressBar = (ContentLoadingProgressBar) itemView.findViewById(R.id.pb_loading);
                itemView.setTag(holder);
            } else {
                itemView = convertView;
                holder = (ApiSpeedViewHolder) convertView.getTag();
            }
            holder.nameTextView.setText(api.getApiName());
            holder.addressTextView.setText(api.getApiAddress());
            if (api.isTesting()) {
                holder.speedTextView.setVisibility(View.INVISIBLE);
                holder.progressBar.setVisibility(View.VISIBLE);
            } else {
                holder.progressBar.setVisibility(View.INVISIBLE);
                holder.speedTextView.setVisibility(View.VISIBLE);
                String speed = api.getSpeed();
                int speedColor;
                try {
                    long speedMillis = Long.parseLong(speed);
                    if (speedMillis < 100) {
                        speedColor = Constants.COLOR_FAST;
                    } else if (speedMillis < 1000) {
                        speedColor = Constants.COLOR_MEDIUM;
                    } else {
                        speedColor = Constants.COLOR_SLOW;
                    }
                    holder.speedTextView.setText(String.format(TestSpeedActivity.this.getResources().getString(R.string.test_speed_result), speed));
                } catch (Exception unused) {
                    speedColor = Constants.COLOR_SLOW;
                    holder.speedTextView.setText(speed);
                }
                holder.speedTextView.setTextColor(speedColor);
            }
            return itemView;
        }
    }

    class ApiSpeedViewHolder {
        TextView nameTextView;
        TextView addressTextView;
        TextView speedTextView;
        ContentLoadingProgressBar progressBar;

        ApiSpeedViewHolder() {
        }
    }
}
