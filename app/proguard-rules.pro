# Keep Kotlinx Serialization and Retrofit DTOs
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.assiya.translateandfix.core.data.remote.dto.**$$serializer { *; }
-keepclassmembers class com.assiya.translateandfix.core.data.remote.dto.** { *** Companion; }
