#!/usr/bin/env python3
"""Emit compiler diagnostics in small GitHub Actions annotations."""

import re
import sys
from pathlib import Path

log_path = Path(sys.argv[1])
lines = log_path.read_text(errors="replace").splitlines()
blocks = []
for index, line in enumerate(lines):
    if re.search(r": error:", line):
        block = [line]
        for following in lines[index + 1 : index + 6]:
            if re.search(r": error:", following) or following.startswith("> Task "):
                break
            block.append(following)
        blocks.append("\n".join(block))

text = "\n\n".join(blocks) or "No compiler error blocks found; see build log artifact."
chunks = [text[offset : offset + 3400] for offset in range(0, len(text), 3400)][:10]
for index, chunk in enumerate(chunks, 1):
    escaped = chunk.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
    print(f"::error title=Compilation diagnostics ({index}/{len(chunks)})::{escaped}")
