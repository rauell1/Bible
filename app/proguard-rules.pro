# Keep Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.scripturepath.app.data.remote.**$$serializer { *; }
-keep,includedescriptorclasses class com.scripturepath.app.data.backup.**$$serializer { *; }
-keep,includedescriptorclasses class com.scripturepath.app.updater.**$$serializer { *; }
-keepclassmembers class com.scripturepath.app.** {
    *** Companion;
}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
