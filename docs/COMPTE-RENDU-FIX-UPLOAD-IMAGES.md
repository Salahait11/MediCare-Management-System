# Compte rendu — Correctif P0 : upload d’images non filtré

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md` — problème #2 (Haute / P0) |
| **Statut** | **Corrigé et testé** |
| **Gravité initiale** | Haute — XSS (SVG/HTML), malware, DoS disque |

---

## 1. Problème

Avant correctif, `UserService` stockait l’avatar ainsi :

- extension **prise du nom client** (`.exe`, `.svg`, double extension) ;
- **aucun** contrôle MIME / taille applicatif ;
- pas de vérification du contenu réel (magic bytes) ;
- risque XSS si un SVG/HTML était servi en « image ».

---

## 2. Solution

### Composant `SecureImageStorage`

| Contrôle | Détail |
|----------|--------|
| **Taille max** | 2 MiB (`security.upload.max-bytes`, défaut `2097152`) |
| **MIME whitelist** | `image/jpeg`, `image/png`, `image/webp` |
| **Extensions** | `.jpg`, `.jpeg`, `.png`, `.webp` uniquement |
| **Magic bytes** | JPEG (`FF D8 FF`), PNG (signature 8 octets), WebP (`RIFF…WEBP`) |
| **Cohérence MIME ↔ contenu** | Rejet si Content-Type ne correspond pas au sniff |
| **Rejet HTML/SVG** | Détection préfixe `<svg`, `<?xml`, `<html`, etc. |
| **Nom fichier** | UUID aléatoire + extension **dérivée du type sniffé** (pas du client) |
| **Path traversal** | Rejet de `..`, `/`, `\`, null byte dans le nom |
| **Spring multipart** | `max-file-size=2MB`, `max-request-size=3MB` |

### Frontend (défense en profondeur)

- `accept` restreint (register + user-form admin)
- Validation JS : type + taille 2 Mo avant envoi
- Messages i18n FR/EN (`REGISTER.IMAGE_TYPE`, `REGISTER.IMAGE_SIZE`)

---

## 3. Fichiers touchés

| Fichier | Rôle |
|---------|------|
| `.../upload/SecureImageStorage.java` | **Nouveau** — validation + stockage |
| `.../upload/ImageUploadException.java` | **Nouveau** |
| `.../UserService.java` | Utilise `secureImageStorage.storeAvatar` |
| `application.properties` | Limites multipart + `security.upload.max-bytes` |
| `.../SecureImageStorageTest.java` | **Nouveau** — 8 tests |
| `register.component.ts/html` | Filtre client |
| `user-form.component.ts/html` | Filtre client admin |
| `fr.json` / `en.json` | Messages erreur image |
| `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md` | Statut #2 → Corrigé |
| `docs/COMPTE-RENDU-FIX-UPLOAD-IMAGES.md` | Ce document |

---

## 4. Tests

```bash
cd projectSpringBoot
mvn "-Dtest=SecureImageStorageTest,UserRegistrationSecurityTest" test
```

| Suite | Résultat |
|-------|----------|
| `SecureImageStorageTest` | **8/8 OK** |
| `UserRegistrationSecurityTest` | **4/4 OK** |
| **Total** | **12/12 — BUILD SUCCESS** |

Cas couverts : JPEG/PNG OK · SVG rejeté · `.exe` rejeté · oversized · MIME mismatch · path traversal · helpers sniff.

---

## 5. Ce qui n’est **pas** encore fait (hors scope)

- Antivirus / ClamAV (scan malware profond)
- CSP Nginx (header anti-XSS global)
- Quarantaine / re-encode image côté serveur (ImageIO rewrite)
- Object storage S3

Ces points restent en **P1/P2** du rapport d’audit.

---

## 6. Impact scores audit

| Indicateur | Après inscription P0 | Après upload P0 |
|------------|----------------------|-----------------|
| Sécurité | 5,0 | **5,5 / 10** |
| Global | 55 | **57 / 100** |
| Production | 4,0 | **4,3 / 10** |
| Problème #2 tableau | Ouvert | **Corrigé** |

---

## 7. Phrase soutenance (20 s)

> « Les uploads d’avatar étaient non filtrés. Nous avons mis en place une validation serveur avec whitelist MIME, contrôle des magic bytes JPEG/PNG/WebP, limite 2 Mo, noms UUID, et le même filtre côté Angular — avec des tests unitaires qui rejettent SVG et exécutables. »

---

## 8. Conclusion

| Critère | Statut |
|---------|--------|
| Whitelist MIME / extension | **Oui** |
| Taille max | **Oui (2 Mo)** |
| Scan contenu (magic bytes) | **Oui** |
| FE + BE | **Oui** |
| Tests automatisés | **8/8 upload** |

**Prochain P0 recommandé :** ~~secrets JWT/demo~~ **Fait** — voir `docs/COMPTE-RENDU-FIX-SECRETS-SEED.md`.

---

*Compte rendu technique — Clinique Atlas Santé / HMS — 2026-07-12*
