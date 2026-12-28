# quiverguard-jni

JNI bridge between Quiver Guard (ClintBrowser's ad blocker) and
[adblock-rust](https://github.com/brave/adblock-rust), pinned to `=0.13.7`.

Kotlin interacts with this library through
`com.jhaiian.clint.quiver.engine.QuiverGuardNative`; see that file and
`QuiverGuardEngine.kt` for the Kotlin-side API.

## Why this exists as a separate crate

`adblock-rust` performs all filter parsing, rule compilation, request matching,
cosmetic filtering, scriptlet injection, and redirect resource handling.
Everything on the Kotlin side (`QuiverGuardEngine`,
`QuiverGuardWebIntegration`, `QuiverGuardCompiler`, etc.) simply drives the
engine over JNI.

Because `adblock-rust` is a native Rust library, exposing it as a `cdylib`
provides the standard FFI boundary that the Android JVM can load through JNI.

## Building

Gradle builds this crate with every app build. `app/build.gradle.kts`
registers a `cargoNdkBuild<Variant>` task per variant that runs

```sh
cargo ndk --platform 26 -o <generated jniLibs dir> -t <abi>... build --release
```

with `ANDROID_NDK_HOME` set to the NDK Gradle uses for the C++ library
(`27.2.12479018`), and adds its output to the variant's `jniLibs`. The ABIs
follow the app's splits, so `-PonlyAbi=arm64-v8a` builds only that one. The
task is cacheable: its inputs are `src/`, `Cargo.toml` and `Cargo.lock`, so
Gradle reuses its output when none of them changed, and Cargo keeps its own
incremental build in `target/`.

To build the app locally you need Rust stable, the Android targets and
[cargo-ndk](https://github.com/bbqsrc/cargo-ndk). Gradle looks for `cargo` on
`PATH` and in `$CARGO_HOME/bin` (`~/.cargo/bin` by default):

```sh
cargo install cargo-ndk
rustup target add \
    aarch64-linux-android \
    armv7-linux-androideabi \
    i686-linux-android \
    x86_64-linux-android
```

CI installs all of this in `.github/actions/native-cache`, which also restores
`~/.cargo` and `target/` with `Swatinem/rust-cache`.

## List preprocessing (`src/list_preparser.rs`)

adblock-rust parses filter text line by line and knows nothing about uBlock
Origin's preprocessor directives, hosts-file entries or plain hostname
filters. Every list goes through `list_preparser::prepare` before it reaches
`FilterSet::add_filter_list`, which mirrors uBO's own parser
(`src/js/static-filtering-parser.js`):

- `!#if`, `!#else` and `!#endif` blocks are evaluated with uBO's token table
  and expression rules, for the environment `ext_ublock` + `env_chromium` +
  `env_mobile`. Blocks for Firefox, Safari, uBO Lite, MV3, desktop and
  `!#if false` are dropped, unknown `cap_*` tokens evaluate to false, and
  blocks with an expression uBO cannot evaluate are kept.
- Hosts-file entries (`0.0.0.0 example.com`, `127.0.0.1 a.com b.com # note`)
  become `||example.com^`. Entries for `localhost`, `broadcasthost`, `local`
  and `ip6-*` are dropped. This works per line, so mixed lists keep both kinds
  of rules.
- A line that is only a hostname (`example.com`) becomes `||example.com^`,
  as in uBO.
- Comments, blank lines and a leading byte order mark are stripped.

`!#include` is not expanded. The `.min.txt` builds of uAssets that Quiver
Guard downloads already have their includes merged in.

## Scriptlet injection

uBO's scriptlet helpers (`safe-self.fn`, `generate-content.fn`,
`prevent-xhr.fn`) read a `scriptletGlobals` object that uBO's own injector
declares. adblock-rust doesn't declare it, and it wraps every scriptlet call in
`try { } catch`, so without it most scriptlets fail silently. `scriptlet_script`
wraps the assembled scriptlets in an IIFE that declares
`const scriptletGlobals = {};`, the same way Brave does.

## Bundled resources (`src/bundled_resources.rs`)

`adblock-rust` does not ship uBlock Origin's redirect resources
(`$redirect=noopjs`, etc.) or scriptlets (`##+js(...)`). Instead, it expects
applications to register them with `Engine::use_resources()`.

`src/bundled_resources.rs` is generated directly from a uBlock Origin source
checkout using `tools/generate_resources.py`, which:

1. Executes `tools/extract-redirects.mjs` under Node to import uBO's
   `src/js/redirect-resources.js` registry and read every referenced redirect
   resource.
2. Executes `tools/extract-scriptlets.mjs` under Node to import uBO's
   `src/js/resources/scriptlets.js` module graph and serialize each registered
   scriptlet using `fn.toString()`, ensuring the generated source exactly
   matches upstream.
3. Generates `src/bundled_resources.rs` as a `Vec<Resource>`, using
   `MimeType::from_extension()` for redirect resources and the appropriate
   JavaScript MIME types for scriptlets and their dependencies.

To regenerate the bundled resources after updating uBlock Origin:

```sh
python3 tools/generate_resources.py /path/to/uBlock-Origin-checkout
```

The script only requires `node` on your `PATH` and a normal uBlock Origin source
checkout.

The committed file was generated from uBlock Origin **1.77.4** (49 redirect
resources, 153 scriptlet resources).

## Version pin

The `adblock` crate is pinned to exactly `0.13.7` rather than using a caret
version. The engine and resource APIs have changed between releases, so upgrades
should be performed deliberately and verified against `src/lib.rs` instead of
being picked up automatically.

### Upstream changes since the last pin (0.13.3 -> 0.13.7)

- The public API used by `src/lib.rs` (`Engine`, `FilterSet`, `ParseOptions`,
  `Request`, `Resource`, `PermissionMask`, `DeserializationError`) is
  unchanged.
- The DAT format moved from v6 to v9 and now records the crate version in its
  header. `deserialize()` skips FlatBuffer verification when the file was
  written by the same crate version, so loading a compiled engine at startup
  is faster. Engines compiled by the previous pin fail with
  `DeserializationError::VersionMismatch` (`-1` from `nativeLoadEngine`), and
  the app rebuilds them in the background from the downloaded lists.
- `Request` now also carries `hostname_hashes`, and the `url` dependency was
  dropped. Neither needs a change here.
- The crate is now on Rust edition 2024 and uses let chains, so building it
  needs stable Rust 1.88 or newer. CI installs the latest stable.

`Cargo.lock` is committed and is an input of the Gradle task. After changing a
dependency in `Cargo.toml`, update it with `cargo update -p <crate>` and commit
it with the change.
