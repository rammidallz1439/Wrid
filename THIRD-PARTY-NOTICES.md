# Third-Party Notices

Wrid is an open-source novel-writing application.

The Wrid application source code is distributed under the Apache License, Version 2.0. Third-party libraries and runtime components included with Wrid remain subject to their respective licences.

This document identifies the principal third-party components included in the Wrid 1.0.0 Windows distribution.

## 1. Apache License 2.0

The following libraries are distributed under the Apache License, Version 2.0:

- Gson 2.12.1
- Apache PDFBox 3.0.4
- Apache FontBox 3.0.4
- Apache PDFBox IO 3.0.4
- Apache POI 5.4.1
- Apache POI OOXML 5.4.1
- Apache POI OOXML Lite 5.4.1
- Apache XMLBeans 5.3.0
- Apache Commons Codec 1.18.0
- Apache Commons Collections 4.4
- Apache Commons Compress 1.27.1
- Apache Commons IO 2.18.0
- Apache Commons Lang 3.16.0
- Apache Commons Logging 1.3.4
- Apache Commons Math 3.6.1
- Apache Log4j API 2.24.3
- SparseBitSet 1.3
- Error Prone Annotations 2.36.0

Licence: https://www.apache.org/licenses/LICENSE-2.0

Copyright and attribution information from the original dependency distributions must be retained.

## 2. MIT License

**jsoup 1.19.1**

jsoup is distributed under the MIT License.

Project: https://jsoup.org/

The original copyright and permission notice must be retained.

## 3. BSD License

**CurvesAPI 1.08**

CurvesAPI is distributed under a BSD-style licence.

Project: https://github.com/virtuald/curvesapi

The original copyright notice, licence conditions and disclaimer must be retained.

## 4. OpenJFX - JavaFX 25

Wrid uses the following OpenJFX components:

- JavaFX Base
- JavaFX Controls
- JavaFX Graphics
- JavaFX Media
- JavaFX Web
- JDK JSObject

OpenJFX is distributed under the GNU General Public License, version 2, with the Classpath Exception.

Licence information: https://openjdk.org/legal/gplv2+ce.html

Project: https://github.com/openjdk/jfx

### JavaFX Web and WebKit

The JavaFX Web component includes the native WebKit library, `jfxwebkit.dll`.

WebKit contains components covered by multiple licences. Its overarching licence is the GNU Lesser General Public License, version 2.1. Other portions are covered by the Mozilla Public License 2.0, Apache License 2.0, Unicode and BSD-style licences.

WebKit source repository:

https://github.com/openjdk/jfx

The GNU LGPL 2.1 licence text is included at [LICENSES/LGPL-2.1.txt](LICENSES/LGPL-2.1.txt). Additional information about the OpenJFX source snapshot, LGPL-covered components, and the requirements that must be verified for the Windows distribution is documented in [LGPL-2.1-DISTRIBUTION.md](LGPL-2.1-DISTRIBUTION.md).

The OpenJFX source snapshot is also provided as a separate asset on the Wrid 1.0.0 GitHub release. See the distribution document for its revision identifier and the important limitation that exact binary build provenance and the replacement/relinking workflow have not yet been independently verified.

## 5. Eclipse Temurin Runtime

The Wrid Windows installer bundles a reduced Java runtime generated using `jpackage`.

Runtime information:

- Distribution: Eclipse Temurin
- Java version: 25.0.5
- Build: 25.0.5+8
- Architecture: Windows x64

Eclipse Temurin and its included components are distributed under their respective open-source licences.

The original legal information supplied with the runtime is retained in its `runtime/legal` directory. These files contain the applicable licence texts, assembly exceptions and third-party notices for the bundled Java modules.

Project: https://adoptium.net/temurin/

## 6. Third-Party Licence Preservation

Wrid retains the original licence and notice information supplied with its third-party dependencies.

Where applicable, the original `META-INF/LICENSE`, `META-INF/NOTICE` and other copyright or attribution files must accompany redistributed libraries.

The runtime legal directory must also be preserved when distributing the bundled Java runtime.

This document is a summary of third-party components and does not replace the original licence texts or notices.

## 7. Disclaimer

Third-party software is provided by its respective authors and copyright holders under its applicable licence terms.

Wrid does not claim ownership of third-party libraries, runtime components or their associated intellectual property.