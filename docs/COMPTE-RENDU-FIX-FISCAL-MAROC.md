# Compte rendu — Correctif P2 : Facturation légale Maroc (module fiscal)

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Facturation légale Maroc — Haute (business) / P2 |
| **Statut** | **Corrigé** (socle comptable PFE — pas e-facture DGI) |

---

## 1. Problème

- Factures = entité `Bill` basique (total `int`, pas de n° légal)
- Pas de **ICE / IF / RC**, pas de **HT/TVA/TTC**, pas de **séquence continue**
- Invendable à un cabinet comptable marocain
- Montants MAD non structurés fiscalement

---

## 2. Solution (module fiscal)

### Flyway `V5__fiscal_morocco.sql`

| Table / colonnes | Rôle |
|------------------|------|
| `clinic_fiscal_profile` | Émetteur : raison sociale, ICE (15), IF, RC, adresse, TVA défaut, bas de page légal |
| `invoice_sequences` | Compteur atomique par année + préfixe (`FAC-2026-000001`) |
| `bills.*` | `invoice_number`, `invoice_type`, HT/TVA/TTC, ICE client, snapshot vendeur |

Seed démo : **Clinique Atlas Santé SARL** (ICE de démonstration à remplacer).

### Moteur métier

| Classe | Rôle |
|--------|------|
| `MoroccanVatCalculator` | Taux 0/7/10/14/20 %, split HT↔TTC |
| `InvoiceNumberGenerator` | `FAC-YYYY-######` avec lock pessimiste |
| `FiscalInvoiceService` | Profil, finalize, avoirs |

### API `/api/fiscal`

| Méthode | Path | Accès |
|---------|------|--------|
| GET | `/profile` | Admin/Pharma/Réception/Médecin |
| PUT | `/profile` | **ADMIN** |
| GET | `/checklist` | Checklist conformité |
| POST | `/bills/{id}/finalize` | Numéro + TVA |
| POST | `/bills/{id}/credit-note` | Facture d’avoir |

### Création de facture

`BillService.createBill` finalise **par défaut** :

1. Calcul HT / TVA / TTC (MAD entiers)
2. Attribution `FAC-YYYY-######`
3. Snapshot émetteur (ICE, IF, RC…) immuable sur la facture
4. Statut `ISSUED`

Option : `"finalizeFiscal": false` pour brouillon.

### Avoirs

```http
POST /api/fiscal/bills/{id}/credit-note
{ "reason": "Annulation prestation" }
```

→ document `CREDIT_NOTE` préfixe `AVO-YYYY-######`, lié à la facture d’origine.

### Unité monétaire

- Devise : **MAD**
- Unité : **dirhams entiers** (pas de centimes) — documenté API + checklist
- Compatible FE existant (`totalAmount` = TTC)

---

## 3. Hors périmètre (honnête)

- Télétransmission **e-facture** DGI
- Signature électronique qualifiée
- Livre de recette / liasse fiscale complète

→ Socle **vendable en pilote** avec export comptable manuel ; pas encore ERP fiscal certifié.

---

## 4. Tests

```bash
mvn "-Dtest=MoroccanVatCalculatorTest,InvoiceNumberGeneratorTest,FlywayMigrationFilesTest" test
```

---

## 5. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| N° facture légal | Non | **Séquentiel FAC-YYYY-** |
| ICE/IF émetteur | Non | **Profil fiscal** |
| HT/TVA/TTC | Non | **Oui (taux MA)** |
| Avoirs | Non | **CREDIT_NOTE** |
| Item #36 | Ouvert | **Corrigé (socle)** |
| Business | 6,0 | **7,0 / 10** |
| Global | 87 | **88 / 100** |

---

## 6. Phrase soutenance (20 s)

> « Les factures n’étaient pas conformes au cadre marocain. Nous avons un module fiscal avec profil ICE/IF, numérotation séquentielle FAC-année-numéro, détail HT/TVA/TTC aux taux marocains, et factures d’avoir — en précisant que la télétransmission DGI reste hors périmètre PFE. »

---

## 7. Suite

- Lignes de facture (libellé, qté, PU HT) séparées
- PDF facture avec mentions légales Atlas
- Export FEC / Excel pour expert-comptable
- Intégration e-invoicing DGI (phase produit)

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
