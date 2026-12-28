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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Requests earthquake data from USGS and parses the response.
 */
final class QueryUtils {

    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 10_000;

    /** Far above what a 10-item response needs, but stops a bad response exhausting memory. */
    static final int MAX_RESPONSE_BYTES = 1024 * 1024;

    private static final double MAX_MAGNITUDE = 10;
    private static final Pattern MAGNITUDE_PATTERN = Pattern.compile("^[0-9]{1,2}(\\.[0-9]{1,2})?$");

    private QueryUtils() {
    }

    /**
     * Fetches earthquakes from USGS. Blocks, so call it from a background thread.
     *
     * @throws IOException   if the request fails or the server returns an error
     * @throws JSONException if the response is not the expected GeoJSON
     */
    static List<Earthquake> fetchEarthquakeData(String requestUrl)
            throws IOException, JSONException {
        HttpURLConnection connection = (HttpURLConnection) new URL(requestUrl).openConnection();
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                return new ArrayList<>();
            }
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IOException("Unexpected response code: " + responseCode);
            }
            try (InputStream inputStream = connection.getInputStream()) {
                return parseEarthquakes(readFromStream(inputStream));
            }
        } finally {
            connection.disconnect();
        }
    }

    /** Reads the stream as UTF-8, failing if it is larger than {@link #MAX_RESPONSE_BYTES}. */
    static String readFromStream(InputStream inputStream) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            if (output.size() + read > MAX_RESPONSE_BYTES) {
                throw new IOException("Response is too large");
            }
            output.write(buffer, 0, read);
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    /**
     * Parses a USGS GeoJSON response. USGS allows null fields, so an earthquake without a
     * magnitude, time or place is skipped instead of discarding everything after it.
     */
    static List<Earthquake> parseEarthquakes(String json) throws JSONException {
        JSONArray features = new JSONObject(json).getJSONArray("features");
        List<Earthquake> earthquakes = new ArrayList<>(features.length());
        for (int i = 0; i < features.length(); i++) {
            JSONObject properties = features.getJSONObject(i).getJSONObject("properties");
            if (properties.isNull("mag") || properties.isNull("time")
                    || properties.isNull("place")) {
                continue;
            }
            earthquakes.add(new Earthquake(
                    properties.getDouble("mag"),
                    properties.getString("place"),
                    properties.getLong("time"),
                    properties.optString("url")));
        }
        return earthquakes;
    }

    /** Returns whether the text is a plain decimal number from 0 to 10. */
    static boolean isValidMinMagnitude(String text) {
        return text != null
                && MAGNITUDE_PATTERN.matcher(text).matches()
                && Double.parseDouble(text) <= MAX_MAGNITUDE;
    }
}
