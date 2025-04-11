# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Mantiene servicios y entidades del proyecto
-keep class com.example.atypicaltracker.data.service.** { *; }
-keep class com.example.atypicaltracker.domain.** { *; }
-keep class com.example.atypicaltracker.domain.entities.ItemPdf { *; }
-keep class com.example.atypicaltracker.domain.entities.** { *; }

## Mantiene las anotaciones necesarias para Retrofit y Gson
#-keepattributes Signature, RuntimeVisibleAnnotations, AnnotationDefault
#
## Google/Firebase
#-keep class com.google.android.gms.** { *; }
#-keep class com.google.firebase.** { *; }
#
# Retrofit
-keep class retrofit2.** { *; }
-dontwarn retrofit2.**
-keepattributes Exceptions
-keep interface retrofit2.Call
-keep class retrofit2.Response
-keep class okhttp3.ResponseBody { *; }

# Asegura que se mantengan los métodos anotados (@POST, @GET, etc.)
-keepclassmembers class * {
    @retrofit2.http.* <methods>;
}
#
## Evita que ProGuard elimine los converters y call adapters
#-keep class * implements retrofit2.Converter$Factory
#-keep class * implements retrofit2.CallAdapter$Factory
#
## Gson
#-keep class com.google.gson.** { *; }
#-dontwarn com.google.gson.**
#
## Coroutines (si usás suspend)
#-dontwarn kotlin.coroutines.**
#
## Dagger / Hilt
#-keep class dagger.** { *; }
#-dontwarn dagger.**
#-keep class javax.inject.** { *; }
#-dontwarn javax.inject.**
#-keep class dagger.hilt.** { *; }
#-dontwarn dagger.hilt.**
#
## ✅ Asegura que Retrofit conserve los métodos suspend y genéricos correctamente
#-keepattributes Signature, InnerClasses, EnclosingMethod
#
## ✅ Mantiene toda clase que use @Keep
#-keep @androidx.annotation.Keep class * { *; }
#
## ✅ Mantiene los miembros de clases anotadas con @Keep
#-keepclassmembers class * {
#    @androidx.annotation.Keep *;
#}

-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation