-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.tetris80.offline.data.**$$serializer { *; }
-keepclassmembers class com.tetris80.offline.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.tetris80.offline.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
