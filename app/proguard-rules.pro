# Add project specific ProGuard rules here.

# AndroidX
-keep class androidx.** { *; }
-keep interface androidx.** { *; }

# Material Design
-keep class com.google.android.material.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.**
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Lifecycle
-keep class * extends android.arch.lifecycle.LifecycleObserver { *; }
-keep class * extends android.arch.lifecycle.GeneratedAdapter { *; }

# RxJava
-dontwarn sun.misc.**
-keepclassmembers class rx.internal.util.unsafe.*ArrayQueue*Field* {
    long producerIndex;
    long consumerIndex;
}

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.security.**
-keep class **$SpecialClass { *; }

# 保留实体类
-keep class me.bakumon.moneykeeper.database.entity.** { *; }

# 保留 ViewModel
-keep class * extends android.arch.lifecycle.ViewModel { *; }

# Timber
-dontwarn timber.log.Timber
