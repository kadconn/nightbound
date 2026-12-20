#!/usr/bin/env python3
"""Gera texturas (PNG), sons (OGG), modelos, receitas, loot tables e lang do mod Nightbound.
Rode: python3 tools/gen_assets.py   (precisa de Pillow, numpy e ffmpeg)"""
import json, os, random, subprocess, wave, tempfile
import numpy as np
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
A = os.path.join(ROOT, "assets", "nightbound")
D = os.path.join(ROOT, "data", "nightbound")
MC = os.path.join(ROOT, "data", "minecraft")

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)

def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)

def ascii_img(rows, pal, size=16):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        row = row.ljust(size, ".")
        assert len(row) <= size, row
        for x, ch in enumerate(row):
            if ch in pal:
                img.putpixel((x, y), hexc(pal[ch]))
    return img

# ------------------------------------------------------------------ ITEM TEXTURES
def save(img, *p):
    path = os.path.join(A, "textures", *p)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)

def silver_sword():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    def put(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: img.putpixel((x, y), hexc(c))
    def put_empty(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16 and img.getpixel((x, y))[3] == 0: img.putpixel((x, y), hexc(c))
    for x in range(6, 15):  # lamina: faixa diagonal continua (3 px de largura por linha)
        y = 15 - x
        if x >= 14:
            put(x, y, "#f4f8fc"); put_empty(x + 1, y, "#3a3f4a"); put_empty(x, y - 1, "#3a3f4a"); put_empty(x - 1, y, "#3a3f4a")
        else:
            put(x - 1, y, "#f4f8fc"); put(x, y, "#c3ccd8"); put(x + 1, y, "#8a95a5")
    for x in range(6, 14):
        y = 15 - x
        put_empty(x - 2, y, "#3a3f4a"); put_empty(x + 2, y, "#3a3f4a")
        put_empty(x - 1, y - 1, "#3a3f4a"); put_empty(x + 1, y + 1, "#3a3f4a")
    for k in range(-3, 4):  # guarda
        put(5 + k, 10 + k, "#59616f"); put_empty(5 + k - 1, 10 + k, "#2a2e36"); put_empty(5 + k + 1, 10 + k, "#2a2e36")
    put(5, 10, "#b0132b")
    for x in (4, 3, 2):  # cabo
        put(x, 15 - x, "#5a3a22"); put_empty(x - 1, 15 - x, "#2d1c10"); put_empty(x + 1, 15 - x, "#2d1c10")
    put(1, 14, "#c3ccd8"); put_empty(0, 14, "#3a3f4a"); put_empty(1, 15, "#3a3f4a")
    return img

def wooden_stake():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    def put(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: img.putpixel((x, y), hexc(c))
    for i in range(0, 13):
        x, y = 1 + i, 14 - i
        ks = (-1, 0, 1) if i < 8 else ((0, 1) if i < 11 else (0,))
        for k in ks:
            c = {-1: "#a8794a", 0: "#8b5e34", 1: "#5a3b22"}[k]
            if i <= 3: c = {-1: "#4b3430", 0: "#3a2a26", 1: "#2a1c1a"}[k]
            if i == 4 and k in ks: c = "#9b1126"
            if i == 12: c = "#2b1f16"
            put(x + k, y + k, c)
    return img

def raw_silver():
    rng = random.Random(7)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    cx, cy = 7.5, 8.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) / 5.8) ** 2 + ((y - cy) / 5.0) ** 2 + rng.uniform(-0.18, 0.18)
            if d < 1.0:
                shade = (x - cx) * 0.5 + (y - cy) * 0.7
                base = 150 - int(shade * 9) + rng.randint(-10, 10)
                c = (base, base + 6, base + 14, 255)
                if rng.random() < 0.18: c = (225, 232, 240, 255)
                if d > 0.8: c = (int(c[0] * .55), int(c[1] * .55), int(c[2] * .6), 255)
                img.putpixel((x, y), c)
    return img

def werewolf_fur():
    rng = random.Random(11)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for _ in range(26):
        x = rng.randint(3, 12); y = rng.randint(3, 11); ln = rng.randint(2, 4)
        base = rng.choice([(96, 86, 78), (120, 108, 96), (74, 66, 60)])
        for i in range(ln):
            xx, yy = x + (i // 2), y + i
            if 0 <= xx < 16 and 0 <= yy < 16:
                img.putpixel((xx, yy), (*base, 255))
    return img

def ore():
    rng = random.Random(3)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for y in range(16):
        for x in range(16):
            v = 125 + rng.randint(-14, 14)
            if rng.random() < 0.08: v -= 22
            img.putpixel((x, y), (v, v, v, 255))
    for cx, cy in [(3, 3), (11, 4), (6, 10), (12, 12), (2, 13)]:
        for dx, dy in [(0, 0), (1, 0), (0, 1), (1, 1), (-1, 0), (0, -1)]:
            if rng.random() < 0.75:
                x, y = cx + dx, cy + dy
                if 0 <= x < 16 and 0 <= y < 16:
                    c = rng.choice([(226, 233, 242), (200, 210, 222), (170, 182, 198)])
                    img.putpixel((x, y), (*c, 255))
    return img

def build_items():
    save(silver_sword(), "item", "silver_sword.png")
    save(wooden_stake(), "item", "wooden_stake.png")
    save(raw_silver(), "item", "raw_silver.png")
    save(werewolf_fur(), "item", "werewolf_fur.png")
    save(ore(), "block", "silver_ore.png")
    ingot = ascii_img([
        "................", "................", "................", "................",
        "....oooooooooo..", "...owwwwwwwwwlo.", "..owwwwwwwwwllo.", ".ooooooooooolmo.",
        ".olllllllllllmo.", ".olllllllllllmo.", ".oddddddddddmdo.", ".oooooooooooooo.",
    ], {"o": "#4a5260", "w": "#f1f6fb", "l": "#cfd8e3", "m": "#9fabba", "d": "#6f7b8c"})
    save(ingot, "item", "silver_ingot.png")
    vial = ascii_img([
        "................", "......occo......", "......occo......", "......oggo......", "......oggo......",
        ".....oggggo.....", "....ogRRRRgo....", "...ogRhRRRRgo...", "...ogRhRRRrgo...",
        "...ogRRRRRrgo...", "...ogRRRRrrgo...", "...ogRRRrrrgo...", "....ogrrrrgo....", ".....oooooo.....",
    ], {"o": "#2b2b33", "g": "#c5d8e6", "R": "#a80d1f", "r": "#6f0714", "h": "#ff7b86", "c": "#8a5a30"})
    save(vial, "item", "blood_vial.png")
    fang = ascii_img([
        "................", "....oooooo......", "...owwwwwso.....", "...owwwwwso.....", "...owwwwwso.....",
        "....owwwwso.....", "....owwwsso.....", ".....owwsso.....", ".....owwso......", "......owso......",
        "......owso......", ".......oso......", ".......obo......", "........b.......",
    ], {"o": "#5b5560", "w": "#f4f0e6", "s": "#cfc7b8", "b": "#8e1a28"})
    save(fang, "item", "vampire_fang.png")
    drop = ["....o....", "....o....", "...oRo...", "...oRo...", "..oRRRo..", ".oRRhRRo.", ".oRRRRRo.", "..oRRRo..", "...ooo..."]
    for name, mode in (("blood_full", "full"), ("blood_half", "half"), ("blood_empty", "empty")):
        img = Image.new("RGBA", (9, 9), (0, 0, 0, 0))
        for y, row in enumerate(drop):
            for x, ch in enumerate(row):
                if ch == ".": continue
                red = {"o": "#4a0710", "R": "#b1101f", "h": "#ff6b75"}[ch]
                dark = {"o": "#2a1a1e", "R": "#1e1517", "h": "#1e1517"}[ch]
                use_red = mode == "full" or (mode == "half" and x <= 4)
                img.putpixel((x, y), hexc(red if use_red else dark))
        save(img, "gui", name + ".png")

# ------------------------------------------------------------------ ENTITY SKINS (64x64 padrao Minecraft)
def faces(u, v, w, h, d):
    return {
        "top": (u + d, v, u + d + w, v + d), "bottom": (u + d + w, v, u + 2 * w + d, v + d),
        "right": (u, v + d, u + d, v + d + h), "front": (u + d, v + d, u + d + w, v + d + h),
        "left": (u + d + w, v + d, u + 2 * d + w, v + d + h), "back": (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h),
    }

def paint(img, box, fn):
    for face, (x0, y0, x1, y1) in faces(*box).items():
        for y in range(y0, y1):
            for x in range(x0, x1):
                c = fn(face, x - x0, y - y0, x1 - x0, y1 - y0)
                if c is not None: img.putpixel((x, y), hexc(c) if isinstance(c, str) else c)

def jitter(c, rng, amt=8):
    h = c.lstrip("#"); r, g, b = int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16)
    n = rng.randint(-amt, amt)
    return (max(0, min(255, r + n)), max(0, min(255, g + n)), max(0, min(255, b + n)), 255)

HEAD, HAT, BODY, RARM, LARM, RLEG, LLEG = (0, 0, 8, 8, 8), (32, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (32, 48, 4, 12, 4), (0, 16, 4, 12, 4), (16, 48, 4, 12, 4)

def vampire_skin():
    rng = random.Random(21)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    skin = "#d8ced6"
    def head(f, x, y, w, h):
        if f == "front":
            if y == 2 and x in (1, 2, 5, 6): return "#2a1a22"
            if y == 3 and x in (1, 2, 5, 6): return "#c01020"
            if y == 3 and x in (1, 6): return "#7a0a16"
            if y == 5 and x in (3, 4): return jitter("#b8a9b4", rng, 2)
            if y == 6 and 2 <= x <= 5: return "#6a1620"
            if y == 7 and x in (2, 5): return "#ffffff"
        if f == "bottom": return jitter("#b8a9b4", rng, 3)
        return jitter(skin, rng, 5)
    def hat(f, x, y, w, h):
        hair = jitter("#15101a", rng, 5)
        if f == "front": return hair if (y <= 1 or (x in (0, 7) and y <= 3)) else None
        if f in ("top", "back"): return hair
        if f in ("left", "right"): return hair if (y <= 3 or x >= 5) else None
        return None
    def body(f, x, y, w, h):
        if f == "front":
            if x in (3, 4) and y <= 1: return "#9b1126"
            if x in (3, 4) and y <= 9: return "#e6e0e8" if y > 1 else "#9b1126"
            if x in (2, 5) and y <= 2: return "#3a2634"
            if x == 3 and y in (4, 6, 8): return "#8a8090"
            if y >= 10: return "#0d0b10"
        if y == 11: return "#0d0b10"
        return jitter("#201826", rng, 4)
    def arm(f, x, y, w, h):
        if f == "bottom": return jitter(skin, rng, 4)
        if y >= 10: return jitter(skin, rng, 5)
        if y == 9: return "#e6e0e8"
        return jitter("#201826", rng, 4)
    def leg(f, x, y, w, h):
        if y >= 9: return jitter("#0d0b10", rng, 2)
        return jitter("#17131c", rng, 3)
    paint(img, HEAD, head); paint(img, HAT, hat); paint(img, BODY, body)
    paint(img, RARM, arm); paint(img, LARM, arm); paint(img, RLEG, leg); paint(img, LLEG, leg)
    return img

def werewolf_skin():
    rng = random.Random(33)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    fur = "#6a5d52"
    def head(f, x, y, w, h):
        if f == "front":
            if y == 2 and x in (1, 2): return "#17120f"
            if y == 2 and x in (5, 6): return "#17120f"
            if y == 3 and x in (1, 2, 5, 6): return "#f2c400"
            if y == 3 and x in (2, 5): return "#fff3a0"
            if 4 <= y <= 7 and 2 <= x <= 5:
                if y == 4 and x in (3, 4): return "#17120f"
                if y == 6 and x in (2, 5): return "#ffffff"
                if y == 6: return "#2a1a18"
                return jitter("#9a8b7a", rng, 6)
        return jitter(fur, rng, 10)
    def hat(f, x, y, w, h):
        c = jitter("#4a4038", rng, 8)
        if f == "top": return c if rng.random() < 0.7 else None
        if f in ("left", "right"): return c if y >= 4 and rng.random() < 0.8 else None
        if f == "front": return c if (x in (0, 7) and y >= 3) or (y == 0 and rng.random() < 0.6) else None
        if f == "back": return c if y >= 4 else None
        return None
    def body(f, x, y, w, h):
        if f == "front" and 2 <= x <= 5 and y <= 8: return jitter("#8d7f70", rng, 8)
        return jitter(fur, rng, 10)
    def arm(f, x, y, w, h):
        if y == 11 and (x + y) % 2 == 0: return "#e8e0d0"
        if y >= 9: return jitter("#4a4038", rng, 8)
        return jitter(fur, rng, 10)
    def leg(f, x, y, w, h):
        edge = 5 + ((x * 7 + y) % 3)
        if y < edge: return jitter("#3a3a48", rng, 4)
        if y == 11: return "#2a2420"
        return jitter(fur, rng, 10)
    paint(img, HEAD, head); paint(img, HAT, hat); paint(img, BODY, body)
    paint(img, RARM, arm); paint(img, LARM, arm); paint(img, RLEG, leg); paint(img, LLEG, leg)
    return img

# ------------------------------------------------------------------ SONS (sintetizados)
SR = 44100
rng_np = np.random.default_rng(5)
def T(d): return np.linspace(0, d, int(SR * d), endpoint=False)
def ph(f): return 2 * np.pi * np.cumsum(f) / SR
def saw(f): return 2 * ((ph(f) / (2 * np.pi)) % 1.0) - 1
def noise(n): return rng_np.uniform(-1, 1, n)
def envelope(n, a, r):
    e = np.ones(n); na, nr = int(SR * a), int(SR * r)
    if na: e[:na] = np.linspace(0, 1, na)
    if nr: e[-nr:] = np.linspace(1, 0, nr) ** 1.5
    return e
def sound(name, x, af=None):
    x = x / (np.max(np.abs(x)) + 1e-9) * 0.85
    path = os.path.join(A, "sounds", name + ".ogg")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with tempfile.TemporaryDirectory() as td:
        wav = os.path.join(td, "t.wav")
        with wave.open(wav, "wb") as w:
            w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
            w.writeframes((x * 32767).astype("<i2").tobytes())
        cmd = ["ffmpeg", "-y", "-loglevel", "error", "-i", wav]
        if af: cmd += ["-af", af]
        subprocess.run(cmd + ["-ac", "1", "-c:a", "libvorbis", "-q:a", "5", path], check=True)

def build_sounds():
    t = T(1.6); n = len(t)
    sound("entity/vampire/ambient", (noise(n) * (0.5 + 0.5 * np.sin(2 * np.pi * 0.9 * t)) * 0.6 + saw(110 - 15 * t) * 0.12) * envelope(n, .25, .6),
          "highpass=f=900,lowpass=f=9000,aecho=0.8:0.6:70:0.25")
    t = T(0.5); n = len(t)
    f = 900 - 500 * t / 0.5 + 25 * np.sin(2 * np.pi * 30 * t)
    sound("entity/vampire/hurt", (saw(f) * 0.6 + noise(n) * 0.3) * envelope(n, .01, .25), "highpass=f=200,aecho=0.8:0.6:40:0.3")
    t = T(1.4); n = len(t)
    f = 700 * np.exp(-1.7 * t) + 90
    sound("entity/vampire/death", (saw(f) * (0.6 + 0.4 * np.sin(2 * np.pi * 14 * t)) + noise(n) * 0.25 * t) * envelope(n, .01, .6), "aecho=0.8:0.7:90:0.35,lowpass=f=7000")
    t = T(0.6); n = len(t)
    f = 1400 * np.exp(-4.2 * t) + 120
    sound("entity/vampire/blink", (np.sin(ph(f)) * 0.6 + noise(n) * 0.5 * np.exp(-5 * t)) * envelope(n, .005, .3), "aecho=0.8:0.7:60:0.4")
    t = T(0.35); n = len(t)
    sound("player/vampire_bite", noise(n) * np.exp(-14 * t) * 0.7 + np.sin(ph(np.full(n, 70.0) * np.exp(-4 * t))) * np.exp(-9 * t), "lowpass=f=2500,aecho=0.7:0.5:30:0.2")
    t = T(1.5); n = len(t)
    am = 0.55 + 0.45 * np.sin(2 * np.pi * 28 * t)
    sound("entity/werewolf/ambient", (saw(np.full(n, 65.0) + 6 * np.sin(2 * np.pi * 5 * t)) * am + noise(n) * 0.25) * envelope(n, .2, .5), "lowpass=f=900,aecho=0.8:0.6:50:0.25")
    t = T(0.5); n = len(t)
    f = 520 - 220 * t / 0.5 + 10 * np.sin(2 * np.pi * 22 * t)
    sound("entity/werewolf/hurt", (np.sin(ph(f)) + 0.5 * np.sin(ph(2 * f)) + 0.25 * np.sin(ph(3 * f))) * envelope(n, .01, .2) + noise(n) * 0.05, "aecho=0.8:0.6:50:0.3")
    t = T(1.4); n = len(t)
    f = 420 * np.exp(-1.4 * t) + 80 + 6 * np.sin(2 * np.pi * 6 * t)
    sound("entity/werewolf/death", (np.sin(ph(f)) + 0.5 * np.sin(ph(2 * f)) + 0.2 * saw(f)) * envelope(n, .02, .6), "aecho=0.8:0.7:120:0.35")
    t = T(3.2); n = len(t)
    f = np.where(t < 1.2, 280 + 240 * np.clip(t / 1.2, 0, 1) ** 0.8, np.where(t < 2.1, 520 - 20 * (t - 1.2), 502 - 190 * ((t - 2.1) / 1.1) ** 1.2))
    f = f + (12 * np.sin(2 * np.pi * 5.5 * t)) * np.clip(t - 0.8, 0, 1)
    wave_ = np.sin(ph(f)) + 0.5 * np.sin(ph(2 * f)) + 0.25 * np.sin(ph(3 * f)) + 0.08 * noise(n)
    sound("entity/werewolf/howl", wave_ * envelope(n, .3, 1.0), "aecho=0.8:0.8:300|600:0.35|0.2,lowpass=f=5000")

# ------------------------------------------------------------------ JSON
def item_model(name, parent="minecraft:item/generated"):
    wjson(os.path.join(A, "models", "item", name + ".json"), {"parent": parent, "textures": {"layer0": "nightbound:item/" + name}})

def build_json():
    for n in ("silver_ingot", "raw_silver", "blood_vial", "vampire_fang", "werewolf_fur"): item_model(n)
    item_model("silver_sword", "minecraft:item/handheld"); item_model("wooden_stake", "minecraft:item/handheld")
    for n in ("vampire", "werewolf"): wjson(os.path.join(A, "models", "item", n + "_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
    wjson(os.path.join(A, "blockstates", "silver_ore.json"), {"variants": {"": {"model": "nightbound:block/silver_ore"}}})
    wjson(os.path.join(A, "models", "block", "silver_ore.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": "nightbound:block/silver_ore"}})
    wjson(os.path.join(A, "models", "item", "silver_ore.json"), {"parent": "nightbound:block/silver_ore"})

    sounds = {}
    for key, f in [("entity.vampire.ambient", "entity/vampire/ambient"), ("entity.vampire.hurt", "entity/vampire/hurt"),
                   ("entity.vampire.death", "entity/vampire/death"), ("entity.vampire.blink", "entity/vampire/blink"),
                   ("player.vampire_bite", "player/vampire_bite"), ("entity.werewolf.ambient", "entity/werewolf/ambient"),
                   ("entity.werewolf.hurt", "entity/werewolf/hurt"), ("entity.werewolf.death", "entity/werewolf/death"),
                   ("entity.werewolf.howl", "entity/werewolf/howl")]:
        sounds[key] = {"sounds": ["nightbound:" + f], "subtitle": "subtitles.nightbound." + key}
    wjson(os.path.join(A, "sounds.json"), sounds)

    ing = lambda i: {"item": i}
    wjson(os.path.join(D, "recipe", "silver_sword.json"), {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": ["S", "S", "T"],
          "key": {"S": ing("nightbound:silver_ingot"), "T": ing("minecraft:stick")}, "result": {"id": "nightbound:silver_sword", "count": 1}})
    wjson(os.path.join(D, "recipe", "wooden_stake.json"), {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": ["F", "S", "S"],
          "key": {"F": ing("minecraft:flint"), "S": ing("minecraft:stick")}, "result": {"id": "nightbound:wooden_stake", "count": 2}})
    wjson(os.path.join(D, "recipe", "blood_vial.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [ing("minecraft:glass_bottle"), ing("nightbound:vampire_fang")], "result": {"id": "nightbound:blood_vial", "count": 1}})
    for kind, t in (("smelting", 200), ("blasting", 100)):
        wjson(os.path.join(D, "recipe", f"silver_ingot_from_{kind}.json"), {"type": "minecraft:" + kind, "category": "misc",
              "ingredient": [ing("nightbound:raw_silver"), ing("nightbound:silver_ore")], "result": {"id": "nightbound:silver_ingot"}, "experience": 0.7, "cookingtime": t})

    wjson(os.path.join(D, "loot_table", "blocks", "silver_ore.json"), {"type": "minecraft:block", "pools": [{"bonus_rolls": 0.0, "rolls": 1.0, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "conditions": [{"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}], "name": "nightbound:silver_ore"},
        {"type": "minecraft:item", "functions": [{"enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops", "function": "minecraft:apply_bonus"}, {"function": "minecraft:explosion_decay"}], "name": "nightbound:raw_silver"}]}]}],
        "random_sequence": "nightbound:blocks/silver_ore"})
    loot = lambda item, mn, mx, extra=None: {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": item, "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": mn, "max": mx}},
        {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}]}],
        "conditions": extra or []}
    chance = lambda p: [{"condition": "minecraft:random_chance", "chance": p}]
    wjson(os.path.join(D, "loot_table", "entities", "vampire.json"), {"type": "minecraft:entity", "pools": [loot("nightbound:vampire_fang", 0, 1), loot("nightbound:blood_vial", 1, 1, chance(0.25))]})
    wjson(os.path.join(D, "loot_table", "entities", "werewolf.json"), {"type": "minecraft:entity", "pools": [loot("nightbound:werewolf_fur", 1, 2), loot("minecraft:bone", 0, 2)]})

    wjson(os.path.join(D, "worldgen", "configured_feature", "silver_ore.json"), {"type": "minecraft:ore", "config": {"discard_chance_on_air_exposure": 0.0, "size": 8, "targets": [
        {"state": {"Name": "nightbound:silver_ore"}, "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"}},
        {"state": {"Name": "nightbound:silver_ore"}, "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"}}]}})
    wjson(os.path.join(D, "worldgen", "placed_feature", "silver_ore.json"), {"feature": "nightbound:silver_ore", "placement": [
        {"type": "minecraft:count", "count": 6}, {"type": "minecraft:in_square"},
        {"type": "minecraft:height_range", "height": {"type": "minecraft:trapezoid", "min_inclusive": {"absolute": -48}, "max_inclusive": {"absolute": 48}}}, {"type": "minecraft:biome"}]})
    wjson(os.path.join(MC, "tags", "block", "mineable", "pickaxe.json"), {"values": ["nightbound:silver_ore"]})
    wjson(os.path.join(MC, "tags", "block", "needs_stone_tool.json"), {"values": ["nightbound:silver_ore"]})
    wjson(os.path.join(MC, "tags", "item", "swords.json"), {"values": ["nightbound:silver_sword"]})

    en = {
        "itemGroup.nightbound": "Nightbound", "key.nightbound.sheet": "Open Character Sheet", "key.categories.nightbound": "Nightbound",
        "block.nightbound.silver_ore": "Silver Ore", "item.nightbound.silver_ingot": "Silver Ingot", "item.nightbound.raw_silver": "Raw Silver",
        "item.nightbound.silver_sword": "Silver Sword", "item.nightbound.wooden_stake": "Wooden Stake", "item.nightbound.blood_vial": "Blood Vial",
        "item.nightbound.vampire_fang": "Vampire Fang", "item.nightbound.werewolf_fur": "Werewolf Fur",
        "item.nightbound.vampire_spawn_egg": "Vampire Spawn Egg", "item.nightbound.werewolf_spawn_egg": "Werewolf Spawn Egg",
        "entity.nightbound.vampire": "Vampire", "entity.nightbound.werewolf": "Werewolf",
        "tooltip.nightbound.silver_sword": "Burns and weakens vampires and werewolves.",
        "tooltip.nightbound.wooden_stake": "Finishes a vampire below 35% health.",
        "tooltip.nightbound.blood_vial": "Right-click. Vampires restore blood; others get sick.",
        "race.nightbound.human": "Human", "race.nightbound.vampire": "Vampire", "race.nightbound.werewolf": "Werewolf", "race.nightbound.hunter": "Hunter",
        "screen.nightbound.sheet": "Character Sheet", "screen.nightbound.race": "Origin: %s", "screen.nightbound.blood": "Blood: %s / 100",
        "perk.nightbound.vampire": "Night vision, strength and speed while fed. Burns in sunlight. Drains blood over time. Sneak + empty hand on a creature to bite.",
        "perk.nightbound.werewolf": "At night: strength, speed, jump and resistance (stronger under a full moon).",
        "perk.nightbound.hunter": "Hunter's Instinct highlights nearby creatures of the night. Immune to curses.",
        "perk.nightbound.human": "No gifts, no curses. But the night is full of teeth.",
        "msg.nightbound.born_vampire": "You were born with pale blood. The sun is no longer your friend...",
        "msg.nightbound.born_werewolf": "The moon calls to something wild inside you...",
        "msg.nightbound.turned_vampire": "You were bitten. Your heart slows... you are now a Vampire.",
        "msg.nightbound.turned_werewolf": "You were mauled. The curse takes hold... you are now a Werewolf.",
        "msg.nightbound.race_set": "Origin set to %s.", "msg.nightbound.blood_set": "Blood set to %s.",
        "subtitles.nightbound.entity.vampire.ambient": "Vampire hisses", "subtitles.nightbound.entity.vampire.hurt": "Vampire hurts",
        "subtitles.nightbound.entity.vampire.death": "Vampire dies", "subtitles.nightbound.entity.vampire.blink": "Vampire blinks",
        "subtitles.nightbound.player.vampire_bite": "Fangs bite", "subtitles.nightbound.entity.werewolf.ambient": "Werewolf growls",
        "subtitles.nightbound.entity.werewolf.hurt": "Werewolf yelps", "subtitles.nightbound.entity.werewolf.death": "Werewolf dies",
        "subtitles.nightbound.entity.werewolf.howl": "Werewolf howls",
    }
    pt = dict(en); pt.update({
        "itemGroup.nightbound": "Nightbound", "key.nightbound.sheet": "Abrir Ficha", "block.nightbound.silver_ore": "Minério de Prata",
        "item.nightbound.silver_ingot": "Barra de Prata", "item.nightbound.raw_silver": "Prata Bruta", "item.nightbound.silver_sword": "Espada de Prata",
        "item.nightbound.wooden_stake": "Estaca de Madeira", "item.nightbound.blood_vial": "Frasco de Sangue", "item.nightbound.vampire_fang": "Presa de Vampiro",
        "item.nightbound.werewolf_fur": "Pelo de Lobisomem", "item.nightbound.vampire_spawn_egg": "Ovo de Vampiro", "item.nightbound.werewolf_spawn_egg": "Ovo de Lobisomem",
        "entity.nightbound.vampire": "Vampiro", "entity.nightbound.werewolf": "Lobisomem",
        "tooltip.nightbound.silver_sword": "Queima e enfraquece vampiros e lobisomens.", "tooltip.nightbound.wooden_stake": "Finaliza um vampiro abaixo de 35% de vida.",
        "tooltip.nightbound.blood_vial": "Botão direito. Vampiros recuperam sangue; os demais passam mal.",
        "race.nightbound.human": "Humano", "race.nightbound.vampire": "Vampiro", "race.nightbound.werewolf": "Lobisomem", "race.nightbound.hunter": "Caçador",
        "screen.nightbound.sheet": "Ficha do Personagem", "screen.nightbound.race": "Origem: %s", "screen.nightbound.blood": "Sangue: %s / 100",
        "perk.nightbound.vampire": "Visão noturna, força e velocidade enquanto alimentado. Queima ao sol. O sangue se esgota com o tempo. Agachado + mão vazia em uma criatura = mordida.",
        "perk.nightbound.werewolf": "À noite: força, velocidade, pulo e resistência (mais forte na lua cheia).",
        "perk.nightbound.hunter": "O Instinto de Caçador destaca criaturas da noite por perto. Imune a maldições.",
        "perk.nightbound.human": "Sem dons, sem maldições. Mas a noite está cheia de dentes.",
        "msg.nightbound.born_vampire": "Você nasceu com o sangue pálido. O sol já não é seu amigo...",
        "msg.nightbound.born_werewolf": "A lua chama algo selvagem dentro de você...",
        "msg.nightbound.turned_vampire": "Você foi mordido. Seu coração desacelera... agora você é um Vampiro.",
        "msg.nightbound.turned_werewolf": "Você foi dilacerado. A maldição toma conta... agora você é um Lobisomem.",
        "msg.nightbound.race_set": "Origem definida para %s.", "msg.nightbound.blood_set": "Sangue definido para %s.",
    })
    sk = {
        "blood_economy": ("Blood Economy", "Blood drains 40% slower.", "Economia de Sangue", "O sangue se esgota 40% mais devagar."),
        "sanguine_bite": ("Sanguine Bite", "Bites restore more blood and heal you.", "Mordida Sanguínea", "Mordidas restauram mais sangue e curam você."),
        "sun_resistance": ("Sun Resistance", "Sunlight burns for less time and drains less blood.", "Resistência ao Sol", "O sol queima por menos tempo e drena menos sangue."),
        "daywalker": ("Daywalker", "ADVANCED. Sunlight no longer harms you at all. Helmets never protect you.", "Caminhante Diurno", "AVANÇADA. O sol não te machuca mais. Capacetes nunca protegem."),
        "feral_claws": ("Feral Claws", "+1 Strength level at night.", "Garras Ferais", "+1 nível de Força à noite."),
        "thick_hide": ("Thick Hide", "Extra Resistance at night.", "Couro Grosso", "Resistência extra à noite."),
        "moon_bond": ("Moon Bond", "ADVANCED. Your gifts also work (weaker) during the day.", "Elo Lunar", "AVANÇADA. Seus dons também funcionam (mais fracos) de dia."),
        "keen_eyes": ("Keen Eyes", "Hunter's Instinct range doubled.", "Olhos Aguçados", "Alcance do Instinto de Caçador dobrado."),
        "silver_mastery": ("Silver Mastery", "ADVANCED. Silver weapons deal +2 extra damage.", "Maestria em Prata", "AVANÇADA. Armas de prata causam +2 de dano extra."),
    }
    for k, (en_n, en_d, pt_n, pt_d) in sk.items():
        en["skill.nightbound." + k] = en_n; en["skill.nightbound." + k + ".desc"] = en_d
        pt["skill.nightbound." + k] = pt_n; pt["skill.nightbound." + k + ".desc"] = pt_d
    en.update({"msg.nightbound.points": "+%s skill point(s)", "screen.nightbound.points": "Skill points: %s", "skill.nightbound.requires": "Requires: %s"})
    pt.update({"msg.nightbound.points": "+%s ponto(s) de habilidade", "screen.nightbound.points": "Pontos: %s", "skill.nightbound.requires": "Requer: %s"})
    wjson(os.path.join(A, "lang", "en_us.json"), en)
    wjson(os.path.join(A, "lang", "pt_br.json"), pt)

if __name__ == "__main__":
    build_items()
    save(vampire_skin(), "entity", "vampire.png")
    save(werewolf_skin(), "entity", "werewolf.png")
    build_sounds()
    build_json()
    print("ok")
