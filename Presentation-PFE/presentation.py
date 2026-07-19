#!/usr/bin/env python3
"""
MediCare — PFE Defense Presentation Generator v2
17 slides · 60% visuals · 40% text · professional medical theme
"""

import os, io, math
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch
import numpy as np

# ============================================================
# THEME
# ============================================================
TEAL      = RGBColor(0x0D, 0x5C, 0x63)
TEAL_MED  = RGBColor(0x14, 0x8F, 0x99)
TEAL_LT   = RGBColor(0xE0, 0xF7, 0xFA)
BLUE      = RGBColor(0x1E, 0x40, 0xAF)
GREEN     = RGBColor(0x06, 0x5F, 0x46)
PURPLE    = RGBColor(0x7C, 0x3A, 0xED)
ORANGE    = RGBColor(0xF5, 0x9E, 0x0B)
RED       = RGBColor(0xDC, 0x26, 0x26)
WHITE     = RGBColor(0xFF, 0xFF, 0xFF)
NEAR_W    = RGBColor(0xF8, 0xFA, 0xFC)
LGRAY     = RGBColor(0xE2, 0xE8, 0xF0)
MGRAY     = RGBColor(0x94, 0xA3, 0xB8)
DGRAY     = RGBColor(0x33, 0x3D, 0x47)
BLACK     = RGBColor(0x1E, 0x29, 0x3B)

SW = Inches(13.333)
SH = Inches(7.5)
ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'assets')
os.makedirs(ASSETS, exist_ok=True)

prs = Presentation()
prs.slide_width = SW
prs.slide_height = SH
TOTAL_SLIDES = 17

# ============================================================
# HELPERS
# ============================================================
def shp(slide, st, l, t, w, h, fc=None, lc=None, lw=None):
    s = slide.shapes.add_shape(st, l, t, w, h)
    s.shadow.inherit = False
    if fc: s.fill.solid(); s.fill.fore_color.rgb = fc
    else: s.fill.background()
    if lc: s.line.color.rgb = lc
    else: s.line.fill.background()
    return s

def tb(slide, l, t, w, h, txt, sz=18, clr=BLACK, b=False, al=PP_ALIGN.LEFT, fn="Calibri"):
    bx = slide.shapes.add_textbox(l, t, w, h)
    bx.text_frame.word_wrap = True
    p = bx.text_frame.paragraphs[0]
    p.text = txt; p.font.size = Pt(sz); p.font.color.rgb = clr
    p.font.bold = b; p.font.name = fn; p.alignment = al
    return bx

def card(slide, l, t, w, h, fc=WHITE, bc=LGRAY):
    s = shp(slide, MSO_SHAPE.ROUNDED_RECTANGLE, l, t, w, h, fc=fc, lc=bc, lw=1.5)
    s.adjustments[0] = 0.05
    return s

def icirc(slide, l, t, sz, clr, ch, isz=24):
    c = shp(slide, MSO_SHAPE.OVAL, l, t, sz, sz, fc=clr)
    c.text_frame.paragraphs[0].text = ch
    c.text_frame.paragraphs[0].font.size = Pt(isz)
    c.text_frame.paragraphs[0].font.color.rgb = WHITE
    c.text_frame.paragraphs[0].font.bold = True
    c.text_frame.paragraphs[0].alignment = PP_ALIGN.CENTER
    c.text_frame.paragraphs[0].font.name = "Segoe UI Emoji"
    return c

def footer(slide, n):
    shp(slide, MSO_SHAPE.RECTANGLE, Inches(0), Inches(7.15), SW, Inches(0.35), fc=TEAL)
    tb(slide, Inches(0.5), Inches(7.17), Inches(4), Inches(0.3),
       "MediCare — Soutenance PFE", sz=9, clr=WHITE)
    tb(slide, Inches(10.5), Inches(7.17), Inches(2.5), Inches(0.3),
       f"{n} / {TOTAL_SLIDES}", sz=9, clr=WHITE, al=PP_ALIGN.RIGHT)

def sec_hdr(slide, n, title, sub=""):
    shp(slide, MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), SW, SH, fc=TEAL)
    shp(slide, MSO_SHAPE.RECTANGLE, Inches(0.8), Inches(2.8), Inches(1.8), Inches(0.06), fc=WHITE)
    tb(slide, Inches(0.8), Inches(1.5), Inches(11), Inches(1.2),
       str(n), sz=72, clr=TEAL_MED, b=True, fn="Calibri Light")
    tb(slide, Inches(0.8), Inches(3.1), Inches(11), Inches(1.5),
       title, sz=40, clr=WHITE, b=True)
    if sub:
        tb(slide, Inches(0.8), Inches(4.6), Inches(10), Inches(1),
           sub, sz=18, clr=RGBColor(0xB0, 0xDF, 0xE8))
    footer(slide, n)

def bg(slide):
    shp(slide, MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), SW, SH, fc=NEAR_W)

def std_header(slide, title):
    bg(slide)
    tb(slide, Inches(0.8), Inches(0.4), Inches(11), Inches(0.7),
       title, sz=32, clr=TEAL, b=True)
    shp(slide, MSO_SHAPE.RECTANGLE, Inches(0.8), Inches(1.1), Inches(1.5), Inches(0.04), fc=TEAL_MED)

def savefig(fig, name):
    p = os.path.join(ASSETS, name)
    fig.savefig(p, dpi=200, bbox_inches='tight', transparent=True, facecolor='none')
    plt.close(fig)
    return p

# ============================================================
# MATPLOTLIB GENERATORS
# ============================================================

