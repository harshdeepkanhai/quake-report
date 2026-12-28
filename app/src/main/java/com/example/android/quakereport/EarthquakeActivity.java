/*
 * Copyright (C) 2016 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.android.quakereport;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

/**
 * Shows a list of recent earthquakes. Tapping one opens its USGS page.
 */
public class EarthquakeActivity extends AppCompatActivity {

    // Must be HTTPS: USGS redirects HTTP, and HttpURLConnection won't follow that redirect.
    private static final String USGS_REQUEST_URL =
            "https://earthquake.usgs.gov/fdsnws/event/1/query";
    private static final String USGS_HOST = "earthquake.usgs.gov";
    private static final String RESULT_LIMIT = "10";

    private EarthquakeViewModel mViewModel;
    private EarthquakeAdapter mAdapter;
    private TextView mEmptyStateTextView;
    private SwipeRefreshLayout mSwipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.earthquake_activity);

        mAdapter = new EarthquakeAdapter(this);
        mEmptyStateTextView = findViewById(R.id.empty_view);

        ListView listView = findViewById(R.id.list);
        listView.setEmptyView(mEmptyStateTextView);
        listView.setAdapter(mAdapter);
        listView.setOnItemClickListener((parent, view, position, id) ->
                openDetails(mAdapter.getItem(position)));

        mViewModel = new ViewModelProvider(this).get(EarthquakeViewModel.class);

        mSwipeRefreshLayout = findViewById(R.id.swipe_refresh);
        mSwipeRefreshLayout.setColorSchemeResources(R.color.colorAccent);
        // The list isn't a direct child, so say when it can still scroll up.
        mSwipeRefreshLayout.setOnChildScrollUpCallback((parent, child) ->
                listView.canScrollVertically(-1));
        mSwipeRefreshLayout.setOnRefreshListener(() -> mViewModel.load(buildRequestUrl()));

        mViewModel.getState().observe(this, this::render);
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Also picks up changes made in the settings screen, because they change the URL.
        mViewModel.loadIfNeeded(buildRequestUrl());
    }

    private void render(EarthquakeViewModel.State state) {
        mSwipeRefreshLayout.setRefreshing(state.loading);
        if (state.emptyMessage == 0) {
            mEmptyStateTextView.setText(null);
        } else {
            mEmptyStateTextView.setText(state.emptyMessage);
        }
        mAdapter.setEarthquakes(state.earthquakes);
    }

    private String buildRequestUrl() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        String defaultMagnitude = getString(R.string.settings_min_magnitude_default);
        String minMagnitude = prefs.getString(
                getString(R.string.settings_min_magnitude_key), defaultMagnitude);
        if (!QueryUtils.isValidMinMagnitude(minMagnitude)) {
            // Saved by an older version, which accepted any text.
            minMagnitude = defaultMagnitude;
        }
        String orderBy = prefs.getString(
                getString(R.string.settings_order_by_key),
                getString(R.string.settings_order_by_default));

        return Uri.parse(USGS_REQUEST_URL).buildUpon()
                .appendQueryParameter("format", "geojson")
                .appendQueryParameter("limit", RESULT_LIMIT)
                .appendQueryParameter("minmag", minMagnitude)
                .appendQueryParameter("orderby", orderBy)
                .build()
                .toString();
    }

    /** Opens the earthquake's web page, but only if the link really points to USGS. */
    private void openDetails(Earthquake earthquake) {
        Uri uri = Uri.parse(earthquake.getUrl());
        if ("https".equals(uri.getScheme()) && USGS_HOST.equals(uri.getHost())) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                return;
            } catch (ActivityNotFoundException e) {
                // No browser installed. Fall through to the message.
            }
        }
        Toast.makeText(this, R.string.cannot_open_details, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            mViewModel.load(buildRequestUrl());
            return true;
        }
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
