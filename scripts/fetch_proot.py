"""Ambil PRoot arm64 dari repositori resmi Termux ke jniLibs (dijalankan di CI)."""
import hashlib, pathlib, shutil, subprocess, tempfile, urllib.request

REPO = "https://packages.termux.dev/apt/termux-main/"
get = lambda p: urllib.request.urlopen(REPO + p, timeout=60).read()
index = {}
for block in get("dists/stable/main/binary-aarch64/Packages").decode().split("\n\n"):
    f = dict(l.split(": ", 1) for l in block.splitlines() if ": " in l and l[0] != " ")
    if "Package" in f:
        index[f["Package"]] = f

tmp = pathlib.Path(tempfile.mkdtemp())
for name in ("proot", "libtalloc", "libandroid-shmem"):
    data = get(index[name]["Filename"])
    assert hashlib.sha256(data).hexdigest() == index[name]["SHA256"], name
    (tmp / f"{name}.deb").write_bytes(data)
    subprocess.run(["dpkg-deb", "-x", tmp / f"{name}.deb", tmp / "root"], check=True)

usr = tmp / "root/data/data/com.termux/files/usr"
out = pathlib.Path("app/src/main/jniLibs/arm64-v8a")
out.mkdir(parents=True, exist_ok=True)
for src, dst in (("bin/proot", "libproot.so"), ("libexec/proot/loader", "libproot-loader.so"),
                 ("lib/libtalloc.so.2", "libtalloc.so"), ("lib/libandroid-shmem.so", "libandroid-shmem.so")):
    shutil.copy((usr / src).resolve(), out / dst)
# Android hanya mengemas nama lib*.so
subprocess.run(["patchelf", "--replace-needed", "libtalloc.so.2", "libtalloc.so", out / "libproot.so"], check=True)
subprocess.run(["patchelf", "--set-soname", "libtalloc.so", out / "libtalloc.so"], check=True)
