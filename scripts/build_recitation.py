#!/usr/bin/env python3
"""Alafasy kıraatinin kelime zamanlarını uygulamanın okuduğu küçük metin dosyasına dönüştürür.

Kaynak: quran-align (Collin Fair, CC BY 4.0), Alafasy_128kbps kaydı; Hugging Face'teki quranlab/quran-audio
derlemesinin `mishary-alafasy` tablosundan okunur:
  https://huggingface.co/datasets/quranlab/quran-audio/resolve/main/mishary-alafasy/train-00000-of-00001.parquet

Çıktı data/kiraat-zamanlari.txt; her satır bir ayet: `sure:ayet a b c …`. Sayılar sırayla kelimelerin başladığı
andır, saniyenin yüzde biri cinsinden ve bir öncekine göre fark olarak (dosya küçük kalsın diye). `-`: kaynak o
kelimeyi ayıramamış. Ses dosyaları depoya konmaz, uygulama dinlenen ayeti everyayah.com'dan indirir.

Kullanım: pip install pyarrow; python3 scripts/build_recitation.py train-00000-of-00001.parquet
"""

import argparse
import gzip
import json
import re
import sqlite3
import tempfile
from pathlib import Path

import pyarrow.parquet as pq

HEADER = """\
# Mishary Rashid Alafasy kıraatinde kelimelerin başlangıç anları (scripts/build_recitation.py üretir).
# Kaynak: quran-align, Collin Fair, https://github.com/cpfair/quran-align, CC BY 4.0; biçimi değiştirildi.
"""


def deck_word_counts(deck):
    """Destedeki örnek ayetlerin kelime sayıları: (sure, ayet) → sayı."""
    counts = {}
    with tempfile.NamedTemporaryFile(suffix=".db") as file:
        file.write(gzip.decompress(deck.read_bytes()))
        file.flush()
        db = sqlite3.connect(file.name)
        for (details,) in db.execute("SELECT details FROM words"):
            for example in json.loads(details).get("examples", []):
                match = re.search(r"(\d+)/(\d+)$", example.get("source", ""))
                if match:
                    counts[int(match[1]), int(match[2])] = len(example["ar"].split(" "))
        db.close()
    return counts


def encode(segments):
    items, previous = [], 0
    for segment in segments:
        items += ["-"] * (segment["word_start"] - len(items))
        start = round(segment["start_ms"] / 10)
        items.append(str(start - previous))
        previous = start
    return " ".join(items)


def main():
    data = Path(__file__).resolve().parent.parent / "data"
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("source", type=Path)
    args = parser.parse_args()

    counts = deck_word_counts(data / "deck.db.gz")
    lines, skipped = [], []
    rows = pq.read_table(args.source, columns=["surah", "ayah", "segments"]).to_pylist()
    for row in sorted(rows, key=lambda r: (r["surah"], r["ayah"])):
        verse, segments = (row["surah"], row["ayah"]), row["segments"] or []
        # Kelime sırası metnimize uymuyorsa yanlış kelimeyi göstermektense hiç gösterilmez.
        if not segments or segments[-1]["word_end"] > counts.get(verse, segments[-1]["word_end"]):
            skipped.append("%d:%d" % verse)
            continue
        lines.append("%d:%d %s\n" % (*verse, encode(segments)))
    (data / "kiraat-zamanlari.txt").write_text(HEADER + "".join(lines), encoding="utf-8")
    print(f"{len(lines)} ayet yazıldı; atlanan: {', '.join(skipped) or 'yok'}")


if __name__ == "__main__":
    main()
