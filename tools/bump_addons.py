"""Add-on set bump (Linux Streaming Edition, review 2026-12-16): the game only takes new add-on files when manifest.txt's set is higher
and its md5s match (tools/build_release.py verify_addon_manifest). This does the hand steps in one go:

    python3 tools/bump_addons.py           # md5s changed -> set N+1 in manifest.txt AND every .toc's "## Version: Set N"; else nothing
    python3 tools/bump_addons.py --check   # exit 1 when the manifest is stale or a .toc's set differs (a pre-commit / release gate)

The manifest keeps its own line order (new files appended, gone ones dropped); .toc files are edited as bytes, their line endings kept."""
import hashlib
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent / "companion/app/src/main/assets/companion"
MANIFEST, ADDONS = ROOT / "manifest.txt", ROOT / "addons"
TOC_RE = re.compile(rb"^(## Version: Set )(\d+)", re.M)


def read():
    lines = MANIFEST.read_text(encoding="ascii").splitlines()
    m = re.fullmatch(r"set (\d+)", lines[0] if lines else "")
    if not m:
        sys.exit("manifest.txt must start with 'set N'")
    listed = [tuple(l.split("  ", 1)[::-1]) for l in lines[1:] if l.strip()]   # (path, md5) in the file's order
    return int(m[1]), listed


def actual():
    return {p.relative_to(ADDONS).as_posix(): hashlib.md5(p.read_bytes()).hexdigest() for p in ADDONS.rglob("*") if p.is_file()}


def tocs():
    return sorted(ADDONS.rglob("*.toc"))


def main(check):
    n, listed = read()
    now = actual()
    stale = dict(listed) != now
    bad_toc = [t.name for t in tocs() if (m := TOC_RE.search(t.read_bytes())) is None or int(m[2]) != n]
    if check:
        for t in bad_toc:
            print("toc not at set %d: %s" % (n, t))
        if stale:
            diff = sorted(set(dict(listed).items()) ^ set(now.items()))
            print("manifest stale:", ", ".join(sorted({p for p, _ in diff}))[:400])
        return 1 if stale or bad_toc else 0
    if not stale and not bad_toc:
        print("add-ons unchanged: set %d" % n)
        return 0
    n2 = n + 1 if stale else n
    order = [p for p, _ in listed if p in now] + sorted(p for p in now if p not in dict(listed))
    MANIFEST.write_bytes(("set %d\n" % n2 + "".join("%s  %s\n" % (now[p], p) for p in order)).encode("ascii"))
    for t in tocs():
        b = t.read_bytes()
        b2, k = TOC_RE.subn(lambda m: m[1] + str(n2).encode(), b, count=1)
        if k == 0:
            print("WARNING: no '## Version: Set' line in", t)
        elif b2 != b:
            t.write_bytes(b2)
    # the tocs changed: their md5s go into the manifest too
    now = actual()
    MANIFEST.write_bytes(("set %d\n" % n2 + "".join("%s  %s\n" % (now[p], p) for p in order)).encode("ascii"))
    print("add-on set %d -> %d (%d files)" % (n, n2, len(order)))
    return 0


if __name__ == "__main__":
    sys.exit(main("--check" in sys.argv[1:]))
