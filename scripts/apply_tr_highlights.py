"""Örneklerin Türkçe mealinde yapı kelimesinin karşılığını vurgular (data/tr-vurgu.tsv → kelimeler.apkg).

Ayette yeşil gösterilen kelimenin (بِ, مِنْ, ـهُمْ…) mealde hangi söze ya da eke denk geldiği
data/tr-vurgu.tsv'de elle işaretlenmiştir: "ellerin[de]dir" → mealde "de" vurgulanır. Betik bu
işaretleri Ornekler alanındaki <div class="tr"> içine <span class="hl"> olarak yazar; Anki'de ayetteki
vurguyla aynı renkte görünür, scripts/build_deck.py de uygulama için aralıklara çevirir.

Yeniden çalıştırmak güvenlidir: vurgusu olan meale dokunulmaz. Bir parça mealde bulunamazsa ya da
birden çok kez geçiyorsa betik durur (meal değişmiş demektir; satırı düzeltmek gerekir).

Kullanım: python3 scripts/apply_tr_highlights.py   (data/kelimeler.apkg'yi yerinde günceller)
Sonra:    python3 scripts/build_deck.py
"""

import re
import shutil
import sqlite3
import sys
import tempfile
import time
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
APKG = ROOT / "data" / "kelimeler.apkg"
MARKS = ROOT / "data" / "tr-vurgu.tsv"
ORNEKLER = 8
TR = re.compile(r'(<div class="tr">)(.*?)(<span class="src">\((.*?)\)</span>)', re.S)
BRACKET = re.compile(r"\[(.*?)\]")


def read_marks():
    marks = {}
    for line in MARKS.read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"):
            continue
        guid, source, _word, fragments = line.split("\t")
        marks[(guid, source)] = fragments.split(" | ")
    return marks


def spans(text, fragments, where):
    """Parçaların mealdeki [başlangıç, bitiş) aralıkları (Python karakter indeksleri)."""
    out = []
    for fragment in fragments:
        plain = fragment.replace("[", "").replace("]", "")
        count = text.count(plain)
        if count != 1:
            sys.exit(f"{where}: '{plain}' mealde {count} kez geçiyor → {text}")
        base = text.index(plain)
        for m in BRACKET.finditer(fragment):
            start = base + len(fragment[: m.start()].replace("[", "").replace("]", ""))
            out.append((start, start + len(m.group(1))))
    return sorted(out)


def highlight(text, ranges):
    pieces, last = [], 0
    for a, b in ranges:
        pieces.append(text[last:a] + '<span class="hl">' + text[a:b] + "</span>")
        last = b
    return "".join(pieces) + text[last:]


def main():
    marks = read_marks()
    work = Path(tempfile.mkdtemp())
    with zipfile.ZipFile(APKG) as archive:
        archive.extractall(work)
        names = archive.namelist()
    db = sqlite3.connect(work / "collection.anki2")
    notes = {guid: (nid, flds.split("\x1f")) for nid, guid, flds in db.execute("select id, guid, flds from notes")}

    used, changed = set(), {}
    for guid, (nid, fields) in notes.items():
        def replace(m):
            key = (guid, m.group(4))
            if key not in marks or 'class="hl"' in m.group(2):
                return m.group(0)
            used.add(key)
            return m.group(1) + highlight(m.group(2), spans(m.group(2), marks[key], f"{fields[2]} ({m.group(4)})")) + m.group(3)

        new = TR.sub(replace, fields[ORNEKLER])
        if new != fields[ORNEKLER]:
            fields[ORNEKLER] = new
            changed[nid] = fields

    already = 0
    for key in set(marks) - used:
        nid, fields = notes.get(key[0], (None, None))
        if fields is not None and f'<span class="src">({key[1]})</span>' in fields[ORNEKLER]:
            already += 1
        else:
            print(f"Uyarı: örnek bulunamadı (desteden çıkmış olabilir): {key[0]} {key[1]}")

    now = int(time.time())
    with db:
        db.executemany("update notes set flds = ?, mod = ?, usn = -1 where id = ?",
                       [("\x1f".join(f), now, nid) for nid, f in changed.items()])
    db.execute("VACUUM")
    db.close()

    tmp = work / "kelimeler.apkg"
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as archive:
        for name in names:
            archive.write(work / name, name)
    shutil.copy(tmp, APKG)
    print(f"{len(used)} meal vurgulandı ({len(changed)} kart), {already} zaten vurguluydu → {APKG}")


if __name__ == "__main__":
    main()
