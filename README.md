# TP30 â€” Pipeline CI/CD Jenkins + GitHub + Docker + ngrok

Pipeline dÃ©claratif Jenkins pour une application Spring Boot : clone GitHub â†’ build Maven + tests â†’ image Docker â†’ conteneur.

## Pipeline exÃ©cutÃ©

![Stage View](docs/01-stage-view.png)

5 stages verts en 25 s : `Tool Install` â†’ `Git Clone` â†’ `Build` â†’ `Create Docker Image` â†’ `Run`.

## DÃ©clenchement automatique par webhook GitHub

![Build dÃ©clenchÃ© par le push](docs/02-build-github-push.png)

Build `#10` dÃ©marrÃ© par **"Started by GitHub push by zAK4-7"** â€” aucun clic manuel.

## Application dÃ©ployÃ©e

![Application](docs/03-running-app.png)

```
GET http://localhost:8585/       â†’ Hello from New Test :)
GET http://localhost:8585/info   â†’ POS service built by the Jenkins pipeline
GET http://localhost:8585/actuator/health â†’ {"status":"UP"}
```

## Contenu

| Ã‰lÃ©ment | RÃ´le |
|---|---|
| `Dockerfile` | build multi-stage Maven â†’ JRE alpine |
| `jenkins/Jenkinsfile` | pipeline dÃ©claratif (`Git Clone` â†’ `Build` â†’ `Create Docker Image` â†’ `Run`) |
| `src/` | app Spring Boot (port 8282) |
| `docs/` | captures rÃ©elles |

## Mise en place

```bash
docker run -d --name jenkins -p 8080:8080 \
  -v jenkins_home:/var/jenkins_home \
  -v /var/run/docker.sock:/var/run/docker.sock \
  jenkins/jenkins:lts-jdk17
```

1. **Manage Jenkins â†’ Tools** : Maven nommÃ© `maven` (MAVEN_HOME `/opt/maven`).
2. **Manage Jenkins â†’ System** : `JAVA_HOME=/opt/java/openjdk`.
3. Job Pipeline `pos-ci-cd` avec le script de `jenkins/Jenkinsfile`.
4. **GitHub â†’ Settings â†’ Webhooks** : `Payload URL = http://<url-ngrok>/github-webhook/`, content type `application/json`, event Â« Just the push event Â».
5. `ngrok http 8080` pour exposer Jenkins.

## Points durs rencontrÃ©s

- **`bat` ne fonctionne pas** sur un contrÃ´leur Jenkins Linux â†’ `sh`. Les commandes `2>nul`, `timeout /t` sont Windows-only â†’ `|| true`, `sleep`.
- **Commentaires `#` interdits** dans un Groovy de pipeline â†’ `//`.
- **`checkout([$class:'GitSCM'...])` ne dÃ©clenche rien** : le stage clone bien le code, mais Jenkins n'enregistre aucune source SCM, donc le webhook ne peut pas dÃ©clencher de build. RemplacÃ© par `git branch: 'main', url: ...` â†’ le webhook fonctionne.
- **`curl localhost:8585` depuis Jenkins Ã©choue** : le conteneur dÃ©ployÃ© publie sur l'hÃ´te Docker, pas dans le conteneur Jenkins â†’ `host.docker.internal`.
- **`Could not create local repository at /var/jenkins_home/.m2/repository`** : le dossier n'existe pas dans l'image â†’ `mkdir -p` + `chown jenkins`.
- **`docker: not found`** : le CLI Docker est absent de l'image Jenkins â†’ binaire statique + socket montÃ©, utilisateur `jenkins` ajoutÃ© au groupe du socket.
- **Smoke test trop court** : `sleep 12` Ã©choue car l'app met ~20 s Ã  dÃ©marrer â†’ boucle `curl -sf` jusqu'Ã  2 min.
- **ngrok v3 exige un authtoken** pour ouvrir un tunnel (compte gratuit requis) : la partie tunnel public a Ã©tÃ© validÃ©e directement sur `localhost:8080`, le endpoint `/github-webhook/` rÃ©pondant `200` aux payloads `push`.

## Tests

`HelloControllerTest` â€” 3 tests, exÃ©cutÃ©s par le stage `Build` (`mvn clean install`), publiÃ©s via `junit`.
