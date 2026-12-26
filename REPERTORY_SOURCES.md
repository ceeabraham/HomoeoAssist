# Offline repertory sources

`app/src/main/assets/repertory_offline.db.bin` is a derived, read-only SQLite database bundled with HomoeoAssist. It is copied to app-private storage on first use and is never downloaded at runtime. The `.bin` suffix is intentional: it contains gzip bytes without triggering Android's special `.gz` asset handling.

## Upstream and attribution

Data structure and JSON compilation: [drsamonline/homoeopathic-materia-medica-repertory-json](https://github.com/drsamonline/homoeopathic-materia-medica-repertory-json), compiled by Dr Sohil Momin. The upstream README describes the compiled public-domain datasets as CC0 1.0 and requests credit to both the source authors and compiler. The original books are historical public-domain works.

Included books:

- James Tyler Kent — *Repertory of the Homoeopathic Materia Medica* (1897)
- Calvin B. Knerr — *Repertory to Hering's Guiding Symptoms of our Materia Medica* (1896)
- William D. Gentry — *The Concordance Repertory* (1893)
- Constantine Lippe — *Repertory to the More Characteristic Symptoms* (1879)
- Homoeopathic Medical Society of the State of Pennsylvania — *Repertory to Hering's Condensed Materia Medica* (1889)
- C. M. F. von Boenninghausen / Timothy Field Allen — *Therapeutic Pocket Book* (1891)
- J. Bryant — *A Pocket Manual, or Repertory of Homoeopathic Medicine* (1851)
- William A. Allen — *Repertory to the Symptoms of Intermittent Fever* (1883)
- Edmund J. Lee — *Repertory of the Characteristic Symptoms* (1889; Mind and Head fragment)
- Alfred Pulford — *Repertory of the Symptoms of Rheumatism* (1898)
- A. W. Holcomb — *Repertory of Sensations as if* (1890)
- F. Humphreys — *A Complete Repertory of the Diseases of the Sexual System* (1860)
- J. H. Kimball — *A Repertory of Gonorrhoea* (1888)
- Samuel Worcester — *Repertory to the Modalities* (1880)
- Olin M. Drake — *Repertory of Foot-sweat* (1894)
- Constantine Hering — *Index to the Remedies for Ague*

The database contains 171,241 deduplicated rubrics and 349,605 conservatively resolved remedy links across these 16 sources. Counts describe the bundled subset, not the complete original books.

## Exclusions and processing

- `repertorium-publicum-2008` is excluded because upstream licenses it under GPL v3, not CC0.
- `clarke-clinical-1900` and `jahr-repertory-1847` are excluded because upstream marks their extractions as damaged.
- Empty/obvious OCR fragments and rubrics without a conservatively resolved remedy are omitted.
- Remedy links with conflicting abbreviations across sources are omitted instead of choosing a mapping by guesswork.
- Grades are preserved only when present in the source; missing grades remain null.
- Source titles, authors, quality notes and source URLs are stored in the database `sources` table.

## Regeneration

Clone the upstream repository, then run:

```bash
python3 tools/build_repertory_database.py \
  --source-dir /path/to/homoeopathic-materia-medica-repertory-json/repertory \
  --output app/src/main/assets/repertory_offline.db.bin
```

The builder uses only Python's standard library. Increase the Android database filename version when replacing the asset so existing installations do not reuse an older copied database.

## Clinical limitation

These are historical reference texts, not modern clinical validation or treatment recommendations. OCR and extraction errors remain possible. Dr. Eahma displays the source and matched rubric so a qualified homeopath can verify them. The doctor makes the final diagnosis and prescription decision.
