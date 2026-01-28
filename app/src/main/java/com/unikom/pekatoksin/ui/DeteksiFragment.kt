package com.unikom.pekatoksin.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.*
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import com.unikom.pekatoksin.databinding.FragmentDeteksiBinding
import org.tensorflow.lite.Interpreter
import java.io.ByteArrayOutputStream
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class DeteksiFragment : Fragment() {

    private var _binding: FragmentDeteksiBinding? = null
    private val binding get() = _binding!!

    private lateinit var interpreter: Interpreter
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var viewModel: DeteksiViewModel

    private val inputImageWidth = 224
    private val inputImageHeight = 224
    private var waktuDeteksi: String = ""
    private var lastScore: Float = 0f
    private var lastLabel: String = ""

    companion object {
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeteksiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[DeteksiViewModel::class.java]
        viewModel.loadModel(requireContext())

        try {
            interpreter = Interpreter(loadModelFile("blackmoldmodel.tflite"))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Gagal memuat model TFLite.", Toast.LENGTH_SHORT).show()
        }

        cameraExecutor = Executors.newSingleThreadExecutor()

        binding.btnMulaiDeteksi.setOnClickListener {
            waktuDeteksi = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(Date())
            binding.layoutIntro.visibility = View.GONE
            binding.textPrediction.visibility = View.VISIBLE
            binding.btnSimpanRiwayat.visibility = View.VISIBLE

            if (allPermissionsGranted()) {
                startCamera()
            } else {
                requestPermissions(REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
            }
        }

        binding.btnSimpanRiwayat.setOnClickListener {
            android.util.Log.d("BUTTON_CLICK", "Tombol Simpan DIKLIK!")
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

            if (userId.isEmpty()) {
                Toast.makeText(requireContext(), "Gagal menyimpan: user tidak login", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.saveDetectionResult(userId, lastScore, lastLabel) { success, error ->
                requireActivity().runOnUiThread {
                    if (success) {
                        Toast.makeText(requireContext(), "Riwayat berhasil disimpan", Toast.LENGTH_SHORT).show()

                        // CARA YANG BENAR & AMAN UNTUK MEMATIKAN KAMERA
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
                        cameraProviderFuture.addListener({
                            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
                            cameraProvider.unbindAll()
                        }, ContextCompat.getMainExecutor(requireContext()))

                    } else {
                        Toast.makeText(requireContext(), "Gagal simpan: $error", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor) { image ->
                        analyzeImage(image)
                    }
                }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageAnalyzer
                )
            } catch (exc: Exception) {
                Toast.makeText(requireContext(), "Gagal memulai kamera.", Toast.LENGTH_SHORT).show()
            }

        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun analyzeImage(image: ImageProxy) {
        try {
            val bitmap = image.toBitmap()
            val resized = Bitmap.createScaledBitmap(bitmap, inputImageWidth, inputImageHeight, true)
            val inputBuffer = convertBitmapToByteBuffer(resized)
            val output = Array(1) { FloatArray(1) }

            interpreter.run(inputBuffer, output)

            val score = output[0][0]
            lastScore = score

            // Hitung semua logika di background thread
            val currentLabel: String
            val currentConfidence: Int
            val isAman: Boolean

            if (score > 0.35) {
                currentLabel = "AMAN (Tidak Terdeteksi)"
                currentConfidence = ((1 - score) * 100).toInt()
                isAman = true
            } else {
                currentLabel = "TERDETEKSI JAMUR HITAM"
                currentConfidence = ((1 - score) * 100).toInt()
                isAman = false
            }
            lastLabel = currentLabel // Simpan label untuk tombol simpan

            // Setelah semua perhitungan selesai, BARU ubah UI di Main Thread
            requireActivity().runOnUiThread {
                binding.textPrediction.text = "$currentLabel\nKeyakinan: $currentConfidence%"
                binding.textPrediction.visibility = View.VISIBLE
                binding.btnSimpanRiwayat.visibility = View.VISIBLE

                if (isAman) {
                    binding.textPrediction.setBackgroundColor(Color.parseColor("#8000FF00"))
                    binding.btnLihatPencegahan.visibility = View.VISIBLE
                    binding.btnLihatPenanganan.visibility = View.GONE
                } else {
                    binding.textPrediction.setBackgroundColor(Color.parseColor("#80FF0000"))
                    binding.btnLihatPenanganan.visibility = View.VISIBLE
                    binding.btnLihatPencegahan.visibility = View.GONE
                }
            }

        } catch (e: Exception) {
            android.util.Log.e("AnalyzeError", "Error saat menganalisis gambar", e)
        } finally {
            image.close()
        }
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * inputImageWidth * inputImageHeight * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(inputImageWidth * inputImageHeight)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        for (pixelValue in intValues) {
            byteBuffer.putFloat(((pixelValue shr 16) and 0xFF) / 255.0f)
            byteBuffer.putFloat(((pixelValue shr 8) and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixelValue and 0xFF) / 255.0f)
        }

        return byteBuffer
    }

    private fun ImageProxy.toBitmap(): Bitmap {
        val yBuffer = planes[0].buffer
        val uBuffer = planes[1].buffer
        val vBuffer = planes[2].buffer

        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()

        val nv21 = ByteArray(ySize + uSize + vSize)

        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)

        val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(Rect(0, 0, width, height), 100, out)
        val imageBytes = out.toByteArray()
        return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
    }

    private fun loadModelFile(modelFileName: String): MappedByteBuffer {
        val fileDescriptor = requireContext().assets.openFd(modelFileName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ActivityCompat.checkSelfPermission(
            requireContext(), it
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        cameraExecutor.shutdown()
    }
}
