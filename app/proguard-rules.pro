# Baseline ProGuard / R8 rules for Time's Up!
# Task 7 will verify and harden these rules against full gameplay & Navigation Compose routes.

# Preserve kotlinx.serialization companion objects and generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.timesup.app.**$$serializer { *; }
-keepclassmembers class com.timesup.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.timesup.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
