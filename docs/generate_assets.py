"""
Génère les visuels de BudgetFlow (README GitHub, site) :
  - icon_512.png             icône 512x512
  - feature_graphic.png      bannière 1024x500
  - screenshots/phone_*.png  captures 1080x1920
  - screenshots/tablet_1.png capture tablette 2560x1600

Usage : python3 generate_assets.py   (Pillow requis : pip install pillow)
Les maquettes reproduisent les écrans de l'app ; remplacez-les idéalement par de vraies
captures encadrées dès que l'app tourne (même style : titre en haut + téléphone).
"""
import glob
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

OUT = os.path.dirname(os.path.abspath(__file__))


def _find_font(pattern):
    """Cherche une police installée (les chemins varient selon les distributions)."""
    hits = sorted(glob.glob(f"/usr/share/fonts/**/{pattern}", recursive=True))
    if not hits:
        raise SystemExit(f"Police introuvable : {pattern} (installez fonts-inter et fonts-noto-color-emoji)")
    return hits[0]


_inter = _find_font("Inter-Regular.[ot]tf")
INTER = os.path.join(os.path.dirname(_inter), "Inter-{}" + os.path.splitext(_inter)[1])
EMOJI = _find_font("NotoColorEmoji.ttf")

BLUE = (37, 99, 235)
BLUE_D = (29, 78, 216)
INDIGO = (49, 46, 129)
BG = (248, 250, 252)
INK = (15, 23, 42)
MUTED = (100, 116, 139)
LINE = (226, 232, 240)
WHITE = (255, 255, 255)
RED = (239, 68, 68)
GREEN = (16, 185, 129)
AMBER = (245, 158, 11)

CATS = [  # emoji, label, couleur, montant
    ("🏠", "Logement", (139, 92, 246), 650.00),
    ("🍔", "Alimentation", (245, 158, 11), 312.40),
    ("🚗", "Transport", (59, 130, 246), 148.90),
    ("🎮", "Loisirs", (236, 72, 153), 96.50),
    ("🛒", "Shopping", (16, 185, 129), 74.20),
    ("❤️", "Santé", (239, 68, 68), 38.00),
]


def font(weight, size):
    return ImageFont.truetype(INTER.format(weight), size)


_emoji_font = None


def emoji(ch, size):
    """Rend un emoji couleur (Noto n'existe qu'en 109 px, on redimensionne)."""
    global _emoji_font
    if _emoji_font is None:
        _emoji_font = ImageFont.truetype(EMOJI, 109)
    im = Image.new("RGBA", (136, 128), (0, 0, 0, 0))
    ImageDraw.Draw(im).text((0, 0), ch, font=_emoji_font, embedded_color=True)
    im = im.crop(im.getbbox())
    ratio = size / max(im.size)
    return im.resize((max(1, int(im.width * ratio)), max(1, int(im.height * ratio))), Image.LANCZOS)


def gradient(size, c1, c2, c3=None, diagonal=True):
    w, h = size
    base = Image.new("RGB", size)
    px = base.load()
    for y in range(h):
        for x in range(0, w):
            t = ((x / w) * 0.5 + (y / h) * 0.5) if diagonal else y / h
            if c3:
                a, b, t2 = (c1, c2, t * 2) if t < 0.5 else (c2, c3, (t - 0.5) * 2)
            else:
                a, b, t2 = c1, c2, t
            px[x, y] = tuple(int(a[i] + (b[i] - a[i]) * t2) for i in range(3))
    return base


def fast_gradient(size, c1, c2, c3=None):
    """Dégradé diagonal rapide (calcul en basse résolution puis agrandissement)."""
    small = gradient((64, 64), c1, c2, c3)
    return small.resize(size, Image.BICUBIC)


def money(v):
    s = f"{v:,.2f}".replace(",", " ").replace(".", ",")
    return s + " €"


