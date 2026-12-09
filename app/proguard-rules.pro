# Add project specific ProGuard rules here.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Retrofit & Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.kebulalfarid.management.data.model.** { *; }
-dontwarn retrofit2.**
-suppresswarnings okhttp3.**
