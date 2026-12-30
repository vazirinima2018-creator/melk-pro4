# Rooms entities and DAOs are generated at compile time
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Hilt / Dagger generated entry points
-keep class dagger.hilt.** { *; }
-keep class **_HiltModules { *; }
