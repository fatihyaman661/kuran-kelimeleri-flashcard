"""Kelimelerin telaffuz seslerini Google Cloud Text-to-Speech ile üretir.

Kartın harekeli yazılışı (Harekeli alanı) okunur ve data/audio/ altına MP3 olarak yazılır. Dosya adı
metnin, sesin ve hızın özetidir: yazılış ya da ses değişince yeni dosya oluşur, uygulama da eski
dosyayı önbellekten kullanmaya devam etmez. data/audio/index.json hangi kartın hangi dosyayı
kullandığını tutar; scripts/build_deck.py bunu desteye ekler.

Ses modeline giden metin karttakinden biraz farklıdır (model_text): sondaki harekesiz ünsüze cezm,
baştaki vasıl elifine okunan hareke eklenir; yoksa model bu sesleri yutuyor. Kartın yazılışı değişmez.

Depodaki ilk kayıtlar kelime başına en az üç deneme arasından ölçülerek seçildi; bu betiği yeniden çalıştırmak
onları değiştirmez. Yeni eklenen kelimeler tek denemeyle üretilir, dinleyip denetlemek gerekir.

Ekler ve tek harfli edatlar (ـهُ, بِ, وَ…) tek başına anlamlı okunamadığı için seslendirilmez.

Kimlik doğrulama (biri yeter):
  GOOGLE_TTS_API_KEY=...            Cloud Console → API'ler ve Hizmetler → Kimlik bilgileri → API anahtarı
  ya da gcloud auth login            (betik `gcloud auth print-access-token` ile jeton alır;
                                      GOOGLE_CLOUD_PROJECT=<proje kimliği> de verilmeli)

Kullanım:
  python3 scripts/build_audio.py --list-voices          Arapça sesleri listeler
  python3 scripts/build_audio.py --sample               birkaç kelimeyi birkaç sesle audio-ornek/ altına yazar
  python3 scripts/build_audio.py                        eksik kelimeleri üretir (var olan dosyalara dokunmaz)
Sonra:  python3 scripts/build_deck.py
"""

import argparse
import base64
import hashlib
import html
import json
import os
import re
import sqlite3
import subprocess
import sys
import tempfile
import unicodedata
import urllib.error
import urllib.request
import zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
APKG = ROOT / "data" / "kelimeler.apkg"
AUDIO = ROOT / "data" / "audio"
INDEX = AUDIO / "index.json"
API = "https://texttospeech.googleapis.com/v1"
LANGUAGE = "ar-XA"
DEFAULT_VOICE = "ar-XA-Chirp3-HD-Algenib"
DEFAULT_RATE = 0.85
HAREKELI, SIRA = 2, 11

# Örnek için: kısa/uzun, şeddeli, tenvinli, med, hemze ve vasl elifli kelimeler.
SAMPLE_WORDS = ["اللّٰه", "رَبّ", "قَالَ", "صَابِر", "ظَالِم", "يَوْم", "مُؤْمِن", "اسْتَخْلَفَ",
                "سَمَاء", "قُرْآن", "الَّذِي", "مِنْ", "شَيْء", "أَنْزَلَ", "رَحِيم"]


def auth_headers():
    key = os.environ.get("GOOGLE_TTS_API_KEY")
    if key:
        return {"X-Goog-Api-Key": key}
    try:
        token = subprocess.run(["gcloud", "auth", "print-access-token"], capture_output=True, text=True, check=True).stdout.strip()
    except (OSError, subprocess.CalledProcessError):
        sys.exit("GOOGLE_TTS_API_KEY tanımlı değil ve gcloud ile jeton alınamadı.")
    headers = {"Authorization": f"Bearer {token}"}
    if os.environ.get("GOOGLE_CLOUD_PROJECT"):
        headers["X-Goog-User-Project"] = os.environ["GOOGLE_CLOUD_PROJECT"]
    return headers


def call(method, path, headers, body=None):
    request = urllib.request.Request(
        API + path,
        data=None if body is None else json.dumps(body).encode(),
        headers={**headers, "Content-Type": "application/json; charset=utf-8"},
        method=method,
    )
    try:
        with urllib.request.urlopen(request, timeout=60) as response:
            return json.load(response)
    except urllib.error.HTTPError as e:
        sys.exit(f"Google TTS hatası {e.code}: {e.read().decode(errors='replace')[:500]}")


def list_voices(headers):
    voices = call("GET", f"/voices?languageCode={LANGUAGE}", headers)["voices"]
    return sorted(voices, key=lambda v: v["name"])


def model_text(text):
    """Ses modeline giden metin. Lafza-i celalde (اللّٰه) elife hareke verilmez."""
    fatha, damma, kasra, sukun, shadda = "\u064e", "\u064f", "\u0650", "\u0652", "\u0651"
    vowels = set("\u064b\u064c\u064d\u064e\u064f\u0650\u0652\u0670")
    # Baştaki vasıl elifi: el- takısı fetha; fiil ve isimlerde 3. harf zammeliyse zamme, değilse kesre.
    if text[0] in "اٱ" and len(text) > 2 and text[1] not in vowels | {shadda} and not text.startswith(("اللّٰه", "اللَّه", "الله")):
        rest = text[1:]
        letters = [i for i, c in enumerate(text) if unicodedata.category(c) == "Lo"]
        if rest.startswith("ل") and not rest.startswith(("لْتَ", "لْتِ")):
            text = "ا" + fatha + rest
        elif rest.startswith("ئْ"):
            text = "إِي" + rest[2:]
        elif len(letters) > 2 and damma in text[letters[2] + 1:letters[2] + 3] and not rest.startswith(("مْر", "بْن", "سْم")):
            text = "أ" + damma + rest
        else:
            text = "إ" + rest
    # Sondaki harekesiz ünsüz: cezm (uzun ünlüyle bitenler hariç).
    i = len(text)
    while i and unicodedata.combining(text[i - 1]):
        i -= 1
    last, marks = text[i - 1], text[i:]
    long_vowel = last in "اىآ" or (not marks and (last, text[i - 2]) in (("ي", kasra), ("و", damma)))
    if not set(marks) & vowels and not long_vowel:
        text += sukun
    return text + "."


