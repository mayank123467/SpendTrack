# SpendTrack

Offline expense tracker — auto-ready for SMS (Step 3) + manual cash entry with dashboard.

## Features (Step 2)
- Dashboard: Today / This Week / This Month, last 7 days chart, category breakdown, monthly budget progress
- Transactions: search, category filter, delete with confirm
- Add/Edit: amount, date, category, note, mode (Cash/UPI/Card)
- Settings: monthly budget, Export CSV, Clear All, About (Contact: mayankparekh567@gmail.com)
- All data on device only. No login. No sample data.

## Upload guide (phone, GitHub app / website)
1. Go to github.com/mayank123467 → New repository
2. Name: SpendTrack, Public, Create
3. On repo page tap Add file > Upload files (not code paste)
4. Upload SpendTrack.zip → GitHub extracts? First unzip on phone:
   Actually upload these files/folders at repo root: settings.gradle.kts, build.gradle.kts, gradle.properties, app/, .github/
   Easiest: unzip SpendTrack.zip, then upload the unzipped folder contents.
5. Tap Commit changes
6. Go to Actions tab → wait for Build SpendTrack to finish (green)
7. On tag v1.0: Settings > Tags? Or push tag to get Release APK.
   Simpler: Actions run → Artifacts → download APK → install on phone.

Button labels stay in English in GitHub.

## Space
Package: com.mayank.spendtrack — set in app/build.gradle.kts

## Next (Step 3)
SMS receiver + permissions + parser + dedupe by smsHash + scan inbox last 30 days.
