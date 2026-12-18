package com.example.firebase14.repository

import com.example.firebase14.modeldata.Siswa
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

interface RepositorySiswa {
    suspend fun getDataSiswa(): List<Siswa>
    suspend fun postDataSiswa(siswa: Siswa)
    suspend fun getSatuSiswa(id: Long): Siswa?
    suspend fun editSatuSiswa(id: Long, siswa: Siswa)
    suspend fun hapusSatuSiswa(id: Long)
}

class FirebaseRepositorySiswa : RepositorySiswa {
    private val collection = FirebaseFirestore.getInstance().collection("siswa")

    override suspend fun getDataSiswa(): List<Siswa> =
        collection.get().await().documents.map { it.toSiswa() }.sortedBy { it.nama.lowercase() }

    override suspend fun postDataSiswa(siswa: Siswa) {
        val document = if (siswa.id == 0L) collection.document() else collection.document(siswa.id.toString())
        val id = siswa.id.takeIf { it != 0L } ?: Random.nextLong(1, Long.MAX_VALUE)
        val data = mapOf(
            "id" to id,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )
        document.set(data).await()
    }

    override suspend fun getSatuSiswa(id: Long): Siswa? = cariDokumen(id)?.toSiswa()

    override suspend fun editSatuSiswa(id: Long, siswa: Siswa) {
        val document = checkNotNull(cariDokumen(id))
        document.reference.update(
            "nama", siswa.nama,
            "alamat", siswa.alamat,
            "telpon", siswa.telpon
        ).await()
    }

    override suspend fun hapusSatuSiswa(id: Long) {
        cariDokumen(id)?.reference?.delete()?.await()
    }

    private suspend fun cariDokumen(id: Long): DocumentSnapshot? {
        val document = collection.document(id.toString()).get().await()
        if (document.exists()) return document
        // Contoh praktikum menyimpan sebagian data dengan ID dokumen otomatis.
        val byField = collection.whereEqualTo("id", id).limit(1).get().await().documents.firstOrNull()
        if (byField != null) return byField

        // Dokumen lama tanpa field id tetap bisa dibuka dari daftar.
        return collection.get().await().documents.firstOrNull {
            it.getLong("id") == null && it.id.toLongOrNull() == null && it.id.hashCode().toLong() == id
        }
    }

    private fun DocumentSnapshot.toSiswa() = Siswa(
        id = getLong("id") ?: id.toLongOrNull() ?: id.hashCode().toLong(),
        nama = getString("nama").orEmpty(),
        alamat = getString("alamat").orEmpty(),
        telpon = getString("telpon").orEmpty()
    )
}
