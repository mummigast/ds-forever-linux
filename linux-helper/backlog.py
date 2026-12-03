"""The documents a joining Thor gets replayed (Linux Streaming Edition, 2026-11-30).

The add-ons send many documents only at login or when they change (the tap-to-cast bar, the hold map, the settings). The plain
backlog keeps the newest MAX_BYTES / MAX_DOCS of the game's log - about a minute or two of play at today's rates (a 410 MB log in an
hour) - so a Thor that joins later (an app restart, an install) never got those, and its tap-to-cast bar stayed empty until a /reload.
Now every document that falls out of the backlog leaves its NEWEST copy per type behind ("sticky"), replayed before the backlog
(oldest first, so the backlog's own newer copies still win). The sticky copies are saved next to the helper's state with the log's
identity (inode + its first 64 bytes), so a helper restart keeps them for the same game session; a new log (WoW restarted) drops them.
"""
import json, os, re
from pathlib import Path

DOC_TYPE = re.compile(r'"type"\s*:\s*"([A-Za-z0-9_]+)"')


def doc_type(doc):
    m = DOC_TYPE.search(doc[:400]) if isinstance(doc, str) else None
    return m.group(1) if m else None


class Backlog:
    def __init__(self, max_bytes, max_docs, path=None):
        self.max_bytes, self.max_docs, self.path = max_bytes, max_docs, Path(path) if path else None
        self.docs, self.size, self.sticky, self.dirty = [], 0, {}, False

    def __len__(self):
        return len(self.docs)

    def clear(self):
        """a new log: nothing of the old game session is replayed any more"""
        self.docs.clear(); self.size = 0
        if self.sticky:
            self.sticky.clear(); self.dirty = True

    def add(self, m):
        self.docs.append(m); self.size += len(m.get("doc", ""))
        while self.docs and (self.size > self.max_bytes or len(self.docs) > self.max_docs):
            old = self.docs.pop(0)
            self.size -= len(old.get("doc", ""))
            t = doc_type(old.get("doc"))
            if t:
                self.sticky[t] = old; self.dirty = True

    def replay(self):
        """what a joining Thor gets: the sticky copies (oldest first) no newer copy of which is still in the backlog, then the backlog"""
        inside = {doc_type(m.get("doc")) for m in self.docs}
        early = sorted((m for t, m in self.sticky.items() if t not in inside), key=lambda m: m.get("seq", 0))
        return early + list(self.docs)

    def save(self, ident):
        if not self.path or not self.dirty or ident is None:
            return False
        tmp = self.path.with_suffix(".tmp")
        tmp.write_text(json.dumps({"ident": ident, "sticky": self.sticky}), encoding="utf-8")
        os.replace(tmp, self.path)
        self.dirty = False
        return True

    def load(self, ident):
        """the sticky copies saved for this same log (ident), else none"""
        if not self.path or ident is None:
            return 0
        try:
            d = json.loads(self.path.read_text(encoding="utf-8"))
        except (OSError, ValueError):
            return 0
        if d.get("ident") != ident or not isinstance(d.get("sticky"), dict):
            return 0
        self.sticky = {t: m for t, m in d["sticky"].items() if isinstance(m, dict) and isinstance(m.get("doc"), str)}
        return len(self.sticky)
