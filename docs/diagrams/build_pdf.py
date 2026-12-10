import glob
import os
import subprocess

SVG = "/downloads/diagrams/svg"
OUT = "/downloads/diagrams/CarWash_Diagrams_AR.pdf"
HTML = "/tmp/diagrams.html"

files = sorted(glob.glob(os.path.join(SVG, "*.svg")))
assert len(files) == 8, files

parts = []
for f in files:
    parts.append('<div class="page"><img src="file://%s"></div>' % f)

html = """<!DOCTYPE html><html><head><meta charset="utf-8"><style>
@page { size: 1191pt 842pt; margin: 0; }
html, body { margin: 0; padding: 0; background: #fff; }
.page { width: 1191pt; height: 842pt; overflow: hidden; page-break-after: always;
        break-after: page; }
.page:last-child { page-break-after: auto; break-after: auto; }
img { display: block; width: 1191pt; height: 842pt; }
</style></head><body>%s</body></html>""" % "".join(parts)

with open(HTML, "w", encoding="utf-8") as fh:
    fh.write(html)

subprocess.run(["google-chrome", "--headless=new", "--disable-gpu", "--no-sandbox",
                "--no-pdf-header-footer", "--print-to-pdf-no-header",
                "--print-to-pdf=" + OUT, "file://" + HTML],
               stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, check=True)
print(OUT, os.path.getsize(OUT))
