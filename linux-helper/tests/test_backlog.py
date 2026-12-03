"""backlog.py: the newest copy per type of what fell out of the backlog is replayed first, kept over a helper restart for the same
log, dropped for a new log (Linux Streaming Edition, 2026-11-30: the tap-to-cast bar was empty after an app restart)."""
import sys, tempfile, unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(HERE))
from backlog import Backlog, doc_type  # noqa: E402


def doc(seq, t, pad=""):
    return {"t": "doc", "seq": seq, "doc": '{"type":"%s","n":%d%s}' % (t, seq, pad)}


class BacklogTest(unittest.TestCase):
    def test_doc_type(self):
        self.assertEqual(doc_type('{"v":"cb17","type":"castbar"}'), "castbar")
        self.assertIsNone(doc_type("not json"))
        self.assertIsNone(doc_type(None))

    def test_what_falls_out_is_kept_per_type_and_replayed_first(self):
        b = Backlog(10_000, 3)
        b.add(doc(1, "castbar")); b.add(doc(2, "full")); b.add(doc(3, "full")); b.add(doc(4, "full")); b.add(doc(5, "holdmap"))
        self.assertEqual([m["seq"] for m in b.docs], [3, 4, 5])
        r = b.replay()
        self.assertEqual([m["seq"] for m in r], [1, 3, 4, 5], "castbar kept; the trimmed full is not, a newer full is inside")
        self.assertEqual(len(b), 3)

    def test_the_newest_trimmed_copy_wins(self):
        b = Backlog(10_000, 1)
        b.add(doc(1, "castbar")); b.add(doc(2, "castbar")); b.add(doc(3, "x"))
        self.assertEqual([m["seq"] for m in b.replay()], [2, 3])

    def test_a_new_log_drops_everything(self):
        b = Backlog(10_000, 1)
        b.add(doc(1, "castbar")); b.add(doc(2, "x"))
        b.clear()
        self.assertEqual(b.replay(), [])

    def test_kept_over_a_restart_for_the_same_log_only(self):
        with tempfile.TemporaryDirectory() as t:
            p = Path(t) / "sticky.json"
            b = Backlog(10_000, 1, p)
            b.add(doc(1, "castbar")); b.add(doc(2, "x"))
            self.assertTrue(b.save([7, "aa"]))
            self.assertFalse(b.save([7, "aa"]), "nothing new: not written again")
            again = Backlog(10_000, 1, p)
            self.assertEqual(again.load([7, "aa"]), 1)
            self.assertEqual([m["seq"] for m in again.replay()], [1])
            other = Backlog(10_000, 1, p)
            self.assertEqual(other.load([8, "aa"]), 0, "another log (WoW restarted): nothing")
            self.assertEqual(other.replay(), [])


if __name__ == "__main__":
    unittest.main()
