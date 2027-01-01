# Preserve runtime annotations and generic signatures used by Android libraries.
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Room generates implementation classes at compile time; retain annotated entities
# and database declarations for schema/runtime reflection.
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Database class * { *; }

# Keep native entry points and model classes used by Filament/SceneView JNI.
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep Readium public navigator and publication model types. Its modules use
# runtime type metadata while opening EPUB/PDF publications.
-keep class org.readium.** { *; }
