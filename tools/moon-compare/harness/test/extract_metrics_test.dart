import 'dart:convert';
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:moon_design/moon_design.dart';
import 'package:moon_tokens/moon_tokens.dart';

void main() {
  test('extrae métricas de referencia de moonref a JSON', () {
    // Busca la raíz del repo subiendo hasta encontrar docs/05-design-system/
    var dir = Directory.current;
    while (!Directory('${dir.path}/docs/05-design-system/evidencia').existsSync() &&
        dir.parent != null) {
      dir = dir.parent!;
    }
    final repoRoot = dir.path;
    final outDir = Directory('$repoRoot/docs/05-design-system/evidencia');
    if (!outDir.existsSync()) {
      outDir.create(recursive: true);
    }
    final outFile = File('${outDir.path}/moon-ref-metricas.json');

    final light = MoonTokens.light;
    final dark = MoonTokens.dark;

    final buffer = StringBuffer();
    buffer.writeln('{');
    buffer.writeln('  "_meta": {');
    buffer.writeln(
        '    "source": "moonref (moon_design 1.1.0 / moon_tokens 0.0.6)",');
    buffer.writeln('    "moon_design_commit": "177adb7",');
    buffer.writeln('    "moon_tokens_version": "0.0.6",');
    buffer.writeln(
        '    "generated_by": "tools/moonref/design/test/extract_metrics_test.dart"');
    buffer.writeln('  },');
    buffer.writeln('  "colors": {');
    buffer.writeln('    "light": ${_colorsJson(light.colors)},');
    buffer.writeln('    "dark": ${_colorsJson(dark.colors)}');
    buffer.writeln('  },');
    buffer.writeln('  "borders": {');
    buffer.writeln(
        '    "defaultBorderWidth": ${_d(light.borders.defaultBorderWidth)},');
    buffer.writeln(
        '    "activeBorderWidth": ${_d(light.borders.activeBorderWidth)},');
    buffer.writeln('    "radii": {');
    buffer.writeln(
        '      "interactiveXs": ${_d(_radiusValue(light.borders.interactiveXs))},');
    buffer.writeln(
        '      "interactiveSm": ${_d(_radiusValue(light.borders.interactiveSm))},');
    buffer.writeln(
        '      "interactiveMd": ${_d(_radiusValue(light.borders.interactiveMd))},');
    buffer.writeln(
        '      "surfaceXs": ${_d(_radiusValue(light.borders.surfaceXs))},');
    buffer.writeln(
        '      "surfaceSm": ${_d(_radiusValue(light.borders.surfaceSm))},');
    buffer.writeln(
        '      "surfaceMd": ${_d(_radiusValue(light.borders.surfaceMd))},');
    buffer.writeln(
        '      "surfaceLg": ${_d(_radiusValue(light.borders.surfaceLg))}');
    buffer.writeln('    }');
    buffer.writeln('  },');
    buffer.writeln('  "opacities": {');
    buffer.writeln('    "disabled": ${_d(light.opacities.disabled)}');
    buffer.writeln('  },');
    buffer.writeln('  "transitions": {');
    buffer.writeln(
        '    "defaultTransitionDurationMs": ${light.transitions.defaultTransitionDuration.inMilliseconds},');
    buffer.writeln(
        '    "defaultTransitionCurve": "${_curveName(light.transitions.defaultTransitionCurve)}"');
    buffer.writeln('  },');
    buffer.writeln('  "sizes": {');
    buffer.writeln('    "x6s": ${light.sizes.x6s},');
    buffer.writeln('    "x5s": ${light.sizes.x5s},');
    buffer.writeln('    "x4s": ${light.sizes.x4s},');
    buffer.writeln('    "x3s": ${light.sizes.x3s},');
    buffer.writeln('    "x2s": ${light.sizes.x2s},');
    buffer.writeln('    "xs": ${light.sizes.xs},');
    buffer.writeln('    "sm": ${light.sizes.sm},');
    buffer.writeln('    "md": ${light.sizes.md},');
    buffer.writeln('    "lg": ${light.sizes.lg},');
    buffer.writeln('    "xl": ${light.sizes.xl},');
    buffer.writeln('    "x2l": ${light.sizes.x2l}');
    buffer.writeln('  },');
    buffer.writeln('  "shadows": {');
    buffer.writeln('    "light": ${_mapJson(_shadowsJson(light.shadows))},');
    buffer.writeln('    "dark": ${_mapJson(_shadowsJson(dark.shadows))}');
    buffer.writeln('  },');
    buffer.writeln('  "widgets": {');
    final widgets = <String, Map<String, dynamic>>{};
    _addButtonSizes(light, widgets);
    _addChipSizes(light, widgets);
    _addTextInputSizes(light, widgets);
    _addSegmentedControlSizes(light, widgets);
    _addSwitchSizes(light, widgets);
    _addAccordionShadows(light, widgets);
    final keys = widgets.keys.toList()..sort();
    for (var i = 0; i < keys.length; i++) {
      final k = keys[i];
      buffer.writeln(
          '    "$k": ${_mapJson(widgets[k]!)}${i < keys.length - 1 ? "," : ""}');
    }
    buffer.writeln('  }');
    buffer.writeln('}');

    outFile.writeAsStringSync(buffer.toString());
    print('Generado: ${outFile.path}');

    // Validar que el JSON es parseable
    final decoded = jsonDecode(outFile.readAsStringSync()) as Map;
    if (decoded['_meta']['source'] == null ||
        decoded['colors']['light']['piccolo'] != '#FF5C33CF' ||
        decoded['shadows']['light']['sm'] == null) {
      throw StateError('JSON de moon-ref-metricas.json no es válido');
    }
  });
}

