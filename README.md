# ToDo Manager – Spring Boot REST API (mit Vue-Frontend)

Dieses Repository enthält eine kleine ToDo-Verwaltungsanwendung, die im Rahmen des
Moduls Programmentwicklung 2024 entstanden ist.
Ziel ist eine Web-Applikation, mit der Aufgaben (**ToDos**) erstellt, bearbeitet und
Verantwortlichen (**Assignees**) zugewiesen werden können.

---

## Use Case / Funktionsumfang

Standardablauf der Anwendung:

1. **Anlegen von Assignees**
2. **Anlegen von ToDos** mit optionaler Zuweisung zu Assignees
3. **Markieren von ToDos als erledigt** (`finished`)
4. **Ändern oder Löschen** von Assignees und ToDos

Die REST-API folgt gängigen REST-Best Practices, u. a.:

- `201 Created` bei erfolgreichem Erstellen inkl. Rückgabe der neuen Entität (mit ID)
- `404 Not Found`, wenn eine Entität nicht existiert
- `400 Bad Request`, wenn Client-Requests nicht valide sind

---

## Architektur & Domainmodell

Die Architektur ist bewusst einfach gehalten:

- Der Client (z. B. das Vue-Frontend) spricht per **HTTP** mit der **ToDoAPI** (Spring Boot).
- Die API persistiert Daten über **JDBC/JPA** in einer **MariaDB**-Datenbank (`ToDoDB`).

Domänenklassen gemäß Aufgabenblatt:

- **Todo**
    - `id: long`
    - `finished: boolean`
    - `priority: String`
    - `title: String`
    - `assigneeList: List<Assignee>`
    - `description: String`
    - `dueDate`, `finishedDate`, `createdDate: LocalDate`
- **Assignee**
    - `id: long`
    - `name`, `prename`, `email: String`

---

## Tech-Stack

**Backend**

- Java 21, Spring Boot (REST)
- Spring Data JPA / JDBC
- MariaDB als relationale Datenbank
- Bean Validation (JSR-303)
- OpenAPI / Swagger UI für API-Dokumentation
- Build mit Maven (`mvnw` Wrapper)

**Frontend**

- Vue.js 3 Single Page Application
- Vite Dev-Server
- Node.js & npm

---

## Projektstruktur

```text
frontend/     # Vue 3 SPA (Client)
rest-api/     # Spring Boot REST-API (ToDoAPI + DB-Anbindung)
