# So you want to watch YouTube – system regułowy w Drools

System ekspercki, który na podstawie dialogu z użytkownikiem poleca kanały YouTube.
Baza wiedzy odwzorowuje cały schemat blokowy „So you want to watch YouTube” (Karen Kavett):
65 pytań, 71 możliwych rekomendacji.

## Środowisko

| Element | Wersja |
|---|---|
| Java JDK | 11 |
| Drools Runtime | 7.46.0.Final |
| Eclipse IDE | _(wpisz wersję, w której realizowano projekt)_ |
| Maven | wbudowany m2e w Eclipse albo Maven 3.x |

Biblioteki zewnętrzne pobiera Maven (`pom.xml`): Drools 7.46.0.Final, Gson 2.10.1 (odczyt JSON), Logback 1.2.13 (logi).

## Import i uruchomienie

**Eclipse:** File → Import → Maven → Existing Maven Projects → wskaż folder projektu.
Następnie prawy klik na `com.sample.Main` → Run As → Java Application.

**Wiersz poleceń** (wymaga środowiska graficznego):

```
mvn compile exec:java
```

## Architektura (podział na trzy komponenty)

| Komponent | Pliki | Odpowiedzialność |
|---|---|---|
| Baza wiedzy | `src/main/resources/com/sample/rules/Youtube.drl` | Cała wiedza przedmiotowa: typy `Answer`, `Ask`, `Recommendation`, reguły pytań i reguły wniosków |
| Mechanizm wnioskowania | `Engine.java`, `kmodule.xml` | Uruchamia sesję Drools, przekazuje faktom `Ask` / `Answer` dane między Javą a DRL (przez `FactType`, bez klas przedmiotowych w Javie) |
| Interfejs | `Gui.java`, `Question.java`, `Main.java` | Okno Swing: radio-buttony (wybór jednokrotny) i checkboxy (wielokrotny) |
| Zasoby tekstowe | `src/main/resources/i18n/pl.json`, `Texts.java` | Treść pytań, odpowiedzi i nazw kanałów; klucze są symbolami z DRL |

Klucze w `pl.json`: `questions.<pytanie>`, `answers.<pytanie>.<odpowiedź>`, `channels.<KANAŁ>`.
Dodanie wersji językowej = dodanie pliku w `i18n/` o tych samych kluczach.

## Jak działa dialog

1. Reguła `Ask <pytanie>` ma w warunku odpowiedź na poprzednie pytanie (kontekst), więc kolejne pytanie zależy od dotychczasowych odpowiedzi.
2. Wstawia fakt `Ask` (treść pytania to tylko symbol i lista symboli opcji).
3. GUI wyświetla pytanie, a odpowiedzi wraca do pamięci roboczej jako fakty `Answer`.
4. Reguły `Recommend <KANAŁ>` wnioskują końcowe rekomendacje z odpowiedzi; rozwiązania nie istnieją jako fakty początkowe i nie używamy `query`.

Pierwsze pytanie („Kogo chcesz oglądać?”) jest wielokrotnego wyboru: wybór kilku typów otwiera kilka gałęzi dialogu naraz, a wynikiem jest suma rekomendacji.