def gen_arch_flowchart():
    fig, ax = plt.subplots(figsize=(12, 5.5))
    ax.set_xlim(0, 12); ax.set_ylim(0, 5.5); ax.axis('off')

    boxes = [
        (5.0, 4.6, 2.0, 0.7, '#F8FAFC', '#0D5C63', 2.0, '\U0001F464  Utilisateur', 13),
        (5.0, 3.5, 2.0, 0.7, '#1E40AF', '#1E40AF', 0, 'Angular 18\nPrimeNG', 11),
        (5.0, 2.4, 2.0, 0.7, '#0D5C63', '#0D5C63', 0, 'REST API\nSpring Boot 3.3', 11),
        (5.0, 1.3, 2.0, 0.7, '#E07C24', '#E07C24', 0, 'MySQL 8.0\n24 tables', 11),
        (1.5, 2.4, 2.0, 0.7, '#065F46', '#065F46', 0, 'JWT + MFA\nRBAC 7 rôles', 11),
        (8.5, 2.4, 2.0, 0.7, '#7C3AED', '#7C3AED', 0, 'Docker Compose\n7 services', 11),
        (8.5, 1.3, 2.0, 0.7, '#DC262D', '#DC262D', 0, 'Redis 7.2\nRate Limiting', 11),
        (1.5, 1.3, 2.0, 0.7, '#2496ED', '#2496ED', 0, 'Prometheus\nGrafana', 11),
    ]

    for x, y, w, h, fc, ec, lw, txt, fs in boxes:
        rect = FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.08",
                              facecolor=fc, edgecolor=ec if lw == 0 else 'white',
                              linewidth=lw if lw > 0 else 1.5)
        ax.add_patch(rect)
        ax.text(x + w/2, y + h/2, txt, ha='center', va='center',
                fontsize=fs, color='white', fontweight='bold', fontfamily='sans-serif')

    arrows = [
        (6.0, 4.6, 6.0, 4.2, '#94A3B8'),
        (6.0, 3.5, 6.0, 3.1, '#94A3B8'),
        (6.0, 2.4, 6.0, 2.0, '#94A3B8'),
        (5.0, 2.75, 3.5, 2.75, '#065F46'),
        (7.0, 2.75, 8.5, 2.75, '#7C3AED'),
        (8.5, 2.4, 8.5, 2.0, '#DC262D'),
        (1.5, 2.4, 1.5, 2.0, '#2496ED'),
    ]

    for x1, y1, x2, y2, c in arrows:
        ax.annotate('', xy=(x2, y2), xytext=(x1, y1),
                    arrowprops=dict(arrowstyle='->', color=c, lw=1.8))

    ax.text(6.0, 0.6, 'Architecture MediCare — 4 couches + services transversaux',
            ha='center', va='center', fontsize=12, color='#64748B', fontstyle='italic')

    return savefig(fig, 'arch_flow.png')

def gen_usecase_diagram():
    fig, ax = plt.subplots(figsize=(8, 5))
    ax.set_xlim(0, 8); ax.set_ylim(0, 5.5); ax.axis('off')

    sys = FancyBboxPatch((1.5, 0.3), 5, 4.8, boxstyle="round,pad=0.1",
                         facecolor='#F8FAFC', edgecolor='#0D5C63', linewidth=2)
    ax.add_patch(sys)
    ax.text(4.0, 4.8, 'Système MediCare', ha='center', va='center',
            fontsize=13, fontweight='bold', color='#0D5C63')

    ucs = [
        (4.0, 4.2, "S'authentifier"),
        (4.0, 3.5, "Gérer patients"),
        (4.0, 2.8, "Prendre RDV"),
        (4.0, 2.1, "Créer prescription"),
        (4.0, 1.4, "Émettre facture"),
        (4.0, 0.7, "Tableau de bord"),
    ]

    for x, y, txt in ucs:
        ellipse = matplotlib.patches.Ellipse((x, y), 2.2, 0.45, facecolor='white',
                                             edgecolor='#0D5C63', linewidth=1.5)
        ax.add_patch(ellipse)
        ax.text(x, y, txt, ha='center', va='center', fontsize=9, color='#0D5C63')

    actors = [
        (0.3, 3.5, 'Admin', '#0D5C63'),
        (0.3, 2.1, 'Médecin', '#1E40AF'),
        (0.3, 0.7, 'Patient', '#065F46'),
        (7.7, 3.5, 'Pharmacien', '#7C3AED'),
        (7.7, 2.1, 'Infirmier', '#F59E0B'),
        (7.7, 0.7, 'Labo', '#DC262D'),
    ]

    for x, y, name, clr in actors:
        ax.plot(x, y + 0.3, 'o', color=clr, markersize=8)
        ax.plot([x, x], [y, y + 0.3], color=clr, linewidth=2)
        ax.plot([x - 0.15, x + 0.15], [y, y], color=clr, linewidth=2)
        ax.plot([x - 0.15, x + 0.15], [y + 0.6, y + 0.3], color=clr, linewidth=1.5)
        circle = plt.Circle((x, y + 0.75), 0.15, facecolor=clr, edgecolor='white')
        ax.add_patch(circle)
        ax.text(x, y - 0.25, name, ha='center', va='center', fontsize=8, color=clr, fontweight='bold')

    conns = [
        (0.5, 3.5, 2.9, 4.2), (0.5, 3.5, 2.9, 3.5), (0.5, 3.5, 2.9, 2.8),
        (0.5, 3.5, 2.9, 2.1), (0.5, 3.5, 2.9, 1.4), (0.5, 3.5, 2.9, 0.7),
        (0.5, 2.1, 2.9, 4.2), (0.5, 2.1, 2.9, 2.8), (0.5, 2.1, 2.9, 0.7),
        (0.5, 0.7, 2.9, 4.2), (0.5, 0.7, 2.9, 0.7),
        (7.5, 3.5, 5.1, 2.1), (7.5, 3.5, 5.1, 0.7),
        (7.5, 2.1, 5.1, 4.2), (7.5, 2.1, 5.1, 0.7),
        (7.5, 0.7, 5.1, 0.7),
    ]

    for x1, y1, x2, y2 in conns:
        ax.plot([x1, x2], [y1, y2], color='#94A3B8', linewidth=0.8, alpha=0.5)

    fig.tight_layout()
    return savefig(fig, 'usecase.png')

def gen_before_after():
    fig, ax = plt.subplots(figsize=(10, 4.5))
    ax.axis('off')

    headers = ['Fonction', 'Avant', 'Après MediCare']
    rows = [
        ['Rendez-vous', 'Registre papier', 'Assistant 4 étapes'],
        ['Dossier patient', 'Fiches dispersées', 'Centralisé numérique'],
        ['Prescription', 'Manuscrite, orale', 'PDF + vérif. 6 pts'],
        ['Facturation', 'Calcul manuel TVA', 'Automatique TVA 20%'],
        ['Laboratoire', 'Téléphone / papier', '10 analyses numériques'],
        ['KPI', 'Aucun', '7 dashboards temps réel'],
        ['Sécurité', 'Aucune', 'JWT + MFA + RBAC'],
    ]

    table = ax.table(cellText=rows, colLabels=headers, loc='center',
                     cellLoc='center', colWidths=[0.25, 0.3, 0.35])
    table.auto_set_font_size(False)
    table.set_fontsize(12)
    table.scale(1, 1.8)

    for (r, c), cell in table.get_celld().items():
        cell.set_edgecolor('#E2E8F0')
        if r == 0:
            cell.set_facecolor('#0D5C63')
            cell.set_text_props(color='white', fontweight='bold', fontsize=13)
        elif c == 1:
            cell.set_facecolor('#FEF2F2')
            cell.set_text_props(color='#DC2626', fontsize=11)
        elif c == 2:
            cell.set_facecolor('#ECFDF5')
            cell.set_text_props(color='#065F46', fontsize=11, fontweight='bold')
        else:
            cell.set_facecolor('white')
            cell.set_text_props(color='#1E293B', fontweight='bold', fontsize=11)

    return savefig(fig, 'before_after.png')

