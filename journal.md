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

# La règle qui refuse la fusion

