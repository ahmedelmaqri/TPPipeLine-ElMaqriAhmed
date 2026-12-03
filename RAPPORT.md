# Rapport — TP Jenkins Pipeline

**Étudiant :** El Maqri Ahmed  
**Dépôt :** https://github.com/ahmedelmaqri/TPPipeLine-ElMaqriAhmed

## 1. Objectif

Automatiser le cycle de vie d'un projet Java avec un pipeline Jenkins écrit en code (`Jenkinsfile`) : récupération des sources, compilation, tests, création du livrable et exécution, le tout dans un conteneur Docker jetable qui sert d'agent.

## 2. Environnement

| Composant | Version / image |
|---|---|
| Jenkins | `myjenkins-blueocean:latest` (Jenkins 2.580, conteneur Docker) |
| Agent de build | `my-maven-git:latest` — OpenJDK 17, Maven 3.9.16, Git 2.43 |
| Plugins clés | Pipeline (`workflow-aggregator`), Git, Docker Pipeline (`docker-workflow`), JUnit |
| Hôte | Windows 11 + Docker Desktop |

## 3. Le projet Maven

Une classe `Calculator` (addition, soustraction, multiplication, division avec exception sur division par zéro) et une classe `App` qui affiche quelques calculs. Le `pom.xml` déclare JUnit 5 et configure `maven-jar-plugin` avec la classe principale, ce qui rend le jar exécutable par `java -jar`. Le nom du livrable (`maven-0.0.1-SNAPSHOT.jar`) reprend celui du pipeline fourni dans l'énoncé.

## 4. Le Jenkinsfile

Le pipeline de l'énoncé a été repris et découpé en étapes plus fines :

1. **Checkout** — vide le workspace puis clone le dépôt.
2. **Build** — `mvn clean compile`.
3. **Test** — `mvn test` ; les rapports Surefire sont publiés avec `junit`, ce qui affiche le nombre de tests dans Jenkins.
4. **Package** — `mvn package -DskipTests` ; le jar est archivé (`archiveArtifacts`) et téléchargeable depuis la page du build.
5. **Run** — `java -jar target/maven-0.0.1-SNAPSHOT.jar`.

Un bloc `post` affiche un message de succès ou d'échec. Le volume `-v $HOME/.m2:/root/.m2` garde le cache Maven entre deux builds : les dépendances ne sont téléchargées qu'une fois.

Le job Jenkins est de type *Pipeline script from SCM* : Jenkins lit le `Jenkinsfile` directement dans le dépôt GitHub (branche `main`).

## 5. Problèmes rencontrés et solutions

| Problème | Cause | Solution |
|---|---|---|
| `permission denied while trying to connect to the docker API at unix:///var/run/docker.sock` | Le socket Docker était bien monté dans le conteneur Jenkins, mais l'utilisateur `jenkins` n'avait pas le droit de l'utiliser | `usermod -aG docker jenkins` et `chmod 666 /var/run/docker.sock` (en root dans le conteneur). Ce droit est à réappliquer après chaque redémarrage du conteneur |
| `agent { docker { … } }` non reconnu | Le plugin *Docker Pipeline* avait échoué à s'installer (fichier `.jpi.tmp` resté dans `plugins/`) | Installation avec `jenkins-plugin-cli --plugins docker-workflow docker-commons`, puis redémarrage de Jenkins |

## 6. Résultat

Les trois builds lancés (#1 à #3) se terminent en **SUCCESS** (environ 50 s chacun) : compilation sans erreur, 5 tests sur 5 réussis, jar archivé, et l'exécution affiche :

```
=== TP Jenkins Pipeline - El Maqri Ahmed ===
12 + 30 = 42
50 - 8  = 42
6 x 7   = 42
84 / 2  = 42.0
Application exécutée avec succès.
```

Les captures sont dans le [README](README.md#captures-dexécution).

## 7. Conclusion

Le pipeline décrit en code rend le build reproductible et versionné avec le projet. L'agent Docker évite d'installer Maven et le JDK sur Jenkins lui-même : chaque build part d'un conteneur propre, supprimé à la fin. Les difficultés venaient de la configuration de Jenkins (droits sur le socket Docker, plugin manquant), pas du projet.
