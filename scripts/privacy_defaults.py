# SPDX-License-Identifier: GPL-3.0-only
"""Set privacy-conscious patch selection defaults without changing feature code.

These are patch-selection defaults, not a runtime network firewall. Keep all
patches individually selectable. Fail if a named patch cannot be located.
"""
import re
import sys
from pathlib import Path

root=Path(sys.argv[1])
off={
    "Web Clipboard",
    "FTP Server",
    "Auto unblock microphone",
    "Rambler Custom Endpoint",
    "Rambler app context",
    "Rambler cursor-aware editing",
    "Rambler Contact Names",
    "Rambler Productivity Tools",
    "Crash reporter (debug)",
    "Enter Key Tasker Event",
    "Snippets & Scripts",
    "Disable Play Services",
    "Remove Permissions",
    "Remove Google components",
    "Block App Hijacking",
}
found={name:0 for name in off}
for file in root.rglob("*.kt"):
    source=file.read_text()
    updated=source
    for name in sorted(off):
        # Only exact named patch declarations with a nearby explicit default.
        pattern=r'(^[ \t]*name\s*=\s*"'+re.escape(name)+r'"\s*,(?:(?!\n[ \t]*(?:val |name\s*=|\)\s*\{)).){0,1800}?\bdefault\s*=\s*)(true|false)\b'
        updated,n=re.subn(pattern,lambda m:m.group(1)+"false",updated,flags=re.MULTILINE|re.DOTALL)
        if n==0 and name in {"Rambler app context","Rambler cursor-aware editing"}:
            # These two upstream declarations use the implicit patch default.
            marker=r'(^[ \t]*name\s*=\s*"'+re.escape(name)+r'"\s*,)'
            updated,n=re.subn(marker,lambda m:m.group(1)+"\n    default = false,",updated,flags=re.MULTILINE)
        found[name]+=n
    if updated!=source:
        file.write_text(updated)
for name,n in sorted(found.items()):
    print(f"{name}: {'opt-in' if n==1 else 'not uniquely matched'} ({n})")
if any(n!=1 for n in found.values()):
    raise SystemExit("Default review incomplete; refusing to publish.")
