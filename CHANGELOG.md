# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Editor theme now defines the full Material 3 tonal and fixed color roles
  (light and dark) instead of falling back to the baseline scheme; pane rows
  are Material 3 surfaces, Settings stays in the app bar overflow menu, and
  the single-document tab bar and page-chip clutter are removed. Goldens
  and the ABI baseline were regenerated for the new surfaces.
