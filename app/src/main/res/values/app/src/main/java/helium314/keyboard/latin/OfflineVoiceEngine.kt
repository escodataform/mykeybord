package helium314.keyboard.latin

import android.content.Context
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import org.vosk.android.StorageService

class OfflineVoiceEngine(
    private val context: Context,
    private val onResultText: (String) -> Unit,
    private val onErrorMsg: (String) -> Unit
) : RecognitionListener {

    private var model: Model? = null
    private var speechService: SpeechService? = null

    fun initModel(onReady: () -> Unit) {
        StorageService.unpack(
            context,
            "model-ml",
            "model",
            { loadedModel ->
                model = loadedModel
                onReady()
            },
            { exception ->
                onErrorMsg("Model load failed: ${exception.message}")
            }
        )
    }

    fun startListening() {
        val currentModel = model ?: run {
            initModel { startListening() }
            return
        }
        try {
            val recognizer = Recognizer(currentModel, 16000.0f)
            speechService = SpeechService(recognizer, 16000.0f)
            speechService?.startListening(this)
        } catch (e: Exception) {
            onErrorMsg("Voice start error: ${e.message}")
        }
    }

    fun stopListening() {
        speechService?.stop()
        speechService?.shutdown()
        speechService = null
    }

    override fun onPartialResult(hypothesis: String?) {
        // Optional: show live text while speaking
    }

    override fun onResult(hypothesis: String?) {
        hypothesis ?: return
        try {
            val text = JSONObject(hypothesis).optString("text", "")
            if (text.isNotEmpty()) onResultText(text)
        } catch (_: Exception) {}
    }

    override fun onFinalResult(hypothesis: String?) {
        onResult(hypothesis)
    }

    override fun onError(e: Exception?) {
        onErrorMsg(e?.message ?: "Unknown voice error")
    }

    override fun onTimeout() {
        stopListening()
    }
}
