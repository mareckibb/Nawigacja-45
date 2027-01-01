package pl.marecki.nawigacja45;

import android.os.ParcelFileDescriptor;

// Usluga uzytkownika Shizuku: dziala jako shell (uid 2000), instaluje
// wybrany plik APK nowej wersji Nawigacji 45 z wpisem instalatora
// Google Play, zeby program zostal na liscie Android Auto.
interface IUpdateService {
    String installApk(in ParcelFileDescriptor apk) = 1;
    void destroy() = 16777114;
}
