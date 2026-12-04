package runee.fun.petapikir.backup

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Lokasi tetap berkas cadangan. Folder dasar adalah Documents di penyimpanan utama.
 * Akses ke folder itu lewat Storage Access Framework (SAF): dialog sistem muncul sekali,
 * lalu izinnya disimpan oleh aplikasi.
 */
object SyncLocation {
    const val DOCUMENTS_DIR = "/storage/emulated/0/Documents"
    const val APP_FOLDER = "petapikir_backup_json"
    const val FILE_NAME = "petapikir.json"
    const val FILE_PATH = "$DOCUMENTS_DIR/$APP_FOLDER/$FILE_NAME"
    const val DISPLAY_PATH = "$DOCUMENTS_DIR/$APP_FOLDER/"

    /** ID dokumen SAF untuk folder Documents di penyimpanan utama. */
    const val DOCUMENTS_TREE_ID = "primary:Documents"

    /** Folder awal yang ditampilkan dialog SAF. */
    fun initialTreeUri(): Uri = DocumentsContract.buildDocumentUri(
        "com.android.externalstorage.documents",
        DOCUMENTS_TREE_ID
    )
}

/** Baca dan tulis seluruh berkas cadangan. Diganti fake di uji. */
interface SyncFileStore {
    /** null jika berkas belum ada. Melempar jika berkas ada tapi tidak bisa dibaca. */
    suspend fun read(): String?

    /** Menimpa seluruh berkas. Melempar jika gagal. */
    suspend fun write(text: String)
}

/**
 * Penyimpanan berkas cadangan Petapikir lewat SAF.
 * Pohon yang disimpan harus folder Documents; berkas ditulis ke
 * Documents/petapikir_backup_json/petapikir.json.
 */
class PetapikirSyncManager(
    context: Context,
    private val prefs: BackupPreferences,
    private val appFolder: String = SyncLocation.APP_FOLDER,
    private val fileName: String = SyncLocation.FILE_NAME
) : SyncFileStore {

    private val appContext = context.applicationContext
    private val resolver get() = appContext.contentResolver

    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        val tree = treeUri()
        val folderId = findChild(tree, rootDocId(tree), appFolder, dir = true) ?: return@withContext null
        val fileId = findChild(tree, folderId, fileName, dir = false) ?: return@withContext null
        val uri = DocumentsContract.buildDocumentUriUsingTree(tree, fileId)
        resolver.openInputStream(uri)
            ?.use { it.bufferedReader(Charsets.UTF_8).readText() }
            ?: throw IOException("Berkas cadangan tidak bisa dibuka")
    }

    override suspend fun write(text: String) = withContext(Dispatchers.IO) {
        val tree = treeUri()
        val root = rootDocId(tree)
        val folderId = findChild(tree, root, appFolder, dir = true)
            ?: DocumentsContract.getDocumentId(
                createDocument(tree, root, DocumentsContract.Document.MIME_TYPE_DIR, appFolder)
            )
        val fileUri = findChild(tree, folderId, fileName, dir = false)?.let {
            DocumentsContract.buildDocumentUriUsingTree(tree, it)
        } ?: createDocument(tree, folderId, "application/json", fileName)
        val stream = resolver.openOutputStream(fileUri, "wt")
            ?: throw IOException("Gagal membuka berkas cadangan untuk ditulis")
        stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    /** Izin folder yang tersimpan. Melempar jika belum dipilih atau izin sudah dicabut. */
    private suspend fun treeUri(): Uri {
        val tree = prefs.currentTreeUri()
            ?: throw IOException("Pilih folder Documents untuk cadangan")
        val granted = resolver.persistedUriPermissions.any {
            it.uri == tree && it.isReadPermission && it.isWritePermission
        }
        if (!granted) throw IOException("Izin folder cadangan hilang. Buka ulang aplikasi untuk memilih ulang")
        return tree
    }

    private fun rootDocId(tree: Uri): String {
        val id = DocumentsContract.getTreeDocumentId(tree)
        if (id != SyncLocation.DOCUMENTS_TREE_ID) {
            throw IOException("Pilih folder Documents untuk cadangan")
        }
        return id
    }

    private fun findChild(tree: Uri, parentId: String, name: String, dir: Boolean): String? {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, parentId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        resolver.query(children, projection, null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                val isDir = cursor.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR
                if (cursor.getString(1) == name && isDir == dir) return cursor.getString(0)
            }
        }
        return null
    }

    /** Membuat dokumen baru dan mengembalikan URI-nya. */
    private fun createDocument(tree: Uri, parentId: String, mime: String, name: String): Uri {
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, parentId)
        return DocumentsContract.createDocument(resolver, parent, mime, name)
            ?: throw IOException("Gagal membuat $name di folder cadangan")
    }
}
