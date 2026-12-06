# LGPL 2.1 Distribution Information

This document explains the third-party LGPL-covered components identified in the Wrid 1.0.0 Windows distribution. It supplements, and does not replace, the licence texts and notices shipped with the relevant components.

## Component identification

Wrid uses OpenJFX 25, including the JavaFX Web module. The JavaFX Web module distribution contains the native WebKit runtime library `jfxwebkit.dll`. WebKit is a multi-licence project: individual portions are governed by their own licence terms. The applicable LGPL-covered WebKit portions are governed by GNU Lesser General Public License 2.1 (LGPL-2.1).

OpenJFX itself is separately distributed under GPLv2 with the Classpath Exception. See the OpenJFX legal information and the component-specific notices in the source tree:
- https://openjdk.org/legal/gplv2+ce.html
- https://github.com/openjdk/jfx

## Licence text

A copy of GNU LGPL 2.1 is provided in [LGPL-2.1.txt](LICENSES/LGPL-2.1.txt). The original licence is also available at:
https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html

## Corresponding source

The Wrid 1.0.0 release provides the OpenJFX source snapshot used for the JavaFX 25 / WebKit 620.1 line as a separate release asset:

- Archive: `OpenJFX-25-GA-source-9508696.zip`
- Source repository: https://github.com/openjdk/jfx
- Source revision: `95086967107bababfe5e34df4ca1f6c422cc515c`
- Revision date: 2025-09-10
- WebKit source version reported by that tree: 620.1.4

The archive is a source snapshot of the OpenJFX `jfx25` branch at the revision above. It is supplied to make the relevant source tree and its included legal materials available. This statement does not claim that the revision has been independently verified as the exact build input for every binary in the OpenJFX Maven artifacts. Build provenance must be confirmed before representing it as an exact corresponding-source match.

The OpenJFX source tree contains its build files, scripts, and component legal notices. Preserve those files when mirroring or redistributing the archive. The JavaFX Web JAR and native runtime binaries are obtained from the OpenJFX 25 Maven distribution.

## Wrid application source and build materials

Wrid's application source code and Gradle build files are available in this repository. The Windows installer is produced with Gradle's `jpackageApp` task. The repository's source and build instructions are provided so recipients can inspect and rebuild Wrid.

Repository:
https://github.com/rammidallz1439/Wrid

## User rights and relinking / replacement

LGPL 2.1 Section 6 requires more than publishing a library source archive. Depending on the distribution method relied upon, recipients must be able to modify the covered library for their own use and use a modified, interface-compatible library with the application; the applicable route may require the complete corresponding library source and the materials needed to relink the application, or a suitable shared-library mechanism that actually permits replacement at runtime. The distribution terms must also permit reverse engineering for debugging modifications to the LGPL-covered library.

Wrid is distributed as a Windows `jpackage` application image/installer containing a Java runtime and JavaFX components. Before claiming that the Section 6 requirements are fully met, the release process must verify and document all of the following against the exact installer being distributed:

1. The exact LGPL-covered binaries and versions present in the installed application.
2. That the supplied source archive is the complete corresponding source for those binaries, including any changes and the scripts/materials required by the applicable licence.
3. That a recipient can replace the LGPL-covered WebKit library with an interface-compatible modified build and run Wrid with that replacement, without a technical or contractual restriction preventing it.
4. That the distribution includes all required copyright notices, licence texts, and source/build materials.
5. That Wrid's distribution terms do not prohibit reverse engineering for debugging modifications to the LGPL-covered library.

Do not treat the presence of this document or the source archive alone as proof that these checks have passed. Until the exact Windows package and replacement workflow have been verified, the project should not state that LGPL Section 6 compliance has been conclusively established.

## Notices

See [THIRD-PARTY-NOTICES.md](../THIRD-PARTY-NOTICES.md) for the broader third-party component inventory. Keep original notices and licence files from the OpenJFX source tree and bundled Java runtime intact.
