#!/usr/bin/env python3
"""Importa as faixas da seleção oficial do capítulo 1 (Python 3 + FFmpeg).
Execute na raiz do repositório: python scripts/importar_trilha.py
Não altera o Git, não substitui trilhas existentes e não baixa faixas não CC0.
"""
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urljoin, urlparse, unquote
from urllib.request import Request, urlopen
import argparse
import hashlib
import json
import shutil
import subprocess
import tempfile
import zipfile

BASE = "https://opengameart.org/content/"
TRACKS = [
    ("music_01_neutral", "exploration-theme", "Exploration Theme", "Cleyton Kauffman"),
    ("music_02_insulators", "kokopellis-labyrinth-theme", "Kokopelli's Labyrinth Theme", "Cleyton Kauffman"),
    ("music_03_crossroads", "ancient-mysteries", "Ancient Mysteries", "sperrylion"),
    ("music_04_coulomb", "revelation-0", "Revelation", ""),
    ("music_05_field", "hard-dungeon", "Hard Dungeon", "MintoDog"),
    ("music_06_ruins", "great-labyrinthorchestral-dungeon-music", "Great Labyrinth", "MintoDog"),
    ("music_07_boss", "boss-battle-theme", "Boss Battle Theme", "Cleyton Kauffman"),
    ("music_08_ending", "a-new-day", "A New Day", ""),
    ("music_prologue", "prologue-theme", "Prologue Theme", ""),
    ("music_machine", "quantum-stone", "Quantum Stone", ""),
    ("music_battle", "chiptune-battle-music", "Chiptune Battle Music", ""),
    ("music_chamber", "jrpg-end-dungeon", "JRPG - End Dungeon", ""),
    ("music_victory", "victory", "Victory", ""),
]
EXTENSIONS = {".mp3", ".ogg", ".wav", ".flac", ".m4a", ".zip"}
AUDIO = EXTENSIONS - {".zip"}
OUTPUT = Path(__file__).resolve().parents[1] / "src/main/resources/audio"
LIMIT = 100 * 1024 * 1024


class Links(HTMLParser):
    def __init__(self):
        super().__init__()
        self.hrefs = []
        self.text = []

    def handle_starttag(self, tag, attrs):
        if tag == "a":
            href = dict(attrs).get("href")
            if href:
                self.hrefs.append(href)

    def handle_data(self, data):
        self.text.append(data)


def get(url):
    req = Request(url, headers={"User-Agent": "AlemDoEquilibrioSoundtrackImporter/1.0"})
    with urlopen(req, timeout=60) as response:
        data = response.read(LIMIT + 1)
    if len(data) > LIMIT:
        raise ValueError("Arquivo excede 100 MB")
    return data


def ext(name):
    return Path(unquote(urlparse(name).path)).suffix.lower()


def name_of(url):
    return unquote(urlparse(url).path.rsplit("/", 1)[-1])


def score(name):
    name = name.lower()
    return (("loop" in name and "nonloop" not in name and "non-loop" not in name),
            {".mp3": 5, ".ogg": 4, ".wav": 3, ".flac": 2, ".m4a": 1, ".zip": 0}.get(ext(name), -1))


def pick(names):
    return sorted(set(names), key=lambda n: (score(n), n), reverse=True)[0]


def import_track(track, tmp):
    dest, slug, title, author = track
    page = BASE + slug
    parser = Links()
    parser.feed(get(page).decode("utf-8", errors="replace"))
    # Exige link explícito para a licença CC0. Não aceita apenas a descrição
    # de uma coleção ou um resultado de busca.
    if not any("creativecommons.org/publicdomain/zero/1.0" in h.lower()
               for h in parser.hrefs):
        raise ValueError("Não foi possível confirmar CC0 na página")
    candidates = []
    for href in parser.hrefs:
        url = urljoin(page, href)
        parts = urlparse(url)
        if (parts.scheme == "https" and
                parts.hostname in {"opengameart.org", "www.opengameart.org", "lpc.opengameart.org"} and
                "/sites/default/files/" in parts.path and ext(url) in EXTENSIONS):
            candidates.append(url)
    if not candidates:
        raise ValueError("Nenhum arquivo de áudio disponível na página")
    source = pick(candidates)
    downloaded = tmp / ("original" + ext(source))
    downloaded.write_bytes(get(source))
    audio = downloaded
    entry = None
    if ext(source) == ".zip":
        with zipfile.ZipFile(downloaded) as z:
            files = [i.filename for i in z.infolist()
                     if not i.is_dir() and i.file_size <= LIMIT
                     and ext(i.filename) in AUDIO and not i.filename.startswith("__MACOSX/")]
            if not files:
                raise ValueError("ZIP sem áudio compatível")
            entry = pick(files)
            audio = tmp / ("track" + ext(entry))
            audio.write_bytes(z.read(entry))
    target = OUTPUT / (dest + ".mp3")
    converted = tmp / "converted.mp3"
    subprocess.run(["ffmpeg", "-nostdin", "-hide_banner", "-loglevel", "error",
                    "-y", "-i", str(audio), "-vn", "-map_metadata", "-1",
                    "-c:a", "libmp3lame", "-b:a", "160k", "-ar", "44100",
                    "-ac", "2", str(converted)], check=True)
    if converted.stat().st_size < 1000:
        raise ValueError("Áudio inválido ou vazio")
    shutil.copyfile(converted, target)
    return {"file": target.name, "title": title, "author": author or "Ver página original",
            "page": page, "source": source, "zip_entry": entry,
            "license": "https://creativecommons.org/publicdomain/zero/1.0/",
            "sha256": hashlib.sha256(target.read_bytes()).hexdigest()}


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--force", action="store_true", help="Reimporta faixas já existentes")
    args = ap.parse_args()
    if not shutil.which("ffmpeg"):
        ap.error("FFmpeg não encontrado no PATH")
    OUTPUT.mkdir(parents=True, exist_ok=True)
    manifest = OUTPUT / "soundtrack-sources.json"
    records = {}
    if manifest.exists():
        records = {r["file"]: r for r in json.loads(manifest.read_text(encoding="utf-8"))}
    failures = []
    for track in TRACKS:
        dest = track[0] + ".mp3"
        if (OUTPUT / dest).exists() and not args.force:
            print("Já existe:", dest)
            continue
        try:
            with tempfile.TemporaryDirectory() as folder:
                records[dest] = import_track(track, Path(folder))
            print("Importado:", dest)
        except Exception as error:
            print("FALHA:", dest, "-", error)
            failures.append(dest)
    manifest.write_text(json.dumps(list(records.values()), ensure_ascii=False, indent=2) + "\n",
                        encoding="utf-8")
    print("Arquivos presentes:", sum((OUTPUT / (t[0] + ".mp3")).is_file() for t in TRACKS),
          "/", len(TRACKS))
    if failures:
        raise SystemExit("Não importados: " + ", ".join(failures))


if __name__ == "__main__":
    main()
