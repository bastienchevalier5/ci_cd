## TP 7

# Le workflow minimal

| Run     | Heure | Durée | Lien du run |
| ------- | ----- | ----- | ----------- |
| prévu   | 14:16      | 20s      | —           |
| 1er run | 14:17      | 29s      | https://github.com/bastienchevalier5/ci_cd/actions/runs/48068340920/attempts/1            |
| 2e run  | 14:20      |     22s  | https://github.com/bastienchevalier5/ci_cd/actions/runs/48068340920            |

Premier run :

```bash
Cache saved with the key: setup-java-Linux-x64-maven-d487742443d557c93d7fb93a80484cbf4450c57ce808688bc68ea41629cddc6f
```

Deuxième run :

```bash
Cache hit occurred on the primary key setup-java-Linux-x64-maven-d487742443d557c93d7fb93a80484cbf4450c57ce808688bc68ea41629cddc6f, not saving cache.
```

# La matrice

Messagge d'erreur :

```bash
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.15.0:compile (default-compile) on project demo-cicd: Fatal error compiling: error: release version 25 not supported
```

Quand le réglage vaut 25, la branche `build(25)` compile encore.

# L'artifact

Appel de `curl http://localhost:8080/version` après avoir lancé `java -jar` :

```json
{
  "version":"0.1.0-SNAPSHOT"
}
```

Après avoir mis un dossier qui existe pas :

```bash
Warning: No files were found with the provided path: envoi/demo-cicd-*.jar. No artifacts will be uploaded.
```

Le job reste vert et il n'y a pas d'artifacts dans le run.

## TP8

# Lire les tests existants

Premier Test :

- Préparé : La chaîne de caractères "1.4.2" représentant une version valide
- Exécuté : L'appel à la méthode statique `Version.parse("1.4.2")` pour obtenir l'objet version.
- Verifié : Les trois assertions `assertEquals` contrôlant que les accesseurs `major()`, `minor()` et `patch()` retournent respectivement 1, 4 et 2

Deuxième Test :

- Préparé : L'instanciation de la version initiale 1.4.2 via `Version.parse("1.4.2")`
- Exécuté : L'appel à `.nextMinor()` sur cette instance pour calculer la version mineure suivante (next)
- Vérifié : L'assertion `assertEquals("1.5.0", next.toString())` confirmant que le numéro mineur est incrémenté et que le patch est remis à 0

Troisième Test :

- Préparé : La création des deux instances à comparer : `Version.parse("1.10.0")` et `Version.parse("1.9.0")`
- Exécuté : L'appel à `.compareTo()` entre ces deux objets
- Vérifié : L'assertion `assertTrue(... > 0)` validant que 1.10.0 est considéré strictement supérieur à 1.9.0

Quatrième Test :

- Préparé : La chaîne malformée "1.4"
- Exécuté : L'exécution différée de `Version.parse("1.4")` encapsulée dans la lambda `() -> Version.parse("1.4")`
- Vérifié : L'assertion `assertThrows(IllegalArgumentException.class, ...)` vérifiant que l'exécution lève bien une `IllegalArgumentException`

| Moment  | Tests | Couverture `Version` | Couverture `App` |
| ------- | ----- | -------------------- | ---------------- |
| étape 2 | 35%      | 58%                     | 0%                 |
| étape 6 | 40%      | 66%                     | 0%                 |
| étape 8 | 49%      | 88%                     | 0%                 |

# Le seuil de couverture

Vu qu'on est à 66% de couverture, le build ne passera pas.

```bash
[ERROR] Failed to execute goal org.jacoco:jacoco-maven-plugin:0.8.15:check (check) on project demo-cicd: Coverage checks have not been met. See log for details
```

# L'analyse statique, bloquante

Erreur lors de la Pull Request :

```bash
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0:check (validate-style) on project demo-cicd: Failed during checkstyle execution: Failed during checkstyle configuration: unable to parse configuration stream - Element type "violationSeverity" must be declared.
```

Lien de la run :

https://github.com/bastienchevalier5/ci_cd/actions/runs/48092363420/job/147569128600?pr=1

# TP9

