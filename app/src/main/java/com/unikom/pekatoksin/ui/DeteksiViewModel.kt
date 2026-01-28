package com.unikom.pekatoksin.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.unikom.pekatoksin.model.Riwayat
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.text.SimpleDateFormat
import java.util.*

class DeteksiViewModel(application: Application) : AndroidViewModel(application) {

    private var _interpreter: Interpreter? = null
    private val interpreter get() = _interpreter ?: throw IllegalStateException("Interpreter belum siap")

    private val db = FirebaseFirestore.getInstance()

    fun loadModel(context: Context) {
        if (_interpreter == null) {
            val modelBuffer = loadModelFile(context, "blackmoldmodel.tflite")
            _interpreter = Interpreter(modelBuffer)
        }
    }

    fun closeModel() {
        _interpreter?.close()
        _interpreter = null
    }

    fun predict(bitmap: Bitmap): Pair<Float, String> {
        val inputBuffer = convertBitmapToByteBuffer(bitmap)
        val output = Array(1) { FloatArray(1) }
        interpreter.run(inputBuffer, output)
        val score = output[0][0]
        val label = if (score > 0.5) "AMAN (Tidak Terdeteksi)" else "TERDETEKSI JAMUR HITAM"
        return Pair(score, label)
    }

    private fun loadModelFile(context: Context, modelName: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val channel = inputStream.channel
        return channel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(1 * 224 * 224 * 3 * 4).order(ByteOrder.nativeOrder())
        val pixels = IntArray(224 * 224)
        bitmap.getPixels(pixels, 0, 224, 0, 0, 224, 224)
        for (pixel in pixels) {
            buffer.putFloat(((pixel shr 16) and 0xFF) / 255f)
            buffer.putFloat(((pixel shr 8) and 0xFF) / 255f)
            buffer.putFloat((pixel and 0xFF) / 255f)
        }
        return buffer
    }

    /** Simpan hasil deteksi ke Firestore:
     * - Update status_deteksi di dokumen warga
     * - Tambah dokumen baru di koleksi riwayat_deteksi
     */
    fun saveDetectionResult(userId: String, score: Float, label: String, onComplete: (Boolean, String?) -> Unit) {
        if (userId.isEmpty()) {
            val errorMsg = "Gagal menyimpan, userId kosong."
            Log.e("DeteksiViewModel", errorMsg)
            onComplete(false, errorMsg)
            return
        }

        val hasil = if (score > 0.35) "aman" else "jamur_hitam"
        val timestamp = System.currentTimeMillis()

        val keyakinan = if (score > 0.35) {
            ((1-score) * 100).toInt()
        } else {
            ((1-score) * 100).toInt()
        }

        val wargaRef = db.collection("users").document(userId)
        val riwayatRef = db.collection("deteksi")


        Log.d("DeteksiViewModel", "Menyimpan data untuk UID: $userId")
        Log.d("DeteksiViewModel", "Data yang disimpan: Label=$label, Score=$score, Keyakinan=$keyakinan")


        // Update status warga
        wargaRef.update("status_deteksi", hasil)
            .addOnSuccessListener {
                // Simpan riwayat deteksi
                val riwayatData = hashMapOf(
                    "userId" to userId,
                    "hasil" to label,
                    "score" to score,
                    "keyakinan" to keyakinan,
                    "tanggal" to com.google.firebase.Timestamp(Date(timestamp))
                )
                riwayatRef.add(riwayatData)
                    .addOnSuccessListener {
                        onComplete(true, null)
                    }
                    .addOnFailureListener { e ->
                        android.util.Log.e("FIRESTORE_ERROR", "Gagal menyimpan data: ", e)
                        onComplete(false, e.message)
                    }
            }
            .addOnFailureListener { e ->
                onComplete(false, e.message)
            }
    }
}
