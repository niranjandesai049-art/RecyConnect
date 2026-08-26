package com.example.viewmodel

import android.graphics.Bitmap
import android.media.MediaPlayer
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AiRepository
import com.example.data.repository.WasteAnalysisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

sealed class ScanState {
    object Idle : ScanState()
    object Analyzing : ScanState()
    data class Success(val result: WasteAnalysisResult) : ScanState()
    data class Error(val message: String) : ScanState()
}

class ScanViewModel(private val aiRepository: AiRepository = AiRepository()) : ViewModel() {
    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()
    
    private var mediaPlayer: MediaPlayer? = null

    fun analyzeImage(bitmap: Bitmap, cacheDir: File) {
        viewModelScope.launch {
            _scanState.value = ScanState.Analyzing
            val result = aiRepository.analyzeWasteImage(bitmap)
            if (result.error != null) {
                _scanState.value = ScanState.Error(result.error)
            } else {
                _scanState.value = ScanState.Success(result)
                playResultAudio(result, cacheDir)
            }
        }
    }
    
    private fun playResultAudio(result: WasteAnalysisResult, cacheDir: File) {
        viewModelScope.launch {
            val text = "Detected ${result.category}. Confidence is ${result.confidence} percent. Estimated quantity: ${result.quantity}."
            val base64Audio = aiRepository.generateSpeech(text)
            if (base64Audio != null) {
                try {
                    val audioData = Base64.decode(base64Audio, Base64.DEFAULT)
                    val tempFile = File.createTempFile("tts_audio", ".mp3", cacheDir)
                    FileOutputStream(tempFile).use { it.write(audioData) }
                    
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer().apply {
                        setDataSource(tempFile.absolutePath)
                        prepare()
                        start()
                        setOnCompletionListener { 
                            it.release()
                            tempFile.delete()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun reset() {
        _scanState.value = ScanState.Idle
        mediaPlayer?.release()
        mediaPlayer = null
    }
    
    override fun onCleared() {
        super.onCleared()
        mediaPlayer?.release()
    }
}
