"""Build src/main/resources/data.sql from the aptechko MariaDB dump (db_dump.sql).

Pharmacies, prices, cities, stores and opening hours come from the dump; medicines and ingredients are defined below.

The dump stores each pharmacy's listings as free text and its `medicine_id` link is always NULL,
so products are matched by name: brand words must match, variant words must not, and the pack size
parsed from the title must equal the expected one. Per pharmacy the most recent listing wins.

usage: python3 tools/extract_from_dump.py ../db_dump.sql tools/out
       cp tools/out/data.sql src/main/resources/data.sql
"""
import sys, os, re, csv, statistics

ESC = {'0': '\0', 'n': '\n', 'r': '\r', 't': '\t', 'Z': '\x1a', 'b': '\b'}

def parse_values(s, i=0):
    """Yield tuples from a 'VALUES (...),(...);' body starting at index i."""
    n = len(s)
    while i < n:
        while i < n and s[i] != '(':
            if s[i] == ';':
                return
            i += 1
        if i >= n:
            return
        i += 1
        row = []
        while True:
            c = s[i]
            if c == "'":
                i += 1
                buf = []
                while True:
                    c = s[i]
                    if c == '\\':
                        nx = s[i + 1]
                        buf.append(ESC.get(nx, nx))
                        i += 2
                    elif c == "'":
                        if i + 1 < n and s[i + 1] == "'":
                            buf.append("'"); i += 2
                        else:
                            i += 1
                            break
                    else:
                        j = i
                        while s[j] not in "\\'":
                            j += 1
                        buf.append(s[i:j]); i = j
                row.append(''.join(buf))
            else:
                j = i
                while s[j] not in ',)':
                    j += 1
                tok = s[i:j].strip()
                row.append(None if tok == 'NULL' else tok)
                i = j
            if s[i] == ',':
                i += 1
                continue
            if s[i] == ')':
                i += 1
                break
        yield row

def rows(path, tables):
    """Yield (table, row) for INSERT statements of the given tables."""
    current = None
    with open(path, encoding='utf-8', errors='replace') as f:
        stmt = None
        for line in f:
            if stmt is not None:
                stmt.append(line)
                if line.rstrip().endswith(';'):
                    body = ''.join(stmt)
                    for r in parse_values(body):
                        yield current, r
                    stmt = None
                continue
            if line.startswith('INSERT INTO `'):
                name = line[13:line.index('`', 13)]
                if name in tables:
                    current = name
                    stmt = [line[line.index('VALUES') + 6:]]
                    if line.rstrip().endswith(';'):
                        for r in parse_values(''.join(stmt)):
                            yield current, r
                        stmt = None

I = re.I

# Active ingredients (hand-written from the products' composition; the dump has no ingredient table)
INGREDIENTS = [
    (1, 'acetylsalicylic acid', 'ацетилсалицилова киселина'),
    (2, 'ascorbic acid (vitamin C)', 'аскорбинова киселина (витамин C)'),
    (3, 'metamizole sodium', 'метамизол натрий'),
    (4, 'caffeine', 'кофеин'),
    (5, 'thiamine (vitamin B1)', 'тиамин (витамин B1)'),
    (6, 'paracetamol', 'парацетамол'),
    (7, 'ibuprofen', 'ибупрофен'),
    (8, 'drotaverine', 'дротаверин'),
    (9, 'amylmetacresol', 'амилметакрезол'),
    (10, 'dichlorobenzyl alcohol', 'дихлоробензилов алкохол'),
    (11, 'phenylephrine', 'фенилефрин'),
]

