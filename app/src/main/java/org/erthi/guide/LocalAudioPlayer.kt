package org.erthi.guide

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.io.IOException

internal enum class AudioPlaybackState { Empty, Loading, Paused, Playing, Finished, Error }

/** Main-thread player for app-local files. Lifecycle owners stop playback in the background. */
internal class LocalAudioPlayer(
    context: Context,
    private val lifecycle: Lifecycle,
    private val onStateChanged: (AudioPlaybackState) -> Unit
) : DefaultLifecycleObserver, AutoCloseable {
    private val app = context.applicationContext
    private val audio = requireNotNull(app.getSystemService(AudioManager::class.java))
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(attributes)
        .setWillPauseWhenDucked(true)
        .setOnAudioFocusChangeListener(::onFocusChanged, Handler(Looper.getMainLooper()))
        .build()
    private var player: MediaPlayer? = null
    private var prepared = false
    private var requestedFocus = false
    private var resumeOnFocus = false
    private var closed = false
    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) pause()
        }
    }
    var state = AudioPlaybackState.Empty
        private set
    val durationMillis: Int get() = if (prepared) player?.duration ?: 0 else 0
    val positionMillis: Int get() = if (prepared) player?.currentPosition ?: 0 else 0
    var speed = 1f
        private set
    var volume = 1f
        private set
    var repeat = false
        private set

    init {
        requireMainThread()
        check(lifecycle.currentState != Lifecycle.State.DESTROYED)
        ContextCompat.registerReceiver(app, noisyReceiver,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), ContextCompat.RECEIVER_NOT_EXPORTED)
        lifecycle.addObserver(this)
    }

    fun load(file: File) {
        requireMainThread()
        check(!closed)
        releasePlayer()
        if (!file.isFile) {
            changeState(AudioPlaybackState.Error)
            return
        }
        val next = MediaPlayer()
        player = next
        try {
            next.setAudioAttributes(attributes)
            file.inputStream().use { next.setDataSource(it.fd) }
            next.setOnPreparedListener {
                if (player === next) {
                    prepared = true
                    playerAction {
                        isLooping = repeat
                        setVolume(volume, volume)
                        changeState(AudioPlaybackState.Paused)
                    }
                }
            }
            next.setOnCompletionListener {
                if (player === next) {
                    abandonFocus()
                    changeState(AudioPlaybackState.Finished)
                }
            }
            next.setOnErrorListener { _, _, _ ->
                if (player === next) fail()
                true
            }
            next.prepareAsync()
            changeState(AudioPlaybackState.Loading)
        } catch (_: IOException) {
            fail()
        } catch (_: RuntimeException) {
            fail()
        }
    }

    fun play(): Boolean {
        requireMainThread()
        if (!prepared || closed || !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return false
        if (!requestedFocus) {
            requestedFocus = audio.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
        if (!requestedFocus) return false
        resumeOnFocus = false
        return playerAction {
            if (state == AudioPlaybackState.Finished) seekTo(0L, MediaPlayer.SEEK_CLOSEST)
            playbackParams = playbackParams.setSpeed(speed)
            start()
            changeState(AudioPlaybackState.Playing)
        }
    }

    fun pause() {
        requireMainThread()
        pausePlayer()
        abandonFocus()
    }

    fun stop(): Boolean {
        requireMainThread()
        pause()
        return seekTo(0)
    }

    fun seekTo(position: Long): Boolean {
        requireMainThread()
        return playerAction {
            seekTo(position.coerceIn(0L, durationMillis.toLong()), MediaPlayer.SEEK_CLOSEST)
            if (state == AudioPlaybackState.Finished) changeState(AudioPlaybackState.Paused)
        }
    }

    fun seekBy(deltaMillis: Int): Boolean = seekTo(positionMillis.toLong() + deltaMillis)

    fun setPlaybackSpeed(value: Float) {
        requireMainThread()
        require(value in 0.5f..2f)
        speed = value
        if (state == AudioPlaybackState.Playing) playerAction { playbackParams = playbackParams.setSpeed(value) }
    }

    fun setPlaybackVolume(value: Float) {
        requireMainThread()
        require(value in 0f..1f)
        volume = value
        playerAction { setVolume(value, value) }
    }

    fun setPlaybackRepeat(enabled: Boolean) {
        requireMainThread()
        repeat = enabled
        playerAction { isLooping = enabled }
    }

    override fun onStop(owner: LifecycleOwner) = pause()

    override fun onDestroy(owner: LifecycleOwner) = close()

    override fun close() {
        requireMainThread()
        if (closed) return
        closed = true
        lifecycle.removeObserver(this)
        app.unregisterReceiver(noisyReceiver)
        releasePlayer()
        changeState(AudioPlaybackState.Empty)
    }

    private fun onFocusChanged(change: Int) {
        if (!requestedFocus || closed) return
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> if (resumeOnFocus) play()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                if (state == AudioPlaybackState.Playing) {
                    resumeOnFocus = true
                    pausePlayer()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS -> pause()
        }
    }

    private fun pausePlayer() {
        if (state == AudioPlaybackState.Playing) playerAction {
            pause()
            changeState(AudioPlaybackState.Paused)
        }
    }

    private inline fun playerAction(action: MediaPlayer.() -> Unit): Boolean {
        val current = player ?: return false
        if (!prepared) return false
        return try {
            current.action()
            true
        } catch (_: IllegalStateException) {
            fail()
            false
        }
    }

    private fun abandonFocus() {
        resumeOnFocus = false
        if (requestedFocus) {
            requestedFocus = false
            audio.abandonAudioFocusRequest(focus)
        }
    }

    private fun releasePlayer() {
        abandonFocus()
        prepared = false
        val previous = player
        player = null
        previous?.release()
    }

    private fun fail() {
        releasePlayer()
        changeState(AudioPlaybackState.Error)
    }

    private fun changeState(updated: AudioPlaybackState) {
        if (state != updated) {
            state = updated
            onStateChanged(updated)
        }
    }

    private fun requireMainThread() {
        check(Looper.myLooper() == Looper.getMainLooper())
    }
}
