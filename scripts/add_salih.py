#!/usr/bin/env python3
"""Hz. Sâlih'e ayrı kart açar (bir kerelik düzeltme).

صَالِح Kur'an'da 74 kez geçer; 9'u peygamber adıdır (A'râf 73, 75, 77; Hûd 61, 62, 66, 89; Şuarâ 142;
Neml 45). Deste hepsini "salih, iyi" kartında sayıyordu. Diğer peygamber adları gibi (هُود, لُوط…) bu 9
geçiş ayrı bir "Özel isim" kartına alınır:
- "salih, iyi" kartının sıklığı 74'ten 65'e iner, Şuarâ 142 örneğinin yerine Câsiye 15 gelir,
  Müfredat'taki "Sâlih, peygamber adıdır" cümlesi yeni karta geçer. GUID'i değişmez, ilerleme korunur.
- Bütün kartların sırası sıklığa göre yeniden hesaplanır.

Kullanım: python3 scripts/add_salih.py            (data/kelimeler.apkg'yi yerinde günceller)
Sonra:    python3 scripts/apply_tr_highlights.py; python3 scripts/build_deck.py
"""

import hashlib
import re
import shutil
import sqlite3
import sys
import tempfile
import time
import zipfile

from merge_feminine import APKG, EXCLUDE, F, source_of, split_examples, verse_length

SALIH = "OPhK}SClYg"      # صَالِحٌ: salih, iyi
HUD = "hu6_iB=1/a"        # هُودٌ: yeni kart aynı not tipinde ve destede olsun diye örnek alınır
GUID = "Slh#Nb:9pQ"
JOIN = "\u200d\u200d"
EXAMPLES = ["Şuarâ 26/142", "Neml 27/45", "Hûd 11/62", "Hûd 11/66", "Hûd 11/89", "A'râf 7/75", "A'râf 7/77", "A'râf 7/73", "Hûd 11/61"]
NAME = re.compile(r"صَٰلِح[\u064b-\u0652]?ا?")
TAGS = re.compile(r"<[^>]+>")
MUF_AR = " … وصَالِحٌ: اسم للنّبيّ عليه السلام. قال تعالى: يا صالِحُ قَدْ كُنْتَ فِينا مَرْجُوًّا"
MUF_TR = " … Sâlih, (bir) peygamber aleyhisselâmın adıdır. Yüce Allah buyurdu: «Ey Sâlih! Sen bundan önce aramızda kendisinden umut beslenen biriydin»."


def example(blocks, source):
    """Ayeti destedeki başka bir örnekten alır; vurguyu صَالِح kelimesine taşır."""
    block = blocks[source].replace(JOIN, "")
    verse = TAGS.sub("", re.search(r'<div class="ar q">(.*?)</div>', block, re.S).group(1))
    meaning = TAGS.sub("", re.search(r'<div class="tr">(.*?)<span class="src">', block, re.S).group(1))
    found = NAME.findall(verse)
    if len(found) != 1:
        sys.exit(f"{source}: ayette صَالِح {len(found)} kez bulundu")
    marked = NAME.sub(lambda m: f'<span class="hl">{m.group(0)}</span>', verse).replace('يَٰ<span', f'يَٰ{JOIN}<span')
    return (f'<div class="ex"><div class="ar q">{marked}</div>'
            f'<div class="tr">{meaning}<span class="src">({source})</span></div></div>')


