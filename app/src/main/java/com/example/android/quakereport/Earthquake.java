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

/**
 * Immutable details of a single earthquake.
 */
public final class Earthquake {

    /** Separates the offset from the place name, as in "5 km N of Cairo, Egypt". */
    private static final String LOCATION_SEPARATOR = " of ";

    private final double mMagnitude;
    private final String mLocationOffset;
    private final String mPrimaryLocation;
    private final long mTimeInMilliseconds;
    private final String mUrl;

    /**
     * @param magnitude          size of the earthquake
     * @param location           place description, e.g. "5 km N of Cairo, Egypt"
     * @param timeInMilliseconds when it happened, in milliseconds since the Epoch
     * @param url                USGS page with more details
     */
    public Earthquake(double magnitude, String location, long timeInMilliseconds, String url) {
        mMagnitude = magnitude;
        mTimeInMilliseconds = timeInMilliseconds;
        mUrl = url;

        // Split on the first separator only, so "9 km W of Isle of Man" keeps its full place name.
        int separator = location.indexOf(LOCATION_SEPARATOR);
        if (separator >= 0) {
            int placeStart = separator + LOCATION_SEPARATOR.length();
            mLocationOffset = location.substring(0, placeStart).trim();
            mPrimaryLocation = location.substring(placeStart);
        } else {
            mLocationOffset = null;
            mPrimaryLocation = location;
        }
    }

    public double getMagnitude() {
        return mMagnitude;
    }

    /** Returns the offset, e.g. "5 km N of", or null if the location has none. */
    public String getLocationOffset() {
        return mLocationOffset;
    }

    /** Returns the place name without the offset, e.g. "Cairo, Egypt". */
    public String getPrimaryLocation() {
        return mPrimaryLocation;
    }

    public long getTimeInMilliseconds() {
        return mTimeInMilliseconds;
    }

    public String getUrl() {
        return mUrl;
    }
}