def logo(d, box, stroke_scale=1.0):
    """Logo BudgetFlow (même dessin que ic_launcher_foreground.xml, viewport 108)."""
    x0, y0, size = box
    k = size / 108

    def P(x, y):
        return (x0 + x * k, y0 + y * k)

    d.rounded_rectangle([P(28, 32), P(80, 76)], radius=8 * k, fill=WHITE)

    # Courbe approximée par segments (Bézier cubique)
    def bez(p0, p1, p2, p3, n=30):
        pts = []
        for i in range(n + 1):
            t = i / n
            x = (1 - t) ** 3 * p0[0] + 3 * (1 - t) ** 2 * t * p1[0] + 3 * (1 - t) * t ** 2 * p2[0] + t ** 3 * p3[0]
            y = (1 - t) ** 3 * p0[1] + 3 * (1 - t) ** 2 * t * p1[1] + 3 * (1 - t) * t ** 2 * p2[1] + t ** 3 * p3[1]
            pts.append(P(x, y))
        return pts

    def stroke(points, wd):
        # Trait lisse : disques le long de la polyligne (évite les jointures crénelées de PIL)
        r = wd / 2
        for (xa, ya), (xb, yb) in zip(points, points[1:]):
            steps = max(1, int(((xb - xa) ** 2 + (yb - ya) ** 2) ** 0.5 / (r / 4)))
            for i in range(steps + 1):
                x = xa + (xb - xa) * i / steps
                y = ya + (yb - ya) * i / steps
                d.ellipse([x - r, y - r, x + r, y + r], fill=BLUE)

    wd = 5 * k * stroke_scale
    stroke(bez((35, 62), (42, 62), (44, 50), (52, 50), 60) + bez((52, 50), (60, 50), (60, 58), (66, 52), 60)[1:] + [P(73, 44)], wd)
    stroke([P(64, 44), P(73, 44), P(73, 53)], wd)
    d.rounded_rectangle([P(35, 67), P(73, 71)], radius=2 * k, fill=(147, 197, 253))


# ------------------------------------------------------------------ icône
def make_icon():
    S = 2048
    im = fast_gradient((S, S), (59, 130, 246), BLUE, BLUE_D)
    d = ImageDraw.Draw(im)
    logo(d, (0, 0, S))
    im = im.resize((512, 512), Image.LANCZOS)
    im.convert("RGBA").save(os.path.join(OUT, "icon_512.png"))


# ------------------------------------------------------------------ éléments d'UI
def card(d, xy, r=36, fill=WHITE, outline=None):
    d.rounded_rectangle(xy, radius=r, fill=fill, outline=outline, width=2 if outline else 0)


def shadowed_card(img, xy, r=36, blur=24, alpha=40, fill=WHITE):
    x0, y0, x1, y1 = xy
    sh = Image.new("RGBA", img.size, (0, 0, 0, 0))
    ImageDraw.Draw(sh).rounded_rectangle([x0, y0 + 10, x1, y1 + 10], radius=r, fill=(15, 23, 42, alpha))
    sh = sh.filter(ImageFilter.GaussianBlur(blur))
    img.alpha_composite(sh)
    ImageDraw.Draw(img).rounded_rectangle(xy, radius=r, fill=fill)


def category_badge(img, cx, cy, size, ch, color):
    d = ImageDraw.Draw(img)
    tint = tuple(int(c * 0.16 + 255 * 0.84) for c in color)
    d.ellipse([cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2], fill=tint)
    e = emoji(ch, int(size * 0.5))
    img.alpha_composite(e, (int(cx - e.width / 2), int(cy - e.height / 2)))


def status_bar(d, W, color=INK):
    d.text((56, 36), "9:41", font=font("SemiBold", 34), fill=color)
    d.rounded_rectangle([W - 120, 44, W - 64, 70], radius=6, outline=color, width=3)
    d.rectangle([W - 114, 50, W - 80, 64], fill=color)


def bottom_nav(img, W, H, active):
    d = ImageDraw.Draw(img)
    d.rectangle([0, H - 170, W, H], fill=WHITE)
    d.line([0, H - 170, W, H - 170], fill=LINE, width=2)
    labels = ["Accueil", "Ajouter", "Historique", "Stats", "Réglages"]
    slot = W / 5
    for i, lab in enumerate(labels):
        cx = slot * i + slot / 2
        if i == active:
            d.rounded_rectangle([cx - 64, H - 150, cx + 64, H - 86], radius=32, fill=(219, 234, 254))
        col = BLUE if i == active else MUTED
        d.ellipse([cx - 14, H - 132, cx + 14, H - 104], outline=col, width=5)
        f = font("SemiBold" if i == active else "Medium", 26)
        tw = d.textlength(lab, font=f)
        d.text((cx - tw / 2, H - 72), lab, font=f, fill=col)


