# Add project specific ProGuard / R8 rules here.

# Room Database: keep generated implementation constructors and RoomDatabase subclasses
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class com.yusifalakbarzade.studyplanner.data.PlannerDatabase_Impl {
    <init>();
}

# Room Entities and TypeConverter enums
-keep class com.yusifalakbarzade.studyplanner.model.PlannerItem { *; }
-keepclassmembers enum com.yusifalakbarzade.studyplanner.model.PlannerCategory {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
