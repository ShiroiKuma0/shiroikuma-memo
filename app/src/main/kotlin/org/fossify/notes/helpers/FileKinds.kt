package org.fossify.notes.helpers

import org.fossify.commons.filedialog.SkFileKind
import org.fossify.notes.R

/** The kinds of file this app saves and opens through the commons' file dialog. */
object FileKinds {
    // A note can be any text file, whatever its ending: none is asked for.
    val NOTE = SkFileKind(R.string.files_kind_note, emptySet(), arrayOf("text/*", "application/json"))
    val NOTES_BACKUP = SkFileKind(
        R.string.files_kind_notes_backup, setOf("json"), arrayOf("application/json", "application/octet-stream")
    )
    val EXPORT = SkFileKind(
        R.string.files_kind_export, setOf("zip"), arrayOf("application/zip", "application/octet-stream", "*/*")
    )

    // Narrower than the commons' own FONT: importFont takes no TTC.
    val FONT = SkFileKind(R.string.files_kind_font, setOf("ttf", "otf"), arrayOf("*/*"))
}
