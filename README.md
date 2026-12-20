# E2 Digital

Spring Boot 4.1.2 mit Java 25 und Vue 3 mit TypeScript. Die Ordner folgen dem Aufbau von Auto Ankauf, Food Order und Huqqazone.

## Lokal starten

In zwei PowerShell-Fenstern vom Projektordner aus starten. Java 25 als JAVA_HOME setzen und Node 26 verwenden.

```powershell
Set-Location etwodigital-core
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.5.0.3'
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

```powershell
Set-Location etwodigital-gui
npm ci
npm run dev
```

[Website](http://localhost:5173) und [Mitarbeiter-Login](http://localhost:5173/login). Vite leitet /api an 127.0.0.1:8080 weiter. Lokal legt Flyway Enes und Eray mit dem Passwort `test1234` an. Die H2-Datei liegt unter etwodigital-core/data. Das Profil local ausschließlich für lokale Entwicklung verwenden.

Die Benutzernamen `enes` (Enes Gökmen) und `eray` (Eray Öztürk) funktionieren in jeder Groß- und Kleinschreibung. Über das Zahnrad neben dem Benutzernamen können beide ihr eigenes Profil bearbeiten. Für ein neues Passwort sind das aktuelle Passwort und mindestens 12 Zeichen für das neue Passwort erforderlich.

## Supabase vorbereiten

Ohne local-Profil starten. Umgebungsvariablen im Backend setzen, Zugangsdaten nicht einchecken.

- `DB_PASSWORD` auf das Supabase-Datenbankpasswort setzen. Das Passwort wird separat übergeben und benötigt keine URL-Kodierung.
- Der Supabase-Session-Pooler auf Port 5432 und der Projektbenutzer stehen in `etwodigital-core/src/main/resources/application.yml`. Optional mit `DB_URL` (JDBC-URL) und `DB_USER` überschreiben.
- Flyway legt beim ersten Start im leeren Schema beide Administratoren mit dem Startpasswort `test1234` an. Beide Passwörter vor der öffentlichen Freigabe über das Zahnrad ändern.

Flyway und JPA verwenden `public`. Die SQL-Migrationen liegen direkt in `src/main/resources/db/migration`. Bestehende Daten aus anderen Schemas werden nicht automatisch übernommen.

Frontend und API unter derselben HTTPS-Domain betreiben, /api an Spring weiterleiten und für Vue-Routen index.html ausliefern. Die Anmeldung verwendet Spring Security, Sitzungscookies und CSRF-Schutz.

## Abrechnung

1. Kunden anlegen oder Anfragen in Kunden umwandeln.
2. Verträge und Einzelkosten mit Zeitraum und Intervall erfassen. Vertragsende ist einschließlich. Die Verlängerung ist ein Merkmal, das Enddatum wird manuell gepflegt.
3. Gemeinsame Ressourcen einmal unter Infrastruktur anlegen und unter Zuordnungen mit Kunden verbinden. Keine zusätzliche Ausgabe für dieselbe Rechnung erfassen.
4. Bei einem Wechsel den bisherigen Zeitraum beenden und eine neue Zuordnung anlegen. Preisänderungen über eine neue Ressource mit neuem Zeitraum abbilden. Bearbeiten und Löschen wirkt rückwirkend.
5. Die Übersicht zeigt Planwerte in Euro. Quartals-, Halbjahres- und Jahresbeträge werden auf Monate verteilt, Teilmonate nach Kalendertagen gewichtet. Einmalbeträge zählen im Startmonat. Reale Zahlungseingänge sind separat. Freie Prozente und Zeiten ohne Nutzer trägt die Agentur. Kein Ersatz für die Buchhaltung.

## Docker-Image veröffentlichen

Nach dem Push in GitHub unter Actions den Workflow „E2 Digital Docker“ auf dem Branch `main` manuell starten. Der Build bündelt Vue und Spring Boot in einem Container auf Port 8080. Nach erfolgreichen Tests veröffentlicht der Workflow das Image unter `ghcr.io/enes-goekmen/etwodigital` mit den Tags `latest` und dem Commit-SHA.

Für Coolify optional die Repository-Variable `COOLIFY_AUTO_DEPLOY=true` und die Secrets `COOLIFY_DEPLOY_WEBHOOK` und `COOLIFY_TOKEN` setzen. Das Datenbankpasswort nur als Laufzeitvariable `DB_PASSWORD` im Deployment eintragen.

## Kontaktformular und SMTP

In Coolify am Backend-Container als Laufzeitvariablen setzen:

```env
SPRING_MAIL_HOST=smtp.world4you.com
SPRING_MAIL_PORT=587
SPRING_MAIL_USERNAME=office@etwodigital.at
SPRING_MAIL_PASSWORD=<Postfachpasswort>
```

Die Anwendung verwendet SMTP-Authentifizierung und verpflichtendes STARTTLS. Das Passwort nicht im Repository, in der Build-Konfiguration oder im Frontend speichern. Optional lässt sich das interne Empfangspostfach über `APP_CONTACT_MAIL_OFFICE_ADDRESS` ändern (Standard: `office@etwodigital.at`).

Kontaktanfragen werden zuerst in der Datenbank erfasst. Flyway V3 ergänzt zwei unabhängige Versandstatus; der Worker verarbeitet ausstehende Nachrichten regelmäßig, ohne den HTTP-Request aufzuhalten. Neue Website-Anfragen erzeugen eine interne Benachrichtigung mit Reply-To der anfragenden Person sowie eine HTML-Empfangsbestätigung mit Textalternative und Anfragenummer. Vorhandene und manuell angelegte CRM-Anfragen lösen keinen nachträglichen Mailversand aus. Der Versandstatus im CRM zeigt die SMTP-Übergabe, keine Bestätigung der Zustellung ins Postfach. Bei Fehlern oder unklarem Versand wird nicht automatisch erneut gesendet, um doppelte E-Mails zu vermeiden. Fehlende SMTP-Konfiguration lässt die Nachrichten ausstehend. Die Anwendung begrenzt Kontaktformular-Anfragen pro Empfänger, Verbindungsadresse und global im Arbeitsspeicher (pro Instanz); hinter einem Proxy können mehrere Besucher dieselbe Verbindungsadresse teilen.

Das lokale Profil deaktiviert den Hintergrundversand standardmäßig. Für einen bewussten lokalen SMTP-Test mit einem Testpostfach `APP_CONTACT_MAIL_WORKER_ENABLED=true` und die SMTP-Variablen setzen. Nach dem Produktions-Deployment eine eigene Testanfrage absenden, beide Postfächer prüfen und im CRM kontrollieren, dass beide Versandstatus auf „Gesendet“ wechseln. Bei Bedarf die SPF-, DKIM- und DMARC-Konfiguration beim Domain-/Mailanbieter prüfen.

## Prüfung und offene Punkte

Im Backend `.\mvnw.cmd test` und im Frontend `npm run build` ausführen. Die Integrationstests verwenden eigene H2-Datenbanken und einen simulierten SMTP-Versand; dabei werden keine echten E-Mails verschickt. Vor Veröffentlichung die bisherigen ODWS-Firmendaten im Impressum sowie Hosting, Speicherfristen und mögliche Drittlandübermittlungen im Datenschutztext prüfen.
