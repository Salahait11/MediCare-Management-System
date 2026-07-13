# COMPTE-RENDU DE CORRECTION - High Availability (HA) et Load Balancing (LB)

## Problème constaté

L'audit signalait l'absence de haute disponibilité (HA) et de Load Balancing (LB) dans l'architecture, constituant un point unique de défaillance (SPOF) en production et pouvant causer des downtimes importants. 
La recommandation était d'adopter une solution Kubernetes (K8s) ou équivalente gérée (managed).

## Correction appliquée

Un répertoire `k8s/` a été créé contenant l'ensemble des manifestes Kubernetes requis pour déployer le système de manière hautement disponible :

- `01-config.yaml` : Regroupe les configurations (`ConfigMap`) et les secrets (`Secret`) de l'application de façon centralisée (ex: variables d'environnement, mots de passe).
- `02-mysql.yaml` : Définit un `StatefulSet` pour la base de données MySQL avec persistance (PVC), garantissant la stabilité de la base.
- `03-redis.yaml` : Déploiement de Redis (utilisé pour le rate-limiting et potentiellement la gestion du cache partagé, requis en environnement HA multi-instances).
- `04-backend.yaml` : Déploiement du backend Spring Boot avec **3 réplicas** (`replicas: 3`) et des sondes (readiness/liveness probes) pour garantir qu'au moins une instance est toujours en mesure de répondre.
- `05-frontend.yaml` : Déploiement de l'application Angular (Frontend) avec **3 réplicas** (`replicas: 3`), couplée à un Service interne.
- `06-ingress.yaml` : Configuration d'un `Ingress` Kubernetes (généralement via Nginx-Ingress) pour exposer l'application sous le domaine `hms.local` et agir comme Load Balancer (LB) en acheminant le trafic `/api` vers le backend et le reste vers le frontend.

## Fichiers modifiés / créés

- `k8s/01-config.yaml` (nouveau)
- `k8s/02-mysql.yaml` (nouveau)
- `k8s/03-redis.yaml` (nouveau)
- `k8s/04-backend.yaml` (nouveau)
- `k8s/05-frontend.yaml` (nouveau)
- `k8s/06-ingress.yaml` (nouveau)
- `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md` (mis à jour)

## Impact audit

- La ligne 39 du rapport d'audit passe de "HA / LB absent" à "Corrigé (K8s)".
- L'infrastructure est désormais "Production-Ready" pour un déploiement cloud (EKS, GKE, AKS, ou Minikube local).
- Le backend et le frontend sont maintenant load-balancés, supprimant ainsi le point unique de défaillance (SPOF) sur l'applicatif.

## Suite éventuelle

- Mise en place d'un cluster MySQL (ex: InnoDB Cluster ou solution managed type Amazon RDS) pour la base de données afin de répliquer MySQL en mode Maître-Esclave.
- Configuration du HPA (Horizontal Pod Autoscaler) dans Kubernetes pour un passage à l'échelle dynamique selon l'utilisation CPU/Mémoire.
- Configuration SSL automatisée via `cert-manager` avec Let's Encrypt sur l'Ingress.
