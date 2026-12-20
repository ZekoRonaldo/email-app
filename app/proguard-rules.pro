# ProGuard Rules for Email App

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.android.HiltFragment
-keep class * extends dagger.hilt.android.HiltActivity
-keep class * extends dagger.hilt.android.HiltViewModel

# Keep Room entities and DAOs
-keep class com.emailapp.core.domain.model.** { *; }
-keep class com.emailapp.core.data.db.dao.** { *; }
-keep class com.emailapp.core.data.db.AppDatabase { *; }

# Keep Kotlinx Serialization
-keep class kotlinx.serialization.** { *; }
-keep class com.emailapp.**$$serializer { *; }

# Keep Ktor client
-keep class io.ktor.** { *; }
-keep class io.ktor.client.** { *; }

# Keep Coil
-keep class coil3.** { *; }

# Keep OkHttp
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Firebase Messaging
-keep class com.google.firebase.messaging.** { *; }

# Keep Tink
-keep class com.google.crypto.tink.** { *; }

# Keep SQLCipher
-keep class net.sqlcipher.** { *; }

# Keep Material 3
-keep class androidx.compose.material3.** { *; }

# Keep our custom components
-keep class com.emailapp.core.designsystem.** { *; }

# Keep ViewModels
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Keep Parcelable/Serializable
-keep class * implements android.os.Parcelable { *; }
-keep class * implements java.io.Serializable { *; }

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Don't obfuscate resource references
-keepclassmembers class ** {
    public static final int *;
}

# Keep annotated classes
-keep @interface * { *; }
-keep @interface androidx.annotation.* { *; }
-keep class * {
    @androidx.annotation.* *;
}