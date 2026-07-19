# MediCare — Présentation PFE

Présentation PowerPoint pour la soutenance du Projet de Fin d'Études **MediCare – Système de Gestion Hospitalière**.

## Structure

```
Presentation-PFE/
├── presentation.py          # Script Python de génération
├── presentation.pptx        # Fichier généré (16 slides)
├── assets/                  # Graphiques générés par matplotlib
│   ├── architecture.png     # Diagramme d'architecture
│   ├── tests_bar.png        # Graphique de répartition des tests
│   ├── perf_chart.png       # Graphique de performance API
│   ├── kpi_donut.png        # Donut objectifs fonctionnels
│   ├── kpi_donut_tech.png   # Donut objectifs techniques
│   └── timeline.png         # Planning projet
└── README.md
```

## Prérequis

```bash
pip install python-pptx matplotlib
```

## Génération

```bash
cd Presentation-PFE
python3 presentation.py
```

Le fichier `presentation.pptx` sera généré dans le répertoire courant.

## Contenu des slides

| Slide | Titre | Contenu |
|-------|-------|---------|
| 1 | Page de titre | MediCare, étudiants, encadrant, université |
| 2 | Plan | 7 sections de la présentation |
| 3 | Contexte | Situation Maroc, clinique, problèmes observés |
| 4 | Problématique | Question centrale + 4 sous-problématiques |
| 5 | Objectifs | 9 fonctionnels + 4 techniques |
| 6 | Analyse | Comparaison OpenMRS, Bahmni, OpenEMR, MediCare |
| 7 | Architecture | Schéma complet (Angular, Spring, MySQL, Docker) |
| 8 | Architecture technique | 6 couches avec descriptions |
| 9 | Base de données | 10 entités principales |
| 10 | Fonctionnalités | 7 modules avec cartes |
| 11 | Sécurité | JWT, MFA, RBAC, Rate Limiting, Cookies |
| 12 | Captures | 4 screenshots avec descriptions |
| 13 | Tests | 123 tests, benchmarks, performance |
| 14 | Résultats | KPI, objectifs atteints |
| 15 | Difficultés | 5 défis + enseignements |
| 16 | Conclusion | Résumé, perspectives, merci |

## Design

- **Palette** : Teal (#0D5C63), Bleu (#1E40AF), Vert (#065F46)
- **Police** : Calibri
- **Dimensions** : 13.333" × 7.5" (widescreen 16:9)
- **Animations** : Aucune
- **Footer** : Numéro de slide + titre du projet

## Personnalisation

Modifier les constantes en haut de `presentation.py` pour adapter :

```python
TEAL_DARK   = RGBColor(0x0D, 0x5C, 0x63)  # Couleur principale
BLUE_DARK   = RGBColor(0x1E, 0x40, 0xAF)  # Couleur secondaire
```