# id, english name, bulgarian name, ingredient ids, strength, form, pack size, manufacturer,
# include patterns (all must match), exclude pattern
PRODUCTS = [
    (1, 'Aspirin Ultra', 'Аспирин Ултра', (1,), '500 mg', 'coated tablets', 20, 'Bayer',
     [r'aspirin|аспирин', r'ultra|ултра'], r'complex|комплекс|protect|протект'),
    (2, 'Aspirin C', 'Аспирин C', (1, 2), '400 mg / 240 mg', 'effervescent tablets', 10, 'Bayer',
     [r'aspirin|аспирин', r'(?<!\w)[cсц](?!\w)|витамин\s*[cсц]'], r'forte|форте|complex|комплекс|protect|протект|ultra|ултра'),
    (3, 'Aspirin Protect', 'Аспирин Протект', (1,), '100 mg', 'gastro-resistant tablets', 40, 'Bayer',
     [r'aspirin|аспирин', r'protect|протект'], None),
    (4, 'Benalgin', 'Беналгин', (3, 4, 5), '500 mg', 'tablets', 20, 'Teva',
     [r'benalgin|беналгин'], r'rapid|рапид|саше|sach'),
    (5, 'Analgin', 'Аналгин', (3,), '500 mg', 'tablets', 20, 'Sopharma',
     [r'analgin|аналгин'], r'benalgin|беналгин|chin|хин|max|макс|капки|drops|(?<!\w)sol|(?<!\w)сол|разтвор|амп|деца|kids|кидс'),
    (6, 'Paracetamol Sopharma', 'Парацетамол Софарма', (6,), '500 mg', 'tablets', 20, 'Sopharma',
     [r'paracetamol|парацетамол', r'sopharma|софарма|(?<!\w)сф(?!\w)'], r'сироп|syrup|ефервес|effervesc|паракофдал|coldrex'),
    (7, 'Nurofen Forte', 'Нурофен Форте', (7,), '400 mg', 'coated tablets', 12, 'Reckitt Benckiser',
     [r'nurofen|нурофен', r'forte|форте'], r'express|експрес|фемина|femina|rapid|рапид|junior|капс|caps'),
    (8, 'No-Spa', 'Но-Шпа', (8,), '40 mg', 'tablets', 24, 'Sanofi',
     [r'no-?\s?spa|но-?\s?шпа'], r'comfort|комфорт|max|макс'),
    (9, 'Strepsils Honey & Lemon', 'Стрепсилс Мед и Лимон', (9, 10), '0.6 mg / 1.2 mg', 'lozenges', 24, 'Reckitt Benckiser',
     [r'strepsils|стрепсилс', r'мед|honey', r'лимон|lemon'], r'intensiv|интензив|спрей|spray'),
    (10, 'Coldrex MaxGrip Lemon', 'Колдрекс МаксГрип Лимон', (6, 11, 2), '1000 mg / 10 mg / 40 mg', 'powder sachets', 10, 'Perrigo',
     [r'coldrex|колдрекс|кодлрекс', r'max\s*-?grip|макс\s*-?грип', r'lemon|лимон'], r'горск|forest'),
]
COMPILED = [(p, [re.compile(x, I) for x in p[8]], re.compile(p[9], I) if p[9] else None) for p in PRODUCTS]

COUNT_RES = [
    # "x 20", "х20", "*20", "Х 24" (Latin/Cyrillic x) not followed by a unit
    re.compile(r'[xхXХ*]\s*(\d{1,3})(?![\d.,])(?!\s*(?:мг|mg|мл|ml|г(?!\w)|g(?!\w)|гр|%))', I),
    # "20 табл", "20бр", "20 броя", "20 tablets", "20s", "10 сашета", "24 табл за смучене"
    re.compile(r'(?<![\d.,/])(\d{1,3})\s*(?:бр|табл|таб|тб|tabl|tablets|еф|eff|саше|sach|пастил|lozenges|s(?!\w))', I),
]

def pack_counts(name):
    return {int(m.group(1)) for rx in COUNT_RES for m in rx.finditer(name)}

def match(name):
    for p, incs, exc in COMPILED:
        if all(rx.search(name) for rx in incs) and not (exc and exc.search(name)):
            if pack_counts(name) == {p[6]}:
                return p
    return None

