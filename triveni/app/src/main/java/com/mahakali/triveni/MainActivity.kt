package com.mahakali.triveni

import android.app.DatePickerDialog
import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.fontResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import android.graphics.Typeface
import android.net.Uri
import android.util.Log
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import java.util.*


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("piyush", "onCreate: size of image")
        setContent {
            TriveniBannerScreen()
        }
    }
}

@Composable
fun TriveniBannerScreen() {
    val context = LocalContext.current

    var dateText by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var showPreview by remember { mutableStateOf(false) }

    // Fixed text coordinates in pixels (adjust as needed)
    val datePx = 1051f
    val datePy = 2260f
    val pricePx = 2442f
    val pricePy = 3080f

    // Hardcoded font size fractions (2% for date, 7% for price)
    val dateFontSize = 0.03f
    val priceFontSize = 0.056f

    // Colors
    val dateFontColorInt = android.graphics.Color.parseColor("#d3af37") // Metallic Gold
    val priceFontColorInt = android.graphics.Color.parseColor("#622E4D") // RGB 98,46,77

    val backgroundImage = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.mahakali)
    }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Load the Calisto MT font for title text display from assets (assumed CalistoMT.ttf exists)
    val calistoFontFamily = FontFamily(Font(R.font.calisto))  // Calisto MT font from res/font/calistomt.ttf


    // Date picker state and initial date
    val calendar = remember { Calendar.getInstance() }
    if (dateText.isEmpty()) {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        dateText = String.format("%02d/%02d/%04d", d, m, y)
    }

    // Date picker dialog
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dateText = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F2))
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(38.dp))

        // Title Text (not on banner, but above UI)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Triveni",
                fontSize = 38.sp,
                fontFamily = calistoFontFamily,
                color = Color(android.graphics.Color.parseColor("#622E4D")),
                modifier = Modifier.padding(bottom = 0.dp)
            )
            Text(
                "Jewellers",
                fontSize = 38.sp,
                fontFamily = calistoFontFamily,
                color = Color(android.graphics.Color.parseColor("#622E4D")),
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Box(
            modifier = Modifier
                .height(400.dp)
                .width(400.dp)
                .padding(11.dp)
                .aspectRatio(backgroundImage.width / backgroundImage.height.toFloat())
                .background(Color.LightGray),
            contentAlignment = Alignment.TopStart
        ) {
            val toShowBitmap = if (showPreview && previewBitmap != null) previewBitmap!! else backgroundImage
            Image(
                bitmap = toShowBitmap.asImageBitmap(),
                contentDescription = "Banner",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Date TextField with trailing calendar icon to open DatePicker Dialog
        OutlinedTextField(
            value = dateText,
            onValueChange = { dateText = it },
            label = { Text("Enter Date") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            trailingIcon = {
                IconButton(onClick = { datePickerDialog.show() }) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_my_calendar),
                        contentDescription = "Pick Date"
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Price TextField without changes
        OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it },
            label = { Text("Enter Gold Price (INR)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = {
                previewBitmap = createComposedBitmap(
                    context, backgroundImage, dateText, priceText,
                    datePx, datePy, pricePx, pricePy,
                    withBackground = false,
                    dateFontSize, priceFontSize,
                    dateFontColorInt, priceFontColorInt
                )
                showPreview = true
            }) {
                Text(text = if (showPreview) "Hide Preview" else "Preview Text")
            }

            Button(onClick = {
                if (previewBitmap == null) {
                    Toast.makeText(context, "Please preview first", Toast.LENGTH_SHORT).show()
                } else {
                    val finalBitmap = createComposedBitmap(
                        context, backgroundImage, dateText, priceText,
                        datePx, datePy, pricePx, pricePy,
                        withBackground = true,
                        dateFontSize, priceFontSize,
                        dateFontColorInt, priceFontColorInt
                    )
                    saveBitmapToDownloads(context, finalBitmap)
                }
            }) {
                Text("Download")
            }
        }
    }
}

fun createComposedBitmap(
    context: Context,
    backgroundImage: Bitmap,
    dateText: String,
    priceText: String,
    datePx: Float,
    datePy: Float,
    pricePx: Float,
    pricePy: Float,
    withBackground: Boolean,
    dateFontSizeFraction: Float,
    priceFontSizeFraction: Float,
    dateFontColorInt: Int,
    priceFontColorInt: Int
): Bitmap {
    val newBitmap = Bitmap.createBitmap(
        backgroundImage.width, backgroundImage.height, Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(newBitmap)
    canvas.drawBitmap(backgroundImage, 0f, 0f, null)

    // Load custom fonts from assets
    val dateTypeface = Typeface.createFromAsset(context.assets, "fonts/CaliforniaFB.ttf")
    val priceTypeface = Typeface.createFromAsset(context.assets, "fonts/CalistoMT.ttf")

    val paintDate = Paint().apply {
        color = dateFontColorInt
        textSize = backgroundImage.width * dateFontSizeFraction
        isAntiAlias = true
        typeface = dateTypeface
    }

    val paintPrice = Paint().apply {
        color = priceFontColorInt
        textSize = backgroundImage.width * priceFontSizeFraction
        isAntiAlias = true
        // THIS LINE makes Calisto MT bold even if original is regular
        typeface = Typeface.create(priceTypeface, Typeface.BOLD)
    }

    if (withBackground) {
        val dateBgPaint = Paint().apply { color = android.graphics.Color.parseColor("#33000000") } // translucent dark background for date text
        val priceBgPaint = Paint().apply { color = android.graphics.Color.WHITE } // white background for price text

        val dateX = datePx
        val dateY = datePy + paintDate.textSize
        canvas.drawRect(
            dateX - 10, dateY + paintDate.ascent(),
            dateX + paintDate.measureText(dateText) + 10, dateY + paintDate.descent(),
            dateBgPaint
        )
        canvas.drawText(dateText, dateX, dateY, paintDate)

        val priceX = pricePx
        val priceY = pricePy + paintPrice.textSize
        canvas.drawRect(
            priceX - 10, priceY + paintPrice.ascent(),
            priceX + paintPrice.measureText(priceText) + 10, priceY + paintPrice.descent(),
            priceBgPaint
        )
        canvas.drawText(priceText, priceX, priceY, paintPrice)
    } else {
        // Transparent text preview
        canvas.drawText(dateText, datePx, datePy + paintDate.textSize, paintDate)
        canvas.drawText(priceText, pricePx, pricePy + paintPrice.textSize, paintPrice)
    }

    return newBitmap
}

fun saveBitmapToDownloads(context: Context, bitmap: Bitmap) {
    val filename = "image_${System.currentTimeMillis()}.png"
    val fos: OutputStream?
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri: Uri? = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        fos = uri?.let { context.contentResolver.openOutputStream(it) }
    } else {
        val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), filename)
        fos = FileOutputStream(file)
    }
    fos?.use {
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
    }
    Toast.makeText(context, "Image saved to downloads", Toast.LENGTH_SHORT).show()
}