def gen_bar_tests():
    fig, ax = plt.subplots(figsize=(7, 3.5))
    mods = ['Auth', 'Sécurité', 'RDV', 'Facture', 'Patients', 'Enc.', 'Pharma', 'Dash', 'Prescr.', 'Labo']
    vals = [42, 27, 16, 12, 9, 8, 8, 7, 7, 6]
    bars = ax.barh(mods, vals, color='#0D5C63', height=0.6)
    ax.invert_yaxis()
    ax.set_title('123 tests — Répartition par module', fontsize=12, fontweight='bold', color='#1E293B', pad=10)
    ax.spines['top'].set_visible(False); ax.spines['right'].set_visible(False); ax.spines['left'].set_visible(False)
    ax.tick_params(axis='y', length=0, labelsize=10)
    for b, v in zip(bars, vals):
        ax.text(b.get_width() + 0.5, b.get_y() + b.get_height()/2, str(v),
                va='center', fontsize=10, fontweight='bold', color='#0D5C63')
    fig.tight_layout()
    return savefig(fig, 'bar_tests.png')

def gen_perf():
    fig, ax = plt.subplots(figsize=(7, 3.5))
    eps = ['login', 'patients', 'RDV', 'encounters', 'prescr.', 'medic.', 'invoices', 'dashboard']
    avg = [85, 120, 110, 130, 88, 65, 105, 180]
    p95 = [142, 198, 185, 210, 145, 110, 175, 295]
    x = np.arange(len(eps)); w = 0.35
    ax.bar(x - w/2, avg, w, label='Moyenne', color='#0D5C63')
    ax.bar(x + w/2, p95, w, label='P95', color='#148F99')
    ax.axhline(y=200, color='#DC2626', linestyle='--', linewidth=1, alpha=0.5)
    ax.set_xticks(x); ax.set_xticklabels(eps, rotation=45, ha='right', fontsize=8)
    ax.set_ylabel('ms', fontsize=10); ax.legend(fontsize=9, frameon=False)
    ax.set_title('Temps de réponse API', fontsize=12, fontweight='bold', color='#1E293B', pad=10)
    ax.spines['top'].set_visible(False); ax.spines['right'].set_visible(False)
    fig.tight_layout()
    return savefig(fig, 'perf.png')

def gen_kpi_donut(label, val, clr):
    fig, ax = plt.subplots(figsize=(3, 3))
    hex_c = f'#{int(clr[0]):02x}{int(clr[1]):02x}{int(clr[2]):02x}'
    ax.pie([1], colors=[hex_c], startangle=90, wedgeprops=dict(width=0.3, edgecolor='white'))
    ax.text(0, 0, val, ha='center', va='center', fontsize=26, fontweight='bold', color=hex_c)
    ax.set_title(label, fontsize=10, color='#333D47', pad=5)
    fig.tight_layout()
    return savefig(fig, f'kpi_{label[:4]}.png')

def gen_gauges():
    fig, axes = plt.subplots(1, 4, figsize=(10, 2.5))
    gauges = [
        ('API', 120, 200, '#0D5C63'),
        ('Lighthouse', 92, 100, '#1E40AF'),
        ('Tests', 123, 123, '#065F46'),
        ('Uptime', 99.95, 100, '#7C3AED'),
    ]
    for ax, (label, val, mx, clr) in zip(axes, gauges):
        theta = np.linspace(0, np.pi, 100)
        ax.plot(np.cos(theta), np.sin(theta), color='#E2E8F0', linewidth=8, solid_capstyle='round')
        fill_theta = np.linspace(0, np.pi * val / mx, 100)
        ax.plot(np.cos(fill_theta), np.sin(fill_theta), color=clr, linewidth=8, solid_capstyle='round')
        ax.text(0, 0.1, f'{val}', ha='center', va='center', fontsize=18, fontweight='bold', color=clr)
        ax.text(0, -0.3, label, ha='center', va='center', fontsize=9, color='#64748B')
        ax.set_xlim(-1.3, 1.3); ax.set_ylim(-0.5, 1.3); ax.axis('off')
    fig.tight_layout()
    return savefig(fig, 'gauges.png')

def gen_patient_journey():
    fig, ax = plt.subplots(figsize=(12, 2.5))
    ax.set_xlim(0, 12); ax.set_ylim(0, 3); ax.axis('off')

    steps = [
        (1.0, '\U0001F511', 'Connexion', '#0D5C63'),
        (3.0, '\U0001F464', 'Patient', '#1E40AF'),
        (5.0, '\U0001F4C5', 'RDV', '#065F46'),
        (7.0, '\U0001FA7A', 'Consultation', '#7C3AED'),
        (9.0, '\U0001F48A', 'Ordonnance', '#F59E0B'),
        (11.0, '\U0001F4B0', 'Facture', '#DC262D'),
    ]

    ax.plot([1.0, 11.0], [1.5, 1.5], color='#E2E8F0', linewidth=4, zorder=1)

    for x, icon, label, clr in steps:
        circle = plt.Circle((x, 1.5), 0.55, facecolor=clr, edgecolor='white', linewidth=2, zorder=2)
        ax.add_patch(circle)
        ax.text(x, 1.5, icon, ha='center', va='center', fontsize=16, zorder=3)
        ax.text(x, 2.3, label, ha='center', va='center', fontsize=10, fontweight='bold', color=clr)

    ax.annotate('', xy=(2.5, 1.5), xytext=(1.6, 1.5),
                arrowprops=dict(arrowstyle='->', color='#94A3B8', lw=1.5))
    ax.annotate('', xy=(4.5, 1.5), xytext=(3.6, 1.5),
                arrowprops=dict(arrowstyle='->', color='#94A3B8', lw=1.5))
    ax.annotate('', xy=(6.5, 1.5), xytext=(5.6, 1.5),
                arrowprops=dict(arrowstyle='->', color='#94A3B8', lw=1.5))
    ax.annotate('', xy=(8.5, 1.5), xytext=(7.6, 1.5),
                arrowprops=dict(arrowstyle='->', color='#94A3B8', lw=1.5))
    ax.annotate('', xy=(10.5, 1.5), xytext=(9.6, 1.5),
                arrowprops=dict(arrowstyle='->', color='#94A3B8', lw=1.5))

    fig.tight_layout()
    return savefig(fig, 'journey.png')

# ============================================================
# SLIDES
# ============================================================

