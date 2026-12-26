# Appendix G Native migration

Source: `index.html`, appendix node `apG`.
Source-file SHA-256: `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`.

## Preserved content

- 18 independent project-design scenario cards, in source order.
- 2 source tables, preserving row and cell counts (9×4 and 19×4).
- 34 internal anchors, preserving source order and visible labels; 17 unique destination topic IDs.
- Scenario content is packaged as a gzip-compressed JSON asset and rendered through the existing Native appendix renderer.

## Navigation limitation

All 17 referenced topic IDs exist in the source HTML index, but are not yet present in the current Native topic bundle or SeedData. The appendix therefore retains each reference and displays the existing “destination not migrated” state until those topic destinations are migrated. No destination content has been fabricated.

## Validation

- `tools/validate_appendix_g.py` validates the asset identity, source-file digest, 18 cards, both table shapes, and 34 internal references.
- `AppendixGAssetTest` verifies source identity, card count/order, table structure, and reference count.
- The packaged Appendix G trace uses the verified full source-file SHA-256. Other appendices retain their existing fragment-level provenance behavior; the reader's full-file digest handling is scoped to `apG`.