def screen_home(W, H):
    img = Image.new("RGBA", (W, H), BG + (255,))
    d = ImageDraw.Draw(img)
    status_bar(d, W)
    d.text((56, 130), "Bonjour", font=font("Regular", 38), fill=MUTED)
    img.alpha_composite(emoji("👋", 40), (int(56 + d.textlength("Bonjour ", font=font("Regular", 38))), 132))
    d.text((56, 180), "Décembre 2026", font=font("Bold", 64), fill=INK)

    # carte principale
    hero = fast_gradient((W - 112, 400), BLUE, BLUE_D, INDIGO).convert("RGBA")
    mask = Image.new("L", hero.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, hero.width, hero.height], radius=56, fill=255)
    img.paste(hero, (56, 290), mask)
    d.text((104, 336), "Solde mensuel restant", font=font("SemiBold", 32), fill=(219, 234, 254))
    d.text((104, 384), "680,00 €", font=font("Bold", 104), fill=WHITE)
    d.rounded_rectangle([104, 548, W - 104, 568], radius=10, fill=(96, 140, 240))
    d.rounded_rectangle([104, 548, 104 + (W - 208) * 0.55, 568], radius=10, fill=WHITE)
    d.text((104, 594), "55 % utilisé", font=font("Medium", 28), fill=(219, 234, 254))
    t = "Budget 1 500,00 €"
    d.text((W - 104 - d.textlength(t, font=font("Medium", 28)), 594), t, font=font("Medium", 28), fill=(219, 234, 254))

    # 4 cartes
    stats = [("Dépenses du mois", "820,00 €", RED), ("Budget total", "1 500,00 €", BLUE),
             ("Transactions", "27", GREEN), ("Prévision", "1 410,00 €", AMBER)]
    cw = (W - 112 - 32) / 2
    for i, (lab, val, col) in enumerate(stats):
        x = 56 + (i % 2) * (cw + 32)
        y = 730 + (i // 2) * 290
        shadowed_card(img, [x, y, x + cw, y + 262], r=48, alpha=18)
        d = ImageDraw.Draw(img)
        tint = tuple(int(c * 0.14 + 255 * 0.86) for c in col)
        d.rounded_rectangle([x + 36, y + 36, x + 116, y + 116], radius=24, fill=tint)
        d.ellipse([x + 60, y + 60, x + 92, y + 92], outline=col, width=6)
        d.text((x + 36, y + 140), lab, font=font("Medium", 28), fill=MUTED)
        d.text((x + 36, y + 182), val, font=font("Bold", 46), fill=INK)

    d.text((56, 1340), "Dernières dépenses", font=font("SemiBold", 38), fill=INK)
    d.text((W - 56 - d.textlength("Tout voir", font=font("SemiBold", 32)), 1344), "Tout voir", font=font("SemiBold", 32), fill=BLUE)
    shadowed_card(img, [56, 1410, W - 56, H - 200], r=48, alpha=18)
    rows = [("🍔", "Courses Carrefour", "Alimentation · Aujourd'hui", "−54,20 €", CATS[1][2]),
            ("🚗", "Plein d'essence", "Transport · Hier", "−68,00 €", CATS[2][2]),
            ("🎮", "Abonnement jeux", "Loisirs · 28 nov. 2026", "−12,99 €", CATS[3][2])]
    for i, (e, title, sub, amt, col) in enumerate(rows):
        y = 1450 + i * 120
        category_badge(img, 150, y + 44, 92, e, col)
        d = ImageDraw.Draw(img)
        d.text((222, y + 4), title, font=font("SemiBold", 34), fill=INK)
        d.text((222, y + 50), sub, font=font("Regular", 28), fill=MUTED)
        d.text((W - 100 - d.textlength(amt, font=font("SemiBold", 34)), y + 22), amt, font=font("SemiBold", 34), fill=INK)
    bottom_nav(img, W, H, 0)
    return img


def screen_add(W, H):
    img = Image.new("RGBA", (W, H), BG + (255,))
    d = ImageDraw.Draw(img)
    status_bar(d, W)
    d.text((56, 140), "Nouvelle dépense", font=font("Bold", 60), fill=INK)
    card(d, [56, 260, W - 56, 440], r=28, fill=WHITE, outline=BLUE)
    d.rectangle([84, 248, 214, 276], fill=BG)
    d.text((88, 244), " Montant ", font=font("Medium", 26), fill=BLUE)
    d.text((96, 300), "24,90", font=font("Bold", 84), fill=INK)
    d.text((W - 130, 316), "€", font=font("Medium", 60), fill=MUTED)

    d.text((56, 490), "Catégorie", font=font("SemiBold", 38), fill=INK)
    all_cats = CATS + [("🎓", "Éducation", (6, 182, 212), 0), ("📦", "Autres", (100, 116, 139), 0)]
    x, y = 56, 560
    for e, lab, col, _ in [all_cats[1], all_cats[2], all_cats[0], all_cats[3], all_cats[4], all_cats[5], all_cats[6], all_cats[7]]:
        f = font("SemiBold", 30)
        w = 110 + d.textlength(lab, font=f)
        if x + w > W - 56:
            x, y = 56, y + 110
        sel = lab == "Loisirs"
        fill = tuple(int(c * 0.18 + 255 * 0.82) for c in col) if sel else WHITE
        d.rounded_rectangle([x, y, x + w, y + 88], radius=28, fill=fill, outline=col if sel else LINE, width=4 if sel else 2)
        img.alpha_composite(emoji(e, 36), (int(x + 26), int(y + 26)))
        d = ImageDraw.Draw(img)
        d.text((x + 78, y + 26), lab, font=f, fill=INK)
        x += w + 20
    y += 160
    card(d, [56, y, W - 56, y + 150], r=28, outline=LINE)
    d.rectangle([84, y - 10, 170, y + 14], fill=BG)
    d.text((88, y - 16), " Date ", font=font("Medium", 26), fill=MUTED)
    d.text((96, y + 50), "Aujourd'hui", font=font("Regular", 42), fill=INK)
    d.rounded_rectangle([W - 140, y + 50, W - 96, y + 100], radius=8, outline=MUTED, width=4)
    y += 210
    card(d, [56, y, W - 56, y + 150], r=28, outline=LINE)
    d.rectangle([84, y - 10, 256, y + 14], fill=BG)
    d.text((88, y - 16), " Description ", font=font("Medium", 26), fill=MUTED)
    d.text((96, y + 50), "Cinéma avec Léa", font=font("Regular", 42), fill=INK)
    d.text((W - 200, y + 170), "15/60", font=font("Regular", 28), fill=MUTED)
    y += 280
    d.rounded_rectangle([56, y, W - 56, y + 150], radius=40, fill=BLUE)
    t = "Ajouter"
    d.text((W / 2 - d.textlength(t, font=font("SemiBold", 44)) / 2, y + 48), t, font=font("SemiBold", 44), fill=WHITE)
    bottom_nav(img, W, H, 1)
    return img


def screen_stats(W, H):
    img = Image.new("RGBA", (W, H), BG + (255,))
    d = ImageDraw.Draw(img)
    status_bar(d, W)
    d.text((56, 140), "Statistiques", font=font("Bold", 60), fill=INK)
    shadowed_card(img, [56, 250, W - 56, 430], r=48, alpha=18)
    d = ImageDraw.Draw(img)
    d.text((100, 286), "Ce mois-ci", font=font("Medium", 28), fill=MUTED)
    d.text((100, 330), "1 320,00 €", font=font("Bold", 50), fill=INK)
    d.text((440, 286), "Mois précédent", font=font("Medium", 28), fill=MUTED)
    d.text((440, 330), "1 485,00 €", font=font("Bold", 50), fill=INK)
    d.rounded_rectangle([W - 290, 310, W - 100, 380], radius=35, fill=(209, 250, 229))
    d.text((W - 268, 322), "▼ −11,1 %", font=font("SemiBold", 34), fill=GREEN)

    shadowed_card(img, [56, 470, W - 56, 1430], r=48, alpha=18)
    d = ImageDraw.Draw(img)
    d.text((100, 510), "Répartition par catégorie", font=font("SemiBold", 38), fill=INK)
    # anneau (supersampling)
    S = 4
    size = 480
    donut = Image.new("RGBA", (size * S, size * S), (0, 0, 0, 0))
    dd = ImageDraw.Draw(donut)
    total = sum(c[3] for c in CATS)
    start = -90
    for i, (_, _, col, v) in enumerate(CATS):
        sweep = v / total * 360
        wdt = 90 * S if i == 1 else 70 * S
        pad = (90 * S - wdt) / 2 + 6 * S
        c = col if i == 1 else tuple(int(x * 0.4 + 255 * 0.6) for x in col)
        dd.arc([pad, pad, size * S - pad, size * S - pad], start + 1, start + sweep - 1, fill=c, width=int(wdt))
        start += sweep
    donut = donut.resize((size, size), Image.LANCZOS)
    dx = int(W / 2 - size / 2)
    img.alpha_composite(donut, (dx, 590))
    d = ImageDraw.Draw(img)
    for txt, f, col, dy in (("Alimentation", font("Medium", 28), MUTED, 760), ("312,40 €", font("Bold", 50), INK, 800), (f"{round(CATS[1][3] / total * 100)} %", font("SemiBold", 30), CATS[1][2], 864)):
        tw = d.textlength(txt, font=f)
        d.text((W / 2 - tw / 2, dy), txt, font=f, fill=col)
    for i, (e, lab, col, v) in enumerate(CATS[:5]):
        y = 1100 + i * 62
        if i == 1:
            d.rounded_rectangle([90, y - 10, W - 90, y + 50], radius=16, fill=tuple(int(c * 0.10 + 255 * 0.9) for c in col))
        d.ellipse([110, y + 12, 130, y + 32], fill=col)
        d.text((150, y), lab, font=font("Regular", 30), fill=INK)
        pct = f"{round(v / total * 100)} %"
        d.text((W - 400, y), pct, font=font("Regular", 30), fill=MUTED)
        d.text((W - 110 - d.textlength(money(v), font=font("SemiBold", 30)), y), money(v), font=font("SemiBold", 30), fill=INK)

    shadowed_card(img, [56, 1470, W - 56, H - 200], r=48, alpha=18)
    d = ImageDraw.Draw(img)
    d.text((100, 1500), "Évolution sur 6 mois", font=font("SemiBold", 34), fill=INK)
    vals = [1180, 1420, 1250, 1390, 1485, 1320]
    months = ["Juil", "Août", "Sept", "Oct", "Nov", "Déc"]
    base_y, top_y = H - 260, 1570
    mx = 1600
    by = base_y - (1500 / mx) * (base_y - top_y)
    for xx in range(100, W - 100, 30):
        d.line([xx, by, xx + 16, by], fill=(248, 113, 113), width=3)
    slot = (W - 200) / 6
    for i, v in enumerate(vals):
        h = (v / mx) * (base_y - top_y)
        x = 100 + slot * i + slot * 0.25
        d.rounded_rectangle([x, base_y - h, x + slot * 0.5, base_y], radius=16, fill=BLUE if i == 5 else (190, 208, 249))
        tw = d.textlength(months[i], font=font("Medium", 26))
        d.text((100 + slot * i + slot / 2 - tw / 2, base_y + 10), months[i], font=font("Medium", 26), fill=BLUE if i == 5 else MUTED)
    bottom_nav(img, W, H, 3)
    return img


def screen_insights(W, H):
    img = Image.new("RGBA", (W, H), BG + (255,))
    d = ImageDraw.Draw(img)
    status_bar(d, W)
    d.text((56, 140), "Analyse intelligente", font=font("Bold", 56), fill=INK)

    shadowed_card(img, [56, 320, W - 56, 640], r=48, alpha=18)
    d = ImageDraw.Draw(img)
    d.text((100, 360), "Prévision de fin de mois", font=font("Medium", 30), fill=MUTED)
    d.text((100, 404), "1 410,00 €", font=font("Bold", 84), fill=INK)
    d.text((100, 516), "Marge estimée : 90,00 € sous le budget", font=font("Medium", 32), fill=GREEN)
    d.text((100, 566), "Dépense quotidienne conseillée : 22,85 €", font=font("Regular", 30), fill=INK)

    shadowed_card(img, [56, 680, W - 56, 1030], r=48, alpha=18)
    d = ImageDraw.Draw(img)
    d.text((100, 716), "Catégories les plus coûteuses", font=font("SemiBold", 36), fill=INK)
    for i, (e, lab, col, v) in enumerate(CATS[:3]):
        y = 790 + i * 74
        d.text((100, y), f"{i + 1}.", font=font("Regular", 32), fill=MUTED)
        img.alpha_composite(emoji(e, 38), (150, y - 2))
        d = ImageDraw.Draw(img)
        d.text((206, y), lab, font=font("Regular", 32), fill=INK)
        s = money(v)
        d.text((W - 100 - d.textlength(s, font=font("SemiBold", 32)), y), s, font=font("SemiBold", 32), fill=INK)

    d.text((56, 1076), "Conseils d'économie", font=font("SemiBold", 40), fill=INK)
    tips = [("🍔", "Alimentation : +38 %", "Ce poste a augmenté de 86,00 € par rapport", "au mois dernier.", AMBER),
            ("🗓️", "Effet week-end", "52 % de vos dépenses ont lieu le week-end.", "Fixez-vous une enveloppe dédiée.", BLUE),
            ("✅", "Sur la bonne voie", "Vous pourriez épargner environ 90,00 €", "ce mois-ci.", GREEN)]
    for i, (e, t, l1, l2, col) in enumerate(tips):
        y = 1150 + i * 220
        d.rounded_rectangle([56, y, W - 56, y + 196], radius=36, fill=tuple(int(c * 0.10 + 255 * 0.90) for c in col))
        img.alpha_composite(emoji(e, 52), (96, y + 36))
        d = ImageDraw.Draw(img)
        d.text((178, y + 30), t, font=font("SemiBold", 36), fill=INK)
        d.text((178, y + 84), l1, font=font("Regular", 29), fill=INK)
        d.text((178, y + 124), l2, font=font("Regular", 29), fill=INK)
    bottom_nav(img, W, H, 3)
    return img


# ------------------------------------------------------------------ cadres
def phone_frame(screen, scale):
    sw, sh = int(screen.width * scale), int(screen.height * scale)
    scr = screen.resize((sw, sh), Image.LANCZOS)
    bezel = 22
    fw, fh = sw + bezel * 2, sh + bezel * 2
    frame = Image.new("RGBA", (fw + 120, fh + 120), (0, 0, 0, 0))
    sh_l = Image.new("RGBA", frame.size, (0, 0, 0, 0))
    ImageDraw.Draw(sh_l).rounded_rectangle([60, 80, 60 + fw, 80 + fh], radius=90, fill=(2, 6, 23, 110))
    frame.alpha_composite(sh_l.filter(ImageFilter.GaussianBlur(30)))
    ImageDraw.Draw(frame).rounded_rectangle([60, 60, 60 + fw, 60 + fh], radius=90, fill=(17, 24, 39))
    m = Image.new("L", scr.size, 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, sw, sh], radius=70, fill=255)
    frame.paste(scr, (60 + bezel, 60 + bezel), m)
    d = ImageDraw.Draw(frame)
    cx = 60 + fw / 2
    d.ellipse([cx - 14, 60 + bezel + 18, cx + 14, 60 + bezel + 46], fill=(17, 24, 39))
    return frame


