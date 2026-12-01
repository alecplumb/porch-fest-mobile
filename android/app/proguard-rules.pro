# kotlinx.serialization ships its own consumer rules for @Serializable classes; these keep the
# generated serializers of the two places the app relies on them by name at runtime.
# The snapshot's wire format:
-keep,includedescriptorclasses class org.towerporchfest.data.remote.**$$serializer { *; }
-keepclassmembers class org.towerporchfest.data.remote.** { *** Companion; }
-keepclasseswithmembers class org.towerporchfest.data.remote.** { kotlinx.serialization.KSerializer serializer(...); }
# Navigation keys, saved and restored with the back stack:
-keep,includedescriptorclasses class org.towerporchfest.app.ui.**$$serializer { *; }
-keepclassmembers class org.towerporchfest.app.ui.** { *** Companion; }
-keepclasseswithmembers class org.towerporchfest.app.ui.** { kotlinx.serialization.KSerializer serializer(...); }

# Ktor and OkHttp reference optional classes that are not on Android.
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**
