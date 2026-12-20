# Wilfred, Portfolio

React + Vite portfolio with a blog, a built-in admin panel, testimonials, dark mode, analytics and SEO, deployed on Vercel.

## Updating safely (keeps your /admin edits)

The admin saves edits straight to GitHub (`content/*.json`, `public/cv.pdf`, `public/images/*`). If you unzip a new `portfolio.zip` over your folder, those files are replaced with older copies and your edits are lost. Use the update script instead:

```
./scripts/safe-update.sh ~/Downloads/portfolio.zip
git add . && git commit -m "your message" && git push
```

It pulls your latest edits first, copies only the code from the zip, and only adds content files that do not exist yet. If an update needs a content change (for example a new setting), the notes will tell you to make it in `/admin`.

## Tags manager and bulk actions (Nov 2026)

Web-only change: deploy as usual, no APK rebuild needed. Both live in **Blog posts**, above the post list.

- **Select.** Press Select, tap posts to tick them (or **All** to tick every post in the current filter), then **Publish**, **Make drafts** or **Delete**. Like every other edit these only change the list on screen: an Undo is offered at once, and nothing is on the site until you press Save. Publishing a post dated in the future makes it Scheduled, as it does one at a time. Deleting asks first.
- **Tags.** The Tags button lists every tag across published posts and drafts with how many posts use it. **Rename** changes it on every post at once. Type the name of a tag that already exists (capitals do not matter) and the two are **merged**; a post that had both ends up with one. A post with no tags of its own gets tags chosen from its title and summary, so renaming one of those gives those posts their own tags (the screen says how many). Undo restores every post's tags exactly. Removing a tag from every post is not offered: a post left with no tags falls back to the automatic ones, so the tag would come back. Tags on projects are separate and are not touched.
- **One commit.** When a save changes both posts and drafts (a post was published or made a draft), the two files are now saved in a single commit: all or nothing, so a failure cannot leave a post in both files or in neither, and the site rebuilds once instead of twice. If either file changed elsewhere since you opened it, nothing is saved and you are asked to reload, as before. A change to only one file is saved as before.
- **Where the code is.** `admin/tagTools.js` and `admin/bulkTools.js` (the rules), `admin/builder/TagsManager.jsx`, the select mode in `admin/sections/PostsEditor.jsx`, `commitFiles` in `api/_lib/github.js` and the `?batch=1` save in `api/admin/content.js` (no new serverless function).

## Image library (Nov 2026)

Web-only change: deploy as usual, no APK rebuild needed. It sits under **More, Images**.

