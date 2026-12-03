# TPPipeLine-ElMaqriAhmed

TP **Jenkins Pipeline** : un projet Java/Maven compilé, testé, packagé et exécuté par un pipeline Jenkins déclaratif dont l'agent est un conteneur Docker (`my-maven-git:latest`).

## Contenu du dépôt

| Élément | Rôle |
|---|---|
| [`Jenkinsfile`](Jenkinsfile) | Pipeline déclaratif : Checkout → Build → Test → Package → Run |
| [`maven/`](maven) | Projet Maven (Java 17, JUnit 5) |
| [`maven/src/main/java/ma/tp/pipeline/Calculator.java`](maven/src/main/java/ma/tp/pipeline/Calculator.java) | Classe métier (opérations arithmétiques) |
| [`maven/src/main/java/ma/tp/pipeline/App.java`](maven/src/main/java/ma/tp/pipeline/App.java) | Point d'entrée lancé par `java -jar` |
| [`maven/src/test/java/ma/tp/pipeline/CalculatorTest.java`](maven/src/test/java/ma/tp/pipeline/CalculatorTest.java) | 5 tests unitaires JUnit 5 |
| [`RAPPORT.md`](RAPPORT.md) | Rapport du TP |
| [`captures/`](captures) | Captures d'exécution du pipeline |

## Le pipeline

```groovy
agent { docker { image 'my-maven-git:latest'; args '-v $HOME/.m2:/root/.m2' } }
```

| Étape | Commande | Résultat attendu |
|---|---|---|
| Checkout | `git clone …/TPPipeLine-ElMaqriAhmed.git projet` | Sources récupérées |
| Build | `mvn -B clean compile` | Compilation sans erreur |
| Test | `mvn -B test` + publication JUnit | 5 tests, 0 échec |
| Package | `mvn -B package -DskipTests` + archivage | `maven-0.0.1-SNAPSHOT.jar` |
| Run | `java -jar target/maven-0.0.1-SNAPSHOT.jar` | Affichage des calculs |

## Lancer le projet sans Jenkins

```bash
cd maven
mvn clean package
java -jar target/maven-0.0.1-SNAPSHOT.jar
```

## Captures d'exécution

### 1. Page du job : dernier build réussi, jar archivé, 5 tests réussis à chaque build
![Page du job](captures/01-job.jpg)

### 2. Étapes du pipeline (build #3) : toutes au vert, exécutées dans l'agent Docker
![Étapes du pipeline](captures/02-etapes-pipeline.jpg)

### 3. Résultats JUnit : 5 tests sur 5 réussis
![Tests JUnit](captures/03-tests-junit.jpg)

### 4. Console : étape Run (`java -jar`)
![Console - Run](captures/04-console-run.jpg)

### 5. Console : arrêt du conteneur agent et `Finished: SUCCESS`
![Console - SUCCESS](captures/05-console-success.jpg)
