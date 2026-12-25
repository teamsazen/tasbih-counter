# Room finds its generated databases by name and calls their empty constructor.
# Glance brings WorkManager, which still uses the older Room.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class * extends androidx.room3.RoomDatabase { <init>(); }
