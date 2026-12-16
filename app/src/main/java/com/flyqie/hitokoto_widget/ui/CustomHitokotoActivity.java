package com.flyqie.hitokoto_widget.ui;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.base.BaseActivity;
import com.flyqie.hitokoto_widget.base.BaseFragment;
import java.util.ArrayList;
import java.util.List;

public class CustomHitokotoActivity extends BaseActivity {
    private List<String> tabTitles = new ArrayList();
    private List<BaseFragment> fragments = new ArrayList();

    @Override
    protected void initData() {
    }

    @Override
    protected void initEvents() {
    }

    @Override
    protected void initLayoutResource() {
        this.layoutResId = R.layout.activity_custom_hitokoto;
    }

    @Override
    protected void initContentView() {
        super.initContentView();
        ViewPager2 viewPager = (ViewPager2) findViewById(R.id.vp_view);
        TabLayout tabLayout = (TabLayout) findViewById(R.id.tabs);
        this.fragments.add(new CustomSingleFragment());
        this.fragments.add(new CustomMultiFragment());
        this.tabTitles.add(getString(R.string.title_tab_add_single));
        this.tabTitles.add(getString(R.string.title_tab_add_multi));
        tabLayout.setTabMode(TabLayout.MODE_FIXED);
        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return CustomHitokotoActivity.this.fragments.get(position);
            }

            @Override
            public int getItemCount() {
                return CustomHitokotoActivity.this.tabTitles.size();
            }
        });
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> tab.setText(CustomHitokotoActivity.this.tabTitles.get(position))).attach();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_custom_hitokoto));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
    }



}
