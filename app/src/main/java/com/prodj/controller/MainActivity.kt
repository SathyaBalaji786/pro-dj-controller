
package com.prodj.controller

import android.app.Activity
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.audiofx.Equalizer
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val players = arrayOfNulls<MediaPlayer>(2)
    private val equalizers = arrayOfNulls<Equalizer>(2)
    private val gains = floatArrayOf(1f, 1f)
    private val pitches = floatArrayOf(1f, 1f)
    private var crossfade = 0.5f
    private var master = 1f
    private val titles = arrayOf("No track loaded", "No track loaded")
    private lateinit var deckLabels: Array<TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "PRO DJ CONTROLLER"
        window.statusBarColor = 0xFF101018.toInt()
        window.navigationBarColor = 0xFF101018.toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 20)
            setBackgroundColor(0xFF101018.toInt())
        }

        val heading = TextView(this).apply {
            text = "PRO DJ CONTROLLER"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(0xFF00E5FF.toInt())
            setPadding(0, 12, 0, 20)
        }
        root.addView(heading)

        deckLabels = Array(2) { TextView(this) }

        root.addView(makeDeck(0))
        root.addView(makeDeck(1))

        root.addView(label("MASTER MIXER"))
        root.addView(slider("MASTER VOLUME", 100) {
            master = it / 100f
            updateVolumes()
        })

        root.addView(slider("CROSSFADER   A  ◀────▶  B", 100) {
            crossfade = it / 100f
            updateVolumes()
        })

        val scroll = android.widget.ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun makeDeck(index: Int): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(0xFF20202D.toInt())
        }

        panel.addView(label(if (index == 0) "DECK A" else "DECK B"))

        deckLabels[index] = TextView(this).apply {
            text = titles[index]
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
        }
        panel.addView(deckLabels[index])

        panel.addView(button("LOAD TRACK") { chooseTrack(index) })

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        controls.addView(button("PLAY") { players[index]?.start() })
        controls.addView(button("PAUSE") { players[index]?.pause() })
        controls.addView(button("STOP") {
            players[index]?.let {
                it.pause()
                it.seekTo(0)
            }
        })
        panel.addView(controls)

        val jog = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        jog.addView(button("JOG ◀") { seekDeck(index, -5000) })
        jog.addView(button("JOG ▶") { seekDeck(index, 5000) })
        panel.addView(jog)

        panel.addView(slider("PITCH", 100) {
            pitches[index] = 0.5f + it / 100f
            applyPitch(index)
        })

        panel.addView(slider("DECK GAIN", 100) {
            gains[index] = it / 100f
            updateVolumes()
        })

        panel.addView(label("3 BAND EQ"))

        panel.addView(slider("LOW", 100) { setEq(index, 0, it) })
        panel.addView(slider("MID", 100) { setEq(index, 1, it) })
        panel.addView(slider("HIGH", 100) { setEq(index, 2, it) })

        val margin = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        margin.setMargins(0, 0, 0, 16)
        panel.layoutParams = margin

        return panel
    }

    private fun chooseTrack(index: Int) {
        val intent = android.content.Intent(
            android.content.Intent.ACTION_OPEN_DOCUMENT
        ).apply {
            type = "audio/*"
            addCategory(android.content.Intent.CATEGORY_OPENABLE)
        }
        selectedDeck = index
        startActivityForResult(intent, 100 + index)
    }

    private var selectedDeck = 0

    @Deprecated("Legacy Android file picker callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: android.content.Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data?.data == null) return

        val index = requestCode - 100
        if (index !in 0..1) return

        loadTrack(index, data.data!!)
    }

    private fun loadTrack(index: Int, uri: Uri) {
        try {
            players[index]?.release()
            equalizers[index]?.release()

            val player = MediaPlayer()
            player.setDataSource(this, uri)

            player.setOnPreparedListener {
                players[index] = it
                titles[index] = "Track loaded"
                deckLabels[index].text = titles[index]

                try {
                    equalizers[index] = Equalizer(0, it.audioSessionId).apply {
                        enabled = true
                    }
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        "EQ not supported on this phone",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                updateVolumes()
                Toast.makeText(this, "Deck loaded", Toast.LENGTH_SHORT).show()
            }

            player.setOnErrorListener { _, _, _ ->
                Toast.makeText(this, "Could not play this track", Toast.LENGTH_SHORT).show()
                true
            }

            player.prepareAsync()

        } catch (e: Exception) {
            Toast.makeText(this, "Track loading failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun seekDeck(index: Int, amount: Int) {
        players[index]?.let {
            val target = (it.currentPosition + amount).coerceAtLeast(0)
            it.seekTo(target)
        }
    }

    private fun applyPitch(index: Int) {
        try {
            players[index]?.let {
                if (android.os.Build.VERSION.SDK_INT >= 23) {
                    it.playbackParams = PlaybackParams().setSpeed(pitches[index])
                }
            }
        } catch (_: Exception) {
            Toast.makeText(this, "Pitch unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setEq(index: Int, band: Int, value: Int) {
        try {
            val eq = equalizers[index] ?: return
            if (eq.numberOfBands < 1) return

            val actualBand = when (band) {
                0 -> 0
                1 -> eq.numberOfBands / 2
                else -> eq.numberOfBands - 1
            }

            val range = eq.bandLevelRange
            val level = (
                range[0] + (range[1] - range[0]) * value / 100
            ).toShort()

            eq.setBandLevel(actualBand.toShort(), level)
        } catch (_: Exception) {
            // EQ availability varies by Android device.
        }
    }

    private fun updateVolumes() {
        val volumeA = (1f - crossfade) * gains[0] * master
        val volumeB = crossfade * gains[1] * master

        players[0]?.setVolume(volumeA, volumeA)
        players[1]?.setVolume(volumeB, volumeB)
    }

    private fun label(value: String): TextView {
        return TextView(this).apply {
            text = value
            textSize = 16f
            setTextColor(0xFF00E5FF.toInt())
            setPadding(4, 12, 4, 8)
        }
    }

    private fun button(value: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = value
            textSize = 10f
            setOnClickListener { action() }
        }
    }

    private fun slider(
        name: String,
        initial: Int,
        action: (Int) -> Unit
    ): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val text = TextView(this).apply {
            this.text = "$name: $initial"
            textSize = 12f
            setTextColor(0xFFFFFFFF.toInt())
        }

        val seek = SeekBar(this).apply {
            max = 100
            progress = initial
            setOnSeekBarChangeListener(object :
                SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    bar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    text.text = "$name: $progress"
                    action(progress)
                }

                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }

        layout.addView(text)
        layout.addView(seek)
        return layout
    }

    override fun onDestroy() {
        players.forEach { it?.release() }
        equalizers.forEach { it?.release() }
        super.onDestroy()
    }
}
