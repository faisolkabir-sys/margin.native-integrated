"""Source-only regression checks: NOT Kotlin compilation or Android device testing."""
import re
import unittest
from pathlib import Path
from zipfile import ZipFile

D=Path(__file__).resolve().parents[1]/"app/src/main/java/com/margin/reader"

class StabilityChecks(unittest.TestCase):
    def text(self,name): return (D/name).read_text()
    def test_pdf_margin_has_no_reserved_gutter(self):
        s=self.text("PageScrollView.kt")
        self.assertNotRegex(s,r"val gutter\s*=")
        self.assertIn("val x = sx(pr[p * 4 + 2]) - r",s)
        self.assertIn("W / cw",s)
        self.assertIn("Navigation overlays must never resize",s)
        self.assertIn("top + cell * step",s)
    def test_manual_callout(self):
        s=self.text("ReaderActivity.kt")
        self.assertNotIn("Art.places(",s)
        self.assertIn("Tap where you want the callout card",s)
        self.assertIn("RectF(bx, by, bx + 110f, by + 22f)",s)
        self.assertIn("if (o.kind == Obj.CALLOUT) Art.fit(o)",s)
        self.assertIn("Remove anchor…",s)
        self.assertIn("CALLOUT_UI_ENABLED = true",self.text("Store.kt"))
    def test_rotation_geometry(self):
        s=self.text("ReaderActivity.kt")
        r=s[s.index("override fun onConfigurationChanged"):s.index("override fun onTrimMemory")]
        self.assertIn("applyBarGeometry()",r)
        self.assertIn("OnGlobalLayoutListener",r)
        self.assertNotIn("closePanel()",r)
        self.assertIn("bottomBar.animate().cancel()",r)
    def test_save_barrier(self):
        s=self.text("ReaderActivity.kt")
        r=s[s.index("private fun saveDoc("):s.index("private fun saveProblem")]
        self.assertIn("d.saveWaiters.add(done)",r)
        self.assertIn("e.pendingEdits",r)
        self.assertIn("if (d.saveAgain || e.dirty || e.pendingEdits",r)
        self.assertNotIn("done?.invoke(err)",r)
        self.assertIn("waiters.forEach { it(err) }",r)
        e=self.text("PdfEngine.kt")
        self.assertNotIn("Job(if (first)",e)
        self.assertIn("mutationCount.incrementAndGet()",e)
        self.assertIn("finally { mutationCount.decrementAndGet() }",e)
        self.assertIn("saveAndClose",e)
    def test_snapshot_export(self):
        s=self.text("ReaderActivity.kt")
        self.assertIn("pendingNotebookExport",s)
        self.assertIn("Notebooks.writeVerified(app,snapshot,u)",s)
        self.assertIn('outState.putString("notebookExport"',s)
        self.assertIn("e.snapshotSaved",s)
        n=self.text("Notebooks.kt")
        self.assertIn('MessageDigest.getInstance("SHA-256")',n)
        self.assertIn("publicExecutor",n)
        self.assertIn("snapshotClosed",n)
    def test_atomic_full_save_and_close(self):
        s=self.text("PdfEngine.kt")
        self.assertIn("Os.rename(tmp.absolutePath,notebook.absolutePath)",s)
        self.assertIn("Notebooks.verifyPdf(tmp)",s)
        self.assertIn("notebookLock?.release()",s)
        self.assertIn("notebookLocks.computeIfAbsent",s)
        r=self.text("ReaderActivity.kt")
        self.assertIn("e.saveAndClose(d.notebookId)",r)
        self.assertIn("e.close { closed() }",r)
    def test_drawables_exist(self):
        res=D.parents[3]/"res"
        found={f.stem for f in res.glob("drawable*/*")}
        for f in D.glob("*.kt"):
            refs=set(re.findall(r"(?<!android\.)R\.drawable\.(\w+)",f.read_text()))
            self.assertEqual(refs-found,set(),f.name)

if __name__=="__main__":
    unittest.main(verbosity=2)
