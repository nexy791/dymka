# R8 shrinks the release build. It renames and removes everything it does not see in use,
# so what is found by name at run time is listed here. The libraries bring their own rules.

# Verbose and debug messages of the libraries go nowhere in the release
-maximumremovedandroidloglevel 3

# Line numbers in the crash reports
-keepattributes SourceFile,LineNumberTable

# Firebase fills these models by the names of their fields. The rest of them may be shortened,
# Moshi brings its own rules
-keepclassmembers class com.ribsky.data.model.*ApiModel {
    <init>();
    <fields>;
    *** get*();
    *** is*();
    void set*(***);
}

# Firebase reads the type in the brackets at run time, without it the ranking does not load
-keep class com.google.firebase.database.GenericTypeIndicator
-keep class * extends com.google.firebase.database.GenericTypeIndicator

# After an update Android opens the last screens again, by the names from the old version
-keepnames class * extends androidx.fragment.app.Fragment
-keepnames class com.ribsky.** implements android.os.Parcelable
-keepnames class com.ribsky.** implements java.io.Serializable
