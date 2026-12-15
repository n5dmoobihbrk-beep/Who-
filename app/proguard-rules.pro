# Keep Firestore models and Credential Manager serialization safe in release builds
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
}
-keep class com.example.data.** { *; }
-keepclassmembers class com.example.data.** { *; }