// ---------- Extractores específicos por tema ----------

void _addButtonSizes(MoonTokens t, Map<String, Map<String, dynamic>> out) {
  final theme = MoonButtonTheme(tokens: t);
  final sizes = <String, dynamic>{};
  ['xs', 'sm', 'md', 'lg', 'xl'].forEach((s) {
    final p = _buttonSizeProp(theme, s);
    sizes[s] = {
      'height': p.height,
      'gap': p.gap,
      'radius': _radiusValue(p.borderRadius),
      'paddingHorizontal': p.padding.horizontal,
      'paddingVertical': p.padding.vertical,
      'iconSizeValue': p.iconSizeValue,
    };
  });
  out['button'] = {'sizes': sizes};
}

dynamic _buttonSizeProp(MoonButtonTheme theme, String size) {
  switch (size) {
    case 'xs': return theme.sizes.xs;
    case 'sm': return theme.sizes.sm;
    case 'md': return theme.sizes.md;
    case 'lg': return theme.sizes.lg;
    case 'xl': return theme.sizes.xl;
  }
  throw ArgumentError('tamaño $size no válido para button');
}

void _addChipSizes(MoonTokens t, Map<String, Map<String, dynamic>> out) {
  final theme = MoonChipTheme(tokens: t);
  final sizes = <String, dynamic>{};
  ['sm', 'md'].forEach((s) {
    final p = _chipSizeProp(theme, s);
    sizes[s] = {
      'height': p.height,
      'gap': p.gap,
      'radius': _radiusValue(p.borderRadius),
      'iconSizeValue': p.iconSizeValue,
      'paddingHorizontal': p.padding.horizontal,
      'paddingVertical': p.padding.vertical,
    };
  });
  out['chip'] = {'sizes': sizes};
}

dynamic _chipSizeProp(MoonChipTheme theme, String size) {
  switch (size) {
    case 'sm': return theme.sizes.sm;
    case 'md': return theme.sizes.md;
  }
  throw ArgumentError('tamaño $size no válido para chip');
}

void _addTextInputSizes(MoonTokens t, Map<String, Map<String, dynamic>> out) {
  final theme = MoonTextInputTheme(tokens: t);
  final sizes = <String, dynamic>{};
  ['sm', 'md', 'lg', 'xl'].forEach((s) {
    final p = _textInputSizeProp(theme, s);
    sizes[s] = {
      'height': p.height,
      'gap': p.gap,
      'radius': _radiusValue(p.borderRadius),
      'iconSizeValue': p.iconSizeValue,
      'paddingHorizontal': p.padding.horizontal,
      'paddingVertical': p.padding.vertical,
    };
  });
  out['text_input'] = {'sizes': sizes};
}

