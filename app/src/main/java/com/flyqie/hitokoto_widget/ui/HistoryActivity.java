package com.flyqie.hitokoto_widget.ui;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.bean.HistoryBean;
import com.flyqie.hitokoto_widget.manager.HistoryManager;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.view.MyDividerItemDecoration;
import java.util.ArrayList;
import java.util.Collections;
import org.json.JSONArray;
import org.json.JSONObject;

public class HistoryActivity extends BaseActivity {
    private ArrayList<HistoryBean> historyList = new ArrayList<>();
    private HistoryAdapter adapter;
    private RecyclerView recyclerView;

    @Override
    protected void initData() {
    }

    @Override
    protected void initEvents() {
    }

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_history;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_history));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
        this.recyclerView = (RecyclerView) findViewById(R.id.history_list_rv);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        this.recyclerView.addItemDecoration(new MyDividerItemDecoration(this, LinearLayoutManager.VERTICAL));
        this.adapter = new HistoryAdapter();
        this.recyclerView.setAdapter(this.adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {
        this.historyList.clear();
        JSONArray history = HistoryManager.loadHistory();
        for (int i = 0; i < history.length(); i++) {
            this.historyList.add(new HistoryBean(history.optJSONObject(i)));
        }
        Collections.reverse(this.historyList);
        refreshList();
    }

    private void refreshList() {
        if (this.adapter != null) {
            this.adapter.notifyDataSetChanged();
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_history_with_count, this.historyList.size()));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_history_menu, menu);
        SearchView searchView = (SearchView) menu.findItem(R.id.action_search).getActionView();
        if (searchView == null) {
            return true;
        }
        searchView.setQueryHint(getResources().getString(R.string.search_hint));
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                Logx.debug("onQueryTextChange:" + newText);
                HistoryActivity.this.historyList.clear();
                JSONArray history = HistoryManager.loadHistory();
                for (int i = 0; i < history.length(); i++) {
                    JSONObject item = history.optJSONObject(i);
                    String hitokoto = item.optString("hitokoto", "");
                    if (!TextUtils.isEmpty(hitokoto) && hitokoto.contains(newText)) {
                        HistoryActivity.this.historyList.add(new HistoryBean(item));
                    }
                }
                Collections.reverse(HistoryActivity.this.historyList);
                HistoryActivity.this.refreshList();
                return true;
            }
        });
        menu.findItem(R.id.action_clear).setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                HistoryActivity.this.showClearHistoryDialog();
                return true;
            }
        });
        return true;
    }

    private void showClearHistoryDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.title_clear_history)
                .setMessage(R.string.msg_clear_history_confirm)
                .setPositiveButton(R.string.action_ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (HistoryManager.clearHistory()) {
                            Toast.makeText(HistoryActivity.this, HistoryActivity.this.getString(R.string.msg_clear_history_success), Toast.LENGTH_SHORT).show();
                            HistoryActivity.this.loadHistory();
                        }
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .setCancelable(false)
                .show();
    }

    class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {
        HistoryAdapter() {
        }

        @Override
        public HistoryAdapter.HistoryViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new HistoryViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_lv, parent, false));
        }

        @Override
        public void onBindViewHolder(final HistoryViewHolder holder, int position) {
            HistoryBean historyBean = (HistoryBean) HistoryActivity.this.historyList.get(position);
            holder.hitokotoTextView.setText(historyBean.getHitokoto());
            holder.timestampTextView.setText(historyBean.getRelativeTime(HistoryActivity.this));
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    HistoryActivity.this.openHistoryDetail((HistoryBean) HistoryActivity.this.historyList.get(holder.getAdapterPosition()));
                }
            });
        }

        @Override
        public int getItemCount() {
            if (HistoryActivity.this.historyList == null) {
                return 0;
            }
            return HistoryActivity.this.historyList.size();
        }

        class HistoryViewHolder extends RecyclerView.ViewHolder {
            TextView timestampTextView;
            TextView hitokotoTextView;

            HistoryViewHolder(View itemView) {
                super(itemView);
                this.timestampTextView = (TextView) itemView.findViewById(R.id.tv_timestamp);
                this.hitokotoTextView = (TextView) itemView.findViewById(R.id.tv_hitokoto);
            }
        }
    }

    private void openHistoryDetail(HistoryBean historyBean) {
        Intent intent = new Intent(getCurrentActivity(), (Class<?>) HistoryDetailActivity.class);
        JSONObject json = historyBean.toJsonObject();
        if (json != null) {
            intent.putExtra("beanJsonStr", json.toString());
            startActivity(intent);
        }
    }
}