def main():
    from pathlib import Path
    work = Path(tempfile.mkdtemp())
    with zipfile.ZipFile(APKG) as archive:
        archive.extractall(work)
        names = archive.namelist()
    db = sqlite3.connect(work / "collection.anki2")
    if db.execute("select 1 from notes where guid = ?", (GUID,)).fetchone():
        sys.exit("Hz. Sâlih kartı zaten var.")
    notes = {nid: flds.split("\x1f") for nid, flds in db.execute("select id, flds from notes")}
    by_guid = dict(db.execute("select guid, id from notes"))
    blocks = {}
    for fields in notes.values():
        for block in split_examples(fields[F["Ornekler"]]):
            blocks.setdefault(source_of(block), block)

    good = notes[by_guid[SALIH]]
    if good[F["Siklik"]] != "74" or MUF_AR not in good[F["MufAr"]] or MUF_TR not in good[F["MufTr"]].replace("&#x27;", "'"):
        sys.exit("صَالِح kartı beklenen hâlde değil.")
    good[F["Siklik"]] = "65"
    good[F["MufAr"]] = good[F["MufAr"]].replace(MUF_AR, "")
    good[F["MufTr"]] = good[F["MufTr"]].replace(MUF_TR, "")
    kept = [e for e in split_examples(good[F["Ornekler"]]) if source_of(e) != "Şuarâ 26/142"]
    kept.append(example(blocks, "Câsiye 45/15"))
    good[F["Ornekler"]] = "".join(sorted(kept, key=verse_length))

    note = [""] * len(F)
    note[F["Kelime"]], note[F["Harekeli"]] = "صالح", "صَالِحٌ"
    note[F["Tur"]] = note[F["Tip"]] = "Özel isim"
    note[F["Anlam"]] = "Sâlih (a.s.), Semûd kavmine gönderilen peygamber"
    note[F["Kok"]], note[F["Siklik"]] = "ص ل ح", "9"
    note[F["Ornekler"]] = "".join(sorted((example(blocks, s) for s in EXAMPLES), key=verse_length))
    note[F["MufAr"]], note[F["MufTr"]] = MUF_AR.lstrip(" …"), MUF_TR.lstrip(" …")

    now = int(time.time())
    nid, cid = max(notes) + 1000, db.execute("select max(id) from cards").fetchone()[0] + 1000
    old_rank = {n: int(f[F["Sira"]]) for n, f in notes.items()}
    notes[nid] = note
    old_rank[nid] = len(notes)  # aynı sıklıktakilerin sonuna
    order = sorted(notes, key=lambda n: (-int(notes[n][F["Siklik"]] or 0), old_rank[n]))
    new_rank = {n: i for i, n in enumerate(order, 1)}
    for n in order:
        notes[n][F["Sira"]] = str(new_rank[n])

    with db:
        checksum = int(hashlib.sha1("صالح".encode()).hexdigest()[:8], 16)
        db.execute("insert into notes select ?, ?, mid, ?, -1, tags, '', ?, ?, 0, '' from notes where guid = ?",
                   (nid, GUID, now, "صالح", checksum, HUD))
        db.execute("insert into cards select ?, ?, did, 0, ?, -1, 0, 0, ?, 0, 0, 0, 0, 0, 0, 0, 0, '' from cards where nid = ?",
                   (cid, nid, now, new_rank[nid], by_guid[HUD]))
        db.executemany("update notes set flds = ?, mod = ?, usn = -1 where id = ?",
                       [("\x1f".join(f), now, n) for n, f in notes.items() if n in (nid, by_guid[SALIH]) or old_rank[n] != new_rank[n]])
        db.executemany("update cards set due = ? where nid = ? and type = 0", [(new_rank[n], n) for n in order])
    db.execute("VACUUM")
    db.close()

    rank_map = {str(old_rank[n]): str(new_rank[n]) for n in order if n != nid}
    lines = []
    for line in EXCLUDE.read_text(encoding="utf-8").splitlines():
        head, sep, comment = line.partition("#")
        if head.strip() in rank_map:
            line = f"{rank_map[head.strip()]:<5} {sep}{comment}".rstrip()
        lines.append(line)
    EXCLUDE.write_text("\n".join(lines) + "\n", encoding="utf-8")

    tmp = work / "kelimeler.apkg"
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as archive:
        for name in names:
            archive.write(work / name, name)
    shutil.copy(tmp, APKG)
    print(f"Hz. Sâlih kartı eklendi: sıra {new_rank[nid]}; صَالِح (iyi) {old_rank[by_guid[SALIH]]} → {new_rank[by_guid[SALIH]]}; {len(notes)} kart")


if __name__ == "__main__":
    main()
