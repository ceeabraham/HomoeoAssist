import argparse
import csv
import gzip
import html
import json
import re
import sqlite3
from collections import defaultdict
from pathlib import Path

SOURCE_REPOSITORY = "https://github.com/drsamonline/homoeopathic-materia-medica-repertory-json"
ASSET_NAME = "repertory_offline.db.bin"
EXCLUDED_SOURCES = {
    "clarke-clinical-1900": "damaged OCR and citation splitting",
    "jahr-repertory-1847": "damaged OCR and incomplete extraction",
    "repertorium-publicum-2008": "GPL v3; not included in the CC0 dataset",
}


def normalize(value):
    return re.sub(r"[^a-z0-9]", "", str(value or "").lower())


def clean_text(value):
    return " ".join(html.unescape(str(value or "")).split())


def plausible_text(value):
    text = clean_text(value)
    if len(text) < 3 or len(text) > 500:
        return False
    letters = sum(character.isalpha() for character in text)
    return letters / max(1, len(text)) >= 0.45


def sections(document):
    if isinstance(document.get("sections"), list):
        return document["sections"]
    if isinstance(document.get("chapters"), list):
        return document["chapters"]
    if isinstance(document.get("section"), dict):
        return [document["section"]]
    return []


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


def source_files(path):
    if path.is_file():
        return [path], read_json(path)
    index = read_json(path / "index.json")
    entries = index.get("chapters") or index.get("sections") or []
    files = [path / entry["file"] for entry in entries if entry.get("file") and (path / entry["file"]).exists()]
    if not files:
        files = sorted(item for item in path.glob("*.json") if item.name != "index.json")
    return files, index


