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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class QueryUtilsTest {

    private static String feature(String mag, String place) {
        return "{\"properties\":{\"mag\":" + mag + ",\"place\":" + place
                + ",\"time\":1797598485853,\"url\":\"https://earthquake.usgs.gov/x\"}}";
    }

    @Test
    public void parsesEarthquake() throws JSONException {
        List<Earthquake> result = QueryUtils.parseEarthquakes(
                "{\"features\":[" + feature("7.1", "\"5 km N of Cairo, Egypt\"") + "]}");

        assertEquals(1, result.size());
        Earthquake earthquake = result.get(0);
        assertEquals(7.1, earthquake.getMagnitude(), 0);
        assertEquals("Cairo, Egypt", earthquake.getPrimaryLocation());
        assertEquals(1797598485853L, earthquake.getTimeInMilliseconds());
        assertEquals("https://earthquake.usgs.gov/x", earthquake.getUrl());
    }

    @Test
    public void skipsOnlyIncompleteEarthquakes() throws JSONException {
        List<Earthquake> result = QueryUtils.parseEarthquakes("{\"features\":["
                + feature("null", "\"A\"") + "," + feature("5", "null") + ","
                + feature("6", "\"B\"") + "]}");

        assertEquals(1, result.size());
        assertEquals("B", result.get(0).getPrimaryLocation());
    }

    @Test
    public void rejectsUnexpectedResponses() {
        assertThrows(JSONException.class, () -> QueryUtils.parseEarthquakes(""));
        assertThrows(JSONException.class, () -> QueryUtils.parseEarthquakes("<html></html>"));
        assertThrows(JSONException.class, () -> QueryUtils.parseEarthquakes("{}"));
    }

    @Test
    public void readsUtf8() throws IOException {
        byte[] bytes = "Åland\nIslands".getBytes(StandardCharsets.UTF_8);
        assertEquals("Åland\nIslands",
                QueryUtils.readFromStream(new ByteArrayInputStream(bytes)));
    }

    @Test
    public void rejectsOversizedResponse() throws IOException {
        byte[] largest = new byte[QueryUtils.MAX_RESPONSE_BYTES];
        assertEquals(largest.length,
                QueryUtils.readFromStream(new ByteArrayInputStream(largest)).length());

        byte[] tooLarge = new byte[QueryUtils.MAX_RESPONSE_BYTES + 1];
        assertThrows(IOException.class,
                () -> QueryUtils.readFromStream(new ByteArrayInputStream(tooLarge)));
    }

    @Test
    public void validatesMinMagnitude() {
        for (String valid : new String[]{"0", "6", "5.5", "4.25", "10"}) {
            assertTrue(valid, QueryUtils.isValidMinMagnitude(valid));
        }
        for (String invalid : new String[]{
                null, "", ".", "-1", "10.1", "99", "NaN", "5d", "1e1", "6&limit=20000", "6\n"}) {
            assertFalse("" + invalid, QueryUtils.isValidMinMagnitude(invalid));
        }
    }
}
