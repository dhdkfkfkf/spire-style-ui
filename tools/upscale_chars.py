import json, os, subprocess, sys
from PIL import Image
PY_EXE = r"E:/ComfyUI/python_embeded/python.exe"
UP = r"E:/ComfyUI/zimage_upscale.py"
SRC = r"docs/proposal/assets"
OUT = r"src/main/resources/spire-style-mainmenu"
subjects = ["claude","deepseek","gemini","glm","kimi","qwen"]
jobs = []
for s in subjects:
    jobs.append((f"char-{s}.png", (1102,2040)))
    jobs.append((f"char-{s}-red.png", (1102,2040)))
    jobs.append((f"char-{s}-q.png", (360,448)))
for name, size in jobs:
    src = os.path.join(SRC, name)
    out = os.path.join(OUT, name)
    if not os.path.exists(src):
        print("MISSING", src, flush=True); continue
    r = subprocess.run([PY_EXE, "-I", UP, "--image", os.path.abspath(src)],
                       capture_output=True, text=True, timeout=300)
    txt = r.stdout.strip()
    try:
        data = json.loads(txt[txt.rindex("{"):])
        up = data["base_images"][0]
    except Exception:
        print("FAIL", name, r.stdout[-300:], r.stderr[-300:], flush=True); continue
    src_im = Image.open(src).convert("RGBA")
    rgb = Image.open(up).convert("RGB").resize(size, Image.LANCZOS)
    alpha = src_im.split()[3].resize(size, Image.LANCZOS)
    rgb = rgb.convert("RGBA"); rgb.putalpha(alpha)
    rgb.save(out, optimize=True)
    print("OK", name, rgb.size, flush=True)
print("DONE", flush=True)
