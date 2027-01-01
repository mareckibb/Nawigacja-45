# Nawigacja 45 - reguly R8 (minify).
# Komponenty z manifestu i metody mostka JS musza zachowac nazwy:
# mostek PanelNet jest wolany ze stron aplikacji po nazwie metody.
-keep class pl.marecki.nawigacja45.MainActivity { *; }
-keep class pl.marecki.nawigacja45.NavApplication { *; }
-keep class pl.marecki.nawigacja45.car.Nav45CarAppService { *; }
-keep class pl.marecki.nawigacja45.NavWidgetProvider* { *; }
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn kotlin.**
-dontwarn org.jetbrains.**
-dontwarn com.google.common.**
-dontwarn androidx.**
-dontwarn java.lang.invoke.**

# Shizuku: provider z manifestu, usluga uzytkownika tworzona refleksja
# po nazwie klasy, BinderContainer z CREATOR-em.
-keep class rikka.shizuku.** { *; }
-keep class rikka.sui.** { *; }
-keep class moe.shizuku.** { *; }
-keep class pl.marecki.nawigacja45.UpdateService { *; }
-keep class pl.marecki.nawigacja45.IUpdateService { *; }
-keep class pl.marecki.nawigacja45.IUpdateService$* { *; }
-dontwarn rikka.shizuku.**
-dontwarn moe.shizuku.**

# Komponenty z manifestu tworzy system refleksja (AppComponentFactory):
# musza zostac public, z publicznym konstruktorem bezargumentowym i
# oryginalna nazwa. Samo -keep nie poszerza widocznosci klasy
# package-private (crash NavWidgetProvider4x1 w v1.34), dlatego
# klasy sa public w zrodlach, a tu dodatkowo wymuszamy zachowanie.
-keep public class pl.marecki.nawigacja45.MainActivity {
    public <init>();
    *;
}
-keep public class pl.marecki.nawigacja45.NavApplication {
    public <init>();
    *;
}
-keep public class pl.marecki.nawigacja45.car.Nav45CarAppService {
    public <init>();
    *;
}
-keep public class pl.marecki.nawigacja45.NavWidgetProvider {
    public <init>();
    *;
}
-keep public class pl.marecki.nawigacja45.NavWidgetProvider4x1 {
    public <init>();
    *;
}
-keep public class pl.marecki.nawigacja45.NavWidgetProvider4x3 {
    public <init>();
    *;
}
-keep public class pl.marecki.nawigacja45.NavWidgetProvider4x4 {
    public <init>();
    *;
}
-keep public class rikka.shizuku.ShizukuProvider {
    public <init>();
    *;
}
-keep public class androidx.car.app.CarAppMetadataHolderService {
    public <init>();
    *;
}
-keep public class androidx.car.app.CarAppPermissionActivity {
    public <init>();
    *;
}
-keep public class androidx.car.app.notification.CarAppNotificationBroadcastReceiver {
    public <init>();
    *;
}
