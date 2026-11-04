# CampusConnect SQL handoff

Owner of SQL writing/revisions: Amitie.
Owner of execution, database tests and Java/JDBC: Haya.
Documentation owner: Bea.

The required output is database/schema.sql for the approved database engine.
No schema.sql is supplied in this pack because the engine and final data model are
not yet agreed. An empty placeholder would not be a usable schema.

## Confirm before drafting

- [ ] Database engine and version.
- [ ] New database/schema name and permissions needed to create it.
- [ ] Table names, columns, types and required/optional values.
- [ ] Primary keys, unique constraints, foreign keys and identifier generation.
- [ ] Allowed status values and rules required by final workflows.
- [ ] Which application-calculated values should be stored versus derived.

## Observed starting information

| Existing TSA2 model | Observed information |
| --- | --- |
| Student | Student ID, name |
| ServiceRequest | Ticket number, student reference, category, priority, description |
| Request subtypes | Enrollment, document, payment and advising; estimated days are calculated by the Java classes |

Before finalizing SQL, Haya must agree the required status values, status transitions,
timestamps/queue ordering and fields needed for process-next and reports. The table above
describes existing Java source; it is not an approved relational schema. Agree persistent
identifier generation; the current in-memory ticket counter cannot by itself guarantee
unique ticket IDs across application restarts.


## Handoff procedure

1. Haya gives Amitie the confirmed field/relationship list and database engine.
2. Amitie writes SQL with brief comments and a clear execution order.
3. Amitie commits or sends the editable schema.sql file to Haya.
4. Haya runs it in a fresh test database and checks the structure.
5. Haya implements the Java connection and save/read operations.
6. If the schema needs a correction, Haya sends the exact error/needed field change.
7. Amitie revises SQL; Haya reapplies the change appropriately and repeats the checks.

Haya handles database installation, SQL execution, connection configuration and testing.
Amitie's assignment does not include those tasks or writing the application JDBC classes.
Never run a destructive reset on records you need to preserve.

Handoff deadline: Nov 17, 2026. Plan B: Nov 18, 2026.
