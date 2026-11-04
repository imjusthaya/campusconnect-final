# CampusConnect: context for the separate project conversation

This conversation is for CampusConnect only. Use the current attached source and PROGRESS.md
as the source of truth. Do not assume access to the previous planning chat or a private
GitHub repository. Read the current files before changing the application.

## Project and team

- Continue Haya's TSA1/TSA2 work; preserve its rules and traceability.
- Haya owns Java, UI/UX, database installation/execution, JDBC, builds and database tests.
- Bea owns this project's tests, documents, traceability, diagrams and evidence.
- Amitie writes/revises schema.sql only; Haya runs it and connects Java.
- Maxine owns BookBridge documentation; Bea owns CampusConnect documentation.
- TSA3 and TSA4 are still to be developed. Do not represent them as completed.
- The professor confirmed no defense. The original brief still mentions one; the
  later clarification overrides that presentation requirement. Keep separate written
  requirements unless they are also explicitly removed.

## Application scope

Add, search, list/refresh, update status, delete, process next; filtered/sorted views and summaries; persistence, validation and failure recovery.

## Confirmed setup checkpoint — November 4, 2026

- Apache NetBeans IDE 31; Eclipse Temurin OpenJDK and javac 26.0.2.
- JDK folder: `D:\Apache NetBeans\jdk`. Command-line Java and javac version checks pass.
- Haya reports both repositories are published. Record the actual URL in PROGRESS.md.
- Project source/release target, baseline build, code import, collaborators and database setup remain to be verified.

## Current source observations

Console intake for five service requests; request subclasses, priority-based estimates and request summaries are present in the supplied TSA2 source. This is not yet the final persistent Swing application.

The uploaded TSA2 ZIP includes src/main/java and a build.bat using --release 17, but no pom.xml or nbproject metadata. The uploaded TSA1 Java file has an empty main method; recover the actual TSA1 work for milestone evidence.

Database engine, JDK and build details must be read from the updated PROGRESS.md.
If a value is still pending, ask for it before choosing incompatible tooling or SQL.

## Schedule

- Service logic: Nov 12–14 (Plan B: Nov 13–15).
- Amitie's schema handoff: Nov 17 (Plan B: Nov 18).
- Swing/JDBC: Nov 18–19 (Plan B: Nov 19–21).
- Initial group completion: November 21, 2026.
- Plan B completion: November 23, 2026.
- Submission: November 24, 2026.
- OOP Final Project.xlsx is the shared tracker. Update statuses in Main.

## Working approach

Start by verifying the baseline builds and recording existing test results.
Implement and check one feature at a time. Preserve confirmed business rules.
Keep Java source and SQL in this project's repository; record a clear commit for
each reviewed change. Update PROGRESS.md with the actual result and next task.
Do not mark planned code, templates, or unexecuted test cases as completed work.

## Attach to the new chat

- Current project ZIP with source and shared build metadata, excluding real credentials.
- This project's requirement PDF and updated PROGRESS.md.
- Current schema.sql when Amitie has produced it.
- Current error output or test results when asking for a fix.
