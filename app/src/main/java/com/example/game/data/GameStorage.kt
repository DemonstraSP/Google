package com.example.game.data

import android.content.Context
import com.example.game.model.GameState
import com.squareup.moshi.Moshi
import java.io.File

class GameStorage(context: Context) {
    private val moshi: Moshi = Moshi.Builder().build()
    private val adapter = moshi.adapter(GameState::class.java)
    private val saveFile = File(context.filesDir, "richroll_saved_match.json")

    fun hasSavedGame(): Boolean = saveFile.exists() && saveFile.length() > 10

    fun saveGame(state: GameState) {
        runCatching {
            val json = adapter.toJson(state)
            saveFile.writeText(json)
        }
    }

    fun loadSavedGame(): GameState? = runCatching {
        if (!saveFile.exists()) return null
        adapter.fromJson(saveFile.readText())
    }.getOrNull()

    fun clearSavedGame() {
        runCatching {
            if (saveFile.exists()) saveFile.delete()
        }
    }
}
