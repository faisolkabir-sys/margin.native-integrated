package com.margin.reader

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import com.artifex.mupdf.fitz.Document
import com.artifex.mupdf.fitz.Matrix
import com.artifex.mupdf.fitz.PDFDocument
import com.artifex.mupdf.fitz.PDFPage
import com.artifex.mupdf.fitz.Rect
import com.artifex.mupdf.fitz.RectI
import com.artifex.mupdf.fitz.android.AndroidDrawDevice
import java.io.File
import java.io.OutputStream
import java.util.Locale

/**
 * Notebooks are ordinary PDFs kept in Margin's own folder, so every tool works in them and they
 * open in any PDF app. The paper (lines, dots, squares) is drawn into each page.
 */
object Notebooks {
	const val W = 595f
	const val H = 842f
	val PAPERS = listOf("Plain", "Lined", "Dotted", "Squared")

	fun dir(ctx: Context) = File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "Margin/Notebook").apply { mkdirs() }
	private fun safe(s: String) = s.replace(Regex("[^\\p{L}\\p{N} ._()-]"), "_").trim().trim('.').take(100).ifBlank { "Notebook" }
	@Synchronized fun file(ctx: Context, id: String): File {
		val legacy = File(File(ctx.filesDir, "notebooks"), "$id.pdf")
		val nb = Store.notebooks(ctx).firstOrNull { it.id == id } ?: return legacy
		val base = dir(ctx)
		if (nb.path.isNotBlank()) return File(base, nb.path)
		val folder = if (nb.folder.isNotBlank()) File(base, safe(nb.folder)) else if (nb.subject) File(base, safe(nb.name)) else base
		folder.mkdirs()
		val name = safe(nb.name.removeSuffix(".pdf"))
		var dest = File(folder, "$name.pdf")
		if (dest.exists()) dest = File(folder, "$name-$id.pdf")
		if (legacy.exists()) {
			try {
				val tmp = File(folder, ".$id.migrate")
				legacy.copyTo(tmp, true)
				if (tmp.length() != legacy.length() || !tmp.renameTo(dest)) return legacy
			} catch (_: Throwable) { return legacy }
		}
		nb.path = dest.relativeTo(base).path
		Store.putNotebook(ctx, nb)
		return dest
	}
	fun uri(ctx: Context, id: String): Uri = Uri.fromFile(file(ctx, id))

	/** A user-selected SAF parent. The working PDFs remain local for safe MuPDF edits. */
	fun setPublicFolder(ctx: Context, tree: Uri) {
		ctx.contentResolver.takePersistableUriPermission(tree, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
		ctx.getSharedPreferences("notebook_public",Context.MODE_PRIVATE).edit().clear().putString("tree",tree.toString()).apply()
	}
	fun hasPublicFolder(ctx: Context) = ctx.getSharedPreferences("notebook_public",Context.MODE_PRIVATE).contains("tree")
	@Synchronized fun syncPublic(ctx: Context, id: String) {
		val prefs = ctx.getSharedPreferences("notebook_public",Context.MODE_PRIVATE)
		val tree = prefs.getString("tree",null)?.let { Uri.parse(it) } ?: return
		val cr = ctx.contentResolver
		val src = file(ctx,id)
		if (!src.exists()) throw java.io.IOException("Notebook file missing")
		fun childDir(parent: Uri, name: String): Uri {
			val parentId=android.provider.DocumentsContract.getDocumentId(parent)
			val children=android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(tree,parentId)
			val cols=arrayOf(android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE)
			cr.query(children,cols,null,null,null)?.use { cursor ->
				while (cursor.moveToNext()) if (cursor.getString(1)==name && cursor.getString(2)==android.provider.DocumentsContract.Document.MIME_TYPE_DIR)
					return android.provider.DocumentsContract.buildDocumentUriUsingTree(tree,cursor.getString(0))
			}
			return android.provider.DocumentsContract.createDocument(cr,parent,android.provider.DocumentsContract.Document.MIME_TYPE_DIR,name) ?: throw java.io.IOException("Cannot create folder $name")
		}
		var target=prefs.getString("file:$id",null)?.let { Uri.parse(it) }
		if (target==null) {
			var folder=android.provider.DocumentsContract.buildDocumentUriUsingTree(tree,android.provider.DocumentsContract.getTreeDocumentId(tree))
			folder=childDir(childDir(folder,"Margin"),"Notebook")
			val nb=Store.notebooks(ctx).firstOrNull { it.id==id }
			val subject=nb?.folder.orEmpty().ifBlank { if (nb?.subject==true) nb.name else "" }
			if(subject.isNotBlank()) folder=childDir(folder,safe(subject))
			target=android.provider.DocumentsContract.createDocument(cr,folder,"application/pdf",src.name) ?: throw java.io.IOException("Cannot create notebook PDF")
			prefs.edit().putString("file:$id",target.toString()).apply()
		}
		val dest=target ?: throw java.io.IOException("No destination")
		cr.openOutputStream(dest,"wt")?.use { out -> src.inputStream().use { it.copyTo(out) } } ?: throw java.io.IOException("Cannot write notebook PDF")
	}

	private fun f(x: Float) = String.format(Locale.US, "%.2f", x)

	/** The page's drawing: soft paper lines (PDF points, origin at the bottom left). */
	private fun paper(kind: Int): String {
		val sb = StringBuilder()
		when (kind) {
			1 -> { // lined: soft blue-grey lines, a wider top band for a title
				sb.append("q 0.80 0.85 0.89 RG 0.45 w\n")
				var y = H - 84f
				while (y > 40f) { sb.append("36 ").append(f(y)).append(" m ").append(f(W - 36f)).append(' ').append(f(y)).append(" l S\n"); y -= 24f }
				sb.append("Q\n")
			}
			2 -> { // dotted
				sb.append("q 0.70 0.74 0.78 rg\n")
				var y = H - 36f
				while (y > 30f) {
					var x = 36f
					while (x < W - 30f) { sb.append(f(x - 0.55f)).append(' ').append(f(y - 0.55f)).append(" 1.1 1.1 re\n"); x += 18f }
					y -= 18f
				}
				sb.append("f Q\n")
			}
			3 -> { // squared
				sb.append("q 0.86 0.89 0.92 RG 0.35 w\n")
				var x = 36f
				while (x <= W - 36f + 0.1f) { sb.append(f(x)).append(" 36 m ").append(f(x)).append(' ').append(f(H - 36f)).append(" l\n"); x += 18f }
				var y = 36f
				while (y <= H - 36f + 0.1f) { sb.append("36 ").append(f(y)).append(" m ").append(f(W - 36f)).append(' ').append(f(y)).append(" l\n"); y += 18f }
				sb.append("S Q\n")
			}
		}
		return sb.toString()
	}

	private fun asPdf(d: Document): PDFDocument? = (d as? PDFDocument) ?: (Reflect.callOrNull(d, "asPDF") as? PDFDocument)

	private fun newPage(doc: PDFDocument, kind: Int) = doc.addPage(Rect(0f, 0f, W, H), 0, doc.newDictionary(), paper(kind))

	/** Makes a new notebook file with one page. */
	fun create(ctx: Context, id: String, kind: Int) {
		val out = file(ctx, id)
		out.parentFile?.mkdirs()
		val doc = PDFDocument()
		try {
			doc.insertPage(-1, newPage(doc, kind))
			doc.save(out.absolutePath, "compress")
		} finally { doc.destroy() }
	}

	/** Adds a page after page [after] (-1: at the end), or deletes page [delete]. The notebook must be closed. */
	fun changePages(ctx: Context, id: String, kind: Int, after: Int = -1, delete: Int = -1) {
		val src = file(ctx, id)
		val tmp = File(src.parentFile, "$id.tmp")
		val d = Document.openDocument(src.absolutePath)
		try {
			val doc = asPdf(d) ?: throw IllegalStateException("not a PDF")
			if (delete >= 0) { if (doc.countPages() > 1) doc.deletePage(delete) }
			else doc.insertPage(if (after < 0 || after >= doc.countPages() - 1) -1 else after + 1, newPage(doc, kind))
			doc.save(tmp.absolutePath, "compress")
		} finally { d.destroy() }
		if (!tmp.renameTo(src)) { tmp.copyTo(src, true); tmp.delete() }
	}

	fun pageCount(ctx: Context, id: String): Int = try {
		val d = Document.openDocument(file(ctx, id).absolutePath)
		try { d.countPages() } finally { d.destroy() }
	} catch (_: Throwable) { 0 }

	/** Each page as a picture, [width] pixels wide. */
	fun renderPages(ctx: Context, id: String, width: Int, each: (Int, Bitmap) -> Unit) {
		val d = Document.openDocument(file(ctx, id).absolutePath)
		try {
			for (i in 0 until d.countPages()) {
				val page = d.loadPage(i)
				try {
					val r = page.bounds
					val scale = width / (r.x1 - r.x0)
					val bm = Bitmap.createBitmap(width, Math.round((r.y1 - r.y0) * scale), Bitmap.Config.ARGB_8888)
					bm.eraseColor(Color.WHITE)
					val ctm = Matrix(scale, scale)
					val ib = RectI(Rect(r).transform(ctm))
					val dev = AndroidDrawDevice(bm, ib.x0, ib.y0, false)
					try { page.run(dev, ctm, null); dev.close() } finally { dev.destroy() }
					each(i, bm)
					bm.recycle()
				} finally { page.destroy() }
			}
		} finally { d.destroy() }
	}

	/** The words written and taken into the notebook, page by page, with where each piece came from. */
	fun text(ctx: Context, id: String, title: String): String {
		val sb = StringBuilder("# ").append(title).append("\n")
		val d = Document.openDocument(file(ctx, id).absolutePath)
		try {
			for (i in 0 until d.countPages()) {
				val page = d.loadPage(i) as? PDFPage ?: continue
				try {
					val items = ArrayList<Pair<Float, String>>()
					for (a in page.annotations ?: emptyArray()) {
						val t = try { a.contents ?: "" } catch (_: Throwable) { "" }
						val link = try { NoteLink.parse(a.getObject().get(NoteLink.KEY)?.asString()) } catch (_: Throwable) { null }
						if (t.isBlank() && link == null) continue
						val y = try { a.rect.y0 } catch (_: Throwable) { 0f }
						var line = t.trim().replace("\n", "\n  ")
						if (link != null && !link.isWeb) line += (if (line.isEmpty()) "" else "  ") + "_(" + Files.prettyName(link.name) + ", p." + (link.page + 1) + ")_"
						items.add(Pair(y, "- " + line.ifEmpty { "(picture)" }))
					}
					if (items.isEmpty()) continue
					sb.append("\n## Page ").append(i + 1).append("\n\n")
					for ((_, s) in items.sortedBy { it.first }) sb.append(s).append("\n")
				} finally { page.destroy() }
			}
		} finally { d.destroy() }
		return sb.toString()
	}

	fun copyTo(ctx: Context, id: String, out: OutputStream) = file(ctx, id).inputStream().use { it.copyTo(out) }

	/** A short, unused id. */
	fun newId(): String = "nb" + System.currentTimeMillis().toString(36)
}
