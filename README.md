<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/imjusthaya/campusconnect-final">
    <img src="images/logo.png" alt="Logo" width="80" height="80">
  </a>

  <h3 align="center">CampusConnect</h3>

  <p align="center">
    A Java Swing desktop application for student service requests and a priority queue.
    <br />
    <a href="https://github.com/imjusthaya/campusconnect-final"><strong>Explore the docs »</strong></a>
    <br />
  </p>
</div>



<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#testing">Testing</a></li>
    <li><a href="#project-structure">Project Structure</a></li>
    <li><a href="#troubleshooting">Troubleshooting</a></li>
    <li><a href="#roadmap">Roadmap</a></li>
    <li><a href="#contact">Contact</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>



<!-- ABOUT THE PROJECT -->
## About The Project

[![CampusConnect Screen Shot][product-screenshot]](https://github.com/imjusthaya/campusconnect-final/blob/main/images/logo.png)

CampusConnect lets school service staff record student service requests (enrollment, document, payment and advising), see an estimated number of working days for each, and work through the pending requests by priority. It keeps its data in a MariaDB database, so records stay after the program is closed.

Main features:
* Submit a request for a student with a category, a priority from 1 to 5 and a description
* A working-day estimate for each request, based on its category and priority (priority 5 saves one day, never below 1 day)
* Search, filter and sort requests, and change a request's status
* Process Next, which takes the pending request with the highest priority (earliest entered if tied)
* A dashboard and summary with counts by category and status and the average estimate

| | |
| --- | --- |
| Version | 1.2.3 |
| Course and section | Java Programming, TN23 – BSCSSE |
| Team | Obosa, Novero, Robinos, Saligumba |
| Date | November 24, 2026 |


<p align="right">(<a href="#readme-top">back to top</a>)</p>



### Built With

* [![Java][Java.com]][Java-url]
* [![Swing][Swing.com]][Swing-url]
* [![NetBeans][NetBeans.com]][NetBeans-url]
* [![MariaDB][MariaDB.com]][MariaDB-url]
* [![XAMPP][XAMPP.com]][XAMPP-url]
* [![Git][Git.com]][Git-url]

The database driver is mariadb-java-client 3.5.11 (JDBC). The project is built with Apache NetBeans 31 (Ant) and JDK 26.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- GETTING STARTED -->
## Getting Started

These steps set the project up on a new Windows laptop. Allow about an hour the first time.

### Prerequisites

* JDK 26 to build and run
* Apache NetBeans 31 to open and build the project
* XAMPP v3.3.0 with MariaDB 10.4, which provides MySQL and phpMyAdmin
* GitHub Desktop, only to download the project (a ZIP download also works)
* mariadb-java-client 3.5.11

### Installation

1. Start the database. Open the XAMPP Control Panel and press Start beside Apache and beside MySQL. Both names turn green.
2. Clone the repo, or download the ZIP from GitHub and unzip it
   ```sh
   git clone https://github.com/imjusthaya/campusconnect-final
   ```
3. In NetBeans choose File, then Open Project, and select the `app` folder inside the project. It should open without red error marks.
4. Create the database user. Open `http://localhost/phpmyadmin`, click the SQL tab, paste this with a password of your own, and press Go
   ```sql
   CREATE USER IF NOT EXISTS 'bbcc_app'@'localhost' IDENTIFIED BY 'YOUR_OWN_PASSWORD';
   GRANT SELECT, INSERT, UPDATE, DELETE ON bookbridge_db.* TO 'bbcc_app'@'localhost';
   GRANT SELECT, INSERT, UPDATE, DELETE ON campusconnect_db.* TO 'bbcc_app'@'localhost';
   FLUSH PRIVILEGES;
   ```
5. In the `app` folder, next to `nbproject` and `src`, create a text file named exactly `db.properties`. This file is private and is never uploaded to Git.
   ```properties
   db.host=localhost
   db.port=3306
   db.user=bbcc_app
   db.password=YOUR_OWN_PASSWORD
   db.name=campusconnect_db
   ```
6. Create the tables and the sample data. In phpMyAdmin open the Import tab with no database selected, choose `schema.sql` and press Import. Then click `campusconnect_db` on the left, open Import again, choose `seed_data.sql` and press Import. Run the sample data once, on empty tables.
7. Check the connection. In NetBeans right-click `DbCheck` in Source Packages and choose Run File. The Output window must end with `DbCheck: PASS`.
8. Right-click the project and choose Clean and Build, then Run. The window title shows the database name. If it says TEMPORARY memory, the database was not reached and nothing will be saved.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- USAGE EXAMPLES -->
## Usage

| Screen | What you can do | Example |
| --- | --- | --- |
| Dashboard | See totals and the most urgent request | Open it first to see how many requests are waiting |
| Requests | Search, sort, change status, Process Next, delete | Search CC-0035, filter by Document, sort Priority high first |
| New Request | Submit a request for a student with category, priority and description | ID 202501, Carrie Woods, Enrollment, priority 3: saved with an estimate of 3 days |
| Summary | See totals by category and status | Five requests give Enrollment 2, Document 1, Payment 1, Advising 1 and an average estimate of 2.20 days |

Request rules: categories are Enrollment, Document, Payment and Advising. Priority is a whole number from 1 (lowest) to 5 (highest). Each request is estimated in working days from its category and priority; priority 5 saves one day when the base is more than 1, and the estimate is never below 1 day. A request moves from Pending to In Progress to Completed [confirm these status names with the course sheet]. Process Next takes the pending request with the highest priority, and the earliest entered if two are tied.

Sample data: after `seed_data.sql` is imported, CampusConnect has 12 students and 20 requests. All names are made up. Do not press the "Load sample data" button in the app on a database that already has records; it will refuse.

Number boxes: if you type 0, 6 or text such as "abc" in the Priority box, a warning appears and nothing is saved.

Light and dark mode: click Settings (the gear at the bottom of the sidebar) and choose Light mode or Dark mode. The program reopens in the chosen mode.

Help: the Help menu in the top bar has a User guide with step-by-step help for each screen, and Rules in effect, which lists the estimates and status rules.

If the database stops: the program shows a message telling you to start MySQL in XAMPP, and nothing is changed. After MySQL is started again, repeat the action; no restart is needed.

_For the version history, see [CHANGELOG.md](CHANGELOG.md)_

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- TESTING -->
## Testing

Right-click a test class in Source Packages, choose Run File, and read the Output window.

| Test class | What it checks | Needs the database? | Result on [date] |
| --- | --- | --- | --- |
| ServiceTestRunner | Business rules on in-memory data | No | [N passed, N failed] (30 recorded earlier) |
| TSA2TestRunner | The TSA2 behaviors, still working after the redesign | No | [N passed, N failed] (7 recorded earlier) |
| DbTestRunner | The same rules against the real database, using temporary records that are removed afterwards | Yes | [N passed, N failed] (11 recorded earlier) |

The 15 documented tests (CC-T01 to CC-T15) are in `CC_Final_Test_Report`, and each points to its screenshot by evidence number. `CC_Traceability_Matrix` links every requirement to its code and tests.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- PROJECT STRUCTURE -->
## Project Structure

The program has four layers. Screens never contain SQL; only the repository layer talks to the database.

```text
app/
  src/campusconnect/
    ui/           screens, theme, icons
    service/      business rules and transactions (RequestService)
    repository/   storage: interface, in-memory version, JDBC version, DbConfig
    model/        data classes
    exception/    error types with readable messages
    tests/        ServiceTestRunner, TSA2TestRunner, DbTestRunner
  src/tools/DbCheck.java    connection check
  db.properties             your private settings (not in Git)
database/
  schema.sql                creates the database and tables
  seed_data.sql             optional sample data
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- TROUBLESHOOTING -->
## Troubleshooting

| What you see | Why | What to do |
| --- | --- | --- |
| The settings file db.properties was not found | The file is missing or in the wrong folder | Create it in the `app` folder, next to `nbproject` and `src` |
| db.properties must contain db.user and db.name, or No database selected | `db.name` or `db.user` is empty | Fill in every line of `db.properties` and run again |
| The database cannot be reached | MySQL is stopped | Start MySQL in the XAMPP Control Panel until it is green, then repeat the action |
| The database refused the login | Wrong user or password | Check `db.user` and `db.password`; they must match the user you created in phpMyAdmin |
| The database does not exist yet, or A table is missing | `schema.sql` was not imported | Import `schema.sql` in phpMyAdmin, then `seed_data.sql` |
| Window title says TEMPORARY memory | The database could not be reached when the program started | Fix the cause above and restart the program; data entered in this mode is lost |
| Duplicate entry when importing `seed_data.sql` | The sample data is already there | Import `schema.sql` again to empty the tables, then `seed_data.sql` |
| The footer or other text does not change after editing | NetBeans kept an old compiled copy | Right-click the project and choose Clean and Build |

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- ROADMAP -->
## Roadmap

- [x] Layered redesign (ui, service, repository, model, exception)
- [x] MariaDB storage through JDBC, with restart survival and recovery when the database stops
- [x] Light and dark mode
- [x] Sample data (`seed_data.sql`)
- [x] Input check on the Priority box
- [x] Settings in the sidebar, a clearer Rules in effect window and a user guide

<p align="right">(<a href="#readme-top">back to top</a>)</p>




<!-- CONTACT -->
## Contact

Justine Obosa | jlobosa@fit.edu.ph

Project Link: [https://github.com/imjusthaya/CC_REPO_NAME](https://github.com/imjusthaya/campusconnect-final)

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- ACKNOWLEDGMENTS -->
## Acknowledgments

* Dr. Angelo Arguson, for the project brief and guidance
* Amitie, for the first version of the SQL schema scripts
* [Best-README-Template](https://github.com/othneildrew/Best-README-Template) by othneildrew, for the README layout
* [Img Shields](https://shields.io)

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- MARKDOWN LINKS & IMAGES -->
[contributors-shield]: https://img.shields.io/github/contributors/github_username/repo_name.svg?style=for-the-badge
[contributors-url]: https://github.com/github_username/repo_name/graphs/contributors
[forks-shield]: https://img.shields.io/github/forks/github_username/repo_name.svg?style=for-the-badge
[forks-url]: https://github.com/github_username/repo_name/network/members
[stars-shield]: https://img.shields.io/github/stars/github_username/repo_name.svg?style=for-the-badge
[stars-url]: https://github.com/github_username/repo_name/stargazers
[issues-shield]: https://img.shields.io/github/issues/github_username/repo_name.svg?style=for-the-badge
[issues-url]: https://github.com/github_username/repo_name/issues
[license-shield]: https://img.shields.io/github/license/github_username/repo_name.svg?style=for-the-badge
[license-url]: https://github.com/github_username/repo_name/blob/main/LICENSE.txt
[product-screenshot]: images/screenshot.png
[Java.com]: https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white
[Java-url]: https://www.java.com
[Swing.com]: https://img.shields.io/badge/Swing-4A4A55?style=for-the-badge&logo=openjdk&logoColor=white
[Swing-url]: https://docs.oracle.com/javase/tutorial/uiswing/
[NetBeans.com]: https://img.shields.io/badge/NetBeans-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white
[NetBeans-url]: https://netbeans.apache.org
[MariaDB.com]: https://img.shields.io/badge/MariaDB-003545?style=for-the-badge&logo=mariadb&logoColor=white
[MariaDB-url]: https://mariadb.org
[XAMPP.com]: https://img.shields.io/badge/XAMPP-FB7A24?style=for-the-badge&logo=xampp&logoColor=white
[XAMPP-url]: https://www.apachefriends.org
[Git.com]: https://img.shields.io/badge/Git-F05032?style=for-the-badge&logo=git&logoColor=white
[Git-url]: https://git-scm.com