def s01_title():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    shp(s, MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), SW, SH, fc=TEAL)
    shp(s, MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(0.15), SH, fc=TEAL_MED)
    shp(s, MSO_SHAPE.RECTANGLE, Inches(0), Inches(6.8), SW, Inches(0.08), fc=WHITE)
    tb(s, Inches(1.2), Inches(0.8), Inches(11), Inches(0.6),
       "UNIVERSITÉ HASSAN II DE CASABLANCA", sz=16, clr=RGBColor(0xB0, 0xDF, 0xE8))
    tb(s, Inches(1.2), Inches(1.3), Inches(11), Inches(0.5),
       "Faculté des Sciences Aïn Chock — Licence Professionnelle Full Stack & DevOps",
       sz=13, clr=RGBColor(0x88, 0xCC, 0xD4))
    tb(s, Inches(1.2), Inches(2.2), Inches(11), Inches(1.2),
       "MediCare", sz=60, clr=WHITE, b=True)
    tb(s, Inches(1.2), Inches(3.3), Inches(11), Inches(0.8),
       "Système de Gestion Hospitalière", sz=28, clr=RGBColor(0xB0, 0xDF, 0xE8))
    shp(s, MSO_SHAPE.RECTANGLE, Inches(1.2), Inches(4.2), Inches(2), Inches(0.04), fc=TEAL_MED)
    for i, t in enumerate(["Étudiants : AIT HAMMOU Salah & SABBANI Ahmed",
                           "Encadrant : Pr. Noureddine ABGHOUR",
                           "Clinique Atlas Santé — Casablanca",
                           "Année universitaire 2025 – 2026"]):
        tb(s, Inches(1.2), Inches(4.5 + i * 0.38), Inches(8), Inches(0.4), t, sz=16, clr=WHITE)
    icirc(s, Inches(10.5), Inches(2.5), Inches(1.8), TEAL_MED, "+", 48)

def s02_plan():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    sec_hdr(s, 2, "Plan de la présentation")
    items = [
        ("1", "Contexte", TEAL), ("2", "Problématique", BLUE),
        ("3", "Objectifs", GREEN), ("4", "Analyse", PURPLE),
        ("5", "Architecture", TEAL_MED), ("6", "Fonctionnalités", ORANGE),
        ("7", "Sécurité", RED), ("8", "Démonstration", BLUE),
        ("9", "Tests", GREEN), ("10", "Résultats", TEAL),
        ("11", "Difficultés", PURPLE), ("12", "Conclusion", ORANGE),
    ]
    for i, (num, label, clr) in enumerate(items):
        col = i % 4; row = i // 4
        x = Inches(1.5 + col * 2.8); y = Inches(1.5 + row * 1.7)
        card(s, x, y, Inches(2.5), Inches(1.3), fc=clr)
        tb(s, x + Inches(0.1), y + Inches(0.15), Inches(2.3), Inches(0.5),
           num, sz=28, clr=WHITE, b=True, al=PP_ALIGN.CENTER, fn="Calibri Light")
        tb(s, x + Inches(0.1), y + Inches(0.7), Inches(2.3), Inches(0.4),
           label, sz=16, clr=WHITE, al=PP_ALIGN.CENTER)

def s03_contexte():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Contexte et motivations")
    cards_data = [
        ("\U0001F3E5", "Maroc", "22 000 médecins\n37M habitants\nRatio 5,3/10 000", TEAL),
        ("\U0001F3EB", "Clinique", "Atlas Santé\nCasablanca\nProcessus manuels", BLUE),
        ("\u26A0\uFE0F", "Problèmes", "RDV papier\nDossiers dispersés\nFacturation manuelle", ORANGE),
        ("\U0001F4CA", "Besoin", "Aucun KPI\nPas de dashboards\nDécisions intuitives", GREEN),
    ]
    for i, (ico, title, desc, clr) in enumerate(cards_data):
        x = Inches(0.8 + i * 3.05); y = Inches(1.8)
        card(s, x, y, Inches(2.8), Inches(4.2), fc=WHITE, bc=clr)
        icirc(s, x + Inches(0.9), y + Inches(0.3), Inches(0.9), clr, ico, 22)
        tb(s, x + Inches(0.1), y + Inches(1.5), Inches(2.6), Inches(0.5),
           title, sz=16, clr=clr, b=True, al=PP_ALIGN.CENTER)
        tb(s, x + Inches(0.2), y + Inches(2.1), Inches(2.4), Inches(1.8),
           desc, sz=13, clr=DGRAY, al=PP_ALIGN.CENTER)
    footer(s, 3)

def s04_problematique():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Problématique")
    card(s, Inches(0.8), Inches(1.5), Inches(11.7), Inches(1.5), fc=TEAL)
    tb(s, Inches(1.2), Inches(1.7), Inches(11), Inches(1.2),
       "Comment concevoir un SIH intégré capable de digitaliser le parcours patient "
       "tout en garantissant sécurité, conformité fiscale et UX moderne ?",
       sz=18, clr=WHITE, al=PP_ALIGN.CENTER)
    subs = [
        ("\U0001F512", "Centraliser\nles données", TEAL),
        ("\U0001F4B0", "Automatiser\nla facturation", BLUE),
        ("\U0001F4CA", "Suivi temps\nréel", GREEN),
        ("\U0001F310", "Interface\nmultilingue", TEAL_MED),
    ]
    for i, (ico, txt, clr) in enumerate(subs):
        x = Inches(0.8 + i * 3.05); y = Inches(3.5)
        card(s, x, y, Inches(2.8), Inches(2.8), fc=WHITE, bc=clr)
        icirc(s, x + Inches(0.9), y + Inches(0.3), Inches(0.9), clr, ico, 20)
        tb(s, x + Inches(0.2), y + Inches(1.5), Inches(2.4), Inches(1.2),
           txt, sz=15, clr=DGRAY, al=PP_ALIGN.CENTER)
    footer(s, 4)

def s05_objectifs():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Objectifs du projet")
    shp(s, MSO_SHAPE.RECTANGLE, Inches(0.8), Inches(1.35), Inches(4), Inches(0.03), fc=GREEN)
    tb(s, Inches(0.8), Inches(1.45), Inches(4), Inches(0.4),
       "Objectifs fonctionnels", sz=14, clr=GREEN, b=True)
    funcs = [
        ("\U0001F464", "Patients", TEAL), ("\U0001F4C5", "RDV 4 étapes", BLUE),
        ("\U0001FA7A", "Consultation", GREEN), ("\U0001F48A", "Prescription", PURPLE),
        ("\U0001F9EA", "Laboratoire", TEAL_MED), ("\U0001F4B0", "Facturation", ORANGE),
        ("\U0001F4CA", "Dashboards", RED),
    ]
    for i, (ico, label, clr) in enumerate(funcs):
        x = Inches(0.5 + i * 1.8); y = Inches(1.9)
        card(s, x, y, Inches(1.6), Inches(2.3), fc=WHITE, bc=clr)
        icirc(s, x + Inches(0.35), y + Inches(0.35), Inches(0.9), clr, ico, 24)
        tb(s, x + Inches(0.05), y + Inches(1.5), Inches(1.5), Inches(0.6),
           label, sz=12, clr=clr, b=True, al=PP_ALIGN.CENTER)

    shp(s, MSO_SHAPE.RECTANGLE, Inches(0.8), Inches(4.5), Inches(4), Inches(0.03), fc=BLUE)
    tb(s, Inches(0.8), Inches(4.6), Inches(4), Inches(0.4),
       "Objectifs techniques", sz=14, clr=BLUE, b=True)
    techs = [
        ("\U0001F3D7\uFE0F", "Angular + Spring\nFull Stack", BLUE),
        ("\U0001F512", "JWT + MFA + RBAC\nSécurité renforcée", GREEN),
        ("\U0001F4E6", "Docker Compose\n7 services conteneurisés", TEAL),
        ("\U0001F310", "Responsive FR/EN\nMultilingue", PURPLE),
    ]
    for i, (ico, label, clr) in enumerate(techs):
        x = Inches(0.5 + i * 3.1); y = Inches(5.1)
        card(s, x, y, Inches(2.8), Inches(1.4), fc=WHITE, bc=clr)
        icirc(s, x + Inches(0.2), y + Inches(0.2), Inches(0.8), clr, ico, 18)
        tb(s, x + Inches(1.1), y + Inches(0.15), Inches(1.5), Inches(1.1),
           label, sz=11, clr=DGRAY, al=PP_ALIGN.LEFT)
    footer(s, 5)

