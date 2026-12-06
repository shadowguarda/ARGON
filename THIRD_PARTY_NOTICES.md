# Third-Party Notices and Attribution

ARGON is licensed under the **GNU Affero General Public License v3.0 (AGPL-3.0)** (see `LICENSE`).
ARGON gratefully acknowledges and attributes the open-source projects whose architectural patterns and modules informed or were integrated into ARGON:

---

## 1. Supernova Launcher
- **Repository:** `https://github.com/tanujnotes/Supernova`
- **Author:** `@tanujnotes`
- **License:** GNU Affero General Public License v3.0 (AGPL-3.0)
- **Attribution:** Inspired and informed ARGON's `AppWidgetHost` lifecycle handling, inline `Calculator` expression evaluator, solar-time dark mode scheduling, gesture action taxonomy, and DataStore-backed unified configuration architecture.

## 2. Omalauncher
- **Repository:** `https://github.com/omacom-io/omalauncher` (Copyright (c) 2026 Simon Schubert and contributors)
- **License:** MIT License
- **Attribution:** Informed ARGON's accent-folding multi-tier `ArgonSearchEngine`, `LauncherApps` multi-profile enumeration, ADW/Nova `appfilter.xml` icon pack loader, AccessibilityService screen-lock integration, and pure Jetpack Compose launcher architecture.

> MIT License Notice (Omalauncher):
> Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:
> The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.
> THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.

## 3. Drawer
- **Repository:** `https://github.com/EnderDragonEP/Drawer`
- **License:** No open-source license declared in repository.
- **Note:** **No source code was copied from Drawer.** ARGON independently implements general UX concepts (offline app categorization, A–Z index strip, bottom-anchored search bar, thumb-reachability spacing, and Liquid Glass visual hierarchy) in original Kotlin and Jetpack Compose.

## 4. AndroidX, Jetpack Compose & Kotlin
- **License:** Apache License 2.0
- Libraries: `androidx.core`, `androidx.activity:activity-compose`, `androidx.compose.*`, `androidx.lifecycle.*`, `androidx.datastore:datastore-preferences`, `androidx.palette:palette-ktx`, `kotlinx-coroutines`, `kotlinx-serialization`.
