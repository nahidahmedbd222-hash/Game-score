package com.example.utils

import android.media.AudioManager
import android.media.ToneGenerator

object SoundHelper {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playScoreAdded() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 80)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playUndo() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 100)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playGameOverMelody() {
        try {
            Thread {
                try {
                    toneGenerator?.startTone(ToneGenerator.TONE_DTMF_1, 100)
                    Thread.sleep(120)
                    toneGenerator?.startTone(ToneGenerator.TONE_DTMF_3, 100)
                    Thread.sleep(120)
                    toneGenerator?.startTone(ToneGenerator.TONE_DTMF_5, 100)
                    Thread.sleep(120)
                    toneGenerator?.startTone(ToneGenerator.TONE_DTMF_8, 250)
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
