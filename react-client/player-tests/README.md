# Video.js migration regression tests

These Chromium tests mount the actual UMS player and remote-control provider,
using Playwright routes to mock the UMS API. They require no Java server.

Run from `react-client`:

```sh
npm ci
npx playwright install chromium
npm run test:player-migration
```

Set `PLAYWRIGHT_CHROMIUM_EXECUTABLE` to use an existing compatible Chromium.
The WebM and HLS fixtures contain only generated constant-color video and silence.
The HLS fixtures use MPEG-TS transport streams and intentionally exercise a
manifest URL without a file extension, as in the UMS player API.

These are isolated browser regressions, not a replacement for the existing UMS
server integration tests. In particular, also manually verify native HLS in Safari,
live streams, subtitle rendering (including size and color) and fullscreen.
