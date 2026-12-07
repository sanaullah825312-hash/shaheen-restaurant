
package com.shaheen.restaurant

import android.app.Activity
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.Color
import android.content.ContentValues
import android.provider.MediaStore
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.text.InputType
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

class MainActivity : Activity() {

    private var qrBitmap: Bitmap? = null
    private lateinit var tableInput: EditText
    private lateinit var qrImage: ImageView
    private lateinit var statusText: TextView

    // Hosting setup hone ke baad yahan apni real website daalna.
    private val website = "https://YOUR-RESTAURANT.web.app/order"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 32, 28, 28)
            setBackgroundColor(Color.rgb(255, 249, 236))
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        val heading = TextView(this).apply {
            text = "SHAHEEN RESTAURANT"
            textSize = 25f
            setTextColor(Color.rgb(18, 61, 42))
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 8)
        }
        root.addView(heading)

        val subtitle = TextView(this).apply {
            text = "TABLE QR CODE GENERATOR"
            textSize = 16f
            setTextColor(Color.rgb(180, 135, 45))
            gravity = Gravity.CENTER
        }
        root.addView(subtitle)

        tableInput = EditText(this).apply {
            hint = "Enter table number (e.g. 1)"
            inputType = InputType.TYPE_CLASS_NUMBER
            textSize = 18f
        }

        root.addView(
            tableInput,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 30
            }
        )

        val generateButton = Button(this).apply {
            text = "GENERATE TABLE QR"
            setBackgroundColor(Color.rgb(18, 61, 42))
            setTextColor(Color.WHITE)
        }
        root.addView(generateButton)

        qrImage = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.WHITE)
        }

        root.addView(
            qrImage,
            LinearLayout.LayoutParams(600, 600).apply {
                topMargin = 24
            }
        )

        val saveButton = Button(this).apply {
            text = "SAVE QR IMAGE"
            setBackgroundColor(Color.rgb(18, 61, 42))
            setTextColor(Color.WHITE)
            isEnabled = false
        }
        root.addView(saveButton)

        statusText = TextView(this).apply {
            text = "Enter table number to generate QR"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 20)
        }
        root.addView(statusText)

        generateButton.setOnClickListener {
            val number = tableInput.text.toString().toIntOrNull()

            if (number == null || number !in 1..200) {
                tableInput.error = "Enter a table number from 1 to 200"
                return@setOnClickListener
            }

            try {
                val url = "$website?table=$number"
                qrBitmap = createQr(url)
                qrImage.setImageBitmap(qrBitmap)
                statusText.text = "QR generated for Table $number"
                saveButton.isEnabled = true
            } catch (e: Exception) {
                statusText.text = "QR generation failed: ${e.message}"
                saveButton.isEnabled = false
            }
        }

        saveButton.setOnClickListener {
            val bitmap = qrBitmap
            if (bitmap == null) {
                Toast.makeText(this, "Generate QR first", Toast.LENGTH_SHORT).show()
            } else {
                saveQr(bitmap)
            }
        }

        setContentView(scroll)
    }

    private fun createQr(data: String): Bitmap {
        val hints = mapOf(
            EncodeHintType.MARGIN to 2
        )

        val matrix = QRCodeWriter().encode(
            data,
            BarcodeFormat.QR_CODE,
            700,
            700,
            hints
        )

        val bitmap = Bitmap.createBitmap(
            700, 700, Bitmap.Config.ARGB_8888
        )

        for (x in 0 until 700) {
            for (y in 0 until 700) {
                bitmap.setPixel(
                    x, y,
                    if (matrix[x, y]) Color.BLACK else Color.WHITE
                )
            }
        }

        return bitmap
    }

    private fun saveQr(bitmap: Bitmap) {
        try {
            val table = tableInput.text.toString()
            val values = ContentValues().apply {
                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    "Shaheen_Table_$table.png"
                )
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/ShaheenRestaurantQR"
                )
            }

            val uri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: throw Exception("Could not create image file")

            val output = contentResolver.openOutputStream(uri)
                ?: throw Exception("Could not open image file")

            output.use {
                if (!bitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        it
                    )
                ) {
                    throw Exception("Image saving failed")
                }
            }

            statusText.text = "Saved: Shaheen_Table_$table.png"

            Toast.makeText(
                this,
                "QR saved in Pictures/ShaheenRestaurantQR",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            statusText.text = "Save failed: ${e.message}"
        }
    }
}
