# ADR 0001: Multi-Image Selection via Photo Picker and Share Intents

- **Status:** Accepted
- **Date:** 2027-01-01
- **Release:** v2.1.0

## Context

Prior to v2.1, gallery selection used `ActivityResultContracts.GetMultipleContents()`. While it technically allowed selecting multiple images without requesting storage permissions, it frequently opened the system DocumentsUI file picker instead of a photo gallery. Users could not easily browse albums, drag-to-select, or see selection order numbers at a glance.

The project enforces a strict **offline-first, minimal-permission** principle (`AGENTS.md`):
- No `INTERNET` permission or external services.
- Avoid broad media/storage permissions when system contracts can provide the same workflow safely.

We needed a faster multi-image selection experience that preserves the minimal-permission model and works across `minSdk = 24` through `targetSdk = 35`.

## Decision

Combine two permission-free system entry points in `MainActivity`:

1. **Android Photo Picker (`ActivityResultContracts.PickMultipleVisualMedia`)**
   - Replaces `GetMultipleContents()` when tapping the **Gallery** button.
   - Launched with `PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)`.
   - Gives users an album-aware visual picker with numbered multi-select and preserves tap order (important for PDF page ordering), while automatically falling back to the system picker on older devices without Photo Picker support.

2. **Incoming Share Intents (`ACTION_SEND_MULTIPLE` and `ACTION_SEND`)**
   - Registered in `AndroidManifest.xml` with `mimeType="image/*"`.
   - Allows users to leverage their preferred Gallery or Photos app (including drag-to-select and date/album batch selection) and share directly into Image to PDF.
   - `ACTION_SEND` is also supported alongside `ACTION_SEND_MULTIPLE` so sharing a single photo from a gallery does not unexpectedly hide the app from the share sheet.
   - `MainActivity` uses `android:launchMode="singleTask"` with `onNewIntent()` so incoming shares append to the active image list instead of spawning a duplicate activity instance with an empty state.
   - `onCreate()` guards `handleIncomingIntent(intent)` with `if (savedInstanceState == null)` to avoid re-adding shared URIs on configuration changes (e.g., dark mode or font scale updates).
   - URI extras are read via `IntentCompat` (`EXTRA_STREAM`) with a `ClipData` fallback for compatibility across Android 7.0–15 (`minSdk = 24` to `targetSdk = 35`).

## Alternatives Considered

### In-app Gallery Picker via `MediaStore`
- **Pros:** Full control over drag-to-select, range selection, and "select all in album" for very large batches (e.g., 200+ book pages).
- **Cons:** Requires runtime permissions (`READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`, and `READ_MEDIA_VISUAL_USER_SELECTED` handling on Android 14+), significantly increases UI/permission complexity, and departs from the minimal-permission design.

### Folder Selection via SAF (`OpenDocumentTree`)
- **Pros:** Permission-free, can import hundreds of pre-organized scanned pages in one tap and sort by filename.
- **Cons:** Only convenient when images are already grouped inside a dedicated directory. Can be added later as an optional complementary action for bulk book-scanning workflows.

## Consequences

- **Positive:**
  - Zero new permissions declared in `AndroidManifest.xml`.
  - Faster, more intuitive in-app picking with numbered page order via `PickMultipleVisualMedia`.
  - Users can drag-to-select in any gallery app and share straight into Image to PDF, appending onto their current session.
  - Small code footprint with clean compatibility across API 24–35.
- **Trade-offs:**
  - System Photo Picker enforces a per-pick maximum (`MediaStore.getPickImagesMaxLimit()`, typically 100 images on Android 13+). Users can still add more than that in subsequent picks because selections append to the current list.
  - Shared URIs rely on temporary read permissions granted to the activity task; cross-process-kill session persistence is out of scope for this change.
  - Bulk book-scanning features (camera batch mode, persistent drafts, drag-and-drop reordering, SAF folder import) remain candidates for future iterations.
