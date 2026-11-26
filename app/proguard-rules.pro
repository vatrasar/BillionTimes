# Keep Kotlinx Serialization, Retrofit DTOs, and Navigation routes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep class com.assiya.translateandfix.core.data.remote.dto.** { *; }
-keep,includedescriptorclasses class com.assiya.translateandfix.core.data.remote.dto.**$$serializer { *; }
-keep class com.assiya.translateandfix.features.**.navigation.** { *; }
-keep,includedescriptorclasses class com.assiya.translateandfix.features.**.navigation.**$$serializer { *; }
