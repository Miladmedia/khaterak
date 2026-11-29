package com.khaterak.app.data.media

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceRecorderHelper(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentFilePath: String? = null

    fun startRecording(): String? {
        return runCatching {
            val dir = File(context.filesDir, "voice").apply { mkdirs() }
            val file = File(dir, "memo_${System.currentTimeMillis()}.m4a")
            currentFilePath = file.absolutePath

            recorder = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }).apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            currentFilePath
        }.getOrNull()
    }

    fun stopRecording(): String? {
        runCatching {
            recorder?.stop()
            recorder?.release()
        }
        recorder = null
        return currentFilePath
    }

    fun playAudio(path: String, onCompletion: () -> Unit = {}) {
        stopPlayback()
        runCatching {
            player = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
                setOnCompletionListener { onCompletion() }
            }
        }
    }

    fun stopPlayback() {
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
    }
}
