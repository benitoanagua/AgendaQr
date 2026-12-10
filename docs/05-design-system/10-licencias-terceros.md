# Licencias de terceros

Registro de licencias de recursos y dependencias que Agenda QR distribuye.

## Moon Design — licencia MIT (componentes y tokens; no iconos de producto)

- Fuentes: `moon_tokens` 0.0.6 y `moon_design` 1.1.0 (Yolo Group).
- Licencia: MIT.
- Uso vigente: tokens, geometría, componentes, sombras, movimiento y medidas. **Los iconos Moon fueron retirados del catálogo de producto**; no se permiten nuevas importaciones ni fallbacks.
- El aviso MIT de Moon se conserva por los componentes y tokens adaptados, no por iconografía de producto.

## Phosphor Icons — licencia MIT (catálogo único de producto)

- Fuente: `phosphor-icons/core` v2.0.8, SVG oficiales. Provenance por icono y versión se registran en el catálogo/generador de `core/ui` (ADR-0052).
- Uso: 37 glifos Phosphor distintos en `PhosphorProduct01IconVectors.kt`–`04.kt`, mapeados a 39 conceptos API de `AqIcons`, más Check/X Bold, Regular y Light en `PhosphorIconVectors.kt`.
- Fuente única de iconos de producto; sin fallback Moon ni otra familia.
- Avisos MIT en `androidApp/third-party-notices/THIRD_PARTY_LICENSES.txt` y copia iOS `iosApp/ThirdPartyNotices.txt`. El proyecto Xcode no está versionado: añadir el archivo al target Copy Bundle Resources y enlazarlo desde la superficie legal/about antes de publicar.

```text
MIT License

Copyright (c) 2023 Phosphor Icons

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## Inter 4.0 — SIL Open Font License 1.1

- Fuente: release 4.0 de <https://github.com/rsms/inter/releases/tag/v4.0>,
  paquete `Inter-4.0.zip`.
- Licencia: SIL Open Font License 1.1; texto íntegro en
  `core/ui/src/commonMain/composeResources/files/Inter-OFL.txt`.
- Uso: cuatro TTF estáticos (`inter_regular`, `inter_medium`,
  `inter_semi_bold`, `inter_bold`) empaquetados como recursos
  multiplataforma y cargados desde `AqTheme` para todos los roles
  tipográficos.
- Aviso incluido también en `androidApp/third-party-notices/` y empaquetado
  como asset Android. La distribución de avisos en iOS no está verificada.

## JetBrains Mono — SIL Open Font License 1.1

- Fuente: release del proyecto JetBrains Mono
  (<https://github.com/JetBrains/JetBrains-Mono>), TTF estático Regular.
- Licencia: SIL Open Font License 1.1; texto íntegro en
  `core/ui/src/commonMain/composeResources/files/JetBrainsMono-OFL.txt`.
- Uso: un TTF estático (`jetbrains_mono_regular`) empaquetado como recurso
  multiplataforma y cargado desde `AqTheme` para los roles tipográficos
  mono (`AqType.Mono`, `AqType.MonoAmount`) usados en importes y badges.
- Solo se registra el corte Regular; los pesos mayores se resuelven con
  sintética del runtime. No se descargaron cortes adicionales por falta de
  conectividad durante la implementación.
- Aviso incluido también en `androidApp/third-party-notices/` y
  `iosApp/ThirdPartyNotices.txt`.

```text
Copyright (c) 2016 The Inter Project Authors (https://github.com/rsms/inter)

This Font Software is licensed under the SIL Open Font License, Version 1.1.
This license is copied below, and is also available with a FAQ at:
http://scripts.sil.org/OFL

-----------------------------------------------------------
SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007
-----------------------------------------------------------

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide
development of collaborative font projects, to support the font creation
efforts of academic and linguistic communities, and to provide a free and
open framework in which fonts may be shared and improved in partnership
with others.

The OFL allows the licensed fonts to be used, studied, modified and
redistributed freely as long as they are not sold by themselves. The
fonts, including any derivative works, can be bundled, embedded,
redistributed and/or sold with any software provided that any reserved
names are not used by derivative works. The fonts and derivatives,
however, cannot be released under any other type of license. The
requirement for fonts to remain under this license does not apply
to any document created using the fonts or their derivatives.

DEFINITIONS
"Font Software" refers to the set of files released by the Copyright
Holder(s) under this license and clearly marked as such. This may
include source files, build scripts and documentation.

"Reserved Font Name" refers to any names specified as such after the
copyright statement(s).

"Original Version" refers to the collection of Font Software components as
distributed by the Copyright Holder(s).

"Modified Version" refers to any derivative made by adding to, deleting,
or substituting -- in part or in whole -- any of the components of the
Original Version, by changing formats or by porting the Font Software to a
new environment.

"Author" refers to any designer, engineer, programmer, technical
writer or other person who contributed to the Font Software.

PERMISSION AND CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining
a copy of the Font Software, to use, study, copy, merge, embed, modify,
redistribute, and sell modified and unmodified copies of the Font
Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components,
in Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled,
redistributed and/or sold with any software, provided that each copy
contains the above copyright notice and this license. These can be
included either as stand-alone text files, human-readable headers or
in the appropriate machine-readable metadata fields within text or
binary files as long as those fields can be easily viewed by the user.

3) No Modified Version of the Font Software may use the Reserved Font
Name(s) unless explicit written permission is granted by the corresponding
Copyright Holder. This restriction only applies to the primary font name as
presented to the users.

