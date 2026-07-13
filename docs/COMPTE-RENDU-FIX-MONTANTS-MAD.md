# Compte rendu — Correctif P1 : montants MAD documentés (dirhams entiers)

|                |                                                          |
| -------------- | -------------------------------------------------------- |
| **Date**       | 2026-07-13                                               |
| **Projet**     | Clinique Atlas Santé — HMS                               |
| **Réf. audit** | Montants int non documentés — Moyenne / P1 (facturation) |
| **Statut**     | **Corrigé**                                              |

---

## 1. Problème

- Les montants de facture n’étaient pas explicitement documentés dans l’audit
- Ambiguïté entre stockage technique, affichage UI et devise métier
- Risque de confusion entre centimes et dirhams entiers dans la lecture du modèle

---

## 2. Solution

### Modèle monétaire actuel

| Élément        | Détail                                    |
| -------------- | ----------------------------------------- |
| Entité         | `Bill`                                    |
| Champ montant  | `totalAmount` (`int`)                     |
| Devise         | `currency` = `MAD`                        |
| Représentation | **dirhams entiers**                       |
| Affichage      | `MAD` / `DH` côté UI selon les composants |

### Comportement métier

- Le service de facturation travaille sur un montant MAD entier
- Le dashboard additionne les montants via `SUM(totalAmount)`
- Le flux fiscal réutilise la même devise `MAD`
- La documentation précise désormais l’unité pour éviter toute ambiguïté

### Code concerné

- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Bill.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/BillService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/fiscal/FiscalInvoiceService.java`
- `angularProject/src/app/Component/pharmacist/medicine-bill/*`

---

## 3. Vérification

Vérification documentaire et cohérence code :

- `Bill.totalAmount` reste un `int`
- `currency` est fixé à `MAD`
- les composants Angular affichent le montant avec le symbole MAD/DH
- l’audit reflète désormais cette unité sans parler de centimes

---

## 4. Impact audit

| Indicateur          | Avant     | Après               |
| ------------------- | --------- | ------------------- |
| Montants documentés | Non       | **Oui**             |
| Unité clarifiée     | Non       | **Dirhams entiers** |
| Devise              | Implicite | **MAD**             |
| Item #25            | Ouvert    | **Corrigé**         |
| Clarté métier       | 6,5       | **7,5 / 10**        |
| Global              | 88        | **89 / 100**        |

---

## 5. Phrase soutenance (20 s)

> « Les montants de facturation sont maintenant explicitement documentés : le système travaille en dirhams entiers avec devise MAD, ce qui évite l’ambiguïté entre stockage technique et affichage métier. »

---

## 6. Suite

- Si une évolution vers les centimes est nécessaire, la migration devra être traitée comme un changement de modèle monétaire
- Ajouter un glossaire “montants / devise / unité” dans le README métier
- Aligner la facture PDF si un export comptable plus formel est ajouté

---

_Compte rendu — Clinique Atlas Santé / HMS — 2026-07-13_
