# Verified lesson model manifest (format v1)

The app imports a curator-authored JSON document through
`LessonModelAssetManifestImporter.importFrom(profileId, input)`.

The importer does not search for or infer models. It rejects empty manifests,
duplicate IDs, non-HTTPS sources, non-GLB MIME types, missing SHA-256/size,
uncleared redistribution rights, and entries without an exact EPUB locator or
PDF page. The referenced book must already be assigned to the selected,
locked student profile.

Example structure (illustrative schema only; values are not real assets):

```json
{
  "manifest": {
    "formatVersion": 1,
    "catalogId": "lesson-model-assets"
  },
  "assets": [
    {
      "assetId": "curated-model-id",
      "bookId": "existing-profile-book-id",
      "lessonId": "verified-lesson-id",
      "lessonTitle": "Verified lesson title",
      "pageIndex": 12,
      "locatorHref": null,
      "sourceUrl": "https://verified-host.example/model.glb",
      "sizeBytes": 12345,
      "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
      "mimeType": "model/gltf-binary",
      "rightsStatus": "redistribution_allowed",
      "rightsEvidenceUrl": "https://verified-host.example/license",
      "attribution": "Creator name and required CC BY 4.0 credit"
    }
  ]
}
```

The example is deliberately non-deployable placeholder data. Never copy it into
the production catalog. A curator must independently verify the source bytes,
SHA-256, exact lesson/page mapping, and license evidence and required creator attribution before preparing a
real manifest. The app verifies downloaded bytes and GLB structure; it does not
independently adjudicate the legal meaning of a license page.
