"""Construit un livre PDF à partir d'un fichier Markdown.

Usage : python build.py <source.md> <sortie.pdf>
Markdown -> HTML (python-markdown + pygments) -> PDF (Edge headless).
"""
import pathlib
import subprocess
import sys

import markdown
from pygments.formatters import HtmlFormatter

EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
HERE = pathlib.Path(__file__).parent

src = pathlib.Path(sys.argv[1]).resolve()
out = pathlib.Path(sys.argv[2]).resolve()

text = src.read_text(encoding="utf-8")
title = text.splitlines()[0].lstrip("% ").strip()
body_md = "\n".join(text.splitlines()[1:])

html_body = markdown.markdown(
    body_md,
    extensions=["fenced_code", "tables", "codehilite", "attr_list", "md_in_html", "sane_lists"],
    extension_configs={"codehilite": {"guess_lang": False, "css_class": "hl"}},
)

css = (HERE / "book.css").read_text(encoding="utf-8")
pyg = HtmlFormatter(style="friendly").get_style_defs(".hl")

html = f"""<!DOCTYPE html>
<html lang="fr"><head><meta charset="utf-8"><title>{title}</title>
<style>{css}\n{pyg}\n.hl {{ background: #f6f7f9; }}</style></head>
<body>{html_body}</body></html>"""

html_path = out.with_suffix(".html")
html_path.write_text(html, encoding="utf-8")
subprocess.run(
    [EDGE, "--headless=new", "--disable-gpu", "--no-pdf-header-footer",
     f"--print-to-pdf={out}", html_path.as_uri()],
    check=True, capture_output=True,
)
print("PDF :", out)
