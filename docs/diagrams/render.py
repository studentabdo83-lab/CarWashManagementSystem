import glob
import os
import subprocess
import sys

OUT = "/downloads/diagrams/svg"
files = sorted(glob.glob(os.path.join(OUT, "*.svg")))
only = sys.argv[1:]
for f in files:
    base = os.path.basename(f)
    num = base.split("-")[0]
    if only and num not in only:
        continue
    html = "/tmp/render_%s.html" % num
    with open(html, "w", encoding="utf-8") as fh:
        fh.write('<!DOCTYPE html><html><head><meta charset="utf-8"><style>'
                 'html,body{margin:0;padding:0;background:#fff}'
                 'img{display:block;width:1191px;height:842px}</style></head><body>'
                 '<img src="file://%s"></body></html>' % f)
    png = "/tmp/p%s.png" % num
    subprocess.run(["google-chrome", "--headless=new", "--disable-gpu", "--no-sandbox",
                    "--hide-scrollbars", "--window-size=1191,842",
                    "--screenshot=" + png, "file://" + html],
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, check=False)
    print(png, os.path.getsize(png))
