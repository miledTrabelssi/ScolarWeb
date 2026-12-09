# Rapport – Partie B (Hibernate)

## B.8 – Chargement paresseux et problème N+1

### Expérience 1 : association LAZY après fermeture de la session

Dans `EtudiantDAOHibernate.rechercher`, retirer temporairement `join fetch e.filiere`, redéployer, puis ouvrir la liste des étudiants. La JSP lit `e.filiere.code` après que la session du DAO est fermée. L'accès au proxy non initialisé doit provoquer une `LazyInitializationException`. La requête principale a bien renvoyé les étudiants ; l'exception survient ensuite lors de l'évaluation de la vue. Remettre ensuite `join fetch e.filiere`.

**Observation locale :** à relever en exécutant cette expérience ; elle n'a pas pu être exécutée dans l'environnement de préparation, car aucun serveur MySQL ne répond sur `localhost:3306`.

### Expérience 2 : nombre de requêtes pour les filières

Garder une session ouverte, charger dix étudiants sans fetch join, puis lire `getFiliere().getLibelle()` pour chacun. On observe une requête pour les étudiants, puis une requête pour chaque filière distincte dont le proxy est initialisé. Le nombre est donc `1 + nombre de filières distinctes` dans cette session. Avec dix étudiants répartis sur deux filières, le résultat attendu est trois requêtes. Avec dix filières différentes, on obtient le cas classique `1 + N`, soit onze requêtes. Hibernate réutilise le même objet filière dans la session, donc deux étudiants de la même filière ne déclenchent pas chacun une nouvelle lecture.

Avec `join fetch e.filiere`, la liste des dix étudiants et leurs filières sont chargées dans une seule requête. Relever les requêtes réelles affichées par `hibernate.show_sql` après exécution.

**SQL observé :** à compléter depuis la console MySQL/Hibernate locale.

## Questions – Partie B

### 1. `SessionFactory` et `Session`

`SessionFactory` est un objet coûteux à créer : il lit la configuration, construit les métadonnées et vérifie les mappings. Il est thread-safe et partagé par l'application. Une `Session` représente une unité de travail courte ; elle n'est pas thread-safe, est ouverte pour une opération, puis fermée. `HibernateUtil` conserve une seule `SessionFactory`, et chaque DAO ouvre/ferme sa propre session.

### 2. `persist` et `merge`

`persist` rend une nouvelle entité persistante dans la session et programme son insertion. `merge` copie l'état d'une entité détachée dans une instance gérée et renvoie cette instance gérée ; l'objet fourni reste détaché. Les DAO utilisent `persist` pour les créations. Pour les mises à jour, ils chargent l'entité gérée puis copient les champs validés, ce qui évite de fusionner accidentellement des associations ou collections détachées.

### 3. `hbm2ddl.auto`

- `validate` compare les mappings aux tables existantes et échoue si le schéma ne correspond pas ; il ne modifie pas le schéma.
- `update` tente de modifier le schéma pour l'adapter aux mappings. Il ne constitue pas une migration contrôlée et ne doit pas remplacer des scripts de migration.
- `create` recrée les tables au démarrage et peut détruire les données existantes. Il est dangereux sur une base qui contient des données utiles.

La configuration du projet utilise `validate`.

### 4. Lignes JDBC et Hibernate

La version JDBC de `EtudiantDAO` compte 222 lignes et la version Hibernate 141 lignes dans l'état actuel du dépôt. La version Hibernate retire la majorité du SQL manuel, le mapping `ResultSet` vers les objets et la gestion répétitive des connexions/statements. Les validations métier, filtres, tris, transactions et choix des opérations restent nécessaires. Le nombre de lignes dépend de la mise en forme du code.

### 5. Quand préférer JDBC

JDBC convient lorsqu'une opération exige un SQL très spécifique au moteur, un contrôle précis des requêtes ou un traitement massif optimisé par lots. Il peut aussi être préférable pour une requête de reporting complexe dont l'équivalent HQL devient moins lisible. Le choix se fait selon le besoin de contrôle, la portabilité et le coût de maintenance.
