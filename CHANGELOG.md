# Changelog

## [Unreleased]

### General
- Added an option to scan only monitored folders on startup, and added the startup scan options to the web interface

### Dependencies
- Bump `@mantine/core` from 9.8.2 to 9.9.1 ([#6618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6618))
- Bump `@mantine/dropzone` from 9.8.2 to 9.9.1 ([#6618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6618))
- Bump `@mantine/form` from 9.8.2 to 9.9.1 ([#6618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6618))
- Bump `@mantine/hooks` from 9.8.2 to 9.9.1 ([#6618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6618))
- Bump `@mantine/modals` from 9.8.2 to 9.9.1 ([#6618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6618))
- Bump `@mantine/notifications` from 9.8.2 to 9.9.1 ([#6618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6618))
- Bump `axios` from 1.22.0 to 1.23.0 ([#6619](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6619))
- Bump `ch.qos.logback:logback-classic` from 1.6.7 to 1.6.10 ([#6617](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6617))
- Bump `ch.qos.logback:logback-core` from 1.6.7 to 1.6.10 ([#6617](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6617))
- Bump `com.github.junrar:junrar` from 7.6.1 to 8.1.2 ([#6484](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6484))
- Bump `com.github.junrar:junrar` from 7.6.1 to 8.1.2 ([#6484](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6484))
- Bump `org.junit.platform:junit-platform-launcher` from 6.1.2 to 6.1.3 ([#6616](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6616))

## [15.11.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.11.0...15.11.1) (2026-12-27)

### General
- Fix FFmpeg encoding a second video stream when filters are used (#6563) (thanks, @jkl16!)
- Fix transcoding with framerates other than 23.976fps via MEncoder (#6578) (thanks, @jkl16!)
- Fix web player support on iPhone (#6553) (thanks, @quatrecentdouze!)
- Fix web player changing page on reload (#6560) (thanks, @searchformyusername!)
- Fix unused transcoding sessions being started during browsing (#6530) (thanks, @shivam-modi!)
- Fix invalid timestamps being sent sometimes (thanks, @emincan2000!)
- Fix frozen server in rare situations (#6528) (thanks, @quatrecentdouze!)
- Fix tsMuxeR in macOS ARM builds (#5696)
- Fix green bars when MEncoder transcodes 10-bit video (#6590) (thanks, @jkl16!)
- Fix renderer detection, searches and uppercase file extensions when the language is Turkish (thanks, @fatihuzuntas!)

### Security
- Fix GHSA-8g6f-7ph6-v52v: CWE-862 (Missing Authorization) and CWE-639 (Authorization Bypass Through User-Controlled Key) (thanks for reporting, @Liam-G!)
- Fix GHSA-m24j-rpwx-x9qw: CWE-287 (Improper Authentication) (thanks for reporting, @uc12!)
- Fix GHSA-j6cp-c5j4-mq23: CWE-287 (Improper Authenticationº and CWE-326 (Inadequate Encryption Strength) (thanks for reporting, arpitjain099!)

### Media players
- Fix recognition of VLC for iOS
- Fix transcoded video on Samsung 2019+ TVs (#6582) (thanks, @jkl16!)

### Translation updates via Crowdin
- Russian (64%) (thanks, Vlad X!)
- Swedish (99%) (thanks, Jonatan Nyberg!)

### Dependencies
- Bump `@types/lodash` from 4.17.27 to 4.17.28
- Bump `@playwright/test` from 1.65.1 to 1.66.0 ([#6600](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6600))
- Bump `awalsh128/cache-apt-pkgs-action` from 2.0.0 to 2.1.0 ([#6596](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6596))
- Bump `axios` from 1.21.1 to 1.22.0 ([#6572](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6572))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.15 to 12.1.16 ([#6595](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6595))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.15 to 12.1.16 ([#6595](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6595))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.15 to 12.1.16 ([#6595](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6595))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.15 to 12.1.16 ([#6595](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6595))

## [16.0.0-b2](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/16.0.0-b1...16.0.0-b2) (2026-12-06)

### General
- Added UPnP search for web radio in AudioAddict and server playlists by class and station name
- Made album art filenames configurable via the folder_thumbnail_names config option
- Added UseRendererProfileForBrowsing config option for when authentication is disabled in 3-box setup
- Added resource variant support, which offers Original and supported fixed-format resources for audio and video files and web streams
- Added support for transcoding to OGG (Vorbis) or FLAC audio
- Fixed copying web streams between M3U playlists via UPnP, preserving their title and playlist metadata
- Added `#DBIDRESOURCE:` entries to local M3U playlists for virtual library resources such as MusicBrainz and Discogs albums
- Fixed playlist prioritization
- Increased speed of metadata API lookups
- Improved validation of metadata API lookups
- Added gradual stepoff for failed lookup retries
- Fixed parsing of embedded cover art
- Fixed unnecessary transcoding of supported web streams (#6504)
- Fixed YouTube support
- Fixed DLNA seek flags for chunked transcoding, which should improve transcoded video support on some renderers
- All changes from 15.11.0

## [15.11.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.10.0...15.11.0) (2026-12-04)

### General
- Scan newly shared folders in the background (thanks, Rafael Santos!)
- Improved support for 3D videos (thanks, Daniel Ramos!)
- Fixed a media scanner crash while hashing files
- Fixed FFmpeg on macOS pre-10.15 (#6388) (thanks, @elektronen!)
- Fixed file compatibility on some media players
- Increased validation of dependency downloads
- Fixed support for Arabic language
- Leave the original subtitle alone when the cache cannot be written (thanks, Daniel Ramos!)
- Fixed parsing of embedded cover art
- Fixed the web UI not working after disabling authentication (thanks, Michał Fox!)

### Media players
- Added recognition of the Flat Headset renderer (thanks, Daniel Ramos!)
- Improved support for 4K vertical video on VLC for iOS and macOS

### Translation updates via Crowdin
- Fixed broken Greek translations
- Chinese (Simplified) (54%) (thanks, ayiii!)
- Dutch (100%) (thanks, Lefteye!)
- English (United Kingdom) (46%) (thanks, Andi Chandler!)
- French (100%) (thanks, Fredo1650!)
- Slovak (100%)

### Dependencies
- Migrated to NPM from Yarn
- Bump `@playwright/test` from 1.64.1 to 1.65.1 ([#6500](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6500))
- Bump `@tabler/icons-react` from 3.49.0 to 3.53.0 ([#6516](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6516))
- Bump `@types/lodash` from 4.17.26 to 4.17.27 ([#6448](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6448))
- Bump `awalsh128/cache-apt-pkgs-action` from 1.6.3 to 2.0.0
- Bump `axios` from 1.20.0 to 1.21.1
- Bump `cross-spawn` from 7.0.6 to 7.1.2
- Bump `com.github.oshi:oshi-core` from 7.7.1 to 7.7.2
- Bump `eslint-plugin-react-refresh` from 0.5.7 to 0.5.8 ([#6517](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6517))
- Bump `follow-redirects` from 1.16.1 to 1.16.2 ([#6447](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6447))
- Bump `jetty` from 12.1.14 to 12.1.15
- Bump `logback` from 1.6.5 to 1.6.7
- Bump `Node.js` from 22.15.0 to 22.23.5
- Bump `org.slf4j:slf4j-api` from 2.0.18 to 2.0.20
- Bump `react-router` from 7.18.4 to 7.18.7 ([#6519](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6519))
- Bump `typescript-eslint` from 8.71.1 to 8.72.2 ([#6449](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6449))
- Bump `vite` from 7.3.7 to 7.3.8 ([#6488](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6488))

## [16.0.0-b1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.10.0...16.0.0-b1) (2026-11-14)

### BREAKING CHANGES
- We no longer support x86 (32-bit) architecture. This means we are losing the following 4 releases: Linux ARMel, Linux ARMhf, Linux x86, and Windows x86.

### General
- For a more detailed and readable list of changes in v16, see our docs at https://support.universalmediaserver.com/next/whats-new-in-v16#overview
- Added a **Continue Watching** folder to the Media Library. It shows all videos that are in progress, as well as the next episodes for in-progress TV series, ordered by most recently watched

  ![a video thumbnail for Continue Watching](./changelog-images/16.0.0-continue-watching.gif)
- Added support for **[DI.fm (AudioAddict)](https://www.di.fm/) Events and Playlists**

	[![a video thumbnail for DI.fm support](./changelog-images/16.0.0-difm.png)](https://github.com/user-attachments/assets/61d680d0-911b-4cd6-a564-cffc51b05e83)
- Added support for **3-box configuration**
- Added **[RadioBrowser](https://www.radio-browser.info/)** support for finding and adding radio stations to server side playlists. Search supports:
	- station name
	- country 
	- language
	- genre

	[![a video thumbnail for RadioBrowser support](./changelog-images/16.0.0-radiobrowser.png)](https://github.com/user-attachments/assets/38193429-f478-4284-aa67-de2fd5a3da6e)
- Added support for **liking/rating** for all media types (like videos, playlists, folders, etc.) via renderers and media players (before, it was only available for audio)

	[![a video thumbnail for liking and rating support](./changelog-images/16.0.0-like.png)](https://github.com/user-attachments/assets/f6c6085c-dbf0-491b-afd3-ef7bc490caaa)
- Added support for **updating album art** for all media types (like videos, playlists, folders, etc.) via renderers and media players (before, it was only available for audio)

	[![a video thumbnail for updating album art](./changelog-images/16.0.0-album-art.png)](https://github.com/user-attachments/assets/5f5739b2-77da-43d3-b7e8-a53cd938cdb8)
- Added support for **Album** and **Person** containers
- Added support for updating renderers about specific files and containers that have changed
- Added support for sending metadata to renderers
- Added support for offering **HLS versions of videos** in renderer configs
- Improved parsing of YouTube streams
- **Portable backup/restore**: ratings_backup stores every entry in up to three flavours, so a rating survives a moved file and a changed mount point. Old backup files cannot be used any more!
- The Ubuntu (default) **Docker release now uses Debian**. Ubuntu is a Debian fork so it shouldn't change much.
- Increased startup performance by **~95%**
- Improved **server responsiveness** while scanning files
- Documented more configuration options in UMS.conf and DefaultRenderer.conf

### Dependencies
- Bump `ESLint` from 9.39.2 to 10.14.0
- Bump `FFmpeg` from 8.1.2 to 9.0.2
- Bump `git-commit-id-plugin` from 9.1.0 to 10.0.1
- Bump `Java Runtime Environment` from 17 to 25
- Bump `Lucene` from 9.12.3 to 10.6.0
- Bump `Mantine` from 8.3.18 to 9.7.4
- Bump `Typescript` from 5.9.3 to 6.0.3
- Bump `Vite` from 7.3.7 to 8.3.5

## [15.10.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.9.0...15.10.0) (2026-10-31)

### General
- Added support for setting custom colors, fonts, and positions for subtitles in the web player
- Enabled media players to automatically detect when videos are 3D, part 2 (thanks, Daniel Ramos!)
- Fixed DivX codec detectio
- Fixed WTV transcoding with missing metadata
- Fixed parsing bugs with MediaInfo
- Fixed detection of some 3D video formats (thanks, Daniel Ramos!)
- Fixed selection of wrong external subtitles in the web player
- Reduced size of distributed packages
- Fixed incorrect logging (thanks, Daniel Ramos!)

### Security
- Harden against XML XXE attacks

### Media players
- Fixed detection of many Sony TVs (thanks, Daniel Ramos!)
- Fixed Xbox 360 transcoding (#6104)

### Translation updates via Crowdin
- Chinese (Simplified) (54%) (thanks, yuanzhoulvACS!)
- Czech (100%)
- Dutch (100%) (thanks, Lefteye!)
- Finnish (70%) (thanks, Esko Gardner!)
- German (74%) (thanks, richie2000-1!)
- Greek (34%) (thanks, Ιάκωβος Ιακωβίδης!)
- Korean (85%) (thanks, VenusGirl!)
- Slovak (48%) (thanks, padi-sk!)
- Turkish (89%) (thanks, Burak Yavuz!)
- Ukrainian (100%) (thanks, Yaroslav Maikovych!)

### Dependencies
- Bump `@playwright/test` from 1.63.0 to 1.64.1
- Bump `@tabler/icons-react` from 3.41.1 to 3.49.0 ([#6386](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6386), [#6392](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6392))
- Bump `@types/lodash` from 4.17.25 to 4.17.26 ([#6434](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6434))
- Bump `axios` from 1.18.1 to 1.20.0
- Bump `ch.qos.logback:logback-classic` from 1.6.3 to 1.6.5 ([#6378](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6378), [#6397](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6397))
- Bump `ch.qos.logback:logback-core` from 1.6.3 to 1.6.5 ([#6378](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6378), [#6397](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6397))
- Bump `com.auth0:java-jwt` from 4.6.0 to 4.6.2
- Bump `com.drewnoakes:metadata-extractor` from 2.20.0 to 2.21.0
- Bump `com.github.oshi:oshi-core` from 7.6.1 to 7.7.1 ([#6396](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6396))
- Bump `com.google.guava:guava` from 33.7.1-jre to 33.7.2-jre
- Bump `com.h2database:h2` from 2.4.240 to 2.5.252
- Bump `com.twelvemonkeys.imageio:imageio-batik` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-bmp` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-core` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-hdr` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-icns` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-iff` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-jpeg` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-metadata` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-pcx` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-pict` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-pnm` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-psd` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-sgi` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-tga` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-tiff` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `com.twelvemonkeys.imageio:imageio-webp` from 3.15.2 to 3.15.3 ([#6399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6399))
- Bump `commons-codec:commons-codec` from 1.22.1 to 1.23.0 ([#6395](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6395))
- Bump `eslint-plugin-react-refresh` from 0.5.2 to 0.5.7 ([#6384](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6384))
- Bump `follow-redirects` from 1.16.0 to 1.16.1
- Bump `org.apache.commons:commons-collections4` from 4.5.0 to 4.6.0 ([#6380](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6380))
- Bump `org.apache.maven.plugins:maven-shade-plugin` from 3.6.0 to 3.6.2 ([#6408](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6408))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.5.6 to 3.6.0 ([#6379](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6379))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.13 to 12.1.14 ([#6398](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6398))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.13 to 12.1.14 ([#6398](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6398))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.13 to 12.1.14 ([#6398](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6398))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.13 to 12.1.14 ([#6398](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6398))
- Bump `react-router` from 7.18.2 to 7.18.4 ([#6385](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6385))
- Bump `source-map-js` from 1.2.1 to 1.2.2 ([#6405](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6405))
- Bump `typescript-eslint` from 8.57.1 to 8.71.1 ([#6393](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6393))
- Bump `undici` from 8.10.2 to 8.12.2
- Bump `vite` from 7.3.6 to 7.3.7 ([#6414](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6414))

## [15.9.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.8.2...15.9.0) (2026-10-05)

### General
- Enable media players to automatically detect when videos are 3D (thanks, Daniel Ramos!)
- Improved size and position of subtitles hardcoded with FFmpeg
- Added log level setting to web UI (#6212) (thanks, Eyaaa.blg!)
- Fixed debugging in VS Code
- Fixed endless retries when server is not connected to the internet
- Fixed all compatible options not always visible in #--TRANSCODE--# folders
- Fixed external subtitle track selection when hardcoding subtitles with FFmpeg
- Fixed over 13 theoretical security vulnerabilities in dependencies
- Only warm up fontconfig caches for engines that are active (thanks, Alex!)
- Fixed long wait times and broken playback after seeking or playing Resume files (thanks, Alex!)
- Fixed resume entries only working until program restarts

### Media players
- Improved support for Philips TVs (thanks, Alex!)
- Improved support for Sony TVs from 2011 to current (thanks, Daniel Ramos!)

### Translation updates via Crowdin
- Ukrainian (99%) (thanks, Yaroslav Maikovych!)

### Dependencies
- Bump `@playwright/test` from 1.58.2 to 1.63.0 ([#6367](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6367))
- Bump `com.github.eirslett:frontend-maven-plugin` from 2.0.1 to 2.0.2 ([#6359](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6359))
- Bump `com.github.junrar:junrar` from 7.6.0 to 7.6.1 ([#6328](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6328))
- Bump `com.github.oshi:oshi-core` from 7.4.2 to 7.6.1 ([#6360](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6360))
- Bump `com.google.guava:guava` from 33.6.0-jre to 33.7.1-jre ([#6340](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6340))
- Bump `com.twelvemonkeys.imageio:imageio-*` from 3.14.0 to 3.15.2 ([#6322](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6322), [#6338](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6338), [#6358](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6358))
- Bump `commons-codec:commons-codec` from 1.22.0 to 1.22.1 ([#6315](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6315))
- Bump `Java Runtime Environment` from 17.0.19 to 17.0.20.1
- Bump `jna-version` from 5.18.1 to 5.19.1 ([#6316](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6316))
- Bump `js-yaml` from 4.3.1 to 4.3.2 ([#6318](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6318))
- Bump `org.apache.maven.plugins:maven-compiler-plugin` from 3.15.0 to 3.16.0 ([#6314](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6314))
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.6.3 to 3.6.4 ([#6361](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6361))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.12 to 12.1.13 ([#6321](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6321))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.12 to 12.1.13 ([#6321](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6321))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.12 to 12.1.13 ([#6321](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6321))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.12 to 12.1.13 ([#6321](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6321))
- Bump `Vite` from 7.3.5 to 7.3.6
- Bump `Yarn` from 4.13.0 to 4.18.0
- Bump all subdependencies

## [15.8.2](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.8.1...15.8.2) (2026-09-08)

### General
- Fixed slow browsing since 15.8.0
- Fixed DVD ISO browsing
- Fixed broken browsing of parent when new folder is added

### Translation updates via Crowdin
- Russian (100%) (thanks, vanapro1!)

### Dependencies
- Bump `@humanfs/node` from 0.16.6 to 0.16.8 ([#6309](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6309))
- Bump `@xmldom/xmldom` from 0.8.13 to 0.8.15 ([#6313](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6313))
- Bump `actions/setup-java` from 5 to 6 ([#6306](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6306))
- Bump `browserslist` from 4.25.1 to 4.28.9 ([#6312](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6312))
- Bump `ch.qos.logback:logback-classic` from 1.6.1 to 1.6.3 ([#6301](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6301))
- Bump `ch.qos.logback:logback-core` from 1.6.1 to 1.6.3 ([#6301](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6301))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.11 to 12.1.12 ([#6298](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6298))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.11 to 12.1.12 ([#6298](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6298))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.11 to 12.1.12 ([#6298](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6298))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.11 to 12.1.12 ([#6298](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6298))
- Bump `org.jsoup:jsoup` from 1.23.1 to 1.23.2 ([#6308](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6308))
- Bump `org.junit.jupiter:junit-jupiter-api` from 6.1.2 to 6.1.3 ([#6300](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6300))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 6.1.2 to 6.1.3 ([#6300](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6300))

## [15.8.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.8.0...15.8.1) (2026-08-23)

### General
- Fixed folder.jpg not being used as default thumbnail for video files (#1440) (thanks, @mmustafasenoglu!)
- Fixed startup on Linux with JDK 21+
- Improved security of Windows installer (thanks, @pl4nty!)

### Translation updates via Crowdin
- Dutch (100%) (thanks, Lefteye!)
- English (United Kingdom) (71%) (thanks, Andi Chandler!)
- Finnish (70%) (thanks, Esko Gardner!)
- Slovak (48%) (thanks, padi-sk!)

### Dependencies
- Bump `@types/lodash` from 4.17.24 to 4.17.25 ([#6290](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6290))
- Bump `@types/react` from 19.2.17 to 19.2.18 ([#6283](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6283))
- Bump `actions/setup-node` from 6 to 7 ([#6248](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6248))
- Bump `actions/setup-node` from 6 to 7 ([#6248](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6248))
- Bump `axios` from 1.16.0 to 1.18.1 ([#6249](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6249))
- Bump `brace-expansion` from 1.1.14 to 1.1.18 ([#6256](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6256), [#6271](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6271))
- Bump `ch.qos.logback:logback-classic` from 1.5.38 to 1.6.1 ([#6275](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6275))
- Bump `ch.qos.logback:logback-core` from 1.5.38 to 1.6.1 ([#6275](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6275))
- Bump `com.auth0:java-jwt` from 4.5.2 to 4.6.0 ([#6251](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6251))
- Bump `com.github.oshi:oshi-core` from 7.3.2 to 7.4.2 ([#6276](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6276))
- Bump `com.twelvemonkeys.imageio:imageio-batik` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-bmp` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-core` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-hdr` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-icns` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-iff` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-jpeg` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-metadata` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-pcx` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-pict` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-pnm` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-psd` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-sgi` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-tga` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-tiff` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `com.twelvemonkeys.imageio:imageio-webp` from 3.13.1 to 3.14.0 ([#6265](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6265))
- Bump `commons-logging:commons-logging` from 1.3.6 to 1.4.0 ([#6277](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6277))
- Bump `de.sfuhrm:radiobrowser4j` from 3.3.1 to 3.4.0 ([#6250](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6250))
- Bump `js-yaml` from 4.2.0 to 4.3.1 ([#6272](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6272))
- Bump `NSIS` from 3.11 to 3.12
- Bump `org.eclipse.jetty:jetty-client` from 12.1.10 to 12.1.11 ([#6247](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6247))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.10 to 12.1.11 ([#6247](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6247))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.10 to 12.1.11 ([#6247](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6247))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.10 to 12.1.11 ([#6247](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6247))
- Bump `org.jsoup:jsoup` from 1.22.2 to 1.23.1 ([#6285](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6285))
- Bump `org.junit.jupiter:junit-jupiter-api` from 6.1.1 to 6.1.2 ([#6264](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6264))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 6.1.1 to 6.1.2 ([#6264](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6264))
- Bump `postcss` from 8.5.14 to 8.5.25 ([#6266](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6266))
- Bump `react-dom` from 19.2.7 to 19.2.8 ([#6283](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6283))
- Bump `react` from 19.2.7 to 19.2.8 ([#6283](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6283))
- Bump `tar` from 7.5.16 to 7.5.22 ([#6258](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6258), [#6267](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6267))
- Removed Apache commons-lang v2

## [15.8.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.7.0...15.8.0) (2026-07-15)

### General
- Added feature to backup and restore personal data including fully played statuses, bookmarks, playback positions and play counts
- Added feature to delete thumbnails to allow them to be recreated
- Improved design of the Tools section

  ![a screenshot showing the backups and delete thumbnail features, and Tools section redesign](./changelog-images/15.8.0-tools-before-after.png)
- Improved speed of file hashing
- Improved video filename parsing
- Fixed advanced filtering via UPnP (#6183)

### Media players
- Added LG TV support for FLAC audio in videos and audio files
- Added support for nextCP/2

### Translation updates via Crowdin
- Arabic (37%) (thanks, waleed abdullwahed!)
- Czech (100%)
- Finnish (66%) (thanks, Esko Gardner!)
- French (100%) (thanks, Fredo1650!)
- Polish (67%) (thanks, hexhyperion!)
- Slovak (43%)
- Turkish (95%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@babel/core` from 7.28.5 to 7.29.7 ([#6208](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6208))
- Bump `@types/react` from 19.2.14 to 19.2.17 ([#6227](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6227))
- Bump `actions/cache` from 5 to 6 ([#6217](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6217))
- Bump `actions/checkout` from 6 to 7 ([#6216](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6216))
- Bump `ch.qos.logback:logback-classic` from 1.5.32 to 1.5.38 ([#6179](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6179), [#6226](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6226))
- Bump `ch.qos.logback:logback-core` from 1.5.32 to 1.5.38 ([#6179](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6179), [#6226](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6226))
- Bump `com.auth0:java-jwt` from 4.5.1 to 4.5.2 ([#6221](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6221))
- Bump `com.github.eirslett:frontend-maven-plugin` from 2.0.0 to 2.0.1 ([#6222](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6222))
- Bump `com.github.oshi:oshi-core` from 7.1.0 to 7.3.2 ([#6189](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6189), [#6205](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6205), [#6239](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6239))
- Bump `com.google.code.gson:gson` from 2.13.2 to 2.14.0 ([#6188](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6188))
- Bump `com.sun.xml.bind:jaxb-impl` from 4.0.6 to 4.0.9 ([#6180](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6180))
- Bump `com.zaxxer:HikariCP` from 7.0.2 to 7.1.0 ([#6230](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6230))
- Bump `esbuild` from 0.27.2 to 0.27.7 ([#6202](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6202))
- Bump `eslint-plugin-react-hooks` from 7.0.1 to 7.1.1 ([#6219](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6219))
- Bump `FFmpeg` from 8.1 to 8.1.2
- Bump `form-data` from 4.0.5 to 4.0.6 ([#6209](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6209))
- Bump `Java Runtime Environment` from 17.0.18 to 17.0.19
- Bump `js-yaml` from 4.1.1 to 4.2.0 ([#6210](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6210))
- Bump `org.apache.maven.plugins:maven-enforcer-plugin` from 3.6.2 to 3.6.3 ([#6198](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6198))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.5.5 to 3.5.6 ([#6190](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6190))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.9 to 12.1.10 ([#6196](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6196))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.9 to 12.1.10 ([#6196](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6196))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.9 to 12.1.10 ([#6196](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6196))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.9 to 12.1.10 ([#6196](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6196))
- Bump `org.junit.jupiter:junit-jupiter-api` from 6.0.3 to 6.1.1 ([#6178](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6178), [#6238](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6238))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 6.0.3 to 6.1.1 ([#6178](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6178), [#6238](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6238))
- Bump `org.slf4j:slf4j-api` from 2.0.17 to 2.0.18 ([#6197](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6197))
- Bump `react-dom` from 19.2.4 to 19.2.7 ([#6218](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6218))
- Bump `react-router-dom` from 7.13.1 to 7.18.0 ([#6231](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6231))
- Bump `react` from 19.2.4 to 19.2.7 ([#6218](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6218))
- Bump `tar` from 7.5.11 to 7.5.16 ([#6211](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6211))
- Bump `vite` from 7.3.2 to 7.3.5 ([#6206](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6206))

## [15.7.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.6.0...15.7.0) (2026-06-02)

### General
- Added support for webp thumbnail images, see the Knowledge Base article https://support.universalmediaserver.com/guides/how-to-add-artwork
- Added option to flatten folder structure to files only (thanks, @kibermaks!)
- Added Lucene search capabilities for audio files
- Added automatic thumbnails for Internet playlists
- Update album art when it is changed on the drive
- Fixed audio tracks database update failing
- Fixed letters in episode numbers (e.g. S01E01a) breaking browsing of the parent directory (thanks, @callmepri2003!)
- Fixed phrasing in attachment instructions (thanks, @sohamsharmadev-svg!)
- Fixed development workflow on Windows, see the Knowledge Base article https://support.universalmediaserver.com/development/

### Translation updates via Crowdin
- Chinese Simplified (58%) (thanks, 橙子!)
- Dutch (100%) (thanks, Lefteye!)
- German (81%) (thanks, Frank Peters!)
- Korean (88%) (thanks, VenusGirl!)
- Turkish (94%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `axios` from 1.15.2 to 1.16.0 ([#6176](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6176))
- Bump `com.github.junrar:junrar` from 7.5.10 to 7.6.0 ([#6169](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6169))
- Bump `com.github.oshi:oshi-core` from 6.11.1 to 7.1.0 ([#6168](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6168))
- Bump `com.sun.xml.bind:jaxb-impl` from 4.0.6 to 4.0.9 ([#6180](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6180))
- Bump `commons-beanutils:commons-beanutils` from 1.9.4 to 1.11.0 ([#6162](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6162))
- Bump `commons-codec:commons-codec` from 1.21.0 to 1.22.0 ([#6135](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6135))
- Bump `commons-io:commons-io` from 2.21.0 to 2.22.0 ([#6134](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6134))
- Bump `de.sfuhrm:radiobrowser4j` from 3.3.0 to 3.3.1 ([#6144](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6144))
- Bump `MediaInfo` from 25.10 to 26.05
- Bump `minimatch` from 10.2.4 to 10.2.5 ([#6165](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6165))
- Bump `org.apache.commons:commons-configuration2` from 1.10 to 2.15.1 ([#6170](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6170))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.8 to 12.1.9 ([#6167](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6167))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.8 to 12.1.9 ([#6167](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6167))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.8 to 12.1.9 ([#6167](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6167))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.8 to 12.1.9 ([#6167](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6167))
- Bump `org.jsoup:jsoup` from 1.22.1 to 1.22.2 ([#6136](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6136))
- Bump `postcss` from 8.5.6 to 8.5.14 ([#6151](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6151))

## [15.6.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.5.0...15.6.0) (2026-04-24)

### General
- Added Discogs integration for audio metadata and UPnP
- Added new options for DNS resolution handling (thanks, @henry701 Henrique Campos!)
- Added a loading indicator to the Shared Content area on the web settings (#6037)
- Improved detection of sample videos
- Improved stability of speed test (thanks, @henry701 Henrique Campos!)
- Fixed support for servers with no Internet access (#6047) (thanks, @henry701 Henrique Campos!)
- Fixed wrong Linux yt-dlp binary being packaged (#6011) (thanks, @Pro-pra!)
- Fixed API lookups happening for TV series when episode lookup fails, even if the series metadata is already in the local database (#6080)
- Fixed JDK being used in Docker image instead of JRE (#6089) (thanks, @mvanhorn Matt Van Horn!)
- Fixed editing a video feed on the web settings erases the URL (#6046) (thanks, @serinekjo kjo!)
- Fixed docs for FFmpeg GPU support (thanks, @Harshit-dell Harshit Kumar Sahu!)

### Translation updates via Crowdin
- Dutch (97%) (thanks, Lefteye!)
- English (United Kingdom) (80%) (thanks, Andi Chandler!)
- Italian (63%) (thanks, parduz!)
- Portuguese (Brazilian) (67%) (thanks, Henrique Campos!)

### Dependencies
- Bump `@mantine/core` from 8.3.15 to 8.3.18 ([#6059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6059), [#6075](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6075), [#6083](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6083))
- Bump `@mantine/dropzone` from 8.3.15 to 8.3.18 ([#6059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6059), [#6075](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6075), [#6083](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6083))
- Bump `@mantine/form` from 8.3.15 to 8.3.18 ([#6059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6059), [#6075](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6075), [#6083](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6083))
- Bump `@mantine/hooks` from 8.3.15 to 8.3.18 ([#6059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6059), [#6075](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6075), [#6083](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6083))
- Bump `@mantine/modals` from 8.3.15 to 8.3.18 ([#6059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6059), [#6075](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6075), [#6083](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6083))
- Bump `@mantine/notifications` from 8.3.15 to 8.3.18 ([#6059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6059), [#6075](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6075), [#6083](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6083))
- Bump `@stylistic/eslint-plugin` from 5.8.0 to 5.10.0 ([#6063](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6063))
- Bump `@tabler/icons-react` from 3.37.1 to 3.41.1 ([#6061](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6061), [#6094](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6094))
- Bump `@types/lodash` from 4.17.23 to 4.17.24 ([#6050](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6050))
- Bump `@xmldom/xmldom` from 0.8.10 to 0.8.13 ([#6098](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6098), [#6125](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6125))
- Bump `actions/upload-artifact` from 6 to 7 ([#6049](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6049))
- Bump `axios` from 1.13.5 to 1.15.0 ([#6077](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6077), [#6111](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6111))
- Bump `brace-expansion` from 1.1.12 to 1.1.14 ([#6092](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6092), [#6110](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6110))
- Bump `com.drewnoakes:metadata-extractor` from 2.19.0 to 2.20.0 ([#6114](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6114))
- Bump `com.github.junrar:junrar` from 7.5.7 to 7.5.10 ([#6042](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6042), [#6122](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6122))
- Bump `com.github.oshi:oshi-core` from 6.10.0 to 6.11.1 ([#6104](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6104), [#6116](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6116))
- Bump `com.google.guava:guava` from 33.5.0-jre to 33.6.0-jre ([#6123](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6123))
- Bump `commons-logging:commons-logging` from 1.3.5 to 1.3.6 ([#6060](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6060))
- Bump `de.sfuhrm:chromecast-java-api-v2` from 0.12.19 to 0.12.20 ([#6052](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6052))
- Bump `dorny/paths-filter` from 3 to 4 ([#6073](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6073))
- Bump `eslint-plugin-react-refresh` from 0.5.0 to 0.5.2 ([#6051](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6051))
- Bump `eslint-plugin-react-refresh` from 0.5.0 to 0.5.2 ([#6051](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6051))
- Bump `FFmpeg` from 8.0.1 to 8.1
- Bump `flatted` from 3.3.3 to 3.4.2 ([#6088](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6088))
- Bump `follow-redirects` from 1.15.11 to 1.16.0 ([#6118](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6118))
- Bump `io.github.git-commit-id:git-commit-id-maven-plugin` from 9.0.2 to 9.1.0 ([#6095](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6095))
- Bump `lodash` from 4.17.23 to 4.18.1 ([#6106](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6106))
- Bump `org.apache.maven.plugins:maven-resources-plugin` from 3.4.0 to 3.5.0 ([#6058](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6058))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.6 to 12.1.8 ([#6057](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6057), [#6102](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6102))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.6 to 12.1.8 ([#6057](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6057), [#6102](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6102))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.6 to 12.1.8 ([#6057](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6057), [#6102](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6102))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.6 to 12.1.8 ([#6057](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6057), [#6102](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6102))
- Bump `picomatch` from 4.0.2 to 4.0.4 ([#6091](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6091))
- Bump `react-router-dom` from 7.13.0 to 7.13.1 ([#6062](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6062))
- Bump `rollup` from 4.50.1 to 4.59.0 ([#6043](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6043))
- Bump `tar` from 7.5.9 to 7.5.11 ([#6055](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6055), [#6067](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6067))
- Bump `typescript-eslint` from 8.56.0 to 8.57.1 ([#6076](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6076), [#6086](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6086))
- Bump `vite` from 7.3.1 to 7.3.2 ([#6105](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6105))
- Bump `yt-dlp` from 2026.02.04 to 2026.03.17

## [15.5.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.4.0...15.5.0) (2026-02-28)

### General
- Added UPnP service for extended functionality and configuration
- Added ARM64 Docker build, alongside the existing x86_64 one
- Added support for subtree (folder) searching via UPnP
- Added relevant dependency changes to the bottom of the General section in the changelog
- Improved filename recognition, allowing more metadata matching and accurate prettifying
- Fixed a database error (#5994)
- Improved performance of searching
- Improved performance while browsing folders with many items
- Fixed transcoded subtitles timing while seeking (#5970)
- Fixed videos being unnecessarily transcoded when they are resumed (#5995)
- Changed the directory enable/disable button to a switch (#5829) (thanks, @NotDari!)

  ![a screenshot showing the change from button to switch](./changelog-images/15.5.0-shared-content-after.png)
- Fixed bugs with deprecated GUI (via Java)
- Fixed memory leaks (via Java)
- Improved performance of UPnP communication (via Jetty)
- Harden against DoS attacks (via React)
- Harden against CSRF and XXS attacks (via React Router)
- Fixed current time display showing 0:00 during seek on the web player (via video.js)
- Fixed calculating time offsets in live streams on the web player (via video.js)
- Fixed YouTube support (via yt-dlp)

### Media players
- Added support for 2026 LG and Samsung TVs

### Translation updates via Crowdin
- Bulgarian (42%) (thanks, Vlckz!)
- Chinese Simplified (65%) (thanks, 杨鑫炜!)
- English (United Kingdom) (60%) (thanks, Andi Chandler!)
- German (99%) (thanks, papioara!)
- Japanese (77%) (thanks, kita77777 and sand gli!)
- Portuguese (81%) (thanks, ikemega!)
- Portuguese (Brazilian) (72%) (thanks, ikemega!)
- Romanian (41%) (thanks, Alex and Jacob02!)
- Spanish (72%) (thanks, Carlos Suárez!)
- Russian (100%) (thanks, vanapro1!)

### Dependencies
- Bump `@mantine/core` from 8.3.11 to 8.3.15 ([#5960](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5960), [#5976](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5976), [#5989](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5989), [#6032](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6032))
- Bump `@mantine/dropzone` from 8.3.11 to 8.3.15 ([#5960](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5960), [#5976](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5976), [#5989](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5989), [#6032](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6032))
- Bump `@mantine/form` from 8.3.11 to 8.3.15 ([#5960](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5960), [#5976](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5976), [#5989](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5989), [#6032](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6032))
- Bump `@mantine/hooks` from 8.3.11 to 8.3.15 ([#5960](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5960), [#5976](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5976), [#5989](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5989), [#6032](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6032))
- Bump `@mantine/modals` from 8.3.11 to 8.3.15 ([#5960](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5960), [#5976](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5976), [#5989](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5989), [#6032](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6032))
- Bump `@mantine/notifications` from 8.3.11 to 8.3.14 ([#5960](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5960), [#5989](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5989))
- Bump `@mantine/notifications` from 8.3.11 to 8.3.15 ([#5960](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5960), [#5976](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5976), [#6032](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6032))
- Bump `@playwright/test` from 1.57.0 to 1.58.2 ([#5992](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5992), [#6005](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6005))
- Bump `@stylistic/eslint-plugin` from 5.6.1 to 5.8.0 ([#5980](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5980), [#6020](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6020))
- Bump `@tabler/icons-react` from 3.36.1 to 3.37.1 ([#6034](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6034))
- Bump `@types/lodash` from 4.17.21 to 4.17.23 ([#5964](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5964))
- Bump `@types/react` from 19.2.7 to 19.2.14 ([#5963](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5963), [#5990](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5990), [#6002](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6002), [#6017](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6017))
- Bump `@vitejs/plugin-react` from 5.1.2 to 5.1.4 ([#6021](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6021))
- Bump `axios` from 1.13.2 to 1.13.5 ([#5978](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5978), [#5993](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5993), [#6006](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6006))
- Bump `ch.qos.logback:logback-classic` from 1.5.23 to 1.5.32 ([#5958](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5958), [#5975](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5975), [#5986](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5986), [#6003](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6003), [#6019](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6019), [#6028](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6028))
- Bump `ch.qos.logback:logback-core` from 1.5.23 to 1.5.32 ([#5958](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5958), [#5975](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5975), [#5986](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5986), [#6003](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6003), [#6019](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6019), [#6028](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6028))
- Bump `com.auth0:java-jwt` from 4.5.0 to 4.5.1 ([#6030](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6030))
- Bump `com.github.oshi:oshi-core` from 6.9.2 to 6.10.0 ([#6007](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6007), [#6033](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6033))
- Bump `com.puppycrawl.tools:checkstyle` from 12.3.0 to 12.3.1 ([#5959](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5959))
- Bump `com.twelvemonkeys.imageio:imageio-batik` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-bmp` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-core` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-hdr` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-icns` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-iff` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-jpeg` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-metadata` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-pcx` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-pict` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-pnm` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-psd` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-sgi` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-tga` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-tiff` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `com.twelvemonkeys.imageio:imageio-webp` from 3.13.0 to 3.13.1 ([#6029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6029))
- Bump `commons-codec:commons-codec` from 1.20.0 to 1.21.0 ([#5988](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5988))
- Bump `de.sfuhrm:radiobrowser4j` from 3.2.1 to 3.3.0 ([#5962](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5962))
- Bump `eslint-plugin-react-refresh` from 0.4.26 to 0.5.0 ([#6004](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6004))
- Bump `Java Runtime Environment` from 17.0.17 to 17.0.18
- Bump `lodash` from 4.17.21 to 4.17.23 ([#5973](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5973))
- Bump `minimatch` from 3.1.2 to 3.1.5 ([#6040](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6040))
- Bump `org.apache.maven.plugins:maven-compiler-plugin` from 3.14.1 to 3.15.0 ([#5987](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5987))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.5.4 to 3.5.5 ([#6031](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6031))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.5 to 12.1.6 ([#5985](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5985))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.5 to 12.1.6 ([#5985](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5985))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.5 to 12.1.6 ([#5985](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5985))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.5 to 12.1.6 ([#5985](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5985))
- Bump `org.junit.jupiter:junit-jupiter-api` from 6.0.1 to 6.0.3 ([#5957](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5957), [#6018](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6018))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 6.0.1 to 6.0.3 ([#5957](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5957), [#6018](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6018))
- Bump `react-dom` from 19.2.3 to 19.2.4 ([#5990](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5990))
- Bump `react-router-dom` from 7.11.0 to 7.13.0 ([#5966](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5966), [#5977](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5977))
- Bump `react` from 19.2.3 to 19.2.4 ([#5990](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5990))
- Bump `tar` from 7.4.3 to 7.5.9 ([#5971](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5971), [#5972](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5972), [#5984](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5984), [#6026](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6026))
- Bump `typescript-eslint` from 8.52.0 to 8.56.0 ([#5979](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5979), [#5991](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5991), [#6036](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6036))
- Bump `video.js` from 8.23.4 to 8.23.7 ([#6008](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6008), [#6022](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/6022))
- Bump `vite` from 7.3.0 to 7.3.1 ([#5965](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5965))
- Bump `yt-dlp` from 2025.10.14 to 2026.02.04

## [15.4.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.3.0...15.4.0) (2026-01-11)

### General
- Switched the default Docker operating system from Alpine Linux to Ubuntu, which fixes memory and stability problems. If you want to continue to use Alpine Linux, you can change to the `universalmediaserver/ums-alpine` repository
- Changed Edit button to an icon on the web player
- Added a tooltip to the "Media info" button on the web player
- Fixed menu item saying "mark contents unplayed" instead of "mark unplayed" on videos
- Fixed fully played status for files on web player
- Fixed breadcrumb dropdown not showing for files on web player (#5909)
- Fixed inaccessible files that are still shared being removed from local database (#5356)
- Fixed being unable to assign user to group on mobile (#5800) (thanks, @rtivital and @rilrom!)
- Fixed files marked as fully played despite "Monitor played status" being disabled (#5828) (thanks, @dheerajmuppalla!)
- Fixed AudioAddict stability and recovery from network timeouts
- Fixed "recommended" being written as "recommanded" in the Windows installer (thanks, @colinvh!)

### Media players
- Added native support for Dolby Vision in MKV files on LG TVs from 2022 onwards
- Improved detection of 2023-2025 LG TVs
- Fixed support for DTS and DTS-HD on 2025+ LG TVs

### Translation updates via Crowdin
- Bulgarian (42%) (thanks, ScarletZero06!)
- Czech (100%)
- Dutch (43%) (thanks, Leander Torres Falcato Simoes and SSS-Idee-en-Raad!)
- Finnish (70%) (thanks, Esko Gardner!)
- French (100%) (thanks, Fredo1650!)
- Hungarian (89%) (thanks, efi99!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (70%) (thanks, Karol Szastok and Michu!)
- Russian (96%) (thanks, Александр Радьков and vanapro1)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Replaced `imageio-webp` plugin with `twelvemonkeys imageio-webp`
- Bump `@mantine/core` from 8.3.9 to 8.3.11 ([#5911](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5911))
- Bump `@mantine/dropzone` from 8.3.9 to 8.3.11 ([#5911](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5911))
- Bump `@mantine/form` from 8.3.9 to 8.3.11 ([#5911](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5911))
- Bump `@mantine/hooks` from 8.3.9 to 8.3.11 ([#5911](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5911))
- Bump `@mantine/modals` from 8.3.9 to 8.3.11 ([#5911](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5911))
- Bump `@mantine/notifications` from 8.3.9 to 8.3.11 ([#5911](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5911))
- Bump `@mantine/notifications` from 8.3.9 to 8.3.11 ([#5911](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5911))
- Bump `@tabler/icons-react` from 3.35.0 to 3.36.1 ([#5943](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5943), [#5946](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5946))
- Bump `@vitejs/plugin-react` from 5.1.1 to 5.1.2 ([#5931](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5931))
- Bump `actions/cache` from 4 to 5 ([#5916](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5916))
- Bump `actions/upload-artifact` from 5 to 6 ([#5917](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5917))
- Bump `ch.qos.logback:logback-classic` from 1.5.21 to 1.5.23 ([#5910](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5910), [#5930](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5930))
- Bump `ch.qos.logback:logback-core` from 1.5.21 to 1.5.23 ([#5910](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5910), [#5930](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5930))
- Bump `com.github.eirslett:frontend-maven-plugin` from 1.15.4 to 2.0.0 ([#5932](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5932))
- Bump `com.github.oshi:oshi-core` from 6.9.1 to 6.9.2 ([#5933](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5933))
- Bump `com.puppycrawl.tools:checkstyle` from 12.2.0 to 12.3.0 ([#5913](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5913))
- Bump `com.twelvemonkeys.imageio:imageio-batik` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-bmp` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-core` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-hdr` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-icns` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-iff` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-jpeg` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-metadata` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-pcx` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-pict` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-pnm` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-psd` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-sgi` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-tga` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `com.twelvemonkeys.imageio:imageio-tiff` from 3.12.0 to 3.13.0 ([#5944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5944))
- Bump `de.sfuhrm:chromecast-java-api-v2` from 0.12.18 to 0.12.19 ([#5935](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5935))
- Bump `eslint-plugin-react-hooks` from 5.2.0 to 7.0.1
- Bump `eslint-plugin-react-refresh` from 0.4.24 to 0.4.26 ([#5927](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5927))
- Bump `eslint` from 9.39.1 to 9.39.2 ([#5914](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5914))
- Bump `FFmpeg` to 8.0.1
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.6.2 to 3.6.3 ([#5934](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5934))
- Bump `org.jsoup:jsoup` from 1.21.2 to 1.22.1 ([#5948](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5948))
- Bump `react-dom` from 19.2.1 to 19.2.3 ([#5912](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5912))
- Bump `react-router-dom` from 7.10.1 to 7.11.0 ([#5928](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5928))
- Bump `react` from 19.2.1 to 19.2.3 ([#5912](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5912))
- Bump `typescript-eslint` from 8.48.0 to 8.51.0 ([#5915](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5915), [#5942](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5942), [#5947](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5947))
- Bump `vite` from 7.2.2 to 7.3.0 ([#5929](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5929))

## [15.3.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.2.0...15.3.0) (2025-12-11)

### General
- Added ability to mark directories as fully played for the user on the web player (#5879)

  ![mark directories fully played on web player](./changelog-images/15.3.0-mark-played-before-after.png)
- Added systray menu item for "Web player (full)", which is the web player with access to the full settings

  ![new systray item web player full](./changelog-images/15.3.0-web-player-full.png)
- Moved the "mark as fully played/unplayed" feature to the breadcrumbs on the web player
- Update our file info when they are modified on the hard drive
- Added `file_extensions_ignored` setting to ignore files based on their extensions (thanks, somanchiu!)
- Show 10 rating stars instead of 5 on web player
- Put plot on the same line as the heading on web player
- Moved the metadata editing/TMDB manual lookup functionality to the "Edit" button on the web player
- Fix binaries (like FFmpeg, MediaInfo, yt-dlp, etc.) not updating on Windows
- Stop parsing files that we do not support (#5865)

### Translation updates via Crowdin
- Czech (100%)
- Finnish (70%) (thanks, Esko Gardner!)
- French (100%) (thanks, Fredo1650!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (56%) (thanks, Karol Szastok!)
- Turkish (100%) (thanks, Burak Yavuz!)
- Ukrainian (19%) (thanks, AquaMan Ua!)

### Dependencies
- Bump `@mantine/core` from 8.3.5 to 8.3.9 ([#5848](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5848), [#5854](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5854), [#5872](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5872))
- Bump `@mantine/dropzone` from 8.3.5 to 8.3.9 ([#5848](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5848), [#5854](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5854), [#5872](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5872))
- Bump `@mantine/form` from 8.3.5 to 8.3.9 ([#5848](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5848), [#5854](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5854), [#5872](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5872))
- Bump `@mantine/hooks` from 8.3.5 to 8.3.9 ([#5848](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5848), [#5854](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5854), [#5872](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5872))
- Bump `@mantine/modals` from 8.3.5 to 8.3.9 ([#5848](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5848), [#5854](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5854), [#5872](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5872))
- Bump `@mantine/notifications` from 8.3.5 to 8.3.9 ([#5848](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5848), [#5854](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5854), [#5872](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5872))
- Bump `@playwright/test` from 1.56.1 to 1.57.0 ([#5901](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5901))
- Bump `@stylistic/eslint-plugin` from 5.5.0 to 5.6.1 ([#5885](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5885))
- Bump `@types/lodash` from 4.17.20 to 4.17.21 ([#5874](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5874))
- Bump `@types/react-dom` from 19.2.2 to 19.2.3 ([#5874](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5874))
- Bump `@types/react` from 19.2.2 to 19.2.6 ([#5873](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5873))
- Bump `@vitejs/plugin-react` from 5.1.0 to 5.1.1 ([#5898](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5898))
- Bump `actions/checkout` from 5 to 6 ([#5878](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5878))
- Bump `axios` from 1.12.2 to 1.13.2 ([#5851](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5851), [#5857](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5857))
- Bump `ch.qos.logback:logback-classic` from 1.5.20 to 1.5.21 ([#5876](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5876))
- Bump `ch.qos.logback:logback-core` from 1.5.20 to 1.5.21 ([#5876](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5876))
- Bump `com.puppycrawl.tools:checkstyle` from 12.1.0 to 12.2.0 ([#5877](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5877), [#5902](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5902))
- Bump `commons-codec:commons-codec` from 1.19.0 to 1.20.0 ([#5858](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5858))
- Bump `commons-io:commons-io` from 2.20.0 to 2.21.0 ([#5859](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5859))
- Bump `eslint` from 9.38.0 to 9.39.0 ([#5850](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5850))
- Bump `glob` from 10.4.5 to 10.5.0 ([#5866](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5866))
- Bump `js-yaml` from 4.1.0 to 4.1.1 ([#5864](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5864))
- Bump `MediaInfo` from 25.04 to 25.10
- Bump `min-document` from 2.19.0 to 2.19.1 ([#5860](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5860))
- Bump `org.apache.commons:commons-lang3` from 3.19.0 to 3.20.0 ([#5903](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5903))
- Bump `org.apache.commons:commons-text` from 1.14.0 to 1.15.0 ([#5904](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5904))
- Bump `org.apache.maven.plugins:maven-assembly-plugin` from 3.7.1 to 3.8.0 ([#5887](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5887))
- Bump `org.apache.maven.plugins:maven-resources-plugin` from 3.3.1 to 3.4.0 ([#5886](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5886))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.3 to 12.1.5 ([#5875](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5875), [#5900](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5900))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.3 to 12.1.5 ([#5875](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5875), [#5900](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5900))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.3 to 12.1.5 ([#5875](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5875), [#5900](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5900))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.3 to 12.1.5 ([#5875](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5875), [#5900](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5900))
- Bump `org.junit.jupiter:junit-jupiter-api` from 6.0.0 to 6.0.1 ([#5852](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5852))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 6.0.0 to 6.0.1 ([#5852](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5852))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 6.0.0 to 6.0.1 ([#5852](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5852))
- Bump `react-dom` from 19.2.0 to 19.2.1 ([#5897](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5897))
- Bump `react-router-dom` from 7.9.4 to 7.10.1 ([#5849](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5849), [#5883](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5883), [#5899](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5899))
- Bump `react` from 19.2.0 to 19.2.1 ([#5897](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5897))
- Bump `typescript-eslint` from 8.46.2 to 8.48.0 ([#5856](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5856), [#5884](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5884))
- Bump `vite` from 7.1.12 to 7.2.2 ([#5855](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5855))
- Bump `yarn` from 4.10.2 to 4.12.0

## [15.2.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.1.0...15.2.0) (2025-10-28)

### General
- Added Audioaddict Network support, see our Knowledge Base for more https://support.universalmediaserver.com/configuration/audio-addict/
- Only remux video and audio streams if they match the transcoding goal (#5592)
- Ignore commentary tracks when checking renderer compatibility
- Rename "mark contents fully played" on individual media page (#5803) (thanks, @sccalabr!)
- Fixed the transcoding settings tab needing two clicks to change settings (#5389)
- Fixed typos and linguistic errors in documentation (thanks, @survivant!)
- Fixed failed playback in some situations (#5781 and #5592)
- Added Contributing and License sections in README (thanks, @niveshpadamata1218!)

### Media players
- Added detection of more 2024 and 2025 LG TVs
- Added detection of more Samsung OLED, QLED and UHD LED TVs

### Translation updates via Crowdin
- Dutch (42%) (thanks, Duraphat!)
- French (100%) (thanks, Fredo1650!)

### Dependencies
- Bump `@mantine/core` from 8.3.1 to 8.3.2 ([#5766](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5766))
- Bump `@mantine/dropzone` from 8.3.1 to 8.3.2 ([#5766](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5766))
- Bump `@mantine/form` from 8.3.1 to 8.3.2 ([#5766](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5766))
- Bump `@mantine/hooks` from 8.3.1 to 8.3.2 ([#5766](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5766))
- Bump `@mantine/modals` from 8.3.1 to 8.3.2 ([#5766](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5766))
- Bump `@mantine/notifications` from 8.3.1 to 8.3.2 ([#5766](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5766))
- Bump `@playwright/test` from 1.55.0 to 1.56.1 ([#5812](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5812))
- Bump `@stylistic/eslint-plugin` from 5.4.0 to 5.5.0 ([#5814](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5814))
- Bump `@tabler/icons-react` from 3.34.1 to 3.35.0 ([#5768](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5768))
- Bump `@types/react` from 19.1.13 to 19.2.0 ([#5786](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5786))
- Bump `@vitejs/plugin-react` from 5.0.2 to 5.1.0 ([#5815](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5815), [#5835](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5835))
- Bump `actions/setup-node` from 5 to 6 ([#5821](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5821))
- Bump `actions/upload-artifact` from 4 to 5 ([#5844](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5844))
- Bump `ch.qos.logback:logback-classic` from 1.5.18 to 1.5.20 ([#5816](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5816))
- Bump `ch.qos.logback:logback-core` from 1.5.18 to 1.5.20 ([#5816](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5816))
- Bump `com.github.eirslett:frontend-maven-plugin` from 1.15.1 to 1.15.4 ([#5775](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5775))
- Bump `com.github.eirslett:frontend-maven-plugin` from 1.15.1 to 1.15.4 ([#5775](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5775))
- Bump `com.github.junrar:junrar` from 7.5.5 to 7.5.7 ([#5820](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5820))
- Bump `com.github.oshi:oshi-core` from 6.9.0 to 6.9.1 ([#5842](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5842))
- Bump `com.h2database:h2` from 2.3.232 to 2.4.240 ([#5774](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5774))
- Bump `com.puppycrawl.tools:checkstyle` from 11.0.1 to 12.1.0 ([#5818](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5818))
- Bump `com.sun.xml.bind:jaxb-impl` from 4.0.5 to 4.0.6 ([#5773](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5773))
- Bump `eslint-plugin-react-refresh` from 0.4.20 to 0.4.23 ([#5785](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5785))
- Bump `eslint` from 9.32.0 to 9.38.0 ([#5837](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5837))
- Bump `FFmpeg` from 2025-07-21 to 8.0
- Bump `Java Runtime Environment` from 17.0.16 to 17.0.17
- Bump `jna-version` from 5.17.0 to 5.18.0 ([#5771](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5771))
- Bump `net.coobird:thumbnailator` from 0.4.20 to 0.4.21 ([#5819](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5819))
- Bump `org.apache.commons:commons-lang3` from 3.18.0 to 3.19.0 ([#5772](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5772))
- Bump `org.apache.maven.plugins:maven-antrun-plugin` from 3.1.0 to 3.2.0 ([#5840](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5840))
- Bump `org.apache.maven.plugins:maven-enforcer-plugin` from 3.6.1 to 3.6.2 ([#5843](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5843))
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.5.1 to 3.6.2 ([#5817](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5817))
- Bump `org.eclipse.jetty:jetty-client` from 12.1.1 to 12.1.3 ([#5797](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5797), [#5838](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5838))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.1.1 to 12.1.3 ([#5797](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5797), [#5838](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5838))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.1.1 to 12.1.3 ([#5797](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5797), [#5838](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5838))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.1.1 to 12.1.3 ([#5797](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5797), [#5838](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5838))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.13.4 to 6.0.0 ([#5788](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5788))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.13.4 to 6.0.0 ([#5788](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5788))
- Bump `react-dom` from 19.1.1 to 19.2.0 ([#5786](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5786))
- Bump `react-router-dom` from 7.9.1 to 7.9.4 ([#5796](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5796))
- Bump `react` from 19.1.1 to 19.2.0 ([#5786](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5786))
- Bump `stefanzweifel/git-auto-commit-action` from 5 to 7 ([#5799](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5799))
- Bump `typescript-eslint` from 8.44.0 to 8.46.2 ([#5787](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5787), [#5839](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5839))
- Bump `typescript` from 5.8.3 to 5.9.3 ([#5811](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5811))
- Bump `vite` from 7.1.6 to 7.1.12 ([#5825](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5825), [#5836](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5836))
- Bump `yt-dlp` from 2025.09.05 to 2025.10.14

## [15.1.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.0.0...15.1.0) (2025-09-27)

### General
- Added new Ubuntu Docker release which might improve stability, we will release both for a while until we get feedback from you
- Added support for updating album art objects via UPnP
- Improved stability of YouTube video playback
- Improved performance, especially of the web interfaces
- Fixed support for playlist files without headers (#5736) (thanks, @CyDragon80!)
- Fixed notifying renderers of new files before we parsed them
- Fixed videos sometimes not being parsed if they were added at the same time as 2 parent directories
- Fixed web player errors
- Fixed Recently Added folder missing videos
- Fixed order of videos in the Unwatched variant of the Recently Added folder
- Fixed broken web interface on Docker (#5765)
- Fixed tsMuxeR and yt-dlp binaries not executable on Docker (#5721)
- Discontinued YouTube video support for Linux armhf (32-bit) release, because yt-dlp stopped supporting that architecture. You can still compile it yourself.

### Translation updates via Crowdin
- Czech (100%)
- Persian (43%) (thanks, Mehrshad Shafaghi Omam!)

### Dependencies
- Bump `@playwright/test` from 1.54.2 to 1.55.0 ([#5722](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5722))
- Bump `@stylistic/eslint-plugin` from 5.2.3 to 5.4.0 ([#5752](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5752))
- Bump `@vitejs/plugin-react` from 4.7.0 to 5.0.2 ([#5711](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5711), [#5723](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5723))
- Bump `actions/setup-java` from 4 to 5 ([#5716](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5716))
- Bump `actions/setup-node` from 4 to 5 ([#5733](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5733))
- Bump `axios` from 1.11.0 to 1.12.2 ([#5739](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5739), [#5758](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5758))
- Bump `com.github.oshi:oshi-core` from 6.8.3 to 6.9.0 ([#5756](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5756))
- Bump `com.google.code.gson:gson` from 2.13.1 to 2.13.2 ([#5743](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5743))
- Bump `com.google.guava:guava` from 33.4.8-jre to 33.5.0-jre ([#5754](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5754))
- Bump `com.puppycrawl.tools:checkstyle` from 11.0.0 to 11.0.1 ([#5724](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5724))
- Bump `com.zaxxer:HikariCP` from 7.0.1 to 7.0.2 ([#5714](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5714))
- Bump `de.sfuhrm:chromecast-java-api-v2` from 0.12.17 to 0.12.18 ([#5755](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5755))
- Bump `Mantine` from 7.17.8 to 8.3.1
- Bump `org.apache.maven.plugins:maven-compiler-plugin` from 3.14.0 to 3.14.1 ([#5759](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5759))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.5.3 to 3.5.4 ([#5744](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5744))
- Bump `org.eclipse.angus:angus-activation` from 2.0.2 to 2.0.3 ([#5745](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5745))
- Bump `org.eclipse.jetty:jetty-client` from 12.0.25 to 12.1.1 ([#5713](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5713), [#5742](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5742))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.0.25 to 12.1.1 ([#5713](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5713), [#5742](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5742))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.0.25 to 12.1.1 ([#5713](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5713), [#5742](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5742))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.0.25 to 12.1.1 ([#5713](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5713), [#5742](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5742))
- Bump `org.jsoup:jsoup` from 1.21.1 to 1.21.2 ([#5715](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5715))
- Bump `react-router-dom` from 7.8.0 to 7.9.1 ([#5757](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5757))
- Bump `typescript-eslint` from 8.38.0 to 8.43.0 ([#5712](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5712), [#5732](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5732), [#5740](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5740))
- Bump `video.js` from 8.23.3 to 8.23.4 ([#5741](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5741))
- Bump `vite` from 7.0.6 to 7.1.6 ([#5731](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5731), [#5735](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5735), [#5753](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5753))
- Bump `yt-dlp` from 2025.08.20 to 2025.09.05
- Removed `jackson-databind`
- Removed `yt-dlp` for Linux armhf (32-bit), because they stopped making it. If you need it, you will need to compile it yourself

## [15.0.0 - Since 14.13.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.13.1...15.0.0) (2025-08-23)

### General
- Added a user switcher to the web interface
- Added support for being logged in as multiple users on the web interface

  ![multiple users](./changelog-images/15.0.0-b1-user-switcher.png)
- Added a mode switcher to the web interface to make it easier to switch between Player mode and Settings mode

  ![mode switcher](./changelog-images/15.0.0-a1-mode-switcher.png)
- Added dynamic TV season information when viewing a season on the web player

  ![season metadata](./changelog-images/15.0.0-a1-season-metadata.png)
- Added the option to use pin codes on the web interface

  ![pin code](./changelog-images/15.0.0-a1-pin-code.png)
- Added file media info (location, types, streams, subtitles...) to the web player
- Added accessibility linting to web interface
- Use the custom name of the server on the web player and settings
- Moved the settings menu from the dropdown to a side menu on the web interface
- Moved the user avatar on the web interface to the top-right where the dropdown menu was
- Made the size of the left menu in the web interface customizable
- Made the user actions like login and logout happen from the avatar menu
- Made it clearer when you are using the default/anonymous user
- Made internal scrollbars wider on the web interface
- Made Shared Content page on the web interface easier to use and more compact
- Automatic management of max memory
- Replaced SSE (Server-sent events) with websockets on web interface
- Fixed the scrollbar sitting on top of the last link on a long list in the left menu on the web interface
- Fixed the Recently Added folder in the Media Library not sorting by date added (before it was the file modified time)
- Improved development workflow
- Added and improved notifications on web interface
- Added a link to the Knowledge Base on the web interface, to the right of the language switcher button
- Replaced Help tab on the old interface with a link to the Knowledge Base on the About tab
- Replaced youtube-dl with yt-dlp
- Improved API lookup chances of success
- Reduced network spam
- Reduced CPU use from logging
- Stopped subscribing to UPnP events while getting DeviceControls
- Fixed support for shorts on YouTube
- Fixed flickering and refreshing on web interface during scanning
- Fixed YouTube video playback
- Replaced deprecated methods
- Logging improvements

### Translation updates via Crowdin
- Czech (100%)
- Spanish (73%) (thanks, Antonio Rodríguez, Gustanveiker, and Ruben Abrego!)
- Finnish (70%) (thanks, Esko Gardner!)
- French (100%) (thanks, Fredo1650!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (56%) (thanks, Karol Szastok!)
- Serbian (42%) (thanks, Nashmaster!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@playwright/test` from 1.54.1 to 1.54.2 ([#5677](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5677))
- Bump `@stylistic/eslint-plugin` from 5.2.2 to 5.2.3 ([#5701](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5701))
- Bump `@vitejs/plugin-react` from 4.6.0 to 4.7.0 ([#5676](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5676))
- Bump `actions/checkout` from 4 to 5 ([#5704](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5704))
- Bump `com.github.oshi:oshi-core` from 6.8.2 to 6.8.3 ([#5703](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5703))
- Bump `com.puppycrawl.tools:checkstyle` from 10.26.1 to 11.0.0 ([#5688](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5688))
- Bump `com.zaxxer:HikariCP` from 6.3.2 to 7.0.1 ([#5674](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5674), [#5690](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5690))
- Bump `org.eclipse.jetty:jetty-client` from 12.0.23 to 12.0.25 ([#5687](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5687), [#5702](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5702))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.0.23 to 12.0.25 ([#5687](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5687), [#5702](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5702))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.0.23 to 12.0.25 ([#5687](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5687), [#5702](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5702))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.0.23 to 12.0.25 ([#5687](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5687), [#5702](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5702))
- Bump `react-router-dom` from 7.7.0 to 7.8.0 ([#5678](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5678), [#5686](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5686))

## [15.0.0 - Since 15.0.0-b1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.0.0-b1...15.0.0) (2025-08-23)

### General
- Replaced youtube-dl with yt-dlp
- Improved API lookup chances of success
- Reduced network spam
- Reduced CPU use from logging
- Stopped subscribing to UPnP events while getting DeviceControls
- Fixed support for shorts on YouTube
- Fixed flickering and refreshing on web interface during scanning
- Fixed YouTube video playback
- Replaced deprecated methods
- Logging improvements

### Translation updates via Crowdin
- Czech (100%)
- Spanish (73%) (thanks, Antonio Rodríguez, Gustanveiker, and Ruben Abrego!)
- Finnish (70%) (thanks, Esko Gardner!)
- French (100%) (thanks, Fredo1650!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (56%) (thanks, Karol Szastok!)
- Serbian (42%) (thanks, Nashmaster!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@playwright/test` from 1.54.1 to 1.54.2 ([#5677](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5677))
- Bump `@stylistic/eslint-plugin` from 5.2.2 to 5.2.3 ([#5701](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5701))
- Bump `@vitejs/plugin-react` from 4.6.0 to 4.7.0 ([#5676](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5676))
- Bump `actions/checkout` from 4 to 5 ([#5704](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5704))
- Bump `com.github.oshi:oshi-core` from 6.8.2 to 6.8.3 ([#5703](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5703))
- Bump `com.puppycrawl.tools:checkstyle` from 10.26.1 to 11.0.0 ([#5688](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5688))
- Bump `com.zaxxer:HikariCP` from 6.3.2 to 7.0.1 ([#5674](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5674), [#5690](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5690))
- Bump FFmpeg from 7.1.1 to 2025-07-21
- Bump `org.eclipse.jetty:jetty-client` from 12.0.23 to 12.0.25 ([#5687](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5687), [#5702](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5702))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.0.23 to 12.0.25 ([#5687](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5687), [#5702](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5702))
- Bump `org.eclipse.jetty.ee10.websocket:jetty-ee10-websocket-jakarta-server` from 12.0.23 to 12.0.25 ([#5687](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5687), [#5702](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5702))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.0.23 to 12.0.25 ([#5687](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5687), [#5702](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5702))
- Bump `react-router-dom` from 7.7.0 to 7.8.0 ([#5678](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5678), [#5686](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5686))

## [14.13.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.13.0...14.13.1) (2025-07-30)

### General

- Fixed users and groups not always being assigned to renderers/devices (#4834)
- Fixed resetting cache causing mismatched thumbnails (#5536)
- Fixed broken browsing when multiple sorting fields are used (#5179)
- Ignore CacheClip folder set by Davinci Resolve
- Fixed Docker release not updating the "latest" tag
- Improved accessibility
- Improved stability of database connection
- Improved connection of web interface to server
- Improved video scrubbing on the web player
- Fixed support for some YouTube videos on the web player
- Replaced deprecated methods

### Translation updates via Crowdin
- Chinese (Simplified) (64%) (thanks, ZhugeBright!)
- Czech (100%)
- Finnish (66%) (thanks, Esko Gardner!)
- French (100%) (thanks, Fredo1650!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (55%) (thanks, Karol Szastok!)
- Portuguese (Brazilian) (75%) (thanks, emanoel dedilso!)
- Spanish (74%) (thanks, Ruben Abrego!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@mantine/core` from 7.17.5 to 7.17.8
- Bump `@mantine/dropzone` from 7.17.5 to 7.17.8
- Bump `@mantine/form` from 7.17.5 to 7.17.8
- Bump `@mantine/hooks` from 7.17.5 to 7.17.8
- Bump `@mantine/modals` from 7.17.5 to 7.17.8
- Bump `@mantine/notifications` from 7.17.5 to 7.17.8
- Bump `@playwright/test` from 1.52.0 to 1.54.1 ([#5604](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5604), [#5608](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5608), [#5627](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5627), [#5639](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5639))
- Bump `@stylistic/eslint-plugin` from 4.4.0 to 5.2.2 ([#5602](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5602), [#5610](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5610), [#5618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5618), [#5652](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5652), [#5667](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5667))
- Bump `@tabler/icons-react` from 3.33.0 to 3.34.1 ([#5603](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5603), [#5654](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5654))
- Bump `@types/lodash` from 4.17.17 to 4.17.20 ([#5609](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5609), [#5625](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5625))
- Bump `@types/react-dom` from 19.1.5 to 19.1.6 ([#5597](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5597))
- Bump `@types/react` from 19.1.6 to 19.1.8 ([#5597](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5597))
- Bump `@vitejs/plugin-react` from 4.5.0 to 4.6.0 ([#5586](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5586), [#5628](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5628))
- Bump `axios` from 1.9.0 to 1.11.0 ([#5605](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5605), [#5659](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5659))
- Bump `com.fasterxml.jackson.core:jackson-databind` from 2.19.0 to 2.19.2 ([#5600](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5600), [#5650](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5650))
- Bump `com.puppycrawl.tools:checkstyle` from 10.25.0 to 10.26.1 ([#5606](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5606), [#5616](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5616))
- Bump `com.zaxxer:HikariCP` from 6.3.0 to 6.3.2 ([#5647](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5647), [#5664](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5664))
- Bump `commons-codec:commons-codec` from 1.17.2 to 1.19.0 ([#5663](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5663))
- Bump `commons-io:commons-io` from 2.19.0 to 2.20.0 ([#5649](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5649))
- Bump `de.sfuhrm:chromecast-java-api-v2` from 0.12.15 to 0.12.17 ([#5607](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5607), [#5646](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5646))
- Bump `eslint` from 9.28.0 to 9.32.0 ([#5617](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5617), [#5626](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5626), [#5638](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5638), [#5668](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5668))
- Bump `form-data` from 4.0.2 to 4.0.4 ([#5656](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5656))
- Bump `Java Runtime Environment` from 17.0.15 to 17.0.16
- Bump `org.apache.commons:commons-lang3` from 3.17.0 to 3.18.0 ([#5634](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5634))
- Bump `org.apache.commons:commons-text` from 1.13.1 to 1.14.0 ([#5665](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5665))
- Bump `org.apache.maven.plugins:maven-enforcer-plugin` from 3.5.0 to 3.6.1 ([#5631](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5631), [#5648](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5648))
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.5.0 to 3.5.1 ([#5590](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5590))
- Bump `org.eclipse.jetty:jetty-client` from 12.0.21 to 12.0.23 ([#5588](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5588), [#5629](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5629))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.0.21 to 12.0.23 ([#5588](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5588), [#5629](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5629))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.0.21 to 12.0.23 ([#5588](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5588), [#5629](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5629))
- Bump `org.jsoup:jsoup` from 1.20.1 to 1.21.1 ([#5615](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5615))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.13.0 to 5.13.4 ([#5589](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5589), [#5614](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5614), [#5630](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5630), [#5662](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5662))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.13.0 to 5.13.4 ([#5589](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5589), [#5614](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5614), [#5630](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5630), [#5662](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5662))
- Bump `react-router-dom` from 7.6.1 to 7.7.0 ([#5585](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5585), [#5651](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5651))
- Bump `typescript-eslint` from 8.33.0 to 8.38.0 ([#5587](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5587), [#5619](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5619), [#5640](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5640), [#5653](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5653), [#5666](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5666))
- Bump `video.js` from 8.22.0 to 8.23.3 ([#5611](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5611))
- Bump `vite` from 6.3.5 to 7.0.6 ([#5641](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5641), [#5669](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5669))
- Bump `yarn` from 4.9.1 to 4.9.2
- Bump `youtube-dl` from 2025.04.08 to 2025.05.05

## [15.0.0-b1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/15.0.0-a1...15.0.0-b1) (2025-07-14)

### General

- Made avatars bigger on the login and user switcher pages
- Added a link to the Knowledge Base on the web interface, to the right of the language switcher button
- Replaced Help tab on the old interface with a link to the Knowledge Base on the About tab

  ![multiple users](./changelog-images/15.0.0-b1-user-switcher.png)
- Fixed order of Recently Added directory in Media Library
- All changes from 14.13.0
- All unreleased changes from main, which are:
- Fixed resetting cache causing mismatched thumbnails (#5536)
- Fixed broken browsing when multiple sorting fields are used (#5179)
- Ignore CacheClip folder set by Davinci Resolve
- Fixed Docker release not updating the "latest" tag
- Replaced deprecated methods

### Translation updates via Crowdin
- Chinese (Simplified) (64%) (thanks, ZhugeBright!)
- Czech (100%)
- Finnish (66%) (thanks, Esko Gardner!)
- French (100%) (thanks, Fredo1650!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (55%) (thanks, Karol Szastok!)
- Portuguese (Brazilian) (75%) (thanks, emanoel dedilso!)
- Spanish (74%) (thanks, Ruben Abrego!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@playwright/test` from 1.52.0 to 1.54.1 ([#5604](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5604), [#5608](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5608), [#5627](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5627), [#5639](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5639))
- Bump `@stylistic/eslint-plugin` from 4.4.0 to 5.1.0 ([#5602](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5602), [#5610](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5610), [#5618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5618))
- Bump `@tabler/icons-react` from 3.33.0 to 3.34.0 ([#5603](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5603))
- Bump `@types/lodash` from 4.17.17 to 4.17.20 ([#5609](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5609), [#5625](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5625))
- Bump `@types/react-dom` from 19.1.5 to 19.1.6 ([#5597](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5597))
- Bump `@types/react` from 19.1.6 to 19.1.8 ([#5597](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5597))
- Bump `@vitejs/plugin-react` from 4.5.0 to 4.6.0 ([#5586](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5586), [#5628](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5628))
- Bump `axios` from 1.9.0 to 1.10.0 ([#5605](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5605))
- Bump `com.fasterxml.jackson.core:jackson-databind` from 2.19.0 to 2.19.1 ([#5600](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5600))
- Bump `com.puppycrawl.tools:checkstyle` from 10.25.0 to 10.26.1 ([#5606](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5606), [#5616](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5616))
- Bump `de.sfuhrm:chromecast-java-api-v2` from 0.12.15 to 0.12.16 ([#5607](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5607))
- Bump `eslint` from 9.28.0 to 9.31.0 ([#5617](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5617), [#5626](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5626), [#5638](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5638))
- Bump `org.apache.maven.plugins:maven-enforcer-plugin` from 3.5.0 to 3.6.0 ([#5631](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5631))
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.5.0 to 3.5.1 ([#5590](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5590))
- Bump `org.eclipse.jetty:jetty-client` from 12.0.21 to 12.0.23 ([#5588](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5588), [#5629](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5629))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.0.21 to 12.0.23 ([#5588](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5588), [#5629](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5629))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.0.21 to 12.0.23 ([#5588](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5588), [#5629](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5629))
- Bump `org.jsoup:jsoup` from 1.20.1 to 1.21.1 ([#5615](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5615))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.13.0 to 5.13.3 ([#5589](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5589), [#5614](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5614), [#5630](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5630))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.13.0 to 5.13.3 ([#5589](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5589), [#5614](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5614), [#5630](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5630))
- Bump `react-router-dom` from 7.6.1 to 7.6.2 ([#5585](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5585))
- Bump `react-router-dom` from 7.6.1 to 7.6.3 ([#5585](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5585), [#5620](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5620))
- Bump `typescript-eslint` from 8.33.0 to 8.36.0 ([#5587](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5587), [#5619](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5619), [#5640](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5640))
- Bump `video.js` from 8.22.0 to 8.23.3 ([#5611](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5611))

## [14.13.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.12.1...14.13.0) (2025-06-08)

### General
- Added the ability for renderers to specify support for file muxing mode
- Fixed renderers forgetting user account assignments (#4834)
- Fixed AV1 codec parsing
- Fixed sending API requests with not enough data to succeed
- Performance improvements
- Many improvements and additions to automated tests
- Logging improvements

### Media players
- Added support for Linkplay WiiM devices (WiiM Mini, Pro and Pro Plus) (thanks, boessu!)
- Fixed support for some AVI files on LG TVs
- Cleaned up Panasonic TV configs

### Translation updates via Crowdin
- Norwegian (59%) (thanks, elislays08!)

### Dependencies
- Bump `@mantine/core` from 7.17.4 to 7.17.5 ([#5493](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5493))
- Bump `@mantine/dropzone` from 7.17.4 to 7.17.5 ([#5493](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5493))
- Bump `@mantine/form` from 7.17.4 to 7.17.5 ([#5493](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5493))
- Bump `@mantine/hooks` from 7.17.4 to 7.17.5 ([#5493](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5493))
- Bump `@mantine/modals` from 7.17.4 to 7.17.5 ([#5493](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5493))
- Bump `@mantine/notifications` from 7.17.4 to 7.17.5 ([#5493](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5493))
- Bump `@playwright/test` from 1.51.1 to 1.52.0 ([#5516](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5516))
- Bump `@stylistic/eslint-plugin` from 4.2.0 to 4.4.0 ([#5557](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5557))
- Bump `@tabler/icons-react` from 3.31.0 to 3.33.0 ([#5544](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5544))
- Bump `@types/lodash` from 4.17.16 to 4.17.17 ([#5554](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5554))
- Bump `@types/react-dom` from 19.1.2 to 19.1.5 ([#5509](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5509), [#5554](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5554))
- Bump `@types/react` from 19.1.1 to 19.1.6 ([#5509](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5509), [#5527](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5527), [#5554](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5554), [#5572](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5572))
- Bump `@vitejs/plugin-react` from 4.3.4 to 4.5.0 ([#5479](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5479), [#5555](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5555))
- Bump `axios` from 1.8.4 to 1.9.0 ([#5519](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5519))
- Bump `com.fasterxml.jackson.core:jackson-databind` from 2.18.3 to 2.19.0 ([#5495](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5495))
- Bump `com.fasterxml.jackson.core:jackson-databind` from 2.18.3 to 2.19.0 ([#5495](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5495))
- Bump `com.github.oshi:oshi-core` from 6.8.0 to 6.8.2 ([#5511](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5511), [#5577](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5577))
- Bump `com.google.code.gson:gson` from 2.13.0 to 2.13.1 ([#5524](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5524))
- Bump `com.puppycrawl.tools:checkstyle` from 10.23.0 to 10.25.0 ([#5512](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5512), [#5560](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5560), [#5576](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5576))
- Bump `de.sfuhrm:chromecast-java-api-v2` from 0.12.12 to 0.12.15 ([#5525](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5525), [#5541](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5541))
- Bump `de.sfuhrm:radiobrowser4j` from 3.1.1 to 3.2.1 ([#5523](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5523), [#5558](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5558))
- Bump `eslint-plugin-react-refresh` from 0.4.19 to 0.4.20 ([#5517](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5517))
- Bump `eslint-plugin-react` from 7.37.4 to 7.37.5 ([#5518](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5518))
- Bump `eslint` from 9.24.0 to 9.28.0 ([#5515](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5515), [#5543](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5543), [#5573](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5573))
- Bump `io.github.git-commit-id:git-commit-id-maven-plugin` from 9.0.1 to 9.0.2 ([#5559](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5559))
- Bump `JRE` from 17.0.13+12 to 17.0.15+10
- Bump `MediaInfo` from 24.12 to 25.04
- Bump `NSIS` from 3.10 to 3.11
- Bump `org.apache.commons:commons-collections4` from 4.4 to 4.5.0 ([#5497](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5497))
- Bump `org.apache.xmlgraphics:batik-svgrasterizer` from 1.18 to 1.19 ([#5540](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5540))
- Bump `org.eclipse.jetty:jetty-client` from 12.0.16 to 12.0.21 ([#5494](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5494), [#5539](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5539))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.0.16 to 12.0.21 ([#5494](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5494), [#5539](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5539))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.0.16 to 12.0.21 ([#5494](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5494), [#5539](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5539))
- Bump `org.jsoup:jsoup` from 1.19.1 to 1.20.1 ([#5513](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5513))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.12.2 to 5.13.0 ([#5575](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5575))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.12.2 to 5.13.0 ([#5575](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5575))
- Bump `react-router-dom` from 7.5.0 to 7.6.1 ([#5498](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5498), [#5530](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5530), [#5556](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5556))
- Bump `typescript-eslint` from 8.29.0 to 8.33.0 ([#5496](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5496), [#5528](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5528), [#5574](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5574))
- Bump `vite` from 6.3.4 to 6.3.5 ([#5529](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5529))
- Bump `yarn` from 4.6.0 to 4.9.1
- Bumped all subdependencies

## [15.0.0-a1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.12.1...15.0.0-a1) (2025-05-08)

### General
- Added a user switcher to the web interface
- Added support for being logged in as multiple users on the web interface

  ![multiple users](./changelog-images/15.0.0-a1-user-switcher.png)
- Added a mode switcher to the web interface to make it easier to switch between Player mode and Settings mode

  ![mode switcher](./changelog-images/15.0.0-a1-mode-switcher.png)
- Added dynamic TV season information when viewing a season on the web player

  ![season metadata](./changelog-images/15.0.0-a1-season-metadata.png)
- Added the option to use pin codes on the web interface

  ![pin code](./changelog-images/15.0.0-a1-pin-code.png)
- Added file media info (location, types, streams, subtitles...) to the web player
- Added accessibility linting to web interface
- Use the custom name of the server on the web player and settings
- Moved the settings menu from the dropdown to a side menu on the web interface
- Moved the user avatar on the web interface to the top-right where the dropdown menu was
- Made the size of the left menu in the web interface customizable
- Made the user actions like login and logout happen from the avatar menu
- Made it clearer when you are using the default/anonymous user
- Made internal scrollbars wider on the web interface
- Made Shared Content page on the web interface easier to use and more compact
- Automatic management of max memory
- Replaced SSE (Server-sent events) with websockets on web interface
- Fixed the scrollbar sitting on top of the last link on a long list in the left menu on the web interface
- Fixed the Recently Added folder in the Media Library not sorting by date added (before it was the file modified time)
- Improved development workflow
- Added and improved notifications on web interface

### Dependencies
- Bump `yarn` from 4.6.0 to 4.9.1

## [14.12.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.12.0...14.12.1) (2025-04-26)

### General
- Added status page to readme
- Fixed videos not being marked as fully played (#5373) (thanks, @Fredo1650!)
- Fixed adding YouTube channels from handle URLs (URLs with @ in them)
- Fixed handling special characters on Linux (#5100) (thanks, @LaTeteDansLesEtoiles!)
- Fixed directory browsing crash (#5189) (thanks, @jt-gilkeson!)
- Fixed FFmpeg on Linux x86_64 and arm64 (#5465) (thanks, @KanjiMonster!)
- Fixed logspam like "Could not hydrate device or its services from descriptor" (#5292) (thanks, MTOakey!)
- Fixed broken YouTube video playback
- Fixed web interface E2E testing on CI using outdated code because of overeager caching
- Fixed broken video playback when burning subtitles to H.265 via FFmpeg (#5486)
- Improved logging

### Translation updates via Crowdin
- Chinese (Simplified) (59%) (thanks, 無情天!)
- Dutch (41%) (thanks, Matthias!)
- Hungarian (86%) (thanks, Zoltán Rózsa!)
- Japanese (69%) (thanks, Yukihuru!)

### Dependencies
- Bump `@mantine/core` from 7.17.2 to 7.17.4 ([#5424](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5424), [#5463](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5463))
- Bump `@mantine/dropzone` from 7.17.2 to 7.17.4 ([#5424](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5424), [#5463](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5463))
- Bump `@mantine/form` from 7.17.2 to 7.17.4 ([#5424](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5424), [#5463](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5463))
- Bump `@mantine/hooks` from 7.17.2 to 7.17.4 ([#5424](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5424), [#5463](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5463))
- Bump `@mantine/modals` from 7.17.2 to 7.17.4 ([#5424](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5424), [#5463](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5463))
- Bump `@mantine/notifications` from 7.17.2 to 7.17.4 ([#5424](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5424), [#5463](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5463))
- Bump `@stylistic/eslint-plugin` from 4.1.0 to 4.2.0 ([#5428](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5428))
- Bump `@types/react-dom` from 19.0.4 to 19.1.2 ([#5464](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5464))
- Bump `@types/react` from 19.0.10 to 19.1.1 ([#5404](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5404), [#5464](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5464))
- Bump `ch.qos.logback:logback-classic` from 1.5.17 to 1.5.18 ([#5399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5399))
- Bump `ch.qos.logback:logback-core` from 1.5.17 to 1.5.18 ([#5399](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5399))
- Bump `com.google.code.gson:gson` from 2.12.1 to 2.13.0 ([#5462](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5462))
- Bump `com.zaxxer:HikariCP` from 6.2.1 to 6.3.0 ([#5444](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5444))
- Bump `commons-io:commons-io` from 2.18.0 to 2.19.0 ([#5481](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5481))
- Bump `de.sfuhrm:chromecast-java-api-v2` from 0.12.4 to 0.12.12 ([#5430](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5430))
- Bump `de.sfuhrm:radiobrowser4j` from 3.1.0 to 3.1.1 ([#5431](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5431))
- Bump `eslint` from 9.22.0 to 9.24.0 ([#5407](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5407), [#5445](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5445))
- Bump `org.apache.commons:commons-text` from 1.13.0 to 1.13.1 ([#5480](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5480))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.5.2 to 3.5.3 ([#5442](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5442))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.12.1 to 5.12.2 ([#5461](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5461))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.12.1 to 5.12.2 ([#5461](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5461))
- Bump `react-dom` from 19.0.0 to 19.1.0 ([#5427](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5427))
- Bump `react-router-dom` from 7.3.0 to 7.5.0 ([#5447](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5447))
- Bump `react` from 19.0.0 to 19.1.0 ([#5426](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5426))
- Bump `typescript-eslint` from 8.27.0 to 8.28.0 ([#5425](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5425))
- Bump `typescript` from 5.8.2 to 5.8.3 ([#5446](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5446))
- Bump `vite` from 6.2.2 to 6.3.2 ([#5411](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5411), [#5433](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5433), [#5441](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5441), [#5454](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5454))
- Bump `youtube-dl` from 2025.02.28 to 2025.04.08
- Revert `FFmpeg` from 7.1.1 to 7.1

## [14.12.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.11.0...14.12.0) (2025-03-26)

### General
- Prevents sample files showing up in the TV shows and Movies areas of Media Library
- Updated the Windows x86 build of FFmpeg after 4 years!
- Fixed limited memory on Docker
- Fixed Docker error while scanning
- Fixed loading spinner on web player not staying centered on screen (#5202)
- Fixed notifications not dismissing properly on the web interface
- Fixed renderer/media player control via web interface (thanks, @hawklithm!)
- Fixed parsing filenames with eac3
- Fixed empty settings page on web interface (#5368) (thanks, @MEGAKNIGHT88!)
- Fixed support for filenames with brackets (#5397) (thanks, @KanjiMonster!)
- Fixed memory error on Windows
- Added Maven build step for Docker

### Translation updates via Crowdin
- Czech (100%)
- Italian (62%) (thanks, tfr!)
- Turkish (100%)

### Dependencies
- Bump `@babel/runtime` from 7.26.9 to 7.26.10 ([#5365](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5365))
- Bump `@mantine/core` from 7.17.1 to 7.17.2 ([#5382](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5382))
- Bump `@mantine/dropzone` from 7.17.1 to 7.17.2 ([#5382](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5382))
- Bump `@mantine/form` from 7.17.1 to 7.17.2 ([#5382](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5382))
- Bump `@mantine/hooks` from 7.17.1 to 7.17.2 ([#5382](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5382))
- Bump `@mantine/modals` from 7.17.1 to 7.17.2 ([#5382](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5382))
- Bump `@mantine/notifications` from 7.17.1 to 7.17.2 ([#5382](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5382))
- Bump `@playwright/test` from 1.50.1 to 1.51.1 ([#5343](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5343), [#5406](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5406))
- Bump `@tabler/icons-react` from 3.30.0 to 3.31.0 ([#5345](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5345))
- Bump `axios` from 1.8.1 to 1.8.4 ([#5337](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5337), [#5386](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5386), [#5405](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5405))
- Bump `chromecast-api-v2` from 0.11.3 to 0.12.4
- Bump `com.fasterxml.jackson.core:jackson-databind` from 2.18.2 to 2.18.3 ([#5350](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5350))
- Bump `com.github.oshi:oshi-core` from 6.6.6 to 6.8.0 ([#5351](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5351), [#5400](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5400))
- Bump `com.puppycrawl.tools:checkstyle` from 10.21.1 to 10.21.4 ([#5348](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5348))
- Bump `eslint` from 9.21.0 to 9.22.0 ([#5384](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5384))
- Bump `FFmpeg` from `20250103 nightlies` to `7.1.1` including on Windows x86
- Bump `jna-version` from 5.16.0 to 5.17.0 ([#5380](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5380))
- Bump `org.jsoup:jsoup` from 1.18.3 to 1.19.1 ([#5349](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5349))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.12.0 to 5.12.1 ([#5378](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5378))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.12.0 to 5.12.1 ([#5378](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5378))
- Bump `org.slf4j:slf4j-api` from 2.0.16 to 2.0.17 ([#5401](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5401))
- Bump `react-router-dom` from 7.2.0 to 7.3.0 ([#5342](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5342))
- Bump `typescript-eslint` from 8.25.0 to 8.27.0 ([#5344](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5344), [#5408](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5408))
- Bump `typescript` from 5.7.3 to 5.8.2 ([#5346](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5346))
- Bump `video.js` from 8.21.0 to 8.22.0 ([#5385](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5385))
- Bump `vite` from 6.2.0 to 6.2.2 ([#5383](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5383))
- Bump `youtube-dl` from 2025.01.01 to 2025.02.28

## [14.11.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.10.1...14.11.0) (2025-03-08)

### General
- Made error notifications in the web settings and player stay open
- Made informational notifications in the web settings and player autoclose more slowly
- Migrated to Yarn Modern (corepack)
- Added dev to standalone web player
- Added full screen (F) keyboard shortcut to web player (#5308)
- Restored x86 installer
- Fixed binaries not always installing the first time on Windows (#5328)
- Fixed program data not being uninstalled on Windows
- Fixed auto updater content not fitting in window (#5194)
- Fixed a crash while scanning and browsing videos with Closed Captions (#5158)
- Fixed timer error when two players are playing at the same time (#664)
- Fixed empty #-TRANSCODE-# folder (#5315)
- Fixed downloading logs from web settings (#5316)
- Fixed TMDB ID not sending to our API

### Media players
- Fixed transcoding support in Kodi (thanks, Dušan Kazik!)
- Fixed supported H.264 level limit on Samsung C/D Series TVs (#5242)

### Translation updates via Crowdin
- Italian (59%) (thanks, bongio2!)
- Polish (55%) (thanks, Karol Szastok!)

### Dependencies
- Bump `@mantine/core` from 7.16.3 to 7.17.1 ([#5317](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5317))
- Bump `@mantine/dropzone` from 7.16.3 to 7.17.1 ([#5317](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5317))
- Bump `@mantine/form` from 7.16.3 to 7.17.1 ([#5317](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5317))
- Bump `@mantine/hooks` from 7.16.3 to 7.17.1 ([#5317](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5317))
- Bump `@mantine/modals` from 7.16.3 to 7.17.1 ([#5317](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5317))
- Bump `@mantine/notifications` from 7.16.3 to 7.17.1 ([#5317](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5317))
- Bump `@playwright/test` from 1.49.0 to 1.50.1 ([#5320](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5320))
- Bump `@types/lodash` from 4.17.15 to 4.17.16 ([#5318](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5318))
- Bump `@types/react-dom` from 18.3.1 to 19.0.4
- Bump `@types/react` from 18.3.12 to 19.0.10
- Bump `axios` from 1.7.9 to 1.8.1 ([#5319](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5319))
- Bump `ch.qos.logback:logback-classic` from 1.5.16 to 1.5.17 ([#5323](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5323))
- Bump `ch.qos.logback:logback-core` from 1.5.16 to 1.5.17 ([#5323](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5323))
- Bump `com.fasterxml.jackson.core:jackson-databind` from 2.18.0 to 2.18.2 ([#5141](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5141))
- Bump `com.google.code.gson:gson` from 2.11.0 to 2.12.1 ([#5325](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5325))
- Bump `commons-logging:commons-logging` from 1.3.4 to 1.3.5 ([#5326](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5326))
- Bump `dangoslen/dependabot-changelog-helper` from 3 to 4 ([#5327](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5327))
- Bump `eslint-plugin-react-hooks` from 5.1.0 to 5.2.0 ([#5321](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5321))
- Bump `eslint-plugin-react-refresh` from 0.4.16 to 0.4.19
- Bump `eslint-plugin-react` from 7.37.3 to 7.37.4
- Bump `eslint` from 9.16.0 to 9.21.0
- Bump `Node.js` from 20.12.2 to 20.18.3
- Bump `org.apache.maven.plugins:maven-compiler-plugin` from 3.13.0 to 3.14.0 ([#5324](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5324))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.5.1 to 3.5.2 ([#5089](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5089))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.11.4 to 5.12.0 ([#5322](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5322))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.11.4 to 5.12.0 ([#5322](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5322))
- Bump `org.jupnp:org.jupnp` from 3.0.2 to 3.0.3
- Bump `react-dom` from 18.3.1 to 19.0.0
- Bump `react-movable` from 3.4.0 to 3.4.1
- Bump `react-router-dom` from 6.28.0 to 7.2.0
- Bump `react` from 18.3.1 to 19.0.0
- Bump `typescript-eslint` from 8.18.1 to 8.25.0
- Bump `vite` from 5.4.12 to 6.2.0
- Bump `yarn` from 4.5.3 to 4.6.0

## [14.10.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.10.0...14.10.1) (2025-02-11)

### General
- Increased browsing and scanning speed
- Fixed server crash while browsing and scanning
- Fixed support for transcoding web streams
- Fixed support for long file paths (above 255 characters) on Windows (again)

### Translation updates via Crowdin
- Bulgarian (41%) (thanks, Lyubomir Simeonov!)
- German (88%) (thanks, roland.graf!)
- Italian (57%) (thanks, Manuele Camilletti!)

### Dependencies
- Bump `@mantine/core` from 7.15.2 to 7.16.3 ([#5248](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5248), [#5261](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5261), [#5278](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5278))
- Bump `@mantine/dropzone` from 7.15.2 to 7.16.3 ([#5248](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5248), [#5261](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5261), [#5278](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5278))
- Bump `@mantine/form` from 7.15.2 to 7.16.3 ([#5248](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5248), [#5261](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5261), [#5278](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5278))
- Bump `@mantine/hooks` from 7.15.2 to 7.16.3 ([#5248](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5248), [#5261](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5261), [#5278](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5278))
- Bump `@mantine/modals` from 7.15.2 to 7.16.3 ([#5248](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5248), [#5261](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5261), [#5278](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5278))
- Bump `@mantine/notifications` from 7.15.2 to 7.16.3 ([#5248](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5248), [#5261](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5261), [#5278](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5278))
- Bump `@types/lodash` from 4.17.14 to 4.17.15 ([#5271](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5271))
- Bump `com.github.oshi:oshi-core` from 6.6.5 to 6.6.6 ([#5260](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5260))
- Bump `com.google.guava` from 23.0 to 33.4.0
- Bump `commons-codec:commons-codec` from 1.17.1 to 1.17.2 ([#5237](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5237))
- Bump `Java Runtime Environment` from 17.0.13+12 to 17.0.14+10
- Bump `react-movable` from 3.3.1 to 3.4.0 ([#5279](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5279))
- Bump `typescript` from 5.7.2 to 5.7.3 ([#5239](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5239))
- Bump `vite` from 5.4.11 to 5.4.12 ([#5254](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5254))
- Removed `java-properties-to-json`

## [14.10.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.9.0...14.10.0) (2025-01-12)

### General
- Made the taskbar tooltip use the custom server name
- Extended UPnP CreateObject / ImportUri support
- Fixed various x86_64 Windows installer problems
- Fixed database update bugs
- Fixed external subtitles not working since 14.6.0
- Fixed YouTube channel/video support
- Fixed saving API configuration via web settings
- Fixed setting selected renderers via web settings
- Fixed duplicate key setting via web settings
- Fixed support for long file paths (above 255 characters) on Windows

### Media players
- Added streaming support for AAC (main) to LG TVs
- Added detection of Samsung D6400 TVs from Europe and North America
- Added detection of Samsung ES6100 TVs from Asia and North America
- Added detection of Samsung ES6595 TVs from Asia and North America
- Added detection of Samsung J55xx TVs from Asia and North America
- Added detection of more Samsung TVs, Blu-ray players and home theater systems from Asia 
- Added detection of Samsung Q9 TVs from Asia and North America
- Added detection of Samsung 2018 QLED TVs (Q6, Q7 and Q8)
- Added detection of more Samsung 2019+ TVs of all types and locations
- Expanded support for Yamaha RN500 (thanks, jps92!)

### Translation updates via Crowdin
- French (100%) (thanks, Fredo1650!)
- Spanish (66%) (thanks, MarcosHO!)

### Dependencies
- Bump `@mantine/core` from 7.15.1 to 7.15.2 ([#5210](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5210))
- Bump `@mantine/dropzone` from 7.15.1 to 7.15.2 ([#5210](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5210))
- Bump `@mantine/form` from 7.15.1 to 7.15.2 ([#5210](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5210))
- Bump `@mantine/hooks` from 7.15.1 to 7.15.2 ([#5210](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5210))
- Bump `@mantine/modals` from 7.15.1 to 7.15.2 ([#5210](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5210))
- Bump `@mantine/notifications` from 7.15.1 to 7.15.2 ([#5210](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5210))
- Bump `@types/lodash` from 4.17.13 to 4.17.14 ([#5228](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5228))
- Bump `ch.qos.logback:logback-classic` from 1.5.15 to 1.5.16 ([#5227](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5227))
- Bump `ch.qos.logback:logback-core` from 1.5.15 to 1.5.16 ([#5227](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5227))
- Bump `com.puppycrawl.tools:checkstyle` from 10.21.0 to 10.21.1 ([#5209](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5209))
- Bump `eslint-plugin-react-hooks` from 5.0.0 to 5.1.0 ([#5160](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5160))
- Bump `eslint-plugin-react` from 7.37.2 to 7.37.3 ([#5229](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5229))
- Bump `FFmpeg` from 7.0.2 to 20250103 nightlies
- Bump `jna-version` from 5.15.0 to 5.16.0 ([#5208](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5208))
- Bump `MediaInfo` from 24.06 to 24.12
- Bump `youtube-dl` from 2024.08.07 to 2025.01.01

## [14.9.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.8.0...14.9.0) (2024-12-24)

### General
- Added new icons to web player, for example:

  ![new icons](./changelog-images/14.9.0-icons.png)
- Added 4K Videos folder in the Media Library
- Added auto-updating to the new Windows 64-bit releases
- Fixed missing media info during UPnP searching
- Fixed web player and settings development workflow
- Fixed many different parsing mistakes when using FFmpeg parser
- Fixed broken streaming for web resources
- Started running tests on newer infrastructure (macOS ARM architecture and Ubuntu 24.04)
- Renamed releases going forwards for better readability

### Media players
- Added renderer configs for LG FHD LED-backlit LCD TVs
- Added renderer configs for LG NANO (LED-backlit with added green layer) TVs
- Added renderer configs for LG QNED (MiniLED) TVs

### Translation updates via Crowdin
- Czech (100%)
- Finnish (67%) (thanks, Esko Gardner!)
- French (99%) (thanks, Fredo1650!)
- Korean (100%) (thanks, VenusGirl!)
- Norwegian (35%) (thanks, kalimalenia!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@mantine/core` from 7.14.1 to 7.15.1 ([#5146](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5146), [#5159](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5159))
- Bump `@mantine/dropzone` from 7.14.1 to 7.15.1 ([#5146](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5146), [#5159](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5159))
- Bump `@mantine/form` from 7.14.1 to 7.15.1 ([#5146](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5146), [#5159](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5159))
- Bump `@mantine/hooks` from 7.14.1 to 7.15.1 ([#5146](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5146), [#5159](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5159))
- Bump `@mantine/modals` from 7.14.1 to 7.15.1 ([#5146](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5146), [#5159](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5159))
- Bump `@mantine/notifications` from 7.14.1 to 7.15.1 ([#5146](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5146), [#5159](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5159))
- Bump `@playwright/test` from 1.48.2 to 1.49.0 ([#5125](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5125))
- Bump `@vitejs/plugin-react` from 4.3.3 to 4.3.4 ([#5177](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5177))
- Bump `axios` from 1.7.7 to 1.7.9 ([#5155](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5155))
- Bump `ch.qos.logback:logback-classic` from 1.5.12 to 1.5.15 ([#5176](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5176), [#5184](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5184))
- Bump `ch.qos.logback:logback-core` from 1.5.12 to 1.5.15 ([#5176](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5176), [#5184](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5184))
- Bump `com.puppycrawl.tools:checkstyle` from 10.20.1 to 10.21.0 ([#5144](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5144), [#5185](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5185))
- Bump `eslint-plugin-react-refresh` from 0.4.14 to 0.4.16 ([#5154](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5154))
- Bump `eslint` from 9.13.0 to 9.16.0 ([#5139](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5139))
- Bump `nanoid` from 3.3.7 to 3.3.8 ([#5157](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5157))
- Bump `org.apache.commons:commons-text` from 1.12.0 to 1.13.0 ([#5163](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5163))
- Bump `org.eclipse.jetty:jetty-client` from 12.0.15 to 12.0.16 ([#5162](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5162))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.0.15 to 12.0.16 ([#5162](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5162))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.0.15 to 12.0.16 ([#5162](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5162))
- Bump `org.jsoup:jsoup` from 1.18.1 to 1.18.3 ([#5145](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5145))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.11.3 to 5.11.4 ([#5175](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5175))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.11.3 to 5.11.4 ([#5175](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5175))
- Bump `typescript-eslint` from 8.14.0 to 8.18.1 ([#5140](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5140), [#5183](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5183))
- Bump `video.js` from 8.19.1 to 8.21.0 ([#5147](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5147), [#5153](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5153))

## [14.8.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.7.0...14.8.0) (2024-11-25)

### General
- Added keyboard shortcuts for web player (#5081) (thanks, @SpitFire-666!)
- Added titles to the web player and settings (#5039) (thanks, @SpitFire-666!)
- Added Patreon button to automatic updater, to allow our patrons to update more easily:
  ![updated automatic updater](./changelog-images/14.8.0-auto-update.png)
- Added new x86-64 Windows installer
- Added portable install option to the new Windows installer
- Added current user install option to new Windows installer
- Added update mode to new Windows installer
- Changed default shared folders on Linux to the user's video/music/pictures instead of their home folder (#5095) (thanks, @ryncor21!)
- Improved browsing performance
- Fixed UPnP genre
- Fixed excessive logging by default
- Fixed archive file handling (#5025) (thanks, seisuke!)
- Fixed not parsing media in archives
- Fixed web player not working when API lookups are disabled (#5094) (thanks, @ryncor21!)
- Fixed VS Code debugging missing task on macOS
- Fixed not using all users installation directory on Windows
- Fixed all users install on Windows not sharing all users directory

### Media players
- Renamed VLC iOS renderer to indicate it is for macOS too
- Fixed seeking in transcoded videos on LG TVs

### Translation updates via Crowdin
- Czech (100%)
- Finnish (67%) (thanks, Esko Gardner!)
- Hungarian (89%) (thanks, Zoltán Rózsa!)
- Korean (100%) (thanks, VenusGirl!)
- Portuguese (80%) (thanks, Filipe Boleto!)
- Russian (91%) (thanks, Dmitry Yerokhin!)
- Slovak (48%) (thanks, Patrn!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@eslint/plugin-kit` from 0.2.0 to 0.2.3 ([#5110](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5110))
- Bump `@mantine/core` from 7.13.4 to 7.14.1 ([#5108](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5108), [#5116](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5116))
- Bump `@mantine/dropzone` from 7.13.4 to 7.14.1 ([#5108](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5108), [#5116](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5116))
- Bump `@mantine/form` from 7.13.4 to 7.14.1 ([#5108](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5108), [#5116](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5116))
- Bump `@mantine/hooks` from 7.13.4 to 7.14.1 ([#5108](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5108), [#5116](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5116))
- Bump `@mantine/modals` from 7.13.4 to 7.14.1 ([#5108](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5108), [#5116](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5116))
- Bump `@mantine/notifications` from 7.13.4 to 7.14.1 ([#5108](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5108), [#5116](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5116))
- Bump `@types/lodash` from 4.17.12 to 4.17.13 ([#5090](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5090))
- Bump `com.puppycrawl.tools:checkstyle` from 10.19.0 to 10.20.1 ([#5128](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5128))
- Bump `com.zaxxer:HikariCP` from 6.0.0 to 6.2.1 ([#5104](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5104), [#5123](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5123))
- Bump `commons-io:commons-io` from 2.17.0 to 2.18.0 ([#5129](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5129))
- Bump `cross-spawn` from 7.0.3 to 7.0.5 ([#5112](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5112))
- Bump `eslint-plugin-react-hooks` from 4.6.2 to 5.0.0 ([#5031](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5031))
- Bump `eslint-plugin-react-refresh` from 0.4.13 to 0.4.14 ([#5092](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5092))
- Bump `org.eclipse.jetty:jetty-client` from 12.0.14 to 12.0.15 ([#5122](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5122))
- Bump `org.eclipse.jetty.ee10:jetty-ee10-servlet` from 12.0.14 to 12.0.15 ([#5122](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5122))
- Bump `org.eclipse.jetty.http2:jetty-http2-server` from 12.0.14 to 12.0.15 ([#5122](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5122))
- Bump `org.junit.jupiter:junit-jupiter-api` from 5.11.2 to 5.11.3 ([#5087](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5087))
- Bump `react-router-dom` from 6.27.0 to 6.28.0 ([#5118](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5118))
- Bump `typescript-eslint` from 8.12.1 to 8.14.0 ([#5106](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5106))
- Bump `typescript` from 5.6.3 to 5.7.2 ([#5127](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5127))
- Bump `vite` from 5.4.9 to 5.4.11 ([#5107](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5107))

## [14.7.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.6.0...14.7.0) (2024-10-29)

### General
- Started releasing AppImages (thanks, @Samueru-sama and @Twig6943!)
- Extended UPnP CreateObject / ImportUri support
- Removed Netty dependency
- Updated TMDB API schemas to 24/09/2024
- Fixed URI bug when using TMDB directly
- Fixed not playing videos without audio tracks (#5014) (thanks, Nothsor!)
- Fixed not playing videos when transcoding on some players (#4919, #5015) (thanks, mykeehu, SpitFire-666, and wolfgangsaul!)
- Logging improvements

### Media players
- Samsung TVs: Fixed thumbnails not updating (thanks, Fredo1650!)
- LG TVs: Fixed not directly playing non-mod4 (resolution divisible by 4) videos
- LG TVs: Fixed playback of DivX and XviD videos (thanks, Dušan Kazik!)

### Translation updates via Crowdin
- Afrikaans (12%) (thanks, Dusty Pienaar!)
- Czech (100%)
- Finnish (67%) (thanks, Esko Gardner!)
- French (100%) (thanks, Fredo1650!)
- Hungarian (64%) (thanks, Blaszlo!)
- Japanese (71%) (thanks, elepro!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (56%) (thanks, Karol Szastok!)
- Slovak (47%) (thanks Dušan!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@mantine/core` from 7.13.0 to 7.13.4 ([#5016](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5016), [#5041](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5041), [#5063](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5063))
- Bump `@mantine/dropzone` from 7.13.0 to 7.13.4 ([#5016](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5016), [#5041](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5041), [#5063](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5063))
- Bump `@mantine/form` from 7.13.0 to 7.13.4 ([#5016](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5016), [#5041](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5041), [#5063](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5063))
- Bump `@mantine/hooks` from 7.13.0 to 7.13.4 ([#5016](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5016), [#5041](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5041), [#5063](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5063))
- Bump `@mantine/modals` from 7.13.0 to 7.13.4 ([#5016](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5016), [#5041](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5041), [#5063](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5063))
- Bump `@mantine/notifications` from 7.13.0 to 7.13.4 ([#5016](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5016), [#5041](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5041), [#5063](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5063))
- Bump `@playwright/test` from 1.47.0 to 1.48.2 ([#5033](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5033), [#5043](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5043), [#5070](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5070))
- Bump `@types/lodash` from 4.17.7 to 4.17.12 ([#5030](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5030), [#5064](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5064))
- Bump `@types/react-dom` from 18.3.0 to 18.3.1 ([#5044](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5044))
- Bump `@types/react` from 18.3.10 to 18.3.12 ([#5032](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5032), [#5064](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5064))
- Bump `@vitejs/plugin-react` from 4.3.2 to 4.3.3 ([#5049](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5049))
- Bump `ch.qos.logback:logback-classic` from 1.5.8 to 1.5.12 ([#5058](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5058))
- Bump `ch.qos.logback:logback-core` from 1.5.8 to 1.5.12 ([#5058](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5058))
- Bump `com.github.oshi:oshi-core` from 6.6.4 to 6.6.5 ([#5028](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5028))
- Bump `com.puppycrawl.tools:checkstyle` from 10.18.2 to 10.19.0 ([#5072](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5072))
- Bump `com.twelvemonkeys.imageio:imageio-batik` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-bmp` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-core` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-hdr` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-icns` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-iff` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-jpeg` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-metadata` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-pcx` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-pict` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-pnm` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-psd` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-sgi` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-tga` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `com.twelvemonkeys.imageio:imageio-tiff` from 3.11.0 to 3.12.0 ([#5059](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5059))
- Bump `eslint-plugin-react-refresh` from 0.4.12 to 0.4.13 ([#5050](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5050))
- Bump `eslint-plugin-react` from 7.36.1 to 7.37.2 ([#5019](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5019), [#5065](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5065))
- Bump `eslint` from 9.11.0 to 9.13.0 ([#5017](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5017), [#5069](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5069))
- Bump `jetty.version` from 12.0.13 to 12.0.14 ([#5022](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5022))
- Bump `JRE` to 17.0.13+12
- Bump `junit5.version` from 5.11.1 to 5.11.2 ([#5020](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5020))
- Bump `NSIS` from 3.09 to 3.10
- Bump `org.apache.maven.plugins:maven-checkstyle-plugin` from 3.5.0 to 3.6.0 ([#5074](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5074))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.5.0 to 3.5.1 ([#5021](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5021))
- Bump `org.apache.xmlgraphics:batik-svgrasterizer` from 1.17 to 1.18 ([#5029](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5029))
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.4.1 to 3.5.0 ([#5060](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5060))
- Bump `org.junit.jupiter:junit-jupiter-engine` from 5.11.2 to 5.11.3 ([#5080](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5080))
- Bump `react-router-dom` from 6.26.1 to 6.27.0 ([#5003](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5003), [#5034](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5034))
- Bump `tsMuxeR` to 2024-06-06-02-00-53
- Bump `typescript-eslint` from 8.7.0 to 8.12.1 ([#5079](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5079))
- Bump `typescript` from 5.6.2 to 5.6.3 ([#5047](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5047))
- Bump `video.js` from 8.17.4 to 8.19.1 ([#5042](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5042), [#5068](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5068))
- Bump `vite` from 5.4.7 to 5.4.9 ([#5018](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5018), [#5048](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5048))

## [14.6.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.5.1...14.6.0) (2024-10-02)

### General
- Improved the filename matcher and prettifier for better API matches
- Improved performance
- Fixed thumbnails not parsed by new media server engine (#4968)
- Fixed the A-to-Z folder generation feature (#4937) (thanks, radioresearch!)
- Fixed database errors causing API metadata to not save (#4963)

### Media players
- Fixed Samsung 2021+ TV detection which fixes video playback errors (#4952) (thanks, Fredo1650!)

### Translation updates via Crowdin
- French approvals (6%) (thanks, A.D.!)
- Hungarian (60%) (thanks, Blaszlo!)

### Dependencies
- Bump `@mantine/core` from 7.12.2 to 7.13.0 ([#5002](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5002))
- Bump `@mantine/dropzone` from 7.12.2 to 7.13.0 ([#5002](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5002))
- Bump `@mantine/form` from 7.12.2 to 7.13.0 ([#5002](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5002))
- Bump `@mantine/hooks` from 7.12.2 to 7.13.0 ([#5002](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5002))
- Bump `@mantine/modals` from 7.12.2 to 7.13.0 ([#5002](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5002))
- Bump `@mantine/notifications` from 7.12.2 to 7.13.0 ([#5002](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5002))
- Bump `@types/react` from 18.3.5 to 18.3.10 ([#4986](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4986), [#5006](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5006))
- Bump `@vitejs/plugin-react` from 4.3.1 to 4.3.2 ([#5005](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5005))
- Bump `com.fasterxml.jackson.core:jackson-databind` from 2.17.2 to 2.18.0 ([#5009](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5009))
- Bump `com.github.eirslett:frontend-maven-plugin` from 1.15.0 to 1.15.1 ([#4983](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4983))
- Bump `com.puppycrawl.tools:checkstyle` from 10.18.1 to 10.18.2 ([#5007](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5007))
- Bump `com.zaxxer:HikariCP` from 5.1.0 to 6.0.0 ([#5010](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5010))
- Bump `commons-io:commons-io` from 2.16.1 to 2.17.0 ([#4982](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4982))
- Bump `eslint` from 9.10.0 to 9.11.0 ([#4988](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4988))
- Bump `junit5.version` from 5.11.0 to 5.11.1 ([#5008](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5008))
- Bump `rollup` from 4.21.0 to 4.22.4 ([#4996](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4996))
- Bump `typescript-eslint` from 8.6.0 to 8.7.0 ([#5004](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/5004))
- Bump `typescript` from 5.5.4 to 5.6.2 ([#4984](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4984))
- Bump `video.js` from 8.17.3 to 8.17.4 ([#4985](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4985))
- Bump `vite` from 5.4.6 to 5.4.7 ([#4987](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4987))

## [14.5.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.5.0...14.5.1) (2024-09-22)

### General
- Improved speed of file parsing, browsing and scanning
- Fixed database update failure (#4884 and #4937) (thanks, @dberkham and @radioresearch)
- Fixed excessive CPU use by log file compressor (#4939)
- Fixed frontend development proxy
- Fixed E-AC3 detection for mixed streams
- Fixed recursive error on file removal
- Fixed broken FFmpeg transcoding for media players that need padding added to videos (#4950)

### Translation updates via Crowdin
- Slovak (46%) (thanks, Dušan!)

### Dependencies
- Bump `@mantine/core` from 7.12.1 to 7.12.2 ([#4944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4944))
- Bump `@mantine/dropzone` from 7.12.1 to 7.12.2 ([#4944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4944))
- Bump `@mantine/form` from 7.12.1 to 7.12.2 ([#4944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4944))
- Bump `@mantine/hooks` from 7.12.1 to 7.12.2 ([#4944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4944))
- Bump `@mantine/modals` from 7.12.1 to 7.12.2 ([#4944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4944))
- Bump `@mantine/notifications` from 7.12.1 to 7.12.2 ([#4944](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4944))
- Bump `@playwright/test` from 1.46.1 to 1.47.0 ([#4960](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4960))
- Bump `@types/react` from 18.3.4 to 18.3.5 ([#4946](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4946))
- Bump `axios` from 1.7.5 to 1.7.7 ([#4945](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4945))
- Bump `com.github.oshi:oshi-core` from 6.6.3 to 6.6.4 ([#4972](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4972))
- Bump `com.puppycrawl.tools:checkstyle` from 10.18.0 to 10.18.1 ([#4942](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4942))
- Bump `de.sfuhrm:radiobrowser4j` from 3.0.1 to 3.1.0 ([#4940](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4940))
- Bump `eslint-plugin-react-refresh` from 0.4.9 to 0.4.12 ([#4962](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4962), [#4973](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4973))
- Bump `eslint-plugin-react` from 7.35.0 to 7.36.1 ([#4975](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4975))
- Bump `eslint` from 9.9.1 to 9.10.0 ([#4959](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4959))
- Bump `FFmpeg` from 7.0.1 to 7.0.2
- Bump `jetty.version` from 12.0.12 to 12.0.13 ([#4958](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4958))
- Bump `jna-version` from 5.14.0 to 5.15.0 ([#4971](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4971))
- Bump `logback-version` from 1.5.7 to 1.5.8 ([#4957](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4957))
- Bump `micromatch` from 4.0.7 to 4.0.8 ([#4933](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4933))
- Bump `org.apache.commons:commons-lang3` from 3.16.0 to 3.17.0 ([#4941](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4941))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.4.0 to 3.5.0 ([#4943](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4943))
- Bump `typescript-eslint` from 8.1.0 to 8.6.0 ([#4949](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4949), [#4977](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4977))
- Bump `vite` from 5.4.2 to 5.4.6 ([#4961](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4961), [#4976](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4976), [#4978](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4978))

## [14.5.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.4.0...14.5.0) (2024-08-26)

### General
- Added RadioBrowser metadata lookup for audio streams
- Added supports for playlists inside playlists
- Fixed videos not marked as fully played when they are stopped (#4887)
- Fixed automatic updater not working (#4899) (thanks, DasSmeagle and Gehi14!)
- Fixed broken transcoding on some media players (#4901) (thanks, binary512!)
- Fixed video quality on some media players (#4922) (thanks, hego, KONTROLMASTER, latimers and Putzo1234!)
- Fixed FFmpeg not deferring to tsMuxeR when it should
- Fixed support for remuxing supported video streams

### Media players
- Improved support for AAC audio streams in video files on PS3

### Translation updates via Crowdin
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@mantine/core` from 7.11.2 to 7.12.1 ([#4907](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4907))
- Bump `@mantine/dropzone` from 7.11.2 to 7.12.1 ([#4907](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4907))
- Bump `@mantine/form` from 7.11.2 to 7.12.1 ([#4907](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4907))
- Bump `@mantine/hooks` from 7.11.2 to 7.12.1 ([#4907](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4907))
- Bump `@mantine/modals` from 7.11.2 to 7.12.1 ([#4907](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4907))
- Bump `@mantine/notifications` from 7.11.2 to 7.12.1 ([#4907](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4907))
- Bump `@playwright/test` from 1.46.0 to 1.46.1 ([#4910](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4910))
- Bump `@types/react` from 18.3.3 to 18.3.4 ([#4924](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4924))
- Bump `axios` from 1.7.2 to 1.7.5 ([#4903](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4903), [#4927](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4927))
- Bump `com.github.oshi:oshi-core` from 6.6.2 to 6.6.3 ([#4931](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4931))
- Bump `com.h2database:h2` from 2.3.230 to 2.3.232 ([#4913](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4913))
- Bump `com.puppycrawl.tools:checkstyle` from 10.17.0 to 10.18.0 ([#4930](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4930))
- Bump `commons-logging:commons-logging` from 1.3.3 to 1.3.4 ([#4932](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4932))
- Bump `eslint-plugin-react` from 7.34.3 to 7.35.0 ([#4895](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4895))
- Bump `eslint` from 9.8.0 to 9.9.1 ([#4911](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4911), [#4928](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4928))
- Bump `junit5.version` from 5.10.3 to 5.11.0 ([#4916](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4916))
- Bump `logback-version` from 1.5.6 to 1.5.7 ([#4915](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4915))
- Bump `org.apache.commons:commons-lang3` from 3.15.0 to 3.16.0 ([#4890](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4890))
- Bump `org.apache.maven.plugins:maven-checkstyle-plugin` from 3.4.0 to 3.5.0 ([#4929](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4929))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.3.1 to 3.4.0 ([#4914](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4914))
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.3.0 to 3.4.1 ([#4904](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4904))
- Bump `org.slf4j:slf4j-api` from 2.0.13 to 2.0.16 ([#4889](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4889))
- Bump `react-router-dom` from 6.26.0 to 6.26.1 ([#4908](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4908))
- Bump `typescript-eslint` from 8.0.0 to 8.1.0 ([#4912](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4912))
- Bump `video.js` from 8.17.1 to 8.17.3 ([#4906](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4906))
- Bump `vite` from 5.3.1 to 5.4.2 ([#4909](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4909), [#4926](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4926))

## [14.4.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.3.0...14.4.0) (2024-08-10)

### General
- Added support for adding video feeds from YouTube Handle URLs:
  ![adding youtube via handle](./changelog-images/14.4.0-add-youtube-handle.png)
- Improved video quality when transcoding to H.265
- Improved design of Shared Content tab:
  ![adding youtube via handle](./changelog-images/14.4.0-shared-content.png)
- Fixed video feeds (#4807, #4872 and #3134) (thanks, Demonsthere and ums-user!)
- Fixed MP4 transcoding compatibility
- Fixed browser settings crash when server is restarted
- Fixed UMS crash during drive scan (#4859) (thanks, sherebiahtishbi!)
- Fixed video feed names not being parsed when added via web settings (#4865)
- Fixed TV series metadata remote refresh (#4867)
- Fixed wrong thumbnails being served (#4820) (thanks, xeophyte!)
- Fixed duplicate files and folders being added when changes are made (#4860) (thanks, KYFHO22!)
- Added tests to protect against regressions
- Made E2E tests run faster

### Translation updates via Crowdin
- Chinese Simplified (58%) (thanks, PenGoFox!)
- Hungarian (54%) (thanks, Kovács Bálint!)

### Dependencies
- Bump `@playwright/test` from 1.44.1 to 1.45.3 ([#4861](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4861))
- Bump `@types/lodash` from 4.17.5 to 4.17.7 ([#4845](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4845))
- Bump `com.github.oshi:oshi-core` from 6.6.1 to 6.6.2 ([#4863](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4863))
- Bump `com.h2database:h2` from 2.2.224 to 2.3.230 ([#4840](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4840))
- Bump `commons-codec:commons-codec` from 1.17.0 to 1.17.1 ([#4841](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4841))
- Bump `eslint-plugin-react-refresh` from 0.4.8 to 0.4.9 ([#4875](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4875))
- Bump `eslint` from 8.57.0 to 9.8.0 ([#4858](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4858))
- Bump `jetty.version` from 12.0.11 to 12.0.12 ([#4876](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4876))
- Bump `JRE` from 17.0.11+10 to 17.0.12+10
- Bump `org.apache.commons:commons-lang3` from 3.14.0 to 3.15.0 ([#4839](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4839))
- Bump `react-movable` from 3.2.0 to 3.3.1 ([#4843](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4843))
- Bump `react-router-dom` from 6.23.1 to 6.26.0 ([#4868](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4868))
- Bump `typescript` from 5.5.2 to 5.5.4 ([#4842](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4842), [#4862](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4862))
- Bump `yarn` from 4.3.1 to 4.4.0
- Bump `youtube-dl` from 2024.07.11 to 2024.08.07

## [14.3.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.2.1...14.3.0) (2024-07-21)

### General
- Added season names to folders:
  ![season names](./changelog-images/14-3-0-season-names.png)
- Improved folder scanning speed (#4778)
- Made new Media Server engine (Jetty+) the default
- Fixed video player not fitting in browser window (#4832)
- Fixed folder sorting (#4814) (thanks, Mandy D!)
- Added automatic launch instructions for web settings in VS Code

### Media players
- Added renderer config for Sony Bravia XR series TVs
- Added fallback renderer config for Sony Bravia TVs
- Improved support for and detection of Samsung TVs including 2024 models

### Translation updates via Crowdin
- Hungarian (50%) (thanks, LZsolt75!)

### Dependencies
- Bump `@mantine/core` from 7.10.2 to 7.11.2 ([#4818](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4818))
- Bump `@mantine/dropzone` from 7.10.2 to 7.11.2 ([#4818](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4818))
- Bump `@mantine/form` from 7.10.2 to 7.11.2 ([#4818](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4818))
- Bump `@mantine/hooks` from 7.10.2 to 7.11.2 ([#4818](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4818))
- Bump `@mantine/modals` from 7.10.2 to 7.11.2 ([#4818](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4818))
- Bump `@mantine/notifications` from 7.10.2 to 7.11.2 ([#4818](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4818))
- Bump `commons-logging:commons-logging` from 1.3.2 to 1.3.3 ([#4799](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4799))
- Bump `eslint-plugin-react-refresh` from 0.4.7 to 0.4.8 ([#4817](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4817))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.3.0 to 3.3.1 ([#4816](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4816))
- Bump `video.js` from 8.16.0 to 8.16.1 ([#4794](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4794))
- Bump `youtube-dl` from 2021.12.17 to 2024.07.11

## [14.2.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.2.0...14.2.1) (2024-07-11)

### General
- Fixed broken transcoding to renderers that do not support 10-bit video (#4797)
- Fixed UMS not using default OS languages if only web settings is used (#4788)
- Fixed file sorting options not working (#4698) (thanks, mykeehu!)
- Fixed file sort order changing directions
- Fixed broken web settings on Linux (#4803)

### Dependencies
- Bump `jetty.version` from 12.0.10 to 12.0.11 ([#4801](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4801))
- Bump `junit5.version` from 5.10.2 to 5.10.3 ([#4796](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4796))
- Bump `MediaInfo` from 24.01.1 to 24.06

## [14.2.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.1.0...14.2.0) (2024-06-29)

### General
- Added ability to customize FFmpeg Audio options (#1323)
- Improved start time when transcoding audio
- Fixed fully played status not updating when file has reached the end (#4728) (thanks, Fredo1650!)
- Improved speed while transcoding via FFmpeg
- Run eslint on build
- Migrated eslint configuration to flat config format (ESLint v8/v9)
- Fixed virtual folders like "Filter by..." appearing in alphabetical order instead of at the top (#4771)
- Fixed not parsing disc number for audio files
- Made FFmpeg output HDR and DV metadata when transcoding

### Media players
- Added configuration to set the maximum H.264 level supported
- Added configuration to set the maximum H.265 level supported
- Added support for specifying Dolby AC-4 audio codec support
- Added support for specifying AV1 (AOMedia Video 1) video codec support
- Improved support for Samsung OLED TVs
- Improved H.264 support on Sony PlayStation 4

### Translation updates via Crowdin
- Chinese Traditional (57%) (thanks, hugoalh!)
- Japanese (79%) (thanks, marudosurdo!)
- Vietnamese (14%) (thanks, Kiên Dương Đức!)

### Dependencies
- Bump `@mantine/core` from 7.10.1 to 7.10.2 ([#4763](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4763))
- Bump `@mantine/dropzone` from 7.10.1 to 7.10.2 ([#4763](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4763))
- Bump `@mantine/form` from 7.10.1 to 7.10.2 ([#4763](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4763))
- Bump `@mantine/hooks` from 7.10.1 to 7.10.2 ([#4763](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4763))
- Bump `@mantine/modals` from 7.10.1 to 7.10.2 ([#4763](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4763))
- Bump `@mantine/notifications` from 7.10.1 to 7.10.2 ([#4763](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4763))
- Bump `@playwright/test` from 1.44.0 to 1.44.1 ([#4781](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4781))
- Bump `@types/lodash` from 4.17.4 to 4.17.5 ([#4750](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4750))
- Bump `@typescript-eslint/eslint-plugin` from 7.11.0 to 7.12.0 ([#4747](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4747))
- Bump `@typescript-eslint/parser` from 7.11.0 to 7.12.0 ([#4747](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4747))
- Bump `@vitejs/plugin-react` from 4.3.0 to 4.3.1 ([#4751](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4751))
- Bump `com.google.code.gson:gson` from 2.10.1 to 2.11.0 ([#4745](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4745))
- Bump `eslint-plugin-react` from 7.34.1 to 7.34.3 ([#4764](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4764), [#4783](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4783))
- Bump `FFmpeg` from 6.1 to 7.0.1
- Bump `jetty.version` from 12.0.9 to 12.0.10 ([#4743](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4743))
- Bump `org.apache.maven.plugins:maven-checkstyle-plugin` from 3.3.1 to 3.4.0 ([#4746](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4746))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.2.5 to 3.3.0 ([#4761](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4761))
- Bump `org.jupnp:org.jupnp` from 3.0.1 to 3.0.2 ([#4672](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4672))
- Bump `twelvemonkeys-imageio-version` from 3.10.1 to 3.11.0 ([#4744](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4744))
- Bump `typescript-eslint` from 7.12.0 to 7.13.1 ([#4774](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4774))
- Bump `typescript` from 5.4.5 to 5.5.2 ([#4784](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4784))
- Bump `video.js` from 8.14.0 to 8.16.0 ([#4748](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4748), [#4782](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4782))
- Bump `vite` from 5.2.11 to 5.3.1 ([#4766](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4766))

## [14.1.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.0.2...14.1.0) (2024-06-05)

### General
- Added Specials folder for TV Series
- Jetty is now a selectable media server engine, with JUPnP+
- The web interface / web player are now served by Jetty
- Improved scanning and browsing speed
- Improved browsing responsiveness during scans
- Implemented CDS UpdateObject base functionality for audio
- Fixed TV episodes sorting (#4694) (thanks, MEGAKNIGHT88!)
- Fixed sorting by date (#4698) (thanks, mykeehu!)
- Improved web interface build speed with Vite
- General bugfixes
- Removed the JDK HTTP servlet server personal implementation

### Media players
- Fixed support for media players (like some Samsung TVs) that rely on X_GetFeatureList (#4713) (thanks, si70so15!)

### Translation updates via Crowdin
- Japanese (52%) (thanks, mict213!)
- Portuguese (62%) (thanks, paulo santos!)

### Dependencies
- Bump `@mantine/core` from 7.10.0 to 7.10.1 ([#4718](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4718))
- Bump `@mantine/dropzone` from 7.10.0 to 7.10.1 ([#4718](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4718))
- Bump `@mantine/form` from 7.10.0 to 7.10.1 ([#4718](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4718))
- Bump `@mantine/hooks` from 7.10.0 to 7.10.1 ([#4718](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4718))
- Bump `@mantine/modals` from 7.10.0 to 7.10.1 ([#4718](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4718))
- Bump `@mantine/notifications` from 7.10.0 to 7.10.1 ([#4718](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4718))
- Bump `@types/lodash` from 4.17.1 to 4.17.4 ([#4706](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4706))
- Bump `@types/react` from 18.3.1 to 18.3.3 ([#4720](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4720))
- Bump `@typescript-eslint/eslint-plugin` from 7.9.0 to 7.11.0 ([#4705](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4705), [#4719](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4719))
- Bump `@typescript-eslint/parser` from 7.9.0 to 7.11.0 ([#4705](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4705), [#4719](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4719))
- Bump `axios` from 1.6.8 to 1.7.2 ([#4721](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4721))
- Bump `com.github.oshi:oshi-core` from 6.6.0 to 6.6.1 ([#4710](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4710))
- Bump `com.ibm.icu:icu4j` from 74.2 to 75.1 ([#4673](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4673))
- Bump `com.puppycrawl.tools:checkstyle` from 10.12.7 to 10.17.0 ([#4723](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4723))
- Bump `com.sun.xml.bind:jaxb-impl` from 4.0.4 to 4.0.5 ([#4711](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4711))
- Bump `commons-logging:commons-logging` from 1.2 to 1.3.2 ([#4726](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4726))
- Bump `io.github.git-commit-id:git-commit-id-maven-plugin` from 7.0.0 to 8.0.2 ([#4624](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4624))
- Bump `jetty.version` from 12.0.8 to 12.0.9 ([#4724](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4724))
- Bump `mantine` from 7.5.3 to 7.10.0 ([#4704](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4704))
- Bump `Node.js` from 18.14.0 to 20.12.2
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.2.0 to 3.3.0 ([#4709](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4709))
- Bump `org.digitalmediaserver:nsis-maven-plugin` from 1.0.5 to 1.0.6 ([#4675](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4675))
- Bump `org.jupnp:org.jupnp.support` from 2.7.1 to 3.0.2 ([#4672](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4672))
- Bump `tmdbapi` from 0.2 to 0.3 ([#4663](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4663))
- Bump `video.js` from 8.12.0 to 8.14.0
- Bump `yarn` from 4.1.1 to 4.2.2

## [14.0.2](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.0.1...14.0.2) (2024-06-05)

### General

- Fixed TV series folders appearing in Media Library for content that is not shared (#4715)

## [14.0.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.0.0...14.0.1) (2024-05-25)

### General

- Improve speed of HLS transcoding with hardware acceleration (#4534)
- Fixed broken directory access on some hardware architectures and devices (#4650 and #4653)
- Fixed broken Crowdin string on About tab (#4668)
- Fixed broken media push-to-device feature (#4682)

### Renderers
- Fixed seeking in transcoded videos on Samsung UHD TVs (#4272) (thanks, Alexey Borzov!)

### Translation updates via Crowdin
- Danish (62%) (thanks, GurliGebis!)
- French (100%) (thanks, Fredo1650!)
- Hungarian (49%) (thanks, Benedek Tóth!)
- Korean (100%) (thanks, VenusGirl!)
- Portuguese (61%) (thanks, paulo santos!)
- Portuguese (Brazilian) (75%) (thanks, Mauro.A!)
- Russian (100%) (thanks, Олег Лойко!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump `@playwright/test` from 1.43.1 to 1.44.0 ([#4678](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4678))
- Bump `@testing-library/jest-dom` from 6.4.2 to 6.4.5 ([#4629](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4629))
- Bump `@types/lodash` from 4.17.0 to 4.17.1 ([#4632](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4632))
- Bump `@types/node` from 18.19.31 to 18.19.33 ([#4646](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4646))
- Bump `@types/react-dom` from 18.2.25 to 18.3.0 ([#4631](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4631))
- Bump `@typescript-eslint/eslint-plugin` from 7.7.1 to 7.9.0 ([#4628](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4628), [#4676](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4676))
- Bump `@typescript-eslint/parser` from 7.7.1 to 7.9.0 ([#4628](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4628), [#4676](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4676))
- Bump `com.fasterxml.jackson.core:jackson-databind` from 2.16.1 to 2.17.1 ([#4627](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4627))
- Bump `com.github.oshi:oshi-core` from 6.5.0 to 6.6.0 ([#4626](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4626))
- Bump `com.sun.xml.messaging.saaj:saaj-impl` from 3.0.3 to 3.0.4 ([#4674](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4674))
- Bump `commons-codec:commons-codec` from 1.16.0 to 1.17.0 ([#4623](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4623))
- Bump `junit5.version` from 5.10.1 to 5.10.2 ([#4625](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4625))
- Bump `react-dom` from 18.2.0 to 18.3.1 ([#4631](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4631))
- Bump `react-router-dom` from 6.23.0 to 6.23.1 ([#4679](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4679))
- Bump `version` from 18.2 to 18.3 ([#4631](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4631))
- Bump `video.js` from 8.10.0 to 8.12.0 ([#4677](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4677))

## [14.0.0 - Since 13.10.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.10.1...14.0.0) (2024-05-11)

### General
- Added ability to block/allow renderers in web settings
- Added ability to block/allow network devices in web settings
- Added ability to set whether renderers or network devices are blocked or allowed by default
- Added ability to link people to renderers for independent playback tracking
- Added ability to restrict share content to certain groups
- Added ability to mark TV series and files as fully played on the web interface
- Added option to use TMDB directly for faster and more accurate metadata lookups using your own TMDB API key
- Added broadcasting of SystemUpdateId over UPnP (GENA) for better folder change-detection on supporting renderers
- File status is saved per-user
- Added status line on web interface
- Added flag for movie/tv countries
- Added original movie/tv series title and country if not same as title
- Added Rating bar
- Added option to sort by rating in Media Library
- Added a warning that the offline help pages are not maintained with a link to the maintained https://support.universalmediaserver.com
- Added caching to translations
- Added status text to splash screen
- Added ability to select and edit multiple shared contents
- Added more control over user permissions in the web settings
- Added ability for user accounts to have avatars
- Toggling advanced settings on the old GUI does not need a program restart anymore
- Changing language on the old GUI does not need a program restart anymore
- Improved program icons on HiDPI and Retina screens
- Improved Windows installer appearance on HiDPI screens
- Updated browser logos
- Added DisableAllTranscoding setting to old GUI
- Reorganized some settings on the old GUI to match the new one
- Made API metadata insertion more stable
- Improved device discovery stability and speed
- Improved memory use bar on the web interface
- Improved selection of video quality on web player
- Removed ability to disable the local cache
- Improved drag and drop on Shared Content tab on web settings
- Improved TV series matching and lookups
- Improved database cleanup step
- Fixed failed playback due to expired IDs via DLNA (files now remember their IDs)
- Fixed TV series sometimes not being set for episodes
- Fixed thumbnail handling bugs
- Fixed FirstAirDate and LastAirDate for TV series
- Fixed unplayed videos being marked as fully played while browsing via some renderers
- Fixed wrong HLS audio bitrate
- Fixed MusicBrainz lookup errors
- Fixed dates in the changelog (thanks, @Martinius79!)
- Refactored to remove deprecated code use

### Translation updates via Crowdin
- Arabic (42%) (thanks, AnethDr, Cod3 and Mustafa Saad!)
- Catalan (61%) (thanks, Antoni Grau i Quellos!)
- Czech (94%) (thanks, JustPOSPAK!)
- Danish (62%) (thanks, g33z3r and GurliGebis!)
- English (UK) (50%) (thanks, Carter Davis and Pete Russell!)
- Finnish (70%) (thanks, Esko Gardner and Oskari Lavinto!)
- French (94%) (thanks, Fredo1650!)
- German (88%) (thanks, Franz Frömel and pipin!)
- Japanese (52%) (thanks, elepro!)
- Korean (95%) (thanks, VenusGirl and yc ryu)
- Polish (58%) (thanks, Karol Szastok!)
- Portuguese (58%) (thanks, Hélio Guilherme and mariopinto!)
- Portuguese (Brazilian) (69%) (thanks, Mauro.A!)
- Russian (94%) (thanks, Олег Лойко!)
- Spanish (67%) (thanks, AkaNix, Danilo and Darío criado Rodríguez!)
- Swedish (49%) (thanks, Henrik Mattsson-Mårn!)
- Turkish (94%) (thanks, Burak Yavuz!)
- Vietnamese (11%) (thanks, VuGaCoMat!)

### Renderers
- Added support for the Linn app on iOS/Android
- Added support for Lumin devices
- Added support for Naim Mu-So Qb wireless music system
- Improved support for Samsung The Frame TVs
- Improved transcoding support on Samsung OLED TVs

### Dependencies
- Bump `@testing-library/react` from 15.0.2 to 15.0.6 ([#4621](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4621))
- Bump `@types/react` from 18.2.79 to 18.3.1 ([#4618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4618))
- Bump `com.github.oshi:oshi-core` to v6.5.0
- Bump `git-commit-id-maven-plugin` to 7.0.0
- Bump `h2database` to 2.2.224
- Bump `jakarta`.servlet-api to 6.0.0
- Bump `jwt-decode` to v4
- Bump `Mantine` to v7, which:
  - Improves performance of the web interface
  - Improves RTL language support
  - Uses your system light/dark mode preference
- Bump `NSIS` to v3
- Bump `nsis-maven-plugin` to v1.0.5
- Bump `org.digitalmediaserver:crowdin-maven-plugin` from 0.4.1 to 2.0.0 ([#4546](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4546)) (thanks, @Nadahar!)
- Bump `react` from 18.2.0 to 18.3.1 ([#4618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4618))
- Bump `react-router-dom` from 6.22.3 to 6.23.0 ([#4616](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4616))
- Bump `version` from 18.2 to 18.3 ([#4618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4618))
- Bump `video.js` from 8.8.0 to 8.10.0 ([#4422](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4422))
- Bump `web-vitals` to 3.5.0
- Bump `yarn` to v4, which improves install performance by 3x

## [14.0.0 - Since 14.0.0-b1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/14.0.0-b1...14.0.0) (2024-05-11)

### General
- Added menu option to clear all renderer/device filter settings
- Added check to prevent non-localhost from setting the device filter to "blocked by default", because they will be blocked after clicking
- Added status text to splash screen
- Refresh data after device filter settings change
- Improved program icons on HiDPI and Retina screens
- Improved Windows installer appearance on HiDPI screens
- Fixed TV series sometimes not being set for episodes
- Refactored to remove deprecated code use
- Updated browser logos
- Fixed response on web player when directory has been deleted
- Fixed scanning unshared parent directories
- Added a warning that the offline help pages are not maintained
- Added a link to the new maintained documentation at https://support.universalmediaserver.com
- Added caching to translations
- Fixed scanning ignored directories
- Fixed broken folder browsing over time
- Toggling advanced settings on the old GUI does not need a program restart anymore
- Changing language on the old GUI does not need a program restart anymore
- Added DisableAllTranscoding setting to old GUI
- Reorganized some settings on the old GUI to match the new one
- Made API metadata insertion more stable
- Improved device discovery stability and speed
- Fixed unplayed videos being marked as fully played while browsing via some renderers
- Fixed wrong HLS audio bitrate
- Fixed MusicBrainz lookup errors
- Stability improvements
- Logging improvements
- All changes from 13.10.0 and 13.10.1

### Renderers
- Added support for the Linn app on iOS/Android
- Added support for Lumin devices
- Added support for Naim Mu-So Qb wireless music system

### Translation updates via Crowdin
- Arabic (42%) (thanks, AnethDr, Cod3 and Mustafa Saad!)
- Catalan (61%) (thanks, Antoni Grau i Quellos!)
- Czech (94%) (thanks, JustPOSPAK!)
- Danish (62%) (thanks, g33z3r and GurliGebis!)
- German (88%) (thanks, Franz Frömel and pipin!)
- English (UK) (50%) (thanks, Carter Davis!)
- Finnish (70%) (thanks, Esko Gardner and Oskari Lavinto!)
- French (94%) (thanks, Fredo1650!)
- Japanese (52%) (thanks, elepro!)
- Korean (95%) (thanks, VenusGirl and yc ryu)
- Polish (58%) (thanks, Karol Szastok!)
- Portuguese (58%) (thanks, Hélio Guilherme and mariopinto!)
- Portuguese (Brazilian) (69%) (thanks, Mauro.A!)
- Russian (94%) (thanks, Олег Лойко!)
- Spanish (67%) (thanks, AkaNix, Danilo and Darío criado Rodríguez!)
- Swedish (49%) (thanks, Henrik Mattsson-Mårn!)
- Turkish (94%) (thanks, Burak Yavuz!)
- Vietnamese (11%) (thanks, VuGaCoMat!)

### Dependencies
- Bump `@testing-library/react` from 15.0.2 to 15.0.6 ([#4621](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4621))
- Bump `@types/react` from 18.2.79 to 18.3.1 ([#4618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4618))
- Bump `com.github.oshi:oshi-core` to v6.5.0
- Bump `mantine` from 7.4.0 to 7.5.3
- Bump `org.digitalmediaserver:crowdin-maven-plugin` from 0.4.1 to 2.0.0 ([#4546](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4546))
- Bump `react` from 18.2.0 to 18.3.1 ([#4618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4618))
- Bump `react-router-dom` from 6.22.3 to 6.23.0 ([#4616](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4616))
- Bump `version` from 18.2 to 18.3 ([#4618](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4618))
- Bump `video.js` from 8.8.0 to 8.10.0 ([#4422](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4422))
- Bump `yarn` from 4.0.2 to 4.1.1

### Dependencies

## [13.10.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.10.0...v13.10.1) (2024-04-30)

### General
- Fixed MP4 and WMV transcoding
- Fixed MKV detection on some renderers
- Fixed detection of Dolby Vision hvc1 variant
- Fixed FFmpeg not remuxing E-AC3 when supported
- Fixed videos being incorrectly marked as fully played

### Renderers
- Improved support for MP4 files on Samsung QLED TVs
- Improved detection of Samsung QLED TVs
- Fixed playback of H.264 videos over level 4.2 on PS4

### Dependencies
- Bump `@testing-library/react` from 14.2.1 to 15.0.2 ([#4583](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4583))
- Bump `@types/lodash` from 4.14.202 to 4.17.0 ([#4569](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4569))
- Bump `@types/node` from 18.19.28 to 18.19.31 ([#4597](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4597))
- Bump `@types/react-dom` from 18.2.23 to 18.2.25 ([#4596](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4596))
- Bump `@types/react` from 18.2.64 to 18.2.79 ([#4582](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4582), [#4598](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4598))
- Bump `@typescript-eslint/eslint-plugin` from 7.4.0 to 7.7.1 ([#4581](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4581), [#4603](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4603))
- Bump `@typescript-eslint/parser` from 7.4.0 to 7.7.1 ([#4581](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4581), [#4603](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4603))
- Bump `axios` from 1.6.7 to 1.6.8 ([#4568](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4568))
- Bump `commons-io:commons-io` from 2.16.0 to 2.16.1 ([#4585](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4585))
- Bump `JRE` from `17.0.10` to `17.0.11`
- Bump `logback-version` from 1.5.3 to 1.5.6 ([#4584](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4584), [#4599](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4599))
- Bump `org.apache.commons:commons-text` from 1.11.0 to 1.12.0 ([#4600](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4600))
- Bump `org.slf4j:slf4j-api` from 2.0.12 to 2.0.13 ([#4586](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4586))
- Bump `tar` from 6.2.0 to 6.2.1 ([#4575](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4575))
- Bump `typescript` from 5.4.3 to 5.4.5 ([#4570](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4570), [#4595](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4595))

## [13.10.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.9.0...v13.10.0) (2024-04-02)

### General
- Added MP4-H265-AC3 transcoding output option
- Allow FFmpeg to mux Dolby Vision streams if the renderer supports it
- Improved transcoding speed
- Improved speed of parsing MP4/MOV files
- Remux non-AC-3 audio regardless of AC-3 setting
- Updates to INSTALL.txt (#4409) (thanks, easleydp!)
- Fixed broken transcoding when scaling (#4507) (thanks, future-figs!)

### Dependencies
- Bump `@emotion/react` from 11.11.3 to 11.11.4 ([#4538](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4538))
- Bump `@playwright/test` from 1.40.1 to 1.42.1 ([#4397](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4397), [#4416](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4416), [#4449](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4449), [#4519](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4519))
- Bump `@testing-library/jest-dom` from 6.2.0 to 6.4.2 ([#4417](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4417), [#4423](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4423), [#4455](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4455))
- Bump `@testing-library/react` from 14.1.2 to 14.2.1 ([#4488](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4488))
- Bump `@types/jest` from 29.5.11 to 29.5.12 ([#4482](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4482))
- Bump `@types/node` from 18.19.4 to 18.19.28 ([#4462](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4462), [#4490](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4490), [#4502](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4502), [#4540](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4540), [#4558](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4558))
- Bump `@types/react-color` from 3.0.11 to 3.0.12 ([#4518](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4518))
- Bump `@types/react-dom` from 18.2.18 to 18.2.23 ([#4469](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4469), [#4550](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4550), [#4561](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4561))
- Bump `@types/react` from 18.2.47 to 18.2.64 ([#4392](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4392), [#4468](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4468), [#4505](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4505), [#4530](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4530))
- Bump `@typescript-eslint/eslint-plugin` from 6.17.0 to 7.4.0 ([#4376](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4376), [#4391](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4391), [#4464](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4464), [#4479](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4479), [#4495](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4495), [#4516](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4516), [#4527](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4527), [#4537](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4537), [#4548](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4548), [#4557](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4557))
- Bump `@typescript-eslint/parser` from 6.17.0 to 7.4.0 ([#4365](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4365), [#4419](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4419), [#4459](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4459), [#4479](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4479), [#4495](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4495), [#4516](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4516), [#4527](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4527), [#4537](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4537), [#4548](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4548), [#4557](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4557))
- Bump `actions/cache` from 3 to 4 ([#4400](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4400))
- Bump `axios` from 1.6.4 to 1.6.7 ([#4349](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4349), [#4434](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4434))
- Bump `commons-io:commons-io` from 2.15.1 to 2.16.0 ([#4562](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4562))
- Bump `dorny/paths-filter` from 2 to 3 ([#4429](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4429))
- Bump `eslint` from 8.56.0 to 8.57.0 ([#4503](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4503))
- Bump `express` from 4.18.2 to 4.19.2 ([#4552](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4552))
- Bump `FFmpeg` from 6.1 to 2024-02-22
- Bump `follow-redirects` from 1.15.4 to 1.15.6 ([#4535](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4535))
- Bump `ip` from 2.0.0 to 2.0.1 ([#4498](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4498))
- Bump `JRE` from 17.0.9 to 17.0.10
- Bump `logback-version` from 1.4.14 to 1.5.3 ([#4484](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4484), [#4525](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4525))
- Bump `MediaInfo` from 23.10 to 24.01.1
- Bump `org.apache.maven.plugins:maven-assembly-plugin` from 3.6.0 to 3.7.1 ([#4526](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4526), [#4545](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4545))
- Bump `org.apache.maven.plugins:maven-compiler-plugin` from 3.12.1 to 3.13.0 ([#4547](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4547))
- Bump `org.apache.maven.plugins:maven-surefire-plugin` from 3.2.3 to 3.2.5 ([#4371](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4371))
- Bump `org.codehaus.mojo:exec-maven-plugin` from 3.1.1 to 3.2.0 ([#4504](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4504))
- Bump `org.eclipse.angus:angus-activation` from 2.0.1 to 2.0.2 ([#4514](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4514))
- Bump `org.mockito:mockito-core` from 5.8.0 to 5.11.0 ([#4426](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4426), [#4515](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4515))
- Bump `org.mockito:mockito-junit-jupiter` from 5.8.0 to 5.11.0 ([#4388](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4388), [#4425](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4425), [#4513](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4513))
- Bump `org.slf4j:slf4j-api` from 2.0.10 to 2.0.12 ([#4364](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4364), [#4450](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4450))
- Bump `react-movable` from 3.0.4 to 3.2.0 ([#4517](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4517))
- Bump `react-router-dom` from 6.21.1 to 6.22.3 ([#4380](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4380), [#4408](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4408), [#4465](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4465), [#4485](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4485), [#4549](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4549))
- Bump `videojs-contrib-quality-levels` from 4.0.0 to 4.1.0 ([#4560](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4560))
- Bump `web-vitals` from 3.5.1 to 3.5.2 ([#4435](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4435))
- Bump `webpack-dev-middleware` from 5.3.3 to 5.3.4 ([#4543](https://github.com/UniversalMediaServer/UniversalMediaServer/pull/4543))

## [14.0.0-b1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.8.1...14.0.0-b1) (2023-12-08)

### General
- Added ability to block/allow renderers in web settings
- Added ability to block/allow network devices in web settings
- Added ability to set whether renderers or network devices are blocked or allowed by default
- Added ability to link people to renderers for independent playback tracking
- Added ability to restrict share content to certain groups
- Added option to use TMDB directly for faster and more accurate metadata lookups using your own TMDB API key
- File status is saved per-user
- Added status line on webgui
- Added flag for movie/tv countries
- Added original movie/tv series title and country if not same as title
- Added Rating bar
- Added option to sort by rating in Media Library
- Improved memory use bar on the web interface
- Added ability for user accounts to have avatars
- Improved selection of video quality on web player
- Removed ability to disable the local cache
- Improved drag and drop on Shared Content tab on web settings
- Added ability to select and edit multiple shared contents
- Added more control over user permissions in the web settings
- Fixed failed playback due to expired IDs via DLNA (files now remember their IDs)
- Improved TV series matching and lookups
- Improved database cleanup step
- Fixed thumbnail handling bugs
- Fixed FirstAirDate and LastAirDate for TV series

### Translation updates via Crowdin
- Danish (60%) (thanks, GurliGebis!)
- English (UK) (51%) (thanks, Pete Russell!)
- French (100%)
- Korean (100%) (thanks, VenusGirl!)
- Portuguese (Brazilian) (70%) (thanks, Mauro.A!)
- Russian (100%) (thanks, Олег Лойко!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Renderers
- Improved support for Samsung The Frame TVs
- Improved transcoding support on Samsung OLED TVs

### Dependencies
- Updated git-commit-id-maven-plugin to 7.0.0
- Updated h2database to 2.2.224
- Updated jakarta.servlet-api to 6.0.0
- Updated jwt-decode to v4
- Updated Mantine to v7.4.0, which:
  - Improves performance of the web interface
  - Improves RTL language support
  - Uses your system light/dark mode preference
- Updated NSIS to v3
- Updated nsis-maven-plugin to v1.0.5
- Updated typescript to 5.3.3
- Updated yarn to v4, which improves install performance by 3x
- Updated web-vitals to 3.5.0

## [13.9.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.8.1...v13.9.0) (2024-01-05)

### General
- Added ability to shut down computer from web settings (thanks, wolfhaus!)
- Added detection of DTS:X including the IMAX variant
- Fixed incorrectly detecting some sports events as movies
- Fixed various documentation typos (thanks, luzpaz!)
- Fixed detection of DTS-HD
- Fixed auto updater
- Removed broken access control that crept in from v14, whoops
- Improved performance of CI

### Renderers
- Improved support for LG 2023+ TVs

### Dependencies
- lock file maintenance
- update actions/setup-java action to v4
- update dependency @emotion/react to v11.11.3
- update dependency @testing-library/jest-dom to v6.2.0
- update dependency @testing-library/user-event to v14.5.2
- update dependency @types/node to v18.19.4
- update dependency @types/react to v18.2.46
- update dependency @types/react-dom to v18.2.18
- update dependency @types/react-color to v3.0.11
- update dependency axios to v1.6.3
- update dependency com.fasterxml.jackson.core:jackson-databind to v2.16.1
- update dependency com.github.eirslett:frontend-maven-plugin to v1.15.0
- update dependency com.github.oshi:oshi-core to v6.4.10
- update dependency com.ibm.icu:icu4j to v74.2 
- update dependency com.puppycrawl.tools:checkstyle to v10.12.7
- update dependency eslint to v8.56.0
- update dependency org.apache.maven.plugins:maven-compiler-plugin to v3.12.1
- update dependency org.apache.maven.plugins:maven-surefire-plugin to v3.2.3
- update dependency org.slf4j:slf4j-api to v2.0.10
- update dependency react-router-dom to v6.21.1
- update dependency stylis to v4.3.1
- update dependency web-vitals to v3.5.1
- update jna monorepo to v5.14.0
- update logback-version to v1.4.14
- update mockito monorepo to v5.8.0
- update typescript-eslint monorepo to v6.17.0 

## [13.8.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.8.0...13.8.1) (2023-12-08)

### General
- Fixed transcoding on renderers with MediaInfo=false
- Added ability to add end-to-end web browser tests on Chrome, Firefox and Safari via Playwright
- Improved logging detail and test coverage (thanks, Priyanka Ghosh Dastidar!)
- Made server tests not run when only front-end code has changed

### Translation updates via Crowdin
- English (UK) (49%) (thanks, Pete Russell!)
- Estonian (13%) (thanks, Avernys!)
- French (100%) (thanks, Fredo1650!)
- Romanian (48%) (thanks, Bogdan Ungureanu!)
- Spanish (61%) (thanks, Diego León Giraldo Gómez!)

### Dependencies
- Bump FFmpeg to 6.1
- Bump Java to 17.0.9+11
- Bump MediaInfo to 23.10
- lock file maintenance
- update dependency @testing-library/jest-dom to v6.1.5
- update dependency @testing-library/react to v14.1.2
- update dependency @types/jest to v29.5.11
- update dependency @types/lodash to v4.14.202
- update dependency @types/node to v18.18.13
- update dependency @types/react to v18.2.40
- update dependency @types/react-color to v3.0.10
- update dependency @types/videojs-hls-quality-selector to v1.1.3
- update dependency axios to v1.6.2
- update dependency ch.qos.logback:logback-classic to v1.4.12
- update dependency com.drewnoakes:metadata-extractor to v2.19.0
- update dependency com.fasterxml.jackson.core:jackson-databind to v2.16.0
- update dependency com.github.eirslett:frontend-maven-plugin to v1.14.2
- update dependency com.github.oshi:oshi-core to v6.4.8
- update dependency com.ibm.icu:icu4j to v74
- update dependency com.puppycrawl.tools:checkstyle to v10.12.5
- update dependency com.sun.xml.messaging.saaj:saaj-impl to v3.0.3
- update dependency com.zaxxer:hikaricp to v5.1.0
- update dependency commons-io:commons-io to v2.15.1
- update dependency eslint to v8.54.0
- update dependency org.apache.commons:commons-lang3 to v3.14.0
- update dependency org.apache.commons:commons-text to v1.11.0
- update dependency org.apache.maven.plugins:maven-checkstyle-plugin to v3.3.1
- update dependency org.apache.maven.plugins:maven-surefire-plugin to v3.2.2
- update dependency org.codehaus.mojo:exec-maven-plugin to v3.1.1
- update dependency react-router-dom to v6.20.1
- update junit5 monorepo to v5.10.1
- update react monorepo
- update twelvemonkeys-imageio-version to v3.10.1
- update typescript-eslint monorepo to v6.12.0
- update yarn to v3.7.0

## [13.8.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.7.0...13.8.0) (2023-10-21)

### General
- System tray icon indicates when an update is available (thanks, Ty Lovejoy!)
- Faster playback start and seeking via tsMuxeR
- Fixed broken language parsing for locale-specific variants, like "en (US)" or "fr (CA)"
- Fixed incorrect DLNA.ORG_PN values for transcoded video
- Fixed deferring to tsMuxeR when video codec is not supported
- Fixed settings changes not saving
- Fixed using MPEG-2 DLNA.ORG_PN value for H.265 videos
- Fixed some Android-based renderers being incorrectly detected as Pigasus
- Fixed order of results in Media Library when sorted by date (thanks for reporting, stnnzp!)
- Fixed migration of IP Filter settings from v12 (thanks, dytlzl!)
- Fixed UPnP search responses
- Fixed Live Subtitles folder showing in front page of web player (#3669) (thanks, Priyanka Ghosh Dastidar!)

### Renderers
- Fixed video support on some Samsung TVs (thanks, Fredo1650!)

### Dependencies
- lock file maintenance
- update actions/checkout action to v4
- update dependency @testing-library/jest-dom to v6.1.4
- update dependency @testing-library/user-event to v14.5.1
- update dependency @types/jest to v29.5.6
- update dependency @types/lodash to v4.14.200
- update dependency @types/node to v18.18.6
- update dependency @types/react to v18.2.22
- update dependency @types/react-color to v3.0.9
- update dependency @types/videojs-hls-quality-selector to v1.1.2
- update dependency axios to v1.5.1
- update dependency com.fasterxml.jackson.core:jackson-databind to v2.15.3
- update dependency com.github.eirslett:frontend-maven-plugin to v1.14.0
- update dependency com.github.oshi:oshi-core to v6.4.6
- update dependency com.puppycrawl.tools:checkstyle to v10.12.4
- update dependency com.sun.xml.bind:jaxb-impl to v4.0.4
- update dependency commons-io:commons-io to v2.14.0
- update dependency eslint to v8.51.0
- update dependency org.apache.maven.plugins:maven-enforcer-plugin to v3.4.1
- update dependency org.slf4j:slf4j-api to v2.0.9
- update dependency react-router-dom to v6.16.0 
- update mantine monorepo packages to v6.0.21
- update react monorepo
- Update tsMuxeR to 2023-09-20-01-52-31
- update typescript-eslint monorepo to v6.7.5
- update yarn to v3.6.4

## [13.7.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.6.0...13.7.0) (2023-09-06)

### General
- Fixed security vulnerabilities
- Fixed unnecessary transcoding in some situations
- Fixed sending incorrect colorDepth for some videos
- Fixed check for external subtitles format support
- Fixed Windows 11 sleep delay time
- Fixed Fully Played feature not working on certain devices (#3947) (thanks, Fredo1650!)
- Fixed bugs with video playback on web player

### Renderers
- Fixed EAC3 (Dolby Digital Plus) support on some Samsung TVs (#4039) (thanks, Fredo1650!)

### Translation updates via Crowdin
- Catalan (57%) (thanks, Ramon Fonts Oliveras!)
- English (United Kingdom) (47%) (thanks, Pete Russell!)
- German (100%) (thanks, Da Ma and Marco Kubitza (Kubi)!)
- Hungarian (57%) (thanks, Zan1456!)
- Italian (67%) (thanks, sisar4!)
- Norwegian (40%) (thanks, Fredrik Sk!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump JRE to 17.0.8.1+1
- lock file maintenance
- update dependency @testing-library/jest-dom to v6
- update dependency @types/jest to v29.5.4
- update dependency @types/lodash to v4.14.197
- update dependency @types/node to v18.17.13
- update dependency @types/react to v18.2.21
- update dependency axios to v1.5.0
- update dependency com.github.oshi:oshi-core to v6.4.5
- update dependency com.puppycrawl.tools:checkstyle to v10.12.3
- update dependency eslint to v8.48.0
- update dependency eslint-plugin-react to v7.33.2
- update dependency org.apache.maven.plugins:maven-enforcer-plugin to v3.4.0
- update dependency react-router-dom to v6.15.0
- update dependency typescript to v5.2.2
- update dependency video.js to v8.5.2
- update logback-version to v1.4.11
- update mantine monorepo packages to v6.0.19
- update typescript-eslint monorepo to v6.5.0
- update yarn to v3.6.3

## [13.6.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.5.0...13.6.0) (2023-07-29)

### General
- Added support for automatic muxing of HDR streams for better video quality (e.g. Dolby Vision in MKV on LG TVs)
- Improved parsing of SDTV filenames
- Improved FFmpeg engine performance
- Improved support for video playback on Safari
- Fixed H.265 muxing via tsMuxeR
- Fixed support for latest MediaInfo versions
- Fixed recognition of renderers by UUID
- Fixed name of playing file not showing up on old status tab
- Fixed security vulnerabilities
- Fixed thumbnail generation bugs (thanks, Chris Kroells!)
- Fixed deferring to tsMuxeR when FFmpeg can mux the video
- Fixed frozen media browsing
- Fixed RTL language support in web settings
- Added logging of subtitles default and forced details

### Renderers
- Added support for Dolby Vision in MKV on LG TVs
- Fixed detection of VLC for macOS
- Fixed native Opus audio support on LG TVs
- Fixed native AVI/XviD support on Fetch TV, LG TVs, Panasonic DMR, and Sony TVs

### Translation updates via Crowdin
- Removed inconsistent trailing dot (thanks, Paul Furlet!)
- Afrikaans (13%) (thanks, HencoSmit!)
- Bulgarian (49%) (thanks, Dremski!)
- Catalan (57%) (thanks, Antoni Grau i Quellos!)
- Czech (82%)
- Danish (64%) (thanks, GurliGebis!)
- Finnish (64%) (thanks, Esko Gardner!)
- Korean (63%) (thanks, VenusGirl!)
- Polish (62%) (thanks, Karol Szastok!)
- Portuguese, Brazilian (66%) (thanks, Mauro.A and Vyctor Oliveira!)
- Russian (77%) (thanks, Олег Лойко!)
- Turkish (87%) (thanks, Burak Yavuz!)
- Ukrainian (20%) (thanks, Paul Furlet!)

### Dependencies
- lock file maintenance
- Bump FFmpeg and tsMuxeR to latest
- Bump MediaInfo to 23.06
- Bump semver from 6.3.0 to 6.3.1
- update dependency @testing-library/jest-dom to v5.17.0
- update dependency @types/jest to v29.5.3
- update dependency @types/lodash to v4.14.196
- update dependency @types/node to v18.17.1
- update dependency @types/react to v18.2.17
- update dependency com.github.eirslett:frontend-maven-plugin to v1.13.4
- update dependency com.github.junrar:junrar to v7.5.5
- update dependency com.github.oshi:oshi-core to v6.4.4
- update dependency eslint to v8.46.0
- update dependency eslint-plugin-react to v7.33.0
- update dependency org.apache.commons:commons-lang3 to v3.13.0
- update dependency org.jupnp:org.jupnp to v2.7.1
- update dependency react-router-dom to v6.14.2
- update dependency web-vitals to v3.4.0
- update junit5 monorepo to v5.10.0
- update mantine monorepo packages to v6.0.17
- update react monorepo
- update typescript-eslint monorepo to v6.2.0
- update dependency video.js to v8.5.1
- update yarn to v3.6.1

## [13.5.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.4.1...13.5.0) (2023-07-04)

### General
- Added support for default and forced flags on subtitles on web player
- Improve handling of web interface when server is offline
- Fixed metadata not displaying when Media Library folder is disabled
- Fixed subtitles without titles not working on web player
- Formatting (thanks, RichardIcecube!)
- Logging improvements

### Renderers
- Fix H.265 support on Freebox (thanks, ouaklafoud!)

### Dependencies
- lock file maintenance
- update dependency @emotion/react to v11.11.1
- update dependency @types/node to v18.16.18
- update dependency @types/react to v18.2.14
- update dependency com.ibm.icu:icu4j to v73.2
- update dependency com.puppycrawl.tools:checkstyle to v10.12.1
- update dependency com.sun.xml.bind-version to v4.0.3
- update dependency commons-io:commons-io to v2.13.0
- update dependency eslint to v8.43.0
- update dependency frontend-maven-plugin to 1.13.3
- update dependency hls.js to v1.4.6
- update dependency mantine to v6.0.15
- update dependency net.coobird:thumbnailator to v0.4.20
- update dependency react-router-dom to v6.14.1
- update dependency stylis to v4.3.0
- update dependency typescript to v5.1.6
- update logback-version to v1.4.8
- update typescript-eslint monorepo to v5.60.1
- update video.js to 8.5.0
- update videojs-contrib-quality-levels to 4.0.0
- update yarn to v3.6.0

## [13.4.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.4.0...13.4.1) (2023-06-07)

### General

- Fixed broken SystemUpdateId update
- Fixed broken filename parsing with some HDR files
- Fixed web player video playback bugs
- Fixed security vulnerabilities
- Fixed muxing Dolby Vision with tsMuxeR
- Updated Javadocs (thanks, RichardIcecube!)

### Translation updates via Crowdin
- Bulgarian (47%) (thanks, STOYAN STOYANOV!)
- Catalan (57%) (thanks, Antoni Grau i Quellos!)
- Danish (64%) (thanks, GurliGebis!)
- Japanese (59%) (thanks, was0914!)
- Swedish (51%) (thanks, Erik Karlsson!)

### Dependencies
- lock file maintenance
- update dependency @emotion/react to v11.11.0 
- update dependency @types/jest to v29.5.2
- update dependency @types/lodash to v4.14.195
- update dependency @types/node to v18.16.16
- update dependency @types/react to v18.2.8
- update dependency @types/react-dom to v18.2.4
- update dependency @types/video.js to v7.3.52
- update dependency axios to v1.4.0
- update dependency com.fasterxml.jackson.core:jackson-databind to v2.15.2
- update dependency com.github.oshi:oshi-core to v6.4.3
- update dependency com.puppycrawl.tools:checkstyle to v10.12.0
- update dependency commons-io:commons-io to v2.12.0
- update dependency eslint to v8.42.0
- update dependency hls.js to v1.4.5
- update dependency org.apache.maven.plugins:maven-assembly-plugin to v3.6.0 
- update dependency org.apache.maven.plugins:maven-checkstyle-plugin to v3.3.0
- update dependency org.apache.maven.plugins:maven-surefire-plugin to v3.1.2
- update dependency react-router-dom to v6.11.2
- update dependency stylis to v4.2.0
- update dependency web-vitals to v3.3.2
- Update JRE to 17.0.7+7
- update junit5 monorepo to v5.9.3
- update logback-version to v1.4.7
- update react monorepo to v18.2.0
- Update tsMuxeR to 2023-04-13-02-05-26
- update typescript-eslint monorepo to v5.59.9
- update yarn to v3.5.1

## [13.4.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.3.0...13.4.0) (2023-04-19)

### General:
- Added Composer and Conductor to UPnP results, for better handling of classical music
- Fixed Windows 11 going to sleep too soon (#3883)
- Fixed files being marked as fully played on playback failure or media parsing requests (#1479 and #3683)
- Fixed metadata API results for some files
- Faster CI (thanks, optimizing-ci-builds!)
- Fixed crash when audio file has no audio track
- Fixed bugs with UPnP searching

### Translation updates via Crowdin
- Afrikaans (22%) (thanks, John Botes and stefan ivanov!)
- Bulgarian (79%) (thanks, stefan ivanov!)
- Chinese (Traditional) (78%) (thanks, RX78!)
- French (100%) (thanks, Archaos and Vincent Panel!)
- Japanese (94%) (thanks, elepro!)
- Ukrainian (28%) (thanks, Paul Furlet!)

### Dependencies
- lock file maintenance
- update dependency @types/jest to v29.5.0
- update dependency @types/lodash to v4.14.194
- update dependency @types/node to v18.15.11
- update dependency @types/react to v18.0.37
- update dependency axios to v1.3.5
- update dependency com.auth0:java-jwt to v4.4.0
- update dependency com.ibm.icu:icu4j to v73
- update dependency com.github.oshi:oshi-core to v6.4.1
- update dependency com.puppycrawl.tools:checkstyle to v10.9.3
- update dependency com.sun.xml.messaging.saaj:saaj-impl to v3.0.1
- update dependency eslint to v8.38.0
- update dependency hls.js to v1.4.0
- update dependency org.apache.maven.plugins:maven-enforcer-plugin to v3.3.0
- update dependency org.apache.maven.plugins:maven-resources-plugin to v3.3.1
- update dependency org.slf4j:slf4j-api to v2.0.7
- update dependency react-country-flag to v3.1.0 
- update dependency react-router-dom to v6.10.0
- update dependency typescript to v5
- update dependency web-vitals to v3.3.1
- update typescript-eslint monorepo to v5.59.0
- update yarn to v3.5.0

## [13.3.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.2.1...13.3.0) (2023-03-16)

### General:
- Added HDR video muxing to FFmpeg video engine
- Added support for UPnP searching music by genre
- Use ENTRYPOINT instead of CMD to launch on Docker (thanks, Alfonso Montero!)
- Fixed support for HLG HDR files
- Fixed compatibility for certain Dolby Vision and HDR10+ HDR profiles
- Fixed server startup error if API is enabled and down (thanks, Iridias!)
- Fixed server startup error on Linux sometimes
- Fixed detection of VLC on some non-English systems (thanks, LMS!)
- Fixed the music Artist field being set to the Performer

### Renderers:
- Fixed detection of Sony Xperia devices

### Translation updates via Crowdin
- Chinese Simplified (100%) (thanks, QI wolong!)
- Chinese Traditional (78%) (thanks, Simon Lee!)
- French (100%) (thanks, Ydrana!)
- Japanese (93%) (thanks, elepro!)
- Serbian (Cyrillic) (79%) (thanks, Bojan Maksimovic!)

### Dependencies:
- Bump all subdependencies
- update dependency @emotion/react to v11.10.6
- update dependency @testing-library/react to v14
- update dependency @types/jest to v29.4.4
- update dependency @types/node to v18.15.3
- update dependency @types/react to v18.0.28
- update dependency @types/react-dom to v18.0.11
- update dependency at.favre.lib:bcrypt to v0.10.2
- update dependency axios to v1.3.4
- update dependency com.auth0:java-jwt to v4.3.0
- update dependency com.puppycrawl.tools:checkstyle to v10.8.1
- update dependency com.rometools:rome to v2.1.0
- update dependency eslint to v8.36.0
- Update dependency hls.js to v1.3.4
- update mantine monorepo packages to v5.10.5
- update dependency org.apache.maven.plugins:maven-assembly-plugin to v3.5.0
- update dependency org.apache.maven.plugins:maven-compiler-plugin to v3.11.0
- update dependency org.apache.maven.plugins:maven-surefire-plugin to v3.0.0
- update dependency org.jupnp:org.jupnp to v2.7.0
- update dependency org.jupnp:org.jupnp.support to v2.7.0
- update dependency react-router-dom to v6.9.0
- update dependency video.js to v7.21.4
- update dependency web-vitals to v3.3.0
- update logback-version to v1.4.6
- update typescript-eslint monorepo to v5.55.0

## [13.2.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.2.0...13.2.1) (2023-02-06)

### General:
- Fixed the Show the Media Library Folder, Audio Priority, Subtitles Priority, and Show the Live Subtitles Folder settings
- Fixed web player download permissions
- Fixed unnecessary transcoding
- Fixed MEncoder defer to tsMuxeR setting
- Fixed startup error on non-semver operating systems
- Fixed the appearance of broken settings in unauthenticated mode
- Allow directories to be unselected/cleared
- Fixed broken thumbnails in Docker
- Fixed exception when folders are populated on startup
- Fixed invalid GUI package name
- Removed unused plugins for faster first build time
- Improved documentation about developer workflow

### Translation updates via Crowdin
- English (United Kingdom) (65%) (thanks, Pete Russell!)
- German (100%) (thanks, pipin!)
- Russian (100%) (thanks, Олег Лойко!)
- Ukrainian (27%) (thanks, Roman Malkov!)

### Dependencies:
- Bump all subdependencies
- Bump eslint-plugin-react to 7.32.2
- Bump http-cache-semantics from 4.1.0 to 4.1.1
- Bump MediaInfo on Windows to 22.12
- Bump Node.js to 18.14.0
- Update dependency @types/jest to v29.4.0
- Update dependency @types/node to v18.11.19
- Update dependency @types/react to v18.0.27
- Update dependency @types/video.js to v7.3.51
- Update dependency axios to v1.3.2
- Update dependency com.fasterxml.jackson.core:jackson-databind to v2.14.2
- Update dependency com.puppycrawl.tools:checkstyle to v10.7.0
- Update dependency eslint to v8.33.0
- Update dependency org.apache.maven.plugins:maven-enforcer-plugin to v3.2.1
- Update dependency typescript to v4.9.5
- Update dependency react-router-dom to v6.8.0
- Update dependency video.js to v7.21.2
- Update Mantine monorepo packages to v5.10.3
- Update typescript-eslint monorepo to v5.50.0
- Update Yarn to v3.4.1

## [13.2.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.1.0...13.2.0) (2023-01-15)

### General:
- Improved motion compensation with 2D to 3D conversion, for full details see https://iwantaholodeck.com/algorithmic-tuning-motion-and-alignment/ (thanks, threedguru!)
- Added support for KeepAspectRatio settings in 2D-to-3D converted videos (thanks, threedguru!)
- Database scanning and cleanups are triggered from shared content updates
- Fixed login screen being shown more than once in web settings (#3751) (thanks for reporting, BitEater21 and Richardk2n!)
- Fixed broken database upgrade (#3756) (thanks for reporting, mykeehu!)
- Fixed sharing of network drives (#3750) (thanks for reporting, BitEater21 and OldMan100!)
- Fixed moving and marking as fully played setting in UK English
- Fixed error causing failed startup
- Fixed unshared content not being cleaned up after scan

### Translation updates via Crowdin
- English (United Kingdom) (15%)
- Japanese (83%) (thanks, Kazunori Hamada!)
- Russian (100%) (thanks, Олег Лойко!)
- Slovak (83%) (thanks, Dušan!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies:
- Updated all subdependencies
- Update dependency com.auth0:java-jwt to v4.2.2
- Update dependency com.google.code.gson:gson to v2.10.1
- Update dependency eslint to v8.32.0
- Update dependency org.apache.maven.plugins:maven-checkstyle-plugin to v3.2.1
- Update dependency org.apache.maven.plugins:maven-pmd-plugin to v3.20.0
- Update dependency org.apache.maven.plugins:maven-project-info-reports-plugin to v3.4.2
- Update dependency react-router-dom to v6.6.2
- Update dependency web-vitals to v3.1.1
- Update jna-version to v5.13.0
- Update junit5 monorepo to v5.9.2
- Update Mantine monorepo packages to v5.10.0
- Update surefire-version to v3.0.0-M8
- Update typescript-eslint monorepo to v5.48.1

## [13.1.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.0.1...13.1.0) (2023-01-01)

### General:
- Added language support for API metadata
- Added Tagline, Rated, Year Started, and Total Seasons on web player
- Added button to TMDB and IMDb on web player
- Improved quality of 2D-to-3D conversion (thanks, threedguru!)
- Made H.265 transcoding over 2x faster
- Improved compatibility of H.264 transcoded stream via MEncoder
- Removed minimize Java GUI setting from web interface
- Fixed adding folders via old interface (#3726) (Thanks for reporting, infectormp!)
- Fixed web player server failure to start
- Fixed database metrics on close
- Fixed admin account when no auth is enabled
- Fixed ordering of TV series episodes in Media Library
- Fixed React player logos and posters
- Fixed some thumbnail bugs
- Stop using poster for Resume thumbnail
- Fixed changing language via browser
- Fixed not muxing H.264 via MEncoder when possible
- Fixed audio not playing in web player (#3130)
- Fixed web player use via proxy
- Fixed setting monitored and active states for shared content via old settings
- Fixed bugs with tsMuxeR handling H.265
- Fixed tsMuxeR deferral for certain files
- Fixed quickrun scripts not copying some files for development
- Made tests run faster on GitHub Actions
- General performance improvements

### Translation updates via Crowdin
- Chinese Traditional (77%) (thanks, Gene Wu!)
- Finnish (100%) (thanks, Esko Gardner!)
- French (97%)
- Italian (93%) (thanks, nonlosao!)
- Portuguese (Brazilian) (100%) (thanks, Mauro.A!)
- Russian (77%) (thanks, shecof!)
- Spanish (100%) (thanks, Yllelder!)

### Renderers:
- Added HDR to Supported lines in renderer configs
- Improved detection of SkyBox VR Player (thanks, threedguru!)
- Improved support for Mirascreen (thanks, Dušan Kazik!)
- Improved support for VLC for desktop and iOS (thanks, Kevin Abel!)
- Improved MP4 support on LG TVs and VLC
- Improved Dolby Vision support on LG TVs (thanks, narae0.kim from LG!)
- Fixed marking files as played when LG TVs are browsing
- Fixed Caliber support

### Dependencies:
- Update all Node.js subdependencies
- Update dependency @types/jest to v29.2.5
- Update dependency @types/node to v18.11.18
- Update dependency @types/react-dom to v18.0.10
- Update dependency axios to v1.2.2
- Update dependency com.puppycrawl.tools:checkstyle to v10.6.0
- Update dependency eslint to v8.31.0
- Update dependency mantine to 5.9.6
- Update dependency net.coobird:thumbnailator to v0.4.19
- Update dependency org.apache.httpcomponents:httpclient to v4.5.14
- Update dependency react-router-dom to v6.6.1
- Update FFmpeg to latest nightly
- Update MediaInfo to 22.12
- Update tsMuxeR to latest nightly
- Update typescript-eslint monorepo to v5.47.1
- Update Yarn to v3.3.1

## [13.0.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/13.0.0...13.0.1) (2022-12-17)

### General:
- Increased default max memory on Windows
- Fixed insertion of API metadata
- Fixed being unable to disable toggles in web settings (#3689)
- Fixed duplicate entries added to shared content on save when entries were removed
- Fixed shared content updates not saving (#3697)
- Fixed running via VS Code

### Translation updates via Crowdin
- Catalan (89%) (thanks, Toni Grau i Quellos!)
- Czech (100%)
- Korean (100%) (thanks, VenusGirl!)
- Polish (100%) (thanks, Karol Szastok!)
- Portuguese (Brazilian) (96%) (thanks, Matias Dos Reis!)
- Slovak (82%) (thanks, Filip Hanes!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies:
- Updated all Node.js subdependencies
- Update dependency @types/node to v18.11.15
- Update dependency org.slf4j:slf4j-api to v2.0.6
- Update dependency react-router-dom to v6.5.0
- Update typescript-eslint monorepo to v5.46.1

## [13.0.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/12.0.1...13.0.0) (2022-12-11)

### General:
- Added 2D to 3D conversion for virtual reality, for full details see https://iwantaholodeck.com/on-the-fly-2d-to-3d-video-conversion-with-universal-media-server-ums/
- Fixed reload button is disabled after a restart
- Fixed sometimes mixed renderer found
- Implements LINN iOS app search request for attribute upnp:artist@role=composer
- Handle UPNP:AlbumArtist
- Escape iOS Smart Punctuation apostrophe
- Fixed case-insensitive UPnP search
- Double-click on tray icon opens web settings
- Made language more clear on the right-click tray menu
- Fixed API metadata countries, plot, ratings, rated (classification), start year, tagline, total seasons, and votes
- Fixed API poster/cover images sometimes not being set
- Fixed duplicate API fetches for failed results
- Fixed star rating updates not immediately updating
- Fixed resume files with AviSynth transcoding

### Translation updates via Crowdin
- Czech (94%)
- Danish (99%) (thanks, NCAA!)
- Finnish (99%) (thanks, Esko Gardner!)
- French (94%) (thanks, SurfaceS!)
- German (93%) (thanks, jaba82!)
- Korean (94%) (thanks, VenusGirl!)
- Portuguese (100%) (thanks, mariopinto!)
- Portuguese (Brazilian) (94%) (thanks, Sandro Almeida!)
- Spanish (88%) (thanks, edwardalvarez2011!)
- Turkish (100%) (thanks, Burak Yavuz!)
- Ukrainian (26%) (thanks, Paul Furlet!)

### Renderers:
- Let LG TVs use their built-in resume only
- Fixed support for DTS on LG OLED models newer than 2019
- Avoid re-encoding x265 needlessly on LG OLEDs
- Detect more versions of VLC

### Dependencies:
- Updated all Node.js subdependencies
- Update dependency @types/jest to v29.2.4
- Update dependency @types/lodash to v4.14.191
- Update dependency @types/node to v18.11.13
- Update dependency @types/react to v18.0.26
- Update dependency @types/video.js to v7.3.50
- Update dependency axios to v1.2.1
- Update dependency com.github.oshi:oshi-core to v6.4.0
- Update dependency com.puppycrawl.tools:checkstyle to v10.5.0
- Update dependency eslint to v8.29.0
- Update dependency hls.js to v1.2.9
- Update dependency react-router-dom to v6.4.5
- Update dependency tabler-icons-react to v1.56.0
- Update dependency typescript to v4.9.4
- Update Mantine monorepo packages to v5.8.4
- Update typescript-eslint monorepo to v5.46.0

## [12.0.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/12.0.0...12.0.1) (2022-11-27)

### General:
- Fixed freeze on startup
- Fixed broken translations on startup language selection
- Fixed can't add folders via Java GUI in v12 on macOS
- Fixed not detecting Playlist additions/changes during scans
- Fixed database update/drop
- Fixed macOS repeatedly prompting for permissions
- Fixed react player logout error prevent to browse to login

### Translation updates via Crowdin
- Slovak (81%) (thanks, Dušan!)
- Spanish (92%) (thanks, Pablo Camacho!)

### Dependencies
- Update dependency @types/jest to v29.2.3
- Update dependency @types/lodash to v4.14.190
- Update dependency @types/react-dom to v18.0.9
- Update dependency axios to v1.2.0
- Update dependency com.fasterxml.jackson.core:jackson-databind to v2.14.1
- Update dependency com.github.oshi:oshi-core to v6.3.2
- Update dependency eslint to v8.28.0
- Update logback-version to v1.4.5
- Update Mantine monorepo packages to v5.8.3
- Update dependency org.slf4j:slf4j-api to v2.0.5
- Update dependency web-vitals to v3.1.0
- Update twelvemonkeys-imageio-version to v3.9.4
- Update dependency typescript to v4.9.3
- Update typescript-eslint monorepo to v5.44.0
- Update dependency video.js to v7.21.1
- Update dependency videojs-contrib-quality-levels to v2.2.1

## [12.0.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.6.0...12.0.0) (2022-11-15)

### General:
- Added a new web settings interface, which is now the supported way to add content and change settings
- Added a new web player interface, for a faster, more responsive and accessible web player
- Added shutdown computer option to the Server Settings folder
- Added user auth to web interface
- Added user groups to web interface
- Unified the Shared Content area in both Java and web interfaces
- Local database speed improvements
- Improved UPnP/DLNA support
- Consolidated configuration files, with automatic migration to the new format
- Fixed TV series never being found locally by IMDb ID
- Fixed duplicate API requests
- Fixed profile support on Docker
- Hundreds of bugfixes and performance tweaks

### Renderers:
- Support Sony Network Speakers (thanks, scanf!)

### Translation updates via Crowdin
- Afrikaans (14%) (thanks, Eugene Trumpelmann!)
- Bulgarian (83%) (thanks, ruraru!)
- Catalan (88%) (thanks, Toni Grau i Quellos!)
- Czech (100%)
- Danish (99%) (thanks, GurliGebis and NCAA!)
- German (93%) (thanks, pipin!)
- Finnish (99%) (thanks, Esko Gardner!)
- Italian (96%) (thanks, Oscar Zambotti!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (100%) (thanks, Karol Szastok!)
- Portuguese (99%) (thanks, mariopinto!)
- Portuguese (Brazilian) (99%) (thanks, Mauro.A!)
- Russian (82%) (thanks, Максим Мухачев!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump Java to 17.0.5
- Bump logback-version from 1.4.3 to 1.4.4
- Update Apache Commons Collections to 4.4
- Update com.sun.xml.messaging.saaj to 3.0.0
- Update dependency com.fasterxml.jackson.core:jackson-databind to v2.13.4.2
- Update dependency com.github.junrar:junrar to v7.5.4
- Update dependency com.github.oshi:oshi-core to v6.3.1
- Update dependency com.github.spotbugs:spotbugs-maven-plugin to v4.7.3.0
- Update dependency com.google.code.gson:gson to v2.10
- Update dependency com.ibm.icu:icu4j to v72
- Update dependency com.puppycrawl.tools:checkstyle to v10.4
- Update dependency net.coobird:thumbnailator to v0.4.18
- Update dependency pako to v2.1.0
- Update MediaInfo to 22.09
- Update twelvemonkeys-imageio-version to v3.9.3
- Removed assertj-core

## [11.6.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.5.0...11.6.0) (2022-10-05)

### General:
- Added support for reparsing modified files
- Improved filename prettifying/matching
- Improved performance
- Fixed failed parsing of files being moved/copied
- Fixed restart program reliability
- Fixed security hole
- Stop extracting metadata or doing API lookups for Live Photos in iPhone backups on macOS
- Updated all tests to junit 5

### Translation updates via Crowdin
- Spanish (97%) (thanks, Sergio Varela!)

### Dependencies
- Bump commons-text from 1.9 to 1.10.0
- Bump junit5.version from 5.9.0 to 5.9.1
- Bump logback-version from 1.4.1 to 1.4.3
- Update com.sun.xml.bind-version to v4.0.1
- Update dependency com.puppycrawl.tools:checkstyle to v10.3.4
- Update dependency org.slf4j:slf4j-api to v2.0.3

## [11.5.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.4.1...11.5.0) (2022-09-17)

### General:
- Improved video quality on Wi-Fi networks
- Persist max memory setting in Windows installer
- Fixed web player status communication
- Fixed resource leaks

### Renderers:
- Added support for Caliber radio devices (thanks, Bart Jourquin!)
- Allow seeking while transcoding on Roku devices
- Fixed sound cutting out on Panasonic TVs when transcoding

### Translation updates via Crowdin
- German (100%) (thanks, pipin!)
- Japanese (100%) (thanks, KEINOS!)
- Persian (100%) (thanks, Sadra Imam!)
- Spanish (97%) (thanks, Luis Alberto García Díaz!)
- Ukrainian (31%) (thanks, Alexandr Opara!)

### Dependencies
- Updated checkstyle to v10.3.3
- Bump FFmpeg to latest
- Bump jackson-databind from 2.13.3 to 2.13.4
- Bump logback-version from 1.2.11 to 1.4.1
- Bump maven-pmd-plugin from 3.18.0 to 3.19.0
- Bump slf4j-api from 1.7.36 to 2.0.1
- Bump spotbugs-maven-plugin from 4.7.1.1 to 4.7.2.0

### [11.4.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.4.0...11.4.1) (2022-08-26)

### General:
- Improved support for split episodes (e.g. S01E02a, S01E02.5)
- Improved anime episode matching
- Fixed dc:date not sending to renderers for videos (#3215)
- Fixed shutdown consistency
- Performance and stability improvements
- Improved local build speed during development
- Improved GitHub Actions build speed

### Translation updates via Crowdin
- French (100%) (thanks, Archaos!)
- Persian (84%) (thanks, Sadra Imam!)
- Ukrainian (30%) (thanks, Василь «CVI» Чефранов!)

### Dependencies
- Updated checkstyle to v10.3.2
- Updated gson to v2.9.1
- Updated JRE to 17.0.4.1`
- Updated junrar to v7.5.3
- Updated maven-checkstyle-plugin to 3.2.0
- Updated maven-javadoc-plugin to v3.4.1
- Updated maven-pmd-plugin from 3.17.0 to 3.18.0
- Updated maven-project-info-reports-plugin to v3.4.1
- Updated maven-site-plugin to v3.12.1
- Updated twelvemonkeys-imageio-version to v3.8.3

## [11.4.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.3.0...11.4.0) (2022-07-29)

### General:
- Enabled UPnP searching, with the ability to disable for problematic renderers
- Improved performance when scanning and browsing by up to 3,563%
- Improved performance when handling API metadata
- Improved performance with many audio files
- Fixed broken translations
- Fixed some API metadata handling bugs
- Fixed macOS startup crash
- Fixed running as a service on x64 Windows

### Translation updates via Crowdin
- Catalan (99%) (thanks, Toni Grau i Quellos!)
- Czech (100%)
- Danish (100%) (thanks, NCAA!)
- Finnish (100%) (thanks, Esko Gardner!)
- German (99%) (thanks, pipin!)
- Italian (100%) (thanks, Oscar Zambotti!)
- Korean (100%) (thanks, VenusGirl!)
- Spanish (96%) (thanks, edwardalvarez2011!)
- Persian (84%) (thanks, Sadra Imam!)
- Polish (100%) (thanks, Karol Szastok!)
- Portuguese (100%) (thanks, mariopinto!)
- Portuguese (Brazilian) (100%) (thanks, Mauro.A!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Updated JRE to 17.0.4
- Updated junit5 to 5.9.0
- Updated maven-assembly-plugin to 3.4.2
- Updated maven-project-info-reports-plugin 3.4.0
- Updated maven-resources-plugin to 3.3.0
- Updated oshi-core to 6.2.2
- Updated spotbugs-maven-plugin to 4.7.1.1

## [11.3.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.2.0...11.3.0) (2022-07-17)

### General
- Sign and notarize macOS releases, for easier installation
- Adding/removing shared folders updates instantly
- Fixed autoupdater on Apple ARM build
- Renamed all translation keys for more readable code
- Fixed broken sleep prevention during playback on macOS
- Fixed macOS version compatibility warning in log viewer
- Fixed web browser video/audio playback on some systems and browsers

### Renderers
- Send date metadata for audio on nextcp/2

### Translation updates via Crowdin
- Bulgarian (93%) (thanks, Иво Иванов and Dremski!)
- Catalan (98%) (thanks, Toni Grau i Quellos!)
- Czech (100%)
- Danish (100%) (thanks, GurliGebis and NCAA!)
- Dutch (91%) (thanks, DJ_eMPe!)
- English (United Kingdom) (17%) (thanks, DJ_eMPe!)
- Finnish (100%) (thanks, Esko Gardner!)
- French (100%) (thanks, Archaos!)
- German (99%) (thanks, pipin!)
- Hebrew (23%) (thanks, shayh!)
- Hungarian (91%) (thanks, promi!)
- Italian (100%) (thanks, Oscar Zambotti!)
- Korean (100%) (thanks, VenusGirl!)
- Polish (100%) (thanks, Karol Szastok!)
- Portuguese (100%) (thanks, mariopinto and RPargana!)
- Portuguese (Brazilian) (100%) (thanks, Mauro.A!)
- Serbian (Cyrillic) (92%) (thanks, silevb!)
- Spanish (96%) (thanks, edwardalvarez2011!)
- Swedish (99%) (thanks, Erik Karlsson and Lorien aka the First One!)
- Turkish (100%) (thanks, Burak Yavuz!)
- Ukrainian (29%) (thanks, Paul Furlet!)

### Dependencies
- Updated appbundler to 5946207
- Updated exec-maven-plugin to v3.1.0
- Updated maven-assembly-plugin to v3.4.1
- Updated moment.js to v2.29.4
- Updated spotbugs-maven-plugin to v4.7.1.0

## [11.2.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.1.1.1...11.2.0) (2022-07-03)

### General
- Added a release for Apple ARM (Apple Silicon, M1/M2) processors, for 3x faster transcoding
- Added renderer option SendDateMetadataYearForAudioTags
- Added netbeans git exclusions for developers
- Media Library Movies folders ignore files with durations under 40 minutes
- Fixed broken browsing on some renderers
- Fixed audio playback on web interface
- Cleanup old transcoding engines
- Removed dead code and language terms

### Dependencies
- Update assertj to v3.23.1
- Update checkstyle to v10.3.1
- Update h2database to v2.1.214
- Update jna to v5.12.1
- Update JRE to 17.0.3.1
- Update maven-assembly-plugin to v3.4.0
- Update oshi to v6.2.1
- Update pako to v2

#### [11.1.1.1 - since 11.1.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.1.0...11.1.1.1) (2022-06-15)

### General
- Fixed failed database update for some users (#3051) (thanks, vrtlspd!)
- Fixed Docker startup crash (#3050) (thanks, vrtlspd!)
- Document HLS-MPEGTS-H264-AAC transcoding option

### Translations via Crowdin
- Added Estonian (23%) (thanks, Junk Knuj and Tanel K!)

### Dependencies
- Update dependency maven-enforcer-plugin to v3.1.0


## [11.1.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.0.0...11.1.0) (2022-06-10)
### General
- Improved caching of web interface files
- Added getServerPlaylists to playlist API
- Fixed broken thumbnail-url for playlist folder resolved by DbIdResourceLocator
- Added support for more language characters on web interface
- Updated and removed old links on About tab
- Fixed database fields truncating to less than the limit
- Fixed rare and unpredictable bugs

### Translation updates via Crowdin
- Catalan (99%) (thanks, Toni Grau i Quellos!)
- French (100%) (thanks, Archaos!)
- Polish (100%) (thanks, Karol Szastok!)

### Dependencies
- Update dependency com.puppycrawl.tools:checkstyle to v10.3
- Update dependency org.apache.maven.plugins:maven-pmd-plugin to v3.17.0
- Update surefire-version to v3.0.0-M7
- Bump com.sun.xml.bind-version from 3.0.2 to 4.0.0
- Bump junrar from 7.5.1 to 7.5.2

## [11.0.0 - since 10.21.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/10.21.1...11.0.0) (2022-05-27)
### General
- Uses image backgrounds and logos for movies, TV series and episodes on the web interface
- Web interface switches between dark and light themes in Media Library based on background images
- Automatic quality adjustment on web interface, with optional manual settings
- Improved video forward-backward positioning in videos via the web video player
- Improved web interface design
- Improved web video player design
- Improved API metadata matches for TV series
- Added HLS video option which may improve support for transcoding via some renderers like Philips TVs
- Log splitting/zipping (#2608)
- Implemented network state scanner
- Show the addresses of servers on the Status tab (#2372)
- Allow to set the log level of FFmpeg in its engine settings in the desktop UI (#2677)
- Increased maximum memory limit on macOS to match Windows
- Fixed Restart server when network interface becomes available (#2615)
- Fixed Network Interface not found (#1485)
- Fixed GetProtocolInfo not being recieved (#2338)
- Fixed Font scaling issues on some elements of the GUI for some users (#2549)
- Fixed UMS doesn't free DLNA ports after closing (#739)
- Fixed Service wrapper for Windows doesn't work with 64 bit JVM (#767)
- Fixed Deinstallation does not remove autostart entry for wrapper.exe (#2343)
- Fixed Attempt to remove medias.lock on install/startup (#2838)
- Fixed Media Library no longer populated and startup scan slowness (#2826)
- Fixed Cound not open the default web browser: The BROWSE action is not supported on the current platform! (#2725)
- Added editable server-side playlist support
- Prevent users from enabling startup scanning while the cache is disabled
- Removed second toolbar on the web interface video page
- Increased speed of API lookups
- Improved video and TV series posters
- Fixed some API metadata not updating
- Fixed Resume videos on the web interface
- Fixed API response handling
- Backgrounds for TV series, episodes and movies fade in
- Image backgrounds in Media Library without text are prioritized over ones with text
- Match more TV series in API
- Use markdown in changelog
- Use main branch instead of master
- Fixed audio files detected as video files

### Renderers
- Samsung 2021 TVs use HLS transcoding

### Translation updates via Crowdin
- Catalan (100%) (thanks, Toni Grau i Quellos!)
- Chinese (Simplified) (97%) (thanks, wwj402_github!)
- Czech (100%)
- Danish (99%) (thanks, GurliGebis and NCAA!)
- English (UK) (99%) (thanks, Pete Russell!)
- Finnish (100%) (thanks, Esko Gardner!)
- French (100%) (thanks, Archaos and Philippe P!)
- Italian (100%) (thanks, Oscar Zambotti!)
- Korean (100%) (thanks, VenusGirl!)
- Persian (34%) (thanks, Behzad Najafizad!)
- Polish (100%) (thanks, Karol Szastok!)
- Portuguese (100%) (thanks, mariopinto!)
- Portuguese (Brazilian) (100%) (thanks, Mauro.A!)
- Swedish (99%) (thanks, Lorien aka the First One (The1stOne)!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Started using Renovate for dependency tracking
- Added x64 windows service wrapper
- Replaced Cling with JUPnP
- Update actions/cache action to v3
- Update actions/checkout action to v3
- Update dependency com.github.spotbugs:spotbugs-maven-plugin to v4.7.0.0
- Update dependency moment.js to v2.29.3
- Update dependency pako to v1.0.11
- Bump checkstyle from 9.3 to 10.2
- Bump Jackson from 2.13.1 to 2.13.2.2
- Bump JRE from 8u332 to 17.0.3
- Bump metadata-extractor from 2.17.0 to 2.18.0
- Bump Video.js from 7.13.3 to 7.19.2
- Fixed support for latest Maven versions

## [11.0.0 - since 11.0.0-a2](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.0.0-a2...11.0.0) (2022-05-27)
### General
- Added editable server-side playlist support
- Prevent users from enabling startup scanning while the cache is disabled
- Removed second toolbar on the web interface video page
- Increased speed of API lookups
- Improved video and TV series posters
- Fixed some API metadata not updating
- Fixed Resume videos on the web interface
- Fixed API response handling
- Use markdown in changelog
- Use main branch instead of master
- Fixed audio files detected as video files

### Translation updates via Crowdin
- Catalan (100%) (thanks, Toni Grau i Quellos!)
- Chinese (Simplified) (97%) (thanks, wwj402_github!)
- Czech (100%)
- Danish (99%) (thanks, GurliGebis and NCAA!)
- English (UK) (99%) (thanks, Pete Russell!)
- Finnish (100%) (thanks, Esko Gardner!)
- French (100%) (thanks, Archaos and Philippe P!)
- Italian (100%) (thanks, Oscar Zambotti!)
- Korean (100%) (thanks, VenusGirl!)
- Persian (34%) (thanks, Behzad Najafizad!)
- Polish (100%) (thanks, Karol Szastok!)
- Portuguese (100%) (thanks, mariopinto!)
- Portuguese (Brazilian) (100%) (thanks, Mauro.A!)
- Swedish (99%) (thanks, Lorien aka the First One (The1stOne)!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Started using Renovate for dependency tracking
- Update actions/cache action to v3
- Update actions/checkout action to v3
- Update dependency com.fasterxml.jackson.core:jackson-databind to v2.13.3
- Update dependency com.github.spotbugs:spotbugs-maven-plugin to v4.7.0.0
- Update dependency moment.js to v2.29.3
- Update dependency org.jupnp:org.jupnp to v2.6.1
- Update dependency org.jupnp:org.jupnp.support to v2.6.1
- Update dependency pako to v1.0.11
- Bump Jackson from 2.13.1 to 2.13.2.2
- Bump metadata-extractor from 2.17.0 to 2.18.0

### [11.0.0-a2](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/11.0.0-a1...11.0.0-a2) (2022-05-05)
### General
- Backgrounds for TV series, episodes and movies fade in
- Image backgrounds in Media Library without text are prioritized over ones with text
- Match more TV series in API
- All v10 changes up to 10.21.1

### [10.21.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/10.21.0.1...10.21.1) (2022-05-04)
### General
- Improved parsing of miniseries
- Fixed crash for users with cache disabled
- Fixed macOS build not installing for some users
- Reduced macOS build size

### Translation updates via Crowdin
- English (United Kingdom) (45%) (thanks, Sudeep James!)
- Slovenian (55%) (thanks, Blaž Kozlevčar!)
- Turkish (100%) (thanks, Burak Yavuz!)

### Dependencies
- Bump junrar from 7.5.0 to 7.5.1
- Bump maven-project-info-reports-plugin from 3.2.2 to 3.3.0

#### [10.21.0.1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/10.21.0...10.21.0.1) (2022-04-26)

### General
- Fixed duplicate TV series entries in Media Library

### [11.0.0-a1](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/10.21.0...11.0.0-a1) (2022-04-25)

### General
- Uses image backgrounds and logos for movies, TV series and episodes on the web interface
- Web interface switches between dark and light themes in Media Library based on background images
- Automatic quality adjustment on web interface, with optional manual settings
- Improved video forward-backward positioning in videos via the web video player
- Improved web interface design
- Improved web video player design
- Improved API metadata matches for TV series
- Added HLS video option which may improve support for transcoding via some renderers like Philips TVs
- Log splitting/zipping (#2608)
- Implemented network state scanner
- Show the addresses of servers on the Status tab (#2372)
- Allow to set the log level of FFmpeg in its engine settings in the desktop UI (#2677)
- Increased maximum memory limit on macOS to match Windows
- Fixed Restart server when network interface becomes available (#2615)
- Fixed Network Interface not found (#1485)
- Fixed GetProtocolInfo not being recieved (#2338)
- Fixed Font scaling issues on some elements of the GUI for some users (#2549)
- Fixed UMS doesn't free DLNA ports after closing (#739)
- Fixed Service wrapper for Windows doesn't work with 64 bit JVM (#767)
- Fixed Deinstallation does not remove autostart entry for wrapper.exe (#2343)
- Fixed Attempt to remove medias.lock on install/startup (#2838)
- Fixed Media Library no longer populated and startup scan slowness (#2826)
- Fixed Cound not open the default web browser: The BROWSE action is not supported on the current platform! (#2725)
### Renderers
- Samsung 2021 TVs use HLS transcoding
### Dependencies
- Added x64 windows service wrapper
- Fixed support for latest Maven versions
- Replaced Cling with JUPnP
- Bump checkstyle from 9.3 to 10.2
- Bump JRE from 8u332 to 17.0.3
- Bump Video.js from 7.13.3 to 7.19.2

## [10.21.0](https://github.com/UniversalMediaServer/UniversalMediaServer/compare/10.20.0...10.21.0) (2022-04-24)

### General
- Improved API matches for TV series
- Language improvements (thanks, NCAA!)
- Fixed database not recovering from serialization changes (#2874)
- Fixed custom renderer configurations not being loaded (#2917)
- Fixed MEncoder and MPlayer on Docker (thanks, Jille Timmermans!) (#2922)
- Fixed config being overwritten when UMS closes (#2875)
- Fixed setting directory as fully played when folder names are similar
- Fixed peakaboo in status bar during scans
- Fixed database upgrade bugs
### Translation updates via Crowdin
- German (100%) (thanks, pipin!)
- Portuguese (100%) (thanks, RPargana!)
### Dependencies
- Bump FFmpeg to latest
- Bump h2 from 2.1.210 to 2.1.212
- Bump icu4j from 70.1 to 71.1
- Bump JRE from 8u322 to 8u332
- Bump maven-antrun-plugin from 3.0.0 to 3.1.0
- Bump maven-javadoc-plugin from 3.3.2 to 3.4.0
- Bump maven-site-plugin from 3.11.0 to 3.12.0
- Bump MediaInfo from 21.09 to 22.03
- Bump oshi-core from 6.1.5 to 6.1.6
- Bump surefire-version from 3.0.0-M5 to 3.0.0-M6

10.20.0 - 2022-03-30

	General:
		Added ability to update audio ID3 tags via MusicBrainz, disabled by default
		Added ability to rate/like music via API
		Added "My Albums" folder to the Media Library
		Added support for UPnP sortOrder requests when using UPnP searching
		Added dc:date UPnP attribute for renderers to optionally use
		Allow API strings to be translated
		Updated default podcasts and YouTube channels
		Fixed slow browsing of the root and web folders
		Improved responsiveness during startup scans
	Translation updates via Crowdin:
		Catalan (100%) (thanks, Toni Grau i Quellos!)
		Chinese (Traditional) (95%) (thanks, Gene Wu!)
		Danish (100%) (thanks, NCAA!)
		Finnish (100%) (thanks, Esko Gardner!)
		French (100%) (thanks, Archaos!)
		Italian (100%) (thanks, Oscar Zambotti!)
		Japanese (99%) (thanks, was0914!)
		Korean (100%) (thanks, VenusGirl!)
		Polish (100%) (thanks, Karol Szastok!)
		Portuguese (100%) (thanks, mariopinto!)
		Portuguese (Brazilian) (100%) (thanks, Mauro.A!)
		Spanish (100%) (thanks, Sergio Varela!)
		Swedish (99%) (thanks, Lorien aka the First One!)
		Turkish (100%) (thanks, Burak Yavuz!)
	Dependencies:
		Bump jna from 5.10.0 to 5.11.0
		Bump junrar from 7.4.1 to 7.5.0
		Bump metadata-extractor from 2.16.0 to 2.17.0
		Bump oshi-core from 6.1.4 to 6.1.5
		Bump spotbugs-maven-plugin from 4.5.3.0 to 4.6.0.0

10.19.0 - 2022-03-14

	General:
		Improved speed of video metadata lookups
		Improved speed and drive use when browsing/scanning folders
		Match more years in filenames for more accurate video metadata lookups
		Fixed junk data at the end of transcoded videos (#2867)
		Fixed the failed lookups table upgrade/creation (#2871)
		Fixed TV series data versioning
		Fixed redundant TV series lookups
		Fixed response caching
		Fixed failed video metadata caching
		Fixed hanging API requests
	Dependencies:
		Bump logback-version from 1.2.10 to 1.2.11

10.18.0 - 2022-03-06

	General:
		Fixed video metadata not writing to database
		Fixed shared folder added via wizard not being saved
		Fixed overwriting WEB.conf with defaults if UMS.conf is missing
		Fixed initial shared folder not being monitored
		Improved performance of database writes
	Renderers:
		Added recognition of more LG Blu-ray players (thanks, OlliL!)
	Translation updates via Crowdin:
		Icelandic (18%) (thanks, Diðrik Valur Diðriksson!)
	Dependencies:
		Bump oshi-core from 6.1.3 to 6.1.4

10.17.1 - 2022-02-27

	General:
		Fixed not removing Windows service on uninstall (#2343)
		Fixed broken database upgrade (#2838, #2826)
	Renderers:
		Improved support for Samsung 2021 TVs
		Speed up video playback on Kodi (thanks, Dušan Kazik!)
	Translation updates via Crowdin:
		Ukrainian (30%) (thanks, Roman Malkov and rnglad!)
	Dependencies:
		Bump gson from 2.8.9 to 2.9.0
		Bump maven-compiler-plugin from 3.9.0 to 3.10.0
		Bump maven-javadoc-plugin from 3.3.1 to 3.3.2
		Bump maven-pmd-plugin from 3.15.0 to 3.16.0
		Bump maven-project-info-reports-plugin from 3.2.1 to 3.2.2
		Bump maven-site-plugin from 3.10.0 to 3.11.0
		Bump oshi-core from 5.8.6 to 6.1.3
		Bump slf4j from 1.7.21 to 1.7.36
		Bump thumbnailator from 0.4.16 to 0.4.17
		Bump twelvemonkeys-imageio-version from 3.8.1 to 3.8.2

10.17.0 - 2022-02-12

	General:
		Added a new, experimental HTTP server (disabled by default)
		Fixed occasional problems with playing TV stations via Tvheadend, and other web content (thanks, Premik!)
		Web interface uses SSE instead of polling for greater efficiency
		Added support for UPnP searching by MusicBrainz albums
		Fixed broken UPnP searching
		Performance improvements
		Minor bug fixes
		Significant refactoring
	Renderers:
		Improved support for Samsung 5300 Series
	Translation updates via Crowdin:
		Japanese (99%) (thanks, yanote!)
		Swedish (99%) (thanks, Andy Catalui!)
		Ukrainian (23%) (thanks, Pavlo Kuznietsov!)
	Dependencies:
		Bump checkstyle from 9.2.1 to 9.3
		Bump h2 from 2.0.206 to 2.1.210
		Bump jaudiotagger from 2.2.5 to 3.0.1
		Bump JRE from 8u312 to 8u322
		Bump junrar from 7.4.0 to 7.4.1
		Bump maven-project-info-reports-plugin from 3.1.2 to 3.2.1

10.16.0 - 2022-01-15

	General:
		Improved detection of TV episodes and movies
		Improved cache performance and resource use
		Made shutdown more reliable
		Made Resume files appear after the original file entry instead of before
		Fixed filtering folder names (#2697)
		Fixed frozen scanning when files can't be parsed (#1879)
		Tweaked audio track sorting heuristics 
		Added configuration flag sort_audio_tracks_by_album_position
		Significant code improvements (thanks, SurfaceS!)
	Translation updates via Crowdin:
		Catalan (100%) (thanks, Toni Grau i Quellos!)
		Spanish (100%) (thanks, Carlos Suárez!)
		Ukrainian (21%) (thanks, Mykola Petrivs'kyi!)
	Dependencies:
		Bump assertj-core from 3.21.0 to 3.22.0
		Bump h2 from 2.0.204 to 2.0.206
		Bump maven-compiler-plugin from 3.8.1 to 3.9.0
		Bump spotbugs-maven-plugin from 4.5.2.0 to 4.5.3.0
		Bump thumbnailator from 0.4.15 to 0.4.16
		Bump tsMuxeR from 2021-11-14 to 2022-01-13

10.15.0 - 2022-01-03

	General:
		Vast speed improvements
		Added ability to overlay text under the renderer icon (thanks, SurfaceS!)
		Web interface initially loads 3 seconds faster
		Fixed network speed detection on Docker
		Improved communicating changes with devices (like fully played status)
		Fixed broken file playback, especially with large collections
		Fixed undefined "Rated" field with some videos on web interface
		Fixed media not marked as fully played if the file action failed
		Fixed resume files not being created on the web interface
		Fixed files marked as stopped when they are still playing on the web interface (#2766)
		Fixed "not playable" message on web interface (#2258)
	Renderers:
		Added detection of more Roku TVs
		Added detection of Samsung Soundbars
		Added detection of Sony X Series TVs
		Added detection of TCL TVs
	Translation updates via Crowdin:
		German (100%) (thanks, pipin!)
		Italian (100%) (thanks, Oscar Zambotti!)
	Dependencies:
		Bump checkstyle from 9.2 to 9.2.1
		Bump h2database from 1.4.197 to 2.0.204 (thanks, SurfaceS!)
		Bump icu4j from 69.1 to 70.1
		Bump logback-version from 1.2.9 to 1.2.10
		Bump maven-site-plugin from 3.9.1 to 3.10.0
		Bump rome from 1.16.0 to 1.18.0
		Bump twelvemonkeys-imageio-version from 3.8.0 to 3.8.1

10.14.1 - 2021-12-24

	General:
		Fixed broken logging characters with some languages (thanks, SurfaceS!)
	Translation updates via Crowdin:
		Danish (100%) (thanks, NCAA!)
		Finnish (100%) (thanks, Esko Gardner!)
		French (100%) (thanks, Archaos!)
		Korean (100%) (thanks, VenusGirl!)
		Polish (100%) (thanks, Karol Szastok!)
		Portuguese (100%) (thanks, mariopinto!)
		Portuguese (Brazilian) (100%) (thanks, Mauro.A!)
		Slovak (93%) (thanks, Lukáš Praznovec!)
		Swedish (97%) (thanks, Lorien aka the First One)
		Turkish (100%) (thanks, Burak Yavuz!)
	Dependencies:
		Bump logback from 1.2.8 to 1.2.9
		Bump spotbugs-maven-plugin from 4.5.0.0 to 4.5.2.0

10.14.0 - 2021-12-19

	General:
		Added the Contributor Covenant Code of Conduct to reflect and inspire our ideals and practices (thanks, Shubham Rauthan!)
		Added "Browse by album" feature to UPnP person/artist searches (thanks, ik666!)
		Added a debug configuration for VS Code (thanks, A2va!)
		Allow users to have no shared content (both remote or local), instead of setting defaults (thanks, Andy Griffiths!)
		Fixed tsMuxeR not working on macOS, again (thanks, DetectiveKenobi!)
	Renderers:
		Fixed support for H.264 level 5.x video on Panasonic VT60 TVs
	Translation updates via Crowdin:
		Bulgarian (96%) (thanks, Radoslav Ignatov!)
		Hungarian (96%) (thanks, Poliziotto!)
		Persian (34%) (thanks, Aydin Noori!)
	Dependencies:
		Bump checkstyle from 9.1 to 9.2
		Bump doxia-module-docbook-simple from 1.10 to 1.11.1
		Bump FFmpeg from 2021-07-22 to 2021-12-16
		Bump JNA from 5.9.0 to 5.10.0
		Bump junit5 from 5.8.1 to 5.8.2
		Bump logback from 1.2.7 to 1.2.8
		Bump oshi-core from 5.8.5 to 5.8.6
		Bump spotbugs-maven-plugin from 4.4.2.2 to 4.5.0.0
		Bump thumbnailator from 0.4.14 to 0.4.15
		Bump tsMuxeR from 2021-09-02-01-59-46 to 2021-11-14-02-03-07
		Bump twelvemonkeys-imageio-version from 3.7.0 to 3.8.0
		Bump youtube-dl from 2021.06.06 to 2021.12.17

10.13.0 - 2021-11-16

	General:
		Improved matching and prettifying of TV episodes, especially anime and TV episodes
		Allow successful API matches to be updated via versioning, for more accurate results
		If a folder contains music tracks, music tracks will be sorted by track number (thanks, ik666!)
		Re-implemented UPnP searching (thanks, ik666!)
		Compact database on shutdown (thanks, ik666!)
		Fixed status line glitches while scanning
		Improved default network interface selection
		Fixed playlist folders not updating (thanks, ik666!)
		Fixed sorting when API result starts with a different letter than filename
		Parse files that have the short naming convention, where the parent directory is the real filename
		Fixed parsing of TV episodes in season 0
		Fixed crash when bumping database version
		Fixed memory leak after failed API lookup
		Fixed hanging process due to filewatcher not closing before shutdown
		Various web interface code improvements (thanks, Amir, Florian, and Kurtis Hanson)
		Code readability improvements (thanks, Christian Baer!)
		Protect against uncaught exceptions
		Fixed memory leaks
		Fixed database thread-safety bugs
		Increased performance of some database queries
		Increased performance of filename prettifying
		Fixed sending API requests when external network is disabled
		Fixed process hanging if filesystem activity happens in a watched folder during shutdown
	Renderers:
		Improved matching and transcoding on Samsung 4K+ TVs
	Translation updates via Crowdin:
		Bengali (1%) (thanks, Bipul Dey!)
		Chinese (Simplified) (100%) (thanks, wwj402_github!)
		Chinese (Traditional) (96%) (thanks, Gene Wu!)
		Czech (100%)
		Danish (100%) (thanks, GurliGebis!)
		Hungarian (96%) (thanks, Hild György!)
		Japanese (100%) (thanks, Katsuhide.M!)
		Romanian (100%) (thanks, Bogdan!)
	Dependencies:
		Bump assertj-core from 3.20.2 to 3.21.0
		Bump checkstyle from 9.0 to 9.1
		Bump gson from 2.8.8 to 2.8.9
		Bump junit5.version from 5.8.0 to 5.8.1
		Bump JRE from 8u302 to 8u312
		Bump logback from 1.2.5 to 1.2.7
		Bump maven-enforcer-plugin from 3.0.0-M3 to 3.0.0
		Bump MediaInfo from 21.03 to 21.09
		Bump oshi-core from 5.8.2 to 5.8.3
		Bump spotbugs-maven-plugin from 4.3.0 to 4.4.2.2

10.12.0 - 2021-09-17

	General:
		Increased performance and reduced memory use of startup scan
		Renderer configurations now have MediaInfo enabled by default
		Fixed files locking during or just after download
		Fixed process hanging on shutdown
		Made building the project faster
		Started using DeepSource for static code analysis
	Translation updates via Crowdin:
		French (100%) (thanks, Archaos!)
		German (100%) (thanks, pipin!)
		Italian (100%) (thanks, Marco F. V. Baljet!)
		Portuguese (Brazilian) (thanks, Mauro.A!)
		Russian (96%) (thanks, Andrey Zhernovoy!)
	Dependencies:
		Revert h2database from 1.4.199 to 1.4.197
		Bump JRE to 8u302+8 on macOS
		Bump junit5.version from 5.7.2 to 5.8.0
		Bump maven-javadoc-plugin from 3.3.0 to 3.3.1
		Bump maven-pmd-plugin from 3.14.0 to 3.15.0
		Bump oshi-core from 5.8.1 to 5.8.2
		Fixed using x64 JRE on x86 (i586) Linux

10.11.0 - 2021-09-04

	General:
		Added link to changelog in auto updater (thanks, Patrick!)
		Fixed Dolby Vision video being detected as Digital Video (dv)
		Fixed browsing on some renderers
		Fixed tsMuxeR not working on macOS (thanks, justdan96!)
	Renderers:
		Improved support for subtitles on LG OLED TVs
	Translation updates via Crowdin:
		Chinese (Traditional) (95%) (thanks, Gene Wu!)
		Czech (99%)
		Danish (100%) (thanks, NCAA!)
		Dutch (97%) (thanks, Jos van der logt!)
		Finnish (100%) (thanks, Esko Gardner!)
		Korean (100%) (thanks, VenusGirl!)
		Polish (100%) (thanks, Karol Szastok!)
		Portuguese (99%) (thanks, mariopinto!)
		Spanish (100%) (thanks, edwardalvarez2011!)
		Turkish (100%) (thanks, Burak Yavuz and Erdin Koc!)
		Ukrainian (19%) (thanks, Paul Furlet!)
	Dependencies:
		Bump checkstyle from 8.45.1 to 9.0
		Bump JNA from 5.8.0 to 5.9.0
		Bump oshi-core from 5.8.0 to 5.8.1
		Bump tsMuxeR to 2021-09-02-01-59-46

10.10.1 - 2021-08-23

	General:
		Up to 4x browsing speed improvement (thanks, ik666!)
		Disabled UPnP search while we fix problems with it
		Fixed sending MusicBrainz info for non-audio files
		Fixed the older HTTP engine
	Renderers:
		Improved support for HDR and high bit depths on LG OLED TVs
		Fixed support for OGG formats on LG EG910V TV
	Dependencies:
		Bump gson from 2.8.7 to 2.8.8
		Bump JRE to 8u302+8
		Bump logback-version from 1.2.3 to 1.2.5

10.10.0 - 2021-08-18

	General:
		Added fully played overlay to TV series thumbnails in Media Library if all episodes are played
		Fixes some renderers not reflecting content updates like fully played thumbnail changes
		Fixed broken API matching for episodes from files with years in the series name
		Fixed files locking during or just after download
		Ignore incomplete files
	Translation updates via Crowdin:
		Romanian (100%) (thanks, FlorinT!)
		Russian (90%) (thanks, Sergei Kotlar!)

10.9.0 - 2021-08-09

	General:
		Added option to download folder as playlist on web interface
		Added option to download media as playlist on web interface
		Changed macOS dock icon to match newer Apple design guidelines for Big Sur+ (thanks, Alex Gurr!)
		Made more room for media titles on web interface
		Added recognition of MP1
		Improved support for Blu-ray (PGS), HDMV, DVB, WebVTT and EIA-608 subtitles
		Fixed crash on SUSE Linux
		Fixed chapter folders showing blank names
	Renderers:
		Improved support for Google Chromecast Ultra
		Improved support for MXPlayer on Google Android
		Improved support for Windows Media Player
		Fixed support for OGG formats on Naim-Mu-So, Roku and Samsung devices
	Translation updates via Crowdin:
		Chinese (Traditional) (100%) (thanks, Gene Wu!)
		Danish (100%) (thanks, NCAA!)
		English (United Kingdom) (43%) (thanks, MrSmithr!)
		Finnish (100%) (thanks, Esko Gardner!)
		French (100%) (thanks, Maxence Vary!)
		German (100%) (thanks, Peter Ollig and pipin!)
		Korean (100%) (thanks, VenusGirl!)
		Polish (100%) (thanks, Karol Szastok!)
		Portuguese (Brazilian) (100%) (thanks, Mauro.A!)
		Russian (89%) (thanks, Artem4ik!)
		Spanish (100%) (thanks, Diego Guerrero, edwardalvarez2011 and Gerardo Ruiz!)
		Thai (3%) (thanks, Surasak Namnongor!)
		Turkish (100%) (thanks, Burak Yavuz!)
	Dependencies:
		Bump checkstyle from 8.44 to 8.45.1
		Bump com.sun.xml.bind-version from 3.0.1 to 3.0.2
		Bump git-commit-id-plugin from 4.0.5 to 4.9.10

10.8.2 - 2021-07-25

	General:
		Fixed a crash on headless environments like Docker
	Translation updates via Crowdin:
		Polish (100%) (thanks, Karol Szastok!)

10.8.1 - 2021-07-24

	General:
		Fixed a crash on headless environments like Docker
	Translation updates via Crowdin:
		Chinese (Simplified) (100%) (thanks, 無情天!)
		English (United Kingdom) (43%) (thanks, MrSmithr!)
		French (100%) (thanks, Archaos!)
		Portuguese (Brazilian) (100%) (thanks, jaccoud!)
		Ukrainian (18%) (thanks, Paul Furlet!)

10.8.0 - 2021-07-22

	General:
		Added youtube-dl engine which fixes support for YouTube channel feeds
		Added automatic names for web feeds in the user interface, and the ability to add/edit manual names for web streams
		Added sample web radio stream
		Added support for pasting YouTube channels directly, instead of needing the feed URLs
		Improved performance and logging for unmonitored files
		Fixed several web content user interface bugs
		Fixed sample web feeds and streams not being loaded on macOS
		Fixed broken sample web feeds
		Fixed/updated readme links
		Fixed web bump interface (thanks, Pikarobbi!)
		Fixed broken thumbnail caching on macOS
		Fixed support for mp3 radio streams on the web interface
		Fixed support for radio streams without thumbnails on the web interface
	Translation updates via Crowdin:
		Danish (100%) (thanks, NCAA!)
		English (United Kingdom) (36%) (thanks, Pete Russell!)
		Finnish (100%) (thanks, Esko Gardner!)
		Italian (99%) (thanks, Dimitri Graffi!)
		Korean (100%) (thanks, VenusGirl!)
		Portuguese (99%) (thanks, mariopinto!)
		Portuguese (Brazilian) (96%) (thanks, Mauro.A!)
		Turkish (100%) (thanks, Burak Yavuz!)
	Dependencies:
		Bump commons-io from 2.10.0 to 2.11.0
		Bump FFmpeg to latest Git versions
		Bump oshi-core from 5.7.5 to 5.8.0
		Bump rome from 1.15.0 to 1.16.0
		Bump spotbugs-maven-plugin from 4.2.3 to 4.3.0
		Bump Video.js from 7.10.1 to 7.13.3

10.7.0 - 2021-07-04

	General:
		Improved detection of movies and anime episodes
		Increased default max memory on Windows machines with 8+ GB RAM
		Removed filename from entries inside the TRANSCODE folder
		Fixed upnp:class in UPnP search results (thanks, ik666!)
		Fixed the "Reset the cache" button not resetting API metadata too
		Fixed failed database upgrade for fully played statuses
		Fixed FFmpeg crash
		Fixed marking a directory as fully played not changing cached thumbnails
	Renderers:
		Improved support for VLC on iPhone
	Translation updates via Crowdin:
		Czech (100%)
		Danish (100%) (thanks, NCAA!)
		Finnish (100%) (thanks, Esko Gardner!)
		French (100%) (thanks, Archaos!)
		Hungarian (94%) (thanks, Zatamon!)
		Korean (100%) (thanks, VenusGirl!)
		Polish (100%) (thanks, Karol Szastok!)
		Portuguese (99%) (thanks, mariopinto!)
		Portuguese (Brazilian) (96%) (thanks, Mauro.A!)
		Romanian (100%) (thanks, FlorinT!)
		Russian (89%) (thanks, Dmitry Lavrentev!)
		Turkish (100%) (thanks, Burak Yavuz!)
	Dependencies:
		Bump assertj-core from 3.19.0 to 3.20.2
		Bump checkstyle from 8.43 to 8.44
		Bump commons-io from 2.9.0 to 2.10.0
		Bump doxia-module-docbook-simple from 1.9.1 to 1.10
		Bump git-commit-id-plugin from 4.0.4 to 4.0.5
		Bump jaudiotagger from 2.2.5 to 2.2.7
		Bump maven-idea-plugin from 2.2.1 to 2.3-atlassian-10
		Bump oshi-core from 5.7.4 to 5.7.5

10.6.0 - 2021-06-03

	General:
		Added support for UPnP searching (thanks, sf666!)
		Removed broken New Media folder, as that functionality exists in the Media Library
		Improved episode detection and prettifying
		Fixed failed database connections with hanging processes
		Fixed description of media library/cache settings
	Renderers:
		Improved support for Sony XBR OLED TVs
	Translation updates via Crowdin:
		Chinese (Simplified) (98%) (thanks, QI wolong!)
		Danish (100%) (thanks, NCAA and GurliGebis!)
		Finnish (100%) (thanks, Esko Gardner!)
		French (100%) (thanks, Archaos!)
		German (98%) (thanks, pipin!)
		Korean (100%) (thanks, VenusGirl!)
		Polish (100%) (thanks, Karol Szastok!)
		Portuguese (99%) (thanks, mariopinto!)
		Portuguese (Brazilian) (96%) (thanks, Mauro.A!)
		Serbian (Cyrillic) (96%) (thanks, Slobodan Simić (Слободан Симић)!)
		Spanish (100%) (thanks, edwardalvarez2011 and fafranco82!)
		Turkish (100%) (thanks, Burak Yavuz!)
		Ukrainian (18%) (thanks, Paul Furlet!)
	Dependencies:
		Bump checkstyle from 8.42 to 8.43
		Bump commons-io from 2.8.0 to 2.9.0
		Bump FLAC on macOS to 1.3.3
		Bump tsMuxeR (justdan96 release) on macOS to 2021-04-30-02-13-20
		Bump gson from 2.8.6 to 2.8.7
		Bump jna-version from 5.7.0 to 5.8.0
		Bump junit5.version from 5.7.1 to 5.7.2
		Bump maven-javadoc-plugin from 3.2.0 to 3.3.0
		Bump oshi-core from 5.5.0 to 5.7.4

10.5.0 - 2021-05-08

	General:
		Added new option to mark a fully played video after moving it to a new folder
		Implemented external API to allow users to perform actions on their UMS instance from an authorized external source, please see docs at https://support.universalmediaserver.com/books/configuration/page/external-api (thanks, ikrahne!)
		Fixed TV series metadata not saving for some series
		Improved episode detection from filenames
		Optimized network use and handling of unimplemented UPnP actions for some renderers
		Fixed audio cover art extraction (thanks, ik666!)
		Fixed database upgrade for some users
		Fixed recognition of some renderers
	Renderers:
		Improved support for H.264 on Panasonic VT60
	Translation updates via Crowdin:
		Danish (99%) (thanks, NCAA and GurliGebis!)
		Finnish (99%) (thanks, Esko Gardner!)
		French (100%) (thanks, Archaos!)
		Italian (98%) (thanks, tiwi90!)
		Korean (99%) (thanks, VenusGirl!)
		Polish (100%) (thanks, Karol Szastok!)
		Portuguese (99%) (thanks, mariopinto!)
		Portuguese (Brazilian) (96%) (thanks, Mauro.A!)
		Serbian (97%) (thanks, Slobodan Simić (Слободан Симић)!)
		Spanish (100%) (thanks, Gerardo Ruiz, fafranco82, Eduardo Martin, and manuel fernandez!)
		Turkish (100%) (thanks, Burak Yavuz!)
		Ukrainian (17%) (thanks, Paul Furlet!)
	Dependencies:
		Bump checkstyle from 8.41 to 8.42
		Bump com.sun.xml.bind-version from 3.0.0 to 3.0.1
		Bump commons-lang3 from 3.11 to 3.12.0
		Bump icu4j from 68.2 to 69.1
		Bump JRE from 15 to 8u292
		Bump maven-project-info-reports-plugin from 3.1.1 to 3.1.2
		Bump MediaInfo from 20.09 to 21.03
		Bump metadata-extractor from 2.15.0 to 2.16.0
		Bump spotbugs-maven-plugin from 4.2.2 to 4.2.3
		Bump twelvemonkeys-imageio-version from 3.6.4 to 3.7.0

10.4.1 - 2021-03-26

	General:
		Fixed broken transcoding for some users
		Fixed file scanner freezing on some files with external subtitles
		Fixed support for HEVC (H.265) via tsMuxeR
	Renderers:
		Fixed detection of some Samsung 4K (UHD) TVs (thanks, jkl16!)
	Translation updates via Crowdin:
		Dutch (100%) (thanks, johnnygood!)
		German (100%) (thanks, pipin!)
		Korean (99%) (thanks, VenusGirl!)
		Norwegian (85%) (thanks, nhanssen88!)
		Spanish (100%) (thanks, Julio Alberto García!)
	Dependencies:
		Bump spotbugs-maven-plugin from 4.2.0 to 4.2.2

10.4.0 - 2021-03-19

	General:
		Added renderer config setting DisableUmsResume for renderers with their own resume support, like Samsung TVs
		Improved speed of transcoding to H.264 by up to 3x
		Fixed MEncoder crashing when trying to downmix 7.1 AAC to 5.1 AC-3
		Fixed renderer SupportedVideoBitDepths setting
		Improved memory use and speed when resume is disabled
		Fixed renderer resolution and bitrate limiting
		Fixed broken transcoding for some users since the previous release
	Renderers:
		Improved support for VC1 codec on Sony Blu-ray UBP-X800M2 (thanks, thechrisgregory!)
		Improved support for many filetypes on Kodi (thanks, thechrisgregory!)
		Improved support for 12-bit video on VLC
	Translation updates via Crowdin:
		Estonian (24%) (thanks, Tanel K!)
		Japanese (97%) (thanks, Katsuhide.M!)
		Russian (91%) (thanks, Dmitry Lavrentev!)
	Dependencies:
		Bump git-commit-id-plugin from 4.0.3 to 4.0.4
		Rolled back FFmpeg

10.3.0 - 2021-03-13

	General:
		Improved automatic maximum bandwidth setting and enabled it by default
		Improved performance of browsing folders
		Fixed being able to click the web interface button before it is browsable
		Fixed matching and prettifying some TV episodes
		Fixed binding to virtual network interfaces by default (can still be forced)
	Renderers:
		Added support for foobar2000 mobile (thanks, jps92!)
		Improved support for Apple TV 4K
		Fixed audio support on Bravia EX 500
	Translation updates via Crowdin:
		Arabic (96%) (thanks, خليل مراطلة !)
		Chinese (Traditional) (thanks, Austin Zhang!)
		Czech (100%)
		Danish (100%) (thanks, NCAA!)
		Finnish (100%) (thanks, Esko Gardner!)
		Italian (96%) (thanks, Roberto crescia and tiwi90!)
		Korean (99%) (thanks, VenusGirl!)
		Polish (100%) (thanks, Karol Szastok!)
		Portuguese (100%) (thanks, mariopinto!)
		Russian (91%) (thanks, Artem4ik and Dmitry Lavrentev!)
		Slovak (96%) (thanks, Lukáš Praznovec!)
		Swedish (100%) (thanks, Erik Karlsson!)
		Turkish (100%) (thanks, Burak Yavuz!)
	Dependency updates:
		Bump checkstyle from 8.40 to 8.41
		Bump FFmpeg to latest
		Bump thumbnailator from 0.4.13 to 0.4.14
		Bump twelvemonkeys-imageio-version from 3.6.2 to 3.6.4

10.2.0 - 2021-02-28

	General:
		Added option to skip the first-run wizard (thanks, Ahmed Adan!)
		Improved speed of API lookups by up to 3x
		Improved support for MusicBrainz (thanks, ik666!)
		Fixed support for some languages, e.g. Arabic
		Fixed and secured some URLs in the code and docs
	Renderers:
		Added support for MediaPlayer by PeteManchester
		Added support for nextCP/2
		Fix auto loading for Sony UBP-X800
	Translation updates via Crowdin:
		Arabic (100%) (thanks, خليل مراطلة !)
		Catalan (100%) (thanks, nikodeimos!)
		French (100%) (thanks, Archaos!)
		Hungarian (100%) (thanks, Viktor Kozma!)
		Slovak (99%) (thanks, Dušan!)
		Swedish (100%) (thanks, Erik Karlsson!)
	Dependency updates:
		Bump CheckStyle to 8.40

10.1.0 - 2021-02-16

	General:
		Added lastPlaybackPosition, lastPlaybackDate, and playbackCount to UPnP responses
		Added bitsPerSample to UPnP responses (thanks, sf666!)
		Fixed VLC transcoding bugs
		Fixed SkipExtensions setting not supporting spaces (thanks, ik666!)
		Fixed tsMuxeR on 64-bit Linux (including Docker) and macOS systems
		Fixed MPlayer/MEncoder on macOS 10.15+
	Translation updates via Crowdin:
		Arabic (100%) (thanks,خليل مراطلة (meratkha)!)
		Catalan (93%) (thanks, nikodeimos!)
		Dutch (100%) (thanks, DJ_eMPe!)
		Korean (99%) (thanks, VenusGirl!)
		Serbian (Cyrillic) (100%) (thanks, Slobodan Simić (Слободан Симић) (slsimic)!)
	Dependency updates:
		Bump junit5.version from 5.7.0 to 5.7.1
		Bump maven-checkstyle-plugin from 3.1.1 to 3.1.2
		Bump MPlayer/MEncoder for macOS to SB67

10.0.1 - 2021-01-29

	General:
		Added some UPnP properties for TV episodes
		Added renderer config option SendDLNAOrgFlags
		Reduced network traffic
		Fixed error when parsing episode filenames without series titles
		Fixed not recognizing TV episodes past episode 99
		Fixed finding metadata for some TV episodes, especially anime
		Fixed not showing some metadata for movies and episodes on the web interface
	Renderers:
		Improved detection of LG OLED TVs
		Improved support for Panasonic HZ1500
		Improved support for Roku Ultra devices
		Improved support for Sony Bravia XH Series TVs (thanks, SimpleUser!)
	Translation updates via Crowdin:
		Arabic (57%) (thanks, meratkha!)
		German (100%) (thanks, pipin!)
		Korean (99%) (thanks, VenusGirl!)
		Norwegian (88%) (thanks, lexmerlin!)
		Romanian (100%) (thanks, FlorinT!)
	Dependency updates:
		Bump assertj-core from 3.18.1 to 3.19.0
		Bump JRE from 15.0.1 to 15.0.2
		Bump oshi-core from 5.3.7 to 5.4.1
		Bump twelvemonkeys-imageio-version from 3.6.1 to 3.6.2

10.0.0 - 2021-01-12 - Changes since 10.0.0-a1

	General:
		Retry media lookups that failed due to transient errors
		Fixed automatic file watching
	Renderers:
		Improved support for Sony Bluray UBP-X800M2 (thanks, thechrisgregory!)
		Fixed UPnP pushing via Panasonic TVs and Samsung Q9 TVs
	Translation updates via Crowdin:
		Czech (100%)
		Danish (100%)
		English (United Kingdom) (32%)
		Finnish (100%)
		Greek (91%)
		French (100%)
		Japanese (99%)
		Polish (100%)
		Portuguese (100%)
		Portuguese (Brazilian) (100%)
		Romanian (99%)
		Serbian (99%)
		Turkish (100%)
	Dependency updates:
		Bump spotbugs-maven-plugin from 4.1.4 to 4.2.0

10.0.0 - 2021-01-12 - Changes since 9.8.3

	DLNA browsing:
		When browsing a TV show in the Media Library, all videos across all seasons are visible.
		There are two new folders within the Movies and TV Shows folders - Filter by Progress and Filter by Information.
		Filter by Progress contains the Watched and Unwatched folders which used to sit within the Videos folder in the Media Library
		Filter by Information lets you filter the videos by a new rich metadata set (actors, genres, country, director, genre, IMDb rating, release date).
		Alongside that is a similar folder Filter by Information which lets you filter the videos by API metadata (actors, genres, etc.)
		New folders Recently Added, Recently Played, In Progress and Most Played are in the Media Library
	Web interface:
		Added breadcrumbs at the top of each page
		When in the TV Shows area of the Media Library, the TV shows themselves are shown as thumbnails, with covers from the API
		When browsing a TV show, a movie, or a TV episode, any API metadata is displayed along with a large cover image, including actors, awards, classification, country, directors, genres, plot, ratings, year, and total seasons.
		On those pages above, the colors on the pages are based on the cover image
		Clicking on an individual actor, country, director, genre, or start year, takes you to a list of other media that matches that metadata
		The last few items in the Recently Added, Recently Played, In Progress and Most Played folders are displayed on the front page
		Each TV show and movie has an IMDb icon and direct link if one is found
		Folder and media covers are shown
		Fixed bugs with the Back button
		Version has moved to the settings menu
		Minor design updates
	General:
		API is enabled even without filename prettifying
		Failed API lookups are debounced by 1 week to avoid network spam
		Changed prettified season/episode number formatting from Series - 101 - Episode to Series S01E01 - Episode
		Fixed some bugs with prettifying to support more files
		Added support for audio playlist thumbnails (thanks, sf666!)
		Playlist folders are correctly identified via UPnP (thanks, sf666!)
		Fixed automatic file watching
	Renderers:
		Improved support for Sony Bluray UBP-X800M2 (thanks, thechrisgregory!)
		Fixed UPnP pushing via Panasonic TVs and Samsung Q9 TVs
	Translation updates via Crowdin:
		Czech (100%)
		Danish (100%)
		English (United Kingdom) (32%)
		Finnish (100%)
		Greek (91%)
		French (100%)
		Japanese (99%)
		Polish (100%)
		Portuguese (100%)
		Portuguese (Brazilian) (100%)
		Romanian (99%)
		Serbian (99%)
		Turkish (100%)
	Dependency updates:
		Bump jQuery from 1.12.0 to 3.5.1
		Bump spotbugs-maven-plugin from 4.1.4 to 4.2.0
		Bump video.js from 7.2.3 to 7.10.1

10.0.0-a1 - 2020-12-22

	DLNA browsing:
		When browsing a TV show in the Media Library, all videos across all seasons are visible.
		There are two new folders within the Movies and TV Shows folders - Filter by Progress and Filter by Information.
		Filter by Progress contains the Watched and Unwatched folders which used to sit within the Videos folder in the Media Library
		Filter by Information lets you filter the videos by a new rich metadata set (actors, genres, country, director, genre, IMDb rating, release date).
		Alongside that is a similar folder Filter by Information which lets you filter the videos by API metadata (actors, genres, etc.)
		New folders Recently Added, Recently Played, In Progress and Most Played are in the Media Library
	Web interface:
		Added breadcrumbs at the top of each page
		When in the TV Shows area of the Media Library, the TV shows themselves are shown as thumbnails, with covers from the API
		When browsing a TV show, a movie, or a TV episode, any API metadata is displayed along with a large cover image, including actors, awards, classification, country, directors, genres, plot, ratings, year, and total seasons.
		On those pages above, the colors on the pages are based on the cover image
		Clicking on an individual actor, country, director, genre, or start year, takes you to a list of other media that matches that metadata
		The last few items in the Recently Added, Recently Played, In Progress and Most Played folders are displayed on the front page
		Each TV show and movie has an IMDb icon and direct link if one is found
		Folder and media covers are shown
		Fixed bugs with the Back button
		Version has moved to the settings menu
		Minor design updates
	General:
		API is enabled even without filename prettifying
		Failed API lookups are debounced by 1 week to avoid network spam
		Changed prettified season/episode number formatting from Series - 101 - Episode to Series S01E01 - Episode
		Fixed some bugs with prettifying to support more files
		Added support for audio playlist thumbnails (thanks, sf666!)
		Playlist folders are correctly identified via UPnP (thanks, sf666!)
	Dependency updates:
		Bump jQuery from 1.12.0 to 3.5.1
		Bump video.js from 7.2.3 to 7.10.1

9.8.3 - 2020-12-22

	General:
		Added option to allow symlinked files to be treat as their real target file (thanks, SurfaceS!)
		Fixed handling of web streams while transcoding with VLC (thanks, fu2x!)
		Fixed support for subtitles with some user and renderer config combinations
		Fixed renderer configuration change-detection not always working (thanks, fu2x!)
		Fixed various errors on the web interface (thanks, SurfaceS!)
		Fixed all code lint and enforce it in GitHub Actions
		Fixed sending empty MusicBrainz requests
		Fixed sending unnecessary network requests
	Renderers:
		Improved support for Sony Bravia XF series
		Improved support for Yamaha A/V receivers
		Improved detection of VLC for desktop
	Translation updates via Crowdin:
		Chinese (Traditional) (100%)
		Czech (100%)
	Dependencies:
		Bump assertj-core from 3.18.0 to 3.18.1
		Bump com.sun.xml.bind-version from 3.0.0-M5 to 3.0.0
		Bump icu4j from 68.1 to 68.2
		Bump maven-pmd-plugin from 3.13.0 to 3.14.0
		Bump MediaInfo to 20.09
		Bump oshi-core from 5.3.4 to 5.3.7
		Bump saaj-impl from 1.5.2 to 2.0.0
		Bump twelvemonkeys-imageio-version from 3.6 to 3.6.1

9.8.2 - 2020-11-08

	General:
		Improved filename prettifying for XviD and x265 videos
		Improved support for WebP images
		Fixed memory leaks
		Fixed duration of resume files via DLNA
		Fixed incorrect resolution metadata if the renderer uses KeepAspectRatioTranscoding
		Fixed not removing old JRE folders on Windows install
		Updated links in documentation (thanks, xaitax!)
		Fixed date on zip logs filename (thanks, Midhun R Nair!)
		Save logs to desktop by default (thanks, dotslash21!)
	Renderers:
		Improved support for Blu-ray and DVD subtitles on VLC for desktop
		Improved detection of Microsoft Edge
		Updated logo for Microsoft Edge
	Translation updates via Crowdin:
		Chinese (Simplified) (100%)
		Chinese (Traditional) (100%)
		Dutch (92%)
		Italian (100%)
		Romanian (100%)
		Serbian (Cyrillic) (86%)
	Dependencies:
		Bump AdoptOpenJDK from 14.0.2 to 15.0.1+9
		Bump assertj-core from 3.17.1 to 3.18.0
		Bump commons-io from 2.7 to 2.8.0
		Bump commons-lang3 from 3.7 to 3.9
		Bump commons-text from 1.3 to 1.9
		Bump git-commit-id-plugin from 4.0.2 to 4.0.3
		Bump icu4j from 67.1 to 68.1
		Bump junit5.version from 5.6.2 to 5.7.0
		Bump junrar from 7.3.0 to 7.4.0
		Bump maven-project-info-reports-plugin from 3.1.0 to 3.1.1
		Bump metadata-extractor from 2.14.0 to 2.15.0
		Bump oshi-core from 5.2.5 to 5.3.4
		Bump spotbugs-maven-plugin from 4.0.4 to 4.1.4

9.8.1 - 2020-09-05

	General:
		Improved speed of renderers and UMS recognizing each other
		Reduced network and CPU loads associated with renderer discovery
		Improved loading of external libraries
		Fixed older macOS auto-updating to UMS for newer macOS
		Fixed quickrun scripts for developers
		Fixed not removing the Windows service firewall rule on uninstall
	Translation updates via Crowdin:
		English (United Kingdom) (33%)
		German (98%)
		Slovak (98%)
	Dependencies:
		Bump assertj-core from 3.16.1 to 3.17.1
		Bump git-commit-id-plugin from 4.0.1 to 4.0.2
		Bump junrar from 6.0.1 to 7.3.0
		Bump maven-resources-plugin from 3.1.0 to 3.2.0
		Bump MediaInfo from 18.12 to 20.08
		Bump oshi-core from 5.2.2 to 5.2.5

9.8.0 - 2020-07-26

	General:
		Started releasing two macOS builds which fixed MEncoder not working on 10.15 (Catalina)
		Improved support for ASF, MKV, MP4, MPEG-PS, MPEG-TS, and WMV videos by adding and improving accuracy of DLNA.ORG_PN values (thanks for testing, carlosvsilva!)
		Reduced CPU use and improved video/audio quality by muxing some supported streams with FFmpeg instead of transcoding
		Other DLNA compatibility fixes, including sending correct framerates, color depths, and audio channel counts
		Improved load time on web interface with many files by 10x or more (thanks, outnos!)
		Fixed forced network interface not always persisting
		Fixed Safari login prompts with HTTPS on web interface (thanks, outnos!)
		Fixed not displaying the Minimize on startup option in GUI on macOS
		Fixed Windows installer not adding a Windows Firewall exception for the service
	Renderers:
		Improved support for Philips PUS 6500 Series TVs
		Improved support for AVI files on Panasonic Viera VT60 TVs
		Improved support for Samsung Q7 Series TVs
		Fixed detection of Panasonic Viera DX Series TVs
		Fixed detection of Samsung Q9 TVs
		Fixed detection of Samsung Soundbar MS750
		Fixed false-detection of XBMC
	Translation updates via Crowdin:
		Danish (100%)
		Korean (34%)
	Dependencies:
		Bump AdoptOpenJDK to 14.0.2
		Bump git-commit-id-plugin from 4.0.0 to 4.0.1
		Bump jna-version from 5.5.0 to 5.6.0
		Bump junrar from 4.0.0 to 6.0.1
		Bump MPlayer/MEncoder for macOS to SB66
		Bump oshi-core from 5.2.1 to 5.2.2
		Bump rome from 1.14.1 to 1.15.0
		Bump twelvemonkeys-imageio-version from 3.5 to 3.6

9.7.2 - 2020-07-11

	General:
		Fixed HTTPS and authentication in the web interface (thanks, outnos!)
		Fixed Windows service
		Fixed auto updater getting stuck on program startup
		Fixed high CPU usage for some users
		Fixed fontconfig warning
	Renderers:
		Added support for Sony STR-DN1080 AV Receiver (thanks, GurliGebis!)
		Fixed detection of newer versions of VLC on Apple TV (thanks, ajkessel!)
	Translation updates via Crowdin:
		Bulgarian (100%)
		French (100%)
		Hungarian (100%)

9.7.1 - 2020-07-05

	General:
		Implemented the minimize on startup option on macOS
		Added dates to the debug log zip (thanks, midhun1998!)
		Added profiling logging for the database
		Windows installer stops the existing service if it is running
		Windows installer starts the service if the checkbox is enabled at the end and the service is installed, instead of starting the GUI
		Windows installer does not try to start the GUI on computer startup if the service is installed
		GUI warns about using it as a GUI when it is already installed as a service
		The service uses our bundled Java instead of the system one
		Changed the default AC-3 transcoding bitrate to 448 for better transcoding compatibility
	Translation updates via Crowdin:
		Czech (100%)
		Danish (99%)
		English (United Kingdom) (25%)
		Finnish (100%)
		Polish (100%)
		Portuguese (100%)
		Portuguese (Brazilian) (100%)
		Russian (93%)
		Slovak (98%)
		Spanish (99%)
		Turkish (100%)
		Ukrainian (17%)
	Dependency updates:
		Bump maven-site-plugin from 3.9.0 to 3.9.1
		Bump oshi-core from 5.1.2 to 5.2.0
		Bump rome from 1.13.1 to 1.14.1
		Bump spotbugs-maven-plugin from 4.0.0 to 4.0.4

9.7.0 - 2020-06-21

	General:
		Improved browsing and scanning speed and stability
		Optimized database storage space
		Fixed aspect ratio comparisons
		Fixed the "Check for updates" button not finding updates
		Fixed support for Eclipse development
		Fixed freezes while browsing and scanning a folder at the same time
	Renderers:
		Improved support for high bit-depth videos on Samsung and Sony TVs, and VLC
		Fixed transcoding support in some cases on DirecTV, Panasonic, Samsung, Sony and Vizio TVs, and Android phones
	Translation updates via Crowdin:
		Chinese Traditional (100%)
		French (100%)
		Hungarian (100%)
		Polish (100%)
		Spanish (100%)
	Dependency updates:
		Bump surefire-version from 3.0.0-M4 to 3.0.0-M5

9.6.2 - 2020-06-15

	General:
		Fixed broken browsing on some renderers
		Fixed broken transcoding on renderers with KeepAspectRatio enabled
		Improved support for web interface on iOS (thanks, Jeff Puls!)
	Renderers:
		Updated support for external subtitles on VLC for Desktop (thanks, JuanPZ!)
	Translation updates via Crowdin:
		Russian (94%)
	Dependency updates:
		netty from 4.1.50 to 3.10.6

9.6.1 - 2020-06-14

	General:
		Fixed Linux startup error

9.6.0 - 2020-06-12

	General:
		Improved compatibility of files containing both supported and unsupported streams
		Improved support for MP4 and OGA/OGG audio on the web interface
		Fixed automatic updating on Windows and macOS
		Fixed renderer control windows not refocusing on Windows when renderer image was clicked
		Fixed support for external subtitles when using the se syntax in renderer config
		Fixed not transcoding embedded subtitles when we should
	Renderers:
		Updated support for external subtitles on VLC for iOS (thanks, JuanPZ!)
		Updated support for external subtitles on Panasonic VT60
	Translation updates via Crowdin:
		English (British) (5%)
		Macedonian (0%)
	Dependency updates:
		commons-io from 2.6 to 2.7
		exec-maven-plugin from 1.6.0 to 3.0.0
		JRE from 8 to 14.0.1
		maven-project-info-reports-plugin from 3.0.0 to 3.1.0
		metadata-extractor from 2.13.0 to 2.14.0
		netty from 3.10.6 to 4.1.50
		oshi-core from 5.1.0 to 5.1.2
		rome from 1.12.2 to 1.13.1

9.5.0 - 2020-05-24

	General:
		Significant improvements to scanning and browsing speed and resource use
		Fixed episode titles in the Media Library
		Fixed aspect ratio validation
		Added more automatic regression tests for file format detection
	Renderers:
		Added support for Vimu Player on Amazon Fire TV Stick (thanks, nouse and Nadahar!)
	Translation updates via Crowdin:
		Dutch (92%)
		Turkish (100%)
	Dependency updates:
		7zipj from 9.20-2.00 to 16.02-2.01
		assertj-core from 3.16.0 to 3.16.1
		junrar from 1.0.1 to 4.0.0
		oshi-core from 5.0.1 to 5.1.0

9.4.3 - 2020-05-09

	General:
		Added support for streaming and transcoding from AV1 video codec
		Added quickrun commands to aid rapid development
		Memory use improvements on macOS
		Transcoding compatibility fixes
		Fixed support for transcoding videos with no audio
	Renderers:
		Improved support for LG OLED TVs
		Improved support for Panasonic VT60 TVs
		Improved support for Sony AG-series TVs
		Improved support for Sony X-series TVs
	Translation updates via Crowdin:
		Serbian (87%)
		Turkish (100%)
	Dependencies:
		Updated assertj to 3.16.0
		Updated doxia-module-docbook-simple to 1.9.1
		Updated FFmpeg on macOS to 20200504 (5767a2e) to support more media formats
		Updated git-commit-id-plugin to 4.0.0
		Updated h2database to 1.4.199
		Updated icu4j to 67.1
		Updated jaxb-impl to 2.3.3
		Updated JMustache to 1.15
		Updated JNA to 5.5.0
		Updated junit5 to 5.6.2
		Updated maven-antrun-plugin to 3.0.0
		Updated maven-assembly-plugin to 3.3.0
		Updated maven-checkstyle-plugin to 3.1.0
		Updated maven-compiler-plugin to 3.8.1
		Updated maven-pmd-plugin to 3.13.0
		Updated maven-project-info-reports-plugin to 3.0.0
		Updated maven-site-plugin to 3.9.0
		Updated metadata-extractor to 2.13.0
		Updated Oshi to 5.0.1
		Updated plexus-utils to 3.3.0
		Updated rome to 1.12.2
		Updated saaj-impl to 1.5.2
		Updated spotbugs-maven-plugin to 4.0.0

9.4.2 - 2020-04-21

	General:
		Improved detection of M4V and MP4 files
		Improved automated regression tests for media format detection
		Improved detection of incomplete binaries
		Fixed Linux failing to use bundled FFmpeg (thanks, snicket2100!)
		Fixed support for custom server names with special characters (thanks, snicket2100!)
	Renderers:
		Improved support for H.264 videos on VLC for iOS
	Translation updates via Crowdin:
		Bulgarian (96%)
		Finnish (100%)
		French (100%)
		Hungarian (84%)
		Romanian (100%)
		Slovak (100%)
	Dependencies:
		Updated Chromecast api-v2 to 0.11.3
		Fixed broken FFmpeg binary on Linux x86
		Updated Google Gson to 2.8.6
		Updated Google Guava to 29.0
		Updated h2database to 1.4.200
		Updated Java Runtime Environment to 1.8.251

9.4.1 - 2020-04-08

	Translation updates via Crowdin:
		Bulgarian (93%)
		Czech (100%)
		Danish (99%)
		Finnish (99%)
		French (99%)
		Hebrew (21%)
		Italian (100%)
		Polish (99%)
		Portuguese (99%)
		Portuguese (Brazilian) (99%)
		Spanish (100%)
		Swedish (100%)
		Ukrainian (23%)
	Dependencies:
		Updated FFmpeg on macOS to fix a startup bug
		Updated JUnit5 to 5.6.1
		Updated Maven Javadoc plugin to 3.2.0
		Updated Maven Assembly plugin to 3.2.0

9.4.0 - 2020-04-05

	General:
		Started releasing 5 Linux builds: x86, x86_64, ARM, ARMhf and ARM64
		Linux builds all default to using the system FFmpeg if it exists
		Improved transcoding speed
		Fixed broken cache loading in some situations
		Fixed transcoding bugs
		Fixed subtitles bugs
		Improved logging
	Renderers:
		Added support for Denon AVR-4311CI (thanks, sc3141!)
		Added support for Denon AVR-X4200W (thanks, sc3141!)
	Translation updates via Crowdin:
		Danish (99%)
		Greek (92%)
		Hebrew (19%)
		Portuguese (99%)
		Swedish (99%)
	Dependencies:
		Fixed incorrect MediaInfo version on Windows, now it is 18.12
		Updated FFmpeg to 3362330 (20200328) on all operating systems
		Updated Twelvemonkeys ImageIO to 3.5

9.3.1 - 2020-03-22

	General:
		Updated build documentation in BUILD.md (thanks, luca-vercelli!)
	Renderers:
		Fixed too much transcoding on Samsung 9 series TVs
		Fixed WAV support on PS3
	Translation updates via Crowdin:
		Arabic (36%)
		Serbian (87%)
		Slovenian (60%)

9.3.0 - 2020-02-23

	General:
		Added support for devices that require MRR authorization, like Denon AVR devices (thanks, sc3141)
		Added support for symlinks in the folder selector
		Fixed subtitles being transcoded unnecessarily
		Fixed compiling on new OpenJDK versions
		Improved support for audio files
		Improved parsing of uncommon files
		Fixed attempting to add empty files
		Added some regression testing for our use of FFmpeg and MediaInfo
	Dependencies:
		Updated JRE to 1.8.241

9.2.0 - 2020-01-13

	General:
		Added more precise support for subtitles in renderer profiles. See the si and se options in DefaultRenderer.conf.
		Fixed uninstallation of Windows service (thanks, pponce!)
		Use secure connections for program updates (thanks, xaitax!)
		Fixed startup on Linux using ARM processors (thanks, felsen2011!)
		Logging improvements
	Renderers:
		Added support Sony BRAVIA AG series TVs (thanks, rubin55!)
		Improved support for 2019 Samsung TVs, including 8K streaming
		Improved support for Panasonic GX800B
	Translation updates via Crowdin:
		Chinese Traditional (100%)
		Croatian (44%)
		Danish (100%)
		English (United Kingdom) (3%)
		Hungarian (71%)
		Korean (33%)
		Slovak (100%)
		Slovenian (60%)
		Swedish (97%)

9.1.0 - 2019-11-01

	General:
		Added automatic updating to Linux and macOS (it already existed on Windows)
		Added the UMS version to the web interface
		Added a different icon in macOS dark mode (thanks, bcbomb47!)
		Fixed pixelation of icon on some Linux distributions
	Renderers:
		Fixed support for external subtitles on some Samsung TVs (thanks, pipin!)
	Translation updates via Crowdin:
		Bulgarian (93%)
		Croatian (29%)
		Danish (99%)
		Dutch (93%)
		Finnish (100%)
		Italian (100%)
		Korean (33%)
		Persian (35%)
		Turkish (100%)
	Dependencies:
		Updated JRE to 1.8.231

9.0.1 - 2019-10-06

	General:
		Fixed not using standalone Java on Linux
		Increased default maximum memory on Linux to match other OS (1280MB)
		Improved speed of some database lookups
		Improved speed of OpenSubtitles validation
		Logging improvements
		Switched from findbugs to spotbugs
		Fixed broken tooltips
		Fixed startup link not uninstalling on Windows
		Fixed error when prettifying some filenames
	Renderers:
		Improved support for Mirascreen  (thanks, Dušan Kazik)
		Improved support for Sony BluRay BDP-S3700
	Translation updates via Crowdin:
		Bulgarian (91%)
		Chinese Traditional (100%)
		Croatian (28%)
		Estonian (22%)
		Hungarian (70%)
		Russian (94%)
		Slovak (88%)
		Spanish (100%)
		Swedish (93%)
	Dependencies:
		Updated ImageIO to 3.4.2

9.0.0 - Changes since 9.0.0-b2 - 2019-09-06

	General:
		Adds UMS to Windows Firewall exceptions on install
		Better cleanup of install directory on install/uninstall on Windows
		Fixed transcoding when using our Docker image (thanks, tcely!)
		Fixed track numbers not prepending in Media Library
		Fixed startup crash when invalid characters are in the OS Path
		Fixed adding unsupported files to the database
	Renderers:
		Improved support for TrueHD videos on Samsung UHD TVs
	Translation updates via Crowdin:
		Chinese Traditional (94%)
		Croatian (20%)
		Czech (100%)
		Danish (89%)
		Finnish (32%)
		Japanese (100%)
		Polish (100%)
		Russian (93%)
		Slovak (88%)
		Thai (11%)
	Dependencies:
		Updated Git Commit ID Plugin to 2.2.4
		Updated JUnit to 5.2.0
		Updated Maven Compiler Plugin to 3.8.0
		Updated Maven Enforcer Plugin to 3.0.0-M1
		Updated Maven Javadoc Plugin to 3.0.1
		Updated Maven Site Plugin to 3.7
		Updated Metadata Extractor to 2.12.0 for improved image parsing performance

9.0.0 - Changes since 8.2.0 - 2019-09-06

	General:
		We no longer require Java installation on any operating system
		Adds UMS to Windows Firewall exceptions on install
		Added new renderer setting vbd (video bit depth) to allow filetype-specific bit-depth support configuration
		Fixed filename prettifying not displaying episode names and other related problems
		Fixed the PrependTrackNumbers renderer setting (thanks, tcely!)
		Fixed transcoding when using our Docker image (thanks, tcely!)
		Fixed startup crash when invalid characters are in the OS Path
		Fixed adding unsupported files to the database
	Renderers:
		Improved support for TrueHD videos on Samsung UHD TVs
	Languages:
		Fixed broken "hide engines" string
		Updated translations via Crowdin:
			Chinese Simplified (100%)
			Chinese Traditional (94%)
			Croatian (20%)
			Czech (100%)
			Danish (89%)
			Finnish (32%)
			French (100%)
			German (100%)
			Hungarian (68%)
			Italian (98%)
			Japanese (100%)
			Norwegian (89%)
			Polish (100%)
			Portuguese (Brazilian) (100%)
			Romanian (100%)
			Russian (93%)
			Slovak (88%)
			Spanish (96%)
			Swedish (93%)
			Thai (11%)
	Dependencies:
		Updated Chromecast api-v2 to 0.11.0
		Updated fm.last coverartarchive-api to 2.1.1
		Updated Git Commit ID Plugin to 2.2.4
		Updated icu4j to 64.2
		Updated JNA to 5.3.1
		Updated JUnit to 5.2.0
		Updated Maven Compiler Plugin to 3.8.0
		Updated Maven Enforcer Plugin to 3.0.0-M1
		Updated Maven Javadoc Plugin to 3.0.1
		Updated Maven Site Plugin to 3.7
		Updated Metadata Extractor to 2.12.0 for improved image parsing performance
		Updated Oshi to 3.13.3
		Updated Surefire to 2.22.2

9.0.0-b2 - 2019-07-30

	General:
		Fixed startup on Windows and Linux

9.0.0-b1 - 2019-07-26

	General:
		We no longer require Java installation on any operating system
		Added new renderer setting vbd (video bit depth) to allow filetype-specific bit-depth support configuration
		Fixed filename prettifying not displaying episode names and other related problems
		Fixed the PrependTrackNumbers renderer setting (thanks, tcely!)
	Languages:
		Fixed broken "hide engines" string
		Updated translations via Crowdin:
			Chinese Simplified updated
			French translation updated
			German translation updated
			Hungarian translation updated
			Italian translation updated
			Japanese translation updated
			Norwegian translation updated
			Polish translation updated
			Portuguese (Brazilian) translation updated
			Romanian translation updated
			Russian translation updated
			Spanish translation updated
			Swedish translation updated
	Dependencies:
		Updated Chromecast api-v2 to 0.11.0
		Updated fm.last coverartarchive-api to 2.1.1
		Updated icu4j to 64.2
		Updated JNA to 5.3.1
		Updated Oshi to 3.13.3
		Updated Surefire to 2.22.2

8.2.0 - 2019-06-21

	General:
		Removed duplicate information from TV episode filenames in the Media Library
		Improved filename recognition
		Append engines to filenames instead of prepend, to stop breaking alphabetization
		Added the possibility to have a virtual folder without adding it to the Media Library (thanks, maciekberry!)
		Fixed UMS not starting as a service on Windows (thanks, pponce!)
		Fixed a broken translation when alerting a user that they are sharing a non-existing folder
	Languages:
		Updated translations via Crowdin:
			Afrikaans translation updated
			Arabic translation updated
			Catalan translation updated
			Croatian translation updated
			Czech translation updated
			Danish translation updated
			Dutch translation completed
			German translation updated
			Greek translation updated
			English (UK) translation updated
			Finnish translation updated
			French translation updated
			Hebrew translation updated
			Hungarian translation updated
			Icelandic translation updated
			Italian translation updated
			Japanese translation completed
			Korean translation completed
			Norwegian translation updated
			Persian translation updated
			Polish translation updated
			Portuguese translation updated
			Portuguese (Brazilian) translation updated
			Romanian translation updated
			Russian translation updated
			Serbian (Cyrillic) translation updated
			Slovak translation updated
			Slovenian translation updated
			Spanish translation updated
			Thai translation updated
	Dependencies:
		Updated Apache HttpAsyncClient to 4.1.4

8.1.0 - 2019-05-03

	General:
		Performance improvements
		Fixed conversion of 3D subtitles
		Fixed bug with the computer sleep management feature (thanks, scriptorron and Nadahar!)
		Fixed bugs with Virtual Folders
		Fixed error when browsing web folders
		Updated build and install documentation (thanks, Ruben Barkow!)
	Renderers:
		Improved support for 4k and h265 videos on LG webOS TVs
		Improved support for Samsung MS750 soundbars
	Languages:
		Updated translations via Crowdin:
			Danish translation updated
			Dutch translation updated
			French translation updated
			Japanese translation validated
			Portuguese (Brazilian) translation updated
			Russian translation updated
			Turkish translation updated
	Dependencies:
		Updated h2database to 1.4.199, which improves speed and memory use

8.0.1 - 2019-03-31

	Dependencies:
		Rolled back h2database to 1.4.196, which fixes broken music metadata

8.0.0 - Changes since 7.9.0 - 2019-03-29

	General:
		Added new Shared Content tab for managing all local and web content
		Added country flags for audio and subtitles to video thumbnails in TRANSCODE folders
		Added option to customize the subtitles info that is appended to filenames
		Made the subtitles info more standardized
		Greatly optimized memory use and long-term stability (thanks, skeptical!)
		Improved default web content entries
		Database cleanup step removes files that are no longer shared
		Fixed a lot of bugs related to subtitles
		Fixed functionality of the Back button on the web interface in some situations
		Fixed "Season" not displaying on subsequent visits in Media Library
		Optimized performance of Media Library folders
		Improved reliability when using "Defer to MEncoder" option
		Fixed some broken Media Library queries
	Renderers:
		Allow MP3 streaming on VLC
		Transcode unsupported audio to MP3 on Samsung JU6400
		Fixed video transcoding on Sony Bravia EX TVs
	Languages:
		Updated translations via Crowdin:
			Dutch translation updated
			Italian translation completed
			Japanese translation completed
			Persian translation updated
			Polish translation completed and validated
			Russian translation updated
			Slovenian translation updated
			Serbian (Cyrillic) translation updated
			Ukrainian translation updated
	Dependencies:
		Updated MediaInfo to 18.12 on Windows and macOS
		Updated h2database to 1.4.198

8.0.0 - Changes since 8.0.0-RC1 - 2019-03-29

	General:
		Improved reliability when using "Defer to MEncoder" option
		Fixed functionality of the Back button on the web interface in some situations
		Fixed "Season" not displaying on subsequent visits in Media Library
		Optimized performance of Media Library folders
		Fixed some broken Media Library queries
		Fixed music info (artist, album, genre, album artist, and year) not being saved to the resource or database
	Renderers:
		Allow MP3 streaming on VLC
		Transcode unsupported audio to MP3 on Samsung JU6400
		Fixed video transcoding on Sony Bravia EX TVs
	Languages:
		Updated translations via Crowdin:
			Dutch translation updated
			Italian translation completed
			Japanese translation completed
			Persian translation updated
			Polish translation completed and validated
			Russian translation updated
			Slovenian translation updated
			Serbian (Cyrillic) translation updated
			Ukrainian translation updated
	Dependencies:
		Updated h2database to 1.4.198

8.0.0-RC1 - 2019-2-22

	General
		Database cleanup step removes files that are no longer shared
		Cleanup of new config settings
		All changes in 7.9.0

7.9.0 - 2019-02-22

	General:
		Added the ability to ignore folders by name, which defaults to ".unwanted"
		The server shows up on devices sooner
		Increased the difference between button hover/pressed states
		Improved stability and logging when moving files after fully playing
		Improved recognition of AAC
		Fixed H.264 profile not updating
		Fixed low bitrate audio on transcoded web videos (thanks, SsJVasto!)
		Fixed content updating in the Media Library on some devices
		Logging fixes
	Renderers:
		Improved support for Roku 4
		Improved support for Samsung 9 Series TVs
	Languages:
		Updated translations via Crowdin:
			Dutch translation updated
			Bulgarian translation updated
			Korean translation updated
			Swedish translation updated
			Turkish translation updated

8.0.0-b1 - 2019-01-12

	General:
		Added option to disable FFmpeg GPU acceleration
		Fixed too much transcoding due to not respecting language priority settings
		Fixed failure to store audio stream information
		Fixed failure to start
		Fixed missing text when adding web content
		Fixed missing text on the first time language chooser
		Fixed text clash on the Subtitles settings subtab of the Transcoding settings tab
		Fixed logspam
		All changes in 7.8.0

7.8.0 - 2019-01-12

	General:
		Added examples for all binary tools paths in UMS.conf (thanks, Amadeus-!)
		Added detection of JDK to the Windows installer (thanks, siboXD!)
		Fixed custom option parsing for ffmpeg_gpu_decoding_acceleration_method (thanks, goncalossilva!)
		Fixed error when FFmpeg deferred to MEncoder
	Web interface:
		Added Subtitle Translator to the menu (thanks, atamariya!)
		Added new home screen with automatic entry (thanks, Abel Espinosa!)
		Added player navigation using keys to return to home screen (thanks, Abel Espinosa!)
		Added new logo icon fully displayed and transparent in web interface browse view (thanks, Abel Espinosa!)
		Made caption, folder list and play toolbar buttons compliant with material design (thanks, Abel Espinosa!)
		Fixed audio thumbnails (thanks, Abel Espinosa!)
		Fixed some buttons not displaying correctly (thanks, Abel Espinosa!)
		Fixed broken hover effect on Firefox (thanks, Abel Espinosa!)
		Modified menu icons
	Languages:
		Updated translations via Crowdin:
			French translation updated
			Icelandic translation updated
			Japanese translation updated
			Ukranian translation updated

8.0.0-a2 - 2018-12-27 - Changes since 8.0.0-a1

	General:
		Fixed support for picture-based subtitles
		Fixed images being displayed in low quality
		Fixed a bug when writing OpenSubtitles data to the database
		Fixed audio flags in TRANSCODE folders
		All changes in 7.7.1
	Dependencies:
		Updated MediaInfo to 18.12 on Windows and macOS

7.7.1 - 2018-12-27

	General:
		Fixed broken transcoding via MEncoder on Windows and Linux
		Improved support for Sony BRAVIA EX Series TVs
	Languages:
		Updated translations via Crowdin:
			French translation updated
			German translation completed
			Portuguese translation completed
			Portuguese (Brazilian) translation completed

8.0.0-a1 - 2018-12-21 - Changes since 7.7.0

	General:
		Added new Shared Content tab for managing all local and web content
		Added country flags for audio and subtitles to video thumbnails in TRANSCODE folders
		Added option to customize the subtitles info that is appended to filenames
		Made the subtitles info more standardized
		Greatly optimized memory use and long-term stability (thanks, skeptical!)
		Improved default web content entries
		Fixed a lot of bugs related to subtitles

7.7.0 - 2018-12-21

	General:
		Improved code formatting (thanks, drakulis!)
		Fixed double subtitles when transcoding video
		Fixed XViD recognition
		Fixed incorrect music genre labels (thanks, maciekberry!)
		Fixed web stream transcoding
	Renderers:
		Improved support for Philips PUS TVs
		Improved support for Samsung Q6 Series TVs
		Improved support for Samsung Q9 Series TVs
	Web interface:
		Use H.264 on the web interface in Chrome and Firefox
		Removed the limit on resolution
		Added font scaling setting (thanks, Abel Espinosa!)
		Removed custom scrollbar styling (thanks, Abel Espinosa!)
		Fixed a hover effect bug on Firefox (thanks, Abel Espinosa!)
		Fixed the dynamic view (thanks, Abel Espinosa!)
	Languages:
		Updated translations via Crowdin:
			Chinese Simplified translation completed
			Czech translation completed and validated
			German translation updated
			Hungarian translation updated
			Portuguese (Brazilian) translation updated
			Romanian translation completed and validated
			Russian translation updated
			Slovak translation updated
			Thai translation updated

7.6.2 - 2018-11-22

	General:
		Fixed broken browsing on some devices

7.6.1 - 2018-11-22

	General:
		Increased thumbnail compression for less memory use
		Fixed broken browsing on some Samsung devices (thanks, drakulis!)
		Fixed fully played thumbnails not working after restarts
		Improved code formatting (thanks, drakulis!)
	Languages:
		Chinese Simplified translation updated
		Swedish translation updated

7.6.0 - 2018-11-16

	General:
		Started to release installer wizard for macOS (thanks, js-kyle!)
		Started to use the "Album Artist" field for better audio file browsing of compilations (thanks, maciekberry!)
		Improved network connection stability (thanks, reorder!)
		Improved the web interface's accessibility and support for remote controls (thanks, acanive!)
		Removed the broken whitelist functionality (thanks, Nadahar!)
		Removed the broken plugins functionality (thanks, Nadahar!)
		Improved the Docker configuration (thanks, atamariya!)
		Improved the speed of our automated testing suite
		Improved automated testing of filename prettifying (thanks, stasinos!)
		Improved our default folder sharing stability (thanks, Nadahar!)
		Improved support for aspect ratio and scan order (thanks, Nadahar!)
		Improved file scanning/parsing speed
		Fixed tsMuxeR on macOS (thanks, onon765trb!)
		Fixed burning picture subtitles when other filters are also used in FFmpeg
		Fixed FFmpeg not enabling the GPU configuration toggle
		Fixed thumbnails not persisting to the database unless TRACE logging is enabled
		Fixed binaries not being picked up from the PATH on Linux (thanks, Nadahar!)
		Fixed support for Java 10+ on Linux
		Added build documentation to BUILD.md
		Updated documentation in CONTRIBUTING.md and STYLEGUIDE.md
		Improved code formatting (thanks, drakulis!)
	Formats/Codecs: (thanks, Sami32!)
		Added recognition of video codecs: ASF, FFV1, RLE, S4UD, TGA and VRO
		Added recognition of audio formats: CAF
		Added recognition of audio codecs: CELP, MACE, Nellymoser and QCELP
		Fixed parsing of framerates via MediaInfo
		Improved recognition of AAC, FLV and WMA
	Renderers:
		Added support for Bush Freeview (thanks, atamariya!)
		Added support for the built-in "Resume" functionality on Samsung TVs (thanks, drakulis!)
		Improved support for H.264 codec and SRT subtitles on PS4 (thanks, fgimenezm!)
	Languages:
		Updated translations via Crowdin:
			Arabic translation updated
			Bulgarian translation updated
			Catalan translation updated
			Chinese Simplified translation updated
			Chinese Traditional translation updated
			Croatian translation updated
			Czech translation updated
			Danish translation updated
			Dutch translation updated
			Finnish translation updated
			French translation completed and validated
			German translation updated
			Greek translation updated
			Hungarian translation updated
			Italian translation completed
			Japanese translation updated
			Korean translation updated
			Norwegian translation updated
			Persian translation updated
			Polish translation completed and validated
			Portuguese translation updated
			Portuguese (Brazilian) translation updated
			Romanian translation updated
			Russian translation updated
			Slovak translation updated
			Slovenian translation updated
			Serbian (Cyrillic) translation updated
			Spanish translation completed
			Swedish translation updated
			Turkish translation updated
	Dependencies:
		Added commons-text 1.3 (thanks, Nadahar!)
		Updated Cling to 2.1.2
		Updated commons-io to 2.6 (thanks, Nadahar!)
		Updated commons-lang3 to 3.7
		Updated JUnrar to 1.0.1 (thanks, Nadahar!)
		Updated Seamless to 1.1.2
		Updated sevenzip jbinding to 9.20-2.00beta
		Updated tsMuxeR on macOS to 2.6.11

7.5.0 - 2018-10-13

	General:
		Added animated Restart Server button when a restart is needed to apply a new setting (thanks, Nadahar!)
		Added hover and push effects to buttons (thanks, Nadahar!)
		Added Docker build files (thanks, atamariya!)
		Added ability to specify supported framerates in renderer configs (thanks, Nadahar!)
		Improved support for Windows XP (thanks, Nadahar!)
		Improved support for DFF, DSF, MP4 and WAV files (thanks, Sami32!)
		Updated the GUI for FFmpeg options
		Fixed duplicate hardware acceleration options
		Fixed the state of scan buttons while startup scan is running
		Fixed the display of the web interface on Safari
		Fixed MEncoder not transcoding to H.264 on macOS
		Fixed a lot of minor bugs
	Renderers:
		Added detection of more Samsung mobile devices (thanks, Sami32!)
		Improved support for Onkyo audio receivers
		Improved support for Samsung UHD (4k) TVs (thanks, SurfaceS!)
		Improved support for Samsung Galaxy Note Tab (thanks, Sami32!)
		Fixed FLAC playback on Xbox One (thanks, 25233Guyver!)
	Languages:
		Updated translations via Crowdin:
			Chinese Simplified translation completed
			Czech translation completed and validated
			Portuguese (Brazilian) translation updated
			Slovak translation updated
			Spanish translation completed
	Dependencies:
		Updated Maven Assembly plugin to 3.1.0
		Updated Maven Compiler plugin to 3.7.0
		Updated Maven Enforcer plugin to 1.4.1
		Updated Maven Findbugs plugin to 3.0.5
		Updated Git Commit ID plugin to 2.2.3
		Updated gson to 2.8.2

7.4.0 - 2018-09-22

	General:
		Uses the media folders by default on Windows and macOS instead of the whole user directory
		Added support for using GPU (video cards) for decoding via FFmpeg (thanks, onon765trb!)
		Added option for higher quality audio resampling via FFmpeg (thanks, onon765trb!)
		Files downloaded via the web interface have the correct filename (thanks, js-kyle!)
		Improved stability when using custom FFmpeg settings (thanks, onon765trb!)
		Made plugin web queries use SSL/HTTPS
		Stop sometimes throwing errors when downgrading versions
		Disabled the broken minimization on macOS
		Fixed the wizard file chooser not working on macOS
	Languages:
		Updated translations via Crowdin:
			Chinese Traditional translation completed
			French translation completed and validated
			Italian translation updated
			Polish translation completed and validated
	Renderers:
		Fixed aspect ratio of transcoded videos on Panasonic ST60 TVs

7.3.1 - 2018-09-01

	General:
		Fixed transcoding of videos with multiple audio streams with FFmpeg
		Fixed not being able to delete folders containing folders that are within watched folders on Windows
		Fixed Fully Played status not saving for some users
		Fixed files not being immediately deleted from the database if their parent folder was deleted
		Fixed standalone build auto updater downloading non-standalone builds
	Languages:
		Updated translations via Crowdin:
			Chinese Simplified translation completed
			French translation completed and validated
			Italian translation updated
			German translation completed
			Polish translation completed and validated
			Portuguese translation completed
			Portuguese (Brazilian) translation updated
			Romanian translation completed
			Russian translation completed
			Spanish translation completed

7.3.0 - 2018-08-13

	General:
		Started to release standalone builds for Windows (no Java installation required)
		Added option to disable startup folder scanning in the first-run wizard
		Fixed fully played status sometimes not saving
	Languages:
		Updated translations via Crowdin

7.2.1 - 2018-07-29

	General:
		Fixed a database upgrade bug
	Languages:
		Updated Bulgarian translation via Crowdin

7.2.0 - 2018-07-27

	General:
		Auto-updater no longer requires UMS to be run with admin rights on Windows
		Improved support for ATRAC and DolbyE formats
		Reduced size of local database dramatically
		Increased maximum memory limit on macOS to match Windows
		Disabled Chromecast Extension API by default
		Improved documentation
		Improved database referential integrity
		Fixed bugs with the auto-updater on Windows
	Languages:
		Allow translation of more of the auto-updater
		Updated translations via Crowdin

7.1.0 - 2018-06-16

	General:
		Aspect ratio is maintained in web interface thumbnails
		Updated web interface to play OGA audio
		Cleaned up and fixed DefaultRenderer.conf
		Display whether video is a sample with prettifying enabled
		Fixed AAC audio parsing via FFmpeg
		Fixed movie edition not being displayed
		Fixed handling of multiple video streams while transcoding
		Improved logging
		Fixed Resume file support on some renderers
		Fixed maximum memory setting on Java 9+
	Languages:
		Added Croatian translation (thanks, Ram Demon!)
		Updated translations via Crowdin
		Fixed incorrect translations being applied to some settings
	Renderers:
		Improved support for Panasonic DX series TVs
		Fixed external ASS/SSA subtitles support on Samsung 8 and 9 series TVs
	Dependencies:
		Updated MediaInfo to 18.03.1

7.0.1 - 2018-04-15

	General:
		Improved thumbnail support
		Improved folder scanning speed
		Reduced memory use during folder scanning
		Fixed fully played feature on clean installs
		Fixed tsMuxeR FFmpeg support
		Updated UMS.conf with changes from 7.0.0
	Languages:
		Updated German, Italian, Norwegian, Russian and Swedish translations via Crowdin
	Renderers:
		Added support for Roku TV (NSP 8)
		Improved support for Roku 3

7.0.0 - 2018-03-27 - Changes since 6.8.0

	General:
		Added "TV Shows", "Movies", "3D Movies", and "Unsorted" folders to the "Media Library" folder
		Added right-click menu to navigation pane
		Renamed "Cache" folder to "Media Library" folder and enabled it by default
		Changed "Hide" options to "Show", e.g. "Hide Media Library folder" becomes "Show Media Library folder"
		When a file is added/changed/removed in a shared folder, UMS detects it
		Fully played tracking is stored in the SQL database
		Shared folders are scanned for changes on startup (configurable)
		Made folder scanning up to 10x faster
		Made Media Library browsing faster
		Gave folder scanning a lower priority than other UMS functions to make them work more smoothly
		Fixed some bugs related to sending media metadata (org_pn) to renderers
		Fixed bug where removing a directory in UMS does not remove its contents from the Media Library.
		Fixed sorting in dynamic folders
		Reduced lookups and bandwidth to OpenSubtitles
		Fixed MusicBrainz bugs
		Fixed many other bugs
	Languages:
		Synchronized translations with Crowdin
	Renderers:
		Added Samsung 8 Series config
		Updated FetchTV config
		Improved support for Samsung Galaxy S7

7.0.0 - 2018-03-27 - Changes since 7.0.0-rc2

	General:
		Made folder scanning up to 10x faster
		Made Media Library browsing faster
		Gave folder scanning a lower priority than other UMS functions to make it work more smoothly
		Added configuration option to toggle shared folder scanning on startup
		Fixed "By Date" virtual folders on joined folders
		Fixed a database initialization bug
		Fixed order of "By date" folders, now they go from newest to oldest
		Fixed some bugs related to sending media metadata (org_pn) to renderers
	Languages:
		Synchronized translations with Crowdin
	Renderers:
		Added Samsung 8 Series config
		Updated FetchTV config
		Improved support for Samsung Galaxy S7

7.0.0-rc2 - 2018-01-04 - Changes since 7.0.0-rc1

	General:
		Added "Watched" folders to the Media Library, to mirror "Unwatched" functionality
		Fixed crashing when shared folders don't exist, aren't folders, or access is denied
		Fixed broken Media Library entries
		New Media folder is hidden by default (the same functionality exists in Media Library)
		All changes in 6.7.3, 6.7.4 and 6.8.0
	Dependencies:
		Updated h2database to 1.4.196

6.8.0 - 2018-01-04

	General:
		Added shared folder selection to the wizard
		Improved matching of results from CoverArtArchive
		Improved text in the wizard
		Fixed detection of Java Runtime Environment 9 on Windows
		Fixed charset handling during subtitle conversions
		Fixed video not always transcoding when encoded audio passthrough is used
		Fixed an exception if the renderer replied to GetProtocolInfo but didn't include sink
		Formatting in UMS.conf
		Various bug fixes
	Languages:
		Added Bengali translation (empty for now, please contribute to it on Crowdin!)
		Improved support for Japanese characters
	Renderers:
		Added 4k support to VLC for iOS
		Added support for sending 4k MP4 videos to PS4 natively

6.7.4 - 2017-10-03

	General:
		Fixed a bug where thumbnails wouldn't always be generated when MediaInfo isn't used or available
		Fixed regression in folder thumbnails on non-Windows platforms
		Fixed a crash when the web interface's port is occupied, and do not fail restarting the server, if the server hasn't created yet (thanks, Zsombor Gegesy!)
		Fixed many general bugs
	Renderers:
		Added support for HE-AAC audio in MKV and MP4 files on LG BP550
		Improved detection and file support for LG WebOS TVs

6.7.3 - 2017-08-13

	General:
		Improved support for AVI and MJPEG
		Improved general DLNA implementation
		Fixed duplicate entries in transcode folders
		Fixed logging in macOS
		Fixed menu name in macOS
	Renderers:
		Added renderer configuration for conversion of 3D video to 2D
		Added support for Fetch TV
		Added support for Onkyo TXNR8xx
		Improved support for Cambridge Audio Azur BD
		Improved support for OPPO BDP
		Improved support for Panasonic VIERA TXL32V10E
		Improved support for Sony BRAVIA 5500 and EX TVs
		Improved support for Sony SMP-N100
		Improved support for Sony STR-DA5800ES
		Fixed album art for Onkyo receivers (and probably others)
		Fixed support for Xbox 360
	Dependencies:
		Updated MediaInfo to 0.7.97, which:
			Improves support for HEVC (H.265), FLV, MKV, TIFF and more

7.0.0-rc1 - 2017-08-04 - Changes since 7.0.0-b2

	General:
		Increased speed of Media Library features
		Fixed sorting of TV seasons
		Fixed false lookup matches of titles
		Fixed realtime file adding in new folders
		Fixed forgetting about a file after moving it
		Fixed many other bugs
		Reduced lookups and bandwidth to OpenSubtitles
		Fixed MusicBrainz bugs
		All changes in 6.7.0, 6.7.1 and 6.7.2
		Unreleased changes from v6:
			Improved support for AVI and MJPEG
			Improved general DLNA implementation
			Fixed duplicate entries in transcode folders
			Fixed logging in macOS
			Fixed menu name in macOS
	Renderers:
		Unreleased changes from v6:
			Added renderer configuration for conversion of 3D video to 2D
			Added support for Onkyo TXNR8xx
			Improved support for Cambridge Audio Azur BD
			Improved support for OPPO BDP
			Improved support for Panasonic VIERA TXL32V10E
			Improved support for Sony BRAVIA 5500 and EX TVs
			Improved support for Sony SMP-N100
			Improved support for Sony STR-DA5800ES
			Fixed album art for Onkyo receivers (and probably others)
			Fixed support for Xbox 360
	Dependencies:
		Updated h2database to 1.4.195
		Unreleased changes from v6:
			Updated MediaInfo to 0.7.97, which:
				Improves support for HEVC (H.265), FLV, MKV, TIFF and more

6.7.2 - 2017-07-09

	General:
		Added support for WMA10
		Improved splash screen timing and enabled it by default
		Improved support for MediaInfo on non-Windows platforms
		Improved CPU and memory logging
		Improved detection of network speed
		Updated comments in DefaultRenderer.conf
		Updated documentation
		Fixed trace logging on macOS
		Fixed a crash on Windows 10
	Languages:
		Synchronized translations with Crowdin
		Fixed Hebrew language support
	Dependencies:
		Updated FFmpeg
		Updated JNA to 4.4.0
		Updated Surefire to 2.20

6.7.1 - 2017-06-11

	General:
		Fixed playback on Linux
		Fixed support for OGA and 3GA files
	Dependencies:
		Updated MediaInfo to 0.7.96

6.7.0 - 2017-06-10

	General:
		Added a button for the web interface
		Expanded support for preventing sleep mode on Windows and macOS
		Improved support for MusicBrainz
		Improved support for CoverArtArchive
		Improved support for images
		Improved thumbnailing
		Updated documentation
		Improved DIDL-Lite implementation
		Added support for more RealAudio formats
		Fixed DVD support
		Fixed many bugs
	Languages:
		Synchronized translations with Crowdin
	Renderers:
		Added support for Chromecast Ultra
		Added support for MXPlayer on Google Android
		Added support for Microsoft Windows Media Player
		Improved support for Chromecast
		Improved support for Samsung 9 Series TVs
		Improved support for Sony BRAVIA EX TVs
		Improved detection of Onkyo TXNR7xx devices
		Improved detection of Panasonic Viera ST60 TVs
		Improved detection of Samsung J6400 TVs
		Improved detection of Samsung JU6400 TVs
		Improved detection of Samsung Galaxy S5 phones
		Improved detection of Sony BRAVIA XE TVs
	Dependencies:
		Updated external-maven-plugin to 0.2
		Updated FFmpeg to latest builds
		Upgraded LogBack to version 1.2.3
		Updated maven-surefire-plugin to 2.20
		Updated MediaInfo to 0.7.94
		Updated metadata-extractor to 2.10.1
		Updated TwelveMonkeys ImageIO to version 3.3.1

7.0.0-b2 - 2017-04-02

	General:
		Fixed bugs with the fully played feature
	Languages:
		Synchronized translations with Crowdin

7.0.0-b1 - 2017-03-26 - Changes since 7.0.0-a1

	General:
		Added "Unwatched" folder to the videos folder if "Hide fully played media" is not enabled
		File addition/removal is handled specifically instead of doing a library scan
		Optimized database storage
		Reduced memory use
		Fixed the setting to hide fully played media in the Media Library
		Fixed sorting in Media Library virtual folders
		Fixed thread-safety/concurrency bugs
		All changes in 6.5.3 and 6.6.0
		Improved logging
	Languages:
		Synchronized translations with Crowdin
	Renderers:
		Improved support for Samsung 9 series TVs
		Improved detection of Panasonic ST60 TVs
		Improved detection of Samsung JU6400 TVs
	Dependencies:
		Updated external-maven-plugin to 0.2
		Updated FFmpeg to the latest builds

6.6.0 - 2017-02-25

	General:
		Added support for AIFF files
		Improved detection of the language of subtitles
		Debugging and logging improvements
		Fixed forcing the usage of discrete GPUs on Apple computers with dual GPUs
		Fixed minor bugs
	Languages:
		Added Thai translation
		Synchronized translations with Crowdin
	Renderers:
		Added support for Panasonic DMR Blu-ray recorders
		Added support for Pioneer Blu-ray players
		Added support for Sony BRAVIA XD 70/75 series TVs
		Added support for Yamaha RX-A2050
		Enabled UPnP control support on Panasonic TVs
		Improved support for Google Chromecast
		Improved support for LG WebOS TVs
		Improved support for Panasonic Viera VT60 TVs
		Improved support for Philips PFL TVs
		Improved support for Sony BRAVIA KDL-NX800 series TVs
		Improved support for Sony BRAVIA XD 70/75/80/83/85/93/94 series TVs
		Fixed image stretching on Sony BRAVIA 5500 series TVs
	Dependencies:
		Updated Apache commons-lang to 3.5
		Updated ChromeCast Java API to 0.9.2
		Updated dcraw to 9.27
		Updated ICU4J to 58.2
		Updated logback to 1.1.8
		Updated MediaInfo to 0.7.91

6.5.3 - 2017-01-07

	General:
		Added detection of the Chromium and Vivaldi web browsers
		Fixed bug where video container and codec settings weren't saved
	Languages:
		Synchronized translations with Crowdin
	Renderers:
		Added support for Sony Bravia X series TVs
	Dependencies:
		Updated Git Commit ID plugin to 2.2.1
		Updated Maven Antrun plugin to 1.8
		Updated Maven Assembly plugin to 3.0.0
		Updated Maven Compiler plugin to 3.6.0
		Updated Maven Enforcer plugin to 1.4.1
		Updated Maven Findbugs plugin to 3.0.4
		Updated Maven Javadoc plugin to 2.10.4
		Updated Maven PMD plugin to 3.7
		Updated Maven Project Info Reports plugin to 2.9
		Updated Maven Site plugin to 3.6
		Updated Maven Surefire plugin to 2.19.1
		Updated Maven Surefire Report plugin to 2.19.1

7.0.0-a1 - 2016-12-31

	General:
		Added "TV Shows", "Movies", "3D Movies", and "Unsorted" folders to the "Media Library" folder
		Added right-click menu to navigation pane
		Renamed "Cache" folder to "Media Library" folder and enabled it by default
		Changed "Hide" options to "Show", e.g. "Hide Media Library folder" becomes "Show Media Library folder"
		Library is re-scanned whenever a file is added/changed/removed in a shared folder
		Fixed bug where removing a directory in UMS does not remove its contents from the Media Library.
		Fixed sorting in dynamic folders
		Fully played tracking is stored in the SQL database

6.5.2 - 2016-11-27

	General:
		Respect the renderer setting H264Level41Limited when deciding whether to stream or transcode
		Search for subtitles in alternative folder even when a subtitle was already found (thanks, tdcosta100!)
		Logging improvements
		Improved program shutdown stability
		Updated docs
		Updated image parsing from MediaInfo and Sanselan to Imaging
		Fixed manual renderer selection
		Improved support for OGA, MKA, ADTS, WEBM, 3GA and 3G2A files
		Made disabling transcoding more reliable
		Minor bugfixes
	Languages:
		Minor English updates
		Synchronized translations with Crowdin
	Renderers:
		Added FLAC support on Sony PS4
		Improved AAC support on LG LM620 TVs
		Improved detection of Sony Bravia W series TVs
		Improved AVI/DivX support on Panasonic TX-L32V10E TVs
		Improved Google Chromecast support
		Fixed LPCM audio on Sony PS3
		Fixed aspect ratios on Sony Bravia 5500 series TVs
	Dependencies:
		Updated h2database to 1.4.193

6.5.1 - 2016-10-02

	General:
		Added Dolby Atmos detection
		Added renderer config setting RemoveTagsFromSRTSubtitles
		Config file fixes and improvements
		Reduced CPU usage
		Improved adherence to DLNA standards
		Restart button changes to red when a restart is required
		Fixed audio channel parsing
		Fixed audio pitch when transcoding some files
	Languages:
		Synchronized translations with Crowdin
	Renderers:
		Added support for VLC for desktop
		Improved seeking support on AnyCast
		Improved support for some filetypes on VLC for iOS
		Improved support for Panasonic E6 TVs
		Improved support for AVI files on XBMC
	Dependencies:
		Updated jaudiotagger to 2.2.5
		Updated MediaInfo to 0.7.88
		Updated NSIS to 2.5.1

6.5.0 - 2016-08-01

	General:
		Use ellipses for overflowing text in the left menu on the web interface
		Improved speed of parsing files
		Improved documentation in DefaultRenderer.conf, UMS.conf and the code
		Fixed support for semicolons in paths in FFmpeg
		Fixed the cancellation of media library scans
		Fixed videos being transcoded too often because of bitrate halving
		Fixed support for video files within compressed folders
		Fixed the MIME type for WAV DTS files
	Renderers:
		Added support for LG Blu-ray players
		Added support for Naim Mu-So wireless audio systems
		Improved detection of LG TVs
		Improved support for AC-3 audio on VLC on iOS and Apple TVs
		Improved support for XviD codec on Panasonic TVs and VLC on iOS and Apple TVs
		Improved support for images on Panasonic TXL32V10E TVs
		Fixed support for virtual folders like New Media and Cache on Panasonic TVs
		Fixed support for WebVTT subtitles on Samsung TVs
	Languages:
		Synchronized translations with Crowdin
		Danish translation was completed and validated (thanks, jensen83, nba, squadjot, The_lonely_Glowstone and the_slayer_dk!)
		Portuguese translation was completed (thanks, arqmatiasreis, El_Locco, Nadahar and plucas!)
	External Components:
		Updated assertj to 2.5.0
		Updated ChromeCast Java API to 0.9.2
		Updated Cling to 2.1.1
		Updated commons-io to 2.5
		Updated doxia plugin to 1.7
		Updated exec maven plugin to 1.5.0
		Updated gson to 2.7
		Updated logback to 1.1.7
		Updated maven antrun plugin to 1.8
		Updated maven compiler plugin to 3.5.1
		Updated maven enforcer plugin to 1.4.1
		Updated maven site plugin to 3.5.1
		Updated maven source plugin to 3.0.1
		Updated MediaInfo to 0.7.87
		Updated Netty to 3.10.6

6.4.0 - 2016-06-26

	General:
		Regularly initiate UPnP searches for new renderers
		Added renderer config settings HalveBitrate and SupportedVideoBitDepths
		Prevent sleep mode while streaming by default
		Tweaked language
		Improved/fixed some documentation (thanks, Sami32!)
		Improved file parsing speed
		Improved logging
		FFmpeg no longer defers to MEncoder for embedded fonts since it supports them
		FFmpeg no longer defers to MEncoder for internal ASS subtitles
		ALIVE messages send less frequently by default
		Fixed support for CMYK JPEG images
		Fixed 24-bit FLAC fake videos showing up for non-PS3 renderers
		Fixed unsupported subtitles being streamed
		Fixed transcoding bitrate in rare cases
		Fixed MIME types for WAV audio and TIFF images
		Fixed renderer TextWrap
		Fixed renderers only being detected if they are started before UMS
	Renderers:
		Added support for VLC on Apple TV
		Improved video quality on wireless networks for Panasonic VT60
		Improved support for subtitles on Panasonic CX700 Series TVs
		Improved support for Panasonic CX680 Series TVs
		Improved support for Panasonic E6 Series TVs
		Improved support for Sony Bravia NX800 TVs (thanks, prescott66!)
		Improved detection of Vizio TVs
	Languages:
		Czech translation was completed (thanks, jirkapas and panther7!)
		French translation was completed and validated (thanks, archaos, Kielo, Kirvx, misterfred and Nadar!)
		Italian translation was completed (thanks, alebrambilla1986, av3c01, bonatigennaro7, FoxGhost07, fsc_mar, johnjonh, jumputer, morag87, RickyReds, supp and vladiesel!)
		Polish translation was completed and validated (thanks, anonymodmous, K4r0lSz, Nadar and robo25!)
		Russian translation was completed (thanks, antonyfg, dronidzer, guzu-guzu, lxnderty, Nadar and Tianuchka!)
		Swedish translation was completed (thanks, klebom, linushg111, mattias_karlsson_89, millenniumb, Nadar, qwert352, rchk, richarda, Rowly, sebastianboos, Stetoskop, strayhat and swarish!)
		Turkish translation was completed and validated (thanks, hasanbahcekapili, OnarEngincan and onuroztemizel!)
	External Components:
		Updated FFmpeg to builds from this month
		Updated FLAC to 1.3.1 (thanks, Sami32!)
		Updated h2database to 1.4.192
		Updated MediaInfo to 0.7.86

6.3.2 - 2016-05-27

	General:
		Added user config setting ALIVE_delay
		Fixed calculating network speeds with offline renderers
		Fixed detection of the MPEG-1 video codec
	Renderers:
		Fixed connectivity with Sony renderers
	Languages:
		Synchronized translations with crowdin

6.3.1.1 - 2016-05-22

	General:
		Fixed connectivity issues

6.3.1 - 2016-05-20

	General:
		Improved connectivity with devices
		Improved support for 3D subtitles
		Fixed support for PAL DVDs
	Renderers:
		Improved support for LG EG910V TVs (thanks, ZakarFin!)
		Improved support for Panasonic Viera E6 Series TVs (thanks, Sami32!)
		Improved detection of Windows Media Player (thanks, WolfganP!)
		Fixed support for WMV 8 and below on Panasonic TVs
	Languages:
		Synchronized translations with crowdin
	External Components:
		Updated Cobertura Maven Plugin to 2.7
		Updated Maven PMD Plugin to 3.6
		Updated Maven Source Plugin to 3.0.0
		Updated slf4j to 1.7.21

6.3.0 - 2016-05-07

	General:
		Added renderer config setting VideoFormatsSupportingStreamedExternalSubtitles
		Added renderer config setting StreamSubsForTranscodedVideo
		Ignore the article "a" by default, along with "the"
		Improved support for 3D subtitles
		Improved support for streaming external subtitles
		Defer to FFmpeg for transcoding VobSub subtitles
		Fixed header animation delay on web interface
	Renderers:
		Added support for Yamaha RXV500D (thanks, newbietux!)
		Improved support for Miracast M806
		Improved support for Panasonic Viera GT50 TVs (thanks, pcjco!)
		Improved support for Panasonic Viera TXL32V10E TVs
	Languages:
		Synchronized translations with crowdin
	External Components:
		Updated FFmpeg
		Updated MediaInfo to 0.7.85
		Updated MPlayer/MEncoder for Windows to SB65

6.2.2 - 2016-04-09

	General:
		Improved support for subtitles in FFmpeg
		Improved support for custom fonts
		Improved general performance
		Added renderer config setting KeepAspectRatioTranscoding
		Fixed FFmpeg not using the TranscodedVideoAudioSampleRate renderer config setting
		Fixed detection of 3D videos
		Fixed filenames starting with "The" being listed first
		Fixed link to musicbrainz (thanks, Utano!)
		Fixed automatic subtitles language detection overruling manual detection
		Put the database in the profile directory on non-Windows operating systems
	Renderers:
		Improved support for Panasonic TVs
		Improved support for Sony TVs
	Languages:
		Synchronized translations with crowdin
	External Components:
		Updated icu4j to 57.1
		Updated MediaInfo to 0.7.84

6.2.1 - 2016-03-28

	General:
		Added more tooltips
		Fixed DTS-HD being detected as DTS
		Fixed support for embedded ASS subtitles in FFmpeg
		Fixed minor bugs
	Renderers:
		Improved support for Panasonic ST60 TVs
		Improved support for Samsung J6200 TVs
	Languages:
		Synchronized translations with crowdin
	External Components:
		Updated chromecast-java-api-v2 to 0.9.1
		Updated FFmpeg
		Updated Google gson to 2.6.2
		Updated jai-imageio-core to 1.3.1
		Updated jmustache to 1.12
		Updated JNA to 4.2.2
		Updated logback to 1.1.6
		Updated slf4j to 1.7.19

6.2.0 - 2016-03-12

	General:
		Use image instead of text in thumbnail overlays
		Improved the web interface
		Added support for using Open Subtitles credentials
		Improved filename prettifying
		Fixed bump support on mobile devices
	Renderers:
		Improved Panasonic VT60 support
		Improved Samsung J55xx support
		Fixed duplicate subtitles on Samsung TVs
	Languages:
		Synchronized translations with crowdin
	External Components:
		Updated Apache Commons Collections to 3.2.2
		Updated l10n Maven plugin to 1.4
		Updated logback to 1.1.5
		Updated Maven Project Info Reports plugin to 2.8.1
		Updated MediaInfo to 0.7.83
		Updated slf4j to 1.7.16

6.1.0 - 2016-02-20

	General:
		Added a back link to the web interface
		Improved logging
		Squashed lots of bugs
		Stopped systems from using installed versions of JNA
		Thumbnails are unpadded by default
		Improved speed of parsing subtitles
		Improved filename prettifying speed and stability
		Filename prettifying uses more information from Open Subtitles
		Fixed FFmpeg not using custom fonts (thanks, Tiago!)
		Fixed seeking with FFmpeg when embedded picture-based subtitles
		Use FFmpeg by default to transcode embedded picture-based subtitles
		Stop MediaInfo from using the network
	Renderers:
		Added ThumbnailPadding option
		Improved Panasonic VT60 support
		Improved Panasonic CX700 support
		Improved Samsung PL51E490 support
	Languages:
		Synchronized translations with crowdin
	External Components:
		Updated FFmpeg
		Updated MediaInfo to 0.7.82

6.0.0 - 2016-01-30 - Changes since 5.5.0

	General:
		Added "Fully played action" setting to control what UMS does with media that has been fully played. The options are:
			Do nothing
			Add an overlay to the thumbnail (default)
			Hide the file
			Move the file to a different folder
			Move the file to the recycle/trash bin
		Added "Thumbnails" renderer config option, to specify whether the renderer can display thumbnails
		The Status tab updates when media is fast-forwarded or rewound
		Audio and image thumbnails are output at consistent dimensions
		Added SquareAudioThumbnails and SquareImageThumbnails renderer configuration options
		Improved support for thumbnail generation
		Improved detection of the position of media while playing
		Improved logging
		Improved headless support
		Fixed font size of subtitles
		Improved filename prettifying
		Fixed transcoding to LPCM
		Added and updated tooltips
		Stability improvements
		Fixed and improved automatic cover downloading
		Fixed OS X version
	Renderers:
		Improved Status tab display for Panasonic TVs
		Improved VLC for iOS support
		Improved Panasonic VT60 support
	Languages:
		Synchronized translations with crowdin
	External Components:
		Updated Google gson to 2.5
		Updated h2database to 1.4.191
		Updated MediaInfo to 0.7.81

6.0.0 - 2016-01-30 - Changes since 6.0.0-b2

	General:
		Improved headless support
		Fixed font size of subtitles
		Improved performance
		Stability improvements
		Improved filename prettifying
		Fixed transcoding to LPCM
		Added and updated tooltips
		Fixed and improved automatic cover downloading
		Fixed OS X version
	Renderers:
		Improved VLC for iOS support
		Improved Panasonic VT60 support
	Languages:
		Synchronized translations with crowdin
	External Components:
		Updated Google gson to 2.5
		Updated h2database to 1.4.191
		Updated MediaInfo to 0.7.81

5.5.0 and 6.0.0-b2 - 2016-01-06

	General:
		Language selection is offered on first startup
		Improved display on Retina screens
		Improved language selection interface
		Improved conversion of 3D subtitles
		Fixed positioning of subtitles in FFmpeg
		Fixed tooltip consistency
		Fixed detection of file permissions on Windows
		Fixed detection of headless state
		Fixed many minor bugs
	Renderers:
		Updated images for Android, PS3 and PS4
		Fixed AirPlayer support
		Fixed VLC for iOS support
	Languages:
		Added Afrikaans, Hungarian, Persian (Farsi), Serbian, Slovak, Ukrainian and Vietnamese
		Allow the translation of language names
		Synchronized translations with crowdin
	External Components:
		Updated Maven exec plugin to 1.4.0
		Rolled back JNA to 4.1.0, which fixes a playback error

6.0.0-b1 - 2015-12-29

	General:
		Added SquareAudioThumbnails and SquareImageThumbnails renderer configuration options
		Improved support for thumbnail generation
		Improved detection of the position of media while playing
		Improved logging
		All changes from 5.4.0

5.4.0 - 2015-12-29

	General:
		Added splash screen, disabled by default
		Improved support for subtitles in FFmpeg
		Improved headless support on Windows
		Improved support for unrecognized filetypes
		Improved speed and accuracy of the filename prettifying feature
		Fixed support for 3D subtitles
		Fixed the saving of window size
	Renderers:
		Added support for AnyCast
		Added support for Miracast M806
		Added support for Sony Bravia NX800 TVs
		Improved playback support for several renderers
	External Components:
		Updated Cling to 2.1.0
		Updated FFmpeg
		Updated MediaInfo to 0.7.80

6.0.0-a1 - 2015-11-23 - Changes since 5.3.1

	General:
		Added "Fully played action" setting to control what UMS does with media that has been fully played. The options are:
			Do nothing
			Add an overlay to the thumbnail (default)
			Hide the file
			Move the file to a different folder
			Move the file to the recycle/trash bin
		Added "Thumbnails" renderer config option, to specify whether the renderer can display thumbnails
		The Status tab updates when media is fast-forwarded or rewound
		Audio and image thumbnails are output at consistent dimensions
	Renderers:
		Improved Status tab display for Panasonic TVs
	Languages:
		Synchronized translations with Crowdin

5.3.1 - 2015-11-23

	General:
		Window state is saved when maximized
		Improved font-scaling on high-DPI displays
		Improved file permissions checks
		Improved filename prettifying
		Fixed Linux not finding FFmpeg (thanks, Oxalin!)
	Renderers:
		Added detection of the Edge browser
		Fixed support for subtitles on Samsung J series TVs
	Languages:
		Synchronized translations with Crowdin
	External Components:
		Updated icu4j version to 56.1
		Updated JGoodies Looks to 2.7.0
		Updated JNA to 4.2.1

5.3.0 - 2015-10-28

	General:
		The main window saves its size and position
		Fixed DTS-HD being detected as regular DTS
		Fixed the use of UMS profiles
		Made automatic updater more stable
		Improved detection of write permissions
		Improved plugin installation support
		Made profile a possible command line argument
		Improved speed when reading shared folders
		Fixed several bugs
	Renderers:
		Disabled folder thumbnails on Apple iOS apps
		Improved support for VLC for iOS
		Panasonic TVs use higher-quality thumbnails
	External Components:
		Updated FFmpeg for Windows to 7c8fcbb, which increases transcoding quality and speed
		Updated h2database to 1.4.190
		Updated Maven Assembly plugin to 2.6
		Updated Maven Eclipse plugin to 2.10
		Updated Maven Surefire plugin to 2.19
		Updated MediaInfo for Windows to 0.7.78, which improved file parsing speed
		Updated MPlayer/MEncoder for Windows to SB64, which increases transcoding quality and speed
		Updated Netty to 3.10.5

5.2.3 - 2015-09-28

	General:
		Improved logging and logging options
		Improved language translations
		Improved Windows 10 support
		Improved playback stability
		Changed default thumbnail seeking position from 2 seconds to 4 seconds
		Minor status tab updates
		Fixed the web interface Flash player
		Fixed many bugs
	Renderers:
		Improved detection of AirPlayer
		Improved folder population time on Panasonic TVs
		Improved support for Samsung TVs
		Improved support for Vizio TVs
	Languages:
		Improved accuracy of automatic subtitles language detection
		Updated many languages based on contributions from Crowdin
	External Components:
		Updated AssertJ to 2.2.0
		Updated h2database to 1.4.189
		Updated FFmpeg for Windows
		Updated Javassist to 3.20.0-GA
		Updated jmustache to 1.10
		Updated JNA to 4.2.0
		Updated maven-antrun-plugin to 1.7
		Updated Plexus-utils to 3.0.22
		Updated Seamless to 1.1.1

5.2.2 - 2015-08-13
	General:
		Fixed audio transcoding with embedded images (thanks, Nadahar!)
		Improved MIME type handling
		Improved logging
		Expanded filename prettifying
		Improved renderer selection interface (thanks, Nadahar!)
		Improved file support (thanks, Nadahar!)
		Speed improvements
	Renderers:
		Improved support for Xbox 360
	Languages:
		Updated all languages to remove unused translations (thanks, ler0y and Nadahar!)
		Updated Dutch translation (thanks, ler0y!)
		Updated English (thanks, ler0y!)
		Updated Polish translation (thanks, Karol Szastok!)
	External Components:
		Updated FFmpeg for Windows
		Updated MediaInfo to 0.7.75
		Updated Netty to 3.10.4

5.2.1 - 2015-07-11

	General:
		Improved efficiency of configuration file loading (thanks, Nadahar!)
		Improved support for quotation marks and apostrophes on some renderers (thanks, Nadahar!)
		Fixed broken 32-bit MediaInfo dependency
	Renderers:
		Fixed Xbox One thumbnails
	Languages:
		Updated Spanish translation (thanks, AlfredoRamos!)

5.2.0 - 2015-07-09

	General:
		Made tsMuxeR use FFmpeg instead of MEncoder
		Made tsMuxeR transcode audio to AAC if the renderer expects AAC
		Improved FFmpeg responsiveness during fast-forward and rewind
		Improved automatic rescaling
		Fixed detection of aspect ratios
		Merged the install/uninstall Windows Service buttons into one button (thanks, taconaut!)
		Add zoom/fit to web image viewer
		Fixed a bug with sending external subtitles
		Fixed MIME type finalization when parsing media
		Fixed transcoding to AAC via MEncoder
		Support late resolution of media length
		Improved the accuracy of video metadata
		Added ThumbnailWidth and ThumbnailHeight renderer settings
		Added support for file extensions: AC3, AMR and TTA (thanks, ler0y!)
		Fixed custom device configuration loading
		Added more logging
		Fixed folders not showing if they were previously empty, with "hide empty folders" enabled (thanks, jensaarai!)
		Cleaned up the titles in the transcode folder in some cases
		Various minor improvements/fixes
		Expanded code testing for improved stability
	Renderers:
		Added support for Sony PlayStation 4
		Improved thumbnail display on Panasonic TVs
		Improved thumbnail display on Microsoft Xbox One
	Languages:
		Updated English translation (thanks, Nadahar!)
		Updated Norwegian translation (thanks, Nadahar!)
	External Components:
		Rolled back FFmpeg on OS X to fix transcoding for some users
		Updated Netty to 4.0.29

5.1.4 - 2015-06-14

	General:
		Limits clickable areas of settings more precisely
		Uses a default renderer image when none exist
		Made H.264 transcoding faster
		Improved stability and speed with large amounts of images
		Expanded code testing coverage (thanks, Jensaarai!)
		Improved detection of languages
		Improved filename prettifying
		Code optimizations
	Renderers:
		Improved support for DTS audio on Panasonic VT60 TVs
	Languages:
		Updated French translation (thanks, Kirvx!)
	External Components:
		Updated FFmpeg to builds from 20150521, which:
			Improved support for many containers and codecs
			Fixed bugs
		Updated InterFrame to 2.8.2, which improved speed
		Updated Maven Assembly Plugin to 2.5.4
		Updated Maven Compiler Plugin to 3.3
		Updated Maven Git Commit ID Plugin to 2.1.15
		Updated Maven Javadoc Plugin to 2.10.3
		Updated Maven Surefire Plugin to 2.18.1
		Updated MediaInfo to 0.7.74, which improved detection of file information
		Updated Netty to 4.0.28, which improved network operations (thanks, mfulgo!)

5.1.3 - 2015-05-05

	General:
		Added and improved documentation in UMS.conf and DefaultRenderer.conf
		Added the URL for the web interface to the logs on the Logs tab
		Improved detection of the H.263 codec (thanks, leroy!)
		Improved stability when transcoding subtitles by default
		Simplified MEncoder commands in some situations
		Fixed bugs
	Renderers:
		Improves support for Samsung EH5300 TVs (thanks, panzer!)
		Fixed initial folders bug on Xbox 360/One
		Improved detection of Xbox One
		Improved detection of several Samsung TVs
	Languages:
		Updated Dutch translation (thanks, leroy!)
		Updated Spanish translation (thanks, AlfredoRamos!)

5.1.2 - 2015-04-15

	General:
		Added "upnp_enable" user-level option
		Added "log_level" user-level option
		Added "UpnpAllow" renderer-level option
		Added "Create TRACE logs" button
		Added the ability to restart the program (not just the server)
		Fixed videos being muxed instead of streamed
		Various minor fixes/improvements
	Renderers:
		Added DSD/DFF streaming support to Cambridge Audio Blu-ray Disc players
		Added more tags to DefaultRenderer.conf
		Improved renderer detection/handling
		Improved Android device detection
		Improved detection of Panasonic AS600 Series TVs
		Improved PS3 muxing via tsMuxeR
		Improved support for Samsung D6400 TVs
		Improved support for Samsung EH5300 TVs
		Improved support for transcoding to Technisat S1+
		Fixed support for MP3 files on some Samsung TVs and Blu-ray Disc players
	External Components:
		Updated h2database to 1.4.187
		Updated JDom to 2.0.6
		Updated Logback to 1.1.3
		Updated Maven AntRun Plugin to 1.8
		Updated Maven Findbugs Plugin to 3.0.1
		Updated Maven Git Commit ID Plugin to 2.1.13
		Updated Maven Javadoc Plugin to 2.10.2
		Updated Maven PMD Plugin to 3.4
		Updated MediaInfo to 0.7.73, which:
			Added and improved support for many formats
			Fixed bugs
		Updated slf4j to 1.7.12

5.1.1 - 2015-04-03

	General:
		Added support for links in tooltips (thanks, taconaut!)
		Added support for customizing background and foreground color in tooltips (thanks, taconaut!)
		Added PrependTrackNumbers renderer option to ensure that renderers order audio by track number (thanks, javand!)
		Made the RescaleByRenderer setting more consistent
		Fixed MP4, M4A and 3GP file compatibility on some renderers
		Fixed bug with the renderer selection window
		Fixed audio and image compatibility on some renderers
		Fixed transcoding with subtitles on 64-bit systems
	Renderers:
		Made Samsung televisions and Blu-ray Disc players order audio by track number

5.1.0 - 2015-03-21

	General:
		Added 64-bit versions of FFmpeg for a ~10% increase in transcoding speed
		Removed the "Save" button since changes to settings are now saved automatically
		Improved detection of playback states
		Improved connection awareness
		Improved True Motion frame interpolation speed by up to 20%
		Improved folder population speed
		Improved support for 3GPP files
		Improved descriptions of settings
		Slightly altered the memory usage bar
		Fixed the renderer SeekByTime setting
		Fixed renderer detection and recognition in some cases
		Fixed display names for videos that have the Track (song title) value set
		Fixed incorrect ContentFeatures headers being sent to renderers (thanks, master-nevi!)
		Fixed the web logviewer
		Fixed bugs with 3D subtitles
		Fixed the setting for using embedded subtitles styles
	Renderers:
		Fixed filename bug on Sony Bravia TVs
		Improved support for LG LED-backlit LCD 2014 TVs
		Improved support for Samsung H6203 TVs
	Languages:
		Made more strings translatable
		Updated Czech translation
		Updated Dutch translation (thanks, ler0y!)
		Updated French translation (thanks, Kirvx!)
		Updated Italian translation (thanks, bartsimp!)
	External Components:
		Updated Chromecast Java API to 0.0.6
		Updated Commons Codec to 1.10
		Updated FEST Util to 1.2.5
		Updated FFmpeg for Windows and OS X, which:
			Improved support for many containers and codecs
			Fixed bugs
		Updated Gson to 2.3.1
		Updated h2database to 1.4.186, which:
			Fixed memory issues
			Fixed caching issues
		Updated InterFrame to 2.8.0, which:
			Increased processing speed by up to 20%
			Reduced memory use
			Reduced dependencies
		Updated JDom to 2.0.2
		Updated JUnit to 4.12
		Updated Plexus Utils to 3.0.21
		Updated slf4j to 1.7.10

5.0.1 - 2015-02-16

	General:
		Fixed text in the Windows automatic updater
		Fixed MediaInfo not parsing some rare data
		Fixed detection of font attachments
		Fixed support for subtitled files with apostrophes in the name
		Fixed errors when packing debug files
		Fixed support for resuming playback on some devices
		Improved support for MOV, 3GP and 3G2 files
		Reduced CPU load when the Status tab is visible
		Improved support for 1920x1088 videos
		Fixed logging error
		Fixed the web interface when browsing via Safari
		Improved stability when disabling renderers
	Renderers:
		Added support for Kodi Media Center
		Added support for more Panasonic Blu-ray players
		Added support for Samsung HT-F4 series home entertainment systems
		Improved detection of some LG TVs
		Improved detection of some Panasonic Blu-ray players and TVs
		Improved detection of some Samsung devices
		Improved support for Samsung ES6100 TVs
		Improved support for Samsung ES6575 TVs
		Improved support for Sony Xperia Z3 smart phones
		Updated the image for Xbox 360
		Fixed 24-bit FLAC playback on PS3 via the Videos folder
	Languages:
		Updated Czech translation
		Updated French translation (thanks, Kirvx!)
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated MediaInfo for OS X to 0.7.71, which:
			Improved folder population time
			Added and improved support for many formats
			Fixed bugs

5.0.0 - 2015-01-25 - Changes since 4.4.0

	General:
		Added support for UPnP connections and playback
		Added the option to use info from IMDB with filename prettifying
		Added HTML5 video support to the web interface
		Create custom per-device configuration files to override any general renderer or UMS setting
		Major redesign of the status tab to show per-renderer information
		Minor tweaks to the GUI
		Improved player control
		Includes the possibility to allow UMS to control renders automatically
		Web player can also be controlled
		Automatic reloading of external files
		Documentation updates
		New xmb playlist folders with optional automatic starting, looping, and saving, editable from web or xmb
		A dynamic xmb playlist for on-the-fly playlist creation from web or xmb
		Better bump/gui player playlists with optional automatic looping
		Push playback support for chromecast and web browsers
		Changed the interface for enabling/disabling renderer configurations
		Changed the default setting for wrap_dts_into_pcm to false
		Made sure files are always directly streamable via the Transcoding folder
		Added the UMS_MAX_MEMORY variable to UMS.sh
		Fixed audio downsampling
		Fixed a bug with parsing formats from MediaInfo
		Removed the database compacting method that was never recommended
		Fixed a startup error
		Minor bugfixes and code optimizations
	Renderers:
		Added support for Panasonic DMP-BDT360 devices
		Added support for Samsung H6500 Blu-ray Disc players
		Added support for Telefunken TVs
		Improved support for Chromecast (cast from UMS webui/gui)
		Improved support for Panasonic Viera AS650 series TVs
		Improved support for Samsung C6600 series TVs
		Improved support for Sony Blu-ray Disc players
		Improved support for Sony Bravia W series TVs
		Improved file compatibility on non-PS3 renderers
		Fixed detection of some Samsung renderers
	Languages:
		Updated Czech translation
	External Components:
		Updated h2database to 1.4.185
		Updated Maven Assembly Plugin to 2.5.2
		Updated Maven Compiler Plugin to 3.2
		Updated Maven Git Commit ID Plugin to 2.1.11
		Updated Maven Source Plugin to 2.4
		Updated Maven Surefire plugins to 2.18
		Updated MediaInfo for Windows to 0.7.71, which:
			Improves folder population time
			Improves detection of many formats
			Fixes bugs
		Updated MPlayer/MEncoder for Windows to SB63, which:
			Fixes support for DVD audio
			Improves support for many containers and codecs
			Fixes bugs


5.0.0 - 2015-01-25 - Changes since 5.0.0-b1

	General:
		Changed the interface for enabling/disabling renderer configurations
		Changed the default setting for wrap_dts_into_pcm to false
		Made sure files are always directly streamable via the Transcoding folder
		Added the UMS_MAX_MEMORY variable to UMS.sh
		Using info from IMDB with filename prettifying works for anime
		Minor improvements to the web interface
		Fixed audio downsampling
		Fixed a bug with parsing formats from MediaInfo
		Fixed a startup error
		Minor bugfixes and code optimizations
		Removed the database compacting method that was never recommended
		All changes from 4.3.1 and 4.4.0
	Renderers:
		Added support for Panasonic DMP-BDT360 devices
		Added support for Samsung H6500 Blu-ray Disc players
		Added support for Telefunken TVs
		Improved support for Panasonic Viera AS650 series TVs
		Improved support for Samsung C6600 series TVs
		Improved support for Sony Blu-ray Disc players
		Improved support for Sony Bravia W series TVs
		Improved file compatibility on non-PS3 renderers
		Fixed detection of some Samsung renderers
	Languages:
		Updated Czech translation
	External Components:
		Updated Cling to 2.0.1
		Updated h2database to 1.4.185
		Updated Maven Assembly Plugin to 2.5.2
		Updated Maven Compiler Plugin to 3.2
		Updated Maven Git Commit ID Plugin to 2.1.11
		Updated Maven Source Plugin to 2.4
		Updated Maven Surefire plugins to 2.18
		Updated MediaInfo for Windows to 0.7.71, which:
			Improves folder population time
			Improves detection of many formats
			Fixes bugs
		Updated MPlayer/MEncoder for Windows to SB63, which:
			Improves support for many containers and codecs
			Fixes bugs
		Updated Seamless to 1.1.0

4.4.0 - 2015-01-11

	General:
		Improved compatibility of H.264 transcoded videos
		Fixed error on Linux when VLC is not installed
		Fixed recognition of BMP, Theora and Vorbis (thanks, ler0y!)
		Added support for several more formats and codecs in renderer configs (thanks, ler0y!)
		Added "SendFolderThumbnails" renderer option
		Fixed some cases of unnecessary video transcoding
		Fixed AviSynth output compatibility on some renderers
		Improved speed of True Motion processing
		Updated setting descriptions
		Cleaned up logging
		Fixed MP3 transcoding support
		Improved library creation speed and prevented unnecessary transcoding for non-video files
	Renderers:
		Added support for Samsung ES8005 TVs (thanks, wazer!)
		Added support for Samsung BD-C6800 Blu-ray Disc Players
		Added support for Sony Xperia Z3
		Added support for Yamaha R-N500
		Improved support for Hama IR320
		Improved support for Panasonic AS600E TVs (thanks, Etmoc!)
		Improved support for Panasonic VT60 TVs
		Improved support for Samsung H6400 series TVs
		Improved support for Sony Blu-ray Disc players from 2013
		Improved support for Sony Bravia NX70x series TVs
		Improved support for Sony Bravia W series TVs
		Improved support for Xbox 360
		Fixed audio transcoding on Sony Bravia EX series TVs
		Fixed timeouts on Philips TVs
		Fixed support for images on Panasonic TVs
		Updated DefaultRenderer.conf
	Languages:
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated FFmpeg for Windows and OS X, which:
			Improves support for many containers and codecs
			Fixes bugs
		Updated MPlayer/MEncoder for Windows to SB62, which:
			Fixes support for Opus
			Fixes support for DVDs
			Fixes color and italic support for MicroDVD subtitles
			Improves MPEG-2 output
			Fixes x264 hardware acceleration
			Improves support for many containers and codecs
			Fixes VBR and VFR support in H.264 output
			Fixes bugs
		Updated Netty to 3.9.6, which fixed bugs

4.3.1 - 2014-12-12

	General:
		Windows installer removes deprecated renderer files
		Fixed a startup crash
	Renderers:
		Added support for Hisense K680 TVs
		Added support for Samsung F5505 TVs
		Improved support for LG LS5700 TVs (thanks, AngelShine!)
		Improved support for Panasonic S60 Series TVs
		Improved support for Samsung WiseLink devices
		Improved support for Sony Bravia HX75 Series TVs

5.0.0-b1 - 2014-11-?? - Changes since 5.0.0-a1
	General:
		Major redesign of the status tab to show per-renderer information
		Improved player control
		Includes the possibility to allow UMS to control renders automatically
		Web player can also be controlled
		Automatic reloading of external files
		Documentation updates
		New xmb playlist folders with optional automatic starting, looping, and saving, editable from web or xmb
		A Dynamic xmb playlist for on-the-fly playlist creation from web or xmb
		Better bump/gui player playlists with optional automatic looping
		Push playback support for chromecast and web browsers
		Improved Chromecast support (cast from UMS webui/gui)
		All changes from 4.2.1, 4.2.2 and 4.3.0

4.3.0 - 2014-12-06

	General:
		Added the ability to transcode to H.265
		Improved filename prettifying
		Improved support for many formats and codecs
		Fixed VLC engine
		Formatted the default renderer file
	Renderers:
		Added support for LG UB820V TVs
		Added support for Logitech Squeezebox
		Fixed video aspect ratios on Philips and Sony TVs
		Improved support for Hama IR320
		Improved support for LG LM660 TVs
		Improved support for Netgem N7700
		Improved support for Roku 3
		Improved support for Samsung EH6070 TVs
		Improved support for Samsung H4500 TVs
		Improved support for Samsung HU7000 TVs
		Improved support for Samsung HU9000 TVs
		Improved support for Xbox 360
	Languages:
		Updated Dutch translation (thanks, leroy!)

4.2.2 - 2014-11-17

	General:
		Improved compatibility of H.264 transcoding when using MEncoder
		Customized buffer color
		Fixed Live Subtitles
	Renderers:
		Added support for Hama IR320 (thanks, Enrice!)
		Added support for Roku 3 (incomplete) (thanks, weyrava and drocket!)
		Added support for Panasonic ET60 Series TVs (thanks, Enrice!)
		Added support for Samsung F5100 Blu-ray Disc players (thanks, maracucho!)
		Added support for Samsung Galaxy S5 (thanks, FlyMcDoogal!)
		Added support for Sony PlayStation Vita (incomplete) (thanks, Verequies, Balmung and xubz!)
		Fixed Xbox One detection (thanks, Whogie!)
	Languages:
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated JNA to 4.1.0, which fixes bugs
		Updated Maven Exec Plugin to 1.3.2, which fixes bugs
		Updated Maven Findbugs Plugin to 3.0.0, which fixes bugs
		Updated Maven Javadoc Plugin to 2.10.1, which fixes bugs
		Updated Maven Jdepend Plugin to 2.0, which fixes bugs
		Updated Maven Site Plugin to 3.4, which fixes bugs
		Updated Netty to 3.9.5, which fixes bugs

4.2.1 - 2014-11-01

	General:
		Increased speed of FFmpeg transcoding to H.264
		Updated UMS.conf
		Improved filename prettifying
		Re-added "Force default renderer" option to the GUI
		Minor GUI fixes and improvements
		Fontconfig caches are not generated if subtitles are disabled
		Renamed most renderer config files
		Fixed special characters in folder names not displaying correctly
	Renderers:
		Added support for LG WebOS TVs
		Added support for Panasonic SC-BTT Blu-ray Disc Home Theater Sound Systems
		Added support for Samsung ES8000 TVs
		Added support for Samsung F5900 Blu-ray Disc players
		Added support for Technisat S1+
		Improved detection of Windows Media Player
		Improved support for H.264 videos on some renderers
		Improved support for Cambridge Audio Azur BD players
		Improved support for Samsung WiseLink renderers
		Improved support for subtitles on Sony Bravia EX TVs (thanks, master-nevi!)
		Improved support for Panasonic TVs
		Improved support for Xbox One
		Fixed seeking on Samsung E+ Series TVs
	Languages:
		Updated French translation (thanks, Kirvx!)
	External Components:
		Updated MPlayer/MEncoder for Windows to SB60, which:
			Improves H.264 transcoding
			Improves H.265 support
			Improves support for many containers and codecs
			Fixes bugs

5.0.0-a1 - 2014-10-23

	Changes unique to 5.0.0-a1:
		General:
			Added support for UPnP connections and playback
			Added the option to use info from IMDB with filename prettifying
			Added HTML5 video support to the web interface
			Create custom per-device configuration files to override any general renderer or UMS setting
			Minor tweaks to the GUI

	Changes from the 4.x release branch:
		General:
			Increased speed of FFmpeg transcoding to H.264
			Updated UMS.conf
			Improved filename prettifying
			Re-added "Force default renderer" option to the GUI
			Minor GUI fixes and improvements
			Fontconfig caches are not generated if subtitles are disabled
		Renderers:
			Added support for Panasonic SC-BTT Blu-ray Disc Home Theater Sound Systems
			Improved support for Panasonic TVs
			Improved support for Xbox One
		Languages:
			Updated French translation (thanks, Kirvx!)

4.2.0 - 2014-10-17

	General:
		Added support for automatic 2D to 3D subtitles conversion
		Added renderer support for converting 3D video to a different 3D format
		Added a new template renderer file "DefaultRenderer.conf" which contains all possible renderer config options (like PS3.conf did before)
		Made cache recreation happen only when it has changed, instead of with every new release
		FFmpeg defers to MEncoder for subtitle transcoding if there are embedded fonts, since FFmpeg can't use them
		Improved video quality when transcoding via FFmpeg over wired networks
		Improved language detection
		Transcode instead of streaming videos when their bitrate is too high for the renderer
		Updated tooltips
		Fixed the cache not storing all data (thanks, taconaut!)
		Fixed full-SBS 3D support via FFmpeg
		Fixed not transcoding subtitles for renderers that can stream the file format but not with subtitles
	Renderers:
		Added support for Samsung HT-E3 Series Blu-ray Home Entertainment Systems
		Improved support for Panasonic TVs
		Improved support for Philips TVs (thanks, ler0y!)
		Improved support for Xbox One
		Improved some renderer images
		Formatted all renderer configs
		Removed unnecessary (same as default) values from all renderer configs
	Languages:
		Updated French translation (thanks, Kirvx!)
	External Components:
		Updated FFmpeg for Windows and OS X to 20141014 builds, which:
			Fixes a bug with subtitle parsing
			Improves support for many containers and codecs
			Fixes bugs
		Updated InterFrame to 2.6.0, which:
			Improves quality
			Improves GPU support
			Fixes bugs
		Updated Java Runtime Environment automatic downloader for Windows to 8u25, which:
			Improves security

4.1.3 - 2014-10-03

	General:
		Improved default settings for smoother playback on wired and wireless networks
		Made FFmpeg more reliable when transcoding embedded subtitles
		Enabled file cache by default
		Updated logo (subtle)
		Improved cache handling
		Disabled FFmpeg deferring to MEncoder for subtitles by default
		Fixed thumbnails on some Samsung TVs
		Fixed general bugs
	Renderers:
		Fixed unnecessary high CPU usage on LG TVs (thanks, amalic!)
		Fixed support for Sony Home Theatre Systems
		Fixed support for Xbox One
		Improved support for Samsung UE ES6575 TVs
	Languages:
		Updated Czech translation
		Updated French translation (thanks, Kirvx!)

4.1.2 - 2014-09-24

	General:
		Folder population speed improvements with filename prettifying enabled
		Web interface client-side speed improvements
		Web interface design tweaks
		Expanded filename prettifying
		Split the renderer option SupportedSubtitlesFormats into SupportedExternalSubtitlesFormats and SupportedInternalSubtitlesFormats
		Optimized video bitrate over wireless connections
		Made more strings translatable
		Fixed FFmpeg not working on OS X
		Fixed FFmpeg to MEncoder deferral via the Transcode folder
		Fixed subtitles being transcoded when they didn't need to be
		Fixed web thumbnails sometimes
		Fixed the Windows installer downloading the 32-bit version of Java on 64-bit systems
		Fixed the Windows installer offering to automatically close UMS
	Renderers:
		Improved support for Panasonic TX-L32V10E TVs
		Improved support for Samsung renderers
	Languages:
		Updated Czech translation
		Updated French translation (thanks, Kirvx!)
	External Components:
		Updated FFmpeg for OS X to g7cf1f0f, which:
			Improves support for many containers and codecs
			Fixes bugs
		Updated jQuery to 1.11.1, which:
			Fixes bugs
		Updated NSIS LockedList to 3.0.0.3, which:
			Adds support for detecting 64-bit processes
			Fixes bugs

4.1.1 - 2014-09-06

	General:
		Made videos start faster sometimes when using FFmpeg
		Improved accuracy when parsing rare files
		Improved folder population speed
		Fixed x264 transcoding when using recent versions of MEncoder
		Fixed Windows Java 6 versions trying to update to Java 7
	Renderers:
		Fixed external subtitle streaming support on Samsung TVs
	Languages:
		Updated French translation (thanks, Kirvx!)
		Updated Spanish translation
	External Components:
		Updated MPlayer/MEncoder for Windows to SB59, which:
			Fixes decoding of PGS subtitles
			Improves support for many containers and codecs
			Improves 3D compatibility on some devices
			Fixes bugs
		Updated Netty to 3.9.4, which:
			Improves security
			Fixes bugs
			Improves memory use

4.1.0 - 2014-09-01

	General:
		Added previous and next buttons to web interface
		Added the ability to prioritize renderer loading order
		Windows uninstaller no longer deletes custom renderer configs
		Windows uninstaller no longer leaves behind unused files
		Windows automatic updater downloads the correct build for the user's Java version
		FFmpeg defers to MEncoder for transcoding subtitles by default
		Fixed subtitles stretching bug
		Fixed startup crash on non-Windows operating systems
		Fixed subtitles not being transcoded when the renderer supported streaming the file
		Fixed automatic wireless quality optimizations not being applied
		Improved logging and log packing
		Speed improvements
	Renderers:
		Added support for Xbox One via DLNA
		Improved support for Panasonic VT60 TVs
	Languages:
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated Java Runtime Environment automatic downloader for Windows to 8u20, which:
			Improves security
		Updated FFmpeg for Windows and OS X to builds from 2014-08-28, which:
			Improves support for many containers and codecs
			Fixes bugs

4.0.3 - 2014-08-12

	General:
		Fixed MP4 support on some renderers
		Fixed transcoded video resolutions with odd numbers on some renderers
		Fixed error when retrieving audio channels
		Updated descriptions in UMS.conf
	Renderers:
		Fixed audio support on WDTV Live (thanks, DualC!)
		Fixed external subtitle support on Samsung devices
		Improved support for Panasonic VT60 TVs
	Languages:
		Fixed Spanish translation
		Updated most translations in minor ways
		Updated Dutch translation (thanks, leroy!)
	External Components:
		Updated MediaInfo for Windows to 0.7.69, which:
			Improves folder population times
			Improves stability
			Improves detection of HEVC streams
			Fixes bugs

4.0.2 - 2014-08-06

	General:
		The Java 8 build on Windows offers to update Java 7
		Added all default renderer values to PS3.conf to make it easier to support new renderers
		Added documentation and formatting to PS3.conf
		Fixed automatic Java download/installation on Windows for users without it
		Fixed the Live Subtitles feature
		Fixed external subtitle support
	Renderers:
		Improved support for DirecTV HR
		Improved support for Panasonic TVs
		Improved support for Samsung devices
	External Components:
		Updated Java Runtime Environment automatic downloader for Windows to 8u11, which:
			Improves security
		Updated Maven Compiler Plugin to 3.1

4.0.1 - 2014-08-01

	General:
		Added option InternalSubtitlesSupported to renderer configs for greater control over file compatibility
		Added option "Force external subtitles"
		Added the option "Use embedded style" to FFmpeg instead of just MEncoder
		Fixed a bug with the adaptive bitrate setting GUI
		Fixed bugs with subtitles not being loaded
		Fixed displaying the Windows-specific "prevent operating system from sleeping" option on other operating systems
		Fixed FFmpeg sometimes sending too many audio channels
		Fixed FFmpeg using a bitrate too high for audio transcoding
	Languages:
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated FFmpeg to builds from 2014-07-16, which:
			Improves support for many containers and codecs
			Fixes bugs

4.0.0 - 2014-07-25 - Changes since 3.6.4

	General:
		Added a web interface, available at localhost:9001
		Added option to automatically adjust the maximum bandwidth by measuring the speed of the connection to the devices
		Added a new transcoding option to allow H.264 video with AAC audio
		Added "Random" file sorting option
		Added tooltips to more options in the GUI
		Added option to use PsPing on Windows to make network speed estimates more accurate (ping_path)
		Added renderer option LimitFolders to specify whether the renderer has a folder limit
		Added renderer option SendDateMetadata to specify whether to send last modified date metadata to the renderer
		Added searching to each folder
		Added web_port and web_enable settings to UMS.conf
		Added support for 4k videos by automatically scaling them to a resolution that the renderer supports
		Made FFmpeg the default transcoding engine
		Made the buffer more animated
		Changed the names of transcoding options in renderer config files for clarity
		Output surround audio (AC-3) instead of stereo (MP2) when using VLC (needs testing)
		Enabled subtitles in VLC (thanks, tdcosta100!)
		Improved the TextWrap function, which makes filenames fit better on certain renderers
		Improved detection of which videos are automatically muxable
		Made more strings translatable
		Fixed performing unnecessary network speed checks
		Fixed a bug with the Recently Played folder
		Fixed padding in FFmpeg for DVD video resolution
		Fixed documentation images on Linux
		Fixed external subtitles sometimes not loading
		Fixed files with resolutions that are too high for the renderer streaming if they are otherwise supported
		Fixed the VLC Web Video legacy engine only outputting 25fps
		Fixed UMS occasionally telling renderers to expect a different video format than they get
		General speed improvements
		Updated several descriptions and formatted UMS.conf (user config) and PS3.conf (reference renderer config)
	Renderers:
		Added support for Google Chromecast
		Added support for Sony Bravia XBR TVs
		Improved aspect ratios on Sony Bravia EX TVs
		Improved support for Apple mobile devices (iPad, iPhone, iPod)
		Improved support for AirPlayer
		Improved support for Android
		Improved support for BlackBerry
		Improved support for Cambridge Audio Blu-ray players
		Improved support for D-Link DSM-510
		Improved support for Freebox HD
		Improved support for Freecom Music Pal
		Improved support for LG Smart TV Upgrader
		Improved support for OPPO Blu-ray players
		Improved support for Panasonic TX-L32V10E TVs
		Improved support for Popcorn Hour
		Improved support for Pioneer Kuro
		Improved support for Realtek media players
		Improved support for Samsung TVs, Blu-ray players and mobile devices
		Improved support for Showtime
		Improved support for Sony Bravia TVs, media players, Blu-ray players and Xperia devices
		Improved support for Streamium
		Improved support for Telstra T-Box
		Improved support for VideoWeb TV
		Improved support for Vizio TVs
		Improved support for WDTV Live
		Improved support for XBMC
		Improved support for Xbox 360
	Languages:
		Updated Dutch translation (thanks, leroy!)

4.0.0 - 2014-07-25 - Changes since 4.0.0-b1

	General:
		Made the buffer more animated
		Added web_port and web_enable settings to UMS.conf
		Added support for 4k videos by automatically scaling them to a resolution that the renderer supports
		Added renderer option SendDateMetadata to specify whether to send last modified date metadata to the renderer
		Improved detection of which videos are automatically muxable
		Fixed and improved web interface search
		Fixed web interface content-type
		Fixed images on web interface on Linux and OS X
		Fixed documentation images on Linux
		Fixed occasional error on Linux when packing debug files
		Fixed external subtitles sometimes not loading
		Fixed files with resolutions that are too high for the renderer streaming if they are otherwise supported
		Fixed the VLC Web Video legacy engine only outputting 25fps
		Fixed UMS occasionally telling renderers to expect a different video format than they get
		General speed improvements
		Updated several descriptions and formatted UMS.conf
	Renderers:
		Added support for Sony Bravia XBR TVs
		Improved support for Apple mobile devices (iPad, iPhone, iPod)
		Improved support for AirPlayer
		Improved support for Android
		Improved support for BlackBerry
		Improved support for Cambridge Audio Blu-ray players
		Improved support for Chromecast
		Improved support for D-Link DSM-510
		Improved support for Freebox HD
		Improved support for Freecom Music Pal
		Improved support for LG Smart TV Upgrader
		Improved support for OPPO Blu-ray players
		Improved support for Popcorn Hour
		Improved support for Pioneer Kuro
		Improved support for Realtek media players
		Improved support for Samsung TVs, Blu-ray players and mobile devices
		Improved support for Showtime
		Improved support for Sony Bravia TVs, media players, Blu-ray players and Xperia devices
		Improved support for Streamium
		Improved support for Telstra T-Box
		Improved support for VideoWeb TV
		Improved support for Vizio TVs
		Improved support for WDTV Live
		Improved support for XBMC
		Improved support for Xbox 360
		Recognize Xbox One and PlayStation 4 when they connect to the web interface
	Languages:
		Updated Dutch translation (thanks, leroy!)

4.0.0-b1 - 2014-07-11 - Changes since 4.0.0-a1

	General:
		Added option to automatically adjust the maximum bandwidth by measuring the speed of the connection to the devices
		Added searching to the web interface
		Added and improved documentation for more renderer options to PS3.conf (CustomFFmpegOptions, OverrideFFmpegVideoFilter and KeepAspectRatio)
		Added "Random" file sorting option
		Added tooltips to more options in the GUI
		Added option to use PsPing on Windows to make network speed estimates more accurate (ping_path)
		Added renderer option LimitFolders to specify whether the renderer has a folder limit or not
		Added searching to each folder
		Improved web interface display, especially on mobile devices
		Improved changing settings via web interface
		Removed the folder limit from the web interface
		Made more strings translatable
		Fixed a bug with filename prettifying
		Made the renderer setting KeepAspectRatio more reliable
		Renamed the renderer option OverrideVideoFilter to OverrideFFmpegVideoFilter
		Fixed incorrect aspect ratios being cached
		Fixed bugs with FFmpeg subtitles
		Fixed a bug with adding files
		Fixed ignored renderers
		Fixed performing unnecessary speed checks
		Fixed a bug with the Recently Played folder
	Renderers:
		Improved support for DirecTV HR
		Improved support for Panasonic TVs
		Improved support for Samsung TVs, Blu-ray players and mobile devices
		Improved aspect ratios on Sony Bravia EX TVs
	External Components:
		Updated Apache commons-lang to 3.3.2, which:
			Fixes bugs
		Updated Logback to 1.1.2, which:
			Fixes bugs
		Updated Maven FindBugs Plugin to 2.5.4
		Updated Maven Git Commit ID Plugin to 2.1.9
		Updated MPlayer/MEncoder for Windows to SB58, which:
			Improves H.265 support
			Improves buffer allocation
			Makes seeking more accurate
			Improves support for many containers and codecs
			Improves speed
			Fixes bugs
		Updated Netty to 3.9.1, which:
			Fixes bugs
		Updated slf4j to 1.7.7

3.6.4 - 2014-06-27

	General:
		Fixed a bug with filename prettifying
		Fixed a bug with FFmpeg subtitles
		Fixed a bug with adding files
		Fixed ignored renderers
	Renderers:
		Improved support for Samsung devices
	External Components:
		Updated MPlayer/MEncoder for Windows to SB58, which:
			Improves H.265 support
			Improves buffer allocation
			Makes seeking more accurate
			Improves support for many containers and codecs
			Improves speed
			Fixes bugs

3.6.3 - 2014-06-13 - Changes since 3.6.2

	General:
		Added and improved documentation for more renderer options to PS3.conf (CustomFFmpegOptions, OverrideFFmpegVideoFilter and KeepAspectRatio)
		Added support for configuring whether UMS can run just one or multiple instances
		Made the renderer setting KeepAspectRatio more reliable
		Renamed the renderer option OverrideVideoFilter to OverrideFFmpegVideoFilter
		Fixed incorrect aspect ratios being cached
		Fixed thumbnail seek position
		Fixed bugs with FFmpeg subtitle styles
	Renderers:
		Added support for nPlayer, skifta and TwonkyBeam on portable Apple devices (thanks, MattDetroit!)
		Added support for LG LM620 TVs (thanks, michal-sapsa!)
		Added support for Sony Bravia W7 series TVs (thanks, shtirlic!)
		Improved support for DirecTV HR
		Improved support for OPPO devices
		Improved support for Panasonic TVs
		Improved support for Samsung mobile devices
	Languages:
		Updated Czech translation
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated Apache commons-lang to 3.3.2, which:
			Fixes bugs
		Updated Logback to 1.1.2, which:
			Fixes bugs
		Updated Maven FindBugs Plugin to 2.5.4
		Updated Maven Git Commit ID Plugin to 2.1.9
		Updated MPlayer/MEncoder for Windows to SB55, which:
			Fixes DTS-ES to AC-3 transcoding
		Updated Netty to 3.9.1, which:
			Fixes bugs
		Updated slf4j to 1.7.7

4.0.0-a1 - 2014-06-02 - Changes since 3.6.2

	General:
		Added a web interface, available at localhost:9001
		Added a new transcoding option to allow H.264 video with AAC audio
		Added documentation for more renderer options to PS3.conf (CustomFFmpegOptions and OverrideVideoFilter)
		Added support for configuring whether UMS can run just one or multiple instances
		Changed the names of transcoding options in renderer config files for clarity
		Output surround audio (AC-3) instead of stereo (MP2) when using VLC (needs testing)
		Enabled subtitles in VLC (thanks, tdcosta100!)
		Made FFmpeg the default transcoding engine
		Improved the TextWrap function, which makes filenames fit better on certain renderers
		Fixed padding in FFmpeg for DVD video resolution
		Fixed thumbnail seek position
	Renderers:
		Added support for Google Chromecast
		Added support for nPlayer, skifta and TwonkyBeam on portable Apple devices (thanks, MattDetroit!)
		Added support for LG LM620 TVs (thanks, michal-sapsa!)
		Added support for Sony Bravia W7 series TVs (thanks, shtirlic!)
		Improved support for OPPO devices
		Improved support for Panasonic TX-L32V10E TVs
	Languages:
		Updated Czech translation
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated Apache commons-lang to 3.3.2, which:
			Fixes bugs
		Updated Logback to 1.1.2, which:
			Fixes bugs
		Updated Maven Git Commit ID Plugin to 2.1.9
		Updated Netty to 3.9.1, which:
			Fixes bugs
		Updated slf4j to 1.7.7

3.6.2 - 2014-05-26

	General:
		Tweaked the default Wi-Fi settings for smoother playback on slower networks
		Fixed automatic updating on Windows
		Fixed a memory leak
		Fixed several bugs on OS X
		Optimized code
		Improved logging
	Renderers:
		Improved support for Apple mobile devices (iPad, iPhone, iPod)
		Improved support for DirecTV HR
		Improved support for LG LA644V Smart TV
		Improved support for Nokia N900
		Improved support for Pioneer Kuro
		Improved support for Samsung mobile devices
		Improved support for Sony Bravia 4500
		Improved support for Sony Bravia EX620
		Improved support for Telstra T-Box
	Languages:
		Updated Spanish translation (thanks, AlfredoRamos!)

3.6.1 - 2014-05-15

	General:
		Made resuming more intuitive
		Fixed the aspect ratio of thumbnails by default (thanks, tdcosta100!)
		Fixed the buffer going nuts after automatic subtitle conversion (thanks, tdcosta100!)
		Fixed support for URLs in playlists
		Fixed error with thumbnails of resume files (thanks, tdcosta100!)
		Fixed the user interface when hiding advanced options
	Languages:
		Made more strings translatable
		Updated Czech translation
		Updated Russian translation (thanks, Tianuchka!)
	External Components:
		Updated FFmpeg to builds from 2014-05-05, which:
			Improves support for many containers and codecs
			Fixes bugs
		Updated h2database to 1.3.176, which:
			Improves stability
		Updated MPlayer/MEncoder for Windows to SB57, which:
			Adds AAC encoding support
			Improves H.265 support
			Improves support for many containers and codecs
			Improves speed
			Fixes bugs

3.6.0 - 2014-04-28

	General:
		Use the Entertainment application category on OS X instead of Other
		MPlayer thumbnail generation is disabled in the GUI if "Generate thumbnails" is unticked
		Made Matroska container detection more reliable
		Message dialogs display in the center of the program instead of the screen
		The FFmpegAudio engine supports web audio
		Valid MIME types are always sent to the renderer
		Thumbnails of resume files are taken from the correct time (thanks, tdcosta100!)
		The "Hide empty folders" option works for New Media folders (thanks, jpeyper!)
		Improved support for transcoding to H.264 (thanks, tdcosta100!)
		Improved detection of H.264 (thanks, tdcosta100!)
		Improved speed
		Fixed FFmpeg subtitles conversion (thanks, tdcosta100!)
		Fixed the ability to stop scanning the library
		Fixed the ability to resume videos with external subtitles
		Fixed LPCM transcoding
		Fixed renderer selection
		Fixed timeseek detection (thanks, tdcosta100!)
	Renderers:
		Added support for Cambridge Audio Azur BD players (thanks, Triplefun!)
		Added support for LG LA6200 TVs (thanks, douglasanpa!)
		Added support for Sony Bravia BX305 TVs (thanks, douglasanpa!)
		Added support for more sizes of LG LA644V TVs
		Allow muxing of non-mod4 videos to Bravia TVs (thanks, tdcosta100!)
	Languages:
		Updated Czech translation
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated Java Runtime Environment automatic downloader for Windows to 7u55, which:
			Improves security

3.5.0 - 2014-03-19

	General:
		Added a reminder at the end of the configuration wizard about optionally setting shared folders
		Added an option to run the configuration wizard on the next program start
		Added the ability to specify folders to ignore (folders_ignored in UMS.conf)
		Made the program icon look better in some situations (added more resolutions)
		Expanded filename prettifying
		Fixed OpenSubtitles support
		Improved stability of packing debug files
		Improved readme file
		Improved speed
		Cleaned some renderer configs
		Increased the safety of using -ac, -ab and -c:a in the CustomFFmpegOptions string in renderer configs
	Renderers:
		Improved support for DirecTV and Samsung phones when using FFmpeg
	Languages:
		Updated English
	External Components:
		Updated h2database to 1.3.175, which:
			Improves stability
		Updated Logback to 1.1.1
		Updated MPlayer/MEncoder for Windows to SB56, which:
			Improves DVD support
			Fixes encoding sometimes finishing too soon
			Improves stability
			Improves support for the following video codecs: MPEG-1, MPEG-2, H.264, H.265, VP8, VP9
			Improves support for the following audio codecs: DTS
			Improves support for the following containers: Matroska, MOV, OGG
			Adds x265 encoding support
			Improves audio sync
			MPEG-4 adheres more strictly to spec limits
		Updated Netty to 3.9.0, which:
			Improves speed
			Fixes bugs
		Updated slf4j to 1.7.6, which:
			Improves stability

3.4.2 - 2014-02-25

	General:
		Improved fontconfig cache creation
		The shared directory setting in the config is read more safely
		Fixed video playback on some renderers including OPPO devices
		Fixed a crash with certain files
		Fixed a buffer display error
	Languages:
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated FFmpeg to builds from 2014-02-12, which:
			Improves support for the following video codecs: H.264, H.265, MPEG-1, MPEG-2, VC-1, VP8, VP9
			Improves support for the following audio codecs: AC-3, DTS, WMA
			Improves support for the following containers: AVI, Matroska, MPEG-TS
			Fixes memory leaks
			Improves detection of 60FPS
			Improves audio sync
		Updated MediaInfo for Windows to 0.7.64, which:
			Fixes crashes
		Updated Netty to 3.7.0

3.4.1 - 2014-02-14

	General:
		Fixed MPlayer thumbnail generation
		Fixed support for the MovieInfo and LastFMScrobbler plugins
		Improved math accuracy
		Improved thread-safety
		Improved code speed
		Minor GUI improvements
	External Components:
		Updated JGoodies Forms to 1.6.0
		Updated Maven Checkstyle plugin to 2.11
		Updated Maven Doxia Docbook Simple plugin to 1.5
		Updated Maven FindBugs Plugin to 2.5.3
		Updated Maven Site plugin to 3.3
		Updated Maven Surefire Report plugin to 2.16

3.4.0 - 2014-02-06

	General:
		Added "Encoded Audio Passthrough" option for DTS and AC-3 audio
		Added support for 3D MKV files (mk3d)
		Made font cache creation over 50% faster on Windows
		Font cache creation is done in the background
		Expanded filename prettifying
		Clicking "Check for updates" tells you when there are no updates
		Image thumbnails are generated faster
		Fixed FLAC support on some players
		Removed broken entry from WEB.conf
		Minor English language improvements
	Renderers:
		Improved support for the Vizio renderer
	External Components:
		Updated Commons Codec to 1.9
		Updated Commons Configuration to 1.10
		Updated FFmpeg to builds from 2014-01-05+, which:
			Adds support for reading and setting stereoscopic (3D) metadata for MPEG-2, H.264 and H.265 streams
			Improves AV sync, especially when outputting MPEG-TS
			Improves support for the following audio codecs: AC-3, DTS
			Improves support for the following video codecs: VP9, H.264, H.265
			Improves AviSynth support
			Improves Matroska support
		Updated InterFrame to 2.5.1, which:
			Improves quality
			Improves GPU support
			Fixes bugs
		Updated JGoodies Forms to 1.7.2
		Updated JGoodies Looks to 2.5.3
		Updated JNA to 4.0.0, which:
			Fixes bugs
		Updated MPlayer/MEncoder for Windows to SB55, which:
			Adds Google VP9 support
			Improves support for some DVDs
			Speed improvements
			Fixes memory leaks
			Fixes a fontconfig bug
			Improves support for the following containers: AVI, Matroska, MPEG-TS
			Improves support for the following video codecs: H.264, H.265, MPEG-1, MPEG-2, VC-1, VP8
			Improves support for the following audio codecs: AAC, AC-3
			Improves detection of 60FPS
		Updated MediaInfo for Windows to 0.7.67, which:
			Fixes bugs
		Updated Netty to 3.9.0, which:
			Improves speed
			Fixes bugs
		Updated Thumbnailator to 0.4.7

3.3.0 - 2013-12-08

	General:
		Added the option to toggle the display of the profile name after the server name on the renderer
		Added a warning on the Status tab if the UMS port is being blocked
		Added some missing entries to UMS.conf
		Added automatic video scaling to renderer resolution limits in FFmpeg
		Added the ability to use asterisks for the "Force transcoding" and "Skip transcoding" options
		Added config option "itunes_library_path"
		Improved detection of which videos should be muxed automatically when using MEncoder or FFmpeg
		Fixed files with compatible video but incompatible audio not muxing video
		Fixed support for outputting 24-bit FLAC files as 24-bit by muxing them with video
		Fixed audio playback if VLC is enabled
		Made server restarts more reliable
		Made sure FFmpeg outputs a compatible colorspace when transcoding to H.264
		Made sure the transcode folder appears before files instead of after (below)
		Renamed config setting "ffmpeg_font_config" to "ffmpeg_fontconfig"
		Renamed config setting "hide_new_media" to "hide_new_media_folder"
	Renderers:
		Improved video compatibility on Panasonic TVs
		Updated the PS3 image
		Updated the XBMC logo
	Languages:
		Minor language tweaks
		Renamed "Advanced Monitoring" to "Include in New Media folder"

3.2.0 - 2013-12-01

	General:
		Added font cache generation for FFmpeg on startup
		Added the ability for users to set their own server name
		Added example virtual folders file in the profile directory
		The virtual folders file is now loaded from the profile directory instead of the installation directory
		Made seeking more accurate with FFmpeg
		When FFmpeg muxes, it always uses tsMuxeR
		Improved compatibility with videos with unusual colorspaces
		Improved compatibility when transcoding to H.264 via FFmpeg
		Improved compatibility with video with HE-AAC audio
		Improved compatibility when using tsMuxeR via FFmpeg
		Improved compatibility with high-resolution videos such as 3D-SBS and 3D-OU
		Fixed resume files causing a startup crash
		Fixed some settings causing a crash
		Fixed bug with FFmpeg subtitles
	Languages:
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated FFmpeg to builds from 2013-11-27, which:
			Adds support for HEVC (H.265)
			Improves seeking accuracy
			Improves AV sync
			Fixes memory leaks
			Optimizes AC-3 decoding
			Improves support for 60FPS videos
			Improves AVI support
			Silences meaningless errors
			Improves DTS support
			Supports seeking to non-keyframes in Matroska files
			Improves AC-3 support
			Fixes support for rare MP4 videos

3.1.2.1 - 2013-11-26

	General:
		Fixed a video compatibility bug affecting some users

3.1.2 - 2013-11-25

	General:
		Added tooltips to more options
		Changed the appearance of tooltips
		Removed the ability to set both FFmpeg muxing options at the same time in the GUI
		Minor GUI improvements
		Made the resume feature more stable
		Fixed video compatibility bugs
		Fixed FFmpeg on Linux systems which do not have FFmpeg installed

3.1.1 - 2013-11-24

	General:
		Sort renderers by name in the "Default renderer" option
		Fixed a bug that caused unnecessary transcoding/muxing
		Fixed subtitles not being transcoded when they should be
		Fixed parsing of FFmpeg protocols
		Fixed memory leaks
		Optimized code
	Renderers:
		Improved video support on Panasonic TX-L32V10E TVs
		Improved video support on PS3
	Languages:
		Updated Dutch translation (thanks, leroy!)
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated h2database to 1.3.174, which:
			Improves speed
			Improves stability
		Updated MediaInfo for Windows to 0.7.65, which:
			Improves stability

3.1.0 - 2013-11-18

	General:
		Added new "Random" sorting option (thanks, etrunko!)
		Added support for sending subtitles (losslessly) to renderers via closed captioning
		Added option to clear all monitored files
		Added support for picture-based subtitles (like VobSub) in FFmpeg
		Added whitelist option for advanced users
		Added support for automatically muxing WEB-DL files on all operating systems by default
		Added automatic tsMuxeR muxing via FFmpeg
		Added tooltips to more settings
		Improved video compatibility when transcoding to H.264 via MEncoder or FFmpeg
		Increased speed of FFmpeg transcoding by default by ~25% in some cases
		Disabled AviSynth/MEncoder by default
		Fixed subtitle character conversion in FFmpeg
		Fixed the configuration option to disable multithreading with FFmpeg engines
		Fixed the New Media folder not adhering to the empty folder setting
		Fixed the broken FFmpeg binary on Linux
	Renderers:
		Added support for Sony STR-DA5800ES (thanks, AYColumbia!)
		Added support for sending SubRip and MicroDVD subtitles to Panasonic TVs
		Added support for sending SubRip subtitles to WD TV Live
		Added support for sending SubRip subtitles to Xbox Media Center
		Improved thumbnail support on Sony Bravia TVs
	Languages:
		Updated Italian translation (thanks, nocciola82!)
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated MPlayer/MEncoder for Windows to SB53, which:
			Adds support for HEVC (H.265)
			Adds support for 4k AVC (H.264)
			Supports seeking to non-keyframes in Matroska files
			Improves seeking accuracy
			Improves H.264 encoding quality in fade-heavy clips
			Improves bitrate calculation
			Improves ASS/SSA subtitle support
			Improves support for some DVDs
			Improves support for 60FPS videos
			Improves DTS support
			Improves AVI support
			Increases speed
			Fixes a crash when trying to play a DVD from different region than currently set in the DVD drive
			Fixes memory leaks
			Fixes multithreaded decoding
			Fixes bugs
		Updated tsMuxeR for Linux and OS X to 2.2.3b, which:
			Adds support for DTS-HD elementary stream with extra DTSHD headers
			Improves muxing speed
			Improves stream standards compatibility
			Fixes E-AC3 support
			Adds support for DTS-express audio
			Reduces bandwidth
		Updated tsMuxeR for Windows to 2.2.3b, which:
			Adds support for DTS-HD elementary stream with extra DTSHD headers
			Reduces bandwidth

3.0.0 - 2013-11-01 - Changes since 2.6.5

	General:
		Transcoding quality automatically adjusts for content and network speed by default, allowing wireless users an easier experience
		Added the New Media folder, which contains unwatched media
		Added the Recently Played folder, which contains watched media
		Added the ability to resume videos after closing the program, for details on its use see the tooltip on the Navigation tab
		Added support for muxing (losslessly streaming) more files with tsMuxeR by default
		Added support for sending subtitle streams (without transcoding) to more devices
		Added more information to our debug logs
		Added internal subtitle support to FFmpeg
		Added subtitle seeking support to FFmpeg
		Added subtitle styling (fontconfig) support to FFmpeg
		Added "Prettify filenames" feature, for details on its use see the tooltip on the Navigation tab
		Added configuration wizard to simplify common things like network configuration
		Added an option to hide/show advanced options, hopefully making things less confusing/daunting for most users
		Added VLC video transcoding (thanks, LordQuackstar!)
		Added new options to iTunes library browsing: Browse by Artist, Album and Genre
		Added manual configuration option (hide_subs_info) to hide subtitle info from filenames while browsing
		Added checkboxes to enable/disable renderers
		Added tooltips to several options to make them clearer
		Added H.264 transcoding quality option
		Enabled support for cover files in virtual folders (thanks, D-Kalck!)
		Improved video transcoding quality by default
		Improved audio transcoding quality in FFmpeg by default
		A more helpful error is displayed when something is using the UMS HTTP port
		Made some custom MEncoder options safer to use
		Improved file compatibility for mod2 videos
		Improved support for iTunes compilations
		Made video playback more stable
		FFmpeg starts faster
		Improved speed of list population
		Audio files are added to the transcode folder
		Chapter folders are hidden if the video duration is less than the chapter length
		Improved file compatibility detection for H.264 muxing
		Renamed a lot of configuration variables
		Removed the obsolete MPlayerAudio, MPlayerWebAudio and MPlayerWebVideoDump engines
		Improved memory defaults on Windows
		The "Clean Install" option on Windows removes the program directory
		The server logo displays on more renderers
		A status message is displayed while UMS is checking the MPlayer font cache
		MPlayer/MEncoder is no longer included in the Linux builds
		Added renderer config option DisableMencoderNoskip
		Made the use of acodec in CustomMencoderOptions safer
		Videos work when tsMuxeR is the only engine enabled
		Code optimizations to run faster
		Fixed duplicate entries in DVD/playlist/feed folders
		Fixed FFmpeg web videos on Linux and OS X
		Fixed external ASS/SSA support (Thanks, skeptical!)
		Fixed FFmpeg muxing on non-PS3 renderers
		Fixed use of custom Java Heapsize (Thanks, OptimusPrime!)
		Fixed streaming radio timing out after 1:45:32
		Fixed MEncoder subtitle support when the font name contains a space
		Fixed startup issue on OS X
		Fixed RAW image transcoding and support 28 additional RAW file extensions
		Fixed incorrect server IP address when starting UMS by launching UMS.exe or UMS.bat
		Fixed and improved support for virtual folders
		Fixed conflicts between some renderer config options
		Fixed tsMuxeR video detection bug
		Fixed x264 transcoding with MEncoder
		Fixed a rare startup bug
		Fixed layout issues
		Fixed memory leaks
		Fixed various bugs
	Renderers:
		Added support for LG 42LA644V TVs (thanks, khmelnov.roman)
		Added profile for Samsung D7000 TVs
		Added support for Samsung mobiles (Galaxy S3, S4, Note, Note 2, and Note 3)
		Added support for Panasonic TX-L32V10E TVs
		Added thumbnail support to Samsung 2012 ES and EH models (thanks, dmitche3!)
		Added support for Bravia W series TVs
		Improved support for KalemSoft Media Player on BlackBerry PlayBook
		Updated support for Bravia W series TVs (thanks, flux131)
		Updated Samsung AllShare logo
		Updated notes on Philips PFL (thanks, ler0y!)
		Xbox 360 supports 5.1 audio
		Faster transcoding on Xbox 360
		Improved DirecTV support
		Updated DirecTV image
		Improved PS3 support
		Enabled text-wrapping for long names on Sony Blu-ray players
	Languages:
		Added English (UK) to the list of languages
		Updated Czech translation
		Updated Dutch translation (thanks, Leroy!)
		Updated French translation
		Updated Spanish translation (thanks, AlfredoRamos and uman2k!)
	External Components:
		Updated Apache Commons Codec to 1.8
		Updated Checkstyle to 2.10
		Updated Cobertura Maven Plugin to 2.5.2
		Updated FFmpeg on all operating systems, which:
			Improves ASS/SSA subtitle support
			Improves handling of aspect ratios, even when muxing
			Fixes multithreaded MPEG-4 decoding
			Added multithreading to ALAC decoding
			Speeds up JPEG decoding
			Fixes and improves MP3, AAC and DTS decoding stability
			Fixes memory leaks
			Fixes channel mapping with surround AAC audio
			Improves H.264 and VC-1 support
			Improves Vorbis support
			Improves Matroska support
			Improves MPEG-TS muxing
		Updated FindBugs Maven Plugin to 2.5.2
		Updated Gson to 2.2.4
		Updated H2 Database Engine to 1.3.173
		Updated Java Runtime Environment automatic downloader for Windows to 7u45, which:
			Improves security
		Updated JBoss APIviz to 1.3.2
		Updated jgoodies-forms to 1.6.0
		Updated jgoodies-looks to 2.5.2
		Updated JUnit to 4.11
		Updated Logback to 1.0.13
		Updated Maven Cobertura Plugin to 2.6
		Updated Maven Doxia Docbook Simple Plugin to 1.4
		Updated Maven Git Commit ID Plugin to 2.1.5, which:
			Improves stability
		Updated Maven IDEA Plugin to 2.2.1
		Updated Maven Javadoc Plugin to 2.9.1, which:
			Makes it more threadsafe
			Improves security
		Updated Maven Project Info Reports to 2.7
		Updated Maven Source Plugin to 2.2.1
		Updated Maven Surefire to 2.16
			Fixes problems with character encodings
		Updated MediaInfo for Windows to 0.7.64, which:
			Adds H.265 (HEVC) support
			Fixed some crashes with .mov files
			Improved AVI support
			Added HEVC/H.265 in MKV support
			Added Dolby E support
			Improved AVI, MKV, MPEG-TS, QuickTime, RMVB, MPEG-4, AAC, AVC, AC-3 and DTS support
			Faster MPEG-TS analysis
		Updated Netty to 3.6.6
		Updated PMD Maven Plugin to 3.0.1
		Updated slf4j to 1.7.5
		Updated Thumbnailator to 0.4.5, which:
			Fixes memory errors with the latest Java Runtimes
			Fixes use of Exif orientation
		Updated tsMuxeR for Windows to 2.0.6b, which:
			Improves muxing speed
			Improves stream standards compatibility
			Fixes E-AC3 support
			Adds support for DTS-express audio
		Updated xmlwise to 1.2.11

3.0.0 - 2013-11-01 - Changes since 3.0.0-b1

	General:
		Added support for muxing (losslessly streaming) more files with tsMuxeR by default
		Added support for sending subtitle streams (without transcoding) to more devices
		Added more information to our debug logs
		The "Clean Install" option on Windows removes the program directory
		The server logo displays on more renderers
		The wizard defaults to "no" for DTS streaming by default for compatibility
		A status message is displayed while UMS is checking the MPlayer font cache
		MPlayer/MEncoder is no longer included in the Linux builds
		Fixed FFmpeg web videos on Linux and OS X
		Added renderer config option DisableMencoderNoskip
		Made the use of acodec in CustomMencoderOptions safer
		Videos work when tsMuxeR is the only engine enabled
		Fixed a bug where VLC would include unwanted subtitles
		Fixed MIME types in some situations
		Fixed (hopefully) a duration/seeking bug
		Fixed the video resuming feature
		Code optimizations to run faster
	Renderers:
		Added support for LG 42LA644V TVs (thanks, khmelnov.roman)
		Added support for Samsung mobiles (Galaxy S3, S4, Note, Note 2, and Note 3)
		Added support for Panasonic TX-L32V10E TVs
		Updated notes on Philips PFL (thanks, ler0y!)
		Updated support for Bravia W series TVs (thanks, flux131)
		Updated Samsung AllShare logo
	Languages:
		Updated Czech translation
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated Java Runtime Environment automatic downloader for Windows to 7u45, which:
			Improves security
		Updated tsMuxeR for Windows to 2.0.6b, which:
			Improves muxing speed
			Improves stream standards compatibility
			Fixes E-AC3 support
			Adds support for DTS-express audio

3.0.0-b1 - 2013-10-17 - Changes since 3.0.0-a5

	General:
		Added the New Media folder, which contains unwatched media
		Added the Recently Played folder, which contains watched media
		Added checkboxes to enable/disable renderers
		Enabled support for cover files in virtual folders (thanks, D-Kalck!)
		A more helpful error is displayed when something is using the UMS HTTP port
		Improved calculation of subtitle font size in FFmpeg
		Expanded filename prettifying
		Made some custom MEncoder options safer to use
		Improved file compatibility for mod2 videos
		Fixed and improved support for virtual folders
		Fixed conflicts between some renderer config options
		Fixed tsMuxeR video detection bug
		Fixed x264 transcoding with MEncoder
		Fixed a rare startup bug
		Fixed FFmpeg subtitles bug
		Fixed a general subtitles bug (thanks, Skeptical!)
		Fixed several minor bugs
		Fixed plugin compatibility problems
	Renderers:
		Improved DirecTV support
		Updated DirecTV image
		Improved PS3 support
		Enabled text-wrapping for long names on Sony Blu-ray players
	External Components:
		Updated H2 Database Engine to 1.3.173
		Updated Maven Cobertura Plugin to 2.6
		Updated Maven Doxia Docbook Simple Plugin to 1.4
		Updated Maven Git Commit ID Plugin to 2.1.5, which:
			Improves stability
		Updated Maven IDEA Plugin to 2.2.1
		Updated Maven Javadoc Plugin to 2.9.1, which:
			Makes it more threadsafe
			Improves security
		Updated Maven Surefire Plugin to 2.16, which:
			Fixes problems with character encodings

3.0.0-a5 - 2013-09-02 - Changes since 3.0.0-a4

	General:
		Fixed a startup problem affecting some users

3.0.0-a4 - 2013-09-01 - Changes since 3.0.0-a3

	General:
		Improved support for iTunes compilations
		Added support for external subtitles in VLC
		Expanded and fixed filename prettifying
		Made video playback more stable
		Fixed support for non-English iTunes libraries
		Fixed external ASS/SSA support (Thanks, skeptical!)
		Fixed FFmpeg muxing on non-PS3 renderers
		Fixed use of custom Java Heapsize (Thanks, OptimusPrime!)
		Fixed VLC audio/subtitle language selection
		Fixed streaming radio timing out after 1:45:32
		Fixed MEncoder subtitle support when the font name contains a space
		Run the program in Java's server mode when using 64-bit JRE
	Renderers:
		Added support for Bravia W series TVs
		Improved support for KalemSoft Media Player on BlackBerry PlayBook
	Languages:
		Updated French translation
		Updated Spanish translation (thanks, AlfredoRamos!)
	External Components:
		Updated Apache Commons Codec to 1.8
		Updated Checkstyle to 2.10
		Updated Cobertura Maven Plugin to 2.5.2
		Updated FindBugs Maven Plugin to 2.5.2
		Updated Gson to 2.2.4
		Updated H2 Database Engine to 1.3.172
		Updated JBoss APIviz to 1.3.2
		Updated jgoodies-forms to 1.6.0
		Updated jgoodies-looks to 2.5.2
		Updated JUnit to 4.11
		Updated Logback to 1.0.13
		Updated Maven Project Info Reports to 2.7
		Updated Maven Source Plugin to 2.2.1
		Updated Maven Surefire to 2.15
		Updated PMD Maven Plugin to 3.0.1
		Updated slf4j to 1.7.5
		Updated Thumbnailator to 0.4.5, which:
			Fixes use of Exif orientation
		Updated xmlwise to 1.2.11

3.0.0-a3 - 2013-07-12 - Changes since 3.0.0-a2

	General:
		Fixed folder browsing in 32-bit mode
	External Components:
		Updated MediaInfo for Windows to 0.7.64, which:
			Added HEVC/H.265 in MKV support
			Added Dolby E support
			Improved AVI, MKV, MPEG-TS, QuickTime, RMVB, MPEG-4, AAC, AVC, AC-3 and DTS support
			Faster MPEG-TS analysis

3.0.0-a2 - 2013-07-05 - Changes since 3.0.0-a1

	General:
		Added manual configuration option (hide_subs_info) to hide subtitle info from filenames while browsing
		FFmpeg starts faster
		Improved quality of H.264 transcoding by default
		Added H.264 transcoding quality option
		Improved speed of list population
		VLC video no longer loops
		Added multithreading support to VLC
		Audio files are added to the transcode folder
		Chapter folders are hidden if the video duration is less than the chapter length
		Improved file compatibility detection for H.264 muxing
		Renamed a lot of configuration variables
		Added thumbnail support to Samsung 2012 ES and EH models (thanks, dmitche3!)
		Removed the obsolete MPlayerAudio, MPlayerWebAudio and MPlayerWebVideoDump engines
		Fixed duplicate entries in DVD/playlist/feed folders
		Fixed startup issue on OS X
		Fixed RAW image transcoding and support 28 additional RAW file extensions
		Fixed incorrect server IP address when starting UMS by launching UMS.exe or UMS.bat
		Fixed layout issues
		Fixed various bugs
	Languages:
		Updated Dutch translation (thanks, Leroy!)
	External Components:
		Updated FFmpeg on all operating systems, which:
			Improves ASS/SSA subtitle support
			Improves handling of aspect ratios, even when muxing
			Fixes multithreaded MPEG-4 decoding
			Added multithreading to ALAC decoding
			Speeds up JPEG decoding
			Fixes and improves MP3, AAC and DTS decoding stability
			Fixes memory leaks
			Fixes channel mapping with surround AAC audio
			Improves H.264 and VC-1 support
			Improves Vorbis support
			Improves Matroska support
			Improves MPEG-TS muxing
		Updated MediaInfo for Windows to 0.7.63, which:
			Adds H.265 (HEVC) support
			Fixed some crashes with .mov files
			Improved AVI support
		Updated Netty to 3.6.6
		Updated Thumbnailator to 0.4.4, which:
			Fixes memory errors with the latest Java Runtimes

2.6.5 - 2013-06-06 - Changes since 2.6.4

	General:
		Made sure it is possible to override thumbnails
		Fixed RAW image transcoding and support 28 additional RAW file extensions
	Languages:
		Updated Czech translation
		Updated Dutch translation (thanks, leroy!)
		Updated Spanish translation (thanks, Alfredo Ramos and uman2k!)
	External Components:
		Updated MediaInfo for Windows to 0.7.63, which:
			Adds H.265 (HEVC) support
			Fixed some crashes with .mov files
			Improved AVI support
		Updated Netty to 3.6.6
		Updated Thumbnailator to 0.4.4, which:
			Fixes memory errors with the latest Java Runtimes

3.0.0-a1 - 2013-05-15

	General:
		Added internal subtitle support to FFmpeg
		Added subtitle seeking support to FFmpeg
		Added subtitle styling (fontconfig) support to FFmpeg
		Added "Prettify filenames" feature, for details on its use see the tooltip on the Navigation tab
		Added configuration wizard to simplify common things like network configuration
		Added an option to hide/show advanced options, hopefully making things less confusing/daunting for most users
		Added VLC video transcoding (thanks, LordQuackstar!)
		Added new options to iTunes library browsing: Browse by Artist, Album and Genre
		Added the ability to resume videos after closing the program, for details on its use see the tooltip on the Navigation tab
		Transcoding quality automatically adjusts for content and network speed by default, allowing wireless users an easier experience
		Improved memory defaults on Windows
		Improved video transcoding quality by default
		Improved audio transcoding quality in FFmpeg by default
		Fixed memory leaks
		Added tooltips to several options to make them clearer
		OS X build runs optimized Java 7 code
	Renderers:
		Xbox 360 supports 5.1 audio
		Faster transcoding on Xbox 360
		Added profile for Samsung D7000 TVs
	Languages:
		Added English (UK) to the list of languages
		Updated Czech translation
		Updated Spanish translation (thanks, Alfredo Ramos and uman2k!)

2.6.4 - 2013-05-10

	General:
		Made the menu icon on OS X grayscale to fit with most other programs (thanks, Kefran!)
		Made file list population faster
		Added option to ignore certain renderer configurations
		Improved file compatibility on all renderers
	Renderers:
		Improved file compatibility on Sony Bravia TVs
		Improved file compatibility on Samsung TVs
	Languages:
		Updated English settings
		Updated all language flags
		Corrected Slovak language flag
		Added language flags for Icelandic, Lithuanian and Slovenian

2.6.3 - 2013-05-01

	General:
		Improved detection of renderers
		Improved AAC/M4A support
	External Components:
		Updated Apache commons-lang to 3.1
		Updated thumbnailator to 0.4.3

2.6.2 - 2013-04-22

	General:
		Fixed audio sync when muxing DTS via FFmpeg
		Improved descriptions in GUI
		Added support for the file:// protocol in WEB.conf
		Protocols are matched before extensions in WEB.conf
		Fixed "Can't assign requested address" bug after update to Java 1.6.0.45 on Mac OS X
		Added installation instructions to the Linux distribution
		Fixed incorrect server IP address when starting via UMS.exe or UMS.bat
	External Components:
		Updated FFmpeg for all operating systems, which:
			Fixes RTMP bugs
			Improves support for the following codecs/containers: WMV, MPEG, H.264, Matroska, AVI, AAC, AC-3, WMA, MP3, FLV, OGG
			Improves 60FPS video support
			Supports more audio channel layouts
			Improves pthread support
			Fixes memory leaks
			Improves subtitle decoding support
			Adds support for subtitles character encoding conversion
			Makes duration estimation more reliable
			Adds support for .ape files
			Improves memory use when using hardware acceleration
			Fixes multithreaded MPEG-4 decoding
		Updated Java Runtime Environment automatic downloader for Windows to 7u21, which:
			Has lots of security fixes and improvements

2.6.1 - 2013-04-16

	General:
		Added option to toggle H.264 remuxing in FFmpeg
		Improved stability of Live Subtitles
		Re-enabled WMP detection
		Speed improvements
		Fixed transcoding to Xbox via FFmpeg
		Added support for WTV files
		A-to-Z virtual folders support sorting options
		Fixed a crash with rare MP3 files
		Allow subtitles to be disabled on Samsung TVs
	Renderers:
		Improved Sony Blu-ray Player support (thanks, skeptical!)
		Fixed exception on Android
		Fixed stuttering issues with Bravia HX TVs
	Languages:
		Updated Dutch translation (thanks, leroy!)
		Updated Italian language (thanks, nocciola82!)
	External Components:
		Updated FFmpeg for Linux to burek's 2013-04-04 build, which:
			Is compiled statically

2.6.0 - 2013-03-29

	General:
		Added "Live Subtitles" which means you can select subtitles from the Internet via your device. It can be enabled on the Navigation/Share Settings page.
		Improved layout of the Navigation/Share Settings page
		Implemented default subtitle preferences, to use them:
			Either use the "Clean Install" option on Windows or put "eng,off;*,eng;*,und" into the "Audio/subtitles language priority" box in the "Subtitles settings" tab on the Transcoding Settings page
		Fixed DTS muxing with FFmpeg
		Added new "precoder" functionality, useful for plugin developers
		Added H.264 encoding support to MEncoder (when renderers specify it)
	Languages:
		Updated Czech translation
		Updated English settings labels
		Updated Simplified Chinese translation (thanks, lovenemesis!)
	External Components:
		Updated h2 database to 1.3.171, which:
			Increases speed
			Improves JDK 7 compatibility
		Updated MPlayer/MEncoder for Windows to SB52, which:
			Improves audio sync
			Improves DVD support
			Supports filenames with uncommon characters
			Fixes memory leaks
			Improves sync with Real videos
			Fixes a crash
		Updated Netty to 3.6.3, which:
			Makes browsing more stable

2.5.2.2 - 2013-03-19

	General:
		Reverted maximum memory increase

2.5.2.1 - 2013-03-18

	General:
		Fixed the startup error introduced in 2.5.2

2.5.2 - 2013-03-18

	General:
		Offer to automatically update Java on Windows from 6 to 7
		Fixed library updating with cache enabled
		Made detection of network speed more accurate (thanks, ExSport!)
		Library scanning interface improvements
		Set a higher maximum memory by default via the Windows installer for computers with 4GB+ of RAM

2.5.1 - 2013-03-15

	General:
		Improved subtitle support on non-PS3 renderers
		Made library/file loading faster
		Fixed 24-bit flac support with tsMuxeR
		Stopped using 2 database locations for media caching on Windows
		Allow library scanning to be stopped
		Library scanning interface improvements
	Renderers:
		Added support for Sony Home Theatre systems
		Added support for Onkyo TX-NR717
		Improved Samsung AllShare compatibility

2.5.0 - 2013-03-05

	General:
		Updated layout on the Transcoding Settings tab
		Improved aspect ratio handling on Panasonic and Sony TVs
		Enabled ASS/SSA subtitle support on Linux by default
		Now compiled with Java 7
		Optimized code for Java 7
		The installer only tells Windows to run UMS at startup on new installs or if the user has specified it in UMS
		Added RTMP support to FFmpeg Web Video engine
		Fixed fontconfig support on OS X
		FFmpeg can transcode to x264 with the renderer option TranscodeVideo=H264TSAC3
		FFmpeg supports video muxing
		Made muxing more reliable
		Improved audio sync in FFmpeg
		Improved FFmpeg buffering
		Bandwidth limit is more accurate with FFmpeg
	Renderers:
		Added support for KalemSoft Media Player on BlackBerry PlayBook devices
		Added support for Netgear NeoTV
		Added support for Telstra T-Box
		Added support for Yamaha RX-3900
		Improved support for Sony Blu-ray players
	Languages:
		Made languages more consistent with eachother
		Updated Russian translation (thanks, Tianuchka!)
		Changed default audio/subtitles language priority for English users, which:
			Disables subtitles when audio is English, otherwise look for English subtitles, prioritizing external before internal subtitles
		Added language flags for Arabic, Croatian, Estonian, Latvian, Serbian and Vietnamese
	External Components:
		Updated FFmpeg for Windows and Linux to SB8, which:
			Increases x264 encoding speed
		Updated InterFrame to 2.5.0, which:
			Improves scene-change detection
			Minimizes artifacts
		Updated Java Runtime Environment automatic downloader for Windows to 7u17, which:
			Fixes serious security holes
		Updated MediaInfo for Windows to 0.7.62

2.4.2 - 2013-02-17

	General:
		Fixed bug on some renderers where no files/folders were showing
		The Clean Install option on Windows deletes the MPlayer Contconfig cache
	External Components:
		Updated FFmpeg for OS X to 1.1.2, which:
			Adds automatic multithreading
			Improves QuickTime format support
			Supports decoding WMA Lossless
			Supports decoding RealAudio Lossless
			Fixes security issues
			Fixes over 150 bugs
			Supports RTMP
			Supports Opus
			Supports encoding external subtitles
			Supports decoding DTS-HD

2.4.1 - 2013-02-15

	General:
		Improved autostart support
	Renderers:
		Added support for Sharp Aquos TVs
		Added support for Showtime 4
	External Components:
		Updated MPlayer/MEncoder for Windows and Linux to SB50, which:
			Silences meaningless errors
			Supports 32-bit Linux installations
		Updated FFmpeg for Windows and Linux to SB7, which:
			Adds RTMP support
			Supports 32-bit Linux installations

2.4.0 - 2013-02-10

	General:
		FFmpeg supports external subtitles
		Linux build includes MPlayer, MEncoder and FFmpeg binaries like the other versions always have
		Fixed user setting to automatically load external subtitles
		Audio/subtitle language priority is now blank by default
		Improved RealVideo file support
		Added log level selector to the Logs tab
		Improved MP4 compatibility on PS3
		The word "the" at the start of filenames is ignored while sorting by default
		Program runs on Windows startup by default, can be changed on the General Configuration tab
		Fixed support for the Channels plugin
	Languages:
		Updated Czech translation
		Updated Russian translation (thanks, Tianuchka!)
		Made more things translatable
	External Components:
		Added MPlayer/MEncoder SB49 for Linux
		Added FFmpeg SB6 for Linux
		Updated Java Runtime Environment automatic downloader for Windows to 7u13, which:
			Fixes serious security holes
		Updated FFmpeg for Windows to SB6, which:
			Enables external subtitles

2.3.0 - 2013-01-27

	General:
		FFmpeg supports audio selection
		Improved MKV/MP4 support on PS3
		Fixed rare bug where files stop half way through
		Support streaming mp4 to WD TV Live
		Added initial support for Vizio Smart TVs
		Fixed playback on unknown renderers
		Fixed several FFmpeg-related bugs
		Improved support for videos whose containers change aspect ratios
		Tried to fix headless mode detection on Ubuntu
		Fixed various bugs
	External Components:
		Updated FFmpeg for Windows to SB5, which:
			Improves AC-3 audio buffering
			Fixes memory leaks
			Fixes a bug which detected transport streams as finished when they weren't
			Improved MPEG-PS encoding
			Made error codes more meaningful
			Improves Matroska (MKV) support
			Improves threading
			Optimized AC-3 decoding
		Updated InterFrame to 2.4.0, which:
			Improves scene-change detection

2.2.6 - 2013-01-21

	General:
		Some renderers (like Philips HTS) can connect more quickly with the server
		Improved support for Sony Bravia HX series TVs
		Improved design on OS X
		Fixed FFmpeg video transcoding on Xbox
		Fixed file permissions on Linux
		Plugins can use custom icons for files (thanks, skeptical!)
	Languages:
		Updated Korean translation (thanks, sunghyuk!)
	External Components:
		Updated MPlayer/MEncoder for Windows to SB49, which:
			Improves MP3 encoding speed
			Improves MKV support
			Improves threading
			Fixes memory leaks

2.2.5 - 2013-01-16

	General:
		Fixed transcoding support on some renderers (thanks for testing, Raker13!)
		Merged the Video Settings folder into the Server Settings folder
		Fixed a bug with the cache (thanks, valib!)
		Several code optimizations (thanks, valib!)
	External Components:
		Updated Java Runtime Environment automatic downloader for Windows to 7u11, which:
			Fixes serious security holes

2.2.4 - 2013-01-09

	General:
		Prevents internal and external subtitles from showing at the same time
	External Components:
		Updated MPlayer/MEncoder to SB48, which:
			Runs faster
			Crashes less
			Detects framerates more accurately
			Fixed subtitle bug on certain CPUs
			Improved audio/video sync
			Fixed memory leaks
			Improves AVI support
			Fixed audio stuttering/repeating bug
			Fixed alpha for ASS subtitles
			Improves permissions handling on Windows
			Removes incorrectly categorised fonts
			Makes ASS/SSA subtitle rendering up to 3.5x faster
			Improves AC-3 audio buffering
			Fixes a bug which detected transport streams as finished when they weren't
			Improved MPEG-PS encoding

2.2.3 - 2013-01-07

	General:
		Temporarily rolled back MPlayer/MEncoder for Windows to SB42 to fix playback bugs

2.2.2 - 2013-01-03

	General:
		Improved support of many files, especially on non-PS3 renderers
		Fixed AVI support on Panasonic TVs
		Cleaned up the "serving" text at the bottom of the program
		Fixed conditional horizontal scrollbar
		More accurately determine which formats tsMuxeR supports
	External Components:
		Updated InterFrame to 2.3.0, which:
			Increased speed
			Improved quality in high-action scenes
			Optimised memory use
			Supports more video cards
		Updated MPlayer/MEncoder to SB47, which:
			Disabled direct rendering for non-ref frames only again
			Fixes a bug which detected transport streams as finished when they weren't

2.2.1 - 2012-12-21

	General:
		Improved MEncoder audio sync
		Improved TS video support on PS3
		Installer offers to automatically close UMS if it is running
		Updated JRE auto-download to 7u10
		Fixed tsMuxeR support on non-PS3 renderers
		Improved MediaInfo support
		More files work on Panasonic TVs
		Updated images for PS3 and Panasonic TV renderers
	External Components:
		Updated MPlayer/MEncoder to SB46, which:
			Makes ASS/SSA subtitle rendering up to 3.5x faster
			Improves sync for files with negative timestamps
			Improves AC-3 audio buffering
			Fixes memory leaks

2.2.0 - 2012-12-11

	General:
		Added option that creates virtual A-Z subfolders in folders with a lot of files (the last option on the Navigation/Share Settings page)
		Added option to the Windows installer to perform a "clean install", which removes all configuration files before installing
		Design and usability improvements
		Logging improvements
		Fixed audio/subtitle priority defaults
		"Definitely disable subtitles" is more reliable
		Fixed FFmpeg Web Video streaming
		Fixed DTS support in FFmpeg
		Improved FFmpeg speed
		Added support for creating thumbnails from TIFF and other formats
		Fixed numerous smaller bugs
		Made thumbnail generation and browsing faster
		Don't show the text "{External Subtitles}" if the display name is "[No Encoding]" within the transcode folder
		Added support for True Motion and convertfps to AviSynth/FFmpeg engine
		Made multithreading more stable with AviSynth/FFmpeg engine
		Fixed RTL subtitle support
		Improved stability while seeking and transcoding
		Fixed custom MEncoder settings at renderer level
		Added a check to the Windows installer that prevents installation until UMS is closed
	Languages:
		Minor updates to all languages
		More text is translatable
		Updated Brazilian
		Updated Czech
	Renderers:
		Support more Android players (thanks, ExSport!)
		Improved support for Panasonic TVs (thanks, ExSport!)
	External Components:
		Updated MPlayer/MEncoder to SB45, which:
			Fixed audio stuttering/repeating bug
			Fixed alpha for ASS subtitles
			Improves permissions handling on Windows
			Removes incorrectly categorised fonts
		Updated FFmpeg to SB4, which:
			Improves audio sync when seeking
			Supports more rare avi files
			Improves support for demuxing DTS-HD
			Fixes dozens of memory leaks
			Improves audio sync for some AVI files using MP3 audio
			Improves FPS detection
			Improved sync for interlaced video
			Allows mid-stream channel layout change for flac audio
			Supports 24-bit flac encoding
			Improves support for some CPU-optimisations
			Fixed a lot of bugs with the implementation of h264

2.1.2 - 2012-12-01

	General:
		Fixed subtitle support for RTL languages (Arabic, Persian, etc.)
		Updated MPlayer/MEncoder to SB44, which:
			Fixed subtitle bug on certain CPUs
			Improved audio/video sync in some cases
			Fixed memory leaks
			Improves AVI support

2.1.1 - 2012-11-25

	General:
		Fixed a bug preventing UMS from starting
		Improved Plugin Management page design
		Minor language update

2.1.0 - 2012-11-23

	General:
		Enabled HiDPI for retina displays
		Fixed a bug that prevented showing Galaxy Nexus pictures
		Allow plugins more freedom on install
		Logging improvements
		Stop Windows Media Player from being detected because it has never been supported
		Language clarifications
		Updated Dutch Traditional translation (thanks, leroy!)
		Added support for all 3D SBS videos
		Fixed blocky video with some files
		Fixed bug where the program would not start without an internet connection
		Checks for VSFilter (AviSynth subtitles plugin) in K-Lite Codec Pack
		Fixed crash when scanning some MP3 files with large cover images on Linux (#22)
		Added support for external subtitles with the AviSynth/MEncoder engine
		Stopped virtual folder names being cut off after periods
		Fixed several rare crashes
		Renamed the Traces tab to Logs
		Made text and buttons on the Logs page more readable
	Plugin Management:
		Fixed and improved credentials management
		Improved Plugin Management tab design
		Buggy plugins no longer logspam
	Renderers:
		Added support for Sony Bravia EX620 TVs (thanks, morisato!)
	External components:
		Updated H2 Database Engine to 1.3.169, which:
			Makes library scanning faster
		Updated InterFrame to 2.2.0, which:
			Has less artifacts in the interpolated frames
		Rolled back MediaInfo on OS X to 0.7.58, which:
			Fixes a bug that caused all videos to be transcoded instead of streamed
		Updated MPlayer/MEncoder to SB43, which:
			Runs faster
			Crashes less
			Leaks memory less
			Detects framerates more accurately
			Improves audio sync

2.0.0 - 2012-10-31

	General:
		Design facelift
		Added support for more file archive formats (7-Zip, gzip and tar)
		Improved DVD and ISO support
		Fixed ASS/SSA subtitle position when using overscan compensation
		Fixed a rare bug where videos played at half-speed
		Updated JRE auto-download to 7u9 (latest)
		Admin permissions notifications work on Windows 8 (before they only worked on 7 and Vista)
		Fixed the FFmpeg Audio engine
		Updated English settings/descriptions
		Made some log messages more descriptive
		MEncoder's "A/V sync alternative method" option is applied correctly again
		Fixed error while loading iPhoto library
		Updated many program dependencies to benefit from many bugfixes
		Fixed bug where disabled engines would be picked
		Updated links on the Help page
		Made renderer config layouts more synchronised
		Added a button to uninstall the Windows service
		Removed fontconfig from MEncoder for Mac OS X for improved subs compatibility
		Made names in the transcode folder shorter by removing redundant information
		The user preference to hide file extensions is applied to the transcode folder subfolder names
	External components:
		Updated MPlayer/MEncoder to SB42, which:
			Runs faster
			Improves audio/video sync
			Faster handling of ASS/SSA subtitles
			Improves DVD support
		Updated FFmpeg to SB3, which:
			Fixes memory leaks
			Fixes other bugs
		Updated MediaInfo to 0.7.61, which:
			Fixes MKV framerate detection bug
			Fixes E-AC-3 duration detection bug
			More reliable DTS bitrate detection
		Updated Java Service Wrapper to 3.5.15, which:
			Improves Windows permissions handling
	Renderers:
		Added support for Sony Bravia HX800 TVs (thanks, lelin!)
		Enabled streaming more file formats to Android devices
		Improved DivX support on Panasonic devices (thanks, ExSport!)
	Plugin Management:
		Created new "Plugin Management" tab
		Added button to edit the plugin credential file
		Improved plugin installation process
		Added button to reload available plugin list
		Updated author column of plugin installer to include maintainers
		Added "version" column to plugin installer
	Languages:
		Turkish flag added for the transcode folder
		Updated settings labels for all languages

1.6.0 - 2012-10-01

	General:
		MEncoder and tsMuxeR no longer produce stretched audio with some videos
		Improved handling of initialization errors
		Updated h2 database to 1.3.168 (thanks, valib!)
		Changed audio/subtitle defaults to accept anything
		We no longer display language options in the transcode folder for engines that don't accept them
		Renamed the FFmpeg/AviSynth engine to AviSynth/FFmpeg
		The AviSynth/FFmpeg engine works again
	FFmpeg:
		Added DTS output support
		Video quality settings fixed
		Now respects the "remux AC-3" setting instead of always remuxing AC-3
	Renderers:
		Added support for Samsung SMT-G7400 (UPC Horizon)
	Languages:
		Made English language settings more accurate
		Updated Chinese Traditional translation (thanks, mcc!)

1.5.2 - 2012-09-27

	General:
		Temporarily rolled back MPlayer/MEncoder to SB37, which fixes DVD support
		Updated FFmpeg to SB2, which fixes seeking bugs
	Plugin Installer:
		Added Description column
		Added "run as administrator" reminder for Windows 7 and Vista users
		Installation progress window is centered
		Disabled manual row-editing
		Customised the column widths so all text is visible
	Languages:
		Removed deprecated part of Russian translation

1.5.1 - 2012-09-19

	General:
		FFmpeg and FFmpeg/AviSynth engines now use the "Video quality settings" from the "Common transcode settings" page
		Many improvements to the layout of settings
		Updated FFmpeg to 8bdba0b (20120914)
		Updated MPlayer and MEncoder for Windows to SB38, which:
			Enables more CPU optimisations (runs faster)
			Improves audio sync
			Tries to fix very occasional freezing issue
	Languages:
		Updated all languages

1.5.0 - 2012-09-04

	General:
		Made videos adhere more exactly to the maximum bandwidth limit
		Updated MPlayer/MEncoder to SB37, changelog: http://www.spirton.com/mplayer-mencoder-sb37-released/
		Updated MediaInfo to 0.7.60, changelog: http://mediainfo.sourceforge.net/Log
		Files are now sorted alphanuerically by default, e.g. Episode 2 before Episode 10
		#--TRANSCODE--# folder name is localized
		Cleaned up FFmpeg and MEncoder commands
		Use automatic enabling of multithreading with FFmpeg and FFmpeg/AviSynth engines
		Many improvements to UMS.conf and how it responds to updates, it is recommended to delete your old one
		Only use tsMuxeR to compensate for MEncoder ignoring audio delay when A/V sync alternative method is enabled (which it is by default)
		Fixed bugs in plugin installer
		Automatic encoding detection of non UTF-8 external subtitles for Russian, Greek, Hebrew, Chinese, Korean and Japanese languages (leave "Subtitles codepage" option blank)
		Improved handling of UTF-8 external subtitles
		Prevented image distortion on some DLNA clients with "Keep AC-3 track" option enabled
		Don't show entries for disabled engines in #--TRANSCODE--# folder
		Allow Traces tab panel to auto-scroll (thanks, LordQuackstar!)
		Replaced ImageMagick with Thumbnailator for thumbnail generation
		Fix FFmpeg engine's handling of unsupported custom options (thanks, ajamess)
		Fixed FFmpeg command line arguments used by tsMuxeR video
		Fixed DNLA 2114 errors when scanning non-readable subfolders with "hide empty folders" enabled
		Linux tarball: fix "cannot find tsMuxeR" error
		Fixed numerous small bugs
	Renderers:
		Added Sony SMP-N100 
		Added Yamaha RX-A1010 (thanks, merelin)
		Deprecated misnamed TranscodeVideo profile MPEGAC3: use MPEGPSAC3 instead
		Documented and cleaned up TranscodeVideo and TranscodeAudio profiles
	FFmpeg:
		Updated FFmpeg to a366bea (20120827)
		Follow the maximum bandwidth setting
		Mux AC3 instead of transcoding it
		Use better commands
	MEncoder:
		Disabled AC-3 remux if audio track has delay, which improves audio sync
		Disabled DTS and LPCM remuxing if tsMuxeR engine is unavailable
	Languages:
		Updated Bulgarian translation (thanks, JORDITO)
		Updated Dutch translation (thanks, leroy)
		Updated Russian
		Updated English settings labels

1.4.0 - 2012-07-18

	General:
		Many improvements to FFmpeg, from audio sync to file-support to stability
		Updated MPlayer and MEncoder for Windows to SB36, which:
			Supports a lot more file formats and colour-spaces
			Improves audio/video sync, especially with PAL (25FPS) videos
		Added FFmpeg multithreading option
		Updated FFmpeg for OS X to 57d5a224
		Added a GUI config editor for those who like to edit manually
		Improved audio/video sync when using MEncoder
		Improved audio channel detection
		Fixed support for some plugins
		Added support for TX3G (MPEG-4 Timed Text) subtitles
		Added support for WebM videos downloaded from YouTube
		Fixed DV video detection
		Fixed "Definitely disable subtitles" option with ASS/SSA subtitles
		Fixed default audio/subtitle priority options
		Fixed running on headless servers
		Windows 7 and Vista users are reminded to run as administrator before attempting to automatically update
		Fixed multithreading bug with MEncoder on Linux
		Made layout more consistent
	Plugin Installer:
		Added Plugin Installer which lets you automatically browse plugins and install them, see this page for details: http://www.universalmediaserver.com/forum/viewtopic.php?f=8&t=152
	Web:
		Added new default web video engine: FFMpeg Web Video
		Updated WEB.conf with working default video streams
		Added support for new web protocols: mmsh:// and mmst://
		Added The Onion to the default video feeds
	Languages:
		Updated Simplified Chinese (thanks, lovenemesis!)
		Updated Czech (thanks, valib!)
		Updated English
		Added image for Hebrew subtitle choosing

1.3.0 - 2012-07-09

	General:
		Enabled FFmpeg video player for all platforms
		Updated FFmpeg for Windows to e01f478 (20120319)
		Updated 32-bit MediaInfo to the 20120611 development snapshot which fixes a bug with detecting the duration of some avi files
		Improved FFmpeg commands
		Added support for PGS (Blu-ray) subtitles
		Added support for VobSub (DVD) subtitles in MP4 container
		Better handling of embedded ASS/SSA subtitle styling
		Fixed audio track selection for MP4 and MOV containers
		Localized audio and subtitle priority defaults
		Added option on Traces tab to pack useful debug information into a zip file
		Fixed 64-bit OS detection for Windows and OS X
		Made program-closing more reliable
		Fixed default settings
	Languages:
		Updated Catalan (thanks, aseques)
		Improved English

1.2.1 - 2012-06-30

	General:
		Improved video buffer stability
		The default versions of UMS.conf and WEB.conf are now put in ProgramData on Windows (thanks to vulcan for reporting this bug)
		Updated UMS.conf
		Updated renderer.conf creation instructions
		Fixed AviSynth/FFmpeg crash
		Improved AviSynth/FFmpeg engine code
		Enabled convertfps by default
		Made the AviSynth script instructions separate to the input box
		Minor design improvements to the Transcoding tab
		Made True Motion smoother
		Assorted bugfixes
	Languages:
		Updated Catalan
		Updated English

1.2.0 - 2012-06-26

	General:
		Create thumbnails from 2 seconds into the video by default
		Fixed silent installation
		Updated MPlayer and MEncoder for Windows to SB35, which:
			Supports more colours in ASS/SSA subtitles
			Fixes memory leaks
			Starts faster
			Improves fonts
			Improves caching
			Improves multithreading stability
		Updated MPlayer and MEncoder for OS X to SB32
		Lots of code optimisations
		Made program restarts more reliable
		Fixed AviSynth ConvertFPS option
		Improved AviSynth frame-serving stability
	Renderers:
		Added support for DirecTV HR series (thanks, DeFlanko!)
		Added workaround for 2.0 384 kbits AC3 PS3 audio bug (PMS issue #230 & #1414)
		Improved support for Panasonic TVs
	Installer:
		Only offer to run AviSynth installer if it isn't already installed
	Languages:
		Updated Czech

1.1.1 - 2012-06-14

	General:
		Fixed memory buffer handling
		Added LPCM transcoding option for all audio tracks
		Added DTS HD-MA support up to 7.1 channels: DTS core remux, LPCM and AC3 transcoding
		Added Dolby TrueHD support up to 7.1 channels: LPCM (recommended) and AC3 (buggy for 7.1) transcoding
		Added support for more rare audio formats
		Updated documentation in UMS.conf
	Languages:
		Improved English settings labels
		Fixed spacing across all languages on the "Common transcode settings" page
		Improved Russian translations
		Removed outdated translations
		Fixed display of maximum transcode buffer size in 5 languages (ca, es, is, it, sv)
		Improved support for RTL languages

1.1.0 - 2012-06-09

	General:
		Made program restarts more reliable
		Fixed bug that occurred when resetting cache
		Made buffer display in megabytes instead of bytes
		Updated MediaInfo to 0.7.58
		Branding
		Fixed overscan compensation bug on some renderers (thanks to tMH for reporting the bug!)
		Improved OS X tray icon (thanks, glebb!)
		Added workaround for folder depth limits
		Use UMS_PROFILE instead of PMS_PROFILE
		Added support for audio that is 48Hz/24Hz
		Fixed settings folder permissions
	Renderers:
		Added Yamaha RX-V671 (thanks, adresd!)
		Added LG Smart TV Upgrader (600ST)
		Added OPPO BDP-83 (thanks, counsil!)
		Added OPPO BDP-93 (thanks, counsil!)
		Added Sony Bravia 5500 series image
		Added Sony Bravia EX series image
		Added Panasonic TV image
		Improved D-Link DSM-510 image
		Improved Sony Blu-ray Player image
		Improved Xbox 360 image
		Improved Philips Streamium support
		Fixed support for Samsung 2012 TVs (thanks, trooperryan!)
		Numerous small improvements
	AviSynth True Motion (InterFrame):
		Supports more video cards
		Improved stability
		Improved compatibility with AviSynth 2.6
	Languages:
		Made Status tab more consistent across languages
		Removed outdated translations
	Installer:
		Option to install AviSynth 2.6 MT
		Option to set custom memory limit

1.0.1 - 2012-06-03

	Fixed a bug where XBOX 360 couldn't see the server (thanks to cmonster and Secate for testing)
	Lots of language updates and fixes
	AviSynth support was broken for some languages
	Fixed an iPhoto bug
	More branding
	Code improvements

1.0.0 - 2012-05-31

	Renamed and rebranded to Universal Media Server
	Updated MPlayer and MEncoder to SB34
	Updated MediaInfo to 0.7.57
	Enabled automatic updating
	Fixed NPE when toggling HTTP Engine V2
	Fixed global custom MEncoder options
	Fixed startup for symlinked UMS.sh (thanks, Matthijs!)
	Added documentation to UMS.conf (thanks, Hagar!)
	Updated JNA to support multiarch directories on Linux
	Added GUI support for right-to-left languages
	Language updates:
		- Added Arabic
		- Updated Czech
		- Added Hebrew (thanks, zvi-yamin!)
		- Updated English
	Renderer updates:
		- Added D-link DSM-510 (thanks, glenrocks!)
		- Added AcePlayer app (thanks, md.versi!)
		- Fixed Samsung 2012 TVs timeout (thanks, troop!)
	Added option to select and force the default renderer
