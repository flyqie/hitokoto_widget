package com.flyqie.hitokoto_widget.ui;

import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import java.util.ArrayList;
import java.util.List;

public class ThanksActivity extends BaseActivity {
    private ListView listView;
    private List<String> thanksItems;
    private String[] sourceNames;
    private String[] sourceUrls = {"https://v1.hitokoto.cn/"};

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_thanks;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        this.listView = (ListView) findViewById(R.id.list_thanks);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_thanks));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
    }

    @Override
    protected void initData() {
        this.thanksItems = new ArrayList();
        this.sourceNames = new String[]{getString(R.string.source_official)};
        this.thanksItems.add(getString(R.string.thanks_coolapk_app));
        for (String sourceName : this.sourceNames) {
            this.thanksItems.add("APIConfig:" + sourceName);
        }
        this.thanksItems.add("ICON:Aleksandr Reva");
    }

    @Override
    protected void initEvents() {
        this.listView.setAdapter((ListAdapter) new ArrayAdapter(this, android.R.layout.simple_list_item_1, this.thanksItems));
        this.listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String item = ThanksActivity.this.thanksItems.get(position);
                if ("ICON:Aleksandr Reva".equals(item)) {
                    ThanksActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://twitter.com/Sashka_letniy")));
                } else if (position > 0 && position - 1 < ThanksActivity.this.sourceUrls.length) {
                    ThanksActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(ThanksActivity.this.sourceUrls[position - 1])));
                }
            }
        });
    }
}
