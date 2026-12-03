# Règles R8 pour la build release (ClimatScope).

# --- Gson : les DTO sont désérialisés par réflexion, leurs champs et signatures doivent être conservés.
-keepattributes Signature, *Annotation*, EnclosingMethod, InnerClasses
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class com.google.gson.annotations.SerializedName
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.myapp.climatscope.data.remote.** { *; }

# --- Retrofit : interfaces de service et types de retour suspend.
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation interface com.myapp.climatscope.data.remote.WeatherApiService { *; }
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# --- Journaux de débogage retirés en release.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}

# --- Cache hors ligne : le JSON persistant utilise des noms explicites, mais ses classes doivent garder leurs champs.
-keep class com.myapp.climatscope.data.local.cache.** { *; }