def s06_analyse():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Analyse de l'existant")
    data = [
        ["Critère", "OpenMRS", "Bahmni", "OpenEMR", "MediCare"],
        ["Facturation MA", "\u274C", "\u274C", "\u274C", "\u2705"],
        ["MFA / TOTP", "\u26A0\uFE0F", "\u26A0\uFE0F", "\u274C", "\u2705"],
        ["Docker 1-cmd", "\u26A0\uFE0F", "\u274C", "\u26A0\uFE0F", "\u2705"],
        ["Dashboards", "\u26A0\uFE0F", "\u26A0\uFE0F", "\u2705", "\u2705"],
        ["Interface", "\u26A0\uFE0F", "\u26A0\uFE0F", "\u274C", "\u2705"],
    ]
    ts = s.shapes.add_table(6, 5, Inches(0.8), Inches(1.5), Inches(11.7), Inches(4.5))
    t = ts.table
    for c in range(5):
        t.columns[c].width = Inches(2.34)
    for r in range(6):
        for c in range(5):
            cell = t.cell(r, c)
            cell.text = data[r][c]
            cell.vertical_anchor = MSO_ANCHOR.MIDDLE
            for p in cell.text_frame.paragraphs:
                p.alignment = PP_ALIGN.CENTER
                p.font.size = Pt(14); p.font.name = "Calibri"
                if r == 0: p.font.bold = True; p.font.color.rgb = WHITE
                elif c == 4 and r > 0: p.font.bold = True; p.font.color.rgb = TEAL
                else: p.font.color.rgb = DGRAY
            if r == 0: cell.fill.solid(); cell.fill.fore_color.rgb = TEAL
            elif r % 2 == 0: cell.fill.solid(); cell.fill.fore_color.rgb = TEAL_LT
            else: cell.fill.solid(); cell.fill.fore_color.rgb = WHITE
    footer(s, 6)

def s07_architecture():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Architecture générale")

    layers = [
        ("Utilisateur", "Navigateur Web", TEAL, 0.6),
        ("Angular 18", "PrimeNG 18 · 10 modules lazy-loaded", BLUE, 1.4),
        ("REST API", "JSON · HTTPS · CORS", TEAL_MED, 2.2),
        ("Spring Boot 3.3", "Spring Security 6.x · JPA · Flyway", GREEN, 3.0),
        ("MySQL 8.0", "24 tables · ACID · InnoDB", ORANGE, 3.8),
        ("Docker Compose", "7 services · 1 commande", RGBColor(0x24, 0x96, 0xED), 4.6),
    ]

    cx = Inches(3.5)
    for title, desc, clr, yoff in layers:
        y = Inches(yoff + 0.8)
        shp(s, MSO_SHAPE.ROUNDED_RECTANGLE, cx, y, Inches(3.5), Inches(0.65), fc=clr)
        tb(s, cx + Inches(0.15), y + Inches(0.02), Inches(3.2), Inches(0.32),
           title, sz=13, clr=WHITE, b=True, al=PP_ALIGN.CENTER)
        tb(s, cx + Inches(0.15), y + Inches(0.33), Inches(3.2), Inches(0.28),
           desc, sz=9, clr=RGBColor(0xE0, 0xF7, 0xFA), al=PP_ALIGN.CENTER)
        if yoff < 4.0:
            shp(s, MSO_SHAPE.DOWN_ARROW, cx + Inches(1.6), y + Inches(0.6),
                Inches(0.3), Inches(0.22), fc=MGRAY)

    side_left = [
        ("\U0001F511 JWT", "Token HttpOnly\n15min + refresh", GREEN, 1.6),
        ("\U0001F6E1\uFE0F MFA", "TOTP optionnel\nGoogle Auth", BLUE, 3.0),
        ("\u26D3\uFE0F Rate Limit", "Redis · 5 req/15min", ORANGE, 4.4),
    ]
    for title, desc, clr, yoff in side_left:
        y = Inches(yoff + 0.8)
        card(s, Inches(0.5), y, Inches(2.6), Inches(1.1), fc=WHITE, bc=clr)
        tb(s, Inches(0.6), y + Inches(0.08), Inches(2.4), Inches(0.35),
           title, sz=12, clr=clr, b=True, al=PP_ALIGN.CENTER)
        tb(s, Inches(0.6), y + Inches(0.45), Inches(2.4), Inches(0.55),
           desc, sz=10, clr=DGRAY, al=PP_ALIGN.CENTER)

    side_right = [
        ("\U0001F4CA Prometheus", "Metrics · Alerting", RGBColor(0xE0, 0x7C, 0x24), 1.6),
        ("\U0001F4CA Grafana", "Dashboards temps réel", PURPLE, 3.0),
        ("\U0001F5C4\uFE0F Redis 7.2", "Cache · Sessions", RED, 4.4),
    ]
    for title, desc, clr, yoff in side_right:
        y = Inches(yoff + 0.8)
        card(s, Inches(10.2), y, Inches(2.6), Inches(1.1), fc=WHITE, bc=clr)
        tb(s, Inches(10.3), y + Inches(0.08), Inches(2.4), Inches(0.35),
           title, sz=12, clr=clr, b=True, al=PP_ALIGN.CENTER)
        tb(s, Inches(10.3), y + Inches(0.45), Inches(2.4), Inches(0.55),
           desc, sz=10, clr=DGRAY, al=PP_ALIGN.CENTER)

    footer(s, 7)

