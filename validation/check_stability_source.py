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
    def test_callout_authoring_retired(self):
        s=self.text("ReaderActivity.kt")
        self.assertNotIn("Art.places(",s)
        for name in ["newCallout","convertCallout","backToNote","showOnPage"]:
            self.assertNotIn("fun "+name+"(",s)
        self.assertIn("CALLOUT_UI_ENABLED = false",self.text("Store.kt"))
        self.assertIn("kind != Obj.TEXTBOX && kind != Obj.TYPEWRITER",s)
        self.assertNotIn("fun noteToCallout(",self.text("PdfEngine.kt"))
    def test_adaptive_toolbar_and_preset(self):
        s=self.text("ReaderActivity.kt")
        self.assertIn("AnnotationToolbar.visible(",s)
        self.assertIn("actions.drop(capacity)",s)
        self.assertIn("placeToolPalette()",s)
        self.assertIn("Store.setInkWidth",s)
        self.assertIn("Store.inkOpacity(this",s)
        self.assertIn('optDouble("width"',self.text("Store.kt"))
    def test_pen_ownership(self):
        s=self.text("PageScrollView.kt")
        self.assertIn("findPointerIndex(activePenId)",s)
        self.assertIn("ignoreRemainingContacts",s)
        self.assertIn("InputController.permits",s)
        self.assertIn("temporaryEraser",s)
    def test_read_first_and_grouped_editor(self):
        s=self.text("ReaderActivity.kt")
        self.assertIn("showViewer(emptyList()",s)
        self.assertIn("setTextIsSelectable(true)",s)
        self.assertIn("editorGroup == 1",s)
        self.assertIn("editorGroup == 2",s)
        self.assertIn("editorGroup != 3",s)
        self.assertIn("effectiveNoteFloat()",s)
    def test_optional_gestures(self):
        s=self.text("PageScrollView.kt")
        self.assertIn("ev.pointerCount==3",s)
        self.assertIn("onNotebookGesture?.invoke()",s)
        self.assertIn("onLCapture?.invoke(r)",s)
        self.assertIn('getBoolean("notebookGesture",false)',self.text("Store.kt"))
        self.assertIn('getBoolean("lCapture",false)',self.text("Store.kt"))
    def test_motion_and_version(self):
        self.assertIn("ANIMATOR_DURATION_SCALE",self.text("UiMotion.kt"))
        self.assertIn("Store.motion(c)==2",self.text("UiMotion.kt"))
        gradle=(D.parents[5]/"build.gradle").read_text()
        self.assertIn("versionCode 13",gradle)
        self.assertIn("versionName '1.0.2'",gradle)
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
