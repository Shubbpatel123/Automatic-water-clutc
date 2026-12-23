# Auto Water Clutch — Fabric 1.21.11

## Build the JAR using only your phone

1. Extract this ZIP on your phone (ZArchiver or another archive app).
2. On GitHub, create a new repository named `AutoWaterClutch`.
3. Upload the **contents of the `AutoWaterClutch-Fabric-1.21.11` folder** to the repository root. Make sure `.github/workflows/build.yml` is included. If GitHub's mobile upload screen hides dot-folders, use GitHub in your browser with **Desktop site** enabled.
4. Open the repository's **Actions** tab.
5. Select **Build Fabric mod** and tap **Run workflow** (or wait for the first push build).
6. Open the completed workflow run, scroll to **Artifacts**, and download `AutoWaterClutch-Fabric-1.21.11`.
7. Extract the artifact ZIP. The `.jar` inside `build/libs` is the mod file.

## Important
This workflow builds the project in GitHub's cloud. A successful workflow is not yet proof that the clutch works in every world/server. Test in a single-player creative world first.