def synthesize(headers, text, voice, rate):
    body = {
        "input": {"text": model_text(text)},
        "voice": {"languageCode": LANGUAGE, "name": voice},
        "audioConfig": {"audioEncoding": "MP3", "speakingRate": rate},
    }
    return base64.b64decode(call("POST", "/text:synthesize", headers, body)["audioContent"])


def read_words():
    """(guid, sıra, harekeli) listesi, sıraya göre."""
    with tempfile.TemporaryDirectory() as work, zipfile.ZipFile(APKG) as archive:
        archive.extract("collection.anki2", work)
        db = sqlite3.connect(Path(work) / "collection.anki2")
        rows = [(guid, flds.split("\x1f")) for guid, flds in db.execute("select guid, flds from notes")]
        db.close()
    words = []
    for guid, f in rows:
        text = html.unescape(re.sub(r"<[^>]+>", "", f[HAREKELI])).strip()
        words.append((guid, int(f[SIRA]), text))
    return sorted(words, key=lambda w: w[1])


def speakable(text):
    """Ekler (ـهُ) ve tek harfli edatlar (بِ) seslendirilmez; ' / ' ile ayrılmış hâllerden ilki okunur."""
    text = text.split(" / ")[0].strip()
    letters = sum(1 for c in text if unicodedata.category(c) == "Lo")
    if "ـ" in text or letters < 2:
        return None
    return text


def file_name(text, voice, rate):
    return hashlib.sha1(f"{voice}|{rate}|{text}".encode()).hexdigest()[:16] + ".mp3"


def sample(headers, voices, rate):
    out = ROOT / "audio-ornek"
    out.mkdir(exist_ok=True)
    words = {text: rank for _, rank, text in read_words()}
    chosen = [w for w in SAMPLE_WORDS if w in words] or [t for t in list(words)[:15] if speakable(t)]
    for voice in voices:
        for text in chosen:
            path = out / f"{voice}__{words[text]:04d}_{text}.mp3"
            if not path.exists():
                path.write_bytes(synthesize(headers, text, voice, rate))
        print(f"{voice}: {len(chosen)} kelime")
    print(f"→ {out}")


def build_all(headers, voice, rate, jobs):
    AUDIO.mkdir(parents=True, exist_ok=True)
    todo, index = [], {}
    for guid, _, text in read_words():
        spoken = speakable(text)
        if spoken is None:
            continue
        name = file_name(spoken, voice, rate)
        index[guid] = name
        if not (AUDIO / name).exists():
            todo.append((spoken, name))
    todo = list(dict(todo).items())  # aynı yazılışlı kartlar tek dosyayı paylaşır
    print(f"{len(index)} kart seslendirilecek, {len(todo)} dosya üretilecek ({sum(len(t) for t, _ in todo)} karakter).")

    def work(item):
        text, name = item
        data = synthesize(headers, text, voice, rate)
        tmp = AUDIO / (name + ".part")
        tmp.write_bytes(data)
        tmp.replace(AUDIO / name)

    with ThreadPoolExecutor(jobs) as pool:
        for i, _ in enumerate(pool.map(work, todo), 1):
            if i % 200 == 0:
                print(f"  {i}/{len(todo)}")

    used = set(index.values())
    stale = [p for p in AUDIO.glob("*.mp3") if p.name not in used]
    for p in stale:
        p.unlink()
    INDEX.write_text(json.dumps(dict(sorted(index.items())), indent=0, ensure_ascii=False) + "\n", encoding="utf-8")
    size = sum(p.stat().st_size for p in AUDIO.glob("*.mp3"))
    print(f"Bitti: {len(used)} dosya, {size / 1e6:.1f} MB, {len(stale)} eski dosya silindi → {AUDIO}")


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--list-voices", action="store_true")
    parser.add_argument("--sample", action="store_true", help="örnek kelimeleri audio-ornek/ altına yazar")
    parser.add_argument("--voice", action="append", help=f"ses adı (varsayılan {DEFAULT_VOICE}); --sample ile birden çok verilebilir")
    parser.add_argument("--rate", type=float, default=DEFAULT_RATE, help=f"okuma hızı (varsayılan {DEFAULT_RATE})")
    parser.add_argument("--jobs", type=int, default=4)
    args = parser.parse_args()
    headers = auth_headers()

    if args.list_voices:
        for v in list_voices(headers):
            print(f"{v['name']:32} {v['ssmlGender']}")
        return
    if args.sample:
        voices = args.voice or [v["name"] for v in list_voices(headers) if "Wavenet" in v["name"] or "Neural2" in v["name"]]
        sample(headers, voices, args.rate)
        return
    voices = args.voice or [DEFAULT_VOICE]
    if len(voices) != 1:
        sys.exit("Bütün deste tek bir sesle üretilir.")
    build_all(headers, voices[0], args.rate, args.jobs)


if __name__ == "__main__":
    main()
