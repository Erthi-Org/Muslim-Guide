package org.erthi.guide

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAudioPlayerTest {
    @Test fun loadsSyntheticWaveControlsPlaybackAndHandlesMalformedSources() {
        ActivityScenario.launch(MainActivity::class.java).use {
            checkPlayback()
        }
    }

    private fun checkPlayback() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val fixture = File.createTempFile("synthetic-audio", ".wav", context.cacheDir)
        val invalid = File.createTempFile("invalid-audio", ".wav", context.cacheDir)
        val states = LinkedBlockingQueue<AudioPlaybackState>()
        lateinit var lifecycle: LifecycleRegistry
        lateinit var owner: LifecycleOwner
        lateinit var player: LocalAudioPlayer
        var createdPlayer: LocalAudioPlayer? = null
        try {
            fixture.writeBytes(silentWave())
            invalid.writeText("not a media file")
            instrumentation.runOnMainSync {
                owner = object : LifecycleOwner {
                    override val lifecycle = LifecycleRegistry(this)
                }
                lifecycle = owner.lifecycle as LifecycleRegistry
                lifecycle.currentState = Lifecycle.State.STARTED
                player = LocalAudioPlayer(context, lifecycle) { states.add(it) }.also { createdPlayer = it }
                player.load(fixture)
            }
            assertEquals(AudioPlaybackState.Loading, states.poll(15, TimeUnit.SECONDS))
            assertEquals(AudioPlaybackState.Paused, states.poll(15, TimeUnit.SECONDS))
            instrumentation.runOnMainSync {
                assertEquals(4000, player.durationMillis)
                player.setPlaybackVolume(0f)
                player.setPlaybackSpeed(1.25f)
                player.setPlaybackRepeat(true)
                assertEquals(0f, player.volume, 0f)
                assertEquals(1.25f, player.speed, 0f)
                assertTrue(player.repeat)
                assertTrue(player.seekTo(1000))
                assertTrue(player.play())
                assertTrue(player.stop())
                assertEquals(AudioPlaybackState.Paused, player.state)
                assertTrue(player.play())
                lifecycle.currentState = Lifecycle.State.CREATED
                assertEquals(AudioPlaybackState.Paused, player.state)
                assertFalse(player.play())
                states.clear()
                player.load(invalid)
            }
            val first = states.poll(15, TimeUnit.SECONDS)
            val result = if (first == AudioPlaybackState.Loading) states.poll(15, TimeUnit.SECONDS) else first
            assertEquals(AudioPlaybackState.Error, result)
            instrumentation.runOnMainSync {
                player.load(File(context.cacheDir, "missing-" + fixture.name))
                assertEquals(AudioPlaybackState.Error, player.state)
                lifecycle.currentState = Lifecycle.State.DESTROYED
                assertEquals(AudioPlaybackState.Empty, player.state)
            }
        } finally {
            instrumentation.runOnMainSync { createdPlayer?.close() }
            fixture.delete()
            invalid.delete()
        }
    }

    private fun silentWave(): ByteArray {
        val rate = 8000
        val pcmBytes = rate * 4 * 2
        return ByteBuffer.allocate(44 + pcmBytes).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".encodeToByteArray())
            putInt(36 + pcmBytes)
            put("WAVEfmt ".encodeToByteArray())
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(rate)
            putInt(rate * 2)
            putShort(2)
            putShort(16)
            put("data".encodeToByteArray())
            putInt(pcmBytes)
        }.array()
    }
}
