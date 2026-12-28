Quake Report App
===================================

This app displays a list of recent earthquakes in the world
from the U.S. Geological Survey (USGS) organization.

Used in a Udacity course in the Beginning Android Nanodegree.

Features:

- Shows up to 10 earthquakes from the last 30 days, with magnitude, place, date and time.
- Filter by minimum magnitude, and sort by magnitude or most recent, in Settings.
- Tap an earthquake to open its USGS page.
- Pull down, or use the Refresh menu item, to reload.

More info on the USGS Earthquake API is available at:
https://earthquake.usgs.gov/fdsnws/event/1/

Pre-requisites
--------------

- Android Studio Rabbit 2 (2026.2.2) or newer
- Android SDK Platform 37 and Build Tools 36.0.0
- JDK 17 or newer, if you build from the command line
- An emulator or device with Android 7.0 (API 24) or newer

Getting Started
---------------

Open the project folder in Android Studio, wait for the Gradle sync, then press Run.

From the command line, on Windows (use `./gradlew` on macOS and Linux):

    gradlew.bat assembleDebug
    gradlew.bat testDebugUnitTest
    gradlew.bat lintDebug

Support
-------

- Stack Overflow: https://stackoverflow.com/questions/tagged/android

Patches are encouraged, and may be submitted by forking this project and
submitting a pull request through GitHub. Please see CONTRIBUTING.md for more details.

License
-------

Copyright 2016 The Android Open Source Project, Inc.

Licensed to the Apache Software Foundation (ASF) under one or more contributor
license agreements.  See the NOTICE file distributed with this work for
additional information regarding copyright ownership.  The ASF licenses this
file to you under the Apache License, Version 2.0 (the "License"); you may not
use this file except in compliance with the License.  You may obtain a copy of
the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  See the
License for the specific language governing permissions and limitations under
the License.
