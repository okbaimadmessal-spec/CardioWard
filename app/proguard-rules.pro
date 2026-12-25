# Keep SQLCipher native bindings and Kotlinx Serialization models
-keep class net.zetetic.database.sqlcipher.** { *; }
-keep class com.cardioward.local.data.local.entity.** { *; }
-keepattributes *Annotation*, InnerClasses
-dontwarn kotlinx.serialization.**