dynamic _textInputSizeProp(MoonTextInputTheme theme, String size) {
  switch (size) {
    case 'sm': return theme.sizes.sm;
    case 'md': return theme.sizes.md;
    case 'lg': return theme.sizes.lg;
    case 'xl': return theme.sizes.xl;
  }
  throw ArgumentError('tamaño $size no válido para text_input');
}

void _addSegmentedControlSizes(
    MoonTokens t, Map<String, Map<String, dynamic>> out) {
  final theme = MoonSegmentedControlTheme(tokens: t);
  final sizes = <String, dynamic>{};
  ['sm', 'md'].forEach((s) {
    final p = _segmentedControlSizeProp(theme, s);
    sizes[s] = {
      'height': p.height,
      'gap': p.segmentGap,
      'radius': _radiusValue(p.segmentBorderRadius),
      'iconSizeValue': p.iconSizeValue,
      'paddingHorizontal': p.segmentPadding.horizontal,
      'paddingVertical': p.segmentPadding.vertical,
    };
  });
  out['segmented_control'] = {'sizes': sizes};
}

dynamic _segmentedControlSizeProp(
    MoonSegmentedControlTheme theme, String size) {
  switch (size) {
    case 'sm': return theme.sizes.sm;
    case 'md': return theme.sizes.md;
  }
  throw ArgumentError('tamaño $size no válido para segmented_control');
}

void _addSwitchSizes(MoonTokens t, Map<String, Map<String, dynamic>> out) {
  final theme = MoonSwitchTheme(tokens: t);
  final sizes = <String, dynamic>{};
  ['x2s', 'xs', 'sm'].forEach((s) {
    final p = _switchSizeProp(theme, s);
    sizes[s] = {
      'height': p.height,
      'width': p.width,
      'radius': p.thumbSizeValue.toDouble(), // thumbSizeValue como referencia
      'iconSizeValue': p.iconSizeValue,
      'paddingHorizontal': p.padding.horizontal,
      'paddingVertical': p.padding.vertical,
    };
  });
  out['switch'] = {'sizes': sizes};
}

dynamic _switchSizeProp(MoonSwitchTheme theme, String size) {
  switch (size) {
    case 'x2s': return theme.sizes.x2s;
    case 'xs': return theme.sizes.xs;
    case 'sm': return theme.sizes.sm;
  }
  throw ArgumentError('tamaño $size no válido para switch');
}

void _addAccordionShadows(
    MoonTokens t, Map<String, Map<String, dynamic>> out) {
  final theme = MoonAccordionTheme(tokens: t);
  out['accordion'] = {
    'shadows': _shadowListToJson(theme.shadows.shadows),
  };
}

// ---------- Utilidades compartidas ----------

List _shadowListToJson(List shadows) {
  final result = <Map<String, dynamic>>[];
  for (var i = 0; i < shadows.length; i++) {
    final sh = shadows[i];
    result.add({
      'blurRadius': sh.blurRadius,
      'spreadRadius': sh.spreadRadius,
      'offset': {'dx': sh.offset.dx, 'dy': sh.offset.dy},
      'color': _hex(sh.color),
    });
  }
  return result;
}

String _colorsJson(MoonColors c) {
  final b = StringBuffer('{');
  final fields = [
    'piccolo', 'hit', 'beerus', 'goku', 'gohan', 'bulma', 'trunks', 'goten',
    'popo', 'jiren', 'heles', 'zeno', 'krillin', 'krillin60', 'krillin10',
    'chichi', 'chichi60', 'chichi10', 'roshi', 'roshi60', 'roshi10', 'dodoria',
    'dodoria60', 'dodoria10', 'cell', 'cell60', 'cell10', 'raditz', 'raditz60',
    'raditz10', 'whis', 'whis60', 'whis10', 'frieza', 'frieza60', 'frieza10',
    'nappa', 'nappa60', 'nappa10', 'textPrimary', 'textSecondary', 'iconPrimary',
    'iconSecondary',
  ];
  for (var i = 0; i < fields.length; i++) {
    final f = fields[i];
    b.write('"$f": "${_hex(_colorOf(c, f))}"');
    if (i < fields.length - 1) b.write(',');
  }
  b.write('}');
  return b.toString();
}