def site(url):
    url = url.strip().rstrip('/')
    if not url.startswith('http'):
        url = 'https://' + url
    return url

# Bulgarian -> Latin (official streamlined system), for cities whose English name is missing in the dump
TRANSLIT = dict(zip('абвгдежзийклмнопрстуфхцчшщъьюя',
                    ['a', 'b', 'v', 'g', 'd', 'e', 'zh', 'z', 'i', 'y', 'k', 'l', 'm', 'n', 'o', 'p', 'r', 's',
                     't', 'u', 'f', 'h', 'ts', 'ch', 'sh', 'sht', 'a', 'y', 'yu', 'ya']))

def latin(bg):
    out = ''.join(TRANSLIT.get(c.lower(), c) for c in bg)
    return ' '.join(w[:1].upper() + w[1:] for w in out.split())

def city_name(r):
    en = (r[4] or '').strip()
    return ' '.join(w[:1].upper() + w[1:] for w in en.split()) if en else latin(r[1].strip())

def hhmm(t):
    return t[:5]  # '08:00:00.000000' -> '08:00'

def q(v):
    if v is None:
        return 'NULL'
    if isinstance(v, (int, float)):
        return str(v)
    return "'" + str(v).replace("'", "''") + "'"

def main(dump, out_dir):
    pharmacies = {}
    best = {}  # (pharmacy_id, product_id) -> row
    cities, stores, hours = {}, {}, []
    for table, r in rows(dump, {'pharmacy', 'pharmacy_medicine', 'city', 'pharmacy_store', 'working_time'}):
        if table == 'pharmacy':
            pharmacies[int(r[0])] = r
            continue
        if table == 'city':
            cities[int(r[0])] = r
            continue
        if table == 'pharmacy_store':
            stores[int(r[0])] = r
            continue
        if table == 'working_time':
            hours.append(r)
            continue
        if r[28] != 'A' or r[2] is None or r[25] is None:
            continue
        name = ' '.join(r[1].split())
        p = match(name)
        if not p:
            continue
        rec = dict(pharmacy_id=int(r[25]), medicine_id=p[0], name=name, price=float(r[2]),
                   old_price=float(r[3]) if r[3] else None, available=1 if r[11] in (None, '1') else 0,
                   url=r[15], updated=r[19][:19])
        key = (rec['pharmacy_id'], p[0])
        cur = best.get(key)
        # keep the most recently scraped listing, cheaper one on ties
        if cur is None or (rec['updated'], -rec['price']) > (cur['updated'], -cur['price']):
            best[key] = rec

    # drop price outliers (mis-matched listings): outside 0.5x .. 2x of the product median
    by_med = {}
    for rec in best.values():
        by_med.setdefault(rec['medicine_id'], []).append(rec)
    kept, dropped = [], []
    for mid, recs in by_med.items():
        med = statistics.median(x['price'] for x in recs)
        for x in recs:
            (kept if 0.5 * med <= x['price'] <= 2 * med else dropped).append(x)
    kept.sort(key=lambda x: (x['medicine_id'], x['price']))

    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, 'matches.tsv'), 'w', newline='') as f:
        w = csv.writer(f, delimiter='\t')
        for x in kept:
            w.writerow(['KEEP', x['medicine_id'], x['pharmacy_id'], x['price'], x['name']])
        for x in dropped:
            w.writerow(['DROP', x['medicine_id'], x['pharmacy_id'], x['price'], x['name']])

    used = sorted({x['pharmacy_id'] for x in kept})
    with open(os.path.join(out_dir, 'data.sql'), 'w') as f:
        f.write('-- Generated from db_dump.sql (aptechko.bg scrape, August 2024) by tools/extract_from_dump.py\n\n')
        for pid in used:
            r = pharmacies[pid]
            f.write(f"INSERT OR IGNORE INTO pharmacy (id, name, name_bg, website) VALUES "
                    f"({pid}, {q(r[1])}, {q(r[10])}, {q(site(r[2]))});\n")
        f.write('\n')
        for iid, name, name_bg in INGREDIENTS:
            f.write(f"INSERT OR IGNORE INTO ingredient (id, name, name_bg) VALUES ({iid}, {q(name)}, {q(name_bg)});\n")
        f.write('\n')
        for p in PRODUCTS:
            f.write(f"INSERT OR IGNORE INTO medicine (id, name, name_bg, strength, form, pack_size, manufacturer) VALUES "
                    f"({p[0]}, {q(p[1])}, {q(p[2])}, {q(p[4])}, {q(p[5])}, {p[6]}, {q(p[7])});\n")
        f.write('\n')
        for p in PRODUCTS:
            for iid in p[3]:
                f.write(f"INSERT OR IGNORE INTO medicine_ingredient (medicine_id, ingredient_id) VALUES ({p[0]}, {iid});\n")
        f.write('\n')
        for i, x in enumerate(kept, 1):
            f.write(f"INSERT OR IGNORE INTO price (id, pharmacy_id, medicine_id, price, old_price, currency, available, listing_name, product_url, scraped_at) VALUES "
                    f"({i}, {x['pharmacy_id']}, {x['medicine_id']}, {x['price']:.2f}, {q(None if x['old_price'] is None else round(x['old_price'], 2))}, 'BGN', "
                    f"{x['available']}, {q(x['name'])}, {q(x['url'])}, {q(x['updated'])});\n")
        # physical stores of the pharmacies above, their cities and opening hours
        our_stores = sorted((s for s in stores.values() if s[14] and int(s[14]) in used and s[7]),
                            key=lambda s: int(s[0]))
        store_ids = {int(s[0]) for s in our_stores}
        city_ids = sorted({int(s[7]) for s in our_stores})
        f.write('\n')
        for cid in city_ids:
            r = cities[cid]
            f.write(f"INSERT OR IGNORE INTO city (id, name, name_bg) VALUES ({cid}, {q(city_name(r))}, {q(r[1].strip())});\n")
        f.write('\n')
        for s in our_stores:
            address = ' '.join((s[9] or s[5] or '').split())
            phone = ' '.join((s[4] or '').split()) or None
            f.write(f"INSERT OR IGNORE INTO store (id, pharmacy_id, city_id, address, phone, latitude, longitude) VALUES "
                    f"({s[0]}, {s[14]}, {s[7]}, {q(address)}, {q(phone)}, {s[10]}, {s[11]});\n")
        f.write('\n')
        our_hours = sorted((h for h in hours if h[8] and int(h[8]) in store_ids), key=lambda h: (int(h[8]), int(h[5])))
        for i, h in enumerate(our_hours, 1):
            # dump: 0 = Monday ... 6 = Sunday; here ISO 1 = Monday ... 7 = Sunday (same as java.time.DayOfWeek)
            f.write(f"INSERT OR IGNORE INTO working_hours (id, store_id, day_of_week, opens_at, closes_at) VALUES "
                    f"({i}, {h[8]}, {int(h[5]) + 1}, {q(hhmm(h[6]))}, {q(hhmm(h[7]))});\n")
    print(f'pharmacies={len(used)} prices={len(kept)} dropped_outliers={len(dropped)} '
          f'cities={len(city_ids)} stores={len(our_stores)} working_hours={len(our_hours)}')
    for p in PRODUCTS:
        ps = [x['price'] for x in kept if x['medicine_id'] == p[0]]
        if ps:
            print(f'{p[0]:>2} {p[1]:<26} n={len(ps):>3} min={min(ps):6.2f} median={statistics.median(ps):6.2f} max={max(ps):6.2f}')
        else:
            print(f'{p[0]:>2} {p[1]:<26} n=  0')

if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
