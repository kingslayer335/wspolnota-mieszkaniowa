# Cyfrowe Zarządzanie Wspólnotą Mieszkaniową

Aplikacja webowa do zarządzania wspólnotą mieszkaniową. Obejmuje ewidencję mieszkań i mieszkańców, obsługę zgłoszeń, rozliczanie opłat, udostępnianie dokumentów i powiadomienia. Dostęp do danych zależy od roli: administrator zarządza całą wspólnotą, a mieszkaniec widzi tylko dane, które go dotyczą.

## Funkcje

**Mieszkania.** Administrator dodaje i edytuje lokale, przypisuje im właścicieli i dołącza zdjęcia. Mieszkaniec ma wgląd w swoje mieszkania.

**Zgłoszenia.** Mieszkaniec zgłasza sprawę dotyczącą mieszkania, płatności, dokumentu lub innego tematu i może dodać załączniki. Korespondencja z administratorem odbywa się w ramach zgłoszenia, które przechodzi przez statusy: nowe, w realizacji, zamknięte. Administrator może też wysłać ogłoszenie do wszystkich mieszkańców.

**Płatności.** Administrator wystawia opłatę z kwotą, terminem i danymi do przelewu. Mieszkaniec zgłasza wykonanie przelewu, a administrator potwierdza wpłatę. Aplikacja nie jest zintegrowana z bankiem ani operatorem płatności.

**Dokumenty.** Umowy, faktury, rachunki i raporty przypisane do mieszkańca. Pliki można pobrać, a PDF także wyświetlić w przeglądarce.

**Powiadomienia.** Informują na bieżąco m.in. o nowych opłatach, odpowiedziach na zgłoszenia i zmianach statusu. Wcześniejsze powiadomienia są dostępne w historii.

**Użytkownicy.** Konta zakłada i usuwa administrator. Każdy użytkownik może edytować swój profil i zmienić hasło.

## Stack technologiczny

| Warstwa | Technologie |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Security, Spring Data JPA, MapStruct, Lombok |
| Frontend | Angular 21, TypeScript, RxJS, Tailwind CSS 4 |
| Baza danych | PostgreSQL |
| Uwierzytelnianie | JWT, BCrypt |
| Dokumentacja API | OpenAPI, Swagger UI |
| Testy | JUnit, Mockito, Vitest |
| Infrastruktura | Docker, Render, Neon |

## Architektura

Frontend jest aplikacją typu SPA, która komunikuje się z backendem przez REST API. Backend ma budowę warstwową: kontrolery przyjmują żądania, serwisy realizują logikę biznesową, a repozytoria odpowiadają za dostęp do bazy. Encje nie są zwracane bezpośrednio, tylko mapowane na obiekty DTO.

Uprawnienia są sprawdzane na dwóch poziomach: według roli na endpointach oraz według właściciela zasobu w serwisach. Powiadomienia na żywo są przesyłane przez Server-Sent Events. Załączniki są przechowywane w bazie danych, a ich zawartość jest pobierana dopiero przy otwarciu pliku.

## Struktura repozytorium

| Ścieżka | Zawartość |
|---|---|
| `commonwealth/` | backend |
| `frontend/` | frontend |
| `docker-compose.yml` | lokalna baza danych |
| `render.yaml` | konfiguracja wdrożenia |