# L'image, en local

| Mesure                                        | Valeur |
| --------------------------------------------- | ------ |
| taille de `demo-cicd:local` (étape 3)         | 109MB       |
| taille de `maven:3.9-eclipse-temurin-25`      | 181MB       |
| contexte avant `.dockerignore` (étape 5)      | 2B       |
| contexte après `.dockerignore`                | 613B       |
| premier build en CI (étape 7)                 | 2min       |
| second build en CI                            | 37s       |
| visibilité du paquet à sa création (étape 12) | Public       |

Modification d'une ligne dans App.java (sous src/) :

Les couches WORKDIR /app, COPY pom.xml . et RUN mvn -B dependency:go-offline restent CACHED (le pom.xml n'a pas bougé, les dépendances Maven ne sont pas re-téléchargées).

Première instruction non cachée : `COPY src ./src` (étape [build 5/6]), suivie de RUN mvn -B clean package -DskipTests ([build 6/6]) puis du COPY --from=build de l'étage final.

```bash
 => [build 1/6] FROM docker.io/library/maven:3.9-eclipse-temurin-25@sha256:93b8a14ea2f412782e4e842651273b4d903e35cc496284f178fb  0.0s
 => => resolve docker.io/library/maven:3.9-eclipse-temurin-25@sha256:93b8a14ea2f412782e4e842651273b4d903e35cc496284f178fbbe2d67  0.0s
 => [internal] load build context                                                                                                0.0s
 => => transferring context: 3.23kB                                                                                              0.0s
 => [stage-1 1/3] FROM docker.io/library/eclipse-temurin:25-jre-noble@sha256:22979b66470fe2b26bfe2716793388ddcc131cc6965772f1d0  0.0s
 => => resolve docker.io/library/eclipse-temurin:25-jre-noble@sha256:22979b66470fe2b26bfe2716793388ddcc131cc6965772f1d0383c8154  0.0s
 => CACHED [build 2/6] WORKDIR /app                                                                                              0.0s
 => CACHED [build 3/6] COPY pom.xml .                                                                                            0.0s
 => CACHED [build 4/6] RUN mvn -B dependency:go-offline                                                                          0.0s
 => [build 5/6] COPY src ./src                                                                                                   0.0s
 => [build 6/6] RUN mvn -B clean package -DskipTests                                                                             5.2s
```

Modification dans pom.xml :

Seul WORKDIR /app reste CACHED.

Première instruction non cachée : `COPY pom.xml .` (étape `[build 3/6])`, ce qui invalide en cascade `RUN mvn -B dependency:go-offline` (`[build 4/6]`), `COPY src ./src` (`[build 5/6]`), `RUN mvn -B clean package -DskipTests` (`[build 6/6]`) et la copie finale.

```bash
 => [build 1/6] FROM docker.io/library/maven:3.9-eclipse-temurin-25@sha256:93b8a14ea2f412782e4e842651273b4d903e35cc496284f178fb  0.0s
 => => resolve docker.io/library/maven:3.9-eclipse-temurin-25@sha256:93b8a14ea2f412782e4e842651273b4d903e35cc496284f178fbbe2d67  0.0s
 => [internal] load build context                                                                                                0.0s
 => => transferring context: 7.54kB                                                                                              0.0s
 => CACHED [build 2/6] WORKDIR /app                                                                                              0.0s
 => [build 3/6] COPY pom.xml .                                                                                                   0.1s
 => [build 4/6] RUN mvn -B dependency:go-offline                                                                                53.2s
 => [build 5/6] COPY src ./src                                                                                                   0.2s
 => [build 6/6] RUN mvn -B clean package -DskipTests                                                                             6.4s
```

# Vérifier avant de publier

Logs de l'erreur du test Smoke :

```bash
curl: (22) The requested URL returned error: 503
Error: /health KO
Error: Process completed with exit code 1.
```

# Publier sur GHCR

## Publication sur GHCR (onglet Packages)

- **Tag présent :** `main` (accompagné de 2 manifestes sans tag `sha256:fb9275...` et `sha256:48a900...` générés par l'index OCI et l'attestation de build).
- **Tag qui désignera une autre image après la prochaine fusion sur `main` :** `main`, c'est un tag mutable qui sera automatiquement réaffecté au digest de la nouvelle image construite lors du prochain `push` sur `main` (l'ancienne image deviendra alors une version sans tag, identifiable uniquement par son empreinte `sha256:...`).


## TP10

# Le scan qui trouve

`git ls-remote --tags https://github.com/aquasecurity/trivy-action 'v0.36.0*'` :

```bash
a9c7b0f06e461e9d4b4d1711f154ee024b8d7ab8        refs/tags/v0.36.0
ed142fd0673e97e23eac54620cfb913e5ce36c25        refs/tags/v0.36.0^{}
```

La première ligne (`refs/tags/v0.36.0`) désigne l'objet tag annoté créé par Git, et non un commit..

La seconde ligne (`refs/tags/v0.36.0^{}`) désigne le commit réel vers lequel pointe ce tag annoté (le suffixe `^{}` correspond au déréférencement du tag en Git).

CVE la plus grave :

| Librairie | Vulnérabilité | Severité | Statut | Version installée | Version fix | Titre |
-----------|---------------|----------|--------|-------------------|-------------|-
| org.apache.logging.log4j:log4j-core (app.jar) | CVE-2021-44228 | CRITICAL | fixed | 2.14.1 | 2.15.0, 2.3.1, 2.12.2 | log4j-core: Remote code execution in Log4j 2.x when logs

Trivy annonce 6 vulnérabilités (4 HIGH, 2 CRITICAL), réparties sur deux cibles :

- Image OS (ubuntu 24.04) : Total: 3 (HIGH: 3, CRITICAL: 0)
- Application (Java (jar)) : Total: 3 (HIGH: 1, CRITICAL: 2)

# Corriger ce qui est à vous

Oui, le scan repassera en vert car on a corriger la version de log4j.

Après avoir mis la CVE affichée plus haut dans un .trivyignore, elle n'apparaît plus dans le rapport.

# Le SBOM

Ligne `purl` de `log4j` dans `bom.json` :

```json
"purl" : "pkg:maven/org.apache.logging.log4j/log4j-core@2.26.1?type=jar"
```

Il y a 2 composants :

- `log4j-core`
- `log4j-api`

Dans le `pom.xml`, la dépendance JUnit est déclarée avec `<scope>test</scope>`. 

Elle n'est donc pas incluse dans le JAR livrable et `cyclonedx-maven-plugin` l'écarte par défaut  pour ne lister que les bibliothèques effectivement livrées.


## TP11

# La release PR

| PR fusionnée | Version attendue (heure) | Version proposée |
| ------------ | ------------------------ | ---------------- |
| `fix: …`     | `0.1.1` (12h15)                         | `0.1.1`                 |
| `feat: …`    | `0.2.0` (12h20)                         | `0.2.0`                 |
| `feat!: …`   | `1.0.0`(12h30)                         | `1.0.0`                 |


# Publier, et le mur du `GITHUB_TOKEN`

Dans la release PR, il y a 0 checks et si on la ferme et la réouvre nous-mêmes on passe à 3 checks :

- `build (21)` issu de `ci.yml`
- `build (25)` issu de `ci.yml`
- `Build Docker image` issu de `image.yml`

Après avoir fusionner en squash :

- Nom du tag : `v1.0.0`
- Premières lignes de `CHANGELOG.md` :

```markdown
# Changelog

## [1.0.0](https://github.com/bastienchevalier5/ci_cd/compare/v0.1.0...v1.0.0) (2026-12-10)


### ⚠ BREAKING CHANGES

* breaking api change ([#22](https://github.com/bastienchevalier5/ci_cd/issues/22))
```

- Exécution de `image.yml` sur le tag `v1.0.0` : Non, `image.yml` ne s'est pas lancé sur le tag `v1.0.0`
- Jeton ayant poussé le tag : `GITHUB_TOKEN`, utilisé par le job release (release-please), ce qui empêche la création du tag de déclencher un autre workflow GitHub Actions.

## TP12

# L'environnement protégé

