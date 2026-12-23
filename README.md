# AdminTool — Fabric mod dla Minecraft 26.4

Klientowy mod (tylko po stronie klienta, bez moda na serwerze).
Menu z zapisanymi akcjami admina, otwierane klawiszem **R** lub komendą
klienta **/admintool**.

## Jak to działa

- Akcje zapisywane są w `config/admintool/actions.json`.
- Przy pierwszym uruchomieniu jest jedna przykładowa akcja:
  nazwa `tempban`, szablon `tempban [argument:gracz] [argument:czas] [argument:opis]`.
- W menu „Dodaj akcję” wpisujesz nazwę i szablon komendy.
  Przycisk „Dodaj argument” dopisuje do szablonu kolejny
  `[argument:nazwa]`, a „Dodaj opcjonalny argument” — `[optarg:nazwa]`.
  Skrót `[arg:nazwa]` działa tak samo jak `[argument:nazwa]`.
  Zwykłe słowa i liczby w szablonie zostają bez zmian, np.
  `give [arg:gracz] [arg:item] 1 [optarg:json]` — puste pole
  opcjonalne jest pomijane, więc bez json wyjdzie `give <gracz> <item> 1`.
- Wymagane argumenty muszą być wypełnione — „Wykonaj” nie wyśle
  komendy z pustym wymaganym polem (puste pole podświetla się na czerwono).
- Kliknięcie akcji otwiera formularz: jedno pole tekstowe na argument,
  z etykietą (gracz, czas, opis). Przycisk „Wykonaj” wysyła komendę
  dokładnie tak, jakby gracz wpisał ją na czacie.
- Fill klawiszem **V** (zmienialny w opcjach): patrzysz na blok i wciskasz
  V — punkt 1 zapisany, komunikat na czacie z koordynatami. Patrzysz na
  drugi blok i wciskasz V — otwiera się ekran fill z punktami, liczbą
  bloków w zaznaczeniu i polem bloku (wstępnie blok z ręki albo
  `minecraft:stone`). „Wykonaj fill” wysyła jako gracz
  `fill x1 y1 z1 x2 y2 z2 <blok>`. V w niebo nic nie zapisuje, a
  zaznaczenie powyżej 32768 bloków (limit vanilla /fill) jest odrzucane
  z błędem i nie jest wysyłane.
- Komenda jest wysyłana jako zwykła komenda gracza
  (`ClientPacketListener.sendCommand`), więc serwer sprawdza
  uprawnienia gracza. Bez uprawnień komenda po prostu nie zadziała —
  mod niczego nie wykonuje „z konsoli” i nie omija permisji.

## Budowanie

Wymagana Java 25 (np. Temurin 25).

```sh
export JAVA_HOME=/opt/jdk-25
./gradlew build
```

Gotowy plik: `build/libs/admintool-1.0.3.jar`

## Instalacja

1. Zainstaluj Fabric Loader 0.20.1 dla Minecraft 26.4.
2. Wrzuć do folderu `mods/` plik `admintool-1.0.3.jar`
   oraz Fabric API `0.169.3+26.4`.
3. Uruchom grę.

## Wersje

- Minecraft 26.4, Fabric Loader 0.20.1, Fabric API 0.169.3+26.4,
  Fabric Loom 1.19-SNAPSHOT (zgłasza się jako 1.19.7), Gradle 9.8.2, Java 25.
