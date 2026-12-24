# Retrofit uses generic response types and annotations at runtime.
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keep interface com.example.data.api.EflApiService { *; }
-keep class com.example.data.model.** { *; }
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
