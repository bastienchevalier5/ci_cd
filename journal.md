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

# Le badge

