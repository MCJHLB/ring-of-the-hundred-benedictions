import os, zipfile, sys

MOD = r"C:\Users\Admin\Desktop\Ring of the Hundred benedictions-1.0"
OUT = sys.argv[1] if len(sys.argv) > 1 else r"C:\Users\Admin\Desktop\Ring of the Hundred benedictions-1.1.jar"
if os.path.exists(OUT):
    os.remove(OUT)
count = 0
with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
    for root, dirs, files in os.walk(MOD):
        dirs[:] = [d for d in dirs if d not in (".vs", ".git", "__pycache__")]
        for f in files:
            if f.endswith((".pyc", ".log", ".lock")):
                continue
            full = os.path.join(root, f)
            rel = os.path.relpath(full, MOD).replace("\\", "/")
            z.write(full, rel)
            count += 1
print("entries", count, "size", round(os.path.getsize(OUT) / 1024 / 1024, 2), "MB", OUT)
