# Changelog

## 1.0.3

* Add an Expanded UI icon for the TriOS mod list.

## 1.0.2

* Expand only Intel and Command by default. Separate Cargo from trading and Command from Intel.
* Add individual JSON and LunaLib switches for Planets and extra Doctrine rows. Center the standard Planets list inside Intel and reserve space for logistics when centering expanded Cargo.
* Center native Colonies, Income, Doctrine and Custom Production content on wide Command screens. Balance the available space beside the logistics sidebar for expanded inventory and trading.
* Apply the Markets setting when opening a colony from Command and center the colony controls beside the sidebar.
* Reconnect independent screen toggles when another mod replaces a navigation listener. Preserve other mods' changes when restoring temporary panel limits.

## 1.0.1

* Added TriOS update checks and direct downloads through Version Checker metadata.

## 1.0.0

* Packaged the 0.2.0 runtime with only the manifest, JAR and configuration files. No gameplay or sizing changes.

## 0.2.0 — experimental

* Added height-based sizing during native Doctrine & blueprints selection, with a separate JSON switch.
* Extended tests for configuration limits, shared switches and competing row changes.

## 0.1.0 — experimental

* Added scaled campaign limits for RC10 with linked settings, JSON configuration, optional LunaLib switches and diagnostic logging.
* Added version and ownership checks, rollback, a standalone build and automated tests.
