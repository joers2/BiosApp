# BiosApp – Stoeltoewijzing (Kotlin + Compose + Room)

Kleine demo-app voor een bioscoop-reserveringssysteem: **gegeven een aantal personen** zoekt de app **de best passende stoelen** en toont dit **visueel**.

## Wat zit erin?

- **Room database** met een `seats` tabel (stoelen + bezetting).
- **Stoeltoewijzingslogica** in pure Kotlin (`SeatSelector`).
- **Jetpack Compose UI**: een grid met stoelen (vrij/bezet/suggestie) + knoppen om te testen.
- **Unit tests** voor de selector.

## Belangrijkste bestanden

- **Database (Room)**:
  - `app/src/main/java/com/jinte/biosapp/data/BiosDatabase.kt`
  - `app/src/main/java/com/jinte/biosapp/data/SeatEntity.kt`
  - `app/src/main/java/com/jinte/biosapp/data/SeatDao.kt`
  - `app/src/main/java/com/jinte/biosapp/data/SeatRepository.kt`

- **Algoritme**:
  - `app/src/main/java/com/jinte/biosapp/domain/SeatSelector.kt`

- **UI / Demo**:
  - `app/src/main/java/com/jinte/biosapp/ui/BiosApp.kt`
  - `app/src/main/java/com/jinte/biosapp/ui/BiosViewModel.kt`

## Algoritme (kort)

De selector zoekt **aaneengesloten vrije stoelen binnen één rij**.

- **Eerst**: probeer de hele groep naast elkaar te plaatsen.
- **Als er meerdere opties zijn**: kies de optie met de **laagste stoelnummers** (we scannen rij-voor-rij, stoel-voor-stoel).
- **Als de groep niet volledig naast elkaar past**:
  - we nemen het **grootst mogelijke blok** dat wél past (en voor die blokgrootte ook weer de **eerste/laagste** plek),
  - en herhalen dit tot iedereen geplaatst is.

Output is een `IntArray` met de geselecteerde stoelnummers (en intern ook de blokken/chunks voor uitleg in de UI).

## Demo gebruiken

1. Start de app.
2. Kies **Aantal personen**.
3. Klik **Suggestie** (stoelen worden blauw gemarkeerd).
4. Klik **Reserveer** (wordt bezet/rood in de database).
5. Klik **Random bezet** voor een nieuwe willekeurige bezetting.
6. Klik **Alles vrij** om alles te resetten.

## Hall size / schaalbaarheid

De database wordt 1x geïnitialiseerd in `BiosViewModel`:

- `seatRepository.ensureSeats(rows = 12, cols = 20)`

Voor performance-tests kun je dit aanpassen (bijv. `rows=100, cols=100` → 10.000 stoelen).

## Tests

Er staan 2 unit tests in:

- `app/src/test/java/com/jinte/biosapp/SeatSelectorTest.kt`

Run:

```bash
./gradlew.bat testDebugUnitTest
```




