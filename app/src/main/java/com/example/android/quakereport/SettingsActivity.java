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

import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.EditTextPreference;
import androidx.preference.PreferenceFragmentCompat;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_activity);
    }

    public static class EarthquakePreferenceFragment extends PreferenceFragmentCompat {

        @Override
        public void onCreatePreferences(@Nullable Bundle savedInstanceState,
                                        @Nullable String rootKey) {
            setPreferencesFromResource(R.xml.settings_main, rootKey);

            EditTextPreference minMagnitude =
                    findPreference(getString(R.string.settings_min_magnitude_key));
            if (minMagnitude == null) {
                return;
            }
            // The AndroidX preference ignores these when they are set in XML.
            minMagnitude.setOnBindEditTextListener(editText -> {
                editText.setInputType(
                        InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                editText.selectAll();
            });
            // Returning false keeps the previous value.
            minMagnitude.setOnPreferenceChangeListener((preference, value) -> {
                boolean valid = QueryUtils.isValidMinMagnitude((String) value);
                if (!valid) {
                    Toast.makeText(requireContext(), R.string.invalid_min_magnitude,
                            Toast.LENGTH_SHORT).show();
                }
                return valid;
            });
        }
    }
}
