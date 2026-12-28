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

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;

/**
 * Creates and fills the list item for each earthquake.
 */
public class EarthquakeAdapter extends ArrayAdapter<Earthquake> {

    /** Circle colors, indexed by the magnitude rounded down. */
    private static final int[] MAGNITUDE_COLORS = {
            R.color.magnitude1, // 0 and 1 share a color
            R.color.magnitude1,
            R.color.magnitude2,
            R.color.magnitude3,
            R.color.magnitude4,
            R.color.magnitude5,
            R.color.magnitude6,
            R.color.magnitude7,
            R.color.magnitude8,
            R.color.magnitude9,
            R.color.magnitude10plus,
    };

    // Formatters are slow to create, so they are shared by all rows.
    private final DecimalFormat mMagnitudeFormat = new DecimalFormat("0.0");
    private final DateFormat mDateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM);
    private final DateFormat mTimeFormat;

    /** Holds a row's views, so they are looked up only once. */
    private static final class ViewHolder {
        final TextView magnitude;
        final GradientDrawable magnitudeCircle;
        final TextView locationOffset;
        final TextView primaryLocation;
        final TextView date;
        final TextView time;

        ViewHolder(View row) {
            magnitude = row.findViewById(R.id.magnitude);
            // mutate() stops rows from sharing one color.
            magnitudeCircle = (GradientDrawable) magnitude.getBackground().mutate();
            locationOffset = row.findViewById(R.id.location_offset);
            primaryLocation = row.findViewById(R.id.primary_location);
            date = row.findViewById(R.id.date);
            time = row.findViewById(R.id.time);
        }
    }

    public EarthquakeAdapter(@NonNull Context context) {
        super(context, 0);
        // Follows the user's 12 or 24 hour setting.
        mTimeFormat = android.text.format.DateFormat.getTimeFormat(context);
    }

    /** Replaces the whole list with a single redraw. */
    void setEarthquakes(List<Earthquake> earthquakes) {
        setNotifyOnChange(false);
        clear();
        addAll(earthquakes);
        notifyDataSetChanged(); // Also turns notifyOnChange back on.
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView;
        ViewHolder holder;
        if (row == null) {
            row = LayoutInflater.from(getContext())
                    .inflate(R.layout.earthquake_list_item, parent, false);
            holder = new ViewHolder(row);
            row.setTag(holder);
        } else {
            holder = (ViewHolder) row.getTag();
        }

        Earthquake earthquake = getItem(position);

        holder.magnitude.setText(mMagnitudeFormat.format(earthquake.getMagnitude()));
        holder.magnitudeCircle.setColor(getMagnitudeColor(earthquake.getMagnitude()));

        String offset = earthquake.getLocationOffset();
        holder.locationOffset.setText(
                offset != null ? offset : getContext().getString(R.string.near_the));
        holder.primaryLocation.setText(earthquake.getPrimaryLocation());

        Date date = new Date(earthquake.getTimeInMilliseconds());
        holder.date.setText(mDateFormat.format(date));
        holder.time.setText(mTimeFormat.format(date));

        return row;
    }

    private int getMagnitudeColor(double magnitude) {
        int index = (int) Math.floor(magnitude);
        index = Math.max(0, Math.min(index, MAGNITUDE_COLORS.length - 1));
        return ContextCompat.getColor(getContext(), MAGNITUDE_COLORS[index]);
    }
}
