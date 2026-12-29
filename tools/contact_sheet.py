"""Stacks the frames filmed by DancePreviewTest: contact_sheet.py <screenshot dir> <out dir> [dance ...]"""
import sys
from collections import defaultdict
from pathlib import Path

from PIL import Image, ImageDraw

source, out, wanted = Path(sys.argv[1]), Path(sys.argv[2]), sys.argv[3:]
out.mkdir(parents=True, exist_ok=True)
groups = defaultdict(list)
for file in sorted(source.glob("*_[0-9][0-9].png")):
    groups[file.stem[:-3]].append(file)

for name, files in groups.items():
    if wanted and name not in wanted:
        continue
    frames = [Image.open(f).convert("RGB") for f in files]
    width, height = frames[0].size
    columns = 3 if len(frames) > 4 else 2
    rows = -(-len(frames) // columns)
    sheet = Image.new("RGB", (width * columns, height * rows))
    for i, frame in enumerate(frames):
        # Top to bottom, then the next column
        x, y = i // rows * width, i % rows * height
        sheet.paste(frame, (x, y))
        ImageDraw.Draw(sheet).text((x + 6, y + 6), f"{name} {i}", fill="white")
    sheet.save(out / f"{name}.png")
    frames[0].save(out / f"{name}.gif", save_all=True, append_images=frames[1:], duration=150, loop=0)