- **Browse.** Every image in the repo with a thumbnail, size, age and where it is used ("Used in Projects: Wynmail"). Filter by All, Unused or In use.
- **Reuse.** Every image picker (project screenshot, profile photo, post cover) has a **From library** button next to Choose image, so you can pick a picture that is already uploaded. The library only shows the picture list, so it opens quickly. Pictures inserted inside a post body (the post editor's image button) still upload new ones for now.
- **Clean up.** Tick unused images (or **Select all unused**) and press Delete. They are removed in a single commit, so the site rebuilds once. Git keeps the old copies, so one can still be restored from GitHub's history.
- **Safety rules, enforced on the server.** Only images this admin uploaded (public/images/<folder>/<time>-<name>) can be deleted. Images that came with the site (avatar.jpg, the original project shots) are never offered, because the site's code may use them directly. An image counts as used if its path appears anywhere in your content (projects, posts, drafts, site settings, testimonials, skills), including pictures inside a post. Images uploaded in the last 24 hours are kept, because they may belong to something you have not saved yet. Usage is checked again at the moment of deleting, and if your content cannot be read, nothing is deleted.
- **GitHub requests.** Opening the library costs about 8 requests (one for the branch, one for the file list, one per content file), the picker 2. A delete costs 4 more. It uses the admin's normal saving token.
- **Where the code is.** `api/_lib/imageLibrary.js` (the rules), `api/_lib/github.js` (`listTree`, `deleteFiles`), the `GET` and `delete` parts of `api/admin/upload.js` (no new serverless function), `admin/sections/Images.jsx`, `admin/ImageLibraryPicker.jsx`.

## Push alerts and background checks (APK 1.4, Dec 2026)

**Needs the APK rebuilt** (the phone decides what to announce). Version 2.1.0 of the site, APK 1.4. After installing the new APK, open Overview, Phone alerts and turn alerts on again: a reinstall (and above all an uninstall first) clears the app's settings, so alerts stay off until you do.

- **A notice for every push.** Besides "checks failed" and "passing again", the phone now says when a push's checks are **running** and when the push **passed**. They share one notification per repo, so "running" is replaced by "passed" (or by "checks failed", which keeps its loud channel). A new switch, "A push starts, or passes its checks", turns the running and passed notices off without touching the failure alerts. They arrive on their own quiet channel, "Pushes" (Android settings, Notifications, Pushes, if you want sound).
- **What it cannot do.** The app still checks about every 15 minutes: a short run can finish between two checks, so you then get "passed" or "checks failed" late and never "running". For notices the second a run starts, GitHub would have to push to the phone (Firebase or ntfy), which needs a push service set up. Repos with no checks at all have nothing to report.
- **Why alerts were silent.** Android holds back background work while the phone is idle, and phone makers (Infinix, Tecno, Xiaomi and others) hold it back harder. Phone alerts now shows an **Allow background** button that asks Android to let the app run, and a red note when the last check was more than an hour ago. Also allow auto-start for the app and lock it in the recent apps list on those phones.
- **Where the code is.** Server: `phoneCi` in `api/_lib/githubMonitor.js` (new `running` list, sent as `ciRunning` by `api/admin/alerts.js`; the old `ci` list is unchanged, so APK 1.3 keeps working). App: `RunAlerts.java` (the decision), `AlertWorker.java`, `Alerts.java` (new channel and switch), `AdminBridge.java` (`openBatterySettings`, `unrestricted`), the new `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` permission. Web: `admin/sections/PhoneAlertsCard.jsx`, `admin/native.js`.

## Repo alerts and a failing-repos note (APK 1.3, Nov 2026)

**Needs the APK rebuilt** (the phone decides what to announce, so a new kind of alert is new Android code). No new token permissions: it reads the same data as the Repos screen.

- **Phone alerts.** A new switch under Overview, Phone alerts: "A repo's checks fail, or pass again". The phone tells you when a repo's latest push on its default branch fails its checks, again if it is still failing after a newer push, and when it is passing again (for example after you press Re-run). Tapping the notification opens Repos. Failures on pull-request or feature branches do not count.
- **Quiet by design.** The first check only notes how every repo is, so repos that have been failing for weeks are not announced. A failure is announced once per commit. Repos that are only running, or have no checks, are left out, so the phone keeps the last clear state it saw. What it saw is remembered even with the switch off, so turning it on later announces nothing old. Like the other alerts it can arrive several minutes late while the phone is idle.
- **Overview.** When a repo is failing a red line at the top says so, and when a repo only needs attention it is amber. Either opens Repos. When every repo is fine it is not there. The phone treats needs-attention as a failure, so it alerts for it too.
- **GitHub allowance.** The alerts check adds one repo-list request per token and phone check (about 4 an hour) and the answer is shared with the Repos screen's 45-second copy; the GraphQL call has its own allowance. Diagnostics shows what is left.
- **Where the code is.** Server: `repoChecks` in `api/admin/alerts.js` and `phoneCi` in `api/_lib/githubMonitor.js`. App: `RunAlerts.java` (the decision, pure logic), `AlertWorker.java`, `Alerts.java` (channel and switch), `AdminBridge.java`. Web: `admin/sections/RepoStrip.jsx`, `PhoneAlertsCard.jsx`.

## Repos and Diagnostics (Nov 2026)

Web-only change: deploy as usual, no APK rebuild needed. Both sit under **More** on phones and in the sidebar on wider screens.

- **Repos.** Every GitHub repo you can see, newest push first, with whether the latest push passed its checks (Passing, Failing, Running, No checks). Failing repos are listed first, and tapping a row opens GitHub on the failed run. "Recent pushes" lists the latest commits across all repos. It refreshes every minute while open, and shows the last answer straight away from the device.
- **Red, amber, green.** Green (Passing): the latest commit's checks passed and no workflow's latest run failed. Red (Failing): the latest commit's checks failed, so the push itself is broken. Amber (Needs attention): the commit is fine but the latest run of some workflow on the default branch failed, for example a scheduled (cron) job such as a reminders workflow, which can fail while the latest commit stays green. The row says which workflow ("Reminders failed 3 hours ago") and its failed run opens by itself. A workflow whose last run was more than 14 days ago is not counted. Workflow runs are read once per repo and kept for 5 minutes. While a run is in progress that repo is looked at again every 15 seconds (the Repos screen refreshes every 20 seconds, and an open repo or run follows it every 15 seconds) until it finishes; a run "in progress" for more than 30 minutes counts as stuck, not busy. The Refresh button and a Re-run skip the wait and ask GitHub straight away; those are conditional requests, which GitHub does not count against your allowance when nothing changed. If the token cannot read Actions, Repos falls back to the commit's checks.
- **Runs, errors and re-run.** Tap a repo to open its latest workflow runs. Tap a run to see its jobs, the step that failed and the error from the log. **Re-run failed jobs** (or **Re-run all**) starts it again after a confirmation, and **Copy for Claude** copies the repo, commit, failed step, errors and the end of the log as one block to paste into a chat. Re-running needs the token's **Actions** permission set to **Read and write**; with read-only it says so. Re-running a workflow that deploys will deploy again.
- **Diagnostics.** Whether GitHub (saving and the Repos view), Wynmail (including its email queue) and Pulse are answering, how much GitHub allowance is left, token expiry warnings, and the admin's version and commit. "Copy report" puts it all in one block of text with no secrets in it.
- **Setup.** In Vercel add `GITHUB_MONITOR_TOKEN`, then redeploy. A fine-grained token can only see one owner (you, or one organisation), so for repos under more than one owner create one token per owner and put them in the same variable, separated by commas. Each token needs access to Metadata, Contents and Commit statuses (read-only) and Actions (read-only to look, Read and write to also re-run). Without it, Repos only sees the portfolio repo (it falls back to `GITHUB_TOKEN`).
- **Where the code is.** Server: `api/admin/monitor.js` (one function, `?step=repos` and `?step=diagnostics`), `api/_lib/githubMonitor.js`, `api/_lib/health.js`. Screens: `admin/sections/Repos.jsx`, `admin/sections/Diagnostics.jsx`. The repo list costs two GitHub requests per token and is kept for 45 seconds on the server. Vercel's free plan allows 12 serverless functions; the admin now uses 11.

## App lock in the app itself, custom pickers (APK 1.2, Nov 2026)

Needs the APK rebuilt once (`bash scripts/build-apk.sh`). Until then the page's own lock (below) keeps working with the older app.

- **The app decides when to lock.** Android always runs the app's own code when it leaves the screen and comes back. The web page's code may be paused at exactly those moments, which made the page-only lock hit and miss. Now `AppLock.java` and `MainActivity.java` handle it:
  - **Leaving:** note the time, and cover the window with a plain screen (the admin's background colour and the app icon).
  - **Coming back, or a fresh start:** decide with the settings the page sent ("Lock the app", and whether fingerprint unlock is set up on this phone). If it must lock, the cover stays and the page is asked for its lock screen. The cover comes off only once the page confirms the lock screen is up.
  - **If the page never confirms**, it is reloaded after 6 seconds. A freshly loaded page asks the app whether a lock is pending before it shows anything, so a failure ends locked, not open.
  - **Grace periods** (file picker, share sheet, live site, Android settings) are kept by the app too, and end when you come back.
- **Where the web side is.** `admin/nativeLock.js` sends the settings to the app (`syncAppLock`, also when you change them or the theme) and shows the lock screen when the app asks. With an older APK it decides itself, as before.
- **Custom pickers.** Nothing in the admin opens Android's or the browser's own controls any more:
  - Dropdowns ("Lock the app", a project's Type, the post editor's column layout) use `admin/Picker.jsx`.
  - The post date uses a calendar, `admin/DatePicker.jsx`.
  - On phones both open as a sheet from the bottom, like More, and the phone's Back closes them. On wider screens they open as a small panel with full keyboard use.
  - Both share `admin/Popup.jsx`.
  - Image and file uploads use the admin's own "Choose image" / "Replace image" buttons. The file chooser that opens after that belongs to Android or your computer.

## Phone alerts, predictive back, links open the app (APK 1.1, Nov 2026)

Needs the APK rebuilt once (`bash scripts/build-apk.sh`). The web half ships with the deploy.

- **Phone alerts.** In the app, Overview, Phone alerts, "Turn on alerts":
  - Android asks to allow notifications.
  - Then about every 15 minutes, even with the admin closed, the app checks and notifies you when a site goes down or comes back up (Pulse), when someone subscribes (Wynmail), and when the site finishes rebuilding.
  - Android may delay checks while the phone is idle, so an alert can be several minutes late. There is no Firebase and no push server.
  - Each kind can be switched off. "Send a test" shows what an alert looks like.
  - Tapping an alert opens the admin at the right place.
- **How alerts stay safe.** Each phone gets its own token for `GET /api/admin/alerts`. That token can only read the alert status: it cannot sign in, read content or change anything. The site keeps only a hash of it in `security/alerts.json`, listed under Phone alerts. Removing a phone there stops it at its next check. Turning alerts on or off adds a commit, which rebuilds the site once, like adding a fingerprint device.
- **Where the code is.** Server: `api/admin/alerts.js`, `api/_lib/alerts.js`. App: `Alerts.java`, `AlertWorker.java`, and new methods in `AdminBridge.java`. Card: `admin/sections/PhoneAlertsCard.jsx`.
- **Predictive back (Android 13 and newer).** Inside the admin, the back swipe shrinks the screen with your finger, and letting go goes back one step (section, open post, More sheet, photo editor). On the first screen, Android shows its own preview of going home and puts the app in the background. Before, Back did nothing there. Code: `MainActivity.java`. The App plugin's own Back handling is off in `capacitor.config.json`.
- **Links open the app.** Tapping a `portfolio.wyntek.xyz/admin` link anywhere (an email, a chat, an alert) opens the app on the section the link names, such as `/admin#subscribers` or `/admin?focus=health`.
  - Android only allows this once the site vouches for the app in `/.well-known/assetlinks.json`.
  - `scripts/build-apk.sh` writes that file (`scripts/assetlinks.sh`) with the fingerprint of the key your APK is signed with. Commit and push it.
  - If you build on another computer, the key changes, and the file must be pushed again.
  - Android checks the file when the app is installed. If the file was not live yet, re-check with `adb shell pm verify-app-links --re-verify xyz.wyntek.admin`.

## Admin feels like a phone app (Nov 2026)

Web-only change: deploy as usual, no APK rebuild needed.

- **Bottom tab bar on phones.** At 860px and narrower the section pills at the top are gone. Overview, Posts, Projects and Subscribers sit in a bar at the bottom, and More opens a sheet with Site settings, Skills and Testimonials. Tapping the tab you are on scrolls to the top, unsaved-changes dots show on the bar, and the phone's Back closes the More sheet. The bar steps aside while you edit a post and while the keyboard is open. Code: `admin/TabBar.jsx`. Desktop keeps the sidebar.
- **Swipe between tabs.** On Overview, Posts, Projects and Subscribers, swipe left or right to move along the bar. The page title and the section move together, following your finger. When you let go, the screen carries on from where your finger left it, the content changes while it is invisible, and the next section glides in from the other side. Tab bar taps use the same motion. It animates only position and opacity (`switchScreen` in `admin/app.js`), which phones draw smoothly. The earlier version used the browser's page transition, which captures the whole page first and dropped frames on phones. A few seconds after opening, the four tab bar sections load quietly in the background, so the first visit to each does not stall (Posts waits if unsaved writing is about to be restored). It never starts on a field, a drag handle, the post editor, anything that scrolls sideways, or within 24px of the screen edges, because Android's back gesture lives there. Code: `useTabSwipe` in `admin/app.js`.
- **Opens instantly with last-known data.** Overview, Site health, Subscribers and Recent activity are kept on the device (`admin/cache.js`) and shown at once, with a note such as "Showing your numbers from 5 minutes ago. Updating…" while the fresh copy loads. This matters most when Pulse or Wynmail is waking up. Safety rules:
  - The editors never use the saved copy, so an old version can never be saved over newer content.
  - Backup, Send and Export wait for the fresh data.
  - The saved copy has no post bodies.
  - Logging out, or the sign-in running out, wipes it.
  - The admin opens from it before the server has answered only when fingerprint unlock is off. With it on, the unlock always comes first.
- **Offline handling.** When the admin cannot reach its server, a "You’re offline" banner with Retry appears at the top, and what was last loaded stays on screen. It also retries by itself when the phone reports it is back online, and every 30 seconds. If the server cannot be reached at open and nothing can be shown without signing in, you get an offline screen with Retry instead of the login page. Code: `admin/network.js`, `admin/OfflineBanner.jsx`, `pages/Admin.jsx`.
- **Recent activity** on the Overview combines three sources, newest first:
  - Saves: every save is a commit, marked Building, Live or Not live by comparing it with `/build.json`.
  - New subscribers from Wynmail.
  - "Site finished rebuilding".

  It shows 5 entries per page (the last 20 saves and 10 signups), refreshes after every save, checks every 20 seconds while something is building, and refreshes again when you pull down. API additions: `GET /api/admin/history?type=all` (latest commits on the branch) and `GET /api/admin/subscribers?recent=1` (newest signups only). Code: `admin/sections/RecentActivity.jsx`.
- **Crop and rotate before upload.** Picking, pasting or dropping a single photo opens an editor:
  - Rotate left or right.
  - Crop freely or as Original, Square, 16:9 or 4:3 by dragging the box or its corners. Arrow keys move the box.
  - Cancel or Back uploads nothing.
  - "Use photo" with no change uploads the original file. An edited photo still goes through the usual shrink and WebP step.
  - Several photos at once, and GIFs, skip the editor.

  It covers project screenshots, the profile photo, post covers and images in the post editor. Code: `admin/ImageCropper.jsx`, `editImage()` in `AdminContext.jsx`.

## Android app (Nov 2026)

An Android app (Capacitor) that opens your live `/admin` and adds a real fingerprint lock, like WhatsApp's.

- **Build the APK:** `bash scripts/build-apk.sh`. It finds Android Studio's Java 21 and SDK, syncs the project, builds, and saves `~/Downloads/portfolio-admin.apk`. The first run downloads Gradle and takes a few minutes. Or open the `android/` folder in Android Studio and use Build, Build APK.
- **Install:** copy the APK to your phone and open it, or `adb install -r ~/Downloads/portfolio-admin.apk`. It is signed with your local debug key, so build every update on the same computer, otherwise Android asks you to uninstall first.
- **Updates:** the app loads the live site, so every admin change you deploy shows up with no new APK. Rebuild only when something under `android/`, `native/` or `capacitor.config.json` changes.
- **Fingerprint lock:** in the app, Overview, Security, "Turn on fingerprint unlock". A random secret is stored in the phone's Keystore, released only by a live fingerprint (the key is lost if a fingerprint is added to the phone, then use your password and turn it on again). The server keeps only a hash of it (`security/passkeys.json`, `kind: native`). The browser and installed web app keep using passkeys as before.
- **In the app settings:** lock right away / after 1, 5 or 10 minutes, and hide the app in recent apps and block screenshots (on by default).
- **The lock works like WhatsApp's (Nov 2026).** With "Right away", leaving the app in any way and coming back asks for the fingerprint, even after a split second. That includes the home screen, another app, the phone's screen turning off, and swiping the app away or Android closing it. With 1, 5 or 10 minutes, it counts from when the app was last on screen, also across a fresh start. The phone decides by itself, so the lock screen shows at once, also with no connection. The server is told in the background to forget the unlock. While the app is out of sight, an opaque cover hides the admin, so coming back never shows it before the lock screen. The file picker, the share sheet, the live site and Android's notification settings still get a short grace period, which ends when you return, so leaving again afterwards locks as usual. Code: `admin/nativeLock.js`, and the start-up check in `pages/Admin.jsx`. Website change, no APK rebuild.
- **Backups and CSV:** Android cannot download files from a page, so the app opens the share sheet (Save to Drive, Files, WhatsApp).
- **View live site / View on site:** in the app these open in the phone's in-app browser (a Chrome tab with an X at the top) instead of replacing the admin full screen. `MainActivity.java` catches any page of the site outside `/admin` and opens it that way, so it works even before the website update is deployed. Rebuild the APK once after this update.
- Only Android. The address the app opens is in `capacitor.config.json` (`server.url`).

## Newsletter with Wynmail (Nov 2026)

- **Signup box** in the footer and under every post. It posts straight to a Wynmail signup form, so the key stays out of the browser. In `/admin` > Site settings > Newsletter set the Wynmail API URL and the form slug. Leave them empty to hide the box.
- **Subscribers tab** in `/admin`: subscribed, joined this week and month, unsubscribed and bounced counts, the 10 newest signups, CSV export, and an **Email a post** list. Sending creates a Wynmail campaign named `post:<slug>`, which is also how the tab knows a post was already sent.
- **Vercel env vars** (then redeploy once): `WYNMAIL_API_URL`, `WYNMAIL_API_KEY` (a workspace key from Wynmail's API page), `WYNMAIL_LIST_ID` (the subscribers list number).
- **In Wynmail**: make a signup form for that list (Forms page), approve a sending domain in Settings (the confirmation email and the post emails need one), and set a footer postal address.
- Sending needs a live post, so wait for the deploy to finish after publishing.

## Redesign (Oct 2026)

- **One scrolling page.** Hero, About, Skills, Work, Services and Process, blog teaser, testimonials and a contact brief builder. The blog is the only separate page (`/blog`, `/blog/:slug`).
- **Page transition.** A curtain with the page name plays when you enter or leave the blog. Same-page links just scroll.
- **First-visit intro.** Photo ring, name and counter, then the screen splits open. Plays on every full page load or refresh of the home page. Click to skip. To limit it to once per visit, store a flag in `sessionStorage` in `App.jsx`.
- **Command palette.** Ctrl/Cmd + K jumps to any section, project or post. The header search button opens it too.
- **Case studies** open as a popup over the page, with previous and next project, arrow keys and Esc.
- **Projects have a type.** Set "Type" in `/admin` (Own product, Client work, Company). It drives the badge on each card and the Work filter.
- **Card to popup morph.** The project cover grows out of its card into the case study and shrinks back on close (View Transitions API, falls back to a plain open on unsupported browsers).
- **Hero scroll handoff.** The headline and photo stage drift and shrink as you scroll out of the hero.
- **Live status chips.** Set `pulseApiUrl` and `pulseStatusToken` in `/admin` (Site settings, Live status). Projects whose live URL matches a monitor on that Pulse public status page show Online, Slow or Down with response time. Pulse must list this site in its `CORS_ORIGIN` env var, or the browser will block the request and no chip shows.
- **Premium polish.** Self-drawing check marks and a toast when you copy the brief or a blog link (and when a brief is sent). Press feedback on buttons and chips. Cards get a spinning gradient border on hover with a mouse and a faint static one in dark mode, plus a subtle grain. The page background tints slightly as you move through About, Work, Services and Contact. On phones the case study is a sheet: swipe left or right to switch project, drag down from the top to close. Project and blog images fade in from a tiny blurred placeholder (`src/lib/lqip.json`; images uploaded later in `/admin` fade in from a soft shimmer instead).
- **Share previews.** `public/images/og-card.jpg` (1200x630) is the default link preview image for WhatsApp, LinkedIn and X. The build writes absolute image and canonical URLs into the home page and every blog post (from Site URL in `/admin`), because those apps do not run JavaScript. Posts with a cover image use it instead. WhatsApp caches previews, so test a changed link by adding `?v=2` to the URL.
- **404 page.** Unknown URLs show a designed "page not found" with links home, to Work and the blog, plus the latest posts. It is marked noindex so Google does not list it. (Vercel serves unknown URLs with the app shell, so the status code stays 200 and the noindex tag is what keeps them out of search.)
- **Blog topics and related posts.** Each post has tags, set in `/admin` (Tags field) or chosen automatically from the title and excerpt when left empty (rules in `src/lib/tags.js`). The blog page has topic filter chips (also reachable as `/blog?tag=Email`), and every post ends with "Keep reading", the three most related posts.
- **Share image per post.** At build time each post gets its own 1200x630 title card at `/og/<slug>.png` (made with satori and resvg, fonts from `@fontsource`). Posts share on WhatsApp, LinkedIn and X with their own title. If image generation ever fails, the build continues and the post falls back to its cover image or the site-wide card.
- **Web CV at `/cv`.** Built from the same data as the site (about text, skills, projects, latest posts, availability), so it never goes stale. On screen it is a clean page, and "Print or save as PDF" (or Ctrl+P) turns it into a tidy two-page A4 CV with the site chrome hidden. It sits next to your uploaded PDF CV, which keeps working at `/cv.pdf`. There are no employment or education sections yet because that data does not exist in the admin.
- **Structured data (JSON-LD).** The build writes Person and WebSite data into the home page, and BlogPosting plus breadcrumb data into every post, so search engines understand who you are and what each post is. Check it after a deploy with Google's Rich Results Test.
- **Content lives in `content/`, not in the code.** Everything you edit in `/admin` (settings, projects, skills, testimonials, posts, drafts) is saved to `content/*.json`. Code updates never include that folder, so a zip update cannot overwrite your edits. `scripts/safe-update.sh` also moves the old `src/data/*.json` files into `content/` the first time it runs.
- **Admin overview.** The first admin tab shows a setup checklist (site URL, LinkedIn, Formspree, Pulse, meta description, testimonial names, screenshots, alt text, post summaries), post and project counts, a live health table from Pulse, and backup and restore.
- **Change history and undo.** Every editor has a History button listing recent saves (each save is a git commit). "Load this version" puts an older version in the editor as an unsaved change, so you review it before saving.
- **Safer saving.** Content is checked before it saves (required names, valid web addresses, unique slugs, valid dates). If the content changed somewhere else since you opened it, you get a clear message and a reload button instead of an overwrite. After a save the admin shows saving, rebuilding, live: the build writes its commit to `/build.json` and the admin waits for it.
- **Android app extras (Nov 2026).** Long-press the app icon for New post, Subscribers and Site health (`res/xml/shortcuts.xml`). Share text, a link or photos from any app to "Admin" and it becomes a new unsaved draft (`AdminBridge.java` receives it, `admin/intents.js` and the post editor turn it into a draft). Emailing subscribers, restoring a backup and removing a device ask for the fingerprint again (`confirm({ secure: true })`; skipped if fingerprint unlock is off). Light vibrations on save, drag and destructive confirms (`haptic` in `admin/native.js`), and the status and navigation bar icons follow the theme. All of this except the vibrations and bar colours needs the APK rebuilt after updating; the pieces that live in the web code ship with the Vercel deploy.
- **Search, share and press-and-hold (Nov 2026, web).** The search button next to the status chip (or Ctrl+K, or `/`) finds any post, draft, project, skill, testimonial or section and opens it (`admin/SearchPalette.jsx`, `searchIndex.js`; it reads the content once a minute at most). Published posts have **Share** (Android's share sheet, or the browser's, or it copies the link) and **Copy link** next to View on site (`admin/linkTools.js`). Press and hold a row (right-click on a computer) in the post list, projects, skills or testimonials for a menu (`admin/RowMenu.jsx`): Open, Share, Copy link, Publish or Make a draft, Show or Hide, Move, Delete. Deleting a post now leaves the list at once with an **Undo** in the message instead of asking first, like projects, skills and testimonials already did. Choosing from a sheet or the search on a phone first takes its history step back (`admin/popupHistory.js`), so Back and the next screen never trip over each other.
- **Phone extras round 3 (Nov 2026, needs the APK rebuilt).** (1) A new alert, "An emailed post is stuck or did not fully go out": the alerts check now also asks for emailed posts that need a retry (`sends` in `api/admin/alerts.js`, decided by `api/_lib/sendState.js`, a copy of `src/admin/sendState.js`; a test keeps the two in step) and tapping the notification opens Subscribers, where Retry is. (2) A **home-screen widget** ("Status" under Widgets): how many sites are up, the subscriber count and whether an email needs a retry, redrawn after every alerts check; it needs phone alerts turned on, and tapping it opens Site health (`StatusWidget.java`). (3) Press and hold the app icon for **Edit:** shortcuts to the last two posts you opened (`setRecentPosts` in `AdminBridge.java`, `admin/recentPosts.js`); Android shows only as many shortcuts as the launcher allows, with New post, Subscribers and Site health first. (4) A **themed icon** for Android 13+ (Settings, Wallpaper and style, Themed icons).
- **Emailed posts that did not go out (Nov 2026).** Each emailed post shows what really happened, from its Wynmail campaign (`admin/sendState.js`): **Sending** (just started), **Stuck** (still "sending" after 10 minutes, or with failures), **Needs retry** (finished but some emails failed) or **Sent**. Stuck and Needs retry have a **Retry** button (it asks for the fingerprint first) that calls `POST /api/admin/newsletter { slug, retry: true }`, which calls Wynmail's `POST /v1/campaigns/:id/retry`. It puts back only the emails that did not go out, so nobody gets a second copy. While a post is sending, the list refreshes itself every 15 seconds. This needs the matching Wynmail update (the retry endpoint and the `failed` and `waiting` counts).
- **Alerts hardening (Nov 2026).** The phones' check path reads the device list from a copy that is at most a minute old (`readAlertDevicesCached`), so a flood of made-up tokens cannot use up the GitHub allowance the admin's saves need; adding or removing a phone clears the copy at once. New-subscriber notifications show only "Unlock to see who" on a locked screen, and `alertsEnable` only accepts this app's own site address. The two Android changes need the APK rebuilt.
- **Pagination (Nov 2026).** Long admin lists use `admin/Pager.jsx` (`paginate()` plus `<Pager>`): Site health (8 per page), the blog post list (8, compact), the Subscribers send-a-post and latest-signups cards (5), and the change history window (6). Projects, Skills and Testimonials are not paged on purpose: you drag them to reorder, which does not work across pages. Backup now sits under Site health on the Overview, so the two columns stay balanced.
- **Projects preview, tag chips, Save all (Nov 2026).** The Projects tab shows a live preview of the open project using the real public card (`src/components/ProjectCard.jsx`, now shared by the Work section and the admin), beside the form on screens 1280px and wider and at the end of the open project on smaller ones, with a light/dark switch. Tags are chips (`admin/builder/TagInput.jsx`): Enter or comma adds one, so a comma is never lost; blog posts use it too. Each editor's `SaveBar` now only reports its state to the admin (`AdminContext` tab registry); the dock and the header status chip in `admin/SaveAllDock.jsx` are on every tab, save every tab with edits in turn (Ctrl+S too), and list any tab that could not save with the reason.
- **Overview layout (Nov 2026).** The four stat cards are real links (`#posts`, `#projects`, `#skills`, `#testimonials`) with an icon each. Below them the cards sit in two columns on wide screens (setup checklist, security and backup on the left, the long site health list on the right) and in one stack on phones, in the order checklist, site health, security, backup.
- **Admin layout and buttons (Nov 2026).** Anything that is really a link (View on site, Open settings) uses `.admin-link`, which looks and sizes like a button; the checklist "Fix" and the mobile "All posts" are matching small buttons. On a post, Delete and View on site sit together in `.builder-actions` (right-aligned on desktop, two equal buttons on phones). On wide screens the editor uses the full width and the Overview shows its cards in two columns; other tabs use a wider column.
- **Block editor (Nov 2026).** The blog builder is now made of blocks (text, image, code and columns) instead of one text box. Drag the handle on a block, or use its arrows, to reorder. A Columns block holds two groups of blocks side by side (equal halves, or one narrow and one wide) and stacks to one column on phones. Drag blocks into and out of the columns, drop photos onto the editor to add several at once, and Undo reverses the last block change. Posts are still stored as the same block list in `content/posts.json`, with a new `columns` block (`left` and `right` lists), so older posts open as they were. Code: `src/admin/builder/BlockEditor.jsx` and `blockModel.js`, and `src/lib/blocks.js` for anything that reads a post body. Web-only change, no APK rebuild needed.
- **Blog builder.** Write posts with a formatting toolbar (bold, italic, links, headings, lists, quotes, code blocks, images, plus Ctrl+B/I/K and pasting images), a live preview that uses the real blog styles, and an SEO tab with a checklist, a Google snippet preview and a share-card preview. Posts can be Draft, Published or Scheduled. Drafts are stored in `content/drafts.json`, which the public site never imports, so draft text is not shipped. A published post dated in the future stays hidden until that date.
- **Image tools.** Uploads are resized, converted to WebP, and a tiny blur placeholder is stored with the image so it fades in smoothly. Projects and post covers have an alt text field.
- **Reorder, hide, feature.** Drag the handle (or use the arrows) to reorder projects, skills and testimonials. "Show on site" hides an item without deleting it, and "Featured" makes a project the large card.
- **Backup and restore.** Download all text content as one JSON file. Restore can add only what is missing (safe) or replace everything.
- **Client work:** Kall Konnect (the app) and Kall Konnect Website (its download site) are client projects. Source repos are private, so they have no GitHub link.
- **Project covers** for Kall Konnect, Wynmail, Pulse and FocusDial are generated placeholders in `public/images/projects/`. Replace them with real screenshots from `/admin` (Projects, Screenshot).
- **Contact brief builder.** Visitors pick what they need, timeline and engagement, and the message builds live. Send by email, WhatsApp, copy, or straight to Formspree when `formspreeId` is set.
- **Hero roles.** The typed "Currently building" line can be overridden with a `heroRoles` array in `src/data/siteSettings.json`.
- **Responsive.** Tested from 360px to 1440px with no horizontal scroll. Navigation collapses to a menu below 1100px. Animations respect reduced motion, and the custom cursor only runs on mouse devices.

## What's new in this version

- **A real admin panel at `/admin`**, one password, no separate dashboard,
  no third-party CMS. Edit projects, blog posts, skills, testimonials, and
  all the site copy (bio, links, contact info) from a form in your browser.
  Hitting Save commits the change straight to your GitHub repo, which
  triggers Vercel's normal auto-deploy, the same thing that happens when you
  push code yourself. See **"Setting up the admin panel"** below.
- **Blog** at `/blog`, write posts from `/admin`, or edit
  `src/data/posts.json` directly.
- **Testimonials** section, edit from `/admin`, or `src/data/testimonials.json`.
- **Contact form that emails you**, create a free form at
  https://formspree.io, then paste the form ID into the "Formspree form ID"
  field in `/admin`'s Site Settings tab (or `formspreeId` in
  `src/data/siteSettings.json`). Until you do, the section just shows the
  existing email/GitHub buttons.
- **Dark mode**, toggle in the header, remembers the visitor's choice.
- **Site analytics**, Vercel Analytics is wired in already; it activates
  automatically once deployed on Vercel with Analytics turned on for the
  project (Project → Analytics tab).
- **SEO & social previews**, per-page titles/descriptions/Open Graph tags,
  an auto-generated `sitemap.xml` and `robots.txt`, and prerendered share
  tags for every blog post so links look right on Twitter/LinkedIn/WhatsApp.

## Setting up the admin panel

The admin panel needs five environment variables, all set in **Vercel →
your project → Settings → Environment Variables** (never in a committed
`.env` file, see `.env.example` for the same list with comments).

1. **`ADMIN_PASSWORD`**, whatever password you want to type in at `/admin`.
   There's no username. Pick something you don't reuse anywhere else.

2. **`SESSION_SECRET`**, a random string used to sign your login session.
   Generate one with:
   ```bash
   openssl rand -hex 32
   ```

3. **`GITHUB_TOKEN`**, a GitHub token the admin panel uses to commit your
   edits. Create one at **github.com → Settings → Developer settings →
   Personal access tokens → Fine-grained tokens → Generate new token**:
   - Repository access: **Only select repositories** → pick this repo.
   - Permissions → Repository permissions → **Contents: Read and write**.
     Nothing else needs any access.
   - Copy the token now; GitHub only shows it once.

4. **`GITHUB_OWNER`**, your GitHub username or org (the part before the
   repo name in the URL).

5. **`GITHUB_REPO`**, this repo's name.

   (Optional: **`GITHUB_BRANCH`**, defaults to `main` if you don't set it.)

After adding all five, go to **Deployments → latest → Redeploy** (adding env
vars doesn't rebuild automatically). Then visit `yoursite.com/admin` and log
in with `ADMIN_PASSWORD`.

**Note on redeploy time:** every save is a real git commit, so a change
takes roughly the same ~30–60 seconds to go live as pushing code yourself -
the admin panel tells you this after you save. That's a deliberate trade-off
for reliability: there's no separate dataset or CDN cache that can drift out
of sync with what you see on the live site.

## Before you deploy

1. Set `siteUrl` in Site Settings (or `src/data/siteSettings.json`) to your
   real domain, SEO tags and the sitemap are built from it.
2. Set up the admin panel env vars above (or skip it, the site works fine
   on the existing content in `src/data/` either way).
3. If you want the contact form to send email: set the Formspree form ID.

## Local development

```bash
npm install
npm run dev
```

Opens at `http://localhost:5173`. The `/admin` panel itself needs the
serverless functions in `api/`, which only run on Vercel (via `vercel dev`
if you have the Vercel CLI installed), plain `vite dev` serves the public
site only.

## Build

```bash
npm run build
```

Runs `vite build`, then a postbuild step that writes `sitemap.xml`,
`robots.txt`, and per-post SEO HTML into `dist/`.

## Deploy, Vercel

1. Push this folder to a GitHub repo.
2. Go to vercel.com → "Add New Project" → import the repo.
3. Framework preset: Vite. Build command `npm run build`, output dir `dist`
   (already configured via `vercel.json`, which also makes client routing
   for `/blog/*` and `/admin` work correctly). The `api/` folder is picked up
   automatically as serverless functions, no extra config needed.
4. Add the five admin panel env vars from above, if you want the admin panel.
5. Deploy. Turn on Analytics for the project under the Vercel dashboard's
   Analytics tab (free tier is generous for a portfolio site).

There's now just **one** Vercel project for the whole thing, no separate
Studio deployment to keep track of.

## Project structure

```
src/
  components/     UI components (Hero, About, Projects, Contact, etc.)
  pages/          Routed pages: Home, BlogList, BlogPost, Admin
  admin/          Admin panel UI, login, dashboard, per-section editors
  data/           Your actual content, as JSON, edit directly or via /admin
  lib/            Content-loading layer (reads src/data/*.json)
  context/        Site settings shared across components
api/
  admin/          Serverless functions: login, session check, content
                  read/write, image upload, all backed by the GitHub API
  _lib/           Shared auth/cookie/GitHub-API helpers
scripts/          Build-time sitemap + SEO prerendering
```

## Admin security

- **Sign-in:** the admin password signs a device in for 7 days. The session is a signed, HttpOnly, Secure cookie; the GitHub token never leaves the server.
- **Fingerprint / face unlock:** turn it on from Overview → Security on each device you use. From then on the admin locks after 10 minutes away, and every API request is refused until it is unlocked with a passkey (fingerprint, face or device PIN) or the password. The lock is enforced by the server, so opening `/admin` in a browser does not get around it.
- **Where unlock devices are stored:** `security/passkeys.json` in this repo, written by the admin. It holds credential ids and public keys only, which cannot be used to unlock anything. Adding or removing a device is a commit, so the site rebuilds once.
- Passkeys are tied to the live domain, so they do not work on Vercel preview links (use the password there).
