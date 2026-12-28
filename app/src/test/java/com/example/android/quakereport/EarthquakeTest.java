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
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class EarthquakeTest {

    private static Earthquake at(String location) {
        return new Earthquake(6, location, 0, "");
    }

    @Test
    public void splitsOffsetFromPlace() {
        Earthquake earthquake = at("5 km N of Cairo, Egypt");
        assertEquals("5 km N of", earthquake.getLocationOffset());
        assertEquals("Cairo, Egypt", earthquake.getPrimaryLocation());
    }

    @Test
    public void splitsOnFirstSeparatorOnly() {
        assertEquals("Isle of Man", at("9 km W of Isle of Man").getPrimaryLocation());
    }

    @Test
    public void hasNoOffsetWithoutSeparator() {
        Earthquake earthquake = at("Pacific-Antarctic Ridge");
        assertNull(earthquake.getLocationOffset());
        assertEquals("Pacific-Antarctic Ridge", earthquake.getPrimaryLocation());
    }
}
