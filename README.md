# Test USB dla kontrolerów DJI

Pierwsza wersja sprawdza widoczność kontrolera USB bez ekranu. Nie odczytuje ani nie zmienia trybu CE/FCC, mocy nadajnika ani oprogramowania. Identyfikatory USB nie pozwalają potwierdzić profilu radiowego ani modelu drona.

## Pierwszy test

1. Zaloguj się do GitHuba i otwórz [Actions](https://github.com/leonbaginski2022-cmd/dji-free-FCC-al-drones/actions/workflows/build.yml). Wejdź w zakończone powodzeniem uruchomienie. W sekcji **Artifacts** pobierz **Test-USB** i rozpakuj ZIP. Paczka ma termin ważności 7 dni. Później możesz użyć przycisku **Run workflow**.
2. **Windows 10/11** – otwórz plik `Test-USB.html` bezpośrednio w Chrome lub Edge. Możesz go też pobrać z [kodu projektu](Test-USB.html) przyciskiem **Download raw file**. Podłącz włączony kontroler do komputera kablem do transmisji danych. Wybierz **Wybierz urządzenie USB** i wskaż kontroler. Nie wybieraj innych urządzeń. Jeśli kontrolera brakuje, rozwiń pomoc na dole ekranu. Nie trzeba zmieniać sterowników.
3. **Android** – w paczce jest testowy plik `Test-USB.apk`. Po instalacji połącz włączony kontroler z telefonem tak jak do lotu. Otwórz Test USB, wybierz **Sprawdź USB w telefonie**, potem swój kontroler. W trybie akcesorium Android może nie udostępniać VID/PID.
4. W obu testach dron może być wyłączony. Wybierz kontroler i wpisz model drona. Użyj **Kopiuj raport** i przejrzyj wynik przed udostępnieniem. Nie wpisuj numeru seryjnego.

Raport pokazuje ostatni odczyt. Po zmianie kabla lub kontrolera ponów test. Brak sprzętu na liście może wynikać m.in. z roli USB, kabla, sterownika lub ograniczeń przeglądarki. Aplikacja nie wysyła raportu do sieci ani nie zapisuje go w repozytorium.

## Dla programistów

- `node --test test.cjs` – testy logiki interfejsu na symulowanych danych, bez fizycznego sprzętu.
- `bash android/build.sh` – kompilacja na Linuksie z JDK 17, Android SDK (platforma 35 lub nowsza, Build Tools), zmienną ANDROID_HOME oraz narzędziami zip i unzip. Wyniki trafiają do dist/. Minimalny Android 8.0. Użyj aktualnego Android System WebView.
- Każda kompilacja generuje jednorazowy klucz testowy. Aktualizacja z innym podpisem wymaga odinstalowania wcześniejszej wersji testowej. Nie używaj tego podpisu w wydaniu produkcyjnym.
- Interfejs na komputerze wykorzystuje WebUSB. W APK lokalny interfejs korzysta z UsbManager przez wąski most do listowania urządzeń i kopiowania raportu. Brak uprawnienia INTERNET i operacji zapisu na urządzeniach USB.

Dokumentacja producentów: [Android USB](https://developer.android.com/develop/connectivity/usb/accessory), [DJI AirLinkKey](https://developer.dji.com/api-reference-v5/android-api/Components/IKeyManager/Key_Airlink_AirlinkKey.html), [zgodność DJI Mobile SDK](https://developer.dji.com/doc/mobile-sdk-tutorial/en/index.html).
