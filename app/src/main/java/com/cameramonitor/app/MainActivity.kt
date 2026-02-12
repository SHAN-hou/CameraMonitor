package com.cameramonitor.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.cameramonitor.app.databinding.ActivityMainBinding
import com.cameramonitor.app.overlay.AspectRatioOverlay
import com.cameramonitor.app.overlay.ZebraOverlay

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentAspectRatio = AspectRatio.RATIO_16_9
    private var currentColorMode = ColorMode.NORMAL
    private var zebraEnabled = false
    private var zebraThreshold = 80
    private var currentBitmap: Bitmap? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { loadImage(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupFullscreen()
        setupLeftMenu()
        setupQuickToolbar()
        loadDefaultImage()
    }

    private fun setupFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, binding.root).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun setupLeftMenu() {
        binding.menuDisplay.setOnClickListener {
            toggleSubmenu(binding.submenuDisplay)
            highlightMenu(binding.menuDisplay)
        }
        
        binding.menuFunction.setOnClickListener {
            toggleSubmenu(binding.submenuFunction)
            highlightMenu(binding.menuFunction)
        }
        
        binding.menuSettings.setOnClickListener {
            toggleSubmenu(binding.submenuSettings)
            highlightMenu(binding.menuSettings)
        }

        // Display submenu items
        binding.btnBrightness.setOnClickListener {
            showToast("亮度调节")
        }
        binding.btnContrast.setOnClickListener {
            showToast("对比度调节")
        }
        binding.btnSaturation.setOnClickListener {
            showToast("饱和度调节")
        }

        // Function submenu items
        binding.btnGrid.setOnClickListener {
            binding.gridOverlay.visibility = if (binding.gridOverlay.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        binding.btnCenterMark.setOnClickListener {
            binding.centerMark.visibility = if (binding.centerMark.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        binding.btnSafeArea.setOnClickListener {
            binding.safeAreaOverlay.visibility = if (binding.safeAreaOverlay.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        // Settings submenu items
        binding.btnLoadImage.setOnClickListener {
            checkPermissionAndPickImage()
        }
        binding.btnResetSettings.setOnClickListener {
            resetAllSettings()
        }
    }

    private fun setupQuickToolbar() {
        // Quick Key 1: Aspect Ratio Frame
        binding.btnAspectRatio.setOnClickListener {
            cycleAspectRatio()
        }
        binding.btnAspectRatio.setOnLongClickListener {
            showAspectRatioMenu()
            true
        }

        // Quick Key 2: Monochrome Mode
        binding.btnMonochrome.setOnClickListener {
            cycleColorMode()
        }
        binding.btnMonochrome.setOnLongClickListener {
            showColorModeMenu()
            true
        }

        // Quick Key 3: Zebra Stripes
        binding.btnZebra.setOnClickListener {
            toggleZebra()
        }
        binding.btnZebra.setOnLongClickListener {
            cycleZebraThreshold()
            true
        }
    }

    private fun toggleSubmenu(submenu: View) {
        binding.submenuDisplay.visibility = View.GONE
        binding.submenuFunction.visibility = View.GONE
        binding.submenuSettings.visibility = View.GONE
        
        submenu.visibility = if (submenu.visibility == View.VISIBLE) View.GONE else View.VISIBLE
    }

    private fun highlightMenu(selectedMenu: View) {
        binding.menuDisplay.isSelected = false
        binding.menuFunction.isSelected = false
        binding.menuSettings.isSelected = false
        selectedMenu.isSelected = true
    }

    // Aspect Ratio Functions
    private fun cycleAspectRatio() {
        currentAspectRatio = when (currentAspectRatio) {
            AspectRatio.RATIO_16_9 -> AspectRatio.RATIO_4_3
            AspectRatio.RATIO_4_3 -> AspectRatio.RATIO_185_1
            AspectRatio.RATIO_185_1 -> AspectRatio.RATIO_235_1
            AspectRatio.RATIO_235_1 -> AspectRatio.NONE
            AspectRatio.NONE -> AspectRatio.RATIO_16_9
        }
        updateAspectRatioOverlay()
    }

    private fun showAspectRatioMenu() {
        val options = arrayOf("无", "16:9 标准高清", "4:3 经典电视", "1.85:1 电影宽荧幕", "2.35:1 宽银幕")
        android.app.AlertDialog.Builder(this)
            .setTitle("选择画幅比例")
            .setItems(options) { _, which ->
                currentAspectRatio = AspectRatio.values()[which]
                updateAspectRatioOverlay()
            }
            .show()
    }

    private fun updateAspectRatioOverlay() {
        binding.aspectRatioOverlay.setAspectRatio(currentAspectRatio)
        val label = when (currentAspectRatio) {
            AspectRatio.NONE -> "画幅: 无"
            AspectRatio.RATIO_16_9 -> "画幅: 16:9"
            AspectRatio.RATIO_4_3 -> "画幅: 4:3"
            AspectRatio.RATIO_185_1 -> "画幅: 1.85:1"
            AspectRatio.RATIO_235_1 -> "画幅: 2.35:1"
        }
        binding.btnAspectRatio.text = label
    }

    // Color Mode Functions
    private fun cycleColorMode() {
        currentColorMode = when (currentColorMode) {
            ColorMode.NORMAL -> ColorMode.RED
            ColorMode.RED -> ColorMode.GREEN
            ColorMode.GREEN -> ColorMode.BLUE
            ColorMode.BLUE -> ColorMode.NORMAL
        }
        updateColorMode()
    }

    private fun showColorModeMenu() {
        val options = arrayOf("正常", "红色", "绿色", "蓝色")
        android.app.AlertDialog.Builder(this)
            .setTitle("选择单色模式")
            .setItems(options) { _, which ->
                currentColorMode = ColorMode.values()[which]
                updateColorMode()
            }
            .show()
    }

    private fun updateColorMode() {
        binding.colorFilterOverlay.setColorMode(currentColorMode)
        val label = when (currentColorMode) {
            ColorMode.NORMAL -> "单色: 关"
            ColorMode.RED -> "单色: 红"
            ColorMode.GREEN -> "单色: 绿"
            ColorMode.BLUE -> "单色: 蓝"
        }
        binding.btnMonochrome.text = label
    }

    // Zebra Functions
    private fun toggleZebra() {
        zebraEnabled = !zebraEnabled
        binding.zebraOverlay.setEnabled(zebraEnabled)
        binding.btnZebra.text = if (zebraEnabled) "斑马纹: $zebraThreshold%" else "斑马纹: 关"
        
        if (zebraEnabled) {
            currentBitmap?.let { binding.zebraOverlay.analyzeImage(it) }
        }
    }

    private fun cycleZebraThreshold() {
        zebraThreshold = when (zebraThreshold) {
            80 -> 90
            90 -> 100
            100 -> 70
            else -> 80
        }
        binding.zebraOverlay.setThreshold(zebraThreshold)
        if (zebraEnabled) {
            binding.btnZebra.text = "斑马纹: $zebraThreshold%"
            currentBitmap?.let { binding.zebraOverlay.analyzeImage(it) }
        }
        showToast("斑马纹阈值: $zebraThreshold IRE")
    }

    // Image Loading
    private fun loadDefaultImage() {
        try {
            val bitmap = BitmapFactory.decodeResource(resources, R.drawable.test_pattern)
            if (bitmap != null) {
                currentBitmap = bitmap
                binding.displayImage.setImageBitmap(bitmap)
            }
        } catch (e: Exception) {
            binding.displayImage.setBackgroundColor(Color.DKGRAY)
        }
    }

    private fun checkPermissionAndPickImage() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED -> {
                pickImage.launch("image/*")
            }
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED -> {
                pickImage.launch("image/*")
            }
            else -> {
                requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_EXTERNAL_STORAGE), 100)
            }
        }
    }

    private fun loadImage(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            currentBitmap = bitmap
            binding.displayImage.setImageBitmap(bitmap)
            if (zebraEnabled) {
                binding.zebraOverlay.analyzeImage(bitmap)
            }
        } catch (e: Exception) {
            showToast("加载图片失败")
        }
    }

    private fun resetAllSettings() {
        currentAspectRatio = AspectRatio.NONE
        currentColorMode = ColorMode.NORMAL
        zebraEnabled = false
        
        updateAspectRatioOverlay()
        updateColorMode()
        binding.zebraOverlay.setEnabled(false)
        binding.btnZebra.text = "斑马纹: 关"
        
        binding.gridOverlay.visibility = View.GONE
        binding.centerMark.visibility = View.GONE
        binding.safeAreaOverlay.visibility = View.GONE
        
        showToast("已重置所有设置")
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            pickImage.launch("image/*")
        }
    }
}

enum class AspectRatio {
    NONE, RATIO_16_9, RATIO_4_3, RATIO_185_1, RATIO_235_1
}

enum class ColorMode {
    NORMAL, RED, GREEN, BLUE
}
