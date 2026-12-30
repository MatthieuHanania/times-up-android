# ProGuard / R8 rules for Time's Up!
# Keeps only the kotlinx.serialization metadata needed for app domain models.
# Rules for kotlinx.serialization.json.** are supplied automatically by the
# library's bundled consumer ProGuard rules.

# Required for Kotlin serialization annotations and nested $$serializer classes.
-keepattributes *Annotation*, InnerClasses

# Silence benign notes about optional Kotlin serialization annotation metadata.
-dontnote kotlinx.serialization.AnnotationsKt

# Preserve generated $$serializer classes, Companion objects, and serializer(...)
# factory methods strictly for @Serializable models under com.timesup.app.domain.model.
-keep,includedescriptorclasses class com.timesup.app.domain.model.**$$serializer { *; }
-keepclassmembers class com.timesup.app.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.timesup.app.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
