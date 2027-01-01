# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Semantic Search now processes options on a low priority thread

### Fixed

- Fixed search using an option's old text when it changed while the index was being built
- Fixed the index still being built after turning off Semantic Search

## [1.2.3] - 2027-01-01

### Added

- Added support for Minecraft 26.4

### Changed

- SmartSearch now requires OneConfig 1.12.1 or newer
- SmartSearch now requires Fabric Loader 0.19.5 or newer
- Made searches that cover both mods and options faster
- Shortened game startup by opening the search index in the background
- Reduced memory usage after the game has started

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

### Fixed

- Fixed a `.djl.ai` folder being created in the user's home folder
- Fixed the search index status still showing a model error after turning off Semantic Search
- Fixed 15 MB being left in the temp folder after every launch on Windows

## [1.2.2] - 2026-11-17

### Changed

- Mod results now show first in search
- SmartSearch now requires OneConfig 1.5.0 or newer

## [1.2.1] - 2026-10-13

### Fixed

- Fixed not recovering from corrupted files

## [1.2.0] - 2026-10-07

### Added

- Declared support for Ornithe on Minecraft 1.8.9
- Declared support for Minecraft 26.3

### Fixed

- Fixed not being able to search for "hurtcam" to get "BetterHurtCam" (and cases like it)
- Fixed multiple OneClient instances using the same database

## [1.1.0] - 2026-09-03

### Added

- Added support for embedding caches so the client doesn't need to generate all embeddings
- Downloads and syncs an embedding cache for OneClient mods, so all of these mods have embeddings that don't need to be computed again

## [1.0.0] - 2026-08-21

### Added

- Initial public release
