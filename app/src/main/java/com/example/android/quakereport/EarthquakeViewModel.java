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

import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import org.json.JSONException;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Loads earthquakes in the background and keeps the result across screen rotations.
 */
public class EarthquakeViewModel extends ViewModel {

    private static final String LOG_TAG = "EarthquakeViewModel";

    /** Results older than this are fetched again when the user returns to the list. */
    private static final long MAX_AGE_MS = TimeUnit.MINUTES.toMillis(5);

    /** What the screen should show. */
    static final class State {
        final boolean loading;
        final List<Earthquake> earthquakes;
        /** Message to show when there are no earthquakes, or 0 for none. */
        @StringRes
        final int emptyMessage;
        final boolean failed;

        private State(boolean loading, List<Earthquake> earthquakes,
                      @StringRes int emptyMessage, boolean failed) {
            this.loading = loading;
            this.earthquakes = earthquakes;
            this.emptyMessage = emptyMessage;
            this.failed = failed;
        }

        static State loading(List<Earthquake> visible) {
            return new State(true, visible, 0, false);
        }

        static State loaded(List<Earthquake> earthquakes) {
            return new State(false, earthquakes, R.string.no_earthquakes, false);
        }

        static State failed(@StringRes int message) {
            return new State(false, Collections.emptyList(), message, true);
        }
    }

    private final ExecutorService mExecutor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<State> mState = new MutableLiveData<>();

    // Written on the main thread. The worker compares mRequestId to drop outdated results.
    private volatile int mRequestId;
    private String mUrl;
    private long mRequestedAt;

    LiveData<State> getState() {
        return mState;
    }

    /** Loads the URL unless a recent result, or a request in progress, already covers it. */
    void loadIfNeeded(String url) {
        State current = mState.getValue();
        boolean fresh = current != null && !current.failed
                && url.equals(mUrl)
                && SystemClock.elapsedRealtime() - mRequestedAt < MAX_AGE_MS;
        if (!fresh) {
            load(url);
        }
    }

    /** Always loads the URL. Call from the main thread. */
    void load(String url) {
        // Keep showing the current list only while refreshing the same query.
        State current = mState.getValue();
        List<Earthquake> visible = url.equals(mUrl) && current != null
                ? current.earthquakes : Collections.emptyList();

        mUrl = url;
        mRequestedAt = SystemClock.elapsedRealtime();
        int requestId = mRequestId + 1;
        mRequestId = requestId;
        mState.setValue(State.loading(visible));

        mExecutor.execute(() -> {
            if (requestId != mRequestId) {
                return;
            }
            State result = fetch(url);
            if (requestId == mRequestId) {
                mState.postValue(result);
            }
        });
    }

    private static State fetch(String url) {
        try {
            return State.loaded(QueryUtils.fetchEarthquakeData(url));
        } catch (UnknownHostException e) {
            Log.w(LOG_TAG, "Could not resolve the USGS host", e);
            return State.failed(R.string.no_internet_connection);
        } catch (IOException | JSONException e) {
            Log.e(LOG_TAG, "Could not load earthquakes", e);
            return State.failed(R.string.load_failed);
        }
    }

    @Override
    protected void onCleared() {
        mExecutor.shutdownNow();
    }
}