def s08_archi_tech():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Architecture technique")
    layers = [
        ("Presentation", "Angular 18 · PrimeNG 18", "10 modules lazy-loaded", BLUE),
        ("Sécurité", "JWT · MFA · RBAC", "Spring Security 6.x", GREEN),
        ("Business Logic", "Spring Boot 3.3", "24 entités JPA", TEAL),
        ("Persistence", "MySQL 8.0 · Flyway", "24 tables ACID", ORANGE),
        ("Infrastructure", "Docker · Prometheus", "Grafana · Backup", RGBColor(0x24, 0x96, 0xED)),
    ]
    for i, (title, tech, desc, clr) in enumerate(layers):
        y = Inches(1.4 + i * 1.1)
        shp(s, MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), y, Inches(2.2), Inches(0.9), fc=clr)
        tb(s, Inches(0.9), y + Inches(0.1), Inches(2), Inches(0.35),
           title, sz=14, clr=WHITE, b=True, al=PP_ALIGN.CENTER)
        tb(s, Inches(0.9), y + Inches(0.45), Inches(2), Inches(0.35),
           tech, sz=10, clr=RGBColor(0xE0, 0xF7, 0xFA), al=PP_ALIGN.CENTER)
        if i < 4:
            shp(s, MSO_SHAPE.DOWN_ARROW, Inches(1.7), y + Inches(0.85), Inches(0.25), Inches(0.25), fc=MGRAY)
        card(s, Inches(3.5), y, Inches(9), Inches(0.9), fc=WHITE, bc=clr)
        tb(s, Inches(3.7), y + Inches(0.1), Inches(8.5), Inches(0.35),
           tech, sz=14, clr=clr, b=True)
        tb(s, Inches(3.7), y + Inches(0.5), Inches(8.5), Inches(0.35),
           desc, sz=12, clr=MGRAY)
    footer(s, 8)

def s09_bdd():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Modèle de données — 24 tables")
    ents = [
        ("User", "Auth · 7 rôles", TEAL), ("Patient", "Dossier médical", BLUE),
        ("Doctor", "Spécialité", PURPLE), ("Appointment", "RDV · Statut", GREEN),
        ("Encounter", "Consultation", TEAL_MED), ("Prescription", "Ordonnance", ORANGE),
        ("Medicine", "Catalogue · Lots", RED), ("Report", "Résultat labo", RGBColor(0x24, 0x96, 0xED)),
        ("Invoice", "Facture TVA", RGBColor(0xE0, 0x7C, 0x24)), ("VitalSign", "7 paramètres", GREEN),
    ]
    for i, (name, desc, clr) in enumerate(ents):
        col = i % 5; row = i // 5
        x = Inches(0.8 + col * 2.45); y = Inches(1.5 + row * 2.8)
        card(s, x, y, Inches(2.2), Inches(2.3), fc=WHITE, bc=clr)
        shp(s, MSO_SHAPE.RECTANGLE, x, y, Inches(2.2), Inches(0.5), fc=clr)
        tb(s, x + Inches(0.1), y + Inches(0.05), Inches(2), Inches(0.4),
           name, sz=14, clr=WHITE, b=True, al=PP_ALIGN.CENTER)
        tb(s, x + Inches(0.1), y + Inches(0.7), Inches(2), Inches(1.4),
           desc, sz=12, clr=DGRAY, al=PP_ALIGN.CENTER)
    card(s, Inches(0.5), Inches(6.3), Inches(12.3), Inches(0.6), fc=TEAL_LT, bc=TEAL)
    tb(s, Inches(0.8), Inches(6.35), Inches(11.7), Inches(0.45),
       "Le modèle complet comporte 24 tables et plus de 40 relations — seules les entités principales sont présentées ici",
       sz=12, clr=TEAL, al=PP_ALIGN.CENTER)
    footer(s, 9)

def s10_fonctionnalites():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Fonctionnalités principales")
    feats = [
        ("\U0001F464", "Patients", "CRUD · CIN\nRecherche", TEAL),
        ("\U0001F4C5", "RDV", "4 étapes\nTemps réel", BLUE),
        ("\U0001FA7A", "Consultation", "Encounters\nChronologie", GREEN),
        ("\U0001F48A", "Prescription", "PDF · 6 pts\nVérification", PURPLE),
        ("\U0001F9EA", "Laboratoire", "10 analyses\nValidation", TEAL_MED),
        ("\U0001F4B0", "Facturation", "TVA 20%\nConforme MA", ORANGE),
        ("\U0001F4CA", "Dashboard", "7 vues\nKPI réels", RGBColor(0x24, 0x96, 0xED)),
    ]
    for i, (ico, title, desc, clr) in enumerate(feats):
        col = i % 4; row = i // 4
        x = Inches(0.8 + col * 3.05); y = Inches(1.5 + row * 2.8)
        card(s, x, y, Inches(2.8), Inches(2.3), fc=WHITE, bc=clr)
        icirc(s, x + Inches(0.95), y + Inches(0.2), Inches(0.8), clr, ico, 20)
        tb(s, x + Inches(0.1), y + Inches(1.15), Inches(2.6), Inches(0.4),
           title, sz=16, clr=clr, b=True, al=PP_ALIGN.CENTER)
        tb(s, x + Inches(0.1), y + Inches(1.55), Inches(2.6), Inches(0.7),
           desc, sz=12, clr=DGRAY, al=PP_ALIGN.CENTER)
    footer(s, 10)

def s11_securite():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Sécurité")
    sec = [
        ("\U0001F511", "JWT", "HttpOnly\n15min + refresh", TEAL),
        ("\U0001F6E1\uFE0F", "MFA", "TOTP optionnel\nGoogle Auth", BLUE),
        ("\U0001F6E1\uFE0F", "RBAC", "7 rôles\nPermissions", GREEN),
        ("\u26D3\uFE0F", "Rate Limit", "5/15min\nRedis", ORANGE),
        ("\U0001F510", "Cookies", "Secure +\nSameSite", PURPLE),
    ]
    for i, (ico, title, desc, clr) in enumerate(sec):
        x = Inches(0.6 + i * 2.5); y = Inches(1.5)
        card(s, x, y, Inches(2.3), Inches(4.5), fc=WHITE, bc=clr)
        icirc(s, x + Inches(0.65), y + Inches(0.3), Inches(0.9), clr, ico, 22)
        tb(s, x + Inches(0.1), y + Inches(1.5), Inches(2.1), Inches(0.4),
           title, sz=16, clr=clr, b=True, al=PP_ALIGN.CENTER)
        tb(s, x + Inches(0.1), y + Inches(2.1), Inches(2.1), Inches(1.5),
           desc, sz=13, clr=DGRAY, al=PP_ALIGN.CENTER)
    tb(s, Inches(0.8), Inches(6.2), Inches(11), Inches(0.5),
       "Conforme OWASP Top 10 (2024)", sz=14, clr=MGRAY, al=PP_ALIGN.CENTER)
    footer(s, 11)

