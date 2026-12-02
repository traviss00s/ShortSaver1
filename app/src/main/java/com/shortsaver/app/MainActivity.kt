package com.shortsaver.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.text.InputType
import android.os.Handler
import android.os.Looper
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.YoutubeDLResponse
import com.yausername.youtubedl_android.YoutubeDLException
import java.io.File
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private lateinit var url: EditText
    private lateinit var format: Spinner
    private lateinit var quality: Spinner
    private lateinit var playlist: CheckBox
    private lateinit var status: TextView
    private lateinit var progress: ProgressBar
    private lateinit var download: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        val shared = if (intent?.action == Intent.ACTION_SEND) intent.getStringExtra(Intent.EXTRA_TEXT) else null
        if (!shared.isNullOrBlank()) url.setText(shared)
        executor.execute {
            try { YoutubeDL.getInstance().init(application) }
            catch (e: Exception) { main.post { status.text = "Ошибка запуска движка: ${e.message}" } }
        }
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 30, 24, 24); setBackgroundColor(Color.rgb(18,18,24)) }
        fun label(text: String, size: Float = 16f) = TextView(this).apply { this.text=text; textSize=size; setTextColor(Color.WHITE); setPadding(0,12,0,8) }
        root.addView(label("ShortSaver", 28f))
        root.addView(label("YouTube • Shorts • Видео • Музыка"))
        url = EditText(this).apply { hint="Вставь ссылку YouTube или Shorts"; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); inputType=InputType.TYPE_TEXT_VARIATION_URI; setPadding(14,12,14,12); setBackgroundColor(Color.rgb(40,40,50)) }
        root.addView(url, LinearLayout.LayoutParams(-1, 58))
        root.addView(label("Формат"))
        format = Spinner(this).apply { adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("MP4 — видео", "MP3 — аудио")) }
        root.addView(format)
        root.addView(label("Качество видео"))
        quality = Spinner(this).apply { adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Максимальное", "1080p", "720p", "480p", "360p")) }
        root.addView(quality)
        playlist = CheckBox(this).apply { text="Скачать весь плейлист"; setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE) }
        root.addView(playlist)
        download = Button(this).apply { text="Скачать"; setOnClickListener { startDownload() } }
        root.addView(download, LinearLayout.LayoutParams(-1, 54))
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { max=100; progress=0 }
        root.addView(progress, LinearLayout.LayoutParams(-1, 12))
        status = label("Готово к загрузке")
        root.addView(status)
        root.addView(label("Файлы сохраняются в папку Downloads/ShortSaver. Скачивай только материалы, на которые у тебя есть права." , 13f))
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun startDownload() {
        val link = url.text.toString().trim()
        if (!link.matches(Regex("(?i)^https?://(www\\.)?(youtube\\.com|youtu\\.be|m\\.youtube\\.com|music\\.youtube\\.com)/.*"))) {
            status.text = "Вставь корректную ссылку YouTube или Shorts"; return
        }
        download.isEnabled = false
        progress.progress = 0
        status.text = "Подготовка загрузки…"
        executor.execute {
            try {
                val dir = File(getExternalFilesDir(null), "ShortSaver").apply { mkdirs() }
                val request = YoutubeDLRequest(link)
                request.addOption("--no-warnings")
                request.addOption("--no-mtime")
                request.addOption("--newline")
                if (playlist.isChecked) request.addOption("--yes-playlist") else request.addOption("--no-playlist")
                request.addOption("-o", File(dir, "%(title).180B [%(id)s].%(ext)s").absolutePath)
                if (format.selectedItemPosition == 1) {
                    request.addOption("-x")
                    request.addOption("--audio-format", "mp3")
                    request.addOption("--audio-quality", "0")
                } else {
                    val selector = when (quality.selectedItemPosition) {
                        1 -> "bestvideo[height<=1080]+bestaudio/best[height<=1080]"
                        2 -> "bestvideo[height<=720]+bestaudio/best[height<=720]"
                        3 -> "bestvideo[height<=480]+bestaudio/best[height<=480]"
                        4 -> "bestvideo[height<=360]+bestaudio/best[height<=360]"
                        else -> "bestvideo+bestaudio/best"
                    }
                    request.addOption("-f", selector)
                    request.addOption("--merge-output-format", "mp4")
                }
                YoutubeDL.getInstance().execute(request) { progressValue, eta, line ->
                    main.post {
                        progress.progress = progressValue.toInt().coerceIn(0,100)
                        status.text = if (eta > 0) "Загрузка: ${progressValue.toInt()}% • осталось ~${eta} сек." else line.take(180)
                    }
                }
                main.post { status.text = "Загрузка завершена. Файл находится в ${dir.absolutePath}"; progress.progress=100; download.isEnabled=true }
            } catch (e: Exception) {
                main.post { status.text = "Ошибка: ${e.message ?: e.javaClass.simpleName}"; download.isEnabled=true }
            }
        }
    }
}
