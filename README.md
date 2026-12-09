# ScolarWeb

Student, course-module, and grade management app built with Jakarta Servlet/JSP, JDBC, and Hibernate 6.

## Requirements

- JDK 21
- Maven 3.9+
- MySQL 8 (the supplied script uses MySQL 8 syntax)
- Tomcat 10.1+

## Database setup

Run [`sql/scolarweb.sql`](sql/scolarweb.sql) in MySQL. The script creates the `scolarweb` schema, tables, sample users, filières, modules, students, and grades. It also creates the `scolar_app` database user used by the app.

The default Hibernate settings are in [`src/main/resources/hibernate.cfg.xml`](src/main/resources/hibernate.cfg.xml). The JDBC settings are in [`src/main/resources/db.properties`](src/main/resources/db.properties). Update the connection URL and credentials in the relevant file if your local MySQL setup differs.

Seeded logins:

| Login | Password | Role |
| --- | --- | --- |
| `admin` | `admin123` | ADMIN |
| `kone` | `prof123` | ENSEIGNANT |
| `diallo` | `prof123` | ENSEIGNANT |

## Select the persistence layer

The active implementation is selected by the `dao.impl` context parameter in [`src/main/webapp/WEB-INF/web.xml`](src/main/webapp/WEB-INF/web.xml):

- `hibernate` uses the annotated entities and `dao.hibernate` implementations. Hibernate starts once per application, checks the existing schema with `hbm2ddl.auto=validate`, and closes on shutdown.
- `jdbc` uses the `dao.jdbc` implementations and `db.properties`.

Change only the context parameter value to switch modes. Servlets and JSPs use the DAO interfaces from `DAOFactory`.

## Build and deploy

```sh
mvn clean package
```

Deploy `target/scolarweb.war` to Tomcat 10.1, start Tomcat, and open the app at `/scolarweb`. Hibernate mode requires MySQL to be running and the schema to exist before Tomcat starts.

## Part B implementation

The five Hibernate DAOs implement the same interfaces as the JDBC layer. Grade updates use a single transaction. Associations are lazy by default; DAO queries fetch the associations used by a page before closing the Hibernate session. The dashboard also has a Hibernate DAO so the optional F8 page works in either mode.

See [`RAPPORT_PARTIE_B.md`](RAPPORT_PARTIE_B.md) for the Part B question answers and the lazy-loading/N+1 experiment procedure. The SQL observations in that report still need to be recorded on a machine with the database running.
