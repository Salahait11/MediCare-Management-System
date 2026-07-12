# Compte rendu — Correctif P2 : Monitoring absent → Prometheus / Grafana

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Monitoring absent — Moyenne / P2 (MTTR élevé) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- Aucune métrique applicative exposée
- Health Docker uniquement via `/api/health` minimal
- Pas de dashboards → diagnostic lent (MTTR élevé)
- Pas d’alerte / historique de charge

---

## 2. Solution

### Backend (Spring Boot 3)

| Composant | Rôle |
|-----------|------|
| `spring-boot-starter-actuator` | Endpoints ops |
| `micrometer-registry-prometheus` | Format Prometheus |
| `ObservabilityConfig` | tags `service=hms-backend` + `@Timed` |

**Endpoints :**

| Path | Accès |
|------|--------|
| `/actuator/prometheus` | public (scrape réseau Docker) |
| `/actuator/health` | public (probes) |
| `/actuator/info` | public |
| autres `/actuator/**` | **ADMIN** JWT |

**Config :**

```properties
management.endpoints.web.exposure.include=health,info,prometheus,metrics
management.prometheus.metrics.export.enabled=true
```

**Sécurité :** Prometheus scrape `backend:8080` **en interne** — **non** exposé via Nginx public.

### Stack Docker

```bash
docker compose --profile monitoring up -d
```

| Service | URL locale | Image |
|---------|------------|--------|
| Prometheus | http://localhost:9090 | `prom/prometheus:v2.54.1` |
| Grafana | http://localhost:3000 | `grafana/grafana:11.2.0` |

**Identifiants Grafana (dev) :** `admin` / `atlas-admin-change-me` (changer via `GRAFANA_ADMIN_PASSWORD`).

### Provisioning Grafana

- Datasource Prometheus auto
- Dashboard **« HMS Backend — Spring Boot »** :
  - UP / CPU / heap
  - HTTP rate par status
  - Latence p95 par URI
  - Mémoire JVM
  - Pool HikariCP

### Production

`docker-compose.prod.yml` :

- monitoring **toujours actif**
- ports Grafana / Prometheus **bind `127.0.0.1` uniquement** (pas d’accès Internet public)
- mot de passe Grafana **obligatoire**

---

## 3. Vérifications

```bash
# Métriques backend
curl -s http://localhost:8080/actuator/prometheus | head

# Targets Prometheus
# UI → Status → Targets → hms-backend UP

# Grafana
# Login → Dashboards → Clinique Atlas Santé → HMS Backend
```

Tests :

```bash
mvn "-Dtest=ObservabilityConfigFilesTest" test
```

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Métriques | Non | **Prometheus** |
| Dashboards | Non | **Grafana provisionné** |
| MTTR | Élevé | **Réduit** (visibilité HTTP/JVM/DB pool) |
| Item #19 | Ouvert | **Corrigé** |
| DevOps | 8,0 | **8,5 / 10** |
| Global | 85 | **86 / 100** |

---

## 5. Phrase soutenance (20 s)

> « Il n’y avait pas de monitoring. Nous exposons les métriques Spring Boot via Actuator/Prometheus, et Grafana affiche CPU, mémoire, latence HTTP et le pool de connexions — scrapé uniquement sur le réseau Docker. »

---

## 6. Suite

- Alertmanager (5xx rate, disk, down)
- MySQL exporter + node_exporter
- Traces (OpenTelemetry / Tempo)
- Auth SSO Grafana en prod

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
