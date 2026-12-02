# garage-motorist

## Firebase setup

1. In the Firebase Console, create or open a project and enable Google Analytics.
2. Register an Android app with the application ID `io.github.zeenith09.garage`.
3. Download your `google-services.json` to `app/google-services.json`. Keep this file local.
4. Sync Gradle and run the debug build. Open Favorites and tap **Trigger test crash**, then relaunch the app online and check the Crashlytics dashboard.

Garage builds without the local config file. Adding it enables the Google services and Crashlytics Gradle plugins and the app's telemetry. Firebase dependencies are managed by the Firebase BoM.

See the [Firebase Android setup guide](https://firebase.google.com/docs/android/setup) and [Crashlytics test instructions](https://firebase.google.com/docs/crashlytics/android/test-implementation).