def marketing(screen, title, subtitle, name, dark=False):
    W, H = 1080, 1920
    bg = fast_gradient((W, H), BLUE, BLUE_D, INDIGO) if not dark else fast_gradient((W, H), (30, 41, 59), (15, 23, 42), (2, 6, 23))
    img = bg.convert("RGBA")
    d = ImageDraw.Draw(img)
    size = 74
    while d.textlength(title, font=font("Bold", size)) > W - 120:
        size -= 2
    for txt, f, y, col in ((title, font("Bold", size), 120, WHITE), (subtitle, font("Medium", 38), 222, (219, 234, 254))):
        tw = d.textlength(txt, font=f)
        d.text((W / 2 - tw / 2, y), txt, font=f, fill=col)
    ph = phone_frame(screen, 0.78)
    img.alpha_composite(ph, (int(W / 2 - ph.width / 2), 300))
    img.convert("RGB").save(os.path.join(OUT, "screenshots", name))


def make_feature_graphic():
    W, H = 1024, 500
    img = fast_gradient((W, H), (59, 130, 246), BLUE_D, INDIGO).convert("RGBA")
    d = ImageDraw.Draw(img)
    ic = Image.new("RGBA", (160, 160), (0, 0, 0, 0))
    m = Image.new("L", (160, 160), 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, 160, 160], radius=40, fill=255)
    icon = Image.open(os.path.join(OUT, "icon_512.png")).resize((160, 160), Image.LANCZOS)
    ic.paste(icon, (0, 0), m)
    img.alpha_composite(ic, (64, 90))
    d.text((64, 280), "BudgetFlow", font=font("Bold", 76), fill=WHITE)
    d.text((66, 378), "Vos dépenses, sous contrôle.", font=font("Medium", 34), fill=(219, 234, 254))
    ph = phone_frame(screen_home(1080, 2160), 0.25)
    img.alpha_composite(ph, (W - ph.width - 40, 30))
    img.convert("RGB").save(os.path.join(OUT, "feature_graphic.png"))


