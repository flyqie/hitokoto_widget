package com.flyqie.hitokoto_widget.ui;

import android.content.Intent;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.widget.SearchView;
import android.text.TextUtils;
import android.view.Menu;
import android.view.View;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.bean.HitokotoBean;
import com.flyqie.hitokoto_widget.manager.CustomHitokotoManager;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.view.slideview.HorizontalSlideAdapter;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class DataManageActivity extends BaseActivity {
    private SearchView searchView;
    private ArrayList<HitokotoBean> hitokotoList;
    private ListView listView;
    private HorizontalSlideAdapter slideAdapter;
    private TextView titleTextView;
    private FloatingActionButton addFab;

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_data_manage;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        this.listView = (ListView) findViewById(R.id.list_data);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_manage_local_data));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
        this.titleTextView = (TextView) findViewById(R.id.tv_api_name);
        this.addFab = (FloatingActionButton) findViewById(R.id.act_data_manage_add_fab);
    }

    @Override
    protected void initData() {
        this.hitokotoList = new ArrayList<>();
    }

    private void loadLocalHitokotos() {
        try {
            if (this.hitokotoList == null) {
                this.hitokotoList = new ArrayList<>();
            }
            this.hitokotoList.clear();
            JSONArray hitokotos = CustomHitokotoManager.loadHitokotos(this);
            for (int i = 0; i < hitokotos.length(); i++) {
                JSONObject item = hitokotos.getJSONObject(i);
                this.hitokotoList.add(new HitokotoBean(item.getString("hitokoto"), item.getString("source")));
            }
            refreshList();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void initEvents() {
        this.slideAdapter = new HorizontalSlideAdapter(this, this.hitokotoList, new HorizontalSlideAdapter.OnDataChangedListener() {
            @Override
            public void onDataChanged() {
                DataManageActivity.this.refreshList();
            }
        });
        this.listView.setAdapter((ListAdapter) this.slideAdapter);
        this.addFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DataManageActivity.this.startActivity(new Intent(DataManageActivity.this.getCurrentActivity(), (Class<?>) CustomHitokotoActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLocalHitokotos();
    }

    private void refreshList() {
        if (this.slideAdapter != null) {
            this.slideAdapter.notifyDataSetChanged();
        }
        this.titleTextView.setText(String.format(getResources().getString(R.string.data_manage_title_str), Integer.valueOf(this.hitokotoList.size())));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        this.searchView = (SearchView) menu.findItem(R.id.action_search).getActionView();
        StringBuilder builder = new StringBuilder();
        builder.append("onCreateOptionsMenu,searchView == null?");
        builder.append(this.searchView == null);
        Logx.debug(builder.toString());
        if (this.searchView == null) {
            return true;
        }
        this.searchView.setQueryHint(getResources().getString(R.string.search_hint));
        this.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                Logx.debug("onQueryTextChange:" + newText);
                if (DataManageActivity.this.hitokotoList == null) {
                    DataManageActivity.this.hitokotoList = new ArrayList();
                }
                DataManageActivity.this.hitokotoList.clear();
                JSONArray hitokotos = CustomHitokotoManager.loadHitokotos(DataManageActivity.this);
                for (int i = 0; i < hitokotos.length(); i++) {
                    JSONObject item = hitokotos.optJSONObject(i);
                    String hitokoto = item.optString("hitokoto", "");
                    if (!TextUtils.isEmpty(hitokoto) && hitokoto.contains(newText)) {
                        DataManageActivity.this.hitokotoList.add(new HitokotoBean(hitokoto, item.optString("source", "")));
                    }
                }
                DataManageActivity.this.refreshList();
                return true;
            }
        });
        return true;
    }
}
