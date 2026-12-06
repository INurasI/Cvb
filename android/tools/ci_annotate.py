#!/usr/bin/env python3
"""CI helper: turn Gradle output and JUnit XML failures into GitHub annotations.

Full job logs are not always downloadable, but annotations are readable through the
checks API, so failing test names and messages are echoed as ::error lines.
Usage: ci_annotate.py <gradle-log> <junit-xml-dir>
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

MAX_LINES = 60


def annotate(message):
    # Annotation messages must be on one line; escape the characters GitHub treats specially.
    text = message.replace('%', '%25').replace('\r', '%0D').replace('\n', '%0A')
    print('::error title=Android unit tests::' + text)


def main(argv):
    log_path = argv[1] if len(argv) > 1 else ''
    xml_dir = argv[2] if len(argv) > 2 else ''

    found = 0
    for path in sorted(glob.glob(os.path.join(xml_dir, 'TEST-*.xml'))):
        try:
            root = ET.parse(path).getroot()
        except ET.ParseError as e:
            annotate(f'Cannot parse {path}: {e}')
            continue
        for case in root.iter('testcase'):
            for kind in ('failure', 'error'):
                node = case.find(kind)
                if node is not None:
                    found += 1
                    name = f"{case.get('classname')}.{case.get('name')}"
                    body = (node.get('message') or '') + '\n' + (node.text or '')[:800]
                    annotate(f'{kind.upper()} {name}: {body.strip()}')

    if log_path and os.path.exists(log_path):
        keys = ('error:', 'FAILED', 'What went wrong', 'Execution failed', 'Could not', 'Exception')
        shown = 0
        with open(log_path, encoding='utf-8', errors='replace') as f:
            for line in f:
                line = line.rstrip()
                if any(k in line for k in keys):
                    annotate(line[:500])
                    shown += 1
                    if shown >= MAX_LINES:
                        break
        found += shown

    if found == 0:
        print('No failures found in the test reports or Gradle log.')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