def make_tablet():
    W, H = 2560, 1600
    img = fast_gradient((W, H), BLUE, BLUE_D, INDIGO).convert("RGBA")
    d = ImageDraw.Draw(img)
    t = "Pensé aussi pour les tablettes"
    d.text((W / 2 - d.textlength(t, font=font("Bold", 84)) / 2, 80), t, font=font("Bold", 84), fill=WHITE)
    tw, th = 2100, 1240
    x0, y0 = (W - tw) // 2, 260
    ImageDraw.Draw(img).rounded_rectangle([x0 - 28, y0 - 28, x0 + tw + 28, y0 + th + 28], radius=70, fill=(17, 24, 39))
    screen = Image.new("RGBA", (tw, th), BG + (255,))
    sd = ImageDraw.Draw(screen)
    sd.rectangle([0, 0, 180, th], fill=WHITE)
    sd.rounded_rectangle([30, 40, 150, 140], radius=30, fill=(219, 234, 254))
    sd.text((72, 62), "+", font=font("Bold", 56), fill=BLUE)
    for i in range(4):
        y = 240 + i * 150
        col = BLUE if i == 2 else MUTED
        if i == 2:
            sd.rounded_rectangle([40, y - 10, 140, y + 50], radius=30, fill=(219, 234, 254))
        sd.ellipse([74, y + 4, 106, y + 36], outline=col, width=5)
    left = screen_stats(1080, 2200).crop((0, 230, 1080, 2200 - 200)).resize((940, int(1770 * 940 / 1080)), Image.LANCZOS)
    right = screen_insights(1080, 2200).crop((0, 300, 1080, 2200 - 200)).resize((940, int(1700 * 940 / 1080)), Image.LANCZOS)
    screen.alpha_composite(left.crop((0, 0, 940, th - 40)), (210, 20))
    screen.alpha_composite(right.crop((0, 0, 940, th - 40)), (1150, 20))
    m = Image.new("L", (tw, th), 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, tw, th], radius=44, fill=255)
    img.paste(screen, (x0, y0), m)
    img.convert("RGB").save(os.path.join(OUT, "screenshots", "tablet_1.png"))


if __name__ == "__main__":
    os.makedirs(os.path.join(OUT, "screenshots"), exist_ok=True)
    make_icon()
    W, H = 1080, 2160
    marketing(screen_home(W, H), "Votre budget en un coup d'œil", "Solde restant, dépenses et prévisions", "phone_1_accueil.png")
    marketing(screen_add(W, H), "Ajoutez une dépense en 5 s", "8 catégories claires, validation instantanée", "phone_2_ajout.png")
    marketing(screen_stats(W, H), "Des statistiques qui parlent", "Graphiques interactifs et comparaison mensuelle", "phone_3_stats.png")
    marketing(screen_insights(W, H), "Économisez sans y penser", "Prévisions et conseils personnalisés, gratuits", "phone_4_analyse.png", dark=True)
    make_feature_graphic()
    make_tablet()
    print("Visuels générés dans", OUT)
