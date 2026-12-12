# Changelog

All notable changes to Clint Browser are documented here.

---

# v1.3.0

Clint can now find every file on a web page for you. The new Grabber lets you scan a page, pick what you want, and download it all at once. Downloads are also faster and steadier.

---

## What's New

### Grabber

Ever been on a page full of pictures, PDFs, or videos and wished you could grab them all without long pressing each one? That's what the **Grabber** does. Open the browser menu and tap **Grabber** while you're on a page, or tap it in Downloads and type a page address.

- **Scan depth** goes from 1 to 3. Depth 1 reads just the page. Deeper scans also follow links to other pages on the same website, up to 50 pages.
- Choose what to look for with the file type chips: **Videos**, **Subtitles**, **Audio**, **Images**, **Documents**, **Compressed**, and **Programs** are on by default, and **Torrents**, **Other files**, **All files**, and **Custom** are one tap away. With **Custom**, you type your own file extensions, like `pdf, mp4, zip`.
- Files are grouped by type, and you can collapse each group. You can turn grouping off, search by name or address, and sort by page order, name, or size.
- Clint checks file sizes in the background, so you can set a **Minimum size** and see about how much you're about to download. Files with an unknown size always stay visible.
- Files you already downloaded are marked, and **Hide downloaded files** keeps them out of your way.
- Show the results as a list or a grid, in the same sizes as your Downloads library, and turn on **Show full file names** when names get cut off.
- Tap a file to **Preview** it, select it, copy or share its link, or open it in a new tab. You can preview images (including SVG), videos, audio, and subtitles. In the image viewer, pinch to zoom and swipe to move between pictures.
- **Select all**, **Deselect all**, and **Invert selection** are in the menu, and so are **Copy links** and **Share links** for the files you picked.
- Tap **Download** to start, or use **Add paused** from **More download options** to add them to your list without starting. Your download settings still apply, including the mobile data prompt, the download location, and the speed limit. Files that are already downloading are skipped.
- Grabber reads the page you're on first, so what you see is what it finds. It sends your user agent and cookies, so pages that need you to be signed in work too, and it skips sites your Website Blocker blocks. It uses the cookies of the profile or Incognito tab you opened it from.
(Thanks to @Subbarao6338 for suggesting this [#22](https://github.com/jhaiian/ClintGecko/issues/22))

---

## Improvements

- Downloads are faster. They start with more connections, add more only while the speed really goes up, and stop as soon as it doesn't. Clint also writes to the file in the background, so saving doesn't slow the download down.
- Downloads are steadier. Clint now double checks a server that sends the whole file but can still send parts, so more downloads can be paused and resumed. Stalled connections wait a little longer before Clint reconnects, and downloads that can't be resumed retry at the interval you set instead of waiting longer each time.
- New download button on the Downloads screen. Copy a link, tap it, and Clint starts downloading from your clipboard. If there's no link in your clipboard, it tells you.
(Thanks to @anonymous-shanks for suggesting this [#32](https://github.com/jhaiian/ClintGecko/issues/32))
- The **Find on this page** suggestion now lives with the other options in Settings › Browser › Suggestions.

---

# v1.2.9

A quick follow-up to v1.2.8. Custom Tabs can do a lot more now, and downloads recover from stalled connections.

---

## Improvements

- Custom Tabs, the pages other apps open inside Clint, now handle downloads, file uploads, and fullscreen video. They also have a **Desktop site** option, and Clint remembers your choice for each site. Before, these were missing or did nothing.
- Media Capture now has a **Play** action at the top of a detected video's menu. It replaces **Stream** and **Preview**, which did almost the same thing.
- The Play with Lucky button is gone from the video player's overlay. You can still use it from Media Capture, the download dialog, your finished downloads, and the video link menu.
- Flick down on the browser menu, the link and image long-press menus, and Recently closed to close them with a quick flick.
- Settings now remembers where you were scrolled, both in the main list and inside each page.
(Thanks to @kochurmatha-cpu for suggesting this [#141](https://github.com/jhaiian/ClintBrowser/issues/141))
- New **Remember menu scroll position** in Settings › Look and feel. Turn it on to reopen the browser menu where you left off instead of at the top.
- Adding a page to your homepage favorites now fills in the page's icon, so the preview in the dialog matches what you'll get.
- Downloads now tell Android how much they've transferred, so Android is less likely to move them to a slower background job when you leave Clint.
(Thanks to @DarkHorse313 for reporting this [#136](https://github.com/jhaiian/ClintBrowser/issues/136))
(Thanks to @poookiekun for reporting this [#121](https://github.com/jhaiian/ClintGecko/issues/121))
- Tabs that open in the background are now paused as soon as they start loading, which saves battery and memory.
- Added **Buy Me a Coffee** to the Support Clint page.
- New **Christmas** and **Doomsday** options for the **App Icon** in Settings › Look and feel, each with its own icon color. Your launcher may take a few seconds to show the new icon.

---

## Bug Fixes

- Fixed downloads from servers that can resume but don't say so being treated as unable to resume. Clint now asks for the file in a way those servers answer, so they can be paused and resumed.
- Fixed downloads that can't be resumed waiting up to an hour after the connection went quiet. They now reconnect after two minutes, the speed drops to zero while nothing arrives, and a stalled download shows a clear message if it still can't continue.
(Thanks to @sankhababu21 for reporting this [#109](https://github.com/jhaiian/ClintGecko/issues/109))

---

# v1.2.8

This update took a lot longer than usual, and here's why: I rewrote the whole codebase to make it more organized and easier to read. Settings, downloads, tabs, themes, and more now each live in one place instead of being spread around, and I removed code that nothing used anymore. It shouldn't look any different, but it makes Clint much quicker and safer for me to fix and add things to from now on. There's plenty of new stuff on top of that, so read on!

---

## Happy Birthday

Today is Hailee Steinfeld's 30th birthday, so happy birthday, Hailee! I hope you have a wonderful day. I'm a huge fan of your music and your portrayal of Kate Bishop.

So yeah, one quick favor, guys: go wish her a happy birthday on Instagram!

---

## What's New

### Home Screen Widgets

Clint now has widgets! Long press your home screen, pick **Clint**, and add the ones you like. They use your Clint theme and accent color, and they switch between light and dark with your phone.

- **Search bar** lets you search or type an address without opening Clint first. There's a wider **Search bar with actions** too, with voice search and new Incognito tab buttons.
- **Bookmarks** shows your bookmarks, your homepage favorites, or one bookmark folder, as a list or a grid. Every widget you add gets its own source and layout.
- **Downloads** shows your active downloads with their progress and speed. You can pause or resume a download, or open its folder, right from the widget.
- **Quick actions** opens a new tab, a new Incognito tab, Downloads, Bookmarks, or History with one tap.
- **Recent pages** brings you back to the pages and searches you used last. It stays empty while parental controls lock History.
- **Shortcuts** shows your website shortcuts.

---

### Shortcuts

Shortcuts are a lot more like real apps now.

- **Open as separate app** gives a shortcut its own entry in Recents, with its own name, icon, and theme color, so it doesn't get mixed up with the browser.
- Shortcuts now read the website's own app details when you create them. They pick up the site's name, its best icon, and its theme color, and the status bar and navigation bar match that color in frameless mode.
- **Open other sites separately** keeps a frameless shortcut on its own website. Links to other sites open in a separate view you can close.
- The icon editor lets you pick your own image, the shape (Auto, Circle, or Square), a background color, the padding, or a letter icon. You'll find it in **Create a Shortcut** and in the Shortcut Manager.
- A **Profile badge** adds a dot in the profile's color, so shortcuts for the same site in different profiles are easy to tell apart.
- Share a link or some text to **Clint Shortcuts** from any app and pick a shortcut to send it to. If the site has a share page, Clint uses it. You can also set your own **Share address** for a shortcut.
- Your most used shortcuts show up when you long press the Clint icon, along with **New tab** and **New incognito tab**.
(Thanks to @DR-D-RGB for suggesting the New tab and New incognito tab options [#115](https://github.com/jhaiian/ClintGecko/issues/115))

#### Custom Settings

Every shortcut now has its own **Custom settings**. They only apply while that shortcut is open, and everything else follows your Clint settings.

- **Display:** site version (mobile or desktop), user agent, website theme, screen orientation, text size, full screen, keep screen on, and splash screen.
- **Behavior:** always open the start page, open matching links from other apps in the shortcut, turn off pull to refresh, background playback, and separate notifications under the shortcut's name.
(Thanks to @llN0VAll for suggesting the start page option [#140](https://github.com/jhaiian/ClintBrowser/issues/140))
- **Privacy and blocking:** require unlock, block screenshots, allow blocked sites, turn off Quiver Guard, and skip Data Saver.

#### Shortcut Manager

- New **+** button to add a shortcut right from the Shortcut Manager.
- Each shortcut shows when you last opened it and how many times, and whether it's still on your home screen. **Re-pin Missing Shortcuts** puts back the ones you removed from it.
- Sort by **Custom Order**, **Name**, or **Last Opened**. In Custom Order you can drag shortcuts around.
- Organize shortcuts into folders and **Duplicate** a shortcut with one tap.

---

### Play with Lucky

New **Play with Lucky** button to send a video to [Lucky](https://github.com/jhaiian/Lucky), the video player from the same developer.

- You'll find it in Media Capture and its video preview, the download dialog, your finished video downloads, and when you long press a video link.
- Clint sends the link, the page title, your user agent, the referer, cookies, the request headers, and where you are in the video, so Lucky plays it the same way the page did.
- If Lucky isn't installed, the button tells you what Lucky offers and links to the download. If your version of Lucky is too old to open the video, Clint asks you to update it.
- If Media Capture hasn't found a stream for the video yet, Clint tells you to let it play for a moment and try again.

---

### App Icon

New **App Icon** option in Settings › Look and feel. Pick between Classic, Daylight, Violet, Ocean, Forest, Sunset, Rose, Midnight, and Noir. Your launcher may take a few seconds to show the new icon, and some launchers remove the old shortcut from your home screen, so you may need to add it again.

(Thanks to @akshaymaurya26 and @xmiseggs for suggesting this [#95](https://github.com/jhaiian/ClintGecko/issues/95) [#97](https://github.com/jhaiian/ClintGecko/issues/97))

---

### Website Blocker

#### A New Look

- A new card at the top shows if protection is on and how many categories and websites of your own are active.
- Filter the categories by **All**, **On**, or **Off**.
- Changes now wait for you. A banner says **Changes not applied yet** and you tap **Apply** when you're ready.
- The **Additional websites** screen got the same refresh, with clearer messages when it's empty or nothing matches your search.

#### New Block Lists

The Block List Project stopped updating its lists, so Website Blocker now uses the [HaGeZi DNS Blocklists](https://github.com/hagezi/dns-blocklists). It offers **Gambling**, **Malware**, **Piracy**, **Pornography**, **Scam**, and **Social**.

- **Abuse**, **Crypto**, **Drugs**, **Fraud**, **Phishing**, **Ransomware**, **Redirect**, **Torrent**, and **Tracking** are no longer offered, since they have no HaGeZi equivalent.
- Your categories were turned off and the old lists were removed. Turn on the ones you want and tap **Apply** to download the new lists. Until then, nothing from the old lists is blocked.
- Websites you added yourself are kept, and they start blocking again when you tap **Apply**.
- You'll see a message explaining all of this the first time you open Clint after updating.

(Thanks to @slavaolesik for reporting this [#108](https://github.com/jhaiian/ClintGecko/issues/108) [#139](https://github.com/jhaiian/ClintBrowser/issues/139))

---

### Quiver Guard

Quiver Guard has its own look now, instead of sharing the Website Blocker's layout.

- A card at the top shows if Quiver Guard is on, with the main switch and live stats: **Active lists**, **Rules in use**, and **Blocked this session**.
- **Auto-update** and the manual filter sit side by side in their own tiles, so they're easy to find.
- Your filter lists are grouped under **Filter lists**, with how many rules each one has and a checkmark on the ones that are active. Tap a list that isn't downloaded yet to download it.
- The button at the bottom reads **Apply changes** when you've changed something and **Add list** when you haven't.
- The setup guide now points to the new layout.

---

### Downloads

- The time left now stays steady while a download runs, and it shows the same time in the queue, the summary card, and the notification.
- The live update notification now shows the speed and the time left in its text.
- The live update notification no longer has a **Cancel** button, so you can't tap it by accident. **Pause** is still there.
- **Live updates** is now off by default. Turn it on in Customize downloads if you want it.

---

## Improvements

- **Let Quiver Guard handle popups** is now off by default. Turn it on in Settings › Look and feel if you want Quiver Guard to block ad popups on its own and let the rest open without asking.
- New **Home button on the right** in Settings › Look and feel. It moves the home button to the right of the address bar so it's easier to reach with one hand. It works when the address bar is at the bottom and the home button is shown.
(Thanks to @xmiseggs for suggesting this [#94](https://github.com/jhaiian/ClintGecko/issues/94))
- New **Back goes to home page** setting in Settings › Look and feel. When there's no previous page, Back opens the home page instead of closing the browser. It's off by default.
(Thanks to @xmiseggs for suggesting this [#99](https://github.com/jhaiian/ClintGecko/issues/99))
- **Clear data on exit** now also clears your recently closed tabs.
- **Delete browsing data** now closes the tabs it deletes without adding them to Recently closed or offering Undo.
- Exporting your bookmarks as a SQLite file now only includes the bookmarks of the profile you're using.
- Clint no longer saves favicons from Incognito pages on your device.
- The updater now rejects failed downloads and files that aren't a valid APK, including a copy it saved earlier.
- Deleting a userscript now also deletes the values it saved.
- New **Exit Clint** in the browser menu. It pauses your downloads, stops background playback, closes all of Clint, and clears your data first if **Clear data on exit** is on.
(Thanks to @rdx011 for suggesting this [#98](https://github.com/jhaiian/ClintGecko/issues/98))
- New **Keep image colors** option in Settings › Accessibility. It keeps images and videos in their original colors while a website color mode is on. It's off by default.
(Thanks to @RENBOWS for suggesting this [#103](https://github.com/jhaiian/ClintGecko/issues/103))
- The video player now shows the subtitle files Media Capture found in its subtitle selector, and tells you when a subtitle can't be loaded.
- Blur boxes that sit next to a video, like the ones some websites and userscripts use to hide something on screen, now stay on the video in the fullscreen player.

---

## Other Changes

- Updated Privacy Policy and Terms of Service.

I added the widgets, the new shortcut features, Play with Lucky, the app icon, and the HaGeZi lists to the Privacy Policy. The big ones are what widgets show on your home screen, where anyone who sees your screen can read it, that text you share to a shortcut goes to that shortcut's website, and that Play with Lucky passes the video's link, cookies, and headers to the Lucky app, so I explained why you should only send videos you're okay sharing with it. I also noted that live updates are now off by default, that Exit Clint works with Clear data on exit, and what that setting deletes. The Terms of Service now has sections for Lucky and for shortcuts and widgets. As always, nothing leaves your device except what each feature needs to work.
- Rewrote the whole codebase so it's more organized and easier to read. That's the main reason this update took so long. It also fixed a few bugs along the way, and it makes future updates quicker and safer to make.

---

## Dependency Updates

- Bump `com.android.application` from 9.5.1 to 9.5.3
- Bump `gradle-wrapper` from 9.9.1 to 9.9.3
- Bump `androidx.compose:compose-bom` from 2026.09.00 to 2026.12.00
- Bump `org.jetbrains.kotlin.plugin.compose` from 2.4.21 to 2.5.0
- Bump `androidx.biometric:biometric` from 1.1.0 to 1.4.0
- Add `androidx.glance:glance-appwidget` 1.2.0 for the widgets
- Add `androidx.sharetarget:sharetarget` 1.2.0 for sharing to shortcuts

---

## Bug Fixes

- Fixed Live updates on Android 16 phones that only have part of the Live Updates support. They work there now. v1.2.7-r2 only hid the setting on those phones.
- Fixed Cloudflare and other bot checks flagging Clint as tampered with. Clint's own scripts no longer run inside captcha and challenge frames. Your userscripts still follow their own match rules.
(Thanks to @rdx011 for reporting this [#101](https://github.com/jhaiian/ClintGecko/issues/101))
- Fixed websites being able to use Clint's userscript bridge directly. Pages could make requests with your cookies, read the values your scripts saved, start downloads, and post notifications. Now every userscript gets its own secret key, saved values stay with their script, and requests only go to the page's own site and the hosts a script lists with `@connect`. Clipboard reads need the site's clipboard permission, and notification prompts use the page's real address.
- Fixed Quiver Guard replacing a working filter list with a web page, like a Wi-Fi login page or an error page, when a download or update got one by mistake. Those files are now rejected.
- Fixed a crash that could happen when Website Blocker's lists were rebuilt while a page was loading.
- Fixed Website Blocker asking to rebuild at the wrong times. It now asks after you remove or re-download a list or change your own websites, and not when nothing changed. A list that failed to download can be turned off, and the screen refreshes when you come back to it.
- Fixed stream downloads ignoring your download schedule and **Wi-Fi only**. They now wait for the schedule window, a scheduled start time, and an unmetered network, and they queue when every download slot is busy. Turning **Wi-Fi only** on or off for one download now takes effect right away, and changing the default no longer pauses and resumes the downloads you already have.
- Fixed downloads being dropped without a word when your custom download folder couldn't be reached. They now go to the default folder and a message tells you.
- Fixed download notifications sometimes replacing each other's **Open** button or opening the wrong thing.
- Fixed streams you added by hand failing with a 403 error. The referer and cookies you typed in are now sent.
- Fixed stream files being saved with the wrong extension. Raw MPEG-TS is saved as `.ts`, converted TS as `.mp4` or `.aac`, and fragmented MP4 as `.mp4` or `.m4a`.
- Fixed stream downloads trying segments again and again after the server refused them with an error like 403 or 404. They're now treated as refused by the server.
- Fixed Media Capture downloads not asking for storage access first on Android 9 and older.
- Fixed Settings forgetting a change that needs a restart when you changed the theme, accent color, or language. Setup also no longer resets your toolbar and search engine.
- Fixed the refresh link tab closing when you switched to another app to sign in or solve a check.
- Fixed online search suggestions sometimes showing the results of an earlier search.
- Fixed the reload and stop button following another tab's loading instead of the tab you're on.
- Fixed your open tabs and shortcut tabs sometimes being restored from an older save.
- Fixed opening a shortcut for the tab you're already looking at switching to that tab again.
- Fixed the list card in the browser menu looking washed out in dark themes.
- Fixed the toolbars and address bar looking flat with Material You's soft tint and the pure background.
- Fixed Clint crashing when you installed a large userscript. Big scripts now install, and if one can't be installed you get an error instead of a crash.
(Thanks to @sf467 for reporting this [#134](https://github.com/jhaiian/ClintBrowser/issues/134))
- Fixed the page jittering when you held a scroll while the toolbar was hiding.
(Thanks to @kochurmatha-cpu for reporting this [#142](https://github.com/jhaiian/ClintBrowser/issues/142))

---

# v1.2.7-r2

This is a small emergency update for v1.2.7. It fixes a problem you reported right after the release and adds a few things you asked for. Thank you all for the quick reports!

---

## Improvements

- New **Let Quiver Guard handle popups** setting in Settings › Look and feel. It's on by default. When Quiver Guard is on, it blocks ad popups on its own and the rest open without asking. Turn it off if you want every pop-up to another site to ask first.
(Thanks to @anonymous-shanks for reporting this [#79](https://github.com/jhaiian/ClintGecko/issues/79))
- The link, image, and link preview menus now show **Open in normal tab** instead of **Open in incognito** when you're already in an Incognito tab, so you can move a link out of Incognito in one tap.
(Thanks to @anonymous-shanks for suggesting this [#93](https://github.com/jhaiian/ClintGecko/issues/93))
- New **Open in new tab in group** in the link menu. It opens the link in the background and puts it in a group with the tab you're on. It shows up when tab groups are turned on.
(Thanks to @anonymous-shanks for suggesting this [#93](https://github.com/jhaiian/ClintGecko/issues/93))

---

## Bug Fixes

- Fixed Clint crashing when a download started on some Android 16 phones. Those phones only have part of the Live Updates support, so Clint now checks for it first and uses a normal download notification when it's missing. The **Live updates** setting is hidden on those phones too.
(Thanks to @cabinz3q for reporting this [#91](https://github.com/jhaiian/ClintGecko/issues/91))

---

# v1.2.7

## Announcement

Today, November 24, 2026, marks the anniversary of the premiere of Hawkeye, my favorite show of all time. To celebrate, I'm introducing all of you to:

- **[Kate](https://github.com/jhaiian/Kate)** – An open-source local music player with synced lyrics and customizable themes.
- **[Lucky](https://github.com/jhaiian/Lucky)** – An Android video player built with Rust, featuring motion interpolation.

I engineered both of them, and both support Clint themes!

Lucky is still in early development, but frick it, I'm releasing it today as well.

As for Clint, read the full changelog below!

---

## What's New

### Video Player

Clint now has its own video player! It works with videos on almost any website.

- Tap a website's fullscreen button and the video opens in Clint's player instead. If you'd rather use the site's own player, turn off **Use for website fullscreen**.
- A small floating bar shows up over videos with **Pop-up player**, **Fullscreen**, and a close button. You can use it to open any video in Clint's player, even when the site's fullscreen button doesn't work.
- The player has a seek bar, play and pause, skip back and forward, playback speed from 0.25x to 3x, screen fit (Fit, Stretch, Zoom, Original, 16:9, and 4:3), lock controls, rotate screen, pop-up player, and play in background. Live streams show a **LIVE** badge.
- Swipe the left side to change the brightness, the right side to change the volume, or across the screen to seek.
- Double-tap the left or right side to skip back or forward, and press and hold to play at 2x until you let go.
- If Media Capture found other qualities or audio tracks for the video, you can switch between them right from the player. Subtitles that come with the video can be turned on and off too.
- Clint remembers the screen fit you picked.
- The screen stays on while a video is playing.
- **Auto picture-in-picture** keeps a fullscreen video playing in a small window when you leave the app. The window has skip back, play and pause, and skip forward buttons, and the video fills the whole window.
- Switching to another tab closes the player.
- The Media Capture video preview and the new **Play** button in the download dialog use the same player.

#### Video Player Settings

Everything is in the new **Video player** page in Settings › Browser.

- Turn the player, **Use for website fullscreen**, **Floating video button**, and **Auto picture-in-picture** on or off.
- Turn **Swipe gestures**, **Double-tap to skip**, and **Hold to speed up** on or off.
- **Remember brightness and volume** brings back the levels you last set with swipe gestures when a video opens. It's off by default.
- **Skip interval** can be 5, 10, or 30 seconds.
- **Player buttons** lets you choose which buttons show in the player.
- **Progress bar style** has Slider, Thin line, Thick bar, Squiggle, and Dots.
- **Hide controls after** 2, 4, 6, or 10 seconds.
- **Theme-colored icons** tints the player icons with your accent color instead of white.

(Thanks to @Woallin, @xmiseggs, @meishah, and @gigisforza70 for suggesting this [#14](https://github.com/jhaiian/ClintGecko/issues/14) [#38](https://github.com/jhaiian/ClintGecko/issues/38) [#85](https://github.com/jhaiian/ClintGecko/issues/85) [#72](https://github.com/jhaiian/ClintBrowser/issues/72))

---

### Profiles

Profiles are now fully separate from each other. Each one has its own tabs, cookies, site data, bookmarks, history, downloads, and site permissions, so you can keep things like Work and Personal apart.

- Tap a profile to switch to it, or use **Switch profile** in the browser menu or the tab manager's ⋮ menu.
- Tabs from every profile stay in your tab manager. Opening a tab from another profile switches you to that profile.
- New **Temporary profile** option. Its tabs, data, and bookmarks are erased when its last tab closes or when you close the app.
- New **Profile switcher** button for the address bar. Tap it to pick a profile, or long press it to switch to the next one. It's hidden by default, so turn it on in Customize Toolbar if you want it.
- Each profile can also have its own homepage and favorites.
- Deleting a profile now also deletes its bookmarks, history, and site permissions. Its downloads move to the Default profile.

(Thanks to @Subbarao6338 for suggesting this [#71](https://github.com/jhaiian/ClintGecko/issues/71))

---

### A New Browser Menu

The browser menu got a full redesign.

- Items are now grouped into **Quick actions** (a grid of icon tiles), **Toggles** (on and off chips), and a **List** of full-width rows.
- A page header at the top shows the site name and whether the connection is secure.
- A navigation bar with Back, Forward, Reload, Bookmark, and Share. You can swap any of them for Home or New tab, or hide the bar completely.
- New **Create Favorite** item. It opens the Add site dialog with the current page already filled in.
- New **Find in page** item.
- A **Customize** shortcut at the bottom of the menu.

#### Customize Menu

- Drag items between sections, or tap the section button on an item to move it. Items in **Hidden** won't show up in the menu.
- New **Grid columns** (3, 4, or 5), **Density** (Comfortable or Compact), **Page header**, **Labels under icons**, and **Show navigation bar** options.
- Tap a navigation bar button to swap it for another one.
- A live preview of your menu at the top. Tap the arrows to see it fullscreen.
- Your old order and hidden items carry over.

(Thanks to @Subbarao6338 and @super585 for suggesting this [#69](https://github.com/jhaiian/ClintGecko/issues/69) [#81](https://github.com/jhaiian/ClintBrowser/issues/81))

---

### Customize Toolbar

New **Customize Toolbar** page in Settings › Look and feel.

- Reorder the buttons next to the address bar, or turn off the ones you don't use. That's Media Capture, Profile switcher, and the tab counter. The menu button is always shown.
- Pick 3 to 6 actions for the bottom bar and drag to reorder them. You can choose from Back, Forward, Home, Reload, Bookmark, Share, New tab, Tabs, Downloads, History, Find in page, and Menu.
- Every bottom bar button can have its own long-press action. Tap the hand icon to pick one.
(Thanks to @akshaymaurya26 for suggesting this [#27](https://github.com/jhaiian/ClintGecko/issues/27))
- **Compact bars** makes the address bar and bottom bar shorter.
(Thanks to @wibucter for suggesting this [#44](https://github.com/jhaiian/ClintGecko/issues/44))
- **Button labels** shows a label under each bottom bar button.
- **Also show at the bottom** adds the bottom bar buttons under the address bar when the address bar is at the bottom.
- New **Progress bar** option for the page loading line. Keep **Classic** or switch to the new Material 3 **Squiggle**.
(Thanks to @RENBOWS for suggesting this [#77](https://github.com/jhaiian/ClintGecko/issues/77))
- **Search bar shape** moved here. It's used by the address bar, the search screen, and the homepage.

Compact bars, button labels, and the bottom row need a restart. Clint asks first, and if you pick **Later** it restarts when you leave the page.

---

### Homepage Customization

Homepage settings now have their own page in Settings › Browser › Homepage, with a **Live Preview** at the top. Tap the arrows to see it fullscreen.

#### Header

- **Header Style** shows the logo and title, only the logo, only the title, or nothing.
- **Custom Title** replaces the name on your homepage. Leave it empty to use the default.
- **Show Greeting** adds a greeting above the title based on the time of day.

#### Content

- **Quick Action Buttons** lets you pick which buttons show. You can choose from Bookmarks, History, Downloads, Incognito switch, Settings, and Profiles.
- **Section Order** lets you rearrange the search bar, quick actions, favorites, recent sites, and widgets.
- New widgets for a **Clock**, **Continue where you left off**, and **Active downloads**.
- **Recent Sites Shown** from 1 to 10.
- **Voice Search Button** to show or hide the microphone in the search bar.

#### Tiles and Cards

- **Favorites Columns** can be Auto or 3 to 6.
- **Tile Shape** (rounded square, circle, or square), **Tile Size**, and **Tile Labels**.
- **Folder Icon** can show a preview grid of the sites inside or a plain folder.
- **Card Opacity** and **Card Corner Radius**.

#### Background

- New **Solid Color** design with any color you want.
- New **Custom Gradient** design that blends two colors at any angle.
- New **Image Dimming**, **Image Blur**, and **Parallax Scrolling** options for your own photo.
- **Separate Dark Theme Image** lets you use a different photo while the dark theme is on.

#### Profiles

- **Customize For** lets each profile have its own homepage.
- **Separate Favorites** gives a profile its own favorites instead of sharing the default ones.
- **Reset to Default** removes a profile's own homepage settings.

---

### Search Suggestions

Search suggestions are cleaner now and a lot more customizable.

- New **Compact** style, now the default. It drops the boxed icons, card backgrounds, and dividers. The old style is still there as **Cards**.
- Repeated history entries are merged, and history that just repeats what you typed is hidden.
- New **Open tabs** section. Tap **Switch to tab** to jump to a tab you already have open.
- Your homepage favorites show up when the search bar is empty.
- A **Paste & Go** button opens a copied link or text right away.
- Swipe a history suggestion to delete it. Long press a suggestion to fill it into the search bar or remove it.
- The part of a search suggestion you haven't typed yet is now in bold.
- New engine button inside the search field. Tap it to search once with a different engine without changing your settings. Web addresses still open directly.
- The back arrow in the search field is gone, since the back gesture already closes the search screen.

#### Suggestions Settings

Suggestions now have their own page in Settings › Browser › Suggestions.

- **Suggestion style**, **Section order** (Bookmarks first, History first, Web suggestions first, or Mixed), and **Text size**.
- **Web addresses** shows only the domain, the full address, or nothing.
- **Show section titles** and **Show fill arrow**.
- **Bookmark suggestions shown** and **History suggestions shown**.
- Switches for open tabs, favorites, Paste & Go, and the quick engine switch.

#### Custom Search Engines

- You can now add as many custom search engines and suggestion APIs as you want, instead of just one. They work for both normal browsing and Incognito.
- Each one has a name, an optional description, and its URL. The description shows under the name in the pickers.
- Search engines and suggestion APIs now have their own editors, and the `{query}` hint is only shown once.
- Custom engines also show up in the one-time engine picker.
- Your old custom search engine and suggestions API are moved into the list automatically.

(Thanks to @xmiseggs for suggesting this [#62](https://github.com/jhaiian/ClintGecko/issues/62))

---

### Find in Page

Clint now has Find in page!

- Open it from the menu, the text selection menu, or the bottom bar if you add it there. When you type in the address bar, Clint also offers to find that text on the current page.
- Every match is highlighted, and small markers on the right edge show where the matches are on the page.
- Search options for **Match case**, **Whole word**, **Links only**, and **Regex**.
- **Results** shows every match in a list with the text around it. Tap one to jump to it.
- Your recent searches show up when the bar is empty. You can also paste or search by voice.
- With a keyboard, Ctrl+F opens it, F3 or Ctrl+G goes to the next match (add Shift to go back), and Esc closes it.

#### Find in Page Settings

New **Find in page** page in Settings › Browser.

- **Show bar at the top** puts the find bar under the top toolbar instead of above the keyboard.
- **Match markers on the edge**, **Remember search options**, and **Suggest in the address bar**.
- **Save recent searches** and **Clear recent searches**. Nothing is saved in private tabs.

(Thanks to @NielSync and @rayfonz for suggesting this [#90](https://github.com/jhaiian/ClintBrowser/issues/90) [#113](https://github.com/jhaiian/ClintBrowser/issues/113))

(Thanks to @NielSync for the PR that started this [#103](https://github.com/jhaiian/ClintBrowser/pull/103))

---

### Tabs

#### Pinned Tabs

You can now pin tabs from the tab's menu in the tab manager or the tab strip.

- Pinned tabs stay at the start of your tabs and show as a small icon in the tab strip.
- **Close all tabs**, **Close other tabs**, closing duplicates, and auto-closing inactive tabs all skip pinned tabs.
- Pinned tabs are kept loaded in the background longer than other tabs.
- A pinned tab can't be in a group.

#### Sort Tabs and Group by Site

- New **Sort tabs** option in the tab manager's ⋮ menu. Sort by **Last used**, **Site**, or **Title**. Pinned tabs stay first and groups stay together.
- New **Group by site** option. It puts every site that has 2 or more ungrouped tabs into its own group, with a name and color picked for you.

#### Recently Closed

New **Recently closed** list in the tab manager's ⋮ menu.

- It keeps your last 25 closed tabs. Incognito tabs are never saved.
- Tap one to reopen it, and it goes back into its group.
- Remove tabs one by one or tap **Clear all**.
- The list is cleared when you delete your browsing history or remove a profile.

#### Close Tabs with Back

New **Close Tabs with Back** setting in Settings › Look and feel.

- **Tabs opened from links** (default) closes a tab opened from a link and takes you back to the tab that opened it.
- **Any tab** closes the current tab and switches to the last tab you used. Pinned tabs stay open.
- **Never** only goes back to the previous page.

(Thanks to @Zarif321 and @Iconicspectre99 for suggesting this [#122](https://github.com/jhaiian/ClintBrowser/issues/122) [#114](https://github.com/jhaiian/ClintBrowser/issues/114))

---

### Custom Tabs

Clint now supports Custom Tabs, so apps that open links in an in-app browser can use Clint for it.

- Clint shows up as a Custom Tabs browser for apps that look for one.
- Links open in a simple Clint window with a close button, the page title, and the site address.
- The ⋮ menu has **Share**, **Copy link**, and **Open in Clint**.

---

### Download Manager

#### View Modes

The library now has 10 view modes to choose from, **Grid**, **Small grid**, **Extra small grid**, **Big list**, **Large list**, **List**, **Small list**, **Extra small list**, **Compact list**, and **List without images**.

Pinch to zoom in or out to switch between them. The items morph smoothly from one layout to the next.

(Inspired by Kate)

#### Customize Downloads

New **Customize downloads** page in Settings › Downloads, with a live preview of a download and its notification.

- **Progress style** (Ring or Bar) and **Density** (Compact, Comfortable, or Spacious).
- Show or hide **thumbnails**, **speed**, **time remaining**, **source site**, and the **parts bar**.
- Show or hide the **live speed card**, the **download graph**, and the **total speed graph**. **Pause all** stays in the menu when the speed card is hidden.
- **Default sorting** for the library.
- **Tapping a finished download** can open the file, show its details, or share it.
- **Details menu actions** lets you choose which actions show up in a download's details.
- Notification options for **Action buttons**, **Speed and time left**, **Progress bar**, and **Quiet completion**.

(Thanks to @iHarryPotter178 for suggesting this [#88](https://github.com/jhaiian/ClintBrowser/issues/88))

#### Live Updates

On Android 16 and newer, active downloads now show as a live update on the status bar, the lock screen, or the island on supported phones. It shows the percentage in the status bar and has Pause and Cancel buttons. It's on by default, and you can turn it off with **Live updates** in Customize downloads. If Android is blocking it for Clint, a shortcut takes you to the right system setting.

#### Saved Locations

You can now save several download folders in Settings › Downloads › **Saved locations** and pick where each download goes right from the download dialog. This works for links, manual downloads, and MEGA.

#### Use Any Download Manager

The **Download manager** setting has a new **Custom app** option, so you can send downloads to any download manager you have installed, like AB Download Manager.

Third-party download managers now get the site's cookies, User-Agent, and referrer, so downloads that need your login keep working. Cookies can give full access to your account on that site, so Clint warns you about this at the top of the dialog. Only pick a download manager you trust.

(Thanks to @TivyxLab and @pal246 for suggesting this [#18](https://github.com/jhaiian/ClintGecko/issues/18) [#80](https://github.com/jhaiian/ClintGecko/issues/80))

#### Links From Other Apps

When another app sends a link to Clint's download manager, only the download dialog shows up now, right on top of that app. Before, the whole Downloads screen opened. Clint also uses the cookies, User-Agent, referrer, and file name the other app sends with the link.

(Thanks to @Subbarao6338 for reporting this [#67](https://github.com/jhaiian/ClintGecko/issues/67))

#### Play Before You Download

Video downloads now have a **Play** button in the download dialog. It opens the video in Clint's player with the same User-Agent, referrer, and cookies as the download, so you can check it before saving.

#### More Reliable Downloads

- Downloads that can't be resumed now wait up to an hour for a stalled connection to come back. Before, they failed after 60 seconds and started over from zero.
- On Android 8 to 13, Clint keeps Wi-Fi awake while downloading so it doesn't go into power saving with the screen off.
- If Android stops a download job, downloads that can't be resumed move to the foreground service instead of being stopped.
- **Pause all**, bulk pause, and the notification's Pause button no longer pause a download that can't be resumed once it has started, since that would throw away its progress.
- If a server starts refusing extra connections with a 403 error, Clint now uses fewer connections instead of failing, just like it already did for 429 errors. It also remembers the lower number for that server.
- A connection that gets no data for 15 seconds now reconnects on its own.
- Pausing now stops a download right away.
- Changing the number of concurrent downloads now applies right away.
- Queued downloads show their place in the queue and their details.

---

### Media Capture

Media Capture got a redesign.

- Media info now wraps onto more lines, so the size, codec, bitrate, and duration are never cut off.
(Thanks to @anonymous-shanks for suggesting this [#40](https://github.com/jhaiian/ClintGecko/issues/40))
- New **Select multiple** mode with **Select all** and **Deselect all**. The header shows how many you picked and their total size. Download them all at once from one dialog, or add them to Downloads paused.
(Thanks to @anonymous-shanks for suggesting this [#39](https://github.com/jhaiian/ClintGecko/issues/39))
- New **Hide small media** setting in the Media Capture settings. It hides anything smaller than the size you pick, in KB or MB, with a few presets. Subtitles and media with an unknown size always stay visible. A banner shows when the filter is on, with a **Show all** button and a "Showing X of Y" count.
(Thanks to @anurag565 for suggesting this [#104](https://github.com/jhaiian/ClintBrowser/issues/104))
- The sheet no longer goes under the navigation bar or the keyboard.

---

### Parental Controls

New **Parental controls** page in Settings, under Protection.

#### Parental Password

- Set a password that only you know. It's separate from your phone's screen lock and needs at least 4 characters.
- Once it's set, changes that could weaken your protection ask for it first.
- The password is never saved as plain text.
- After too many wrong tries, it locks you out for a while. Each lockout lasts longer, up to 30 minutes.
- If you forget it, it can't be recovered.

#### What It Protects

You can turn protection on or off for each area. Turning one off needs the password.

- **Website Blocker** asks for it before you turn the blocker off or delete its lists and websites.
- **History** asks for it before you delete history entries, clear all history, remove search suggestions, delete browsing data that includes history, or turn on clearing history on exit.
- **Backup restore** asks for it before you restore a backup.

#### Harder to Turn Off Website Blocker

Even without a password, Website Blocker is now harder to turn off on a whim. Turning off the blocker, an active category, or Additional Websites, or resetting or deleting protected lists, now makes you wait 30 seconds and then type a random 6-character code. The toggle in the browser menu no longer turns it off in one tap either. If you set a parental password, it replaces the wait and the code.

(Thanks to UnbeatenPlayzYT from Discord for suggesting this)

---

### Accessibility

New **Accessibility** page in Settings.

- **Automatic font sizing** keeps website text in sync with your Android font size.
- Turn it off to pick your own **Font size** for websites, anywhere from 50% to 200%.
- **Zoom on all websites** lets you pinch to zoom even on sites that try to block it.

(Thanks to @fajarrasyid, @xmiseggs, and @lu8cho for suggesting this [#24](https://github.com/jhaiian/ClintGecko/issues/24) [#35](https://github.com/jhaiian/ClintGecko/issues/35) [#110](https://github.com/jhaiian/ClintBrowser/issues/110))

#### Website Colors

New **Website colors** option.

- **Original colors** shows websites the way they are.
- **Grayscale** replaces all colors with shades of gray.
- **Sepia** gives pages warm brown tones, like an old photo.
- **Black and white** uses only black and white for the strongest contrast.
- **Monochrome** uses shades of a single color that matches your theme.

It applies to all your open tabs right away, no reload needed.

(Thanks to UnbeatenPlayzYT from Discord for suggesting this)

---

### Website Theme

Websites no longer have to follow Clint's theme.

- New **Websites follow app theme** switch in Settings › Look and feel. It's on by default, so nothing changes unless you turn it off. When it's off, websites aren't darkened or forced light by the app theme anymore, and sites with their own dark mode use it based on your phone's setting.
- New **Website Theme** toggle in the browser menu. It switches the page you're on between following the app theme and its own appearance.
- Long press the toggle to open the **Website Theme** page. **Save State** remembers your choice for each site and applies it on future visits. **Do Not Save State** (default) only keeps it for the current session. Saved sites show up in the list there.

(Thanks to @jesusmabas for suggesting this [#78](https://github.com/jhaiian/ClintBrowser/issues/78))

---

### Network Recovery

After you turn a VPN on or off, or switch networks, pages in Clint could stay offline until you closed the app completely. Not anymore.

- New **Recover after network changes** setting in Settings › Misc › Network. It's on by default. When your network changes, Clint reconnects your pages and quietly restarts the browser engine. Your tabs are restored.
- If the switch happens while Clint is in the background, the restart waits until you come back.
- It's skipped while Incognito tabs, downloads, or background playback are active, so you don't lose anything.
- New **Restart browser engine** option there too, if a page ever stays offline.

(Thanks to @Linyesantan for the PR that started this [#115](https://github.com/jhaiian/ClintBrowser/pull/115))

---

### A New Setup

The first-time setup has been redesigned from scratch, with an animated picture for every step and a step counter at the top.

- The welcome screen shows what Clint can do, like the download manager, Media Capture, and built-in ad blocking, before you agree to the terms.
- **Look** has your theme, accent color, and the pure background option. Only a few accent colors show at first. Tap **Show all colors** to see the rest.
- **Layout** has the address bar position, menu style, and **Hide toolbars while scrolling**.
- **Search** lets you pick your search engine, now with each engine's icon and a preview.
- **Privacy** has blocking third-party cookies, removing tracking parameters, Global Privacy Control, and Do Not Track.
- **Security** has HTTPS-Only Mode, WebRTC protection, clear data on exit, and screenshot blocking.
- **Notifications** (Android 13 and newer) and **Default browser** steps, then you're all set.

---

### New Languages

Clint is now available in:

- **Simplified Chinese** (简体中文)
- **Vietnamese** (Tiếng Việt)
- **French** (Français)
- **German** (Deutsch)
- **Arabic** (العربية)

(Thanks to @Linyesantan for the Simplified Chinese translation [#116](https://github.com/jhaiian/ClintBrowser/pull/116))

---

## Improvements

- New **Strip HTTP/HTTPS/WWW from URLs** setting in Settings › Look and feel. It hides `http://`, `https://`, and `www.` in the address bar and the tab tray. It's on by default.
- The toolbars now follow your finger when they hide on scroll and settle when you let go. Before, they snapped after you scrolled a certain distance, which made them jump back and forth on slow scrolls.
- Long pressing an image now finds it even when it's under another layer. It also works with background images, `<picture>` images, lazy loaded images, SVGs, and canvases, and picks the largest version of the image.
(Thanks to @HatoGreyrat for suggesting this [#74](https://github.com/jhaiian/ClintBrowser/issues/74))
- Long pressing a linked image now shows the image actions too, like **Download image**, **Preview image**, **Open image in new tab**, **Copy image**, and **Share image**.
- Opening a MEGA link now shows a floating **Download from MEGA** button instead of opening the download dialog right away.
(Thanks to @Zarif321 for suggesting this [#109](https://github.com/jhaiian/ClintBrowser/issues/109))
- History now keeps everything until you clear it. Before, only your last 50 sites were kept.
(Thanks to @Iconicspectre99 for reporting this [#114](https://github.com/jhaiian/ClintBrowser/issues/114))
- You can now swipe snackbars away instead of waiting for them to disappear.
(Thanks to @anonymous-shanks and @NielSync for suggesting this [#78](https://github.com/jhaiian/ClintGecko/issues/78) [#90](https://github.com/jhaiian/ClintBrowser/issues/90), and to @NielSync for the PR that started this [#101](https://github.com/jhaiian/ClintBrowser/pull/101))
- The notification icon is bigger now, so it's the same size as other apps.
(Thanks to @RENBOWS for suggesting this [#76](https://github.com/jhaiian/ClintGecko/issues/76))
- Every finished download now shows up in your gallery and other apps right away, including images saved from blob and data links and Media Capture streams.
(Thanks to @Linyesantan for the fix [#117](https://github.com/jhaiian/ClintBrowser/pull/117))
- New **Bookmarks** entry in Settings › Browser.
- About now has a **More apps by the developer** section with Kate, Lucky, and Clint Gecko.

---

## Other Changes

- Updated Privacy Policy and Terms of Service.

I added profiles, parental controls, the video player, Custom Tabs, Website Theme, network recovery, Accessibility, recently closed tabs, Find in page, and the new download options to the Privacy Policy. The big one is third-party download managers. They now get the site's cookies so downloads that need your login keep working, so I explained what that means and why you should only pick one you trust. I also added that finished downloads now show up in your gallery, and the new live update permission. The Terms of Service now has sections for the video player, third-party download managers, and parental controls. As always, nothing leaves your device except what each feature needs to work.

- The store listings are now translated into Vietnamese, French, German, and Arabic too.

---

## Dependency Updates

- Bump `com.android.application` from 9.4.1 to 9.5.1
- Bump `gradle-wrapper` from 9.8.1 to 9.9.1
- Bump `com.squareup.okhttp3:okhttp` from 5.5.0 to 5.5.1
- Bump `org.bouncycastle:bcprov-jdk18on` from 1.86 to 1.87
- Add `androidx.browser:browser` 1.10.0 for Custom Tabs

---

## Bug Fixes

- Fixed links opened in a new tab from an Incognito tab opening in a normal tab. They now stay in Incognito, and so do images opened in a new tab.
(Thanks to @NielSync for reporting and fixing this [#90](https://github.com/jhaiian/ClintBrowser/issues/90) [#100](https://github.com/jhaiian/ClintBrowser/pull/100))
- Fixed resuming a download after its link expired marking it as complete. Some servers send a playlist or a page instead of the file, and Clint deleted the part you already had and saved that instead. Now it keeps your progress and tells you the link expired.
(Thanks to @DarkHorse313 for reporting this [#86](https://github.com/jhaiian/ClintGecko/issues/86))
- Fixed downloads doing nothing on sites that remove the file link right after you tap Download, like the **Download** button for raw files on GitHub.
(Thanks to @cabinz3q for reporting this [#48](https://github.com/jhaiian/ClintGecko/issues/48))
- Fixed pausing and quickly resuming a multi-part download starting every part over from the beginning.
- Fixed the toolbars staying hidden after you changed the scroll behavior or the address bar position.
- Fixed bottom sheets closing on their own after a quick scroll.
- Fixed the browser menu flickering when dragged to the top of the screen.

---

## Donation

Thank you to **Stefan Zipperer** for donating $5.28 through PayPal!

Every bit of support helps me keep working on Clint. Thank you so much!

---

# v1.2.6

## What's New

### MEGA Downloads

You can now download straight from MEGA links!

- Open a MEGA file or folder link and Clint offers to download it for you.
- Folder links open a picker where you can select all, keep the folder structure, skip files you already added, and download on Wi‑Fi only.
- MEGA downloads can be paused, resumed, and split into multiple parts like any other download.
- Files are decrypted on your device while they download. The key in the link never leaves your phone.
- Clint gets a fresh download link from MEGA every time a download starts or retries, so old links don't break your downloads.
- Quota limits and broken links now show a clear message instead of a vague error.
- Don't want it? Turn off **Detect MEGA links** in Settings › Downloads.

---

### Download Manager

#### Add Without Starting

New **Add** button in the bottom left of every download dialog. It puts the download in your list paused so you can start it later.

- It works for links, streams and Media Capture, blobs, MEGA files and folders, redownloads, and manual downloads.
- It skips the mobile data and battery prompts, since nothing is downloading yet.
- It's turned off while you have a scheduled start set.
- Paused blob downloads are kept safe in app storage, so they survive a restart.

(Thanks to @anonymous-shanks for suggesting this [#32](https://github.com/jhaiian/ClintGecko/issues/32))

#### Refreshing Links

- Each download now remembers the page it came from, separately from the Referer header. Refreshing a link takes you back to the right page instead of just the site's home page or the video player's site. The Properties dialog shows both.
- While you're refreshing a link, picking a video in Media Capture offers to update the paused download right away.
- Updating a link now sends the same User-Agent, Referer, and cookies as the download, skips the check when the link didn't change, ignores error pages, and tells you when a link opens a web page instead of a file.

(Thanks to @DarkHorse313 for reporting this [#16](https://github.com/jhaiian/ClintGecko/issues/16))

#### Download History

New **Save download history** and **Save Incognito download history** switches in Settings › Downloads. Turn one off and finished downloads from that mode won't stay in your Downloads list. The file and the completion notification stay either way. Unfinished, paused, and failed downloads are always kept so you can resume or retry them.

(Thanks to @anonymous-shanks for suggesting this [#32](https://github.com/jhaiian/ClintGecko/issues/32))

#### Duplicate File Handling

New **Duplicate file handling** setting in Settings › Downloads.

- **Always ask** lets you choose what to do each time.
- **Add a duplicate** keeps both files and adds a number to the new one.
- **Overwrite existing file** replaces the old file.

The automatic options only kick in when the existing download is already finished.

#### Other Download Changes

- The Downloads library remembers whether you used grid or list view.

(Thanks to @anonymous-shanks for suggesting this [#32](https://github.com/jhaiian/ClintGecko/issues/32))

---

### Media Capture

#### Better Detection

Media Capture now finds streams on a lot more sites.

- It catches playlists served without a file extension or with an unusual file type.
- It recognizes DASH manifests by their content.
- It no longer misses media that loads before a tab is fully set up, or media loaded by a service worker.
- It skips links it already listed.
- It keeps your results when a page only changes the part after `#` in its address.

(Thanks to @Ahmedal2022 for the patch that started this [#36](https://github.com/jhaiian/ClintGecko/issues/36))

#### YouTube

YouTube protects its videos in a way Media Capture can't save.

- If YTDLnis is installed, opening Media Capture on YouTube sends the page straight to YTDLnis.
- If it isn't, Media Capture explains why YouTube can't be captured and shows a **Get YTDLnis** button that opens its latest release.

---

### Incognito

- New **Incognito search engine** and **Incognito search suggestions** settings. Incognito can now use a different search engine and suggestions provider than normal browsing, and each one can have its own custom entry. Both start as **Same as normal**, so nothing changes until you pick something. Searches, suggestions, the search hint, and the search engine homepage all follow the mode of the tab you're in.
- A silent notification now shows while Incognito tabs are open. Tap it to close all of them at once. It works right from the notification, so you stay in whatever app you're using.
- New **Remember browsing mode** option. If you were last using Incognito, Clint opens in a fresh Incognito tab on the homepage. Your Incognito tabs are still never saved. It's off by default.

(Thanks to @anonymous-shanks for suggesting the notification and Remember browsing mode [#32](https://github.com/jhaiian/ClintGecko/issues/32))

---

## Improvements

- **Delete browsing data** now actually follows the time range you pick. Before, cookies, site data, cache, site settings, and tabs were always deleted for all time. Now only cookies from that range, data from sites you visited in that range, site settings you changed in that range, and tabs you used in that range are removed.
- **Tabs start at bottom** now really reverses the tab order, with your first tab at the bottom and newer tabs above it. Groups and drag and drop follow the new order too. An incomplete row now sits at the top of the grid instead of the bottom.
- Long press the address bar to **Copy** the link, **Paste**, or **Paste & Go**.
- The toolbars now hide and show when you scroll, even while a page is still loading.
- New **Full Brightness Image** option in Homepage settings when you use a custom image. It shows your photo as it is, without the dark overlay.

(Thanks to @sankhababu21 for suggesting this [#19](https://github.com/jhaiian/ClintGecko/issues/19))

- Long press the tab counter to open a new tab.

(Thanks to @akshaymaurya26 for suggesting this [#27](https://github.com/jhaiian/ClintGecko/issues/27))

---

## Other Changes

- Updated Privacy Policy and Terms of Service.

I added MEGA downloads, the YTDLnis handoff, unverified extensions, the new Incognito settings, address bar paste, and the download history switches to the Privacy Policy. I also fixed the Delete browsing data part, since it now follows your time range. The Terms of Service now has a MEGA section and covers unverified extensions and YTDLnis. As always, nothing leaves your device except what each feature needs to work.

---

## Dependency Updates

- Bump `com.android.application` from 9.4.1 to 9.5.0
- Bump `androidx.webkit:webkit` from 1.17.0 to 1.18.0
- Bump `gradle-wrapper` from 9.8.1 to 9.8.2
- Bump `com.squareup.okhttp3:okhttp` from 5.5.0 to 5.5.1

---

## Bug Fixes

- Fixed your open tabs sometimes being restored from an older save after a restart.
- Fixed pages going blank after switching your phone between light and dark mode.
- Fixed the number in the tab counter sitting low and off-center, especially with a larger system font size. With big fonts the counter box now grows to fit the number instead of cutting it off, and the custom theme preview matches.
- Fixed old tab thumbnails sometimes sticking around after a tab was closed.

---

## Donation

Thank you to an anonymous supporter for donating $20.44 through PayPal!

Thank you to **Sharashka USA** for donating $5 through Ko-fi!

Thank you to **Gianluca Acuña** for becoming a $1 member on Patreon!

Every bit of support helps me keep working on Clint. Thank you all so much!

---

# v1.2.5

## What's New

### A Rebuilt Download Engine

Most of this update is under the hood. The download engine got a full review and a lot of fixes, so downloads should be faster, lighter, and much more reliable.

#### Auto Mode

The **Split download parts**, **Max simultaneous parts**, and **Concurrent segments** sliders now have an **Auto** option. Slide all the way to the right to use it.

With Auto, Clint picks the number of connections and adjusts it while downloading. It only adds a connection if that actually makes the download faster. It uses fewer connections on mobile data, in battery saver, or when your phone is running hot. It also remembers what worked best for each server, so the next download from that server starts at the right number.

Auto is the new default. If you already changed these sliders, your settings stay the same.

#### More Reliable

- Retries now wait longer each time instead of retrying every 5 seconds forever. The default is 10 retries, and you can still set 0 for unlimited.
- A failed attempt keeps the progress it already made instead of starting over.
- If copying a finished download to your chosen folder fails, only the copy is retried. Before, the file was deleted and downloaded again, forever.
- Downloads can continue in the background even when Android won't let Clint start a foreground service.
- Downloads paused because of no network, Wi-Fi only, or a schedule now resume correctly after a restart.
- Unfinished files now end in `.part` and get their real name once they're done.
- Leftover temporary files are cleaned up.

#### Faster and Lighter

- Downloads to a folder you chose on your device or SD card are now written straight there, instead of being downloaded first and then copied at 100%.
- Stream downloads use a lot less storage. A 4 GB video with separate audio used to need about 12 GB written. Now it's about 8 GB.
- Much fewer disk writes, which means less work for your phone during fast downloads.
- Downloads no longer compete with the rest of the app for resources.
- Fewer notification updates, so notifications don't get stuck or skipped.

#### Streams and Live Recordings

- Pausing, retrying, or restarting the app no longer deletes a live recording. It picks up where it left off.
- A live recording that keeps failing now saves what it already has instead of failing completely.
- Fixed many DASH streams that didn't download at all.
- Streams with unsupported encryption now show a clear message right away, instead of failing only after everything was downloaded.

---

### Background Playback

Background Playback is now also supported in Clint Browser. I thought this was never possible, but I saw 1DM do it, so I retraced my steps and I found how to do it. It works the same way as Background Playback on Clint Gecko, but the difference is the media information is not as detailed.

---

### Quiver Guard

I rewrote some parts of Quiver Guard to increase its adblock compatibility. Now Quiver Guard can block YouTube ads.

---

### Page Translation

You can now translate pages right inside Clint! It uses Firefox's own translation engine, so everything happens **on your device**. The page text never leaves your phone. The only thing downloaded is the language files, and they come from Mozilla.

- A translate bar slides in under the address bar. Pick the source and target languages, then tap **Translate**. Tap **Show original** to switch back.
- The bar shows up when Clint detects a page in another language, from the new **Translate page** item in the menu, or from the translate button in the address bar.
- The bar's menu has **Always translate**, **Never translate** for a language, and **Never translate this site**.
- The bar hides by itself after a few seconds. You can also swipe it up or close it.
- Clint remembers the last language you translated to.
- New **Translations** page in Settings › Browser › Tools. From there you can turn the offer and the address bar button on or off, set Offer / Always / Never for each language, manage sites that are never translated, and download or delete language files.

---

### Site Information

Tap the lock icon in the address bar to see information about the site you're on, just like Chrome and Firefox.

- Whether the connection is secure, plus the site's certificate details (who it was issued to, who issued it, and how long it's valid).
- A warning if you chose to continue past a certificate error.
- Every permission you've saved for the site (camera, microphone, location, notifications, clipboard). Tap one to change it, or reset them all at once.
- Shortcuts to Cookies Control and Site settings.

---

### New Look for Settings

All the settings screens have been redesigned.

- A **Search settings** bar at the top of the main settings screen.
- **Support Clint** now has its own card at the top.
- Categories are grouped into **General**, **Protection**, **Downloads & data**, and **Advanced**, with **About** at the end.
- The Browser, Look and feel, and Downloads screens have been reorganized so related settings sit together. The big "Layout" card in Look and feel has been split up, and **Language** is now at the top.
- Updated descriptions on the main settings screen so they match what each screen actually has now.
- On tablets and in landscape, the selected category is highlighted.

---

### Delete Browsing Data

A new **Delete browsing data** screen, similar to Chrome's. Open it from History › ⋮, or from Settings › Privacy & Security › History.

- Pick a time range: Last hour, Last 24 hours, Last 7 days, Last 4 weeks, or All time.
- Choose what to delete: browsing history, cookies and site data, cached images and files, open tabs, and site settings. Each one shows a summary of what it will clear.
- Closed tabs can be restored with **Undo**.
- Your choices are remembered for next time.

---

### New Languages

Clint is now available in:

- **Hindi** (हिन्दी)
- **Indonesian** (Bahasa Indonesia)
- **Brazilian Portuguese** (Português (Brasil))

---

### New Look for History

- History is grouped into **Today**, **Yesterday**, **Earlier this week**, **Earlier this month**, and **Older**, or by letter when sorted by title.
- Each entry shows the site and the time you visited.
- Tap ✕ to remove an entry, with **Undo** if you change your mind.
- A cleaner selection mode with a **Delete** button.

---

### New Look for Search Suggestions

- Suggestions are grouped into **Bookmarks**, **History**, and **Search suggestions** cards.
- The part of a suggestion that matches what you typed is highlighted.
- URLs are easier to read, without `https://www.` in front.
- To remove a history entry, long-press it.
- A back button in the search field, and the keyboard hides when you scroll the suggestions.
- New switches in Settings › Browser › Search: **Show history in suggestions** and **Show bookmarks in suggestions**.

---

## Improvements

- The browser menu now opens instantly. On some phones (like Xiaomi/HyperOS), it used to take a moment to open, and tapping again could close it.
- Pull to refresh is harder to trigger by accident. It no longer starts when you scroll up to the top of a page, and it's blocked on Instagram Reels, TikTok, Facebook Reels, and YouTube Shorts.
- New **Tab groups** switch in Settings › Look and feel. Turn it off if you don't use tab groups. Your tabs stay open.
- New **Buttons at bottom** option in the tab menu's ⋮ menu. It moves the tab count, search, New Tab buttons, and group chips to the bottom so they're easier to reach with one hand.
- New **Open tabs** option in Settings › Privacy & Security › Clear data on exit › Data to clear. It's off by default.
- Pop-ups from the same site now open without asking. Pop-ups to other sites still ask.
- Location requests from websites now have the **Don't ask me again** option, like camera, microphone, and notifications. You also no longer get two dialogs in a row.
- You can now drag the text cursor past the edge of a text field. That means you can reach the end of a long URL in the address bar.
- The segment map now shows one cell per segment again, and the expanded grid scrolls when a stream has a lot of segments.

---

## Other Changes

- Updated Privacy Policy and Terms of Service.

Translation downloads its language files from Mozilla, so I've added it to the Privacy Policy, along with background playback, site information, delete browsing data, and the new open tabs option for clear data on exit. I also added a note to the Terms of Service that machine translations can be wrong. As always, everything stays on your device except what's needed to download those files.

---

## Bug Fixes

- Fixed the Downloads screen being empty after the app was killed, and new downloads not being saved in that state.
- Fixed pausing and quickly resuming a download sometimes starting it twice.
- Fixed changes to a download's link, cookies, or settings getting reverted while it was downloading.
- Fixed some servers making a download restart over and over.
- Fixed slow or speed-limited downloads pausing and resuming every 30 seconds.
- Fixed being rate limited throwing away most of a download's progress.
- Fixed downloads failing with "Server error 416" when resuming.
- Fixed some HLS streams downloading the whole video for every segment.
- Fixed text fields at the bottom of a page (like Google AI Mode's "Ask anything" box) being covered by the keyboard.
- Fixed the page jumping and a black band showing up when opening or closing the keyboard.
- Fixed fullscreen not working on some embedded video players (like the Dailymotion trailers on FilmAffinity). The screen would flicker and drop out of fullscreen right away.
- Fixed the buttons on the error page not working.
- Fixed a failed download's notification getting stuck when push notifications are off.
- Fixed cancelling a stream conversion leaving an empty file in Downloads.

---

# v1.2.3

## What's New

### Tab Groups

You can finally organize your tabs into groups!

- Select some tabs and tap **Group**, then give the group a name and a color. If all the tabs come from the same site, Clint suggests a name for you.
- Each group sits inside a container tinted with its color. Tap the header to collapse or expand it. A collapsed group shows a small stack of its favicons.
- Drop a tab onto another tab to create a group with both of them, or drop it onto a grouped tab to add it to that group.
- Drag a group by its header to move it around. While you drag it, every group collapses so it moves as a single block.
- The header menu has New Tab in Group, Edit Name and Color, Select Tabs in Group, Ungroup, and Close Group.
- A row of group chips sits under the New Tab buttons. Tap a chip to jump straight to that group.
- New tabs opened from a grouped tab join its group. This includes "Open in new tab" and popups.
- When the current tab is in a group, a **Group Bar** shows the group's tabs as favicons so you can switch between them quickly. You can hide it from the tab menu with **Show Group Bar**.
- Groups and their colors are saved and restored after a restart. Incognito groups are never saved, and a group never mixes normal and incognito tabs.

> Tbh, I don't know if I did a good job. All I know is I've never used tab groups before, so I didn't really know what the convenient way to implement it was.

(Thanks to @BunCat09 for suggesting this [#11](https://github.com/jhaiian/ClintGecko/issues/11))

---

### Tab Strip

- Every tab shows its favicon, title, and a close button. Tabs share the available width and scroll sideways when they don't fit.
- Tap `+` at the end to open a new tab. The strip only shows tabs from your current mode, so incognito tabs never appear next to normal ones.
- Groups appear as colored chips before their tabs. Tap a chip to collapse or expand the group, or long-press it to open the tab menu on that group.
- Long-press a tab for Close Tab, Close Other Tabs, and group options.
- Tabs from a non-default profile show a small dot in the profile's color on their favicon.
- Turn it on or off in Settings › Look and feel › Layout › **Tab strip**. It's on by default on tablets and larger screens and off on phones.

(Thanks to @jamestong420 for suggesting this [#6](https://github.com/jhaiian/ClintGecko/issues/6))

---

### Tab Strip and Group Bar Position

Two new settings in Settings › Look and feel › Layout, **Tab Strip Position** and **Tab Group Bar Position**. Each one can follow the search bar (the default), or always stay at the top or bottom of the screen. Both bars can be shown at the same time, and changes apply right away without a restart.

---

### A Better Tab Menu

- Long-press anywhere on a tab card to drag it. You don't need to aim for the small handle anymore. Long-pressing without moving still starts selection mode.
- Swipe a tab sideways to close it.
- Close a tab, a group, a selection, or all your tabs, and an **Undo** button brings them back exactly where they were. Incognito tabs are never kept for undo, for privacy.
- New **search** button that filters your tabs by title or URL.
- New **Show as list** option in the menu that switches to compact rows with the favicon, title, site, and profile. On wide screens, the list uses multiple columns.

- New **Close duplicate tabs** option. It only shows up when you actually have duplicates, and it keeps the tab you're on.
- Swipe the address bar to open the tab menu, just like Firefox. Swipe down when the address bar is at the top, or up when it's at the bottom. Swiping sideways still switches tabs.

(Thanks to @akshaymaurya26 for suggesting this [#20](https://github.com/jhaiian/ClintGecko/issues/20))

- While dragging a tab, the tab menu now scrolls automatically when you reach the top or bottom.
- The tab menu is lighter and smoother, especially when you have a lot of tabs.

---

### Homepage Favorites

The Favorites section on the homepage is now yours to manage, like Firefox's shortcuts.

- Long-press a tile and drag it to rearrange your favorites.
- Drop a tile onto another tile to make a folder. You can rename a folder, ungroup it, or reorder the sites inside it.
- Long-press a tile for Open in new tab, Edit, Move to folder, and Remove.
- Long-press a site in Recently visited to add it to your favorites.
- Use the new **Add** tile to add any site by name and URL.
- Pick your own image for any tile, or switch back to the site's icon.
- Your favorites are included in settings backup and restore.

(Thanks to @xmiseggs for suggesting this [#4](https://github.com/jhaiian/ClintGecko/issues/4))

---

### Sharper Icons

Say goodbye to blurry little favicons! Icons across the app are now much sharper. That includes your tabs, the tab strip, the group bar, history, bookmarks, suggestions, and homepage tiles. Clint now looks for the best icon the site offers, including SVG icons. If a site doesn't have a good one, Clint uses a high-resolution icon service instead. That only sends the site's address, it's never used in Incognito, and turning off favicons in Data Saver blocks it completely.

"Add to home screen" shortcuts also use these sharper icons now.

(Thanks to @xmiseggs for suggesting this [#4](https://github.com/jhaiian/ClintGecko/issues/4))

---

### Custom Colors

Profiles now have a **Custom color** swatch next to the preset colors (tab groups get one too). Tap it to open the color picker and choose any color you want.

---

### Media Capture

Media Capture now finds every media link on the page, not just the one that's playing. If a site offers 360p, 480p, and 720p, you'll see all of them without switching the quality by hand.

It looks inside video and audio players, links, embedded players, page settings, and popular players like JW Player, Video.js, and Plyr. It also picks up subtitle tracks. Formats that used to show up as `OCTET-STREAM` now show their real name, like MP4, MKV, or MP3.

(Thanks to @34NANAKO34 for suggesting this [#5](https://github.com/jhaiian/ClintGecko/issues/5))

---

## Improvements

- Downloads from links like `video.php` now get their real file extension instead of being saved as `.php`. Clint checks the server's response and the first bytes of the file to work out what it really is.

(Thanks to @34NANAKO34 for reporting this [#5](https://github.com/jhaiian/ClintGecko/issues/5))

---

## Other Changes

- Updated Privacy Policy.

Since Clint now uses Google's icon service as a fallback for sharper icons, I've added it to the Privacy Policy. I also updated it to cover tab groups, homepage favorites, how downloads detect their file type, and how Media Capture scans the page. As always, everything stays on your device except what's needed to fetch an icon.

---

## Bug Fixes

- Fixed desktop mode getting stuck when Save State is enabled. Pages could keep reloading and never leave the desktop site, or two sites could keep bouncing between each other.
- Fixed turning off desktop mode sometimes breaking mobile layouts until the next reload.
- Fixed desktop mode from one tab carrying over to other tabs.
- Fixed turning off desktop mode on a saved site in Incognito being undone on the next page.
- Fixed media players that load videos from script links (like `video.php`) being ignored by Media Capture.
- Fixed closing a tab that came before the current tab sometimes switching you to the wrong tab.

---

# v1.2.2

## What's New

### A Brand-New Download Manager

The Download Manager has been completely redesigned with its own identity.

Before anything else, I want to answer one question:

**Why am I doing this?**

Let's be real. The previous download UI was heavily inspired by 1DM. Don't get me wrong, I love 1DM, but I don't want Clint to be known as a copy of another app. Even though Clint uses a different download engine, most people don't know that, and I don't want its identity to be defined by its similarities to another app.

Clint is growing, and we now have two versions. I want to give the project its own identity, its own design language, and a UI that people can recognize as Clint.

I want people to use Clint because of what Clint offers, not because it reminds them of another app.

I want Clint to be Clint. This rework is another step toward making that happen.

But don't worry, I'm not Supercell. I'm not going to give you a depressing new UI and call it a day. All of my friends like the new UI, so that's a good sign, but I can't speak for everyone. Your feedback is always welcome, and I'm open to suggestions on how to make it even better.

Now, let's talk about what's changed.

The new Download Manager is built around two sections, **Queue** and **Library**, with a cleaner, more modern interface designed to be comfortable to use on any screen size, from small phones to tablets.

---

### Queue

- Live dashboard at the top showing your total download speed, a speed graph for the last minute, peak speed, how many downloads are active and queued, how much is left, an estimate of when everything will finish, and your free storage. Pause All and Resume All are one tap away.
- New download cards with a progress ring around the file's thumbnail. File names wrap instead of getting cut off, and details like speed, time left, running time, and whether a download can be resumed are shown as tags that wrap onto the next line, so everything stays visible.
- Parts map showing which parts of a file are done, downloading, or waiting. For stream downloads, it shows every individual segment along with the exact segment count (for example, "Segments: 775/1032").
- Tap a download to expand it and see its own speed graph with average and peak speed, the full parts or segments map, the source website, quick settings (speed limit, Wi-Fi only, connections), and large Pause and Cancel buttons.
- Up next lists queued downloads in order. Use the arrows to reorder them, or choose Download next to move one to the front.
- Paused and failed downloads have their own groups. Error messages are shown in full.

---

### Library

- Finished downloads are grouped by date: Today, Yesterday, Earlier this week, Earlier this month, and Older.
- Gallery view for photos and videos with real thumbnails and video lengths, or switch to a list view in one tap.
- Real previews throughout the app:
  - Image thumbnails, including SVG
  - Video frames with resolution and duration
  - Album artwork with song title, artist, and duration
  - The first page of PDFs and their page count
  - App icons, app names, and versions for APK files
- Filter by type: Videos, Audio, Images, Documents, Archives, Apps, and Other.

---

### File Details Sheet

The long dropdown menu has been replaced with a bottom sheet. It shows a large preview, the full file name, file details, where the file came from, and how long it took to download. It has big Open and Share buttons and a grid of every other action, including Show in Folder, Rename, Redownload, Copy Link, Copy Name, Copy Path, and Properties. Unfinished downloads also get Settings, New Link, Find Link in Browser, and Download Next.

---

### Gestures and Selection

- Swipe right on a download to pause, resume, retry, or share it. Swipe left to delete it.
- Selection mode now has a bottom action bar for Redownload, Copy Link, Copy Name, Delete, and more.

---

### Download Log

A new **Download Log** setting (Download Settings › General), off by default. When turned on, Clint keeps a detailed log for each download plus a global log covering all downloads, to help diagnose problems. Logs include download settings, server responses, parts and segments with their download URLs, retries, errors, progress, and a summary when a download finishes. Cookies are never recorded.

Open the global log from the Downloads menu, or a single download's log from its details sheet. You can filter to warnings and errors, share the log, or clear it. When the setting is off, nothing is logged, so there is no extra performance or storage cost.

---

### Total Speed Limit

A new **Total Speed Limit** setting (Download Settings › Speed Limit) caps the combined speed of all downloads, on top of each download's own speed limit.

---

## Improvements

### Faster Downloads

- Smarter multi-connection downloads. When a connection finishes early, it now takes over half of the largest remaining part instead of sitting idle, so one slow part no longer holds up the end of a download.
- Truly parallel connections. Multi-connection downloads now open real separate connections instead of sharing a single one on servers that support HTTP/2.
- Lower memory use for stream downloads. Segments are written straight to storage instead of being loaded into memory first, which helps a lot on low-end devices.
- Faster writes with larger buffers.
- Smoother, lighter progress updates, even with a large download history.
- A per-website connection limit to reduce rate limiting when several downloads come from the same site.

### More Reliable Downloads

- A single failing part no longer fails the whole download. Failed parts are retried with gradually longer waits, and a download only gives up after a long period with no progress.
- Safer resuming. Clint now checks that the file on the server hasn't changed before resuming. If it has, the download restarts cleanly instead of producing a corrupted file.
- Size verification. Every finished download is checked against its expected size. If a server cuts the connection early, the download retries instead of being marked complete.
- Downloads continue after the app is closed or killed. Interrupted downloads are queued again and resume automatically instead of being marked as failed.
- No more limit on the number of parts that can be resumed.
- Free space check before starting. If a file won't fit on your device, you'll get a clear message right away instead of a failure partway through.
- Better support for long downloads on Android 14 and newer, using the system's dedicated method for user-started data transfers when possible.

---

## Bug Fixes

- Fixed downloads that were decrypting, merging, or converting not appearing in the Downloading tab.
- Fixed a case where a multi-connection download that switched to a single connection after rate limiting could resume from the wrong position and corrupt the file.
- Fixed downloads that a server cut off early being marked as complete with a truncated file.
- Removed Trim Referer. It caused broken sites.
- Fixed Dimensions Detector not working on DOM players.

- Fixed system navigation covering the pages.

(Thanks to @deniganda for reporting this [#87](https://github.com/jhaiian/ClintBrowser/issues/87)

---

# v1.2.1

## What's New

### Custom Theme

Added a custom theme editor that allows users to individually customize all colors used throughout the app. Include a real-time preview that updates instantly as colors are changed, so users can see the results before applying the theme. Allow users to save, rename, edit, apply, and reuse their custom themes.

---

### Media Capture

Added support for combining muted video streams with separate audio tracks in Media Capture, allowing users to merge them into a single playable video with audio.

If the video has no audio or playback is glitchy, try switching to the software codec. I've received a lot of reports about these issues, and in most cases, I've had to tell users to switch to the software codec because their device's hardware may not properly support the specific codec.

Thank you to @reviewlord for suggesting this [#71](https://github.com/jhaiian/ClintBrowser/issues/71)

---

### Advanced Download Manager

- Handling a foreground timeout properly.
- The Properties dialog will now display the current downloaded segment / total download segments.
- Also the segment average size.
- Made muxing have a real progress percentage tracker instead of being indeterminate.

---

## Privacy And Security

### Tracking protection

- **Strip tracking parameters** (on): Removes trackers like `utm_` and `fbclid` from links before they load. On or off.
- **Send Global Privacy Control** (on): Asks websites not to sell or share your data. Websites may choose to ignore it. On or off.
- **Trim referrer** (on): Shares only the site address, not the full page link, when you follow a link. On or off.
- **WebRTC leak protection** (on in Gecko, off in Browser): Stops websites from finding your real IP address through video call features. Browser adds "Some calls may not connect". On or off.

### Data and device protection

- **App lock** (off): Require your fingerprint, face, or screen lock to open the app. When on, a **Lock after** row appears with these options:
  - Immediately
  - 1 minute (default)
  - 5 minutes
  - 15 minutes
- **Block screenshots** (off): Prevents screenshots and screen recording, and hides the app preview in recent apps. On or off.
- **Incognito keyboard** (on): Asks your keyboard not to learn what you type in Incognito Mode. On or off.
- **Auto-clear clipboard** (off): Opens a picker with these options:
  - Off
  - After 30 seconds
  - After 1 minute
  - After 5 minutes
- **Clear data on exit** (off): Deletes the selected data when you close the app. When on, a **Data to clear** row opens a checklist, with all three ticked by default:
  - Browsing history
  - Cookies and site data
  - Cache

(Thanks to @super585 for suggesting this [#81](https://github.com/jhaiian/ClintBrowser/issues/81))

---

## Other Changes

- Added ability to hide quick actions on the homepage.

- Added ability to add a custom URL for the homepage.

- Improved nested scroll.
- Increased all bottom sheet sizes to max 80%. I can't set this to 100 percent because there's a glitch when you scroll too fast, it will glitch.
- Updated Privacy Policy.

---

## Bug Fixes

- Fixed Android 10 storage permission.
- Fixed notification bug. (Thanks to @Woallin [#9](https://github.com/jhaiian/ClintGecko/issues/9))

---

> There are a lot of requests right now, but I'll get to them eventually. I've just prioritized the donor's request for now because their support helps me personally and supports the project as well. Don't worry, guys! Your issues will be addressed and fixed soon.

---

# v1.2.0-r2

---

## Announcement

[**Clint Gecko**](https://github.com/jhaiian/ClintGecko) is now available! Clint Gecko is a Firefox version of Clint Browser. It's meant to have extension support and background playback, and ADM and Media Capture are also there. Like every Clint experience is there, and more things will be added there, the features that wouldn't be possible with WebView limitations.

Don't worry. Clint Browser (this application) will still get updates, it's just not as frequent as before because I'm managing two things now. Like every feature Clint Gecko gets that can be implemented on WebView, I will be adding it here. Don't worry, I will not abandon this.

---

## What's New

> There's nothing much new here because I spent my time migrating Clint Browser to Clint Gecko to create a separate app.

### New Icon

Since Clint has two variants now, I want to make changes on the icon so the two will look different. Clint Browser now will have a lightning symbol, symbolizing it's lite compared to the Gecko version.

Also, the name of the application launcher was changed from **Clint** to **Clint Browser**.

---

## Bug Fixes

- Fixed normal downloads still continuing. Now every request will get canceled immediately after you delete them.
- Fixed on lower Android versions the system navigation covering the bottom address bar. (Thanks to @HatoGreyrat for reporting this bug #73)

---

# v1.2.0

---

## Announcement

Before I discuss the changelog, I have an announcement. This is important for the future of Clint Browser. I'm planning to switch Clint to use GeckoView.

For more details and to vote on the poll:

[ClintBrowser Discussion #67](https://github.com/jhaiian/ClintBrowser/discussions/67)

---

## What's New

### Profiles

Now you can stay signed in to **multiple accounts on the same website at the same time**. Each profile keeps its own cookies and site data, so they never mix with each other.

- **Default** — Your existing logins and site data. This is always there and can't be deleted.
- **Create your own profiles** — Give each one a name and pick a color from 8 colors. The next color is picked for you automatically.
- **Edit** — Rename a profile or change its color anytime.
- **Clear data** — Signs you out of every website in that profile and removes its cookies and site data, but keeps the profile.
- **Delete** — Permanently deletes the profile and all of its logins, cookies and site data.
  - If a tab is still using that profile, it will tell you to close those tabs first. If you're sure you already closed them, restart the app and try again.

**Where to find it**

- **Browser Settings → Profiles**
- Add **New tab in profile…** to your browser menu through Menu customization. Long-press it to jump straight to Profiles.
- It's also in the **Tab Menu** three-dot menu.
- Pick a profile in the picker dialog when you open a new tab, or tap **Manage** to open Profiles. If you don't have any profile yet, it takes you to Profiles to create one.

**How it behaves**

- Links and popups you open from a tab stay in the **same profile** as that tab.
- **Incognito never uses profiles.**
- Tabs in the Tab Grid show a small badge with the profile color and name.
- Your tabs remember their profile after you close and reopen the app.
- Downloads, saving images, and media/stream capture now use the cookies of the profile you're in. That means downloads from sites you're logged in to still work.
- **Backup & Restore** now includes your profiles and each profile's cookies.

> *Profiles need a newer version of Android System WebView. If your WebView is too old, Clint will show an "Update WebView" message and the menu item will be hidden. Update it in Google Play or wherever you get WebView from.*

(Thanks to u/Interesting-Stick641 on Reddit for suggesting this)

---

### Media Capture

- Subtitles from HLS streams are now detected, previewed, and downloaded. Clint reads the playlist, fetches the subtitle segments, and merges them into one subtitle file.
- Subtitle preview now shows the cue count and duration for HLS subtitle playlists too.
- **Convert TS to MP4 or AAC** — audio-only streams can now be converted to a standard AAC file instead of being left as raw TS.
- Added a minimum size for a normal video to be shown.

(Thanks to @reviewlord for reporting this #71)

---

### Shortcut Manager

A new page to view and manage every shortcut you've added to your home screen. It replaces the old global **Frameless** toggle in Browser Settings.

**Where to find it**

- **Browser Settings → Shortcut Manager**
- Long-press **Create a Shortcut** in the browser menu.

**What you can do**

- See all your shortcuts with their icon, name and when they were created.
- **Search** your shortcuts.
- **Sort** by Title or Date Created, ascending or descending.
- **Select multiple** shortcuts and delete them at once.
- Use the three-dot menu on each shortcut for **Settings**, **Create a Shortcut** and **Delete**.
  - **Create a Shortcut** puts it on your home screen again. If it's already there, it tells you instead of adding a duplicate.
  - **Delete** removes the shortcut and it stops working. You still need to remove the icon from your home screen yourself, because Android doesn't let apps do that. If you tap it later, it will say that the shortcut was deleted.

**Shortcut Settings**

- Change the **icon**, **name** and **URL**. The URL gets checked, and an invalid one shows a red outline.
- **Frameless** is now **per shortcut**. Before, it was one setting for all of them. If you had it turned off, all your existing shortcuts are moved over as off, so nothing changes for you.
- **Profile** — Open this shortcut with the cookies and logins of a profile. This shows up when you have profiles.
- Leave with unsaved changes and it asks if you want to **Save** or **Discard**.
- If you change the URL of a shortcut that's currently open, it loads the new URL right away.

The **Create a Shortcut** dialog also has the **Frameless** switch and a **Profile** picker now, so you can set it up right when you create it.

---

### Settings Search

- Added a **search bar in Settings**. It searches across **all settings in every page**, including the smaller ones.
- Tap a result and it opens the right page, scrolls to that setting, and briefly highlights it so you can see which one it is.
- If nothing matches, it says *No settings found*.

---

### Data Saver

I'm going even further, guys. Two more options:

- **Block Scripts** — Stops pages from downloading JavaScript files. This covers normal scripts, web workers, and common analytics/ads scripts like gtag, Tag Manager and AdSense. On top of that, Clint also stops pages from adding new scripts while they load.
- **Block CSS** — Stops pages from downloading stylesheets. Pages will look plain and unstyled.

Both only work while Data Saver is on, like the other options.

(Thank you to @super585 for suggesting this #41)

> *Be careful with these two. Many modern websites are almost fully JavaScript, so blocking scripts can make a page blank, buttons not work, or stuff not load. I added it because some of you asked for the most extreme Data Saver possible, but you can always turn it off or use the per-site Data Saver exception for sites that break.*

---

### Look and Feel

- Added a **Home button** next to the address bar that takes you to your homepage. You can turn it off in Look and Feel.

(Thank you to u/ManFromUrth on Reddit for suggesting the Home button)

- Added **Popup alert style**. You can now choose how Clint asks before a page opens a new window:
  - **Dialog** — Shows a prompt with the destination URL and Yes and No buttons. This is the default and works like before.
  - **Snackbar** — Shows a compact bar at the bottom with the destination URL and a single **Open** button. It's less in your way, and you can just ignore it if you don't want the new window.

(Thank you to @HatoGreyrat for suggesting this #70)

---

### Backup & Restore

- Added a new **Shortcuts** category. It backs up your home screen shortcuts, their icons, and their saved tabs, so you can restore them on a new device or after a reinstall.
- Added a new **Profiles** category. It backs up your profiles with their logins and cookies.

---

### Browser Menu

Some menu items now do something extra when you **long-press** them:

- **Create a Shortcut** → opens Shortcut Manager.
- **Quiver Guard** (site toggle) → opens Quiver Guard site settings.
- **Desktop Mode** → opens Desktop Mode settings.
- **Data Saver** (site toggle) → opens Data Saver site settings.

---

### Search Suggestions

- Added **Off** in the online search suggestions options. No suggestions from the web at all. The address bar only suggests from your history and bookmarks.

---

### Download Settings

- The **Compact** Download Dialog UI now also applies to the **manual download dialog** (when you add a download by URL), so it's tighter there too.

---

### Userscripts

- Userscripts now show the **icon from the script itself**, when the script has one. It supports full links, relative paths, and embedded images. If there's no icon, it falls back to the site's favicon like before.
- Favicons that are embedded in the page now load correctly.

---

## Removed Feature

**Removed the Tab Menu style option.** Tab Sheet is gone and **Tab Grid** is now the only tab menu. If you were still using Tab Sheet, you'll be switched to the grid automatically.

I'm removing the tab switcher because it's difficult to maintain, has frustrating glitches, and is falling behind.

I know Clint is supposed to be customizable, and I hate taking that away, but the Tab Grid gives me much more room for future tab features. Honestly, how am I supposed to implement things like drag and drop in a bottom sheet?

I hate removing features, but this has to be done for my own sake. I hope you guys understand.

---

## Other Changes

- Renamed the **F-Droid** build to **FOSS**. Releases now build **GitHub and FOSS APKs together**, and the FOSS ones are named `ClintBrowser-foss-<version>-<arch>.apk`.
- Removed the dependency info block from the APK and bundle.
- I was actually planning to release Clint to IzzyOnDroid, but due to the announcement, it will get delayed.
- The FOSS version will include no in-app update and no manage external access.
- Closing a tab now fully releases its WebView, and popup helpers get cleaned up properly. (This is needed so profiles can be deleted without being stuck as "in use".)

---

## Bug Fixes

- Fixed animated images in the image menu causing a crash on Android 8 and 8.1. #68
- Fixed in-app video preview player not keeping the screen awake during playback. #69

(Thank you so much @HatoGreyrat for reporting both of these issues)

---

### Legal

- Updated Privacy Policy.

---

# v1.1.9

---

## What's New

### Heavily Improved Data Saver

Expanded with all of these options:

- **Only on Metered Networks** — Data Saver only turns on for mobile data and for Wi-Fi networks set as metered.
- **Disable Images** — All images will not load.
- **Block Video** — Videos will not load or play. Protected videos and some websites may still play.
- **Disable Autoplay** — Videos and media will not play automatically. May not work on all websites. This would not work on the native player of that site like YouTube or Reddit; it will only work on standard video like embedded video sites.
- **Block Media Preloading** — Videos and audio only download once you press play. Same thing here.
- **Block Web Fonts** — Pages use system fonts instead of downloading their own. Icon fonts still load.
- **Block Third-Party Frames** — Skips embedded content from other websites, like ads and widgets. Captcha and sign-in frames still load.
- **Reuse Saved Pages** — Revisited pages load from storage first to save data. Pull to refresh for the latest version.
- **Request Lighter Pages** — Tells websites to send lighter pages and images when they support it. Basically, the app will send a recognizable Data Saver header, which is basically telling the website, "We have Data Saver on." It's up to the website if they're gonna do something about it.
- **Disable Online Search Suggestions** — The address bar only suggests from your history and bookmarks instead of asking the search engine as you type.
- **Disable Favicons** — Site icons are not downloaded. Ones already saved still show.

(Thank you to @super585 for suggesting this #41)

> *Tbh guys, I just ran out of ideas. It's just so hard to implement everything with WebView limitations. But if you turn on everything, especially Disable Images and Block Video, you should get a good result — or even block video. One thing that's gonna help you save much data without limiting content is Quiver Guard to block ads and trackers from loading.*

---

### Privacy & Security

- Added **Send Do Not Track request**. Asks websites not to track you. Websites may choose to ignore it. It's the same scenario as the Data Saver header — the app will send a Do Not Track header to the website, and it's up to the website if they care about that.
- Added the ability to turn off **Autofill** in Browser Settings.
- Added **Passkeys support** in the web. It's not guaranteed to work, especially on Google Password Manager, because they have an allow list of browsers that are allowed to run passkeys, so I'm sorry guys, but it might work with third-party providers.

(Thank you to @Rohit-Bhadra for suggesting this #66)

---

### Clint Homepage

- Added **Center Content** — Vertically center the Clint homepage content on the screen.

(Thank you to @reviewlord for suggesting this #64)

---

### Tabs

- Added **Delete Inactive Tabs** with 4 options:
  - Never
  - 1 day
  - 1 week
  - 1 month

---

### Download Settings

- Added **Quick Download** — Skip the download dialog and start downloading right away using your global download settings.
- Added **Quick Download Images** — Skip the download dialog when saving an image from the image menu.
- Added an option to change the **Download Dialog UI**:
  - **Standard** — Roomy layout with section headings and descriptions (this is the current one).
  - **Compact** — Tighter layout with smaller controls and less scrolling.

(Thank you to @iHarryPotter178 for suggesting this #57)

---

## Bug Fixes

- Fixed the Swipe Refresh Layout not following the theme.
- Fixed the download Snackbar appearing even though the download had not started yet.
- Fixed the download Snackbar not showing the final filename correctly.

---

### Donation

Thank you for our first donation!

- **Babygirlcripwalker** — Subscribing as a Pym Arrow member, $1 per month.

---

> *As you can see, I did a lot of work, but there's a consequence to this. I missed my two assessments because I fell asleep while waiting for this app to compile, because jeez, this takes a long time. And yeah, I was supposed to make the assessment, but when I woke up it was already too late, the classroom was closed, and it was past the due date. I just lost 75 points of assessment for this update. And I still have a reporting presentation, so I might make that, and yeah, there might be no update for Clint for a few days.*

---

# v1.1.8

---

## What's New

### Clint Homepage

Now you can select which homepage you will use:

- **Clint Homepage (default)**
- **Search Engine Homepage**

Clint Homepage has 3 designs:

- **Plain Color** — A solid background with no gradient effects.
- **Gradient** — A soft color fade across the top of the page.
- **Custom Image** — Use your own photo, softened so everything stays easy to read.

From the homepage, you can also see your bookmarks and recently visited pages. You can hide them if you want to.

(Thank you to @reviewlord for suggesting this #45)

---

### Tab Grid Thumbnail

- Improved thumbnail quality and performance.

---

### App Icon

- Now supports Android 13 dynamic app icon. (Thanks to @anonymous-shanks for suggesting this #56)

---

## Other Changes

- Reordered Browser Settings.
- Updated main Settings description.

---

## Bug Fixes

- Fixed Site Settings add dialog not running in original normalizer.

---

## Dependency Updates

- Bump `gradle-wrapper` from 9.7.1 to 9.8.0 by @dependabot[bot] in #63
- Bump `androidx.work:work-runtime-ktx` from 2.11.2 to 2.12.0 by @dependabot[bot] in #62
- Bump `androidx.core:core-ktx` from 1.19.0 to 1.19.1 by @dependabot[bot] in #61

---

> *Sorry this is such a small update. I've been busy at college, guys. I have 4 assessments not finished and two of them are due tomorrow, and reporting that I will make. Yeah.*

---

# v1.1.7

---

## What's New

### Reworked Setup

I reworked the setup because it took too much scrolling when selecting a theme. So yeah, I reworked it.

---

### Custom Browser Prompts

Just like I promised, we will replace those ugly default UIs with custom themes. So now I added a bunch of them. It starts from:

- **Custom Date & Time Pickers**

  This covers:
  - `<input type="date">`
  - `<input type="time">`
  - `<input type="datetime-local">`
  - `<input type="month">`
  - `<input type="week">`

- **Custom Color Picker**

  `<input type="color">`

- **Custom JavaScript Dialogs**

  `alert()`, `confirm()`, `prompt()`, `beforeunload`

- **Custom Login Dialogs**

- **Custom Security Warnings**

---

### Open in App

I added **Open in App** in Site Settings with 3 modes:

- **Always ask** — Ask before opening a link in another app.
- **Always stay** — Keep links in the browser without asking.
- **Always open** — Open links in their app without asking.

Because of that, I added a **Don't ask again** option in the Open in App dialog.

It works like the other site settings. If you check that, it will remember that site, and whatever you click, it will remember it. Yeah.

(Thanks to @reviewlord for suggesting this #59)

---

### Menu

- Renamed **Incognito** to **New Incognito Tab**. (Thanks to @reviewlord for suggesting this #55)

---

### Contact Email

- Updated contact email to **jhaiian@proton.me**. As a result, the Terms of Service and Privacy Policy have been updated.

---

# v1.1.6

> This changelog compiles everything from 1.1.6 beta plus.

---

## What's New

### Media Capture

You can now download media directly from webpages using Clint's new Media Capture feature.

It works with normal video and audio files and also supports streaming media such as HLS/M3U8 streams. When Clint detects downloadable media on a webpage, you can easily download it, convert it to MP4, preview video, image, subtitles, and all of that.

You guys already know how this works, so I'm not going to explain it further.

(Thanks to @reviewlord for suggesting #43)

---

### Download Categories

Added download categories. This basically puts your downloads into subfolders to categorize them.

**Videos**

MP4, MKV, WebM, AVI, MOV, WMV, FLV, M4V, 3GP, TS, M2TS, MTS, MPEG, MPG, OGV, VOB, RMVB, F4V, ASF, M2V, MXF, OGM, DIVX, XVID

**Images**

JPG / JPEG, PNG, GIF, WebP, BMP, HEIC / HEIF, SVG, TIFF / TIF, ICO, AVIF, RAW, CR2, NEF, ORF, ARW, DNG, JFIF, JP2, TGA

**Audio**

MP3, M4A, AAC, WAV, FLAC, OGG, WMA, OPUS, MID / MIDI, AMR, AIFF / AIF, ALAC, APE, MKA, CAF, DSF, DFF, RA, RM, SPX, VOC

**Documents**

PDF, DOC / DOCX, XLS / XLSX, PPT / PPTX, TXT, RTF, ODT, ODS, ODP, CSV, EPUB, MOBI, MD, JSON, XML, TSV, NUMBERS, KEY, PAGES, AZW / AZW3 / AZW4, FB2, DJVU, CBZ, CBR, LOG

**Archives**

ZIP, RAR, 7Z, TAR, GZ, BZ2, XZ, ISO, LZ4, ZST, BR, CAB, TGZ, TBZ2, TXZ, Z, LZMA, LZH, ARJ, ACE, SIT, CPIO, XAR

**Apps**

APK, APKS, XAPK, APKM, APKZ, AAB, EXE, MSI, MSIX, DMG, PKG, DEB, RPM, APPIMAGE, JAR, BAT, COM, RUN

**Others**

Anything that doesn't match the categories above.

---

### New: Keep Screen On

Added a new setting in **Download Settings**:

**Keep Screen On**

Keep the screen on while you're on the Downloads page until all pending downloads are finished.

This can be useful if your OS tends to kill downloads while you're sleeping.

---

### New: Expanded File Type Icons

Downloads now have more specific file type icons.

The file type system has been expanded from 6 icon categories covering around 140 extensions to 19 categories. New dedicated icons have been added for PDFs, spreadsheets, presentations, ebooks, subtitles, source code, fonts, design files, databases, installers and executables, certificates, calendars and contacts, torrents, and more.

---

### Downloads

- Added a rename function for completed downloads.
- Refactored some of its code.
- The Properties dialog in Downloads will now update in real time, even while the dialog is open. You guys don't need to reopen it every time anymore.
- Added more statuses in stream download.
- When a download gets stuck, the app will now try to fix itself by pausing and resuming it.

---

### Website Blocker

- Removed the **Ads** option. It was misleading, it looked like a way to block ads on a website. Remember, guys, the Website Blocker blocks the entire website from loading.

If you guys are looking for an adblocker, it's **Quiver Guard**.

---

### Quiver Guard

- Removed the experimental dialog.

---

### Site Permission / Site Settings

- Added clipboard web permission. It's going to behave like the other existing web permissions.

---

### Browser

- Added a new setting under **Browser Settings**: **Custom Select Menus**. Use Clint's custom picker for `<select>` dropdowns instead of the WebView default. This feature has actually been in Clint for a while, but there was previously no way to turn it off. You can now disable it from Browser Settings. More options for overriding the ugly default WebView UI will be added in the future.
- The popup dialog will no longer trigger while in full screen viewing.

---

### Tab Grid

- Tab Grid is now the default instead of the tab sheet. I swear, guys, I did this before I released, but I made some coding mistakes and didn't realize until I cleared Clint's data to test everything again.
- Tab Grid will now open at the current tab position instead of opening at the top.

It's bad because, for new users, I don't update the Tab Sheet anymore. I might update it in the future, but I don't know, there's just a lot to do right now.

---

### Theme

- Added system themes. (Thanks to @ran-some for suggesting this #48)
- Set theme default value to System.

---

### Translation

- Added Russian translation. (Thank you so much to @mirr1184-ctrl #52)
- Added Spanish translation. (Thank you so much to my friend @snashyturner and his sister for adding this #58)
- Made the language selector hard coded.
- Added the language selector in setup.
- Improved Filipino translation.

---

### Branding

- Changed some branding strings.

---

### Android Manifest

- Declared large heap support.

---

### Legal

- Updated Terms of Service and Privacy Policy regarding Media Capture and clipboard web permission.

---

## Bug Fixes

- Fixed `SelectPickerDialog.kt` breaking on some websites. The title and description have now been removed from the picker to prevent this issue from happening again.
- Fixed the bug where, if you reopen the app, video/audio is playing in the background from another tab.
- Fixed the bug where the WebView shifted when the site progress bar appeared. I don't know, this bug keeps coming back, maybe I touched it again, I don't remember, but it's fixed again.
- Fixed download complete notification not persisting.
- Fixed a race condition where concurrent calls to the download dequeue logic could launch two workers on the same download simultaneously, potentially corrupting the file.
- Fixed the speed limiter holding its lock while sleeping, which was causing parallel download parts to become serialized whenever a speed limit was set. Parallel downloads now actually run in parallel while still respecting the speed limit.
- Sanitized destination filenames to prevent path traversal through Content-Disposition headers. Also fixed a race condition where two downloads could claim the same filename at the same time.
- Fixed custom scheduled downloads permanently bypassing the daily download window after their first run. They now bypass the window only for the specific scheduled start.
- Fixed downloads with "Unmetered only" enabled never automatically resuming after being paused due to switching to a metered network. They now resume automatically when the network becomes unmetered again.
- Wrapped progress checkpoint writes so a temporary database error no longer causes the entire download to fail.
- Cleaned up a small memory leak where `removedIds` was never shrinking. Delete cleanup now also waits for the download job to fully stop before modifying the file or database.
- Converted unused `var` fields in `DownloadItem` to `val` after verifying that there were no direct mutations anywhere in the project.
- Fixed InstaPay link in the donation page.

---

## Dependency Updates

### Quiver Guard

- Bumped adblock-rust version from 0.13.2 to 0.13.3.
- Regenerated `src/bundled_resources.rs` from the uBlock Origin 1.75.0 checkout via `tools/generate_resources.py`.

Result: 47 redirect resources, 151 scriptlets (up from 46/148).

Added: `google-ima-dai.js`, `json-edit.fn`, `modify-xhr-response.fn`, `mpegdash-prune.js`, `proxy-tostring.fn`

Removed: `remove-cache-storage-item.fn` (dropped upstream)

So you guys need to recompile Quiver Guard in order to make it run again.

### Other

- Bump `androidx.compose:compose-bom` from 2026.08.00 to 2026.09.00 by @dependabot[bot] in #51
- Bump `org.bouncycastle:bcprov-jdk18on` from 1.85.2 to 1.86 by @dependabot[bot] in #50
- Bump `org.jetbrains.kotlin.plugin.compose` from 2.4.10 to 2.4.20 by @dependabot[bot] in #49
- Bump `com.android.application` from 9.4.0 to 9.4.1 in #8

---

# v1.1.6-beta-6

*The last beta for 1.1.6???*

## Media Capture

- Added **Convert TS to MP4**. (H.264 and AAC audio supported only, which covers the majority of pirated sites.)
- Added a **Preview** button for subtitles.
- The video, audio, and subtitle titles are now tinted with the accent color, and the mute icon uses the error color.
- Videos with sound will now be favored over videos with no sound in terms of best tags and quality sort.

## Changes

### Download Manager

- The Properties dialog in Downloads will now update in real time, even while the dialog is open. You guys don't need to reopen it every time anymore.

### Website Blocker

- Removed the **Ads** option. It was misleading, it looked like a way to block ads on a website. Remember, guys, the Website Blocker blocks the entire website from loading.

If you guys are looking for an adblocker, it's **Quiver Guard**.

### Browser

- The popup dialog will no longer trigger while in full screen viewing.

### Tab Grid

- Tab Grid is now the default instead of the tab sheet. I swear, guys, I did this before I released, but I made some coding mistakes and didn't realize until I cleared Clint's data to test everything again.

It's bad because, for new users, I don't update the Tab Sheet anymore. I might update it in the future, but I don't know, there's just a lot to do right now.

### Branding

- Changed some branding strings.

### Android Manifest

- Declared large heap support.

## Bug Fixes

- Fixed the bug where, if you reopen the app, video/audio is playing in the background from another tab.
- Fixed the bug where the WebView shifted when the site progress bar appeared. I don't know, this bug keeps coming back, maybe I touched it again, I don't remember, but it's fixed again.

## Dependency Updates

### Quiver Guard

- Bumped adblock-rust version from 0.13.2 to 0.13.3.
- Regenerated `src/bundled_resources.rs` from the uBlock Origin 1.75.0 checkout via `tools/generate_resources.py`.

Result: 47 redirect resources, 151 scriptlets (up from 46/148).

Added: `google-ima-dai.js`, `json-edit.fn`, `modify-xhr-response.fn`, `mpegdash-prune.js`, `proxy-tostring.fn`

Removed: `remove-cache-storage-item.fn` (dropped upstream)

So you guys need to recompile Quiver Guard in order to make it run again.

---

# v1.1.6-beta-5

---

## What's New

### Download Status

- Added more statuses in stream download.

---

### Download Categories

Added download categories. This basically puts your downloads into subfolders to categorize them.

**Videos**

MP4, MKV, WebM, AVI, MOV, WMV, FLV, M4V, 3GP, TS, M2TS, MTS, MPEG, MPG, OGV, VOB, RMVB, F4V, ASF, M2V, MXF, OGM, DIVX, XVID

**Images**

JPG / JPEG, PNG, GIF, WebP, BMP, HEIC / HEIF, SVG, TIFF / TIF, ICO, AVIF, RAW, CR2, NEF, ORF, ARW, DNG, JFIF, JP2, TGA

**Audio**

MP3, M4A, AAC, WAV, FLAC, OGG, WMA, OPUS, MID / MIDI, AMR, AIFF / AIF, ALAC, APE, MKA, CAF, DSF, DFF, RA, RM, SPX, VOC

**Documents**

PDF, DOC / DOCX, XLS / XLSX, PPT / PPTX, TXT, RTF, ODT, ODS, ODP, CSV, EPUB, MOBI, MD, JSON, XML, TSV, NUMBERS, KEY, PAGES, AZW / AZW3 / AZW4, FB2, DJVU, CBZ, CBR, LOG

**Archives**

ZIP, RAR, 7Z, TAR, GZ, BZ2, XZ, ISO, LZ4, ZST, BR, CAB, TGZ, TBZ2, TXZ, Z, LZMA, LZH, ARJ, ACE, SIT, CPIO, XAR

**Apps**

APK, APKS, XAPK, APKM, APKZ, AAB, EXE, MSI, MSIX, DMG, PKG, DEB, RPM, APPIMAGE, JAR, BAT, COM, RUN

**Others**

Anything that doesn't match the categories above.

---

### Tab Grid

- Tab Grid will now open at the current tab position instead of opening at the top.

---

### Quiver Guard

- Removed experimental dialog.

---

### Site Permission / Site Settings

- Added clipboard web permission. It's going to behave like the other existing web permissions.

---

### Theme

- Set theme default value to System.

---

## Bug Fixes

- Fixed download complete notification not persisting.

---

# v1.1.6-beta-4

---

## What's New

### Media Capture

- Subtitles and audio now have metadata display just like the video ones.
- Added sorting options in Media Capture: Resolution, Size, Newest, Oldest.

---

## Dependency Updates

- Bump `com.android.application` from 9.4.0 to 9.4.1 in

---

# v1.1.6-beta-3

---

## What's New

### Media Capture

- Streams with no resolution in their playlist now get one by checking the video itself.
- Duplicate rows for the same stream are now merged into one.
- The tiny random-named video chunks are now hidden.
- Playlists with hidden names are now found.
- Normal videos like MP4 display their metadata.
- Fixed 403 server error.
- The Media Capture dialog now has smart loading. It will no longer show unpatched video unless it's been 12 seconds after a failed attempt to fetch it. This is just for debugging purposes, but now when you see something in Media Capture, it's ready to download — no waiting.
- Fixed temp files not getting deleted. Now if you install this update, it should free up your storage. I'm sorry about that again.

---

## Other Changes

- Improved Filipino translation.

---

> *To anybody requesting a feature outside of the downloader: next version, because right now I'm focusing on the downloader itself.*

---

# v1.1.6-beta-2

---

## What's New

### Media Capture

Fixed the following bugs:

- Way off estimated size. It doesn't mean it's accurate now — it's still an estimate, guys. (Thank you to @iHarryPotter178 for reporting this #54)
- Fixed downloads going way beyond 100%. This was probably the worst bug I encountered in Clint. It's honestly pretty hilarious. I'm really sorry to y'all. The issue happened when a segment didn't match what the manifest expected. For example, the manifest might say a segment is supposed to be 1,500 bytes, but Clint only downloads 150 bytes. Basically, Clint would go, "Huh, it doesn't match again. Let me download it again and check it again," and keep doing that over and over. It was pretty silly. Clint will now check the segment's actual Content-Length instead of relying only on the manifest. This check is required to make sure Clint doesn't remux a corrupted video. However, if the manifest reports incorrect information, it could trigger this bug. Hopefully, this is fixed now.
- Fixed not being able to update the download link.
- Fixed no duplicate handling.
- Fixed some missing stats on stream downloads.

This thing is still in beta, so don't expect it to be perfect. and report any issue you had encounter.
# v1.1.6-beta-3

---

## What's New

### Media Capture

- Streams with no resolution in their playlist now get one by checking the video itself.
- Duplicate rows for the same stream are now merged into one.
- The tiny random-named video chunks are now hidden.
- Playlists with hidden names are now found.
- Normal videos like MP4 will no longer display their metadata.
- Fixed 403 server error.
- The Media Capture dialog now has smart loading. It will no longer show unpatched video unless it's been 12 seconds after a failed attempt to fetch it. This is just for debugging purposes, but now when you see something in Media Capture, it's ready to download — no waiting.
- Fixed temp files not getting deleted. Now if you install this update, it should free up your storage. I'm sorry about that again.

---

## Other Changes

- Improved Filipino translation.

---

> *To anybody requesting a feature outside of the downloader: next version, because right now I'm focusing on the downloader itself.*
---

## Download Changes

- Added a rename function for completed downloads.
- Refactored some of its code.

---

## Other Changes

- Added system themes. (Thanks to @ran-some for suggesting this #48)
- Made the language selector hard coded.
- Added the language selector in setup.

---

# v1.1.6-beta-1

---

## What's New

### Media Capture (Beta)

You can now download media directly from webpages using Clint's new Media Capture feature.

It works with normal video and audio files and also supports streaming media such as HLS/M3U8 streams. When Clint detects downloadable media on a webpage, you can easily download it.

You guys already know how this works, so I'm not going to explain it further.

But yeah, this is the entire reason after so many months I finally released a beta release again, because yeah, I did some testing, but it's different if other people test it, so expect some bugs and shenanigans.

---

## Download Manager — Bug Fixes & Improvements

- Fixed a race condition where concurrent calls to the download dequeue logic could launch two workers on the same download simultaneously, potentially corrupting the file.
- Fixed the speed limiter holding its lock while sleeping, which was causing parallel download parts to become serialized whenever a speed limit was set. Parallel downloads now actually run in parallel while still respecting the speed limit.
- Sanitized destination filenames to prevent path traversal through Content-Disposition headers. Also fixed a race condition where two downloads could claim the same filename at the same time.
- Fixed custom scheduled downloads permanently bypassing the daily download window after their first run. They now bypass the window only for the specific scheduled start.
- Fixed downloads with "Unmetered only" enabled never automatically resuming after being paused due to switching to a metered network. They now resume automatically when the network becomes unmetered again.
- Wrapped progress checkpoint writes so a temporary database error no longer causes the entire download to fail.
- Cleaned up a small memory leak where `removedIds` was never shrinking. Delete cleanup now also waits for the download job to fully stop before modifying the file or database.
- Converted unused `var` fields in `DownloadItem` to `val` after verifying that there were no direct mutations anywhere in the project.

---

## New: Keep Screen On

Added a new setting in **Download Settings**:

**Keep Screen On**

Keep the screen on while you're on the Downloads page until all pending downloads are finished.

This can be useful if your OS tends to kill downloads while you're sleeping.

---

## New: Expanded File Type Icons

Downloads now have more specific file type icons.

The file type system has been expanded from 6 icon categories covering around 140 extensions to 19 categories. New dedicated icons have been added for PDFs, spreadsheets, presentations, ebooks, subtitles, source code, fonts, design files, databases, installers and executables, certificates, calendars and contacts, torrents, and more.

---

## Translation

- Added Russian translation. (Thank you so much to @mirr1184-ctrl #52)

---

## Changes Outside Downloads

### New Browser Setting: Custom Select Menus

Added a new setting under **Browser Settings**:

**Custom Select Menus**

Use Clint's custom picker for `<select>` dropdowns instead of the WebView default.

This feature has actually been in Clint for a while, but there was previously no way to turn it off. You can now disable it from Browser Settings.

More options for overriding the ugly default WebView UI will be added in the future.

---

## Bug Fixes

- Fixed `SelectPickerDialog.kt` breaking on some websites. The title and description have now been removed from the picker to prevent this issue from happening again.

---

## Dependency Updates

- Bump `androidx.compose:compose-bom` from 2026.08.00 to 2026.09.00 by @dependabot[bot] in #51
- Bump `org.bouncycastle:bcprov-jdk18on` from 1.85.2 to 1.86 by @dependabot[bot] in #50
- Bump `org.jetbrains.kotlin.plugin.compose` from 2.4.10 to 2.4.20 by @dependabot[bot] in #49

---

> *And yeah, I'm still working on improving Clint's download manager and making it better. So feel free to report any bugs you find, and we'll work on fixing them!*

---


# v1.1.5

---

## What's New

If you guys didn't know, **Clint** is an acronym. It's not just "Clint." It stands for **Customizable Layered Internet Navigation Tool**.

See that word *Customizable*? Yeah. The app only had 40+ possible theme combinations before. I actually forgot the exact number, but guys, that ain't enough.

So I decided to:

### Revamp the Theme System

Before, Clint only had 8 accent colors. Now Clint has this many accent colors:

**Dynamic:**
- 🔄 Material You

**Purple Family:**
- 🟣 Purple
- 🪻 Deep Purple
- 👑 Royal Purple
- 💎 Amethyst
- 🌸 Lavender
- 🍇 Plum
- 🟪 Violet

**Dark/Neutral Family:**
- ⚫ Monochrome
- 🖤 Charcoal
- 🌑 Slate
- 🩶 Graphite
- ⬛ Obsidian
- ⚫ Onyx
- 🔘 Titanium

**Blue Family:**
- 🔵 Indigo
- 🔷 Blue
- 🌌 Midnight
- 🩵 Cyan
- ☁️ Sky
- 🌊 Teal
- 💠 Azure

**Yellow Family:**
- 🟡 Yellow
- 🍋 Lemon
- 🪙 Gold
- 🟠 Amber
- 🏖️ Sand
- 📜 Sepia
- 🌕 Mustard

**Red Family:**
- 🔴 Red
- 🟥 Crimson
- 💎 Ruby
- 🩷 Pink
- 🪸 Coral
- ❤️ Scarlet
- 🍷 Burgundy

**Orange Family:**
- 🟠 Orange
- 🔥 Deep Orange
- 🍊 Tangerine
- 🍑 Apricot
- 🟤 Copper
- 🍑 Peach
- 🧱 Terracotta

**Green Family:**
- 🟢 Green
- 💚 Emerald
- 🌿 Mint
- 🌲 Forest
- 🍋‍🟩 Lime
- 🫒 Olive
- 🌱 Sage

Total = 1+7+7+7+7+7+7+7 = 50

---

### Surface Intensity / Color Intensity

I also expanded the Surface Intensity / Color Intensity options from 3 to 5.

- **No Tint (New):** Plain background with accent-colored buttons and icons only.
- **Soft Tint**
- **Strong Tint**
- **AMOLED** (formerly Pure Mode)
- **AMOLED No Tint:** True black surfaces with accent-colored buttons and icons only.

In exchange, I removed the Legacy theme. **RIP Legacy.**

BTW, those were the start of Clint.

But I also added Strong Tint to Material You, which previously was only available with Soft Tint and AMOLED.

Same thing with Monochrome. It now has a Strong Tint variant too.

---

### Removed Dark Mode Switches for Websites

I also removed the switches for Dark Mode on websites because Android WebView already automatically makes websites look light or dark depending on whether you select Light or Dark mode.

Those switches were mainly for the Legacy theme, so now they're basically useless.

---

## The Math

Now we're done discussing what's new.

Let's do the math, okay?

- **2** = Dark / Light
- **50** = Accent Colors
- **5** = Surface Intensity / Color Intensity

**2 × 50 × 5 = 500 possible theme combinations**

So yeah, Clint now has **500 possible theme combinations**.

---

> BTW guys, nobody asked for this. Not my friends, not even an issue request. I just felt like it had to be done.
>
> Clint is supposed to be *Customizable*, after all.
>
> And BTW, if you want me to add more colors, just let me know.

---

## Other Changes

- Added a dedicated activity for Donations. *(Guys, I'm broke, alright.)*

---

## Bug Fixes

- Fixed Automatic Space After Punctuation adding spaces to addresses in the Address Bar. (Thanks to @ncgjbr-ai for reporting this! #42)
- Fixed the default outline not following the selected theme.
- Fixed paused download count on download badge.

---

# v1.1.4-r3

---

## Bug Fixes

- Fixed visible visual artifacts on some GPUs. (Thanks to @ncgjbr-ai for reporting this in #39!)

---

## Other Changes

- Bump `com.android.application` from 9.3.2 to 9.4.0 by @dependabot[bot] in #40

---

# v1.1.4-r2

---

## Bug Fixes

- Fixed an issue where the status bar became transparent instead of having its own view when the status bar was enabled and the search bar was positioned at the bottom. (Thanks to @ncgjbr-ai for reporting this in #38!)
- Fixed the animation of the bottom search bar when opening the search overlay.

---

> *You can skip this version if you don't use this combination of settings. I just wanted to release a quick fix because I don't want anybody to experience these bugs, especially since the next major update might take longer.*

---

# v1.1.4

---

## What's New

### Userscripts

Added userscript support (Tampermonkey style). You can find it in **Settings → Browser Settings → Userscripts**.

You can add userscripts by:
- Uploading a script file
- Downloading via link from Greasy Fork (tap the "Get Script" button)
- Creating a new one directly in the app (it comes with a code editor — it's not great, but at least I built one)

It supports most scripts from my testing. Just let me know if a script isn't working as intended, whether there's something we can do about it, or if it's just another WebView limitation.

(Thanks to @brnwlshubh for suggesting this #8)

---

### Search Engine & Search Suggestions

- Added Ecosia as a search engine option.
- Added the ability to create a custom search engine.

Use `{query}` where the search term goes.

Example: `https://www.google.com/search?q={query}`

- Added the ability to create your own custom search suggestions API.

Use `{query}` where the search term goes.

Example: `https://duckduckgo.com/ac/?q={query}&type=list`

(Thanks to @ncgjbr-ai for suggesting this #35)

---

### Frameless Mode Shortcuts Rework

Frameless mode shortcuts have been reworked.

Now, shortcuts will no longer be visible in the tab menu. If you click on a shortcut, it will open. If you go back home and click Clint again, it will return to browsing, and vice versa.

The shortcut tab will also have session persistence. Instead of coming back every time you restart the app, you will resume your session.

(Thanks to @deniganda for suggesting this #32)

---

### Download Manager

Added the ability to switch your download manager between:

- Clint
- 1DM
- 1DM+
- 1DM Lite
- ADM

(Thanks to @iHarryPotter178 for suggesting this #31)

---

## Bug Fixes

- Fixed the WebView getting cut off at the top when the status bar is on. (Thanks to @deniganda and @ncgjbr-ai for reporting this #32 #34)
- Fixed search suggestions flickering every time the character changes. (Thanks to @snashyturner for reporting this #36)
- Fixed others that I forget.

---

## Extra Changes

- Updated Terms of Service.
- Updated Privacy Policy.

---

# v1.1.3

*Because Clint Barton is back in Avengers Secret Wars, the goat himself, here's the update for Clint Browser.*

---

## What's New

### Bookmarks Rework

The bookmark system has been completely reworked. It now supports folders and nested folders, allowing you to organize your bookmarks more efficiently.

- Added the ability to import and export bookmarks to HTML. (Thanks to @ncgjbr-ai for requesting this) #26

---

### Tab Switching

Added the ability to switch tabs by swiping on the search bar. (Thanks to @brnwlshubh for requesting this) #25

---

### Home Screen Shortcuts

- Added the ability to create home screen shortcuts. (Thanks to @reusting for reporting this) #27
- Added **Frameless** mode in Browser Settings.

Frameless mode hides the search bar and bottom bar when a shortcut is opened from the home screen.

---

### UI Improvements

- Reduced the popup menu max size to 90% of the screen so it doesn't get pushed toward the bottom of the screen.
- Moved the download option higher on `ImageLongPressSheet.kt`.
- The app now uses its own UI that matches the app theme when a website requests a selector, instead of the plain WebView built-in design. The app will now use a Compose selector.
- Added **Hide Navigation Bars** option in Look and Feel settings.

---

### Customizable Menu

Added the ability to reorder or hide all action buttons in the menu except Settings. You can find this in **Settings → Look and Feel → Customize Menu**.

---

## Bug Fixes

- Fixed an issue where, when paused and resumed, the website header would become stuck and broken. (Thanks to @deniganda for reporting this) #27
- Fixed the bug where you can't see what you're typing when "Hide Status Bar" is off in search overlay.
- Fixed a bug where tab images were getting cleared.

> *Maybe that's it. I forget, guys.*

---

## Dependency Updates

- Bump `com.android.application` from 9.3.1 to 9.3.2 by @dependabot[bot] in #29
- Bump `gradle-wrapper` from 9.7.0 to 9.7.1 by @dependabot[bot] in #28

---

> *Btw, I'm very sorry this is such a small update. Like I said, I'm a college student now, and yeah, the schedule is not looking good. Transportation fees as well, man. This college is killing me.*

---

# v1.1.2

---

## What's New

### Website Blocker

Added a high-performance website blocker that compiles domain blocklists into a compact 64-bit hash database. It blocks websites before they even load.

The engine is written in C++, so it's fast and uses very little RAM.

To find it, go to **Settings → Browser Settings → Website Blocker**.

The UI is very similar to Quiver Guard.

The goal is to allow users to block websites they don't want to access. You can block websites by category, including:

- Abuse
- Ads
- Crypto
- Drugs
- Fraud
- Gambling
- Malware
- Phishing
- Piracy
- Pornography
- Ransomware
- Redirects
- Scams
- Social
- Torrents
- Tracking

You can also manually add additional websites.

Unlike Quiver Guard, the Website Blocker blocks the entire website/page, rather than individual resources or sub-resources on a page.

---

### Quiver Guard

Quiver Guard has been moved to **Browser Settings**, alongside the new Website Blocker.

Changed the Quiver Guard icon to a security icon, while the Website Blocker uses the shield icon.

---

### Search Suggestions API

Added a new Search Suggestions API setting under **Browser Settings**.

You can now choose between:

- DuckDuckGo — Default
- Google

---

### Backup & Restore

- Improved Backup & Restore with a real progress bar instead of a spinner, allowing you to see the actual progress of the operation.
- Backup encryption and decryption now display real-time progress instead of showing generic messages such as "Creating backup" or "Reading backup."
- Improved backup decryption speed.
- Backup & Restore now includes Website Blocker data, including downloaded blocklists, compiled hosts, and other Website Blocker data.

---

## Other Changes

- Changed the download link update check from requiring an exact byte-for-byte file size match to allowing a 0.1% difference.

This helps prevent issues when a download link expires or its headers change, causing a small difference in the reported file size even though the downloaded file is still valid.

- Updated the Privacy Policy and Terms of Service.
- Updated the About page to include the new library information.
- Updated ATTRIBUTION.md.
- Added Keep Android Open to the About page.

---

## Bug Fixes

- Fixed an issue where the fast scroller indicator could trigger when simply scrolling instead of holding the indicator.
- Fixed visual glitch in quiver guard
- Fixed crush on setup activity

---

# v1.1.1

---

## What's New

### Backup & Restore

Backup & Restore has been added to Settings. You can now back up and restore your important browser data using a single backup file.

You can choose exactly what you want to include in your backup:

- Settings
- Tabs
- Downloads
- Quiver Guard
- Browser Cookies
- Bookmarks
- Search History
- Update Settings
- Other supported app data

You don't have to back up everything. A selection dialog lets you choose which categories you want to include.

### Secure Backup & Restore

Because backups can contain sensitive information, especially browser cookies, Clint requires device authentication whenever you perform a backup or restore.

Before starting a backup or restore, Clint will ask you to verify your identity using your device's available security method, such as:

- PIN
- Password
- Pattern
- Fingerprint
- Face authentication

This helps prevent someone else with access to your unlocked device from performing a backup or restoring potentially sensitive data.

### Encrypted Backups

You can also choose to encrypt your backup with a password.

When encryption is enabled, your password is not used directly as the encryption key. Instead, Clint derives a strong 256-bit encryption key using Argon2id, a password-hashing algorithm designed to make password-guessing attacks more expensive.

The encryption process works like this:

```

Your Password
↓
Argon2id
↓
256-bit Encryption Key
↓
AES-256-GCM
↓
Encrypted Backup File

```

AES-256-GCM is used to encrypt the actual backup data. It provides both encryption and authentication, meaning that unauthorized modifications to the backup can be detected.

Each encrypted backup also uses unique cryptographic values, such as a randomly generated salt and encryption nonce. The information required to derive the encryption key and decrypt the backup is stored as metadata in the backup file, but your password is never stored.

### Why Argon2id + AES-256-GCM?

The two algorithms have different jobs:

- **Argon2id** protects against password-guessing attacks by making each password attempt more computationally and memory intensive.
- **AES-256-GCM** encrypts the actual backup data and provides authentication to detect tampering.

This means that even if someone obtains your encrypted backup file, they still need your password to decrypt it.

However, encryption cannot make a weak password strong. Avoid passwords such as "password123" or other easily guessed passwords. A long, unique passphrase provides much better protection.

> **Important:** If you forget the password used to encrypt a backup, the encrypted data cannot be recovered by Clint. Keep your backup password somewhere safe.

### Portable Backup

All selected data is packaged into one backup file, making it easy to store, transfer, or restore later.

Encrypted backups remain protected even when the backup file is copied to another device or stored somewhere outside your phone.

**Your data stays yours. Your backup stays under your control.**

---

### Custom Download Location Check

Clint now checks whether the configured custom download location still exists and whether the app still has the required SAF permission to access it.

This helps prevent download failures when the selected folder has been deleted, moved, or when access to it has been revoked.

---

## Bug Fixes

- Fixed an issue where Download Settings was opened when pressing Back from Settings instead of returning directly to the Download page.
- Fixed the same issue in the Browser menu. Long-pressing Download or Data Saver now correctly returns to the Browser menu instead of opening their respective settings pages.
- Fixed the Skip button in the setup page appearing too dark. It now uses the same color as the other buttons.
- Fixed an issue where the download Snackbar appeared even when the download had not actually started. The Snackbar now only appears when the download successfully starts.

---

## Dependency Updates

- Bump `androidx.compose:compose-bom` from 2026.06.01 to 2026.08.00 by @dependabot[bot] in #24
- Bump `androidx.webkit:webkit` from 1.16.0 to 1.17.0 by @dependabot[bot] in #23
- Bump `androidx.appcompat:appcompat` from 1.7.1 to 1.8.0 by @dependabot[bot] in #22
- Bump `com.squareup.okhttp3:okhttp` from 5.4.0 to 5.5.0

---

# v1.1.0

---

## What's New

- **Added a new tab menu: Tab Grid.**  
  You can switch to it under **Settings → Look and Feel → Tab Menu → Tab Grid**.  
  Tab Grid will be the default when the app is opened for the first time. The old tab sheet is still available as an option in the same setting.
 
---

# v1.0.9

---

## What's New

- Added multi-selection, removal, search, and fast scroller to Manual Filter in Quiver Guard.
- Redesigned the Menu, LinkLongPressSheet, and ImageLongPressSheet.
- Added language support. You can help translate Clint Browser into your language by downloading the `strings.xml` file and editing the translations yourself.
- Added Filipino translation. Thanks to my friend **Reneil** for helping me out!
- Replaced download notification toasts with snackbars, including a View button.

---

## Bug Fixes

- Fixed an issue where entries couldn't be deleted from Manual Filter.
- Fixed scrolling issues in the LinkLongPressSheet and ImageLongPressSheet content previews on landscape mode, foldables, tablets, and other large-screen devices.
- Fixed the web progress bar remaining visible even when the page was no longer loading.
- Fixed search suggestions and visited pages being recorded during Incognito mode.

---

# v1.0.8

> This update focuses on Clint Browser's transition from XML-based Views to Jetpack Compose.

---

## What's New

- **Full Jetpack Compose Migration** — Converted the app's UI from XML-based Views to Jetpack Compose.
- **Updated Material Icons** — Replaced the previous icons with icons from the extended Material Icons library.
- **Improved Search UI** — Refined the appearance and overall presentation of the Search overlay/Search View.
- **Adaptive Layouts** — Added adaptive layouts to better support different screen sizes and form factors, including large screens and landscape mode.
- **Removed Custom Toasts** — Removed the custom Toast implementation and switched back to the standard Android Toast system.
- **Visual Improvements** — Some UI elements may look slightly different throughout the app as a result of the migration to Compose.
- **Improved Backward Compatibility** — Enhanced support for older Android versions.

---

## Dependency Updates

- **Updated adblock-rust** — Updated adblock-rust from 0.13.0 to 0.13.2.
- **Updated uBlock Origin Resources** — Updated the bundled uBlock Origin resources to version 1.73.0.
- **Updated Android Gradle Plugin** — Bumped `com.android.application` from 9.3.0 to 9.3.1 in [#19](https://github.com/jhaiian/ClintBrowser/pull/19) by [@dependabot[bot]](https://github.com/dependabot[bot]).
- **Updated Gradle Wrapper** — Bumped Gradle from 9.6.1 to 9.7.0 in [#20](https://github.com/jhaiian/ClintBrowser/pull/20) by [@dependabot[bot]](https://github.com/dependabot[bot]).

---

## A Major Transition

This update took a long time to complete because I essentially had to rewrite the entire UI codebase.

Looking back, migrating to Jetpack Compose from the beginning would have saved me a lot of time. Definitely a rookie mistake.

That said, the transition is finally complete, and development feels much easier now that Clint Browser is fully using Jetpack Compose.

This release is mainly focused on the transition to Compose rather than being a complete visual redesign of every screen.

---

## What's Next

I still have a lot of updates and ideas planned for Clint Browser, including some bigger features that will probably take quite a while to develop.

For now, though, I want to focus on improving what's already there before adding more new features. I'll be spending the next few updates cleaning up the existing UI, making everything look more polished, and improving the overall user experience.

Now that the Compose migration is finally out of the way, these smaller updates should come much faster... though I can't promise that because college has already begun, and yeah, I'm gonna get busy.

---

# v1.0.7

> This update mainly enhances and fixes the download manager.

## New Features

### Measurement System
- Binary System (Default): 1 GB = 1024 MB
- Decimal System: 1 GB = 1000 MB

All file size displays in the app (including Quiver Guard and GitHub updates) now adapt to your chosen system.

### Scheduled Downloads (Download Settings)
- Set a start and end time for a download.
- The "Schedule this download" option appears only in the download dialog.
- Pick a date and time to begin the download.

**Important:** Auto‑start and auto‑pause may not work reliably in the background – this depends on your OS optimisations. For best results, keep the app open and on screen, reduce brightness, and disable auto‑sleep. Even then, the download link might expire before it starts (many links do).

### Download Speed Limit
You can now set a speed limit in KB/s or MB/s. The measurement system (binary or decimal) applies here too.

### Change Settings During an Active Download
You can now adjust these options while a download is running:
- Retry
- Unmetered only
- Speed limit

Other settings are unsafe to change mid‑download – they could corrupt the file.

### All File Access Permission (GitHub releases only)
This permission is **not** requested automatically. To enable it:
1. Go to **Download Settings** → scroll to the **Permission** section (formerly labelled "Battery").
2. Tap it – the app will take you to system settings where you can grant All File Access.

Why this matters:  
Previously, the app always used **SAF mode** for custom locations – that writes the file to the app's data folder, copies it to your chosen destination, then deletes the original. This doubles the storage needed.

With All File Access granted (on Android 11+), the app writes directly to your chosen location – no extra copy, no double storage.  
- On **Android 10**, neither method works perfectly – sorry.  
- On **Pie and older**, the condition is always true because external storage permission is enough.

## Changes

- Removed all caching‑related settings (they were causing bugs).
- Removed "Block Trackers" from Privacy & Policy – Quiver Guard already handles tracker blocking (it blocks the 17 most common trackers), so this option was redundant.
- SAF mode progress is now split into two phases: copy, then delete the temporary file   it's no longer a single "move" operation.
- Update ToS
- Update Privacy and policy

## Bug Fixes

- Fixed downloads randomly restarting midway.
- Fixed progress decreasing when pausing and resuming.
- Fixed crash when using the Share button in Downloads.
- Fixed "Open Folder"  it now shows a clear error message with the folder path instead of failing silently.
- Fixed progress getting stuck when you immediately close a tab that was opened by a pop‑up.

---

# v1.0.6

*A small update.*

---

## Added

- Added the ability to add manual filter rules.
- Added the ability to add filter lists via file.

---

## Enhancement

- The tab created by a pop-up dialog will now exit and return to the previous tab when you press the phone's back button, instead of showing the exit confirmation.

---

## Bug Fixes

- Fixed content preview not applying cosmetic rules.

---

## Extra Changes

- Updated the Quiver Guard description in the main settings.
- Added Dependabot to the repository.

---

## Dependency Updates

- Bump `androidx.lifecycle:lifecycle-runtime-ktx` from 2.8.7 to 2.11.0 by [@dependabot[bot]](https://github.com/dependabot[bot]) in [#14](https://github.com/jhaiian/ClintBrowser/pull/14)
- Bump `androidx.documentfile:documentfile` from 1.0.1 to 1.1.0 by [@dependabot[bot]](https://github.com/dependabot[bot]) in [#13](https://github.com/jhaiian/ClintBrowser/pull/13)
- Bump `androidx.activity:activity-ktx` from 1.10.1 to 1.13.0 by [@dependabot[bot]](https://github.com/dependabot[bot]) in [#12](https://github.com/jhaiian/ClintBrowser/pull/12)
- Bump `com.android.application` from 9.2.0 to 9.3.0 by [@dependabot[bot]](https://github.com/dependabot[bot]) in [#11](https://github.com/jhaiian/ClintBrowser/pull/11)
- Bump `org.jetbrains.kotlinx:kotlinx-coroutines-android` from 1.9.0 to 1.11.0 by [@dependabot[bot]](https://github.com/dependabot[bot]) in [#10](https://github.com/jhaiian/ClintBrowser/pull/10)

## New Contributors

- [@dependabot[bot]](https://github.com/dependabot[bot]) made their first contribution in [#14](https://github.com/jhaiian/ClintBrowser/pull/14)

---

# v1.0.5

*Finally guys, I'm done with the update. I'm really sorry, y'all. It took a while because I had to learn Rust.*

## Overview

First thing: the app logo got completely redesigned.

The previous one was overcomplicated. It had too much detail, and overall, it was too flashy. Yeah, that's what I decided anyway. I hope y'all like it.

Here we go: the biggest update I have ever released in my life.

---

## Quiver Guard

Quiver Guard is an adblock engine that runs on Brave's adblock-rust.

How it works is simple: you download a filter list, enable it, compile it, and that's it.

For a more technical explanation: basically, we send the compiled list to adblock-rust through JNI, and once it's ready, we use it to block ads, cosmetic scripts, scriplets, and more.

### Preset Filter Lists

- AdGuard Annoyances
- AdGuard Base Filter
- AdGuard Mobile Ads
- EasyList
- EasyPrivacy
- Fanboy Annoyances

You need to download them because I don't want to embed them into the app. I don't want to increase the file size. Just download the filter lists, save them, and you should be good to go.

You can also add filter lists that are not included in the preset list by adding a link. It will be downloaded and added to the list automatically.

### Available Actions

- Force update
- Check for updates
- Copy links
- Copy names

And just like all the other activities that use RecyclerView, you can:

- Sort
- Search
- Select
- Remove

> *Yeah, it is still experimental. Improvements and fixes can still happen. It depends on whether I can fix the bugs that are found.*

---

## Acknowledgments

Thankfully, this feature was requested by [**@manhd89**](https://github.com/manhd89) ([#5](https://github.com/jhaiian/ClintBrowser/issues/5)).

And thanks to my friend **Von** for helping me extract the uBlock JS into Rust: [**@vonjooo**](https://github.com/vonjoo).

---

## Bug Fixes

- Fixed navigation not working with gesture controls on some devices. Thank you for reporting this bug, [**@brnwlshubh**](https://github.com/brnwlshubh) ([#6](https://github.com/jhaiian/ClintBrowser/issues/6)).
- Fixed the hold listener showing images even when you hold-click on a hyperlink or link.
- *I think that's all, or I might have forgotten something. This version has been in development for months, so I'm sorry.*

---

## Improvements

- The download engine now runs on Kotlin Coroutines.

---

## Extra Changes

I changed all the back buttons back to normal because [**@snashyturner**](https://github.com/snashyturner) said they looked like a bonefish, which, not gonna lie, is true.

- Change build gradle language from groovy to kotlin.
- Bump compile SDK and target SDK from 36 (Android 16) to 37 (Android 17).
- Update dependencies.
- Changed all notification small icons to the app icon.
- Updated privacy policy.
- Rework :Updatechecker.kt'

I also started adding comments to new files. I will gradually add comments to existing files as well. Right now, I'm starting to do this because, yeah, it was a rookie mistake. I sometimes forget how my own code works and have to reread everything again.

---

*Also, I'm really sorry if this update took so long. I really needed to learn Rust in order to implement this feature, and yeah, it wasn't easy. Learning a new language while developing a big feature took a lot of time.*

---

# v1.0.4

*Sorry, everyone. This update took a very long time.*

## Overview

The download system has been completely rewritten and is heavily inspired by 1DM on Android. However, this does not mean I copied their code. I simply observed how their download manager works and implemented my own version from scratch.

The performance may not be on the same level as 1DM yet, but I will continue improving it based on your feedback. So please help me make this app better by sharing bugs, suggestions, and feature requests.

My goal is to create the first true all-in-one browser for Android that combines browsing, downloading, and productivity features in a single app.

---

## New Download System

Downloads now support pause and resume functionality.

- Resume support depends on whether the server supports resumable downloads (Thank you for @snashyturner for suggesting this).
- The app now clearly indicates whether a download can be resumed.
- Migrate the download page to SQLite

### Added

**Custom Download Location (SAF)**  
This allows you to save downloads to a custom location using the Storage Access Framework (SAF).

Because SAF provides limited write access, files are first downloaded to a temporary folder inside the app's data directory, then copied to the selected destination and deleted from the temporary folder. If your destination is on emulated storage, this process will temporarily require roughly twice the file size in storage space.

**Unmetered Only**  
Downloads will only run on Wi-Fi or other unmetered connections. Active downloads will automatically pause when mobile data is being used.

**Concurrent Downloads**  
Controls how many downloads can run at the same time. Additional downloads are queued and will automatically start when a slot becomes available.

- Maximum: 24 downloads

**Split Download Parts**  
Controls the maximum number of parts a file can be divided into. For smaller files, the actual number of parts may be lower to avoid unnecessary overhead.

- Maximum: 32 parts

**Max Simultaneous Parts**  
Controls how many download parts can run simultaneously. The download engine automatically adjusts the number of active parts based on download speed, up to the configured limit.

- Maximum: 8 parts

**Retry Settings**  
- Always retry downloads, even if the server error appears unrecoverable
- Retry count (0 = unlimited)
- Retry interval (seconds)

**Push Notifications**  
Get alerted when a download completes, fails, or starts retrying.

**Ignore Battery Optimizations Permission**  
Added support for requesting the Ignore Battery Optimizations permission to improve download reliability.

> All of these options can be found in the new **Download Settings** screen, accessible from both Settings and Downloads.

---

## Progress System Improvements

The traditional progress bar has been removed. Instead, download progress is now displayed directly in the background of each download card for a cleaner appearance.

Each download card now shows:

- Download percentage
- Current downloaded size
- Target download size (if known)
- Total file size
- Estimated time remaining
- Elapsed time

If the file size is unknown, the progress display automatically switches to an indeterminate state.

---

## New Download UI

### Added
- Fast scroller
- Search bar

### ViewPager Tabs
- All
- Downloading
- Finished
- Error

### Sorting Options
- Name
- Date
- Size
- Status
- Ascending order
- Descending order

---

## Download Actions

### Completed Downloads
When a download is finished, the Pause and Resume buttons are replaced with a menu containing:
- Open
- Share
- Open Folder
- Redownload
- Redownload with Additional Options
- Remove
- Copy Download Link
- Copy File Name
- Copy File Path
- Properties

When removing a download, a confirmation dialog will ask whether you also want to delete the downloaded file.

### Active Downloads
While a download is in progress, you can long-press it to select it. An overflow menu will appear with the following actions:
- Open
- Share
- Open Folder
- Redownload
- Redownload with Additional Options
- Update Download Link
- Update Download Link in Browser
- Remove
- Copy Download Link
- Copy File Name
- Copy File Path
- Properties

### Multiple Selection Actions
- Redownload
- Remove
- Copy Download Link
- Copy File Name
- Copy File Path

---

## New Download Dialog

When a downloadable file is detected, the download will no longer start automatically. Instead, a new download dialog will appear where you can:

- View the download link
- Copy the download link
- Rename the file and its extension
- Configure download settings before starting

**Metered Network Detection**  
If you try to download a file while **Unmetered Only** is enabled, a dialog will appear:

> *Metered Network Detected*  
> Unmetered Only is enabled, but you're connected to a metered network. Do you want to use a metered network to download this file?  
> [Cancel] [No] [Yes]

**File Already Exists**  
If the file you're trying to download already exists in the final destination, a dialog will appear:

> *File Already Exists*  
> Add Duplicate  
> Overwrite Existing File

**Manual Download**  
A new Floating Action Button (FAB) has also been added to the Downloads page. Tapping it allows you to create a new download manually. It opens the same dialog used by the download detection flow, but the download URL is fully editable.

---

## Enhancements

- Pure Mode color intensity now uses black bottom sheets and popups across all themes.
- The entire Settings UI and all settings fragments have been redesigned. The old basic list layout has been replaced with a modern, custom card-style interface.
- The custom toast shown when copying text from the app will no longer appear on Android 13 and above. This is to prevent two toasts from being displayed at the same time (one from the system and one from the app itself).
- The popup dialog will now show the URL that the website is trying to open.

---

## Bug Fixes

- Fixed an issue where the Hold Image Listener failed to display GIF images.
- Fixed an issue where the Hold Image Listener failed to display Base64 images.
- Fixed an issue where the Hold Image Listener failed to display SVG images..
- Fixed the SwipeRefreshLayout being triggered on map websites such as Bing Maps and Google Maps. The app should now detect when the user is interacting with a canvas element (used by most map websites) and prevent SwipeRefreshLayout from being triggered while the canvas is being touched
- Fixed download not working in the background

---

## Extra Changes

- The default theme before was renamed to **Legacy** and put last on the theme list. The new default theme is **Dark**.
- Renamed the default accent color to **Monochrome** and moved it to the third position after Material You. **Purple** was moved to the first position because it is now the default accent color with a strong tint color intensity.
- Removed the custom color on incognito tabs – now incognito tabs will follow the theme instead of having a custom green.
- Created an **F-Droid flavor**. In the F-Droid flavor, all update-related code has been completely removed.
- Limited search suggestions history to 20 and bookmarks to 10 to prevent the app from trying to load too many lists, improving performance on low-end devices.
- Updated About page
- Updated TOS
- Updated Privacy Policy
- Update dependency `com.google.android.material:material` from 1.13 to 1.14.

---

*Thank you everyone for the 8 stars – highly appreciate it. And to anyone who was waiting for this update, I hope I don't disappoint you. If you don't like anything, please share your feedback.*

---

# v1.0.3-r2

## 🛠 Fixes

- Fixed Site Permissions not recognizing that some URLs belong to the same website.

  For example:
  - `en.wikipedia.org`
  - `www.wikipedia.org`

  These are part of the same website, but they were previously treated as different URLs, causing duplicate site settings.

- Fixed an issue that heavily affected **Desktop Mode**.

  This was especially noticeable on Facebook, where enabling Desktop Mode would sometimes switch back to mobile mode. This happened because subdomains like:

  - `m.facebook.com`
  - `web.facebook.com`

  were treated as separate websites, creating an infinite loop.

- Fixed by using `okhttp3.HttpUrl.Companion.toHttpUrlOrNull()` to properly detect the original domain name.

- Fixed multiple UI and functionality inconsistencies across **Site Settings**.

  Behavior should now be consistent with the History page/system.

## ✨ Improvements

- Migrated tabs storage from **SharedPreferences** to **SQLite**.

  Your existing tab data should not be lost, as the app will automatically migrate everything after the update.

- Added a **JavaScript warning message** when disabling JavaScript.

  Users will now be informed that some app features relying on JavaScript may stop working when it is turned off.

- Reworked `app/build.gradle`, `build.yml`, and `release.yml`.

  The build system will now automatically detect whether the project actually requires **ABI splitting**.

  From now on, releases will generate only **one APK** by default 📦

  If native **C/C++ libraries** are added in the future, ABI splitting will automatically be enabled and separate APKs will be generated

## 📦 Dependency Updates

- Material Components:
  - `com.google.android.material:material` **1.12.0 → 1.13.0**

- RecyclerView:
  - `androidx.recyclerview:recyclerview` **1.3.2 → 1.4.0**

- OkHttp:
  - `com.squareup.okhttp3:okhttp` **4.12.0 → 5.3.2**
  
---

# v1.0.3

> This is the entire changelog from version 1.0.2 to 1.0.3.

## ✨ Added

### 🔐 Site Settings
Added a new **Site Settings** section in Settings. From here, you can manage site permissions for:

- Camera  
- Microphone  
- Location  
- Notifications  

Yes, websites now ask for permission for these features, and everything is configurable in Site Settings.

Each permission now has configurable default behavior:

- **Ask first** — Show a prompt when a site requests access (Default)  
- **Always deny** — Block all site requests without prompting  
- **Always allow** — Grant all site requests without prompting  

#### 🌐 Site Exceptions

Added **Site Exceptions** inside each permission setting.

Exceptions override the default behavior for specific websites.

If you allow or deny a permission and check **"Don't ask again"**, that website will automatically be added to Site Exceptions, where you can remove it later.

---

### 🖥️ Desktop Mode Settings
Added **Desktop Mode settings** inside Site Settings.

You can choose how Desktop Mode behaves per website:

- **Save State (Default)** — Remember Desktop Mode for this site and automatically apply it on future visits  
- **Do Not Save State** — Works like the old system. Desktop Mode is only applied for the current session and will not be remembered  

#### 💾 Save State Behavior

When **Save State** is enabled:

- Every time you activate Desktop Mode on a website, it is saved locally using SQLite  
- The website is added to a saved Desktop Mode list  
- You can remove it either by disabling Desktop Mode on that website or removing it directly from the list  
- Every time you revisit that website, Desktop Mode is automatically applied  
- When you leave the website, it returns to mobile mode until you visit a saved site again  

---

### 🛡️ Popup Protection

Added Popup Protection system.

Whenever a website tries to open a new window or popup, an alert will appear asking if you want to allow it or not. This helps prevent ads and unwanted websites from opening new tabs or windows automatically.

Ad blocker support will come eventually, but it is not a priority right now.

---

### 🔍 Search Suggestions
- Powered by DuckDuckGo API (`https://duckduckgo.com/ac/?q=`)
- Real-time query predictions
- Improved search UX with instant suggestions

---

### 🎤 Speech-to-Text Support
- Voice input in address bar
- Hands-free searching capability
- Enhanced accessibility features

---

### 📜 Search History Management
- Access via Settings → Browser → History
- Delete individual or all history entries
- Sort history by Title (ascending/descending)
- Sort history by Last Visit (ascending/descending)
- Search from the list
- Saved locally using SQLite
- Added a **History** shortcut in both menus for quicker access.

---

### 🔗 Intent Support
- Added more intent actions for better app integration
- Enhanced deep linking capabilities
- Improved third-party app communication

---

### 📖 Reader Mode
- Added Reader Mode, available via the menu.
- Reader Mode opens in content preview.

---

### 🗂️ Browser Fragment (New in Settings)
- Added a new Browser Fragment in Settings.
- Moved JavaScript setting from Privacy & Security to Browser Fragment.

#### 💾 Resource Caching Modes
You can now choose from 4 caching modes:

- **Smart Cache** – Uses network with cached data as a fallback when available
- **Cache First** – Shows saved pages first, fetches from network only if missing
- **Always Fresh** – Always fetches from the network, never uses locally saved pages
- **Offline Only** – Only loads saved pages, never connects to the network

This is essentially WebView cache behavior with renamed modes.

Offline Only is an advanced option and may rarely be needed, but it is available.

---

### 📡 Data Saver Fragment (New)
- **Data Saver** – Master switch available in both menu popup and bottom sheet
- **Disable Images** – Prevents all images from loading
- **Cache First** – Shows saved pages first, fetches from network only if missing (overrides Resource Caching)
- **Disable Autoplay** – Prevents videos and media from playing automatically

---

### 🖼️ Image Hold Listener in WebView

Added an image hold listener in WebView. Basically, when you long-press an image on a webpage, a bottom sheet will appear with these options:

- Open image in new tab  
- Open image in incognito  
- Preview image  
- Copy image  
- Download image  
- Share image  

#### 🔍 Preview Image Feature

“Preview image” opens a bottom sheet WebView that shows a preview of the image or the webpage content.

This image listener is also available inside the preview WebView. However, instead of **Preview image**, it is replaced with:

- Open image in current tab  

Everything else is self-explanatory.

---

### 🔗 Hold Link Listener

Added a hold link listener, similar to the image hold feature but for links. When long-pressing a link, the following options appear:

- Open in new tab  
- Open in incognito  
- Preview page  
- Copy link address  
- Copy link text  
- Share link  

#### 🌐 Preview Page Behavior

Just like the image feature, in the preview WebView the **Preview page** option replaces **Open in current tab**.

---

### 📦 Updated About Page

Updated the About page.

- Added remaining libraries used in the About page  
- Documented their usage across the app for better transparency

---

### ℹ️ WebView Version Information

- WebView version information added to the About page
- WebView version information included in crash handler reports
- WebView version information added to the GitHub issue template

All of this information is based on the WebView version installed on your device that helps run this app. This will help with bug identification, debugging, and general diagnostics.

---

## 🔄 Changed

### 📚 Bookmark System
- Complete overhaul of bookmark save system
- Migrated to SQLite
- Better performance and faster loading
- Cleaner bookmark organization

### 🎨 Bookmark UI
- Complete UI redesign matching the new history page layout
- New sorting options: Title, Last Visit, and Date Added
- Ascending and descending order for all sort types
- Search from the list
- Consistent look and feel with history section

### 🔍 Search Bar Component
- Replaced standard EditText with Material Search Bar
- Modern Material Design look and feel
- Improved user interaction and visual feedback

---

## 🗑️ Removed

### ❌ DNS over HTTPS (DoH)

Completely removed DNS over HTTPS (DoH). It never really worked as intended and only intercepted requests made through OkHttp, but it didn’t actually affect web requests across the app.

I originally planned to route it through a VPN-based implementation, but I changed my mind and decided to remove it completely. I don’t want any ghost features in this app.

---

### ⚙️ General Section from Settings

- Removed **General** section from Settings  
  - All settings previously inside General were redistributed into more relevant sections  
  - General section was removed because it no longer had a clear purpose in the app  
  - No future use case was defined, and it was contributing to unnecessary clutter  

---

## 🛠️ Fixes

- Fixed a download error when handling `blob:` URLs  
  - Error: `Failed: Expected URL scheme 'http' or 'https' but was 'blob'`

- Fixed tab switcher floating issue

- Fixed download issue caused by incorrect file extension detection  
  - Now using the **SimpleMagic by j256** library to properly detect file MIME types from content bytes
  
- Fixed the intent receiver not clearing properly, causing it to retrigger every time the activity is recreated

---

## 🎨 UI Improvements

- Hawkanized all directional arrow icons across the app  

---

## 📄 Legal Updates

- Updated **Terms of Service**  
- Updated **Privacy Policy**

---

## 🏗️ Project Structure Rework

Completely reorganized the project structure.

Moved all `.kt` files into their own proper folders and subfolders based on their purpose, responsibility, and feature area.

This makes the codebase much cleaner, easier to navigate, and more maintainable for future development.

---

# v1.0.3-beta-4

## 🗑️ Removed DNS over HTTPS (DoH)

Completely removed DNS over HTTPS (DoH). It never really worked as intended and only intercepted requests made through OkHttp, but it didn’t actually affect web requests across the app.

I originally planned to route it through a VPN-based implementation, but I changed my mind and decided to remove it completely. I don’t want any ghost features in this app.

---

## ⚙️ Settings Changes

- Removed **General** section from Settings  
  - All settings previously inside General were redistributed into more relevant sections  
  - General section was removed because it no longer had a clear purpose in the app  
  - No future use case was defined, and it was contributing to unnecessary clutter  

---

## 🔐 Added Site Settings

Added a new **Site Settings** section in Settings. From here, you can manage site permissions for:

- Camera  
- Microphone  
- Location  
- Notifications  

Yes, websites now ask for permission for these features, and everything is configurable in Site Settings.

Each permission now has configurable default behavior:

- **Ask first** — Show a prompt when a site requests access (Default)  
- **Always deny** — Block all site requests without prompting  
- **Always allow** — Grant all site requests without prompting  

### 🌐 Site Exceptions

Added **Site Exceptions** inside each permission setting.

Exceptions override the default behavior for specific websites.

If you allow or deny a permission and check **"Don't ask again"**, that website will automatically be added to Site Exceptions, where you can remove it later.

---

## 🖥️ Added Desktop Mode Settings

Added **Desktop Mode settings** inside Site Settings.

You can choose how Desktop Mode behaves per website:

- **Save State (Default)** — Remember Desktop Mode for this site and automatically apply it on future visits  
- **Do Not Save State** — Works like the old system. Desktop Mode is only applied for the current session and will not be remembered  

### 💾 Save State Behavior

When **Save State** is enabled:

- Every time you activate Desktop Mode on a website, it is saved locally using SQLite  
- The website is added to a saved Desktop Mode list  
- You can remove it either by disabling Desktop Mode on that website or removing it directly from the list  
- Every time you revisit that website, Desktop Mode is automatically applied  
- When you leave the website, it returns to mobile mode until you visit a saved site again  

---

## 🛡️ Popup Protection

Added Popup Protection system.

Whenever a website tries to open a new window or popup, an alert will appear asking if you want to allow it or not. This helps prevent ads and unwanted websites from opening new tabs or windows automatically.

Ad blocker support will come eventually, but it is not a priority right now.

---

## 📚 Added History Shortcut

Added a **History** shortcut in both menus for quicker access.

---

## 📦 Updated About Page

Updated the About page.

---

## 🛠️ Fixes

- Fixed a download error when handling `blob:` URLs  
  - Error: `Failed: Expected URL scheme 'http' or 'https' but was 'blob'`

---

## 🎨 UI Improvements

- Hawkanized all directional arrow icons across the app  

---

## 📄 Legal Updates

- Updated **Terms of Service**  
- Updated **Privacy Policy**

---

## 🏗️ Project Structure Rework

Completely reorganized the project structure.

Moved all `.kt` files into their own proper folders and subfolders based on their purpose, responsibility, and feature area.

This makes the codebase much cleaner, easier to navigate, and more maintainable for future development.

---

# v1.0.3-beta-3

## Added

### Search Suggestions
- Powered by DuckDuckGo API (`https://duckduckgo.com/ac/?q=`)
- Real-time query predictions
- Improved search UX with instant suggestions

### Speech-to-Text Support
- Voice input in address bar
- Hands-free searching capability
- Enhanced accessibility features

### Search History Management
- Access via Settings → Browser → History
- Delete individual or all history entries
- Sort history by Title (ascending/descending)
- Sort history by Last Visit (ascending/descending)
- Search from the list
- Saved locally using SQLite

### Intent Support
- Added more intent actions for better app integration
- Enhanced deep linking capabilities
- Improved third-party app communication

---

## Changed

### Bookmark System
- Complete overhaul of bookmark save system
- Migrated to SQLite
- Better performance and faster loading
- Cleaner bookmark organization

### Bookmark UI
- Complete UI redesign matching the new history page layout
- New sorting options: Title, Last Visit, and Date Added
- Ascending and descending order for all sort types
- Search from the list
- Consistent look and feel with history section

### Search Bar Component
- Replaced standard EditText with Material Search Bar
- Modern Material Design look and feel
- Improved user interaction and visual feedback

---

# v1.0.3-beta-2

## Added

### Reader Mode
- Added Reader Mode, available via the menu.
- Reader Mode opens in content preview.

### Browser Fragment (New in Settings)
- Added a new Browser Fragment in Settings.
- Moved JavaScript setting from Privacy & Security to Browser Fragment.

#### Resource Caching Modes
You can now choose from 4 caching modes:

- **Smart Cache** – Uses network with cached data as a fallback when available
- **Cache First** – Shows saved pages first, fetches from network only if missing
- **Always Fresh** – Always fetches from the network, never uses locally saved pages
- **Offline Only** – Only loads saved pages, never connects to the network

This is essentially WebView cache behavior with renamed modes.

Offline Only is an advanced option and may rarely be needed, but it is available.

### Data Saver Fragment (New)
- **Data Saver** – Master switch available in both menu popup and bottom sheet
- **Disable Images** – Prevents all images from loading
- **Cache First** – Shows saved pages first, fetches from network only if missing (overrides Resource Caching)
- **Disable Autoplay** – Prevents videos and media from playing automatically

---

## WebView Version Information

- WebView version information added to the About page
- WebView version information included in crash handler reports
- WebView version information added to the GitHub issue template

All of this information is based on the WebView version installed on your device that helps run this app. This will help with bug identification, debugging, and general diagnostics.

---

## Fixed

- Fixed tab switcher floating issue

---

# v1.0.3-beta-1

## ✨ Added Image Hold Listener in WebView

Added an image hold listener in WebView. Basically, when you long-press an image on a webpage, a bottom sheet will appear with these options:

- Open image in new tab  
- Open image in incognito  
- Preview image  
- Copy image  
- Download image  
- Share image  

### 🖼️ Preview Image Feature

“Preview image” opens a bottom sheet WebView that shows a preview of the image or the webpage content.

This image listener is also available inside the preview WebView. However, instead of **Preview image**, it is replaced with:

- Open image in current tab  

Everything else is self-explanatory.

---

## 🔗 Added Hold Link Listener

Added a hold link listener, similar to the image hold feature but for links. When long-pressing a link, the following options appear:

- Open in new tab  
- Open in incognito  
- Preview page  
- Copy link address  
- Copy link text  
- Share link  

### 🌐 Preview Page Behavior

Just like the image feature, in the preview WebView the **Preview page** option replaces **Open in current tab**.

---

## 🛠️ Fixes

- Fixed download issue caused by incorrect file extension detection  
- Now using the **SimpleMagic by j256** library to properly detect file MIME types from content bytes  

---

## 📦 About Page

- Added remaining libraries used in the About page  
- Documented their usage across the app for better transparency

---

# v1.0.2-r3

- Fixed the bug related to “Open in apps” by re-adding the QUERY_ALL_PACKAGES permission.

---

# v1.0.2-r2
- Remove QUERY_ALL_PACKAGES permission. I forgot to remove this before.
- Fixed download on lower Android versions. This was because WRITE_EXTERNAL_STORAGE was never requested. Now there is a runtime permission request.

---

# v1.0.2

## 🎨 Look and Feel Updates

### Theme

- **Default** – Deep purple signature Clint style
- **Dark** – Dark background with white accents
- **Light** – Clean white background with dark accents

---

## 🎨 Accent Color

Select an accent color that changes backgrounds and UI accents in **Dark** and **Light** modes.  
In the **Default** theme, only accent elements (icons, dialogs, etc.) are tinted.

- **Default** – Standard theme colors
- **Material You** – Dynamic colors based on wallpaper
- **Purple** – Cool violet tones across the UI
- **Blue** – Warm blue tones across the UI
- **Yellow** – Warm golden tones across the UI
- **Red** – Bold crimson tones across the UI
- **Green** – Fresh forest tones across the UI
- **Orange** – Warm sunset tones across the UI

---

## 🌗 Surface Intensity

Controls how strong background and surface colors appear. Three modes are available:

- **Soft Tint** – Subtle background with a gentle tint
- **Strong Tint** – Deep dark surfaces with higher contrast
- **Pure Mode** – Pure black or pure white surfaces for maximum contrast

> ℹ️ **Availability**  
> - **Purple, Blue, Yellow, Red, Green, Orange**: All three modes.  
> - **Default Accent**: Only Soft Tint and Pure Mode.
> - **Material You**: Strong Tint is not available (system limitation).  
> - **Default theme**: Surface Intensity is not applied (preserves original design).


🔢 **Estimated ~52 possible theme combinations**

---

## ?? Address Bar Position

Choose the location of the address bar / toolbar:

- **Top** – Only the address bar is shown; navigation moves to the menu
- **Bottom** – Address bar placed at the bottom of the screen (navigation also moves to the menu)
- **Split** – Address bar at the top, navigation buttons below (classic style)

---

## 📋 Menu Style

Choose how the main menu appears:

- **Pop-up Menu** – Compact menu floating near the toolbar/address bar (classic style)
- **Bottom Sheet** – Full-width menu sliding up from the bottom (new style)

---

## 🔄 Nested Scroll (Reworked)

The old “Hide Bar on Scroll” setting has been reworked into **Nested Scroll**.

- **Off** – Bars always stay visible
- **Search Bar** – Address bar / toolbar hides when scrolling down
- **Navigation Bar** – Navigation buttons / bottom bar hide when scrolling down *(Split only)*
- **Both** – Both bars hide when scrolling down *(Split only)*

---

## 🗂️ Tab Menu Rework

- Normal tabs and Incognito tabs now clearly separated with headers
- Improved visual structure for easier navigation
- Better distinction between private and regular sessions

---

## 🖼️ Bookmark & Favicon System

- Added bookmark favicon system to the tab menu
- Tabs now display website favicons instead of generic icons

---

## 🌐 Favicon System (Reworked)

- Uses caching to avoid reloading each time
- Reduces network requests for faster loading
- **Removed Google favicon service** due to privacy concerns
- Primary source: website favicon
- Fallback: DuckDuckGo favicon service

---

## ❤️ About Page Updates

- Added Patreon link
- Added PayPal link
- Added subreddit link
- Updated contact information

---

## 🔗 Repository Update

- Renamed repository to `ClintBrowser`
- Previous URL: `https://github.com/jhaiian/Clint-Browser`
- New URL: `https://github.com/jhaiian/ClintBrowser`
- All GitHub links updated; the old link still redirects for backward compatibility

---

## ⚙️ Improvements

- Improved desktop mode JavaScript (thanks @Vonjoo [#3](https://github.com/jhaiian/ClintBrowser/pull/3))
- Improved desktop mode HTTPS request headers
- Improved overall update and download stability
- Reworked search engine dialog in General Settings using Material Cards (matches setup screen)
- Replaced default Android Toast with a custom toast system
- Toasts now match all available app themes for a consistent UI experience

---

## 🔧 Dependency Updates

- **Android Gradle Plugin** – 8.6.0 → 9.2.0
- **Kotlin** – 2.0.0 → 2.3.10
- **Gradle Wrapper** – 8.7 → 9.4.1
- **core-ktx** – 1.16.0 → 1.18.0
- **appcompat** – 1.7.0 → 1.7.1
- **webkit** – 1.13.0 → 1.15.0
- **swiperefreshlayout** – 1.1.0 → 1.2.0
- **okhttp + dnsoverhttps** – 4.12.0 → 5.3.0

---

## 🐞 Fixes

- Fixed all bugs and issues in notification downloads
- Fixed Builder.yml not recognizing CHANGELOG.md format
- Fixed changelog reader cutting off content
- Fixed beta enrollment not checking stable releases
- Fixed app restarting after canceled status bar changes
- Fixed cancel behavior in Hide Status Bar dialog
- Fixed incorrect mobile detection in desktop mode
- Fixed both bars blocking WebView content
- Fixed update checker on lower Android versions
- Fixed status bar issues on lower Android versions
- Fixed Debug & Crash Reports crashing on lower Android versions
- Fixed downloads failing on some sites (missing headers/data)
- Fixed incorrect download file extensions
- Fixed About page crashing on lower Android versions
- Fixed issue where some icons did not properly follow the selected theme
- Fixed memory leak in DNS-over-HTTPS (DoH) causing app crashes (thanks @Snashy [#4](https://github.com/jhaiian/ClintBrowser/issues/4))

---

## 📁 Project Structure

- Reorganized Kotlin files for better structure
- Refactored modules for cleaner architecture
- Moved hardcoded strings to `strings.xml`
- Renamed and updated strings for clarity
- Removed unused strings
- Removed unused drawable resources
- For more details, see [Contributing.md](https://github.com/jhaiian/ClintBrowser/blob/main/Contributing.md)

---

## 🔥 TL;DR

- Major UI customization update (themes, accents, surface intensity)
- New address bar positions and menu styles
- Reworked tab menu with favicon support
- Improved privacy with new favicon system (no Google dependency)
- Better support and fixes for lower Android versions
- General performance, stability, and codebase improvements

---

# v1.0.2-beta-2

## 🛠️ Fixes
- 🧊 Fixed crash dialog viewer not following the theme  
- ⚠️ Fixed package installer warning dialog not following the theme  
- 🧭 Fixed toolbar title changing after switching themes  
- 📱 Fixed a status bar placeholder appearing in the main activity even when "Hide Status Bar" is enabled after a theme change  
- 🔄 Fixed nested views staying hidden after pausing and resuming the app  
- 🌐 Fixed desktop mode on GitHub and other websites  
- 🔧 Fixed app restarting even though the "Hide Status Bar" changes were canceled by the user.

## 🚀 Improvements
- 💻 Improved desktop mode JavaScript (thanks @Vonjoo [#3](https://github.com/jhaiian/Clint-Browser/pull/3))  
- 📡 Improved desktop mode HTTPS request headers — no longer incorrectly identifies the device as mobile  
- ❌ Added a cancel button to the Hide Status Bar dialog  

## 🔧 Refactor
- 📁 Moved all JavaScript from hardcoded Kotlin files to the assets folder  

## 🗂️ Project Structure
- 🧹 Reorganized all Kotlin files  
- 📖 For more details, see [Contributing.md](https://raw.githubusercontent.com/jhaiian/Clint-Browser/refs/heads/main/Contributing.md) on GitHub  

## ⚙️ CI/CD
- 🏷️ Fixed release changelog extraction not including the version heading

---

# 🚀 v1.0.2-beta-1

I added an App Theme setting in the **Look and Feel** fragment. From there, you can select a theme:

## 🎨 Themes

- 🟣 **Default** – Deep purple, signature Clint style  
- 🌙 **Dark** – Dark background with white accents  
- ⚪ **Light** – Clean white background with dark accents  

## ⚙️ Changes

- 🧭 The App Theme option has also been added to the second page of the Setup Wizard, next to the Terms of Service and Privacy Policy agreements.  

## 🐞 Bug Fixes

- Fixed all bugs and issues in notification downloads.  
- Fixed `Builder.yml` not recognizing the new format of `CHANGELOG.md`.  
- Fixed the issue where the update changelog reader was cutting off content.  
- Fixed the beta enrollment not checking for stable releases.  

## 📁 Project Structure

The `MainActivity.kt` file has now been split into multiple components to improve maintainability and reduce its size (it was previously 1092 lines, which made it hard to manage).

- **MainActivity.kt (241 lines)**  
  Handles fields, lifecycle, preferences listener, and back key handling.

- **MainTabDelegate.kt (139 lines)**  
  Manages tab opening, closing, saving, restoring, and switching.

- **MainWebViewDelegate.kt (144 lines)**  
  Responsible for WebView creation, settings configuration, dark mode, user agent, desktop mode, and search engine URLs.

- **MainScrollDelegate.kt (131 lines)**  
  Handles bar animations, scroll tracking, and swipe refresh behavior.

- **MainUiDelegate.kt (264 lines)**  
  Manages the address bar, navigation buttons, popup menu, and overall UI updates.

- **MainFullscreenDelegate.kt (78 lines)**  
  Handles entering and exiting fullscreen mode.

- **MainFileChooserDelegate.kt (101 lines)**  
  Manages file selection and camera chooser functionality.

This change was made because `MainActivity.kt` had grown to 1092 lines, making it difficult to maintain and manage.

---

# v1.0.1

## ✨ New Features

### 📑 Bookmarks
- Save any page with a single tap from the navigation bar bookmark button  
- Live-updating bookmark icon reflecting current page state  
- Dedicated Bookmarks screen to view, open, and delete saved pages  
- Bookmarks accessible from the ⋮ menu  
- All bookmarks stored locally (no sync or upload)

### 📤 Media & Upload Support
- Upload support for images, videos, audio, and recordings  

### 🖥️ Look & Feel & UI Enhancements
- New **Look & Feel** section in Settings  
- WebView Dark Mode support for easier night browsing  
- Scroll-hide toolbar & navigation bar (auto hide/show on scroll)  
- Pull-to-refresh automatically disabled while bars are hidden  

### 🌐 Browser Behavior & Navigation
- Default browser selection added (Setup + General settings)  
- “Open in ___” option (grayed out if no compatible app exists)  
- Improved intent handling:
  - Better detection of supported apps  
  - Prompt to choose between external app or in-app browsing  

### ⬇️ Updates & System Tools
- In-app updater with progress dialog (no browser redirect)  
- “View Changelog” option in update settings  
- Skip update checks on mobile data or metered connections  
- Crash log viewer redesigned into dialog UI  
- Terms of Service / Privacy Policy now open in dialogs instead of browser  

---

## 🔄 Improvements

### 🌐 Web & Browsing
- Address bar updates in real time (including redirects & SPA routing)  
- Full URL display (protocol + full path)  
- Improved desktop mode via JavaScript injection for compatibility  
- SwipeRefreshLayout disabled on YouTube Shorts to fix refresh issues  

### 📚 UI & Architecture
- Settings reorganization:
  - Appearance moved to **Look & Feel**
  - Search engine moved to **General**
  - Removed separate search engine screen  
- Reworked `strings.xml` for readability  
- Markwon integrated for Markdown rendering and credited in About page  
- About page updates:
  - Author link → `linktr.ee/jhaiian`  
  - Updated contact system (email instead of PayPal)  
  - Added Contributors section  

### 📄 Documentation
- Updated README with new screenshots and features  
- Updated Privacy Policy (uploads + permissions + bookmarks)  
- Updated CONTRIBUTING.md for new structure  

---

## 🐛 Fixes
- Fixed download list resetting when app closes  
- Fixed duplicate file numbering display issues  
- Fixed incorrect download toast file numbering  
- Fixed missing strings in `strings.xml`  
- Fixed visible dot on loading progress bar  
- Fixed YouTube Shorts refresh issue  

---

## ⚙️ Dependencies & Platform
- `compileSdk` / `targetSdk` upgraded: 34 → 36  
- `androidx.core:core-ktx`: 1.12.0 → 1.16.0  
- `androidx.appcompat:appcompat`: 1.6.1 → 1.7.0  
- `com.google.android.material:material`: 1.11.0 → 1.12.0  
- `androidx.webkit:webkit`: 1.10.0 → 1.13.0  

---

## 🔁 CI/CD & Build System
- Auto version bump on tag push (`versionName` & `versionCode`)  
- Release manifest now includes `versionCode`  
- Automatic deletion of old draft releases per tag  
- GitHub Actions now uses `GIT_USERNAME` and `GIT_EMAIL` secrets  
- Added `FORCE_JAVASCRIPT_ACTIONS_TO_NODE24` for Actions compatibility  

---

## 🧱 Internal Changes
- Full package restructure:

---

## 🙏 Credits
- **Vonjooo** — improvements to `release.yml` ([#1](https://github.com/jhaiian/Clint-Browser/pull/1))  
- **snashyturner** — reported APK install issue in Downloads ([#2](https://github.com/jhaiian/Clint-Browser/issues/2))

---

# v1.0.1-beta-2

## ✨ Added
- Upload support for image files, video, audio, and recordings.  
- **“Hide Status Bar”** option in **Settings → General** (full screen browsing, off by default).  
- **“Skip update check on launch when on mobile data or a metered connection”** option to reduce data usage.  
- **“Open in ___”** option (grayed out if no app is available).  
- **“View Changelog”** option in the update settings to view the full app changelog.  
- New **“Look & Feel”** section in Settings.  
- **WebView Dark Mode** support for easier night-time browsing.  
- **Default Browser selection** added in **General settings** and **Setup activity**.  

## 🔄 Changed / Improved
- The updater now installs updates directly in-app with a progress dialog instead of opening the browser.  
- All Markdown files now use **Markwon** for formatting.  
- Markwon is now credited on the About page.  
- Settings reorganization:
  - Moved general appearance settings to **Look & Feel**.  
  - Moved the search engine selector to **General**.  
  - Removed the separate search engine settings screen.  
- Terms of Service, Privacy Policy, and Policy viewer now open in a dialog instead of the browser.  
- Crash log viewer now uses a dialog with the same style as ToS and Privacy Policy.  
- Improved intent support:
  - Fixed cases where supported apps were not detected.  
  - Added prompt to choose between opening an external app or continuing in-app.  
- Improved desktop mode by injecting JavaScript for better site compatibility.  
- Reworked some strings in `strings.xml` for better readability.  
- Updated the Privacy Policy to reflect new permissions and uploads.  
- Updated `CONTRIBUTING.md` to reflect the new project structure.  
- Updated **README.md** to reflect all new features and replace all screenshots.  

## 🐛 Fixed
- Page refresh issues on YouTube Shorts (SwipeRefreshLayout is now disabled on Shorts).  
- Download list being deleted when the app is closed.  
- Incorrect display in the download list when duplicate file numbers are added.  
- Download toast not displaying the correct file number for duplicates.  
- Some missing strings in `strings.xml`.  
- Visible dot appearing on the right side of the webpage loading progress bar.

---

## v1.0.1-beta-1

### New Features

#### Bookmarks
- Save any page with a single tap from the bookmark button in the navigation bar
- Bookmark icon updates live to reflect the saved state of the current page
- Dedicated Bookmarks screen — view, open, and delete saved pages
- Bookmarks accessible from the ⋮ menu
- All bookmarks stored locally on device — never synced or uploaded

#### Scroll-Hide Toolbar & Navigation Bar
- Toolbar and navigation bar automatically slide away when scrolling down, and return when scrolling up
- Smooth height-based animation — WebView resizes in sync, no content is hidden
- Pull-to-refresh is automatically disabled while bars are hidden to prevent accidental refresh
- Toggled from Settings → General → Hide bars when scrolling (enabled by default)

#### General Settings
- New General section added to Settings
- Houses the scroll-hide behavior toggle

#### Permissions
- Added `REQUEST_INSTALL_PACKAGES` — used to install APK files downloaded through the browser and to apply in-app updates. Installation always requires explicit user confirmation.

### Improvements

- **Address bar now updates in real time** — URL reflects redirects and SPA route changes as they happen, not just on page start and finish
- **Address bar displays the full URL** — protocol and full path shown as-is

### Dependencies

- Raised `compileSdk` and `targetSdk` from 34 to 36
- `androidx.core:core-ktx` 1.12.0 → 1.16.0
- `androidx.appcompat:appcompat` 1.6.1 → 1.7.0
- `com.google.android.material:material` 1.11.0 → 1.12.0
- `androidx.webkit:webkit` 1.10.0 → 1.13.0

### CI/CD

- `release.yml` now automatically bumps `versionName` and `versionCode` in `build.gradle` when a tag is pushed and commits the change back to `main`
- `release.yml` now writes `versionCode` into the update manifest alongside `version`
- Draft releases for the same tag are automatically deleted before a new release is created
- Manifest commit now uses `GIT_USERNAME` and `GIT_EMAIL` secrets instead of the generic `github-actions[bot]` identity
- Added `FORCE_JAVASCRIPT_ACTIONS_TO_NODE24` environment variable for Actions compatibility

### Internal

- Full package restructure — all source files reorganised into `activities/`, `bookmarks/`, `crash/`, `downloads/`, `network/`, `settings/`, `tabs/`, `update/`, and `webview/` packages

### Documentation

- Privacy Policy updated to cover the bookmark system and the `REQUEST_INSTALL_PACKAGES` permission
- README updated with screenshots, beta version badge, and corrected release tag links
- Contributing.md project structure updated to reflect the new package layout

### About Page

- Author link now points to `linktr.ee/jhaiian` instead of `github.com/jhaiian`
- Author hypertext label updated to `jhaiian`
- PayPal donate link replaced with a dedicated Contact section using the email address
- New Contributors section added — links to `Contributors.md` on GitHub
- Email intent subject line changed from `"Clint Browser Support"` to `"Clint Browser"`

### Credits

- **Vonjooo** — improvements to `release.yml` ([#1](https://github.com/jhaiian/Clint-Browser/pull/1))
- **snashyturner** — reported unable to install APK from Downloads ([#2](https://github.com/jhaiian/Clint-Browser/issues/2))

---

## v1.0.0 — First Release

### Browser Core
- WebView-based browsing with full tab management
- Multi-tab support with tab switcher
- Incognito mode with no cookies, cache, or history saved
- Address bar with select-all on focus for easy URL replacement
- Back, forward, refresh, and home navigation
- Pull-to-refresh support
- Desktop Mode toggle via the ⋮ menu
- Intent support — websites can open installed apps (e.g. YouTube, Spotify)
- Full screen video and media support

### Privacy & Security
- Tracker and analytics domain blocking at the network level
- Third-party cookie blocking
- Generic User-Agent to reduce fingerprinting
- DNS over HTTPS (DoH) with four modes: Off, Default, Increased, Max
- DoH provider choice: Cloudflare or Quad9
- SSL error enforcement — invalid certificates are always rejected
- Incognito tabs fully isolated from normal session data

### Search
- Default search engine selection: DuckDuckGo, Brave Search, or Google
- Google privacy warning shown when switching to Google
- Search engine changeable at any time from settings

### Downloads
- Custom download engine built on OkHttp — no system DownloadManager
- Real-time download progress screen with percentage and file size
- Cancel downloads in-app or from the notification
- Open completed files directly from the downloads screen or notification
- Duplicate filename handling — auto-renames to avoid overwrites

### UI & Experience
- Dark purple theme throughout
- Custom popup menu replacing the system overflow menu
- Adaptive launcher icon with black background
- Full screen support for video playback

### Updates
- In-app update checker for Stable and Beta channels
- Architecture-aware download links (arm64-v8a, armeabi-v7a, x86, x86_64, universal)
- Check for updates on launch (optional)
- Beta enrolment with channel description

### Setup & Onboarding
- First-launch setup wizard: Privacy Policy & Terms consent, search engine selection, and DoH configuration
- Privacy Policy and Terms of Service linked to GitHub — always up to date

### About
- App version, architecture, and build info
- Links to GitHub repository, Privacy Policy, Terms of Service, Discord community, Ko-fi, and PayPal