def s12_demonstration():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Démonstration — Parcours patient complet")
    jimg = gen_patient_journey()
    s.shapes.add_picture(jimg, Inches(0.5), Inches(1.3), Inches(12.3), Inches(2))
    img_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'Rapport-PFE', 'images')
    shots = [
        ('capture-01-login.png', 'Connexion', 'JWT + MFA'),
        ('capture-04-liste-patients.png', 'Patient', 'CRUD CIN/AMO'),
        ('capture-06-prise-rdv.png', 'RDV', 'Assistant 4 étapes'),
        ('capture-07-encounter.png', 'Consultation', 'Notes cliniques'),
        ('capture-08-ordonnance.png', 'Ordonnance', 'PDF vérifié'),
        ('capture-11-facture.png', 'Facture', 'TVA conforme'),
    ]
    for i, (fn, title, sub) in enumerate(shots):
        col = i % 3; row = i // 3
        x = Inches(0.8 + col * 4.1); y = Inches(3.5 + row * 1.7)
        card(s, x, y, Inches(3.8), Inches(1.5), fc=WHITE, bc=LGRAY)
        pth = os.path.join(img_dir, fn)
        if os.path.exists(pth):
            s.shapes.add_picture(pth, x + Inches(0.1), y + Inches(0.1), Inches(1.8), Inches(1.3))
        tb(s, x + Inches(2.1), y + Inches(0.3), Inches(1.5), Inches(0.4),
           title, sz=14, clr=TEAL, b=True)
        tb(s, x + Inches(2.1), y + Inches(0.75), Inches(1.5), Inches(0.4),
           sub, sz=11, clr=MGRAY)
    footer(s, 12)

def s13_tests():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Tests et validation")

    gauges = [
        ("Tests unitaires", 123, 123, "123 @Test", TEAL),
        ("Fichiers test", 25, 30, "25 fichiers Java", BLUE),
        ("Temps d'exécution", 45, 60, "~45 secondes", GREEN),
        ("Score Lighthouse", 92, 100, "92 / 100", ORANGE),
    ]
    for i, (label, val, mx, display, clr) in enumerate(gauges):
        y = Inches(1.5 + i * 1.25)
        tb(s, Inches(0.8), y, Inches(4), Inches(0.35),
           label, sz=14, clr=DGRAY, b=True)
        bar_w = Inches(8.5)
        shp(s, MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), y + Inches(0.4), bar_w, Inches(0.5), fc=LGRAY)
        fill_w = int(bar_w * val / mx)
        if fill_w > 0:
            shp(s, MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), y + Inches(0.4), fill_w, Inches(0.5), fc=clr)
        tb(s, Inches(9.5), y + Inches(0.35), Inches(3.2), Inches(0.6),
           display, sz=18, clr=clr, b=True, al=PP_ALIGN.RIGHT)

    card(s, Inches(0.5), Inches(6.0), Inches(12.3), Inches(0.8), fc=TEAL_LT, bc=TEAL)
    tb(s, Inches(0.8), Inches(6.1), Inches(11.7), Inches(0.5),
       "\u2705  100% des tests passent  ·  0 erreur  ·  0 warning  ·  Couverture : Auth (42) > Sécurité (27) > RDV (16) > Facture (12)",
       sz=12, clr=TEAL, b=True, al=PP_ALIGN.CENTER)
    footer(s, 13)

def s14_resultats():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Résultats et indicateurs clés")
    gimg = gen_gauges()
    s.shapes.add_picture(gimg, Inches(0.5), Inches(1.3), Inches(8), Inches(2.5))
    kpis = [
        ("\u2705", "9/9 objectifs fonctionnels atteints"),
        ("\u2705", "4/4 objectifs techniques atteints"),
        ("\u23F1\uFE0F", "~120ms réponse API moyen"),
        ("\U0001F4CA", "92/100 Lighthouse"),
        ("\U0001F512", "0 faille sécurité"),
        ("\U0001F6E1\uFE0F", "123 tests validés"),
        ("\u26A1", "1 commande Docker"),
        ("\U0001F30D", "3 min déploiement"),
    ]
    card(s, Inches(8.8), Inches(1.3), Inches(4), Inches(5.5), fc=WHITE, bc=TEAL)
    tb(s, Inches(9), Inches(1.4), Inches(3.6), Inches(0.5),
       "\U0001F3AF KPI", sz=18, clr=TEAL, b=True)
    for i, (ico, txt) in enumerate(kpis):
        y = Inches(2.0 + i * 0.55)
        tb(s, Inches(9.1), y, Inches(0.4), Inches(0.4), ico, sz=14, fn="Segoe UI Emoji")
        tb(s, Inches(9.6), y, Inches(3.2), Inches(0.4), txt, sz=13, clr=DGRAY)
    don1 = gen_kpi_donut("Fonctionnels", "9/9", TEAL)
    don2 = gen_kpi_donut("Techniques", "4/4", BLUE)
    s.shapes.add_picture(don1, Inches(0.5), Inches(4.0), Inches(3.5), Inches(3))
    s.shapes.add_picture(don2, Inches(4.2), Inches(4.0), Inches(3.5), Inches(3))
    footer(s, 14)

def s15_difficultes():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Difficultés et enseignements")

    shp(s, MSO_SHAPE.RECTANGLE, Inches(0.5), Inches(1.4), Inches(12.3), Inches(0.04), fc=LGRAY)
    tb(s, Inches(0.5), Inches(1.5), Inches(3), Inches(0.3),
       "\u26A0\uFE0F  Difficulté", sz=12, clr=RED, b=True)
    tb(s, Inches(5.5), Inches(1.5), Inches(1), Inches(0.3),
       "", sz=12)
    tb(s, Inches(7.5), Inches(1.5), Inches(4), Inches(0.3),
       "\U0001F4A1  Enseignement", sz=12, clr=GREEN, b=True)

    diffs = [
        ("JWT / HttpOnly", "SameSite + Secure\ntesté en prod", "Tester dev ET prod", TEAL),
        ("LazyInit", "2j debug JPA eager/lazy", "Proxy Hibernate = standard", BLUE),
        ("Multi-tenant", "24 entités modifiées", "Penser dès le départ", GREEN),
        ("Angular/Spring", "Intercepteur HTTP\n401 non géré", "Composant critique central", PURPLE),
        ("Fiscalité MA", "TVA + numérotation\nfactures", "Traduire lois en middleware", ORANGE),
    ]

    for i, (title, prob, lesson, clr) in enumerate(diffs):
        y = Inches(1.95 + i * 1.05)
        card(s, Inches(0.5), y, Inches(4.5), Inches(0.9), fc=WHITE, bc=clr)
        shp(s, MSO_SHAPE.RECTANGLE, Inches(0.5), y, Inches(0.12), Inches(0.9), fc=clr)
        tb(s, Inches(0.8), y + Inches(0.05), Inches(1.8), Inches(0.3),
           title, sz=12, clr=clr, b=True)
        tb(s, Inches(2.6), y + Inches(0.05), Inches(2.3), Inches(0.8),
           prob, sz=10, clr=DGRAY)

        shp(s, MSO_SHAPE.RIGHT_ARROW, Inches(5.3), y + Inches(0.25), Inches(1.8), Inches(0.4), fc=clr)

        card(s, Inches(7.5), y, Inches(5.3), Inches(0.9), fc=RGBColor(0xEC, 0xFD, 0xF5), bc=GREEN)
        shp(s, MSO_SHAPE.RECTANGLE, Inches(7.5), y, Inches(0.12), Inches(0.9), fc=GREEN)
        tb(s, Inches(7.8), y + Inches(0.15), Inches(4.8), Inches(0.6),
           f"\u2705  {lesson}", sz=12, clr=GREEN, b=True)

    footer(s, 15)

