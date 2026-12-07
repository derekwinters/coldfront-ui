# Changelog

## [0.6.0](https://github.com/derekwinters/coldfront-ui/compare/v0.5.0...v0.6.0) (2026-12-07)


### Features

* add a grid layout ([#92](https://github.com/derekwinters/coldfront-ui/issues/92)) ([e1bc612](https://github.com/derekwinters/coldfront-ui/commit/e1bc612565e8778ce645c7bfecdaaa6f8c4673b2))
* add a navigation rail for wide screens ([#90](https://github.com/derekwinters/coldfront-ui/issues/90)) ([04c18dc](https://github.com/derekwinters/coldfront-ui/commit/04c18dcab824142323674562e980b6cbc4e1529e))
* add a slider ([#93](https://github.com/derekwinters/coldfront-ui/issues/93)) ([d03fa46](https://github.com/derekwinters/coldfront-ui/commit/d03fa469586c7f66f9ec515cbf723877492b93f9))
* add a status banner and a selected card ([#89](https://github.com/derekwinters/coldfront-ui/issues/89)) ([fd5a893](https://github.com/derekwinters/coldfront-ui/commit/fd5a893a295b3568ac1acddb0704e8444f748fe1))
* add pull to refresh to the list layout ([#94](https://github.com/derekwinters/coldfront-ui/issues/94)) ([324f0cd](https://github.com/derekwinters/coldfront-ui/commit/324f0cda461363c3f1298b14609dc22b92c12678))
* add tabs ([#91](https://github.com/derekwinters/coldfront-ui/issues/91)) ([020cd38](https://github.com/derekwinters/coldfront-ui/commit/020cd38637fb4f6e73ffadd2d956d71f84ae8075))
* let the screen header hold an overline and up to three actions ([#88](https://github.com/derekwinters/coldfront-ui/issues/88)) ([bc4645a](https://github.com/derekwinters/coldfront-ui/commit/bc4645a8a1adea749c43a7cfbd3a0d3bddf65e10))


### Documentation

* add an adoption guide for roadtrip-android ([#79](https://github.com/derekwinters/coldfront-ui/issues/79)) ([ab7b5ba](https://github.com/derekwinters/coldfront-ui/commit/ab7b5baab152b71f619c4b125b96c21f19dbae89))

## [0.5.0](https://github.com/derekwinters/coldfront-ui/compare/v0.4.0...v0.5.0) (2026-12-02)


### Features

* add a curated set of user-selectable palettes ([#76](https://github.com/derekwinters/coldfront-ui/issues/76)) ([a24bfc7](https://github.com/derekwinters/coldfront-ui/commit/a24bfc7bfe4aa8273d8ea0b8a7258643fc052a56))

## [0.4.0](https://github.com/derekwinters/coldfront-ui/compare/v0.3.0...v0.4.0) (2026-12-02)


### ⚠ BREAKING CHANGES

* ColdfrontBrand, ChoresPalette and the per-brand web exports are removed; use ColdfrontTheme(accent = ColdfrontAccent.X) and ./colors.css with data-accent.

### Features

* replace the per-app brand palettes with one shared theme and optional accents ([#73](https://github.com/derekwinters/coldfront-ui/issues/73)) ([ae7d1bf](https://github.com/derekwinters/coldfront-ui/commit/ae7d1bf9f91cd5d153e67d3bba05c63d3bd4ff19))

## [0.3.0](https://github.com/derekwinters/coldfront-ui/compare/v0.2.0...v0.3.0) (2026-12-01)


### Features

* add a borderless TextButton ([#63](https://github.com/derekwinters/coldfront-ui/issues/63)) ([efe588e](https://github.com/derekwinters/coldfront-ui/commit/efe588ec64db7d3187f8e65598ac547ee0dfb0f5))
* add a bottom navigation bar with badges ([#69](https://github.com/derekwinters/coldfront-ui/issues/69)) ([e3c4b64](https://github.com/derekwinters/coldfront-ui/commit/e3c4b64cdb685d463348ae48370e60b30952ccc3))
* add a checkbox and radio buttons ([#65](https://github.com/derekwinters/coldfront-ui/issues/65)) ([16ffb21](https://github.com/derekwinters/coldfront-ui/commit/16ffb2179e34a7fd73f3f48477205619e0ea9f5b))
* add a divider and a card surface ([#66](https://github.com/derekwinters/coldfront-ui/issues/66)) ([ab0f8e1](https://github.com/derekwinters/coldfront-ui/commit/ab0f8e1be2f7a99e97fcc948bf6c9a222c90af69))
* add a dropdown menu and a select field ([#68](https://github.com/derekwinters/coldfront-ui/issues/68)) ([7a291ad](https://github.com/derekwinters/coldfront-ui/commit/7a291ad9abb8788d51c4d843b3480e4e4b37fb5b))
* add a progress bar and a loading spinner ([#67](https://github.com/derekwinters/coldfront-ui/issues/67)) ([c7522b0](https://github.com/derekwinters/coldfront-ui/commit/c7522b04c73144ed2f525a2bf5ad46eb3fac5382))
* add date and time pickers ([#70](https://github.com/derekwinters/coldfront-ui/issues/70)) ([0423f02](https://github.com/derekwinters/coldfront-ui/commit/0423f02e7978d2d4c887b724a5dafc2e156d79d8))

## [0.2.0](https://github.com/derekwinters/coldfront-ui/compare/v0.1.0...v0.2.0) (2026-12-01)


### Features

* add a free-text field ([#44](https://github.com/derekwinters/coldfront-ui/issues/44)) ([64659cb](https://github.com/derekwinters/coldfront-ui/commit/64659cbc553592d10ffe03897b79d0a401f8cc8e))
* generate chores' non-colour Kotlin constants as ChoresTokens ([#52](https://github.com/derekwinters/coldfront-ui/issues/52)) ([e0c4ed0](https://github.com/derekwinters/coldfront-ui/commit/e0c4ed0e00472ccb86cb4162ecec3215480ee204))
* let the progress ring draw its arc in recovery or neutral ([#45](https://github.com/derekwinters/coldfront-ui/issues/45)) ([13c6ad4](https://github.com/derekwinters/coldfront-ui/commit/13c6ad459c1ae27f8e5884fac76a94c5de572399))


### Fixes

* bring chores' web destructive red to 4.5:1 ([#51](https://github.com/derekwinters/coldfront-ui/issues/51)) ([4f29796](https://github.com/derekwinters/coldfront-ui/commit/4f297960be6f30dee7f5652bdbf701480df2f642))
* bring destructive buttons to 4.5:1 contrast in every preset ([#41](https://github.com/derekwinters/coldfront-ui/issues/41)) ([f56ac09](https://github.com/derekwinters/coldfront-ui/commit/f56ac095a931dd6933ddfe52c5b0f4b8c300d6a9))
* bring the light recovery arc to 3:1 on the progress ring's track ([#50](https://github.com/derekwinters/coldfront-ui/issues/50)) ([83a9edb](https://github.com/derekwinters/coldfront-ui/commit/83a9edb2e638e5b176e2606ef79f93e729f5914a))
* draw the progress ring at the size it is given ([#49](https://github.com/derekwinters/coldfront-ui/issues/49)) ([e51ee88](https://github.com/derekwinters/coldfront-ui/commit/e51ee880d2e5d3ba14451342e0d3dbac4133137f))
* give inputs inside a dialog a visible field ([#43](https://github.com/derekwinters/coldfront-ui/issues/43)) ([8561e95](https://github.com/derekwinters/coldfront-ui/commit/8561e956087890f3aacd0a915f6bd439ae4d10cd))
* keep the npm tarball URL's version current on release ([#55](https://github.com/derekwinters/coldfront-ui/issues/55)) ([ccb696a](https://github.com/derekwinters/coldfront-ui/commit/ccb696a9ae4e1da01be33a1d08cd543299b55190))
* stop the npm package warning on Node 20 ([#48](https://github.com/derekwinters/coldfront-ui/issues/48)) ([7946e6d](https://github.com/derekwinters/coldfront-ui/commit/7946e6d9c3ebd489cf54573e3030040cbed895af))


### Documentation

* publish the documentation site with the screenshot gallery ([#33](https://github.com/derekwinters/coldfront-ui/issues/33)) ([2618833](https://github.com/derekwinters/coldfront-ui/commit/2618833a478ee29f1ad257bbf3b4d809d3c74f87))
* write an adoption guide for each app ([#35](https://github.com/derekwinters/coldfront-ui/issues/35)) ([fe865e9](https://github.com/derekwinters/coldfront-ui/commit/fe865e94f06819093f9637f00ede1a8914ccadd2))

## 0.1.0 (2026-12-01)


### Features

* add buttons and icon buttons ([#26](https://github.com/derekwinters/coldfront-ui/issues/26)) ([7fa034a](https://github.com/derekwinters/coldfront-ui/commit/7fa034ab551600a17e075a0c1387cff36d37bb1e))
* add color roles, brand themes and ColdfrontTheme ([#22](https://github.com/derekwinters/coldfront-ui/issues/22)) ([c8554ea](https://github.com/derekwinters/coldfront-ui/commit/c8554ead02f851d7e0bfe3fea3ffe1d01ad19d72))
* add dialog, undo bar and progress ring ([#29](https://github.com/derekwinters/coldfront-ui/issues/29)) ([bf0e41e](https://github.com/derekwinters/coldfront-ui/commit/bf0e41e0ccbf3041bef43db521177872870bbed3))
* add input components ([#27](https://github.com/derekwinters/coldfront-ui/issues/27)) ([c7b7c4d](https://github.com/derekwinters/coldfront-ui/commit/c7b7c4d930c582ec75904358469e5e35735ea8fb))
* add screen structure components ([#28](https://github.com/derekwinters/coldfront-ui/issues/28)) ([d9af000](https://github.com/derekwinters/coldfront-ui/commit/d9af000028548afb015acfa4ce89242d4f2cf72e))
* add text and numeric typography ([#23](https://github.com/derekwinters/coldfront-ui/issues/23)) ([0687a36](https://github.com/derekwinters/coldfront-ui/commit/0687a362ad29065d2eda8c98a0b6dce33ee8beda))
* add the Android library build with coverage and screenshot gates ([#19](https://github.com/derekwinters/coldfront-ui/issues/19)) ([c02a201](https://github.com/derekwinters/coldfront-ui/commit/c02a20144dff441a74ea0f8c54b588a627e62171))
* add the shared token source with web and Kotlin outputs ([#21](https://github.com/derekwinters/coldfront-ui/issues/21)) ([c038ded](https://github.com/derekwinters/coldfront-ui/commit/c038ded4baa49b62708bf738e96b16aa99293f96))
* publish the Maven and npm packages on release ([#32](https://github.com/derekwinters/coldfront-ui/issues/32)) ([1c1b112](https://github.com/derekwinters/coldfront-ui/commit/1c1b112c246fab826253023b9c89a54de515efc8))
