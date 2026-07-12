# Compte rendu — Correctif P1 : CORS localhost patterns → origins stricts

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | CORS localhost patterns — Moyenne / P1 |
| **Statut** | **Corrigé** |

---

## 1. Problème

`SecurityConfig` autorisait **en plus** des patterns larges :

```text
http://localhost:*
http://127.0.0.1:*
http://[::1]:*
```

→ en production (si le profil `prod` n’était pas strict), n’importe quel port local pouvait appeler l’API avec credentials.

---

## 2. Solution

### Propriétés

| Propriété | Dev | Prod |
|-----------|-----|------|
| `cors.allowed-origins` | liste exacte localhost | `https://votre-domaine.ma` |
| `cors.allow-localhost-patterns` | `true` | **`false`** |

```properties
# application-prod.properties
cors.allow-localhost-patterns=false
```

```yaml
# docker-compose.prod.yml
CORS_ALLOW_LOCALHOST_PATTERNS: "false"
CORS_ALLOWED_ORIGINS: ${CORS_ALLOWED_ORIGINS:?...}  # exact HTTPS origin
```

### Code

- `CorsProperties` — configuration typée
- `CorsConfigFactory` — construction + validations :
  - refuse `*` et wildcards dans la liste d’origins
  - exige `http://` ou `https://`
  - patterns localhost **uniquement** si flag dev
- Headers CORS restreints (plus de `Allowed-Headers: *`)

### Same-origin Docker prod

Avec Nginx qui sert SPA + proxy `/api` **same-origin**, le navigateur n’envoie souvent **pas** de CORS cross-origin. La liste stricte protège surtout les appels directs à l’API (port 8080 / autre front).

---

## 3. Tests

```bash
mvn "-Dtest=CorsConfigFactoryTest" test
```

| Cas | Résultat |
|-----|----------|
| Origin exacte prod | OK |
| localhost en mode strict | **refusé** |
| pattern localhost en dev | OK |
| `*` | **IllegalStateException** |

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Patterns `localhost:*` en prod | Oui (risque) | **Désactivés** |
| Origins prod | Implicites | **Explicites HTTPS** |
| Item #21 | Ouvert | **Corrigé** |
| Sécurité | 8,3 | **8,4 / 10** |
| Global | 88 | **88 / 100** (inchangé arrondi) |

---

## 5. Phrase soutenance (20 s)

> « Le CORS autorisait tous les ports localhost. En production nous n’acceptons plus que les origins exactes HTTPS configurées, sans patterns localhost. »

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
