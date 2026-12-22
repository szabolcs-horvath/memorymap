# Memory Map — Second Review Findings

Review date: 2026-12-22 · Commit: `5a16f3b` (master) · Scope: the entire repository again (code, resources, build, CI, tests, docs), plus a new pass for implicit state machines ([STATE](#state)).

This file continues [REVIEW_FINDINGS.md](REVIEW_FINDINGS.md), the first review (2026-10-24), which had grown too large. IDs carry on from there (`BUG-23` follows `BUG-22`), so an ID still names one finding across both files. Nothing here repeats a finding of the first file, or anything it records as decided, rejected or left as is. Where a finding shows that an earlier fix is incomplete, it names the earlier ID.

Severity: **Critical** › **High** › **Medium** › **Low**. Line numbers are as of the commit above; paths are under `app/src/main/java/com/szabolcshorvath/memorymap/` unless they start with `app/`, `config/`, `.github/` or are root files.
Status: ✅ fixed · 🟡 partly fixed · ❔ to verify · ⬜ open. The [index](#index) lists every finding with its status and links to it.
When a status changes, update the item's **Status** line, the marker in its heading, its row in the index and the counts above the index.

Each finding says how it was **Checked**:
- **reproduced**: a throwaway UI test or a script on the `MemoryMap_UI_Tests` emulator showed it (not committed);
- **read**: the code path was traced by reading, and library behaviour was checked in the library's sources;
- **estimated**: a number or timing that wasn't measured.

At the start of the review, the unit tests (309), Detekt, lint (0 errors) and the dependency check all passed.

| Prefix | Area |
|---|---|
| SEC | Security / privacy |
| DATA | Data loss / data integrity |
| BUG | Functional bugs |
| PERF | Performance |
| UX | User experience |
| ARCH | Structure / maintainability |
| BUILD | Build, CI, tooling |
| TEST | Test coverage |
| I18N / A11Y | Localization / accessibility |
| STATE | Implicit state machines (new in this review) |

---

## Top priorities

| # | | ID | Problem |
|---|---|---|---|
| 1 | ✅ | [BUG-23](#bug-23) | After a save, the memory pager often opens on another memory than the one just saved (reproduced). |
| 2 | ✅ | [DATA-13](#data-13) | After a restore, saving an open edit, or tapping Undo, overwrites whichever restored memory has that id. |
| 3 | ✅ | [DATA-14](#data-14) | Saving an edit undoes a missing-photo fix made meanwhile and releases the replacement's grant. |
| 4 | ✅ | [BUG-27](#bug-27) | The form stays editable during a save, and the save's end clears whatever it holds then, an edit of another memory included. |
| 5 | ✅ | [DATA-15](#data-15) | A save that finishes in the background comes back as an unsaved draft after process death; saving it again duplicates the memory. |
| 6 | ✅ | [BUG-25](#bug-25) | The media viewer loads photos it knows are missing; for a restored MediaStore URI that can be an unrelated photo of this phone. |
| 7 | ✅ | [BUG-24](#bug-24) | Saved dialogs, pickers and scroll positions inside the tabs don't survive a real process death (reproduced). |
| 8 | ✅ | [DATA-17](#data-17) | Failed automatic backups are never retried until the next change, and the only warning disappears after a day. |
| 9 | ✅ | [BUG-28](#bug-28) | Settings can stay busy for good after a rotation, or turn its buttons back on while work still runs. |
| 10 | ⬜ | [BUILD-7](#build-7) | CodeQL has failed on every run since Kotlin 2.5.0: no security scan for days, and a red check on every PR. |

---

## <a id="index"></a>Index

✅ 9 fixed · 🟡 0 partly fixed · ❔ 0 to verify · ⬜ 69 open

**SEC — Security / privacy** · 0 of 2 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ⬜ | [SEC-9](#sec-9) | Low | "Send logs" shares the names, folders and owner apps of unrelated photos without saying so |
| ⬜ | [SEC-10](#sec-10) | Low | Disconnect doesn't withdraw the app's Drive access |

**DATA — Data loss / integrity** · 4 of 12 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ✅ | [DATA-13](#data-13) | Medium | After a restore, an open edit or a pending Undo writes into whichever memory now has that id |
| ✅ | [DATA-14](#data-14) | Medium | Saving an edit writes back the media as they were when the edit opened |
| ✅ | [DATA-15](#data-15) | Medium | A save that finishes in the background comes back as a draft after process death |
| ⬜ | [DATA-16](#data-16) | Medium | After the activity is recreated, a final delete releases grants an open edit still needs |
| ✅ | [DATA-17](#data-17) | Medium | Failed automatic backups go unnoticed and aren't retried |
| ⬜ | [DATA-18](#data-18) | Low | Connecting Drive backs up nothing until the next change |
| ⬜ | [DATA-19](#data-19) | Low | The details backfill never schedules a backup |
| ⬜ | [DATA-20](#data-20) | Low | The start-up thumbnail prune can run while an Undo is still offered |
| ⬜ | [DATA-21](#data-21) | Low | Re-linking to an edited version keeps the original's pixel size and perceptual hash |
| ⬜ | [DATA-22](#data-22) | Low | Reordering photos or fragments writes whole rows and can undo a concurrent re-link |
| ⬜ | [DATA-23](#data-23) | Low | Two "Memory Map Backups" folders can appear, and one of them is then hidden |
| ⬜ | [DATA-24](#data-24) | Low | Trimming counts the automatic backups of every device on the account together |

**BUG — Functional bugs** · 5 of 26 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ✅ | [BUG-23](#bug-23) | High | The memory pager opens on the wrong memory after a save |
| ✅ | [BUG-24](#bug-24) | Medium | Saved UI state inside the tabs is lost after a real process death |
| ✅ | [BUG-25](#bug-25) | Medium | The media viewer loads every item, also those known to be missing or from another phone |
| ⬜ | [BUG-26](#bug-26) | Medium | Videos keep playing in the background, ignore audio focus and restart when the phone is turned |
| ✅ | [BUG-27](#bug-27) | Medium | The end of a save clears whatever the form holds by then |
| ✅ | [BUG-28](#bug-28) | Medium | Settings can stay busy for good, or stop looking busy while work still runs |
| ⬜ | [BUG-29](#bug-29) | Medium | A photo shown as missing stays so after a re-link or a fix that changes no row |
| ⬜ | [BUG-30](#bug-30) | Medium | The empty Add form keeps the date and time of when it was cleared |
| ⬜ | [BUG-31](#bug-31) | Low | Disconnect and Re-link crash the app when they fail |
| ⬜ | [BUG-32](#bug-32) | Low | Listing or deleting backups can crash the app |
| ⬜ | [BUG-33](#bug-33) | Low | A corrupt preferences file makes the app crash at every start |
| ⬜ | [BUG-34](#bug-34) | Low | Changing one end of a date range can move the other end |
| ⬜ | [BUG-35](#bug-35) | Low | A late location result replaces the spot the user picked meanwhile |
| ⬜ | [BUG-36](#bug-36) | Low | A place of interest tapped offline loses the name the map already gave it |
| ⬜ | [BUG-37](#bug-37) | Low | The map's quick filter keeps the day it was picked on |
| ⬜ | [BUG-38](#bug-38) | Low | The map's first view and its "fit the pins" request can use the wrong pins |
| ⬜ | [BUG-39](#bug-39) | Low | "Show on map" can leave the camera on a spot with no pin or no panel |
| ⬜ | [BUG-40](#bug-40) | Low | Messages and questions meant for one moment show much later after the activity is recreated |
| ⬜ | [BUG-41](#bug-41) | Low | Results that arrive after process death are dropped without a word |
| ⬜ | [BUG-42](#bug-42) | Low | A backup list that loads after sign-out is shown for the next account |
| ⬜ | [BUG-43](#bug-43) | Low | The colour preset editor can show or save a colour that isn't the selected preset's |
| ⬜ | [BUG-44](#bug-44) | Low | The missing-photo sheet's actions show no progress and can be lost or run twice |
| ⬜ | [BUG-45](#bug-45) | Low | Dragging a slider while a preset's colour slides in stores in-between values |
| ⬜ | [BUG-46](#bug-46) | Low | The Add form's saved state grows with every photo and can crash a very large edit |
| ⬜ | [BUG-47](#bug-47) | Low | A quick double tap opens a memory or the location picker twice |
| ⬜ | [BUG-48](#bug-48) | Low | Show on Timeline does nothing while the search hides the memory, then fires much later |

**PERF — Performance** · 0 of 3 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ⬜ | [PERF-11](#perf-11) | Medium | The start-up checks run again on every rotation, and the media-access offer with them |
| ⬜ | [PERF-12](#perf-12) | Low | Checking whether photos are missing starts one Firebase trace per photo |
| ⬜ | [PERF-13](#perf-13) | Low | The details backfill re-reads, on every start, items it can never complete |

**UX — User experience** · 0 of 11 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ⬜ | [UX-20](#ux-20) | Low | Drive failures are sorted wrongly: local errors read as "no internet", a full Google storage as "try again" |
| ⬜ | [UX-21](#ux-21) | Low | "Back up now" fails silently when Drive authorization fails |
| ⬜ | [UX-22](#ux-22) | Low | Signing in loads the backup list twice and can say access was lost before it was ever given |
| ⬜ | [UX-23](#ux-23) | Low | An empty backup list is a bare "Backups" header |
| ⬜ | [UX-24](#ux-24) | Low | With media access denied for good, "Re-link" and "Allow access" silently do nothing |
| ⬜ | [UX-25](#ux-25) | Low | The missing-photo sheet won't re-link with "selected photos" access |
| ⬜ | [UX-26](#ux-26) | Low | Turning All day on and off gives odd ranges |
| ⬜ | [UX-27](#ux-27) | Low | A fragment's own date and time start today, not at the memory's dates |
| ⬜ | [UX-28](#ux-28) | Low | OK in a date picker accepts a half-typed date without a word |
| ⬜ | [UX-29](#ux-29) | Low | Turning a fragment's own time on and off counts as an unsaved change |
| ⬜ | [UX-30](#ux-30) | Low | The memory page's photos, fragments and the presets can only be reordered by dragging |

**ARCH — Structure / maintainability** · 0 of 3 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ⬜ | [ARCH-12](#arch-12) | Low | The backup's WAL checkpoint never runs |
| ⬜ | [ARCH-13](#arch-13) | Low | Docs and comments that contradict the code |
| ⬜ | [ARCH-14](#arch-14) | Low | Dead code and duplication in the Add form and the location picker |

**BUILD — Build, CI, tooling** · 0 of 3 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ⬜ | [BUILD-7](#build-7) | Medium | CodeQL has failed on every run since Kotlin 2.5.0 |
| ⬜ | [BUILD-8](#build-8) | Low | 23 of the 29 Detekt baseline entries name code that no longer exists |
| ⬜ | [BUILD-9](#build-9) | Low | Stale ProGuard rules |

**TEST — Coverage gaps** · 0 of 4 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ⬜ | [TEST-7](#test-7) | Medium | The UI tests' process death keeps the process, so they can't see what a real one loses |
| ⬜ | [TEST-8](#test-8) | Low | The map's camera and selection logic has no unit tests |
| ⬜ | [TEST-9](#test-9) | Low | The Add form's edit requests and save interleavings, and the location picker, have no unit tests |
| ⬜ | [TEST-10](#test-10) | Low | Drive's consent flow is never tested, and one map check can never fail |

**I18N / A11Y** · 0 of 4 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ⬜ | [I18N-3](#i18n-3) | Low | Two dialogs take "Cancel" from Android instead of the app's strings |
| ⬜ | [A11Y-3](#a11y-3) | Low | Backup and restore results, progress and list problems are never announced |
| ⬜ | [A11Y-4](#a11y-4) | Low | A missing photo's tile is announced only as "Open photo" |
| ⬜ | [A11Y-5](#a11y-5) | Low | The marker colour row doesn't say whether its sliders are open |

**STATE — Implicit state machines** · 0 of 10 fixed

| | ID | Severity | Finding |
|---|---|---|---|
| ⬜ | [STATE-1](#state-1) | Medium | The Add form's save is a mode nobody can see |
| ⬜ | [STATE-2](#state-2) | Medium | Settings' "busy" is one slot shared by overlapping operations |
| ⬜ | [STATE-3](#state-3) | Medium | Memory ids are held across a restore with nothing marking the restore |
| ⬜ | [STATE-4](#state-4) | Medium | The Undo window exists only as a coroutine's local variables |
| ⬜ | [STATE-5](#state-5) | Low | Whether a photo is missing lives in a cache nobody can observe |
| ⬜ | [STATE-6](#state-6) | Low | Settings' Drive authorization purpose and backup list ownership |
| ⬜ | [STATE-7](#state-7) | Low | The map camera's mode is spread over five flags |
| ⬜ | [STATE-8](#state-8) | Low | The location picker's lookups are guarded by coordinate equality, and two sources aren't guarded at all |
| ⬜ | [STATE-9](#state-9) | Low | The colour preset editor keeps a copy of the selected preset |
| ⬜ | [STATE-10](#state-10) | Low | The video page and the missing-photo sheet have states their types don't name |

---

## <a id="sec"></a>SEC — Security / privacy

### <a id="sec-9"></a>⬜ SEC-9 · Low · "Send logs" shares the names, folders and owner apps of unrelated photos without saying so
- **Where:** `util/RelinkDiagnostics.kt:190-247` (`nearby`, `phoneFile`), `util/RelinkReport.kt:298-315`, `res/values/strings.xml:276` (`send_logs_description`)
- **What:** For up to 40 unlinked items, `relink_diagnostics.txt` lists up to 10 files of the phone taken or changed within a day of each, trashed and pending ones included. For each file it gives the name, `RELATIVE_PATH`, owner package, EXIF `ImageUniqueID`, document ids and perceptual hash, plus the installation id. The zip then goes to any share target. Settings only says "Share the app's logs, to help find a problem."
- **Fix:** Say what the logs include before sharing (one line under the button, or in the share text). Or leave out names and paths of files that aren't linked to a memory unless the user agrees.
- **Checked:** read.
- **Status:** Open.

### <a id="sec-10"></a>⬜ SEC-10 · Low · Disconnect doesn't withdraw the app's Drive access
- **Where:** `ui/settings/AccountFlow.kt:83-88`, `auth/GoogleAccountService.kt:55-57` (`signOut` only calls `clearCredentialState`)
- **What:** After Disconnect, the `drive.file` grant stays in the Google account, along with Play services' cached token. Connecting the same account again is granted without asking. `AuthorizationClient.revokeAccess(RevokeAccessRequest)` exists in play-services-auth 22.0.0.
- **Fix:** Decide what Disconnect means. If it should withdraw access, call `revokeAccess` for the account and the `DRIVE_FILE` scope (after the sign-out fix in [BUG-31](#bug-31)). Otherwise say in the button's description that access stays until it is removed in the Google account.
- **Checked:** read (play-services-auth checked with `javap`).
- **Status:** Open. Needs the owner's decision.

[↑ Back to index](#index)

---

## <a id="data"></a>DATA — Data loss / integrity

### <a id="data-13"></a>✅ DATA-13 · Medium · After a restore, an open edit or a pending Undo writes into whichever memory now has that id
- **Where:** `ui/add/AddMemoryViewModel.kt:110` (`editingMemoryId`, also kept in the saved state at `:445`), `data/MemoryRepository.kt:58` (`updateGroup` by id), `data/MemoryGroupDao.kt:63-68` (`restoreDeletedGroup`, `insertGroup` with `REPLACE` and the old id), `ui/shell/ShellActions.kt:107-125`. Nothing reacts to `BackupManager.restoreBackup`.
- **What:** A restore replaces every row but keeps the backup's ids, so an id held from before the restore may now name a different memory.
  - *Open edit:* On a new phone with memories 1–5, the user edits memory 3 and changes its title. They restore the old phone's backup (ids 1–400), return to the Add tab and save. `updateGroup(id = 3)` succeeds on the restored, unrelated memory 3. Its title, place, dates and colour are replaced, its media and fragments are deleted and replaced by the draft's, and the grants of its media are released. Nothing says so, and the next automatic backup uploads the result. With an older backup of the same phone, id 3 is usually the same memory, so the edit lands where it should.
  - *Pending Undo:* The user deletes memory 7, and a restore finishes while "Undo" is still offered (10 s, longer with "Time to take action"). Undo inserts the deleted memory with `REPLACE` over the restored memory 7, which is lost (and its media rows go with it, or get mixed with the undone ones).
- **Fix:** Give the database a restore generation (see [STATE-3](#state-3)). An edit and a pending delete remember the generation they started in. On save, an edit from an older generation is saved as a new memory (the `savedAsNew` path of [BUG-18](REVIEW_FINDINGS.md#bug-18), with its message); a pending delete from an older generation is finished instead of undone.
- **Checked:** read. Test: a repository test that loads an edit, calls `replaceAllIn` with other contents, saves, and expects `savedAsNew`; and the same for an Undo.
- **Status:** Fixed, without a restore generation. A save compares the memory stored under the edit's id with the memory the edit loaded, by what the memory itself stores (title, description, place, dates, colour; `FormContent.isMemory`, against the form's unchanged content, which its saved state keeps through process death). Its media aren't compared, since a re-link changes them meanwhile. Only the Add form writes those values, so a difference means a restore put another memory there: the edit is saved as a new memory, saying a backup was restored meanwhile (`SavedAsNew.REPLACED`). An edit that a same-phone backup brings back unchanged still saves into it. Undo puts a memory back under its old id, and ids are never reused, so an Undo that finds the id taken finishes the delete instead. Both checks run in the write's own transaction. Covered by `EditAcrossRestoreTest`, whose two after-restore tests fail without the checks, and `AddMemoryTest.anEditOpenedBeforeARestoreIsSavedAsANewMemoryAndLeavesTheRestoredOneAsItWas`.

### <a id="data-14"></a>✅ DATA-14 · Medium · Saving an edit writes back the media as they were when the edit opened
- **Where:** `data/MemoryRepository.kt:77-84` (`saveMediaItems`: matches the old rows by URI, deletes them all, inserts the form's), `ui/add/FormContent.kt:112-114` (`SelectedMedia` keeps no item id), `util/MissingMedia.kt:39-69`
- **What:** The form holds a copy of each photo's URI, device, size, date and signature, taken when the edit opened. An edit with changes stays open across tab switches and process death (on purpose, [UX-6](REVIEW_FINDINGS.md#ux-6)). Example:
  1. The user edits memory M and changes its title, then switches to the Timeline and opens M.
  2. They tap M's missing photo P and choose Q instead. `replaceMedia` writes Q into P's row and takes Q's grant.
  3. Back on the Add tab they save. The form still has P, so P is inserted again, without its details (`previous[P.uri]` finds nothing), and Q's URI counts as removed: `releaseUriGrantsIfUnused` releases Q's grant.
  - The missing tile is back and Q is gone. "Remove from memory" is undone the same way. A re-link made meanwhile (the cold start after a process death, or Settings' Re-link) is reverted too: the item goes back to its old URI and device id, whose grant the re-link already released.
- **Fix:** Keep the `MediaItem.id` in `SelectedMedia` for media loaded for editing (also in its Bundle). In `saveMediaItems`, take the link columns and details from the current row with that id while it is still in the memory, and leave out items whose row is gone.
- **Checked:** read. Test: in `SaveMediaTest`, load M into the form, `replaceMedia` one of its rows, save, and assert the row still holds the replacement and its grant.
- **Status:** Fixed. `SelectedMedia.itemId` keeps the id of an item loaded for editing (also in its Bundle). When an edit replaces its memory's media, `saveMediaItems` takes such an item as it is stored then, with the form's order, so a re-link or a replacement made meanwhile stays, and an item removed meanwhile stays removed. Picks keep the old handling, and an edit saved as a new memory keeps the form's copies. Covered by two `SaveMediaTest` tests (a replacement and a removal made meanwhile), which fail without the fix.

### <a id="data-15"></a>✅ DATA-15 · Medium · A save that finishes in the background comes back as a draft after process death
- **Where:** `ui/add/AddMemoryViewModel.kt:144-145`, `:442-450` (the draft is put in the saved state only when Android saves the activity's state, at `onStop`), `:423-431` (`onSaved`)
- **What:** The user taps Save on a new memory with several photos and presses Home before the save ends. `onStop` stores the full draft. The save completes and clears the form in memory, but the saved state keeps the draft. If Android later kills the process, the app comes back with the full "New memory" form, as if it was never saved; the `SaveResult` that would have opened the memory died with the process. Saving again creates a second memory. For an edit, the form reopens with "unsaved" changes that are in fact saved.
- **Fix:** Give each draft an id (in `FormContent`). When a save commits, store the id of the last saved draft (in `AppPreferences`); in `restoreState`, drop a restored draft whose id was saved. The draft id also helps [STATE-1](#state-1).
- **Checked:** read (saved-state providers run only in `onSaveInstanceState`). Needs a real process kill to reproduce (see [TEST-7](#test-7)): save, press Home, let the save finish, `adb shell am kill`, return.
- **Status:** Fixed without a draft id: when a draft comes back after process death, the form looks for it in the database (`dropIfSavedMeanwhile`, comparing what the memory stores with `FormContent.isMemory`): a new memory among all memories, an edit against its own memory. If it is there, the save finished after Android stored the draft, so the form is cleared (unless it changed meanwhile) and says "Memory saved". A draft without a title or place was never saved and isn't checked. Covered by three `SaveMediaTest` tests that restore the form from its real saved state (a new memory and an edit saved after it was stored, which fail without the check, and a draft that wasn't saved, which stays).

### <a id="data-16"></a>⬜ DATA-16 · Medium · After the activity is recreated, a final delete releases grants an open edit still needs
- **Where:** `ui/shell/ShellActions.kt:122`, `ui/shell/TabViewModels.kt:18-27` (`addIfCreated`)
- **What:** [BUG-18](REVIEW_FINDINGS.md#bug-18)'s fix keeps the grants of media still in the Add form when a delete becomes final (`tabs.addIfCreated?.mediaUrisInForm()`). `addIfCreated` asks whether *this* `TabViewModels` has created the Add ViewModel yet, and a new `TabViewModels` is made for every activity. After a rotation, a dark-mode switch or a process death, only the shown tab is composed again, so a hidden Add tab never touches `tabs.add`, and `addIfCreated` is null although the ViewModel and its draft exist.
  1. Edit memory A, change its title, switch to the Timeline (the edit is kept).
  2. Turn the phone (or let the process die).
  3. Open A, delete it, and let the Undo message close: `finishDelete(deleted, emptySet())` releases A's photo picker grants.
  4. Save the edit on the Add tab: it is saved as a new memory ([BUG-18](REVIEW_FINDINGS.md#bug-18)) with picker URIs that have no grant, so its photos can't load.
- **Fix:** Use `tabs.add.mediaUrisInForm()`: creating the ViewModel is cheap and restores its draft. `addIfCreated` can then go, or stay only for `closeUnchangedEdit`.
- **Checked:** read. Test: `SaveErrorTest`'s steps with a rotation (or `simulateProcessDeath()`) before the delete, then `MemoryScreen.assertPhotoLoaded()`.
- **Status:** Open.

### <a id="data-17"></a>✅ DATA-17 · Medium · Failed automatic backups go unnoticed and aren't retried
- **Where:** `backup/AutomaticBackups.kt:43-64`, `:76`; `ui/settings/Backups.kt:178-181`; WorkManager 2.12.0's `WorkDatabase` clean-up (`CleanupCallback`)
- **What:** When Drive access lapses (access removed in the Google account, a password change) or Drive keeps failing, the next change's backup fails: at once for missing access, after 5 attempts (about 15 minutes) otherwise. Nothing tries again until the user changes something. The only sign is Settings' "The last automatic backup failed" line, and WorkManager deletes finished work a day after it was enqueued, so the status falls back to idle and the line disappears. The user keeps adding memories that never reach Drive, and losing the phone loses them.
- **Fix:** Store when the last backup succeeded and when the data last changed (`AppPreferences`). While the data is newer than the last backup: say so in Settings (with the reason, and "Allow access" for missing access), consider a start-up message for missing access, and schedule a backup at start when the last failure was retryable.
- **Checked:** read (app and WorkManager sources).
- **Status:** Fixed with one stored flag instead of two timestamps: `AppPreferences.automaticBackupFailed` is set when an automatic backup gives up (missing access, or the last of its attempts), and cleared when any backup succeeds or nobody is signed in. Settings' line shows the failure until then, also after WorkManager forgot the run, and says the latest changes aren't on Drive yet. When the app starts (not on a recreation), a failed one is scheduled again, keeping one that is pending or running (`AutomaticBackups.retryIfFailed`). Left out: the failure's reason and "Allow access" on that line, and a start-up message. Covered by `AutomaticBackupFailureTest` (with a fake Drive), whose "gives up" and "a success clears it" tests fail without the flag.

### <a id="data-18"></a>⬜ DATA-18 · Low · Connecting Drive backs up nothing until the next change
- **Where:** `ui/settings/SettingsViewModel.kt:150-152` (`signedIn`); `AutomaticBackups.schedule` is called only by writes.
- **What:** A user adds 30 memories, then connects Drive. The backups scheduled by those changes already ran and found nobody signed in. After connecting, nothing is uploaded and the list is empty until the next change, which may be weeks away. An older run's "The last automatic backup failed" also stays until something runs.
- **Fix:** After sign-in and consent, schedule a backup when the database has memories (an empty database, as on a new phone before a restore, must not be uploaded). Agree it with the owner, since it uploads at once.
- **Checked:** read.
- **Status:** Open.

### <a id="data-19"></a>⬜ DATA-19 · Low · The details backfill never schedules a backup
- **Where:** `util/MediaDetailsBackfill.kt:39-51`
- **What:** After the update to schema 19, the backfill stores details and thumbnails for every readable item, but nothing uploads them until the user's next change. If the phone is lost before then, the memories restored on a new phone have no thumbnails for their missing photos, the case [DATA-10](REVIEW_FINDINGS.md#data-10) says they help most.
- **Fix:** `if (filled > 0) AutomaticBackups.schedule(context)` at the end of `run`.
- **Checked:** read.
- **Status:** Open.

### <a id="data-20"></a>⬜ DATA-20 · Low · The start-up thumbnail prune can run while an Undo is still offered
- **Where:** `util/MediaDetailsBackfill.kt:42`, `MainActivity.kt:45-49` (re-link, then backfill); the comments at `data/MediaThumbnailDao.kt` and in `data/AGENTS.md`
- **What:** The prune runs after the start-up re-link, which takes several seconds with about 2,000 items. A memory deleted in those first seconds has its thumbnails pruned while "Undo" is still offered; after Undo its photos come back without thumbnails, and for files that are gone (the case thumbnails exist for) they are lost for good. The comments say that pruning only at start-up keeps them safe for Undo.
- **Fix:** Skip the signatures held by a pending delete ([STATE-4](#state-4)), or don't prune while a delete is pending.
- **Checked:** read. Test: delete, run `MediaDetailsBackfill.run`, undo, and assert the thumbnail is still there.
- **Status:** Open.

### <a id="data-21"></a>⬜ DATA-21 · Low · Re-linking to an edited version keeps the original's pixel size and perceptual hash
- **Where:** `data/MemoryGroupDao.kt:35-48` (`updateMediaLink`), `data/MediaItem.kt:44-51` (`withDetailsOf` keeps known values), `data/MediaItemDao.kt:48-53`
- **What:** When `EditedPhotoRule` links a cropped photo, the item takes the new file's signature and size, but its width, height and perceptual hash stay the uncropped ones, and the backfill never replaces known values. If the photo goes missing later, the sheet shows the old pixel size and ranks look-alikes by a picture that no longer exists.
- **Fix:** When a link changes the signature, also clear `width`, `height`, `perceptualHash` and `mimeType`, so the backfill reads them again.
- **Checked:** read.
- **Status:** Open.

### <a id="data-22"></a>⬜ DATA-22 · Low · Reordering photos or fragments writes whole rows and can undo a concurrent re-link
- **Where:** `data/MemoryRepository.kt:87-96` (`saveMediaOrder`, `saveFragmentsOrder`: full-row `@Update`), `ui/memory/MemoryContent.kt:249-251`
- **What:** The dragged list holds the rows of the page's last state. A re-link (`updateMediaLink`) or backfill that lands between that state and the drop is overwritten with the old URI, device id, signature and empty details; the item shows as missing until the next run. The window is short, but real during the start-up re-link and backfill, when the page's state can lag several writes. `LocalMediaUtil.saveLink`'s comment promises only the reverse ("a concurrent edit such as reordering is not overwritten"), and `deleteMediaAndRenumber` already writes only `order` for this reason.
- **Fix:** Write only the order: `updateMediaOrder(id, order)` per item in one `@Transaction` (it exists already); the same for fragments.
- **Checked:** read. Test: a DAO test that updates a link and then saves the order from the stale row.
- **Status:** Open.

### <a id="data-23"></a>⬜ DATA-23 · Low · Two "Memory Map Backups" folders can appear, and one of them is then hidden
- **Where:** `backup/DriveBackupStorage.kt:24-25`, `:102-112` (`getOrCreateBackupFolder`, `files.first()`); `ui/settings/SettingsViewModel.kt:138-147`, `:169-182`
- **What:** Listing creates the folder when it is missing, and sign-in lists twice at once ([UX-22](#ux-22)); an automatic backup may run at the same moment. With the folder missing (trashed in Drive, a new account), each call can create one. Afterwards `first()` picks one of the two, in an order Drive doesn't guarantee without `orderBy`: backups in the other folder don't show, can't be restored from the app and are never trimmed.
- **Fix:** List backups from every folder with that name; upload into the oldest (`orderBy("createdTime")`); don't create the folder just to list it; and drop the second list call on sign-in.
- **Checked:** read. That Drive's order is undefined without `orderBy` is unconfirmed.
- **Status:** Open.

### <a id="data-24"></a>⬜ DATA-24 · Low · Trimming counts the automatic backups of every device on the account together
- **Where:** `backup/BackupTrimming.kt:41-51`
- **What:** A phone and a tablet use one account, each with memories of its own, and the phone keeps automatic backups for one month. Once the phone has made 3 automatic backups, every automatic backup of the tablet older than a month is beyond "the newest 3" and goes to Drive's trash, to be deleted for good 30 days later. Backups don't record which installation made them.
- **Fix:** Record the installation id in each file's `appProperties` when uploading, and trim only this installation's backups (keeping the newest 3 of each). Older backups without the property stay as they are.
- **Checked:** read. How common such use is, is unknown.
- **Status:** Open.

[↑ Back to index](#index)

---

## <a id="bug"></a>BUG — Functional bugs

### <a id="bug-23"></a>✅ BUG-23 · High · The memory pager opens on the wrong memory after a save
- **Where:** `ui/common/CommonViewModel.kt:30`, `ui/memory/MemoryPagerRoute.kt:25-29`
- **What:** The pager reads `CommonViewModel.allGroups`, a `stateIn(WhileSubscribed(5000), emptyList())` that only the pager collects. Once the pager has been closed for 5 s the list stops updating but keeps its last value, and the pager starts from it.
  1. Open any memory, go back.
  2. More than 5 s later, add a new memory and save. `onSaved` opens it.
  3. The pager is built from the old list, which doesn't have the new memory: `indexOf` is -1, so it opens on page 0, the newest *old* memory.
  4. The fresh list arrives, and the pager keeps its page by key, so it stays on that memory.
  - The user sees another memory than the one they saved. The same happens for any memory missing from the old list (one restored or added since, opened from the Map or the Timeline). The UI test `anEditOfAMemoryDeletedMeanwhile…` passes only because its old list is empty, and then the pager waits.
- **Fix:** `SharingStarted.WhileSubscribed(STATE_FLOW_TIMEOUT_MILLIS, replayExpirationMillis = 0)` for `allGroups`, so the pager waits for fresh data as it does the first time. Also start the pager only once `initialMemoryId` is in the list (or the memory is known to be gone).
- **Checked:** reproduced. A UI test with an older memory: open it from the Timeline, Back, wait 7 s, save a new memory; the pager showed "Older memory" instead of "Newest memory". Turn it into a real test (`AddMemoryTest`) with the fix.
- **Status:** Fixed. `CommonViewModel.allGroups` drops its last list once the pager has been closed for 5 s (`replayExpirationMillis = 0`), and `MemoryPagerRoute` starts only once the list has its memory, or once the database says the memory is gone (`CommonViewModel.memoryExists`): right after a save, a list still collected can lack the memory just saved. Covered by `AddMemoryTest.aSavedMemoryOpensOnItsOwnPageAlsoLongAfterThePagerWasClosed`, which failed without the fix.

### <a id="bug-24"></a>✅ BUG-24 · Medium · Saved UI state inside the tabs is lost after a real process death
- **Where:** `ui/shell/TabHost.kt:82` (`saveableState.SaveableStateProvider(tab)`); Compose runtime 1.13.1: `SaveableStateHolder` wraps the content in `ReusableContent(key)`, and `GapComposer.updateCompositeKeyWhenWeEnterGroup` mixes that key's `hashCode()` into the keys `rememberSaveable` saves under (only a group's *data key* of enum type gets its ordinal)
- **What:** `Tab` is an enum, and an enum's `hashCode()` is the object's identity hash, which differs from one process to the next. So every `rememberSaveable` inside a tab is saved under keys that a new process doesn't produce, and nothing comes back: the open date or time picker, the questions before clearing the form or deleting a backup or a preset ([UX-16](REVIEW_FINDINGS.md#ux-16)'s fix), the Timeline's scroll position and search text, Settings' All backups page. The ViewModels' saved state is not affected, which is why the selected tab, the draft and the screens over the tabs come back. The UI tests can't see it ([TEST-7](#test-7)).
  - Hidden behind it: `formVersion` (`ui/add/AddMemoryViewModel.kt:122`) isn't saved and starts again at 0, while the text fields' saved text is keyed by it. Once the fix lets their saved text come back, a field could be filled with an old value when the counter reaches the old number again ([BUG-19](REVIEW_FINDINGS.md#bug-19)'s kind of bug). Save `formVersion` with the draft.
- **Fix:** `SaveableStateProvider(tab.name)` (a string's hash is the same in every process), and save and restore `formVersion` in `saveState` / `restoreState`.
- **Checked:** reproduced. On the emulator, with the Add tab's start-date picker open: Home, `adb shell am kill`, back to the app. With the current code the Add tab came back without the picker; with `tab.name` as the key the picker came back (two runs each).
- **Status:** Fixed. `TabHost` keys each tab's saved state by `tab.name`, and the Add form saves `formVersion` with its draft. The screens over the tabs were never affected: their keys are data classes and data objects, whose hashes are the same in every process. Checked with a real process kill on the emulator (the Add tab's start-date picker open, Home, `adb shell am kill`, back to the app): the picker came back in 2 of 2 runs, and was lost in 2 of 2 with the old key. `SaveMediaTest` checks that `formVersion` comes back. The UI tests still can't see it ([TEST-7](#test-7)).

### <a id="bug-25"></a>✅ BUG-25 · Medium · The media viewer loads every item, also those known to be missing or from another phone
- **Where:** `ui/media/MediaViewerContent.kt:118-128` (every page loads `item.uri`), `:164-174`, `:182-191`; `ui/memory/MemoryRoute.kt:47-49` (only the tap in the grid checks `isMissing`)
- **What:** The viewer pages through all of a memory's media and loads each URI. Steps: restore a backup from an older phone whose items have MediaStore URIs (`content://media/external/images/media/38`), and re-linking finds some of them but not others. Open a found photo and swipe to one that wasn't found. With photo access, that page loads *this* phone's MediaStore item 38: an unrelated, maybe private, photo shown as part of the memory. That is the case `isMediaValid`'s comment and `docs/media-relinking.md` warn about, and AGENTS.md says media from another device is not loaded. Any other missing item, or a photo deleted while the app runs, shows a black page with no message and no way to the missing-photo sheet.
- **Fix:** Have `MediaViewerViewModel` mark the missing items, as `MemoryViewModel.load` does. Show those as a page with the stored thumbnail, the details and a button to the missing-photo sheet, and never load their URI. Show the same page when an image or video fails to load.
- **Checked:** read. Test: in `MediaViewerTest`, a found photo next to one from `TestData.photoSavedByAnotherApp`, swipe, and assert no gallery photo shows.
- **Status:** Fixed for items known to be missing. `MediaViewerViewModel` marks them with the memory page's own check (`mediaTiles`, now shared), and the viewer never loads their URI: their page shows what they were (`MissingMediaHeader`, the sheet's thumbnail, title and details) and "Look for it", which opens the missing-photo sheet. Left as is: a page whose file fails to load without being known as missing (a photo deleted while the app runs) still shows black. Covered by `MediaViewerTest.aMissingPhotoShowsWhatItWasInsteadOfLoadingAndLeadsToTheSheet`, which fails without the fix. It uses a missing photo picker item: the privacy case of a restored MediaStore URI that names another photo of this phone isn't reproduced, since a test can't choose MediaStore ids.

### <a id="bug-26"></a>⬜ BUG-26 · Medium · Videos keep playing in the background, ignore audio focus and restart when the phone is turned
- **Where:** `ui/media/MediaViewerContent.kt:182-232` (`VideoPage`)
- **What:** The player is paused only when another page settles, and Media3 1.11.2's Compose `Player` doesn't handle the lifecycle or keep the screen on. So:
  - pressing Home or locking the phone during a video leaves its sound playing;
  - `ExoPlayer.Builder` handles neither audio focus nor "becoming noisy" by default: the video plays over music, isn't paused by a call, and moves to the speaker when headphones are unplugged;
  - with a 30-second screen timeout, the screen turns off mid-video;
  - turning the phone (to watch a landscape video) builds a new player at 0:00, paused, since the player lives in `remember(item.uri)` and the activity is recreated.
- **Fix:** Pause on `ON_STOP` (`LifecyclePauseOrDisposeEffect`); `setAudioAttributes(…USAGE_MEDIA…, handleAudioFocus = true)` and `setHandleAudioBecomingNoisy(true)`; `Modifier.keepScreenOn()` while playing; keep the position and whether it played across recreation (`rememberSaveable`, or the player in the viewer's ViewModel); create and release the player in one `DisposableEffect`.
- **Checked:** read (app and Media3 sources). Test: in `VideoTest`, play, press Home, return, and assert it is paused; rotate and assert the position is kept.
- **Status:** Open.

### <a id="bug-27"></a>✅ BUG-27 · Medium · The end of a save clears whatever the form holds by then
- **Where:** `ui/add/AddMemoryViewModel.kt:364-392` (`saving = form`), `:423-431` (`onSaved` → `resetForm()`), `:310-313` (`mediaPicked`), `:484-497`; `ui/add/AddMemoryContent.kt` (while saving only Clear and the colour sliders are turned off)
- **What:** A save of many photos or videos takes seconds (each is read, and cloud ones downloaded). Meanwhile the form stays editable, and when the save ends `resetForm()` clears whatever the form holds:
  - A typo fixed in the title during the save is lost, and the memory opens with the old title.
  - Photos picked just before or during the save (their read takes time too) are added after it, to the next, empty form.
  - During the save, the user opens the Timeline and taps Edit on memory B. The form still holds the draft being saved, so the app asks "Discard the new memory?" (it is being saved, not discarded). After "Discard", B loads, and then the save's end clears B's edit: the Add tab is blank and the saved draft opens instead.
- **Fix:** Make the form read-only while saving (see [STATE-1](#state-1)); let an edit request wait until the save is done; and at the end clear the form only if it is still the one that was saved (compare a form generation). Add picked media only to the form they were picked for.
- **Checked:** read. Test: an `AddMemoryViewModelTest` with a slow repository: start a save, `fillForEditing(B)`, and assert B is still being edited after the save.
- **Status:** Fixed, by making the form read-only while it saves rather than with a form generation: nothing can change it, so the form cleared at the end is the one saved. The screen turns its controls off while saving (text fields, place, dates, fragments, photos; Clear and the colour sliders already were). The save first waits for picks still being read, so a photo picked just before Save is saved with the memory. An Edit request made during a save stays pending until it ends (`handlePendingEdit`), so it asks nothing and then opens. Covered by two `SaveMediaTest` tests (a pick still being read, an Edit request during a save), which fail without the waits. The disabled controls have no test: unit tests don't render Compose here, and on the emulator a save ends before a check could catch it.

### <a id="bug-28"></a>✅ BUG-28 · Medium · Settings can stay busy for good, or stop looking busy while work still runs
- **Where:** `ui/settings/SettingsViewModel.kt:127-131` (`startBusy` / `endBusy`: one value), `:195-216` (`loadBackups`), `:241-244` (a restore's follow-up starts the re-link and a list load together), `:289-301`; `ui/settings/AccountFlow.kt:90-93`, `:112-133`; `ui/settings/SettingsRoute.kt:166-179` (`sendLogs`); `ui/settings/SettingsContent.kt:203-205` (pull to refresh isn't turned off while busy)
- **What:** Busy is one value that each operation sets and clears, from coroutines of different lifetimes.
  - *Stuck busy:* "Back up now" sets busy, then waits for Drive authorization in the composition's coroutine scope. If the activity is recreated meanwhile (rotation, dark mode), the coroutine is cancelled and rethrows without clearing busy, while the ViewModel keeps it: the card says "Starting backup…" for good and every button is off. Only a pull to refresh (which happens to clear it) or a restart gets out. Turning the phone during "Preparing logs…" cancels the share without a word.
  - *Cleared too early:* after a restore, the re-link and the list load run together; the list usually ends first and clears busy, so the buttons come back on while the re-link still runs (and if all items are valid, no progress message turns them off again). A pull to refresh during a backup or restore does the same: Restore, Delete, Disconnect and Back up now are enabled mid-upload. A quiet list load also ends a pull's refresh indicator early.
- **Fix:** Track the running operations instead of one value ([STATE-2](#state-2)), and run what must finish (the authorization's wait, the logs) in `viewModelScope`, so a recreation doesn't cancel it.
- **Checked:** read. Test: a fake `authorizeDrive` that waits until released, then `Ui.rotateToLandscape()` and `SettingsScreen.waitUntilIdle()`.
- **Status:** Fixed. `SettingsViewModel` keeps the operations that run (`RunningOperations`, by the token `startBusy` returns, which `endBusy` takes), and shows the newest one's status: a list load or a pull to refresh no longer ends a backup's, a restore's or a re-link's busy state. The Drive authorization a backup waits for is the ViewModel's own operation, and ends when the wait is cancelled by a recreation (as `onDriveAuthorization(granted = false)`): the user taps "Back up now" again. Left as is: a recreation during "Preparing logs…" still cancels the share (the busy state now ends with it), and pull to refresh stays on while busy. Covered by `RunningOperationsTest` and `SettingsTest.turningThePhoneWhileABackupWaitsForDriveAccessDoesNotLeaveSettingsBusy`, which fails without the cancel.

### <a id="bug-29"></a>⬜ BUG-29 · Medium · A photo shown as missing stays so after a re-link or a fix that changes no row
- **Where:** `ui/memory/MemoryViewModel.kt:66-71` (`load` runs again only when Room emits), `util/LocalMediaUtil.kt:41-67` (`relinkNeeded`, keyed by id, URI, device, size and date), `ui/memory/MissingMediaSheetViewModel.kt:149-155`, `util/MissingMedia.kt:39-57`
- **What:** Whether a photo is missing comes from a cache that nothing observes ([STATE-5](#state-5)):
  - Items with MediaStore URIs (every item re-linked after moving phones) become unreadable when Android resets the unused app's media access, or the user removes it. The memory page shows them missing. The user taps "Re-link" and allows access; the run finds every item valid and writes nothing, so nothing emits and the page keeps the missing tiles and the banner until it is closed for more than 5 s. In the sheet the same run leads to "Found it: it's linked again", and the sheet closes over a tile that still shows missing.
  - The most common missing photo is a picker item whose grant was pushed out by the 512 cap. In the sheet, the user chooses that same photo again: the grant is taken again, `replaceMedia` writes the same URI, device, size and date, so the cache's key is unchanged and it still says missing. The sheet closes, the tile stays missing, and tapping it opens the sheet again.
- **Fix:** Publish a version of the cache (a `StateFlow<Long>` that `verifyAndFixMediaItems` and `MissingMedia.replace` bump), combine it into `MemoryViewModel`'s and the viewer's state, and drop an item's cache entry when it is replaced.
- **Checked:** read. Tests: a MediaStore item of this installation without access, open the memory, Re-link with access, and assert the photo loads without reopening; the sheet with the same photo picked again.
- **Status:** Open.

### <a id="bug-30"></a>⬜ BUG-30 · Medium · The empty Add form keeps the date and time of when it was cleared
- **Where:** `ui/add/FormContent.kt:31-32` (`ZonedDateTime.now()` when the form is made), `ui/add/AddMemoryViewModel.kt:524-529`, `:301` (`onShown` doesn't refresh it); also kept in the saved state
- **What:** The form gets "now" and "now + 1 h" when it is cleared or first made. A memory saved at 09:05 leaves a new form for 09:05–10:05 of that day. Back in the app in the evening, or next week (the app stayed in recents, or came back after process death), the new memory starts at that old time, and a user who doesn't check saves it with the wrong date.
- **Fix:** When the tab is shown with a new, unchanged form, set the start and end to now and now + 1 h (and `markUnchanged()`).
- **Checked:** read. Test: build the ViewModel with an old restored draft, show the tab, and check the start is current.
- **Status:** Open.

### <a id="bug-31"></a>⬜ BUG-31 · Low · Disconnect and Re-link crash the app when they fail
- **Where:** `ui/settings/AccountFlow.kt:83-88` and `auth/GoogleAccountService.kt:55-57` (`signOut`, no catch); `ui/settings/SettingsViewModel.kt:289-301`, `:322-331` and `ui/memory/MemoryViewModel.kt:96-106` (`MediaRelinker.relink` rethrows a failed run)
- **What:**
  - `CredentialManager.clearCredentialState` throws `ClearCredentialException` when Credential Manager is turned off, has no provider, or reports an error (androidx.credentials 1.6.0). Nothing catches it, so Disconnect crashes the app before the email is forgotten, and every retry crashes again; only clearing the app's data gets out.
  - A re-link run that fails (a database error) is rethrown to the screen's coroutine, which has no handler: the app crashes, just after Settings has queued "Media re-linking complete".
- **Fix:** Catch and log around `signOut`, and forget the email either way. Catch a failed run in the three re-link callers and say it failed.
- **Checked:** read (library sources). How often the framework call fails on real phones is unknown.
- **Status:** Open.

### <a id="bug-32"></a>⬜ BUG-32 · Low · Listing or deleting backups can crash the app
- **Where:** `backup/BackupManager.kt:268-277` (`driveCall` catches only `IOException`), `auth/GoogleAccountService.kt:95-97` (`clearAccessToken` uses `Tasks.await`), `backup/DriveBackupStorage.kt` (`withFreshToken`)
- **What:** On a 401 (typically right after access was removed), the stale token is cleared through Play services. If that fails, `Tasks.await` throws `ExecutionException`, which isn't an `IOException`; it escapes `listBackups`, and `loadBackups` has no catch, so the app crashes. Delete goes the same way, and so does any runtime exception from the Drive client. Backup, restore and trimming catch `Exception` already.
- **Fix:** Catch `Exception` in `driveCall` (rethrowing `CancellationException`), or let `clearAccessToken` log its own failure so the retry fails into "needs access".
- **Checked:** read. How often `clearToken` fails is unknown.
- **Status:** Open.

### <a id="bug-33"></a>⬜ BUG-33 · Low · A corrupt preferences file makes the app crash at every start
- **Where:** `data/AppPreferences.kt:20` (`preferencesDataStore(name = …)` without a corruption handler)
- **What:** Without a handler, DataStore rethrows a corruption error (datastore-core 1.3.0). Every preferences flow then throws, and they are collected in `viewModelScope` (Map, Settings, the shell's shared ViewModel), so the app crashes at every start. The only way out is clearing the app's data, which also deletes memories that weren't backed up.
- **Fix:** `preferencesDataStore(name, corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() })`. The installation id isn't affected: it lives in `noBackupFilesDir`.
- **Checked:** read (app and library). How often such corruption happens is unknown.
- **Status:** Open.

### <a id="bug-34"></a>⬜ BUG-34 · Low · Changing one end of a date range can move the other end
- **Where:** `ui/add/AddMemoryViewModel.kt:201-235`, `ui/add/FormContent.kt:31` (the default start has seconds and nanoseconds), `ui/add/FormDates.kt:347` (`LocalTime.of(h, m)`)
- **What:**
  - A new form at 10:15:42. The user sets the end time to 10:15: it becomes 10:15:00, which is before 10:15:42, so the start moves to 09:15, although the user only touched the end. A fragment's own time (`setOwnTime`) does the same.
  - Picking a *day* moves that end into the phone's time zone (`.atZone(ZoneId.systemDefault())`), while picking a *time* keeps its zone. A memory saved in New York from Nov 6 10:00 to Nov 7 12:00, edited in Budapest: setting the end day to Nov 6 gives 12:00 Budapest (06:00 in New York), which is before the start, so the start moves too. Memories saved abroad and edited at home are the app's main use.
- **Fix:** Truncate the defaults to minutes (`truncatedTo(ChronoUnit.MINUTES)`), and set the day with `current.with(date)`, which keeps the zone.
- **Checked:** read.
- **Status:** Open.

### <a id="bug-35"></a>⬜ BUG-35 · Low · A late location result replaces the spot the user picked meanwhile
- **Where:** `ui/common/MyLocation.kt:66-81`, `:153-160`; `ui/location/PickLocationViewModel.kt:82-85`, `:131-134`, `:145-166`, `:178-184`; `ui/location/PickLocationRoute.kt:29-32`, `:54`
- **What:**
  - *My location:* the user taps "my location", which shows no progress. `getCurrentLocation` won't reuse a fix older than 10 s and can take seconds. The user taps a spot or searches; then the fix arrives and `selectMyLocation` replaces that pick and moves the camera, just before Confirm. On the Map the camera jumps the same way. The test fake answers at once, so this is untested.
  - *Search during a recreation:* with location access, the user searches, turns the phone on Google's search screen, and chooses a place. In the new activity the search's result arrives first (`lookUpSearched` clears the spot), then `onShown` sees no spot and asks for the last location, which answers before the place's details. The phone's spot is picked, and the searched place is then ignored.
- **Fix:** Give every pick a generation number; a location or lookup result applies only if no pick came in between ([STATE-8](#state-8)). Don't pick the phone's location while a search lookup runs.
- **Checked:** read; the delays depend on the phone. Tests: a fake `currentLocation` that answers late; a `FakePlaceSearch` result after a recreation.
- **Status:** Open.

### <a id="bug-36"></a>⬜ BUG-36 · Low · A place of interest tapped offline loses the name the map already gave it
- **Where:** `ui/location/PickLocationViewModel.kt:108-128` (`pick` drops `poi.name`), `:227-234` (the "keeps the name it may already have" fallback can't work: the picked spot has no name at that point)
- **What:** Offline, the user taps "Eiffel Tower". Place Details fail, the address lookup fails too, and the spot (and the memory) shows only coordinates, although the map gave the place's name with the tap.
- **Fix:** `pick(lat, lng, name = poi.name …)` and let the details replace it when they arrive.
- **Checked:** read.
- **Status:** Open.

### <a id="bug-37"></a>⬜ BUG-37 · Low · The map's quick filter keeps the day it was picked on
- **Where:** `ui/map/MapViewModel.kt:173-181` (the default filter), `:242-246`, `:278` (`onShown` doesn't refresh it)
- **What:** Every quick filter but "All time" ends today, worked out once: when the map's ViewModel is made or the filter is picked. The ViewModel lives as long as the activity, which can be days. With "Last 7 days", opened on Dec 20 and left in recents, a memory added on Dec 22 is missing from the map while the bar still says "Last 7 days".
- **Fix:** In `onShown`, when the filter came from a quick option, work its range out again for today and apply it if it changed.
- **Checked:** read.
- **Status:** Open.

### <a id="bug-38"></a>⬜ BUG-38 · Low · The map's first view and its "fit the pins" request can use the wrong pins
- **Where:** `ui/map/MapViewModel.kt:104`, `:119-122`, `:242-251`, `:364-382`; `ui/map/MapRoute.kt:55-59`
- **What:**
  - *Before the default filter loads:* until DataStore answers, the pins are unfiltered. Without location access, if Room answers first, the first view fits every memory ever (maybe the whole world), then the filtered pins arrive and aren't fitted.
  - *A filter that changes nothing:* picking a filter sets "fit the next pins", which only a pin change clears. When the pins stay the same (all memories are from this year, and the user picks "This year"), the request stays armed through hand moves and taps. It fires at the next emission: back from Home, a rotation, or any save or delete. The camera then jumps out to every pin while a pin's panel stays open.
- **Fix:** Take the pins from the loaded filter only (`filter.filterNotNull()`), and let the fit request name the filter it is for (emit the filter with the pins); a hand move or a tap clears it ([STATE-7](#state-7)).
- **Checked:** read.
- **Status:** Open.

### <a id="bug-39"></a>⬜ BUG-39 · Low · "Show on map" can leave the camera on a spot with no pin or no panel
- **Where:** `ui/map/MapViewModel.kt:329-361`, `:398-405`; `ui/memory/MemoryRoute.kt:44-45`
- **What:**
  - *A fragment's own dates:* the request carries only the memory's id and the fragment's position, and the filter is widened for the *memory's* dates. A memory of Jan 1–3 with a fragment dated Dec 31 under "This year": the filter isn't widened, the memory's own pin is selected, and the camera goes to the fragment's spot, where no pin shows.
  - *Stale pins:* `handleFocus` selects from `pins.value` whenever it isn't empty. After a recreation with another tab shown, the map's pins stop updating after 5 s but keep their value; a new memory's "Show on map" can then select from them, find nothing, and clear the request: the camera goes there with no panel.
- **Fix:** Carry the fragment's dates in the request and widen for them; select only when `pins.value` has the memory, else leave the request for `onPinsChanged`.
- **Checked:** read; the second case depends on timing.
- **Status:** Open.

### <a id="bug-40"></a>⬜ BUG-40 · Low · Messages and questions meant for one moment show much later after the activity is recreated
- **Where:** `ui/add/AddMemoryRoute.kt:60` (`saveNotices` collected only while the Add tab is composed); `ui/settings/SettingsViewModel.kt:85-86`, `:298`, `:329` and `ui/settings/SettingsRoute.kt:102-112` (`events`); `ui/shell/ShellViewModel.kt:67-70`
- **What:** After the activity is recreated, only the shown tab is composed again. A save that finishes while the user is on another tab sends "Memory saved" (or "saved as a new memory") into a channel nobody reads until the Add tab is opened, maybe hours later. Settings' events work the same way: "Some photos aren't linked yet" after a restore's re-link, and "Preset saved" or "Media re-linking complete", show whenever Settings is next opened. Even without a recreation, the media-access question opens over whatever tab the user moved to, since hidden tabs keep collecting.
- **Fix:** Send plain messages through the shell (`ShellViewModel.show`), which is always composed. Keep the media-access offer as state in Settings' UI state, shown when Settings is shown.
- **Checked:** read.
- **Status:** Open.

### <a id="bug-41"></a>⬜ BUG-41 · Low · Results that arrive after process death are dropped without a word
- **Where:** `ui/settings/SettingsViewModel.kt:102` (`isBackupRequested`, not saved), `:169-182`, `:227-228` (`state.value.email ?: return`); `ui/settings/SettingsRoute.kt:91-97`
- **What:** If the process dies while Drive's consent screen (after "Back up now") or the media permission dialog (before a restore) is shown, Android delivers the result to a new ViewModel. It doesn't know a backup was asked for, so it only loads the list; and DataStore hasn't given it the email yet, so `onDriveAuthorization` and `restoreBackup` return early. The backup the user allowed isn't made, and the restore they confirmed doesn't start.
- **Fix:** Keep the authorization's purpose in `SavedStateHandle` ([STATE-6](#state-6)), and read the email with `preferences.email.first()` inside the coroutine.
- **Checked:** read. Needs a real process kill ("Don't keep activities" doesn't destroy the activity under a translucent dialog).
- **Status:** Open.

### <a id="bug-42"></a>⬜ BUG-42 · Low · A backup list that loads after sign-out is shown for the next account
- **Where:** `ui/settings/SettingsViewModel.kt:195-216` (results are written without checking the account), `:118`, `:138-147`
- **What:** Account A's automatic backup finishes and a quiet list load starts, during which Disconnect stays enabled. The user disconnects (the list is cleared), then A's list arrives and is written back, with `backupsLoadedForEmail = A`. They connect account B: its first load fails before consent, and "the list shown before stays", so A's backups show under B, with Restore and Delete, which then fail. Connecting A again skips the reload.
- **Fix:** Drop a result whose account isn't the signed-in one, or keep the list and its account in one value ([STATE-6](#state-6)).
- **Checked:** read; the window is one list call long.
- **Status:** Open.

### <a id="bug-43"></a>⬜ BUG-43 · Low · The colour preset editor can show or save a colour that isn't the selected preset's
- **Where:** `ui/settings/ColorPresetsModel.kt:58-71`, `:115-123`
- **What:**
  - *After a restore:* preset 2, edited from red to green, saved and still selected. A restore brings back the red preset 2, but the sliders and swatch keep green, shown as an unsaved change with Save enabled. Save writes green over the restored row.
  - *Save, then select:* the user taps Save on preset A and then swatch B while the write waits (an automatic backup's snapshot holds the write lock). When the write returns, A is selected again with B's colour: A shows B's colour as an unsaved change, and Save would write it into A.
- **Fix:** Keep only the selected id and whether the sliders were moved, and take the preset from the stored list ([STATE-9](#state-9)); delete `save`'s `selectedPreset = preset; show()`.
- **Checked:** read. Test: in `ColorPresetsModelTest`, select a preset, replace its row, and check the colour follows.
- **Status:** Open.

### <a id="bug-44"></a>⬜ BUG-44 · Low · The missing-photo sheet's actions show no progress and can be lost or run twice
- **Where:** `ui/memory/MissingMediaSheetViewModel.kt:100-138`
- **What:** "Use this photo", "Choose another photo" and "Remove" run in the sheet's `viewModelScope` without a busy state. A large or cloud file takes seconds to read, while the sheet looks unchanged and every button stays enabled. If the user drags the sheet away, the job is cancelled and the replacement silently never happens; a second tap runs a second action on the same item. The chosen photo's grant is taken first and released only when it is already in the memory, so it leaks when the file can't be read, when the item changed meanwhile, or on cancellation (counting toward the 512 cap, [DATA-12](REVIEW_FINDINGS.md#data-12)).
- **Fix:** A `Working` state that turns the actions off and shows progress ([STATE-10](#state-10)); run the action in `applicationScope`, like other writes that must finish; release the pick's grant on every path that doesn't store it.
- **Checked:** read.
- **Status:** Open.

### <a id="bug-45"></a>⬜ BUG-45 · Low · Dragging a slider while a preset's colour slides in stores in-between values
- **Where:** `ui/add/FormParts.kt:104-109`, `:152-155` (`ColorSliders(shown)` builds the change from the animated colour)
- **What:** The user taps a preset and, within its 300 ms slide, drags the hue slider. The saturation and brightness stored are the slide's in-between values (0.37, say), not the preset's.
- **Fix:** Build the change from the target `color`, not from `shown`.
- **Checked:** read.
- **Status:** Open.

### <a id="bug-46"></a>⬜ BUG-46 · Low · The Add form's saved state grows with every photo and can crash a very large edit
- **Where:** `ui/add/AddMemoryViewModel.kt:442-450` (the form and the unchanged form both hold every media item, plus `pickedUris`), `ui/add/FormContent.kt:142-191`
- **What:** Each loaded item takes about 0.5 KB in the Bundle (picker URI, installation id, signature), twice (the form and the unchanged form); each new pick about 0.6 KB. Editing a memory of roughly 450 or more photos, or holding roughly 800 new picks, can pass the roughly 500 KB limit of the saved state, and the app then crashes when it goes to the background (`TransactionTooLargeException`, rethrown for apps targeting Android 7 and later).
- **Fix:** For an edit, don't keep the unchanged form's media in the Bundle (keep the memory id and read them again, or keep a hash); don't repeat the installation id per item.
- **Checked:** estimated. Measure with a Robolectric test that writes `saveState()` with 500 items to a `Parcel`.
- **Status:** Open.

### <a id="bug-47"></a>⬜ BUG-47 · Low · A quick double tap opens a memory or the location picker twice
- **Where:** `ui/shell/ShellActions.kt:70-73`, `:91-94` (`openOverMemory`, `:139-141`, guards only taps made on the memory page); `ui/shell/ShellViewModel.kt:80-82`
- **What:** While a screen slides in, the tab under it stays drawn and touchable. A second tap on a Timeline card, a map panel row or the form's place button pushes a second, equal screen. Navigation 3 allows that, and since both have the same key, the first Back removes the copy with no visible change; only the second closes the screen. Confirming the picker closes one copy and leaves the other on screen. The UI tests run with animations off, so they can't see it.
- **Fix:** Ignore an `open` of a screen equal to the top one (or `openMemory` and `pickLocation` while a screen is open).
- **Checked:** read (Navigation 3 1.2.2 sources). Check by hand with animations on.
- **Status:** Open.

### <a id="bug-48"></a>⬜ BUG-48 · Low · Show on Timeline does nothing while the search hides the memory, then fires much later
- **Where:** `ui/timeline/TimelineContent.kt:138-145`, `ui/timeline/TimelineViewModel.kt:43-54`
- **What:** The scroll waits until the *filtered* list has the memory. The user searches "paris", opens "Paris trip", swipes to "Rome" and taps "Show on timeline": the Timeline shows the filtered list and nothing happens. When they clear the search minutes later, the list jumps to Rome and flashes it.
- **Fix:** When the memory exists but the search hides it, clear the search (the text field's state holds it), or drop the request.
- **Checked:** read. Test: in `TimelineTest`, search, open a match, swipe to another memory, Show on timeline, expect it shown.
- **Status:** Open.

[↑ Back to index](#index)

---

## <a id="perf"></a>PERF — Performance

### <a id="perf-11"></a>⬜ PERF-11 · Medium · The start-up checks run again on every rotation, and the media-access offer with them
- **Where:** `MainActivity.kt:37-58` (`checkAppStatus` in every `onCreate`); there is no `configChanges` in the manifest
- **What:** Every activity creation (a rotation, a dark-mode switch, a language or window size change) runs the start-up checks again:
  - a full re-link: one ContentResolver query per item (about 2,000), and the missing-photo cache is cleared meanwhile;
  - the details backfill, with its thumbnail prune ([DATA-20](#data-20));
  - for a user without media access and with unlinked photos, the "Some photos need permission to re-link…" offer, again on every turn of the phone.
  - A rotation during the checks cancels them, and `catch (e: Exception)` logs the cancellation as "Failed to check app status", an error in "Send logs".
  - AGENTS.md and [PERF-5](REVIEW_FINDINGS.md#perf-5) say the re-link runs on cold start.
- **Fix:** Run the checks once per process (a flag in the application or the container), not on `savedInstanceState == null`: a return after process death still needs them. Rethrow `CancellationException`.
- **Checked:** reproduced. A UI test with an unlinked photo and no media access: after the offer closed, turning the phone showed it again.
- **Status:** Open.

### <a id="perf-12"></a>⬜ PERF-12 · Low · Checking whether photos are missing starts one Firebase trace per photo
- **Where:** `util/LocalMediaUtil.kt:60-67` (`hasMissingMedia` runs in `trace("local_media_util_has_missing_media")`); called per item by `ui/memory/MemoryViewModel.kt:78-80`, `util/MediaDetailsBackfill.kt:45-47` and `ui/memory/MissingMediaSheetViewModel.kt:172`
- **What:** A memory page with 200 photos starts 200 traces each time its data emits, and it emits on every write to any media item: during the start-up re-link and backfill, thousands. AGENTS.md rules out traces on per-item functions ([PERF-1](REVIEW_FINDINGS.md#perf-1)), and the trace was meant to time one check of a list.
- **Fix:** Add `LocalMediaUtil.missingIds(context, items): Set<Int>` with one trace per call, and use it in those three places.
- **Checked:** read.
- **Status:** Open.

### <a id="perf-13"></a>⬜ PERF-13 · Low · The details backfill re-reads, on every start, items it can never complete
- **Where:** `util/MediaDetailsBackfill.kt:39-62`, `util/MediaDetails.kt:49` (`isMissing`)
- **What:** An item whose thumbnail can't be made, or whose provider gives no name, never stops counting as missing details. Every start reads its file again, writes its row even when nothing new was read (which makes every open page load again), and counts it as filled. An item saved without a signature (its file couldn't be read then) never gets one, so it can never have a thumbnail or be re-linked on another phone, although its file can be read now.
- **Fix:** Skip the write when nothing changed and count only real fills; remember items that can't be completed (or retry them rarely); compute a missing signature and size through a guarded update.
- **Checked:** read.
- **Status:** Open.

[↑ Back to index](#index)

---

## <a id="ux"></a>UX — User experience

### <a id="ux-20"></a>⬜ UX-20 · Low · Drive failures are sorted wrongly: local errors read as "no internet", a full Google storage as "try again"
- **Where:** `backup/DriveProblem.kt:38-49`, `backup/BackupManager.kt:41-43`, `backup/BackupZip.kt`
- **What:**
  - Every other `IOException` counts as no connection, including a full phone while copying or unzipping, a broken zip, "Backup is too large when extracted" and "Invalid backup entry". The user reads "There's no internet connection", and automatic backups retry 5 times.
  - A 403 because the Google storage is full (`storageQuotaExceeded`) reads as "Try again. If it keeps failing, send the logs", which the user can't act on. A 403 rate limit isn't retried.
- **Fix:** Count only network exceptions (`UnknownHostException`, `ConnectException`, `SocketException`, `SocketTimeoutException`, `SSLException`) as no connection; let a restore's unzip failures be "unreadable backup"; read a 403's reason, with a message of its own for a full storage, and rate limits as "Drive not responding". Update `DriveProblemTest`, which pins today's behaviour.
- **Checked:** read; the 403 reasons follow Drive's error documentation and weren't reproduced.
- **Status:** Open.

### <a id="ux-21"></a>⬜ UX-21 · Low · "Back up now" fails silently when Drive authorization fails
- **Where:** `ui/settings/AccountFlow.kt:126-131`, `ui/settings/SettingsViewModel.kt:169-175`
- **What:** When `authorizeDrive` throws (offline with an expired token, Play services failing), `onDriveAuthorization(false)` only ends the busy state: the card disappears, and no result line or reason is shown.
- **Fix:** For failures other than the user declining, show "Backup failed." with `DriveProblem`'s reason, as for other Drive failures.
- **Checked:** read.
- **Status:** Open.

### <a id="ux-22"></a>⬜ UX-22 · Low · Signing in loads the backup list twice and can say access was lost before it was ever given
- **Where:** `ui/settings/AccountFlow.kt:47-49`, `ui/settings/SettingsViewModel.kt:138-147`, `:180`; string `backup_list_needs_access`
- **What:** Signing in stores the email, which loads the list (`onAccount`), and the granted authorization loads it again. For a new account the first load fails before consent; if the user then declines, the list says the app can "no longer" reach the backups. For an account that allowed access before, two list calls run at once, the first one's end clears the busy card for both, and each can create the backup folder ([DATA-23](#data-23)).
- **Fix:** Don't load from `onAccount` while a sign-in's authorization runs (or let the second request reuse the running load); word the problem neutrally for a first connection.
- **Checked:** read.
- **Status:** Open.

### <a id="ux-23"></a>⬜ UX-23 · Low · An empty backup list is a bare "Backups" header
- **Where:** `ui/settings/Backups.kt:102-129`
- **What:** Signed in with no backups yet, or after deleting the last one, the section shows its header with nothing under it, on the main page and on All backups.
- **Fix:** A "No backups yet" line when the list is empty, there is no list problem and nothing is loading.
- **Checked:** read.
- **Status:** Open.

### <a id="ux-24"></a>⬜ UX-24 · Low · With media access denied for good, "Re-link" and "Allow access" silently do nothing
- **Where:** `ui/common/RelinkRequester.kt:28-45`, `ui/memory/MissingMediaSheetRoute.kt:50-58`
- **What:** After two denials Android no longer shows its dialog and answers "denied" at once. Settings' "Re-link photos and videos" and the memory page's "Re-link" then do nothing at all, and the sheet's "Allow access" flips through loading back to the same screen. The location flow handles this case ([UX-5](REVIEW_FINDINGS.md#ux-5): an offer to open the app's settings); media access has no way out.
- **Fix:** Reuse the location flow's pattern: when Android didn't show its dialog, offer to open the app's settings.
- **Checked:** read. Test: deny twice with `PermissionDialog`, tap Re-link, expect the offer.
- **Status:** Open.

### <a id="ux-25"></a>⬜ UX-25 · Low · The missing-photo sheet won't re-link with "selected photos" access
- **Where:** `ui/memory/MissingMediaSheetViewModel.kt:140-157`
- **What:** The sheet re-links only with full media access. A user who taps "Allow access", chooses "Select photos" and selects the missing photo is taken back to "needs access", and the photo isn't linked, although `RelinkRequester` says partial access is enough to re-link selected photos, and the next cold start would link it.
- **Fix:** Re-link with any access; require full access only for the nearby suggestions.
- **Checked:** read.
- **Status:** Open.

### <a id="ux-26"></a>⬜ UX-26 · Low · Turning All day on and off gives odd ranges
- **Where:** `ui/add/AddMemoryViewModel.kt:182-187`, `:211-218`; `ui/add/FormDates.kt:133-141`
- **What:** A new memory at 23:30 with All day turned on shows "Dec 21 – Dec 22", because the default end is an hour later. After picking a range, turning All day off shows 12:00 AM – 12:00 AM: the memory has no length, or leaves out its last day.
- **Fix:** Turning it on, move an end that is still the default hour to the start's day; turning it off, give back the times the memory had (or sensible ones).
- **Checked:** read.
- **Status:** Open.

### <a id="ux-27"></a>⬜ UX-27 · Low · A fragment's own date and time start today, not at the memory's dates
- **Where:** `ui/add/AddMemoryViewModel.kt:190-198` (`setOwnTime`)
- **What:** On a memory from 2019, turning a fragment's "own date and time" on shows today and today plus an hour, instead of the memory's dates it showed as "Same as the memory" a moment before.
- **Fix:** Start from the memory's start, end and All day.
- **Checked:** read.
- **Status:** Open.

### <a id="ux-28"></a>⬜ UX-28 · Low · OK in a date picker accepts a half-typed date without a word
- **Where:** `ui/add/FormDates.kt:276-279`, `:316-321`
- **What:** In typing mode (always in a short window, such as a phone in landscape), an invalid date gives no selection, so OK closes the picker and nothing changes. In the range picker, an end being retyped counts as none, so OK saves a one-day range and drops the end.
- **Fix:** Enable OK only when the selection is complete (as Material 3's samples do).
- **Checked:** read (Material 3 1.5.0 sources).
- **Status:** Open.

### <a id="ux-29"></a>⬜ UX-29 · Low · Turning a fragment's own time on and off counts as an unsaved change
- **Where:** `ui/add/FormContent.kt:57` (`withoutLooks`), `ui/add/AddMemoryViewModel.kt:190-198`
- **What:** Turning the switch off keeps the fragment's dates, so the form differs from how it was loaded although a save would store the same thing. The edit is then kept on a tab switch, and an Edit request asks "Discard your changes?".
- **Fix:** In `withoutLooks`, leave out the dates of a fragment whose own time is off.
- **Checked:** read.
- **Status:** Open.

### <a id="ux-30"></a>⬜ UX-30 · Low · The memory page's photos, fragments and the presets can only be reordered by dragging
- **Where:** `ui/settings/ColorPresets.kt:198-255` (long press and drag), `ui/memory/MemoryContent.kt` (the reorderable library); there are no custom accessibility actions in the app
- **What:** Screen reader and switch users can't change the order of photos, fragments or colour presets.
- **Fix:** "Move left" / "Move right" (or up / down) `CustomAccessibilityAction`s on each item, which call the existing reorder intents.
- **Checked:** read.
- **Status:** Open.

[↑ Back to index](#index)

---

## <a id="arch"></a>ARCH — Structure / maintainability

### <a id="arch-12"></a>⬜ ARCH-12 · Low · The backup's WAL checkpoint never runs
- **Where:** `backup/BackupManager.kt:101-106` (`query("PRAGMA wal_checkpoint(TRUNCATE)").close()`); AGENTS.md's Backup paragraph
- **What:** `query` only prepares the statement; it runs when the cursor is first moved, and the cursor is closed before that (Android's `SQLiteCursor` steps only in `fillWindow`). So the checkpoint never happens. Backups are still consistent, because the snapshot copies the WAL with the file under a write transaction, but the step and its trace measure nothing, and AGENTS.md describes it as working.
- **Fix:** Delete the step and the sentence (the copy under the lock is enough), or run it (`.use { it.moveToFirst() }`) if a smaller zip is worth it.
- **Checked:** read (Android SDK 37 and androidx.sqlite sources).
- **Status:** Open.

### <a id="arch-13"></a>⬜ ARCH-13 · Low · Docs and comments that contradict the code
- **Where and what:**
  - AGENTS.md (Tests): "No dedicated per-migration tests yet (`TEST-1`)": TEST-1 is fixed, and `RestoreCompatibilityTest` tests the 17→18 migration.
  - AGENTS.md (State): "Keys and defaults are in `util/PreferencesKeys.kt`": the retention default is `BackupRetention.DEFAULT`.
  - AGENTS.md and PERF-5: the re-link "runs on cold start" ([PERF-11](#perf-11)); the WAL checkpoint ([ARCH-12](#arch-12)).
  - `data/MediaThumbnailDao.kt` and `data/AGENTS.md`: pruning only at start-up keeps thumbnails safe for Undo ([DATA-20](#data-20)).
  - `ui/settings/SettingsRoute.kt:170`: "For the logs, not shown: a fixed format", but it uses `ofLocalizedDateTime(MEDIUM)` in the phone's language.
  - `util/LocalMediaUtil.kt` (`saveLink`): "a concurrent edit such as reordering is not overwritten" holds only one way ([DATA-22](#data-22)).
  - `ui/media/MediaViewerViewModel.kt:38`: `currentItemId` is "right when the list changes", but after a rotation the pager's own saved index wins; it is used only for the first page.
  - Orphan comments with nothing under them: `ui/settings/SettingsContent.kt:88`, `ui/add/AddMemoryContent.kt:93`, `res/values/strings.xml:119` and `:319`.
  - `app/src/androidTest/.../screens/SettingsScreen.kt:42` names the labels "Manual Backup" / "Automatic Backup"; they are sentence case.
- **Fix:** Correct each.
- **Checked:** read.
- **Status:** Open.

### <a id="arch-14"></a>⬜ ARCH-14 · Low · Dead code and duplication in the Add form and the location picker
- **Where and what:**
  - `FragmentEditState.id` and `.order` are written (`ui/add/FormContent.kt:117`, `:129`, and the Bundle) but never read.
  - A fragment's `order` is numbered twice: `FormContent.kt:91` and `data/MemoryRepository.kt:65`.
  - The name fallback at `ui/location/PickLocationViewModel.kt:231-233` can't work ([BUG-36](#bug-36)).
  - `PickedSpot.title` (`ui/location/PickLocationContent.kt:225`) nearly repeats `FormPlace.headline` (`ui/add/AddFormUiState.kt:41`); they differ only for an empty address.
  - `TabViewModels.addIfCreated` ([DATA-16](#data-16)).
- **Fix:** Remove or merge each.
- **Checked:** read and grep.
- **Status:** Open.

[↑ Back to index](#index)

---

## <a id="build"></a>BUILD — Build, CI, tooling

### <a id="build-7"></a>⬜ BUILD-7 · Medium · CodeQL has failed on every run since Kotlin 2.5.0
- **Where:** `.github/workflows/codeql.yml:48-59`, `gradle/libs.versions.toml:3` (`kotlinGradlePlugin = "2.5.0"`, since 2026-12-17)
- **What:** Every CodeQL run since 2026-12-17 failed, on master and on every PR: "Kotlin version 2.5.0 is too recent. CodeQL currently supports versions below 2.4.30", then `:app:compileDebugKotlin FAILED`. There has been no security scan since, and every PR carries a red check, which teaches everyone to ignore red checks. AGENTS.md doesn't mention CodeQL.
- **Fix:** Until CodeQL supports Kotlin 2.5, run it only by hand or on a schedule (or let it fail without failing the check), with a comment naming the CodeQL release to wait for; mention it in AGENTS.md.
- **Checked:** the CI logs (`gh run list --workflow codeql.yml`, `gh run view --log-failed`).
- **Status:** Open.

### <a id="build-8"></a>⬜ BUILD-8 · Low · 23 of the 29 Detekt baseline entries name code that no longer exists
- **Where:** `config/detekt/baseline.xml`
- **What:** Entries for `SettingsFragment`, `AddMemoryGroupFragment`, `MapFragment`, `MemoryFragment`, `MemoryFragmentEditAdapter` and `MemoryFragmentAdapter` (all deleted), `DateFilterOption`'s `UseRequire` (no `throw` left) and `PerfUtil`'s `SpreadOperator` and `TooGenericExceptionCaught` (the proxy is gone; it catches `IllegalStateException`). Only `LocalMediaUtil`'s `LongParameterList`, `LogManager`'s `NestedBlockDepth` and four `TooGenericExceptionCaught` are still real. Stale entries hide nothing today, but would let a new issue with a matching signature through.
- **Fix:** `./gradlew detektBaseline`, then check that only those 6 remain.
- **Checked:** read and grep.
- **Status:** Open.

### <a id="build-9"></a>⬜ BUILD-9 · Low · Stale ProGuard rules
- **Where:** `app/proguard-rules.pro:24-26`, `:29-31`, `:37-39`
- **What:** The `@androidx.room.Dao` keep was added so Firebase traces of the DAO proxy were readable ([PERF-2](REVIEW_FINDINGS.md#perf-2)); the proxy is gone. The JaCoCo and `java.lang.management` `-dontwarn`s match nothing in today's release build. The Places rule keeps 2,046 of 2,049 internal Places classes unshrunk, while Places 6.1.0 brings its own rules. Nothing needed is missing: Drive's JSON models, the enum names stored in DataStore and the worker survive minification.
- **Fix:** Drop the DAO and JaCoCo rules; try a minified build with place search without the Places rule, and keep it only if that fails.
- **Checked:** read (the release build's R8 outputs).
- **Status:** Open.

[↑ Back to index](#index)

---

## <a id="test"></a>TEST — Coverage gaps

### <a id="test-7"></a>⬜ TEST-7 · Medium · The UI tests' process death keeps the process, so they can't see what a real one loses
- **Where:** `app/src/androidTest/.../testing/MemoryMapAppRule.kt:140` (`simulateProcessDeath`), `navigation/SavedStateTest.kt`
- **What:** `simulateProcessDeath()` uses "Don't keep activities": the activity and its ViewModels are rebuilt from saved state, but the process, its objects and their identity hashes stay. [BUG-24](#bug-24) (state keyed by an identity hash) and [DATA-15](#data-15) (a save that finished after the state was saved) only show after a real process death, and `SavedStateTest` passes with both. The instrumentation runs in the app's process, so a test can't kill it from inside.
- **Fix:** A small script next to `scripts/ui-tests.sh` (adb: open a screen, Home, `am kill`, return, dump the screen), run for each screen's saved state: the open questions and pickers, the draft, a save finished in the background. The one used for [BUG-24](#bug-24) is a start (launch with `am start -n …/.MainActivity`, since `monkey` may pick LeakCanary's launcher activity in debug builds).
- **Checked:** reproduced ([BUG-24](#bug-24)).
- **Status:** Open.

### <a id="test-8"></a>⬜ TEST-8 · Low · The map's camera and selection logic has no unit tests
- **Where:** `app/src/test/.../ui/map/MapViewModelTest.kt` (covers only `overlapsDateFilter`)
- **What:** `onPinsChanged`, `handleFocus`, `widenFilterFor`, `pickQuickFilter`, `onShown` and `onMapSized` are the map's most order-sensitive code, and the map's UI tests can't see the camera. [BUG-37](#bug-37), [BUG-38](#bug-38) and [BUG-39](#bug-39) all live there.
- **Fix:** Robolectric tests that build `MapViewModel` on `inMemoryDatabase()` with a fake `AppServices.location`, drive `onPinsChanged`, and check `uiState.cameraRequest` and `selection`.
- **Checked:** read.
- **Status:** Open.

### <a id="test-9"></a>⬜ TEST-9 · Low · The Add form's edit requests and save interleavings, and the location picker, have no unit tests
- **Where:** `app/src/test/.../ui/add/AddMemoryViewModelTest.kt`; nothing for `PickLocationViewModel`
- **What:** `handlePendingEdit` / `confirmEdit` / `cancelEdit` / `closeUnchangedEdit`, the date ordering in `withDateTime`, and saves that overlap other intents ([BUG-27](#bug-27), [BUG-34](#bug-34)) aren't unit-tested; neither are the picker's late-result guards ([BUG-35](#bug-35), [BUG-36](#bug-36)).
- **Fix:** JVM or Robolectric tests with a fake `PlaceSearch`, a fake `LocationService` and a repository whose save can be held.
- **Checked:** grep.
- **Status:** Open.

### <a id="test-10"></a>⬜ TEST-10 · Low · Drive's consent flow is never tested, and one map check can never fail
- **Where:** `app/src/androidTest/.../fakes/FakeAccountService.kt:26` (`authorizeDrive` always returns `Granted`), `settings/SettingsTest.kt:96`
- **What:** The consent screen, a declined consent, "Allow access" with a consent screen, and a rotation or process death during them are never run; [BUG-28](#bug-28) and [BUG-41](#bug-41) live there, and AGENTS.md doesn't list them among what the tests leave out. `MapScreen.assertMarkerGone("2 Memories")` looks for a title that doesn't exist (a shared pin is "2 memories", `plurals/memories_here`), so it always passes.
- **Fix:** Let the fake return `NeedsConsent` with a `PendingIntent` to a small test activity that answers OK or Cancel; change the check to "2 memories".
- **Checked:** read.
- **Status:** Open.

[↑ Back to index](#index)

---

## <a id="i18n-a11y"></a>I18N / A11Y

### <a id="i18n-3"></a>⬜ I18N-3 · Low · Two dialogs take "Cancel" from Android instead of the app's strings
- **Where:** `ui/settings/SettingsRoute.kt:158`, `:160` (`android.R.string.cancel`); `android.R.string.ok` in `ui/add/FormDates.kt`
- **What:** "Delete backup?" and the media access question before a restore show the phone's own word for Cancel (Hungarian "Mégse" next to English text), while the other questions use the app's `R.string.cancel`. AGENTS.md says shown text comes from `strings.xml`.
- **Fix:** Use `R.string.cancel`, and add an `ok` string.
- **Checked:** read.
- **Status:** Open.

### <a id="a11y-3"></a>⬜ A11Y-3 · Low · Backup and restore results, progress and list problems are never announced
- **Where:** `ui/settings/Backups.kt:212-267` (`ResultBanner`, `BackupListProblem`), `ui/settings/SettingsContent.kt:492-518` (`BusyCard`); there is no `liveRegion` in the app
- **What:** For a backup, restore or delete, the result line ("Backup successful", "Backup failed. There's no internet connection…") is the only feedback, and a TalkBack user hears nothing when it appears or when the busy card's status changes. Snackbars are announced; these aren't.
- **Fix:** `semantics { liveRegion = LiveRegionMode.Polite }` on the result text, the list problem and the busy status.
- **Checked:** read; check with TalkBack.
- **Status:** Open.

### <a id="a11y-4"></a>⬜ A11Y-4 · Low · A missing photo's tile is announced only as "Open photo"
- **Where:** `ui/common/MediaTile.kt:98-110`, `:165-171`; `ui/memory/MemoryMedia.kt:40`
- **What:** The tile's description "Open photo" replaces the text it shows ("Photo · 2.1 MB · date"), so a screen reader user can't tell a missing photo from a normal one, and the tap opens the missing-photo sheet, not the viewer.
- **Fix:** Another description for missing tiles ("Missing photo, taken …"), or a `stateDescription`.
- **Checked:** read. `ControlNamesTest` only checks that a name exists.
- **Status:** Open.

### <a id="a11y-5"></a>⬜ A11Y-5 · Low · The marker colour row doesn't say whether its sliders are open
- **Where:** `ui/add/FormParts.kt:120-134` (`clickable` without state; the chevron has no description)
- **What:** TalkBack reads "Marker color, double-tap to activate", with no expanded or collapsed state.
- **Fix:** `semantics { stateDescription = …; expand { } / collapse { } }`, or an `onClickLabel`.
- **Checked:** read.
- **Status:** Open.

[↑ Back to index](#index)

---

## <a id="state"></a>STATE — Implicit state machines

An implicit state machine is a set of loosely related variables (booleans, nullable fields, jobs, `pendingX` fields) that together encode a lifecycle or mode with no single type of its own. The types then allow combinations that mean nothing, and the transitions are spread over many functions. This section lists the ones whose illegal combinations are *reachable* (each links the bugs they cause), with a sketch of an explicit type. Fixing the linked bugs one by one is possible; making the state explicit is what keeps them from coming back.

Already explicit and good: `Detail` and `Tab` (the shell's back stack and tabs), `MapCameraRequest`, `SaveResult` and `SaveNotice`, `MissingMediaSheetViewModel.State` and `Outcome`, `MyLocationStep`, `Question` in Settings (with its Saver), `PickerRequest` in the form's dates, `DriveProblem`, `DriveAuthorization`, `AutomaticBackupStatus` and `AutomaticBackupOutcome`, `BackupRetention`, `StoredUriState` and `RelinkReason` in the re-link report, `ShellMessage`, `FormPart`, `PanelSize`, the Timeline's `FlashState`.

Fine as they are: the memory page's `Relink(running, status)`; `SerialRunner` and `MediaRelinker`'s progress; `MediaDetailsBackfill.running`; the backup lock with `BackupTempFiles`; the Timeline's scroll and scroll-to-top requests (both can be set, and the last scroll wins); the Add form's edit request (`pendingEdit` with the question), apart from its interplay with a save ([STATE-1](#state-1)); the missing-photo sheet's two questions; the drag state of the preset swatches; the shell's `mediaViewerShown` / `locationPickerShown`, which follow the entries' lifecycle on purpose.

### <a id="state-1"></a>⬜ STATE-1 · Medium · The Add form's save is a mode nobody can see
- **Where:** `ui/add/AddMemoryViewModel.kt`: `form` :86, `unchangedContent` :140, `editingMemoryId` :110, `_isSaving` :78, `_pendingEdit` :99, `formVersion` :122, `showErrors` :125, `pickedUris` :97, `pickingFragment` :114, `isScreenShown` :119; the route's `askingFor` and `askingToClear`
- **States:** New (unchanged / changed), Editing(id) (unchanged / changed), each optionally Saving(snapshot). Transitions: an intent → changed; Clear → New; tab switch with an unchanged edit → New (`closeUnchangedEdit`); Save → Saving; success → New (`onSaved`); failure → back as it was; a loaded edit → Editing(id).
- **Reachable illegal combinations:** Saving while the form differs from the snapshot (typing during the save); Saving while `editingMemoryId` names another memory (an edit confirmed during the save); Saving while asking whether to discard the draft that is being saved ([BUG-27](#bug-27)). The saved state holds the form but not whether it was saved ([DATA-15](#data-15)). `formVersion` isn't saved while the text fields' saved text is keyed by it ([BUG-24](#bug-24)).
- **Sketch:**
  ```kotlin
  sealed interface FormMode { data object New : FormMode; data class Editing(val memoryId: Int) : FormMode }
  data class Saving(val snapshot: FormContent, val mode: FormMode, val generation: Int)
  private var mode: FormMode = FormMode.New      // replaces editingMemoryId
  private var saving: Saving? = null             // replaces _isSaving; the form is read-only while it is set
  private var generation = 0                     // replaces formVersion; saved with the draft
  // onSaved: clear the form only if generation == saving.generation; edit requests wait while saving != null
  ```
- **Status:** Open.

### <a id="state-2"></a>⬜ STATE-2 · Medium · Settings' "busy" is one slot shared by overlapping operations
- **Where:** `ui/settings/SettingsViewModel.kt:55-56` (`busy`, `refreshing`), written by `startBusy` / `endBusy` from sign-in, the authorization, backups, restores, deletes, list loads, re-links (`AccountFlow`, `SettingsViewModel`) and "Send logs" (`SettingsRoute`)
- **States:** Idle, SigningIn, Authorizing(for a backup or the list), Running(backup / restore / delete, status), LoadingList(quiet, pulled), Relinking, PreparingLogs; several can run at once.
- **Reachable illegal combinations:** busy with nothing running (a cancelled authorization); idle while something runs (an overlapping list load's end) ([BUG-28](#bug-28)).
- **Sketch:**
  ```kotlin
  private val running = MutableStateFlow<Map<Long, String?>>(emptyMap())   // operation id -> its status
  private suspend fun <T> busy(status: String?, block: suspend (setStatus: (String?) -> Unit) -> T): T {
      val id = nextId++
      running.update { it + (id to status) }
      try { return block { s -> running.update { m -> m + (id to s) } } } finally { running.update { it - id } }
  }
  // uiState.busy: the newest status while the map isn't empty
  ```
- **Status:** Open.

### <a id="state-3"></a>⬜ STATE-3 · Medium · Memory ids are held across a restore with nothing marking the restore
- **Where:** id holders: `AddMemoryViewModel.editingMemoryId` (kept through process death), the Undo window ([STATE-4](#state-4)), `MemoryViewModel.memoryId`, `MissingMediaSheetViewModel.item`, `ColorPresetsModel`'s selected preset; `BackupManager.restoreBackup` tells none of them
- **What:** A restore starts a new "generation" of ids, but no value says so. The holders that write are guarded already (`isStill`, the guarded `updateMediaLink`), apart from the open edit and the Undo ([DATA-13](#data-13)) and the preset editor ([BUG-43](#bug-43)).
- **Sketch:** `val generation: StateFlow<Int>` on `MemoryRepository`, bumped by a restore. An edit, a pending delete and a selected preset remember it when they start, and compare it before they write.
- **Status:** Open. [DATA-13](#data-13) guarded the open edit and the Undo without a generation (by what the memory stores, and by its id being free), which a preset editor can't use as is ([BUG-43](#bug-43)).

### <a id="state-4"></a>⬜ STATE-4 · Medium · The Undo window exists only as a coroutine's local variables
- **Where:** `ui/shell/ShellActions.kt:107-125` (`deleted`, `undone`), `data/MemoryRepository.kt:98-122` (`delete`, `undoDelete`, `finishDelete` keep no record)
- **States:** Live → delete → PendingUndo; PendingUndo → Undo → Live (new media and fragment ids); PendingUndo → timeout, swipe, another delete or recreation → Final (grants released, backup); PendingUndo → process death → Final without clean-up (documented).
- **Reachable illegal combinations:** a thumbnail prune during PendingUndo ([DATA-20](#data-20)); a grant release during PendingUndo from a save, a re-link, the sheet or the form ([DATA-12](REVIEW_FINDINGS.md#data-12)'s "left as is"); an Undo after a restore ([DATA-13](#data-13)); the form's media read through a flag that is false after a recreation ([DATA-16](#data-16)).
- **Sketch:**
  ```kotlin
  // In MemoryRepository
  private val pendingDeletes = ConcurrentHashMap<Int, PendingDelete>()       // delete() adds; undo/finish remove
  data class PendingDelete(val deleted: MemoryGroupWithMedia, val generation: Int)
  fun heldByPendingDeletes(): Held   // the URIs and signatures that releaseUriGrantsIfUnused and the prune skip
  ```
- **Status:** Open.

### <a id="state-5"></a>⬜ STATE-5 · Low · Whether a photo is missing lives in a cache nobody can observe
- **Where:** `util/LocalMediaUtil.kt:57` (`relinkNeeded: ConcurrentHashMap<LinkKey, Boolean>`, cleared and refilled by each run)
- **States per item:** unknown → checked (missing / present); every run clears and refills; a successful link marks the new key present.
- **Missing transitions:** a replacement with an identical key; no signal to the screens when a run changes an answer without writing a row ([BUG-29](#bug-29)); the viewer doesn't consult it at all ([BUG-25](#bug-25)).
- **Sketch:** an observable, versioned cache: `val version: StateFlow<Long>` bumped by each run and replacement, `forget(item)`, and `missingIds(items)` ([PERF-12](#perf-12)); screens combine `version` into their state.
- **Status:** Open.

### <a id="state-6"></a>⬜ STATE-6 · Low · Settings' Drive authorization purpose and backup list ownership
- **Where:** `ui/settings/SettingsViewModel.kt:96-102` (`backupsLoadedForEmail`, `backupListFailure`, `isBackupRequested`), `:51-55` (`backups`, `backupListProblem`, `refreshing`), `ui/settings/AccountFlow.kt:99-133`
- **Authorization:** None → Authorizing(purpose) → Granted → backup or list | AwaitingConsent(purpose) → result. The purpose is a boolean that isn't saved, so it is lost on process death ([BUG-41](#bug-41)); after a cancelled authorization it is left set (harmless, every request resets it).
- **Backup list:** NotLoaded, Loading, Loaded(email, items), Failed(email, last items, problem, consent), spread over five fields. A list of account A can be shown while B is signed in ([BUG-42](#bug-42)).
- **Sketch:**
  ```kotlin
  enum class PendingAuthorization { NONE, LIST, BACKUP }   // in SavedStateHandle
  data class BackupList(val email: String, val items: List<BackupItem>, val problem: DriveProblem? = null, val consent: IntentSender? = null)
  // a result is applied only if its email is the signed-in one
  ```
- **Status:** Open.

### <a id="state-7"></a>⬜ STATE-7 · Low · The map camera's mode is spread over five flags
- **Where:** `ui/map/MapViewModel.kt`: `isInitialZoomDone` :98, `isLocationUnknown` :101, `shouldFitNextPins` :104, `showsAllPins` :214, `mapSize` :222, and `cameraRequest`; also `screen` :125, a whole `MapUiState` whose pins, filter and counts are always defaults
- **States:** FirstLook (nothing moved it), ShowsAll (the last move fitted all pins; fit again on resize), Free (a hand, a tap or a request moved it), plus a one-shot "fit the pins of filter F". Transitions: a found location → Free; no location and pins → ShowsAll; a Fit → ShowsAll; a hand move, tap, my location or show-on-map → Free; a filter pick → fit armed; pins of that filter → ShowsAll.
- **Reachable illegal combinations:** "fit armed" while Free with no pin change coming ([BUG-38](#bug-38)); a first fit of pins from before the filter loaded ([BUG-38](#bug-38)). The "show on map" pipeline (`_pendingFocus` → `pendingSelection`) is fine once [BUG-39](#bug-39)'s stale-pins case is fixed.
- **Sketch:**
  ```kotlin
  private sealed interface CameraMode {
      data object FirstLook : CameraMode
      data object ShowsAll : CameraMode                    // fit again on resize
      data object Free : CameraMode
      data class FitWhen(val filter: DateFilter) : CameraMode
  }
  data class Pins(val filter: DateFilter, val pins: List<MarkerableCluster>)   // every filter change emits
  private data class ScreenState(val selection: MarkerSelection?, val isStatsVisible: Boolean, val showsMyLocation: Boolean, val cameraRequest: MapCameraRequest?)
  ```
- **Status:** Open.

### <a id="state-8"></a>⬜ STATE-8 · Low · The location picker's lookups are guarded by coordinate equality, and two sources aren't guarded at all
- **Where:** `ui/location/PickLocationViewModel.kt`: `spot` (four saved-state keys) :53-64, `activeAutocompletePlaceId` :67, `isLookingUp` :70, `OPENED` :92; outside it the `lastLocation` listener :180 and the "my location" callback (`ui/common/MyLocation.kt:154`)
- **States:** Nothing; Picked(spot) with its address being looked up; Picked(spot) settled; SearchLookup(placeId) with no spot.
- **What:** Late results of the address lookup and of Place Details are dropped by comparing coordinates and the place id; the two location sources sit outside the machine, which is how [BUG-35](#bug-35) happens.
- **Sketch:**
  ```kotlin
  sealed interface Lookup {
      data object None : Lookup
      data class Address(val pick: Int) : Lookup
      data class Search(val placeId: String, val pick: Int) : Lookup
      data class MyLocation(val pick: Int) : Lookup
  }
  // every pick bumps `pick`; a result applies only while lookup.pick is still its own
  ```
- **Status:** Open.

### <a id="state-9"></a>⬜ STATE-9 · Low · The colour preset editor keeps a copy of the selected preset
- **Where:** `ui/settings/ColorPresetsModel.kt:47-52` (`savedPresets`, `selectedPreset`, `pendingNewPresetId`, `saveOrderJob`) and the UI state's `color`, `selectedPresetId`, `changed`, `newPresetId`
- **What:** `selectedPreset` is a copy of a row, which drifts from the stored one: after `save` returns ([BUG-43](#bug-43)), after a restore ([BUG-43](#bug-43)), and for a moment after a reorder.
- **Sketch:** keep `selectedId: Int?` and `edited: Boolean` instead of the copy, and take the selected row from `savedPresets`. That removes `save`'s re-selection and `delete`'s own clearing.
- **Status:** Open.

### <a id="state-10"></a>⬜ STATE-10 · Low · The video page and the missing-photo sheet have states their types don't name
- **Video page** (`ui/media/MediaViewerContent.kt:182-197`): the player's created / prepared / playing / paused states follow only `isCurrent`, not the lifecycle, and aren't saved ([BUG-26](#bug-26)). Tie them to the lifecycle and keep the position and play state.
- **Missing-photo sheet** (`ui/memory/MissingMediaSheetViewModel.kt:61-75`): `State` is sealed, but the loaded item, thumbnail and memory media are plain fields beside it, and a running action has no state at all ([BUG-44](#bug-44)). Sketch:
  ```kotlin
  sealed interface State {
      data object Loading : State
      data class Looking(val progress: String?) : State
      data class Ready(val item: MediaItem, val thumbnail: ByteArray?, val others: List<MediaItem>, val search: Search, val working: Boolean) : State
      data object Found : State
      data object Done : State
  }
  sealed interface Search { data object NeedsAccess : Search; data class NotFound(val nearby: List<NearbyFile>, val wider: Boolean, val dateKnown: Boolean) : Search }
  ```
- **Status:** Open.

[↑ Back to index](#index)

---

## Checked and found fine

Traced during this review and found correct, so they needn't be reviewed again:
- **Re-link writes** (`updateMediaLink`, `replaceMedia`, `fillDetails`) are guarded by URI and signature, so a restore that reuses ids during a run changes nothing. `releaseUriGrantsIfUnused` releases only the URIs it is given, reads the database again first, and walks a copy of the grant list.
- **`SerialRunner`:** a request behind run N starts N+1, and later requests share it; a failed run isn't shared. `MediaRelinker.relink` cancels only the waiting, not the run, and logs a failed run.
- **Backup snapshot and restore:** the copy runs under `BEGIN IMMEDIATE`, so no commit or checkpoint runs during it. `replaceAll` is one transaction (children deleted first), orphan rows and unused thumbnails are left out, and a cancelled restore rolls back.
- **Automatic backup replaced while uploading:** the blocking upload finishes and trimming is skipped at the next suspension; the replacement waits for the lock. At worst there is one extra backup.
- **Drive calls:** `withFreshToken` retries a 401 once, then counts it as needing access. `collectAllPages` stops on a repeated or blank page token. `BackupZip.extract` writes only its own names, checks canonical paths and caps the size.
- **Schema:** `19.json` matches the entities (columns, defaults, indices, foreign keys with cascade), and the migration chain from 1 to 19 is complete.
- **Undo window:** every way out (Undo, timeout, a second delete, the scope cancelled by a recreation) ends in exactly one of `undoDelete` or `finishDelete`, both in `applicationScope`.
- **The shell:** hidden tabs are capped at `STARTED`, their Back handlers are off, and their scrolls, flashes, camera moves and requests wait for `RESUMED`. The memory pager keeps its page by memory when others are added or removed.
- **Dates:** the Material 3 pickers' UTC milliseconds are converted in the date's own zone, and the map filter compares `LocalDate`s inclusively, with all-day memories ending at `LocalTime.MAX`.
- **Antimeridian:** `MarkerableCluster` and `MarkerClustering` wrap longitudes, the clustering distance is correct across ±180°, and `LatLngBounds` extends toward the nearer side.
- **Media reads:** cursors, streams, `ExifInterface` and `MediaMetadataRetriever` are closed; `loadThumbnail` uses software bitmaps, so reading pixels is safe. MediaStore queries by id include trashed and pending rows, so a photo in the gallery's trash still counts as present (it is still readable).
- **Release build:** Drive's JSON models, the enum names stored in DataStore and the WorkManager worker survive minification. Workflows interpolate no `github.event` values, have least-privilege permissions and pinned actions, and pass the keystore through `env`. `data_extraction_rules.xml` excludes the database and the DataStore.