dynamic _colorOf(MoonColors c, String name) {
  switch (name) {
    case 'piccolo': return c.piccolo;
    case 'hit': return c.hit;
    case 'beerus': return c.beerus;
    case 'goku': return c.goku;
    case 'gohan': return c.gohan;
    case 'bulma': return c.bulma;
    case 'trunks': return c.trunks;
    case 'goten': return c.goten;
    case 'popo': return c.popo;
    case 'jiren': return c.jiren;
    case 'heles': return c.heles;
    case 'zeno': return c.zeno;
    case 'krillin': return c.krillin;
    case 'krillin60': return c.krillin60;
    case 'krillin10': return c.krillin10;
    case 'chichi': return c.chichi;
    case 'chichi60': return c.chichi60;
    case 'chichi10': return c.chichi10;
    case 'roshi': return c.roshi;
    case 'roshi60': return c.roshi60;
    case 'roshi10': return c.roshi10;
    case 'dodoria': return c.dodoria;
    case 'dodoria60': return c.dodoria60;
    case 'dodoria10': return c.dodoria10;
    case 'cell': return c.cell;
    case 'cell60': return c.cell60;
    case 'cell10': return c.cell10;
    case 'raditz': return c.raditz;
    case 'raditz60': return c.raditz60;
    case 'raditz10': return c.raditz10;
    case 'whis': return c.whis;
    case 'whis60': return c.whis60;
    case 'whis10': return c.whis10;
    case 'frieza': return c.frieza;
    case 'frieza60': return c.frieza60;
    case 'frieza10': return c.frieza10;
    case 'nappa': return c.nappa;
    case 'nappa60': return c.nappa60;
    case 'nappa10': return c.nappa10;
    case 'textPrimary': return c.textPrimary;
    case 'textSecondary': return c.textSecondary;
    case 'iconPrimary': return c.iconPrimary;
    case 'iconSecondary': return c.iconSecondary;
    default: return null;
  }
}

String _hex(dynamic color) {
  if (color == null) return '#00000000';
  return '#${color.value.toRadixString(16).padLeft(8, '0').toUpperCase()}';
}

double _radiusValue(dynamic geometry) {
  try {
    return geometry.topLeft.x.toDouble();
  } catch (_) {
    return 0;
  }
}

String _d(double v) => v.toString();

String _curveName(dynamic curve) {
  return curve.toString();
}

Map<String, dynamic> _shadowsJson(MoonShadows s) {
  final b = <String, dynamic>{};
  final levels = ['sm', 'md', 'lg', 'xl'];
  for (var level in levels) {
    final shadows = _levelShadows(s, level);
    b[level] = _shadowListToJson(shadows);
  }
  return b;
}

List _levelShadows(MoonShadows s, String level) {
  switch (level) {
    case 'sm': return s.sm;
    case 'md': return s.md;
    case 'lg': return s.lg;
    case 'xl': return s.xl;
    default: return const [];
  }
}

String _mapJson(Map m) {
  if (m.isEmpty) return '{}';
  final b = StringBuffer('{');
  final keys = m.keys.toList()..sort();
  for (var i = 0; i < keys.length; i++) {
    final k = keys[i];
    final v = m[k];
    b.write('"$k": ');
    if (v is Map) {
      b.write(_mapJson(v));
    } else if (v is List) {
      b.write(_listJson(v));
    } else if (v is num) {
      b.write(v.toString());
    } else {
      b.write('"$v"');
    }
    if (i < keys.length - 1) b.write(',');
  }
  b.write('}');
  return b.toString();
}

String _listJson(List v) {
  final b = StringBuffer('[');
  for (var i = 0; i < v.length; i++) {
    final e = v[i];
    if (e is Map) {
      b.write(_mapJson(e));
    } else if (e is num) {
      b.write(e.toString());
    } else {
      b.write('"$e"');
    }
    if (i < v.length - 1) b.write(',');
  }
  b.write(']');
  return b.toString();
}