4) The name(s) of the Copyright Holder(s) or the Author(s) of the Font
Software shall not be used to promote, endorse or advertise any
Modified Version, except to acknowledge the contribution(s) of the
Copyright Holder(s) and the Author(s) or with their explicit written
permission.

5) The Font Software, modified or unmodified, in part or in whole,
must be distributed entirely under this license, and must not be
distributed under any other license. The requirement for fonts to
remain under this license does not apply to any document created
using the Font Software.

TERMINATION
This license becomes null and void if any of the above conditions are
not met.

DISCLAIMER
THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF
MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT
OF COPYRIGHT, PATENT, TRADEMARK, OR OTHER RIGHT. IN NO EVENT SHALL THE
COPYRIGHT HOLDER BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
INCLUDING ANY GENERAL, SPECIAL, INDIRECT, INCIDENTAL, OR CONSEQUENTIAL
DAMAGES, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
FROM, OUT OF THE USE OR INABILITY TO USE THE FONT SOFTWARE OR FROM
OTHER DEALINGS IN THE FONT SOFTWARE.
```

## Origen y atribución del Design System

Los valores iniciales de color, geometría y movimiento del Design System derivan de Moon Design (MIT © Yolo Group; `moon_tokens` 0.0.6 y `moon_design` 1.1.0). Moon fue la fuente de referencia durante el port inicial a Kotlin/Compose, pero el Design System de Agenda QR es hoy un sistema propio e independiente (spec-first, `docs/05-design-system/`), cuya única autoridad es la spec y no Moon.

El archivo Figma «Moon Design System v1» se usó como referencia para los componentes Select, Combobox, Pagination, Sidebar y Leaderboard (que no tienen widget en `moon_design` 1.1.0); su uso fue exclusivamente como referencia visual, sin afirmar derechos sobre dicho archivo.

Los iconos de producto provienen exclusivamente de Phosphor Icons (`@phosphor-icons/core` v2.0.8, MIT). La tipografía es Inter 4.0 (SIL OFL 1.1).

El aviso MIT de Moon se conserva mientras existan valores derivados (colores, medidas, sombras, movimiento), tal como exige la atribución de la licencia. Esta sección no constituye una afirmación de derechos de propiedad intelectual sobre Moon ni sobre el Design System de Agenda QR.