def s16_comparaison():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    std_header(s, "Comparaison avant / après")

    rows = [
        ["Processus", "Avant", "Avec MediCare"],
        ["Rendez-vous", "Registre papier, téléphone", "Réservation en ligne, 4 étapes"],
        ["Dossier patient", "Fiches papier dispersées", "Dossier numérique centralisé"],
        ["Prescription", "Manuscrite, orale", "PDF sécurisé, vérification 6 pts"],
        ["Facturation", "Calcul manuel + TVA", "Automatique, TVA 20% conforme"],
        ["Laboratoire", "Téléphone / papier", "10 analyses numériques"],
        ["KPI", "Aucun suivi", "7 dashboards temps réel"],
        ["Sécurité", "Aucune", "JWT + MFA + RBAC 7 rôles"],
    ]

    ts = s.shapes.add_table(len(rows), 3, Inches(0.8), Inches(1.5), Inches(11.7), Inches(5.0))
    t = ts.table
    t.columns[0].width = Inches(2.5)
    t.columns[1].width = Inches(4.6)
    t.columns[2].width = Inches(4.6)

    for r in range(len(rows)):
        for c in range(3):
            cell = t.cell(r, c)
            cell.text = rows[r][c]
            cell.vertical_anchor = MSO_ANCHOR.MIDDLE
            for p in cell.text_frame.paragraphs:
                p.alignment = PP_ALIGN.CENTER
                p.font.size = Pt(13)
                p.font.name = "Calibri"
                if r == 0:
                    p.font.bold = True
                    p.font.color.rgb = WHITE
                elif c == 1:
                    p.font.color.rgb = RED
                    p.font.bold = False
                elif c == 2:
                    p.font.color.rgb = GREEN
                    p.font.bold = True
                else:
                    p.font.color.rgb = BLACK
                    p.font.bold = True
            if r == 0:
                cell.fill.solid()
                cell.fill.fore_color.rgb = TEAL
            elif c == 1 and r > 0:
                cell.fill.solid()
                cell.fill.fore_color.rgb = RGBColor(0xFE, 0xF2, 0xF2)
            elif c == 2 and r > 0:
                cell.fill.solid()
                cell.fill.fore_color.rgb = RGBColor(0xEC, 0xFD, 0xF5)
            elif r % 2 == 0:
                cell.fill.solid()
                cell.fill.fore_color.rgb = TEAL_LT
            else:
                cell.fill.solid()
                cell.fill.fore_color.rgb = WHITE

    footer(s, 16)

def s17_conclusion():
    s = prs.slides.add_slide(prs.slide_layouts[6])
    shp(s, MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), SW, SH, fc=TEAL)
    shp(s, MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(0.15), SH, fc=TEAL_MED)
    shp(s, MSO_SHAPE.RECTANGLE, Inches(0), Inches(6.8), SW, Inches(0.08), fc=WHITE)
    tb(s, Inches(1.2), Inches(0.5), Inches(11), Inches(0.7),
       "Conclusion et perspectives", sz=36, clr=WHITE, b=True)
    shp(s, MSO_SHAPE.RECTANGLE, Inches(1.2), Inches(1.2), Inches(2), Inches(0.04), fc=TEAL_MED)
    tb(s, Inches(1.2), Inches(1.5), Inches(5.5), Inches(0.5),
       "\u2705 Résultats obtenus", sz=20, clr=WHITE, b=True)
    for i, t in enumerate(["9 objectifs fonctionnels atteints",
                           "Architecture full stack sécurisée",
                           "Facturation conforme fiscalité MA",
                           "123 tests validés, 0 faille"]):
        tb(s, Inches(1.5), Inches(2.1 + i * 0.5), Inches(5), Inches(0.4),
           f"\u2022  {t}", sz=15, clr=RGBColor(0xE0, 0xF7, 0xFA))
    tb(s, Inches(7.5), Inches(1.5), Inches(5), Inches(0.5),
       "\U0001F52D Perspectives", sz=20, clr=WHITE, b=True)
    for i, t in enumerate(["IA — diagnostic assisté",
                           "Mobile — Ionic / Flutter",
                           "HL7 FHIR — interopérabilité",
                           "Multi-établissement"]):
        tb(s, Inches(7.8), Inches(2.1 + i * 0.5), Inches(5), Inches(0.4),
           f"\u2022  {t}", sz=15, clr=RGBColor(0xE0, 0xF7, 0xA))
    shp(s, MSO_SHAPE.RECTANGLE, Inches(1.2), Inches(4.6), Inches(10.9), Inches(0.04), fc=TEAL_MED)
    tb(s, Inches(0.5), Inches(4.85), Inches(12.3), Inches(0.7),
       "MediCare démontre qu'une solution moderne, sécurisée et adaptée au contexte marocain\n"
       "peut améliorer significativement la gestion hospitalière.",
       sz=16, clr=RGBColor(0xE0, 0xF7, 0xFA), al=PP_ALIGN.CENTER)
    tb(s, Inches(0), Inches(5.6), SW, Inches(0.8),
       "Merci de votre attention", sz=36, clr=WHITE, b=True, al=PP_ALIGN.CENTER)
    tb(s, Inches(0), Inches(6.3), SW, Inches(0.5),
       "Questions ?", sz=28, clr=TEAL_MED, al=PP_ALIGN.CENTER)
    tb(s, Inches(0), Inches(6.85), SW, Inches(0.3),
       "AIT HAMMOU Salah & SABBANI Ahmed — Pr. ABGHOUR",
       sz=14, clr=RGBColor(0x88, 0xCC, 0xD4), al=PP_ALIGN.CENTER)
    footer(s, 17)

# ============================================================
# MAIN
# ============================================================
def main():
    print("Generating charts...")
    gen_arch_flowchart()
    gen_usecase_diagram()
    gen_before_after()
    gen_bar_tests()
    gen_perf()
    gen_kpi_donut("Fonctionnels", "9/9", TEAL)
    gen_kpi_donut("Techniques", "4/4", BLUE)
    gen_gauges()
    gen_patient_journey()

    print("Building 17 slides...")
    s01_title(); s02_plan(); s03_contexte(); s04_problematique()
    s05_objectifs(); s06_analyse(); s07_architecture(); s08_archi_tech()
    s09_bdd(); s10_fonctionnalites(); s11_securite(); s12_demonstration()
    s13_tests(); s14_resultats(); s15_difficultes(); s16_comparaison()
    s17_conclusion()

    out = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'presentation.pptx')
    prs.save(out)
    print(f"Done: {out} ({len(prs.slides)} slides)")

if __name__ == '__main__':
    main()
