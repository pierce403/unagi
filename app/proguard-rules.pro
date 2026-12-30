# Preserve readable stack traces for release crash reports.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room database, generated implementations, and entity metadata.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class * {
  @androidx.room.* <fields>;
}

# SQLCipher JNI bindings and native entry points.
-keep class net.zetetic.** { *; }
-dontwarn net.zetetic.**

# ViewBinding inflation and binding entry points.
-keepclassmembers class * implements androidx.viewbinding.ViewBinding {
  public static *** inflate(...);
  public static *** bind(...);
}
