package com.example.scansdk

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

class ScanActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SCAN_RESULT = "scan_result"
        const val EXTRA_SCAN_TYPE = "scan_type"
        const val SCAN_TYPE_ALL = "all"
        const val SCAN_TYPE_QR = "qr"
        const val SCAN_TYPE_BARCODE = "barcode"
        private const val CAMERA_PERMISSION_REQUEST = 101
        private const val TAG = "ScanActivity"
    }

    private lateinit var previewView: PreviewView
    private lateinit var tvTip: TextView
    private lateinit var tvResult: TextView
    private lateinit var btnClose: Button
    
    private var cameraProvider: ProcessCameraProvider? = null
    private var scanType = SCAN_TYPE_ALL
    private var isScanning = true
    private val executor = Executors.newSingleThreadExecutor()
    private val barcodeScanner = BarcodeScanning.getClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan)

        scanType = intent.getStringExtra(EXTRA_SCAN_TYPE) ?: SCAN_TYPE_ALL

        previewView = findViewById(R.id.previewView)
        tvTip = findViewById(R.id.tvTip)
        tvResult = findViewById(R.id.tvResult)
        btnClose = findViewById(R.id.btnClose)

        tvTip.text = when (scanType) {
            SCAN_TYPE_QR -> "请将二维码放入框内"
            SCAN_TYPE_BARCODE -> "请将条形码放入框内"
            else -> "将二维码/条形码放入框内"
        }

        btnClose.setOnClickListener { finish() }

        checkPermissions()
    }

    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST
            )
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()
                bindCameraUseCases()
            } catch (e: Exception) {
                Log.e(TAG, "相机启动失败", e)
                Toast.makeText(this, "相机启动失败", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun bindCameraUseCases() {
        val cameraProvider = cameraProvider ?: return

        // 预览
        val preview = Preview.Builder()
            .build()
            .also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

        // 图像分析
        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also {
                it.setAnalyzer(executor) { imageProxy ->
                    if (isScanning) {
                        processImage(imageProxy)
                    } else {
                        imageProxy.close()
                    }
                }
            }

        // 选择后置相机
        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

        try {
            // 解绑所有用例
            cameraProvider.unbindAll()

            // 绑定用例
            cameraProvider.bindToLifecycle(
                this,
                cameraSelector,
                preview,
                imageAnalysis
            )
        } catch (e: Exception) {
            Log.e(TAG, "用例绑定失败", e)
        }
    }

    private fun processImage(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

            barcodeScanner.process(image)
                .addOnSuccessListener { barcodes ->
                    if (barcodes.isNotEmpty() && isScanning) {
                        handleBarcodeResult(barcodes[0])
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "扫码失败", e)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    private fun handleBarcodeResult(barcode: Barcode) {
        val value = barcode.rawValue
        if (value != null) {
            isScanning = false
            
            runOnUiThread {
                tvResult.text = "识别结果: $value"
                tvResult.visibility = TextView.VISIBLE
                Toast.makeText(this, "识别成功!", Toast.LENGTH_SHORT).show()
                
                // 返回结果
                intent.putExtra(EXTRA_SCAN_RESULT, value)
                setResult(RESULT_OK, intent)
                
                // 延迟关闭
                previewView.postDelayed({
                    finish()
                }, 2000)
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera()
            } else {
                Toast.makeText(this, "需要相机权限", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraProvider?.unbindAll()
        executor.shutdown()
        barcodeScanner.close()
    }
}
