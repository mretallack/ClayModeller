# F-Droid Release Plan — v1.1.0

## Current Status

- **App ID**: `uk.org.retallack.claymodeler`
- **Current F-Droid version**: 1.0.0 (versionCode 1), added Jul 15, 2026
- **F-Droid metadata**: https://gitlab.com/fdroid/fdroiddata/tree/master/metadata/uk.org.retallack.claymodeler.yml
- **AutoUpdateMode**: `Version` (auto-detects new tags)
- **UpdateCheckMode**: `Tags` (scans git tags)

## How F-Droid Auto-Updates Work

Your app is set up with `AutoUpdateMode: Version` and `UpdateCheckMode: Tags`. This means:

1. F-Droid's `@checkupdates-bot` periodically scans your GitHub repo for new tags
2. When it finds a new tag, it reads the `versionName` and `versionCode` from your `build.gradle.kts`
3. It automatically creates a new build entry in the fdroiddata metadata
4. F-Droid's build server then builds the APK from source at that tag
5. Once built and signed by F-Droid, the new version appears in the repo

**You don't need to manually edit fdroiddata** — just tag and push.

## Release Steps

### 1. Prepare the Release (already done)

- [x] Bump `versionCode` to 2 and `versionName` to "1.1.0" in `app/build.gradle.kts`
- [x] Update dependencies in `gradle/libs.versions.toml`

### 2. Update Changelog

- [ ] Update `CHANGELOG.md` with v1.1.0 changes
- [ ] Create fastlane changelog: `fastlane/metadata/android/en-US/changelogs/2.txt`
  - File name must be `{versionCode}.txt` (so `2.txt` for versionCode 2)
  - Max 500 characters
  - This is what F-Droid shows as "New in version X.X.X"

### 3. Remove CI continue-on-error

- [ ] Remove `continue-on-error: true` from gradle wrapper validation in `.github/workflows/android-ci.yml`

### 4. Verify Build

```bash
./gradlew clean assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

### 5. Commit and Tag

```bash
git add -A
git commit -m "Release: v1.1.0 - dependency updates"
git tag -a v1.1.0 -m "Release 1.1.0 - dependency updates and maintenance"
git push origin master
git push origin v1.1.0
```

### 6. Create GitHub Release

```bash
gh release create v1.1.0 --title "v1.1.0" --notes-file CHANGELOG_EXCERPT.md
```

Or create via GitHub UI. The CI workflow will build and attach the signed APK.

### 7. Wait for F-Droid

After pushing the tag:
- `@checkupdates-bot` detects the new tag (runs periodically, usually within a day or two)
- It opens an MR on fdroiddata to add the new version's build entry
- F-Droid's build server builds the app (can take a few days to a week)
- Once built, it appears in the F-Droid repo

**Typical timeline**: 3-7 days from tag push to appearing in F-Droid.

You can monitor progress:
- Check for bot MRs: https://gitlab.com/fdroid/fdroiddata/-/merge_requests?search=claymodeler
- Build status: https://monitor.f-droid.org/

## Important Notes

### Tag Format
The tag must match what F-Droid expects. Based on your metadata, just use `v1.1.0` format (the bot extracts version from `build.gradle.kts`, not the tag name).

### Build Reproducibility
F-Droid builds from source at the tagged commit. Ensure:
- The tagged commit builds successfully with `./gradlew assembleRelease`
- No proprietary dependencies or non-free components
- `dependenciesInfo` block disabled (already done — `includeInApk = false, includeInBundle = false`)

### Fastlane Changelog Character Limit
F-Droid enforces a 500-character limit on changelogs. Keep `changelogs/2.txt` concise.

### If Something Goes Wrong
- If the bot doesn't pick it up within a week, you can manually open an MR on fdroiddata
- If the build fails, check the build log at https://f-droid.org/repo/uk.org.retallack.claymodeler_2.log.gz (available after build attempt)
- Common issues: missing SDK components, Gradle version incompatibilities, non-reproducible builds