def load_vocabulary(source_root):
    master_path = source_root.parent / "pipeline" / "remedy_master.csv"
    aliases_path = source_root.parent / "pipeline" / "remedy_aliases.csv"
    canonical = {}
    alias_candidates = defaultdict(set)

    def add_canonical_name(name):
        name = clean_text(name)
        if not name:
            return name
        key = normalize(name)
        canonical.setdefault(key, name)
        return canonical[key]

    with master_path.open(newline="", encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            name = add_canonical_name(row.get("name"))
            if name:
                alias_candidates[normalize(row.get("abbrev"))].add(name)
    with aliases_path.open(newline="", encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            name = add_canonical_name(row.get("name"))
            if name:
                alias_candidates[normalize(row.get("abbrev"))].add(name)
    for path in source_root.rglob("*.json"):
        if "repertorium-publicum-2008" in path.parts or path.stem in EXCLUDED_SOURCES:
            continue
        try:
            document = read_json(path)
        except (OSError, ValueError):
            continue
        for abbreviation, entry in (document.get("remedy_index") or {}).items():
            if not isinstance(entry, dict) or not entry.get("resolved") or not entry.get("name"):
                continue
            raw_name = clean_text(entry["name"])
            name = canonical.get(normalize(raw_name), raw_name)
            if name:
                alias_candidates[normalize(abbreviation)].add(name)
    ambiguous = {key for key, values in alias_candidates.items() if len(values) > 1}
    aliases = {
        key: next(iter(values))
        for key, values in alias_candidates.items()
        if len(values) == 1 and normalize(next(iter(values))) in canonical
    }
    return canonical, aliases, ambiguous


def resolve_remedy(remedy, source_index, canonical, aliases, ambiguous):
    name = clean_text(remedy.get("name"))
    abbreviation = clean_text(remedy.get("abbrev"))
    abbreviation_key = normalize(abbreviation)
    if abbreviation_key and abbreviation_key in ambiguous:
        return None
    if abbreviation_key and abbreviation_key in aliases:
        return aliases[abbreviation_key]
    if abbreviation:
        indexed = source_index.get(abbreviation) or source_index.get(abbreviation.strip()) or {}
        if isinstance(indexed, dict) and indexed.get("resolved") and clean_text(indexed.get("name")):
            indexed_name = clean_text(indexed["name"])
            trusted_name = canonical.get(normalize(indexed_name))
            if trusted_name:
                return trusted_name
    if name and normalize(name) in canonical:
        return canonical[normalize(name)]
    return None


def source_paths(source_root):
    for path in sorted(source_root.iterdir()):
        if path.name in EXCLUDED_SOURCES or path.name == "repertorium-publicum-2008":
            continue
        if path.is_dir() and path.name in {"kent-1897", "gentry-concordance-1893", "knerr-1896", "lippe-repertory-1879"}:
            yield path
        elif path.is_file() and path.suffix == ".json":
            yield path


def create_schema(connection):
    connection.executescript(
        """
        CREATE TABLE metadata (key TEXT PRIMARY KEY, value TEXT NOT NULL);
        CREATE TABLE sources (
            id TEXT PRIMARY KEY,
            title TEXT NOT NULL,
            author TEXT,
            year INTEGER,
            license TEXT NOT NULL,
            quality TEXT,
            quality_note TEXT,
            source_url TEXT NOT NULL,
            rubric_count INTEGER NOT NULL,
            remedy_link_count INTEGER NOT NULL
        );
        CREATE TABLE remedies (
            id INTEGER PRIMARY KEY,
            name TEXT NOT NULL UNIQUE
        );
        CREATE TABLE rubrics (
            id INTEGER PRIMARY KEY,
            source_id TEXT NOT NULL,
            source_rubric_id TEXT,
            section TEXT NOT NULL,
            parent TEXT,
            text TEXT NOT NULL
        );
        CREATE TABLE rubric_remedies (
            rubric_id INTEGER NOT NULL,
            remedy_id INTEGER NOT NULL,
            grade INTEGER,
            polarity TEXT,
            abbrev TEXT,
            position INTEGER NOT NULL,
            PRIMARY KEY (rubric_id, remedy_id, position)
        );
        CREATE VIRTUAL TABLE rubrics_fts USING fts5(
            text,
            section,
            parent,
            source_id,
            content = 'rubrics',
            content_rowid = 'id',
            tokenize = 'unicode61'
        );
        """
    )


def validate_database(connection):
    integrity = connection.execute("PRAGMA integrity_check").fetchone()[0]
    if integrity != "ok":
        raise ValueError(f"SQLite integrity check failed: {integrity}")
    excluded = connection.execute(
        "SELECT COUNT(*) FROM sources WHERE id LIKE '%publicum%' OR id LIKE '%clarke%' OR id LIKE '%jahr%'"
    ).fetchone()[0]
    if excluded:
        raise ValueError("An excluded source was written to the repertory database")
    invalid_grades = connection.execute(
        "SELECT COUNT(*) FROM rubric_remedies WHERE grade IS NOT NULL AND grade NOT IN (1, 2, 3)"
    ).fetchone()[0]
    if invalid_grades:
        raise ValueError("Invalid remedy grades were written")
    empty_names = connection.execute(
        "SELECT COUNT(*) FROM remedies WHERE name IS NULL OR TRIM(name) = ''"
    ).fetchone()[0]
    if empty_names:
        raise ValueError("Empty remedy names were written")
    rubric_count = connection.execute("SELECT COUNT(*) FROM rubrics").fetchone()[0]
    fts_count = connection.execute("SELECT COUNT(*) FROM rubrics_fts").fetchone()[0]
    if rubric_count != fts_count:
        raise ValueError("FTS index and rubric counts differ")


def build_database(source_root, output_path):
    catalog = {book["id"]: book for book in read_json(source_root.parent / "catalog.json")["books"]}
    canonical, aliases, ambiguous = load_vocabulary(source_root)
    connection = sqlite3.connect(output_path)
    connection.execute("PRAGMA journal_mode = OFF")
    connection.execute("PRAGMA synchronous = OFF")
    create_schema(connection)
    connection.execute("INSERT INTO metadata VALUES ('format_version', '1')")
    connection.execute("INSERT INTO metadata VALUES ('source_repository', ?)", (SOURCE_REPOSITORY,))
    connection.execute("INSERT INTO metadata VALUES ('license_note', 'CC0 compiled public-domain sources; see source credits and quality notes')")
    remedy_ids = {}
    total_rubrics = 0
    total_links = 0
    for path in source_paths(source_root):
        files, index_document = source_files(path)
        book = index_document.get("book") or {}
        source_id = clean_text(book.get("id")) or path.stem
        if source_id in EXCLUDED_SOURCES or "publicum" in source_id.lower():
            continue
        source_index = index_document.get("remedy_index") or {}
        catalog_entry = catalog.get(source_id, {})
        seen_rubrics = set()
        source_rubrics = 0
        source_links = 0
        with connection:
            for file_path in files:
                document = read_json(file_path)
                book = book or document.get("book") or {}
                file_index = document.get("remedy_index") or source_index
                for section in sections(document):
                    section_title = clean_text(section.get("title")) or "General"
                    rubrics = section.get("rubrics")
                    if not isinstance(rubrics, list):
                        continue
                    for rubric in rubrics:
                        if not isinstance(rubric, dict) or not plausible_text(rubric.get("text")):
                            continue
                        text = clean_text(rubric.get("text"))
                        parent = clean_text(rubric.get("parent")) or clean_text(rubric.get("chapter")) or None
                        dedupe_key = (source_id, section_title, parent, text)
                        if dedupe_key in seen_rubrics:
                            continue
                        resolved = []
                        seen_remedies = set()
                        for position, remedy in enumerate(rubric.get("remedies") or []):
                            if not isinstance(remedy, dict):
                                continue
                            remedy_name = resolve_remedy(remedy, file_index, canonical, aliases, ambiguous)
                            if not remedy_name or remedy_name in seen_remedies:
                                continue
                            seen_remedies.add(remedy_name)
                            grade = remedy.get("grade")
                            if grade not in (1, 2, 3):
                                grade = None
                            resolved.append((remedy_name, grade, clean_text(remedy.get("polarity")) or None, clean_text(remedy.get("abbrev")) or None, position))
                        if not resolved:
                            continue
                        seen_rubrics.add(dedupe_key)
                        cursor = connection.execute(
                            "INSERT INTO rubrics(source_id, source_rubric_id, section, parent, text) VALUES (?, ?, ?, ?, ?)",
                            (source_id, clean_text(rubric.get("id")) or None, section_title, parent, text),
                        )
                        rubric_id = cursor.lastrowid
                        connection.execute(
                            "INSERT INTO rubrics_fts(rowid, text, section, parent, source_id) VALUES (?, ?, ?, ?, ?)",
                            (rubric_id, text, section_title, parent, source_id),
                        )
                        for remedy_name, grade, polarity, abbreviation, position in resolved:
                            if remedy_name not in remedy_ids:
                                cursor = connection.execute("INSERT INTO remedies(name) VALUES (?)", (remedy_name,))
                                remedy_ids[remedy_name] = cursor.lastrowid
                            connection.execute(
                                "INSERT INTO rubric_remedies(rubric_id, remedy_id, grade, polarity, abbrev, position) VALUES (?, ?, ?, ?, ?, ?)",
                                (rubric_id, remedy_ids[remedy_name], grade, polarity, abbreviation, position),
                            )
                            source_links += 1
                        source_rubrics += 1
        if source_rubrics:
            title = clean_text(book.get("title")) or source_id
            author = clean_text(book.get("author")) or None
            year = book.get("year") if isinstance(book.get("year"), int) else None
            quality = catalog_entry.get("quality") or book.get("quality")
            quality_note = catalog_entry.get("quality_note") or book.get("quality_note")
            if not quality_note:
                quality_note = "Historical OCR extraction; unresolved remedy links and obvious fragments were omitted. Verify against the original text."
            if path.is_dir():
                source_url = f"{SOURCE_REPOSITORY}/tree/main/repertory/{path.name}"
            else:
                source_url = f"{SOURCE_REPOSITORY}/blob/main/repertory/{path.name}"
            connection.execute(
                "INSERT INTO sources(id, title, author, year, license, quality, quality_note, source_url, rubric_count, remedy_link_count) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                (source_id, title, author, year, "CC0 1.0 / public-domain source text", quality, quality_note, source_url, source_rubrics, source_links),
            )
            total_rubrics += source_rubrics
            total_links += source_links
            print(f"{source_id}: {source_rubrics} rubrics, {source_links} resolved remedy links")
    connection.execute(
        "CREATE INDEX rubrics_source_idx ON rubrics(source_id)"
    )
    connection.execute(
        "CREATE INDEX rubric_remedies_remedy_idx ON rubric_remedies(remedy_id)"
    )
    connection.execute(
        "CREATE INDEX remedies_name_idx ON remedies(name)"
    )
    connection.commit()
    connection.execute("INSERT OR REPLACE INTO metadata VALUES ('rubric_count', ?)", (str(total_rubrics),))
    connection.execute("INSERT OR REPLACE INTO metadata VALUES ('remedy_link_count', ?)", (str(total_links),))
    connection.commit()
    validate_database(connection)
    connection.close()
    return total_rubrics, total_links


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--source-dir", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    source_root = args.source_dir.resolve()
    output_path = args.output.resolve()
    output_path.parent.mkdir(parents=True, exist_ok=True)
    temporary_database = output_path.with_suffix(".tmp.db")
    if temporary_database.exists():
        temporary_database.unlink()
    rubrics, links = build_database(source_root, temporary_database)
    with temporary_database.open("rb") as input_file, output_path.open("wb") as raw_output:
        with gzip.GzipFile(filename="", mode="wb", fileobj=raw_output, mtime=0) as gzip_output:
            while True:
                chunk = input_file.read(1024 * 1024)
                if not chunk:
                    break
                gzip_output.write(chunk)
    temporary_database.unlink()
    print(f"Wrote {output_path} with {rubrics} rubrics and {links} resolved remedy links")


if __name__ == "__main__":
    main()
